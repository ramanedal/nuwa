package com.nuwa.mesh.security

/**
 * ملف: NodeTrust.kt
 * الوظيفة: يمثل قيمة الثقة والسلوك الخاص بنود معين في الشبكة.
 */
data class NodeTrust(
    val nodeId: String,
    var score: Int = 0,
    var lastSeen: Long = System.currentTimeMillis(),
    var emergencyAbuseCount: Int = 0
)
