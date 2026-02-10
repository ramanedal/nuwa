package com.nuwa.mesh.data.mesh

enum class MessageScope {
    BROADCAST,   // للجميع (كانت GLOBAL)
    LOCAL,       // فقط الجيران (للاستخدام المحلي)
    EMERGENCY,   // طوارئ (أولوية)
    DIRECT       // موجهة لشخص محدد
}
