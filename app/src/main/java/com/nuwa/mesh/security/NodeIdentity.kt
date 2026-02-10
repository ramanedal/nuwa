package com.nuwa.mesh.security

import java.security.PublicKey

/**
 * ملف: NodeIdentity.kt
 * الوظيفة: يمثل الهوية العامة للنود (المعرف + المفتاح العام).
 * هذا هو الجزء الذي يتم تبادله بين الأجهزة لضمان الثقة.
 */
data class NodeIdentity(
    val nodeId: String,
    val publicKey: PublicKey,
    val displayName: String
)
