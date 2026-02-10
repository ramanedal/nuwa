/**
 * ملف: MeshViewModel.kt
 * الوظيفة: محرك الواجهة الرسومية للشبكة (Mesh Visualizer Engine).
 * طريقة العمل:
 * - يعمل كحلقة وصل بين سجل العقد (NodeRegistry) وواجهة المستخدم (Compose Canvas).
 * - يقوم بتحديث قائمة العقد النشطة بشكل دوري لإظهار التغييرات الحية في الشبكة.
 * - يحسب حالة كل عقدة (لونها وحجمها) بناءً على درجات الثقة والنشاط.
 */
package com.nuwa.mesh.ui.screens.home

import androidx.lifecycle.ViewModel
import com.nuwa.mesh.data.mesh.NodePresence
import com.nuwa.mesh.data.mesh.NodeRegistry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MeshViewModel : ViewModel() {

    private val _nodes = MutableStateFlow<List<NodePresence>>(emptyList())
    val nodes: StateFlow<List<NodePresence>> = _nodes.asStateFlow()

    /**
     * تحديث قائمة العقد من السجل الحقيقي.
     */
    fun refresh() {
        _nodes.value = NodeRegistry.getAliveNodes()
    }
}
