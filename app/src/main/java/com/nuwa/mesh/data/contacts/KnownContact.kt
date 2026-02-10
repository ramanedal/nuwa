package com.nuwa.mesh.data.contacts

/**
 * تمثيل لجهة اتصال معروفة تم تبادل هويتها عبر الـ QR.
 */
data class KnownContact(
    val nodeId: String,
    val name: String,
    val addedAt: Long = System.currentTimeMillis()
)
