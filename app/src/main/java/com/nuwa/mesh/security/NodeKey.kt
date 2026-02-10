package com.nuwa.mesh.security

import java.security.MessageDigest

/**
 * ملف: NodeKey.kt
 * الوظيفة: توليد مفتاح محلي خفيف مشتق من معرف العقدة.
 */
object NodeKey {

    fun derive(nodeId: String): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(nodeId.toByteArray())
    }
}
