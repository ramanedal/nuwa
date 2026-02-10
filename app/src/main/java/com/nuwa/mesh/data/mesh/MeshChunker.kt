/**
 * ملف: MeshChunker.kt
 * الوظيفة: محرك تقسيم الرسائل الكبيرة إلى قطع صغيرة تناسب قيود الـ BLE.
 * طريقة العمل:
 * - يحول كائن MeshPacket إلى نص JSON.
 * - يشفر النص باستخدام Base64 لضمان سلامة البيانات عند النقل اللاسلكي.
 * - يقسم النص الطويل إلى قطع (Chunks) بحجم 120 بايت (حجم آمن لمعظم أجهزة BLE).
 * - يعيد قائمة من كائنات MeshChunk جاهزة للإرسال المتتابع.
 * الأدوات المستخدمة: Gson, Base64.
 */
package com.nuwa.mesh.data.mesh

import android.util.Base64
import com.google.gson.Gson

object MeshChunker {

    private const val CHUNK_SIZE = 120 // حجم آمن لنقل البيانات عبر BLE دون فقدان
    private val gson = Gson()

    /**
     * تقسيم الحزمة إلى قطع صغيرة.
     */
    fun split(packet: MeshPacket): List<MeshChunk> {
        val json = gson.toJson(packet)
        val bytes = json.toByteArray()
        val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)

        // تقسيم النص المشفر إلى أجزاء بالحجم المحدد
        val chunks = encoded.chunked(CHUNK_SIZE)

        return chunks.mapIndexed { index, part ->
            MeshChunk(
                packetId = packet.packetId,
                index = index,
                total = chunks.size,
                data = part
            )
        }
    }
}
