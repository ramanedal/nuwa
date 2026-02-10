/**
 * ملف: ContactsStore.kt
 * الوظيفة: إدارة وتخزين جهات الاتصال المعروفة (Known Contacts) التي تم تبادل هوياتها عبر الـ QR.
 * طريقة العمل:
 * - يستخدم DataStore Preferences لتخزين قائمة جهات الاتصال بصيغة JSON.
 * - يوفر دالة للحفظ (save) تضمن عدم تكرار نفس الـ nodeId.
 * - يوفر Flow (loadFlow) لمراقبة التغييرات في قائمة جهات الاتصال وتحديث الواجهة تلقائياً.
 * الأدوات المستخدمة: DataStore, Gson.
 */
package com.nuwa.mesh.data.contacts

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.contactsDataStore by preferencesDataStore(name = "nuwa_contacts")

object ContactKeys {
    val CONTACTS_LIST = stringPreferencesKey("contacts_list")
}

class ContactsStore(private val context: Context) {
    private val gson = Gson()

    /**
     * حفظ جهة اتصال جديدة.
     */
    suspend fun save(contact: KnownContact) {
        context.contactsDataStore.edit { prefs ->
            val currentJson = prefs[ContactKeys.CONTACTS_LIST] ?: "[]"
            val type = object : TypeToken<MutableList<KnownContact>>() {}.type
            val list: MutableList<KnownContact> = gson.fromJson(currentJson, type) ?: mutableListOf()
            
            // إضافة فقط إذا لم يكن موجوداً مسبقاً
            if (list.none { it.nodeId == contact.nodeId }) {
                list.add(contact)
                prefs[ContactKeys.CONTACTS_LIST] = gson.toJson(list)
            }
        }
    }

    /**
     * الحصول على تدفق لبيانات جهات الاتصال.
     */
    val contactsFlow: Flow<List<KnownContact>> = context.contactsDataStore.data.map { prefs ->
        val json = prefs[ContactKeys.CONTACTS_LIST] ?: "[]"
        val type = object : TypeToken<List<KnownContact>>() {}.type
        gson.fromJson(json, type) ?: emptyList()
    }

    /**
     * تحميل القائمة الحالية لمرة واحدة.
     */
    suspend fun getAll(): List<KnownContact> {
        return contactsFlow.first()
    }
}
