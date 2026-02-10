/**
 * ملف: MeshMap.kt
 * الوظيفة: رسم الخريطة التفاعلية للشبكة (Visualizer UI).
 * طريقة العمل:
 * - يستخدم Compose Canvas لرسم العقد (Nodes) كدوائر ملونة.
 * - يوزع العقد بشكل دائري حول المركز لتمثيل الشبكة اللامركزية.
 * - القواعد البصرية:
 *    - اللون: يعكس درجة الثقة (أخضر للموثوق، أحمر للمشبوه).
 *    - الحجم: يعكس نشاط العقدة ( seenCount).
 *    - الموقع: تمثيل رمزي للمحيط الحيوي للجهاز.
 */
package com.nuwa.mesh.ui.screens.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.nuwa.mesh.data.mesh.NodePresence
import com.nuwa.mesh.data.mesh.TrustEvaluator
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MeshMap(nodes: List<NodePresence>) {

    // تأثير وميض بسيط للشبكة
    val infiniteTransition = rememberInfiniteTransition(label = "mesh_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "pulse"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2, size.height / 2)
        
        // رسم العقد
        nodes.forEachIndexed { index, node ->
            val angle = (2 * Math.PI / nodes.size.coerceAtLeast(1)) * index
            val radius = 250f // نصف قطر الدائرة التي تتوزع عليها العقد

            val x = center.x + (radius * cos(angle)).toFloat()
            val y = center.y + (radius * sin(angle)).toFloat()

            val trust = TrustEvaluator.score(node)
            val color = when {
                trust > 0.75f -> Color(0xFF4CAF50) // أخضر (موثوق جداً)
                trust > 0.4f  -> Color(0xFFFFC107) // أصفر (محايد/متوسط)
                else          -> Color(0xFFF44336) // أحمر (ضعيف الثقة)
            }

            // رسم العقدة
            drawCircle(
                color = color.copy(alpha = pulseAlpha),
                radius = (25f + node.seenCount).coerceAtMost(50f),
                center = Offset(x, y)
            )
            
            // رسم خط بسيط للمركز (اختياري)
            drawLine(
                color = color.copy(alpha = 0.2f),
                start = center,
                end = Offset(x, y),
                strokeWidth = 2f
            )
        }
        
        // رسم عقدتي (المركز)
        drawCircle(
            color = Color(0xFF00B0FF), // اللون الخاص بـ NUWA
            radius = 35f,
            center = center
        )
    }
}
