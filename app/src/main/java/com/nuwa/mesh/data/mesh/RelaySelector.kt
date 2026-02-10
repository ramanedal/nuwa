package com.nuwa.mesh.data.mesh

object RelaySelector {

    /**
     * اختيار أفضل العقد لإعادة التوجيه من خلالها بناءً على الطاقة والمسافة.
     */
    fun select(nodes: List<NodePresence>): List<NodePresence> {
        return nodes
            .filter { EnergyPolicy.canRelay(it.status) } // العقدة المتعبة لا تتطوّع
            .sortedBy { it.hopsAway }
            .take(3)
    }
    
    /**
     * هل يجب على هذه العقدة إعادة التوجيه؟
     * قرار ذكي بناءً على عدد الجيران وحالة الطاقة المحلية.
     */
    fun shouldRelay(nodeCount: Int, localStatus: NodeStatus? = null): Boolean {
        // إذا كانت البطارية ضعيفة جداً، لا نشارك في التوجيه إلا للضرورة القصوى
        if (localStatus != null && !EnergyPolicy.canRelay(localStatus)) {
            return false
        }

        return when {
            nodeCount == 0 -> false
            nodeCount <= 2 -> true 
            else -> true
        }
    }
}
