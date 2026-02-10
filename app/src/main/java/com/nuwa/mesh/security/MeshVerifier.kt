package com.nuwa.mesh.security

import java.security.PublicKey
import java.security.Signature

/**
 * ملف: MeshVerifier.kt
 * الوظيفة: التحقق من التوقيع الرقمي المرفق مع الحزم للتأكد من هوية المرسل.
 */
object MeshVerifier {

    fun verify(data: ByteArray, signature: ByteArray, publicKey: PublicKey): Boolean {
        val sig = Signature.getInstance("SHA256withECDSA")
        sig.initVerify(publicKey)
        sig.update(data)
        return sig.verify(signature)
    }
}
