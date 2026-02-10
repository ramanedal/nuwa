/**
 * ملف: OutboxStore.kt
 * الوظيفة: تأمين استمرارية الرسائل الصادرة (Persistence) لضمان عدم ضياعها.
 * طريقة العمل:
 * - يستخدم DataStore لتخزين قائمة بالرسائل التي لم يتم استلام تأكيد (ACK) لها بعد.
 * - يتم تحويل قائمة الرسائل إلى نص JSON وتخزينها محلياً.
 * - عند إعادة تشغيل التطبيق، يتم تحميل هذه الرسائل وإعادة محاولة إرسالها.
 * الأدوات المستخدمة: DataStore Preferences, Gson.
 */
package com.nuwa.mesh.data.persistence

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.nuwa.mesh.data.mesh.MeshPacket
import kotlinx.coroutines.flow.first

private val Context.outboxDataStore by preferencesDataStore(name = "nuwa_outbox")

object OutboxKeys {
    val QUEUE = stringPreferencesKey("outbox_queue")
}

class OutboxStore(private val context: Context) {
    private val gson = Gson()

    /**
     * حفظ حزمة في قائمة الإرسال المستمرة.
     */
    suspend fun save(packet: MeshPacket) {
        val currentQueue = load()
        val updatedQueue = currentQueue.toMutableList().apply { add(packet) }
        store(updatedQueue)
    }

    /**
     * إزالة حزمة من القائمة (عادةً بعد استلام ACK).
     */
    suspend fun remove(packetId: String) {
        val currentQueue = load()
        val updatedQueue = currentQueue.filterNot { it.packetId == packetId }
        store(updatedQueue)
    }

    /**
     * تحميل قائمة الانتظار الحالية.
     */
    suspend fun load(): List<MeshPacket> {
        val prefs = context.outboxDataStore.data.first()
        val json = prefs[OutboxKeys.QUEUE] ?: return emptyList()
        val type = object : TypeToken<List<MeshPacket>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    private suspend fun store(queue: List<MeshPacket>) {
        val json = gson.toJson(queue)
        context.outboxDataStore.edit { prefs ->
            prefs[OutboxKeys.QUEUE] = json
        }
    }
}
