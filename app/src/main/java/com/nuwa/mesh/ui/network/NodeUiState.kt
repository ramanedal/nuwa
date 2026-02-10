package com.nuwa.mesh.ui.network

/**
 * يمثل حالة عقدة واحدة في واجهة المستخدم.
 * نسخة مبسطة من NodePresence لعرضها.
 */
data class NodeUiState(
    val nodeId: String,
    val trustScore: Int,
    val lastSeen: Long,
    val hopsAway: Int,
    val batteryLevel: Int,
    val isCharging: Boolean
)
