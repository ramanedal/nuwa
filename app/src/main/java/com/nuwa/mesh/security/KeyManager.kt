package com.nuwa.mesh.security

import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.spec.ECGenParameterSpec

/**
 * ملف: KeyManager.kt
 * الوظيفة: مسؤول عن توليد وإدارة أزواج المفاتيح (Public/Private Keys) الخاصة بالهوية.
 */
object KeyManager {

    fun generate(): KeyPair {
        val generator = KeyPairGenerator.getInstance("EC")
        val ecSpec = ECGenParameterSpec("secp256r1")
        generator.initialize(ecSpec)
        return generator.generateKeyPair()
    }
}
