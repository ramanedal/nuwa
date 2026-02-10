package com.nuwa.mesh.data

/**
 * تمثيل هوية المستخدم في شبكة NUWA.
 * المفتاح العام (publicKey) يعمل كبصمة فريدة وغير قابلة للتزوير للهوية.
 */
data class Identity(
    val nodeId: String,
    val displayName: String,
    val sosEnabled: Boolean,
    val publicKey: ByteArray,
    val permissionsDone: Boolean = false
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Identity

        if (nodeId != other.nodeId) return false
        if (displayName != other.displayName) return false
        if (sosEnabled != other.sosEnabled) return false
        if (!publicKey.contentEquals(other.publicKey)) return false
        if (permissionsDone != other.permissionsDone) return false

        return true
    }

    override fun hashCode(): Int {
        var result = nodeId.hashCode()
        result = 31 * result + displayName.hashCode()
        result = 31 * result + sosEnabled.hashCode()
        result = 31 * result + publicKey.contentHashCode()
        result = 31 * result + permissionsDone.hashCode()
        return result
    }
}
