/**
 * ملف: SosPersistence.kt
 * الوظيفة: تأمين استمرارية رسائل الاستغاثة (SOS Persistence).
 * طريقة العمل:
 * - يقوم بحفظ رسائل الاستغاثة النشطة في DataStore لضمان بقائها حتى لو تم إغلاق التطبيق.
 * - يوفر دوال لتحميل وحفظ قائمة رسائل SOS بصيغة JSON.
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

private val Context.sosDataStore by preferencesDataStore(name = "nuwa_sos_persistence")

object SosPersistenceKeys {
    val ACTIVE_SOS = stringPreferencesKey("active_sos_list")
}

class SosPersistence(private val context: Context) {
    private val gson = Gson()

    /**
     * حفظ قائمة رسائل SOS النشطة.
     */
    suspend fun saveAll(packets: List<MeshPacket>) {
        val json = gson.toJson(packets)
        context.sosDataStore.edit { prefs ->
            prefs[SosPersistenceKeys.ACTIVE_SOS] = json
        }
    }

    /**
     * تحميل قائمة رسائل SOS المحفوظة.
     */
    suspend fun loadAll(): List<MeshPacket> {
        val prefs = context.sosDataStore.data.first()
        val json = prefs[SosPersistenceKeys.ACTIVE_SOS] ?: return emptyList()
        val type = object : TypeToken<List<MeshPacket>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }
}
