package com.nuwa.mesh.data.mesh

import com.google.gson.Gson
import com.nuwa.mesh.data.ble.BleAdvertiser
import kotlinx.coroutines.*

class PresenceBroadcaster(
    private val nodeId: String,
    private val nodeName: String,
    private val bleAdvertiser: BleAdvertiser
) {

    private val gson = Gson()
    private var job: Job? = null

    fun start() {
        job = CoroutineScope(Dispatchers.Default).launch {
            while (isActive) {
                val packet = PresencePacket(
                    nodeId = nodeId,
                    nodeName = nodeName,
                    timestamp = System.currentTimeMillis()
                )

                val json = gson.toJson(packet)
                // نستخدم MeshSender لتغليف الـ Presence أيضاً إذا أردنا توحيد البروتوكول
                // أو نرسله كـ Payload خاص. سنرسله هنا كـ String مبدئياً
                bleAdvertiser.broadcast(json.toByteArray())

                delay(3_000) // كل 3 ثوانٍ
            }
        }
    }

    fun stop() {
        job?.cancel()
    }
}
