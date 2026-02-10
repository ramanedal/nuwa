package com.nuwa.mesh.data.mesh

/**
 * تمثيل وجود العقدة في سجل الشبكة مع نقاط الثقة، الحالة الحية، وإحصائيات السلوك.
 * الثقة في NUWA هي سلوك متراكم وليست مجرد إعداد.
 */
data class NodePresence(
    val nodeId: String,
    var lastSeen: Long = System.currentTimeMillis(),
    var hopsAway: Int = 0,
    val status: NodeStatus = NodeStatus(100, false),
    var trustScore: Int = 50, // يبدأ بـ 50 (محايد). النطاق 0-100.
    var isAlive: Boolean = true,
    var forwardedPackets: Int = 0,
    var droppedPackets: Int = 0,
    var rssi: Int = -100, // قوة الإشارة لآخر مرة شوهدت فيها العقدة
    var seenCount: Int = 0 // عدد المرات التي تم فيها رؤية العقدة
)
