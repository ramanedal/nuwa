/**
 * ملف: NodeRecord.kt
 * الوظيفة: يمثل سجلاً مبسطاً لعقدة جارة تم اكتشافها عبر الـ BLE.
 * الوظيفة:
 * - يحتوي على معرف العقدة (nodeId).
 * - الطابع الزمني لآخر رؤية (lastSeen).
 * - قوة الإشارة (rssi) لتقدير المسافة الفيزيائية.
 * - عداد التكرار (seenCount) لتقييم استقرار العقدة في المحيط.
 */
package com.nuwa.mesh.data.mesh

data class NodeRecord(
    val nodeId: String,
    var lastSeen: Long,
    var rssi: Int,
    var seenCount: Int
)
