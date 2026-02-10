/**
 * ملف: MeshReassembly.kt
 * الوظيفة: محرك إعادة تجميع الرسائل المقسمة (Reassembly Buffer).
 * طريقة العمل:
 * - يستخدم ConcurrentHashMap لتخزين أجزاء الرسائل غير المكتملة بناءً على معرف الحزمة (packetId).
 * - عند استلام كل قطعة (Chunk)، يتم وضعها في مكانها الصحيح في الخريطة المؤقتة.
 * - بمجرد اكتمال جميع الأجزاء (map.size == chunk.total)، يتم دمجها وتحويلها من Base64 و JSON إلى كائن MeshPacket الأصلي.
 * - يحذف البيانات المؤقتة بعد التجميع للحفاظ على الذاكرة.
 * الأدوات المستخدمة: ConcurrentHashMap, Base64, Gson.
 */
package com.nuwa.mesh.data.mesh

import android.util.Base64
import com.google.gson.Gson
import java.util.concurrent.ConcurrentHashMap

object MeshReassembly {

    // مخزن مؤقت: معرف الرسالة -> (رقم القطعة -> محتوى القطعة)
    private val buffer = ConcurrentHashMap<String, MutableMap<Int, String>>()
    private val gson = Gson()

    /**
     * إضافة قطعة جديدة ومحاولة إعادة تجميع الرسالة.
     * يعيد MeshPacket إذا اكتملت الرسالة، وإلا يعيد null.
     */
    fun addChunk(chunk: MeshChunk): MeshPacket? {
        val map = buffer.getOrPut(chunk.packetId) { mutableMapOf() }
        map[chunk.index] = chunk.data

        // هل اكتملت جميع الأجزاء؟
        if (map.size == chunk.total) {
            return try {
                // دمج الأجزاء بالترتيب الصحيح
                val fullEncodedData = (0 until chunk.total)
                    .joinToString("") { map[it] ?: "" }

                // تنظيف المخزن للرسالة المكتملة
                buffer.remove(chunk.packetId)

                // فك التشفير والتحويل للغرض الأصلي
                val decodedBytes = Base64.decode(fullEncodedData, Base64.NO_WRAP)
                val json = String(decodedBytes)
                gson.fromJson(json, MeshPacket::class.java)
            } catch (e: Exception) {
                buffer.remove(chunk.packetId)
                null
            }
        }

        return null
    }

    /**
     * تنظيف الرسائل غير المكتملة التي تجاوزت مدة معينة (اختياري للتحسين).
     */
    fun cleanup() {
        // يمكن إضافة منطق تنظيف هنا بناءً على الطابع الزمني
    }
}
