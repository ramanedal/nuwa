/**
 * ملف: MeshRouter.kt
 * الوظيفة: العصب المركزي والمحرك الرئيسي لتوجيه الرسائل في شبكة NUWA.
 * طريقة العمل:
 * - استقبال الرسائل (handleIncoming): يقوم بالتحقق من الـ Anti-loop، تحديث سجل الجيران (Presence)، مكافأة الثقة، وفك التشفير إذا كانت الرسالة موجهة لهذا الجهاز.
 * - اتخاذ قرار إعادة التوجيه (forwardIfNeeded): يطبق سياسات معقدة تشمل (الأولوية، حالة الطاقة، الكثافة، الاتجاه، والتأخير العشوائي).
 * - الإرسال (send): يقوم بتأمين الحمولة، حساب TTL ديناميكي، وتجهيز الحزمة للبث عبر BLE.
 * - يدير رسائل SOS بمسار استثنائي لضمان وصولها بأسرع وقت وأقل قيود.
 * الأدوات المستخدمة: Coroutines (للتأخير غير الحاصر)، MeshMemory، NodeRegistry، MeshCrypto، TtlCalculator، RelaySelector.
 */
package com.nuwa.mesh.data.mesh

import com.nuwa.mesh.data.ble.BleAdvertiser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

class MeshRouter(
    private val myNodeId: String,
    private val advertiser: BleAdvertiser,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default),
    private val getCurrentStatus: () -> NodeStatus, // المزوّد لحالة الطاقة المحلية
    private val onMessage: (MeshPacket) -> Unit
) {

    fun handleIncoming(packet: MeshPacket) {
        // 1. منع الصدى الذاتي
        if (packet.sourceNodeId == myNodeId) return

        // 2. منع الدوران اللانهائي (Anti-loop)
        if (MeshMemory.hasSeen(packet.packetId)) return
        MeshMemory.markSeen(packet.packetId)

        // سجل وجود العقدة (Presence Registry) وتحديث حالتها الطاقية
        val estimatedHops = (5 - packet.ttl).coerceAtLeast(0)
        NodeRegistry.update(packet.sourceNodeId, estimatedHops, packet.senderStatus)
        
        // مكافأة الثقة عند استلام رسالة صحيحة وغير مكررة
        NodeRegistry.all().find { it.nodeId == packet.sourceNodeId }?.let {
            it.trustScore = (it.trustScore + 2).coerceAtMost(100)
        }

        // 3. منطق الطوارئ الخاص (SOS Propagation)
        if (packet.type == PacketType.SOS) {
            onMessage(packet) 
            forwardIfNeeded(packet)
            return
        }

        // Store for future forwarding (Store & Forward)
        if (packet.ttl > 0) {
            PacketStore.store(packet)
        }

        // 4. التحكم في إعادة البث (Replay Control - زمنياً)
        if (System.currentTimeMillis() - packet.timestamp > 30_000) {
            return 
        }

        // 5. طبقة الثقة (Trust Layer)
        TrustMemory.updateSeen(packet.sourceNodeId)
        
        if (packet.scope == MessageScope.EMERGENCY) {
            TrustMemory.markEmergency(packet.sourceNodeId)
        }

        // استخدام الثقة من NodeRegistry لتقرير التمرير
        val senderPresence = NodeRegistry.all().find { it.nodeId == packet.sourceNodeId }
        if (senderPresence != null && senderPresence.trustScore < 20 && packet.type != PacketType.SOS) {
            return // نتجاهل العقد غير الموثوقة إلا في حالات الـ SOS
        }

        // 6. معالجة الرسالة بناءً على النطاق (Scope) والخصوصية
        val key = MeshCrypto.deriveKey(packet.sourceNodeId, packet.targetNodeId, packet.scope)
        
        when (packet.scope) {
            MessageScope.BROADCAST, MessageScope.EMERGENCY, MessageScope.LOCAL -> {
                val clearText = MeshCrypto.deobfuscate(packet.payload, key)
                onMessage(packet.copy(payload = clearText))
                
                if (packet.scope != MessageScope.LOCAL) {
                    forwardIfNeeded(packet)
                }
            }
            MessageScope.DIRECT -> {
                if (packet.targetNodeId == myNodeId) {
                    val clearText = MeshCrypto.deobfuscate(packet.payload, key)
                    onMessage(packet.copy(payload = clearText))
                } else {
                    forwardIfNeeded(packet)
                }
            }
        }
    }

    private fun forwardIfNeeded(packet: MeshPacket) {
        if (packet.ttl <= 0) return

        val localStatus = getCurrentStatus()
        
        // 7. سياسة التحكم في الازدحام والطاقة (Congestion & Energy Policy)
        if (!MeshPolicy.shouldRelay(packet, localStatus)) return

        val aliveNodes = NodeRegistry.getAliveNodes()

        // هل هذه العقدة مؤهلة لإعادة التوجيه بناءً على الكثافة؟
        if (!RelaySelector.shouldRelay(aliveNodes.size, localStatus)) return

        // اختيار الجيران الأذكياء وتطبيق التوجيه الاتجاهي (Directional Forwarding)
        val selectedRelays = RelaySelector.select(aliveNodes).filter {
            DirectionEstimator.shouldForward(packet.sourceNodeId, myNodeId, it)
        }

        // إذا وجدنا جيران مناسبين في "الاتجاه الصحيح" أو كانت الرسالة SOS
        if (selectedRelays.isNotEmpty() || packet.type == PacketType.SOS) {
            val forwarded = packet.copy(
                ttl = packet.ttl - 1,
                senderStatus = localStatus,
                priority = if (packet.type == PacketType.SOS || packet.scope == MessageScope.EMERGENCY) 
                    MessagePriority.HIGH else packet.priority
            )
            
            // تطبيق التأخير العشوائي (Jitter) لتقليل التصادمات
            val delayMs = RelayDelay.compute(packet.ttl)
            scope.launch {
                delay(delayMs)
                MeshOutbox.enqueue(forwarded)
            }
        }
    }

    fun send(
        payload: String, 
        scope: MessageScope, 
        priority: MessagePriority = MessagePriority.NORMAL,
        type: PacketType = PacketType.CHAT,
        targetNodeId: String? = null
    ) {
        val key = MeshCrypto.deriveKey(myNodeId, targetNodeId, scope)
        val securedPayload = MeshCrypto.obfuscate(payload, key)
        val localStatus = getCurrentStatus()

        val dynamicTtl = if (type == PacketType.SOS) 10 
                        else TtlCalculator.calculate(NodeRegistry.getAliveNodes().size)

        val packet = MeshPacket(
            packetId = UUID.randomUUID().toString(),
            sourceNodeId = myNodeId,
            targetNodeId = targetNodeId,
            payload = securedPayload,
            ttl = dynamicTtl,
            scope = scope,
            priority = if (type == PacketType.SOS) MessagePriority.HIGH else priority,
            type = type,
            senderStatus = localStatus
        )
        
        MeshMemory.markSeen(packet.packetId)
        
        if (packet.ttl > 0) {
            PacketStore.store(packet)
        }

        MeshOutbox.enqueue(packet)
    }
}
