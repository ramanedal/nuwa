/**
 * ملف: MeshGattProfile.kt
 * الوظيفة: تعريف بروتوكول قنوات الـ GATT (Services & Characteristics) لشبكة NUWA.
 * طريقة العمل:
 * - يحدد UUIDs فريدة للخدمة الأساسية (SERVICE) وخصائص نقل البيانات (PACKET) والتأكيد (ACK).
 * - يمثل هذا الملف "العقد" المتفق عليه بين جميع العقد في الشبكة للتحدث مع بعضها البعض.
 * الأدوات المستخدمة: java.util.UUID.
 */
package com.nuwa.mesh.data.ble

import java.util.UUID

object MeshGattProfile {

    // المعرف الفريد لخدمة NUWA Mesh
    val SERVICE_UUID: UUID =
        UUID.fromString("0000aaaa-0000-1000-8000-00805f9b34fb")

    // المعرف الفريد لخاصية كتابة الرسائل (المرسل يكتب هنا)
    val PACKET_CHAR_UUID: UUID =
        UUID.fromString("0000aaab-0000-1000-8000-00805f9b34fb")

    // المعرف الفريد لخاصية استلام التأكيد (المستقبل يرسل نبضة هنا)
    val ACK_CHAR_UUID: UUID =
        UUID.fromString("0000aaac-0000-1000-8000-00805f9b34fb")
}
