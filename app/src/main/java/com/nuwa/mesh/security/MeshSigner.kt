package com.nuwa.mesh.security

import java.security.PrivateKey
import java.security.Signature

/**
 * ملف: MeshSigner.kt
 * الوظيفة: التوقيع الرقمي للحزم لضمان أصالة المصدر وعدم التلاعب بالمحتوى.
 */
object MeshSigner {

    fun sign(data: ByteArray, privateKey: PrivateKey): ByteArray {
        val signature = Signature.getInstance("SHA256withECDSA")
        signature.initSign(privateKey)
        signature.update(data)
        return signature.sign()
    }
}
