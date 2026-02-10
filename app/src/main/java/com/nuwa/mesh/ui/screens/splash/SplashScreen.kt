package com.nuwa.mesh.ui.screens.splash

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nuwa.mesh.R
import androidx.compose.animation.core.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import com.nuwa.mesh.ui.theme.DarkBlue
import com.nuwa.mesh.ui.theme.NuwaWhite
import com.nuwa.mesh.ui.theme.Primary
import com.nuwa.mesh.ui.theme.SoftGrayBlue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onFinished: () -> Unit
){
    val scale = remember { Animatable(0f) }
    val alphaLogo = remember { Animatable(0f) }
    val alphaText = remember { Animatable(0f) }

    // الحلقة تبدأ كبيرة جداً (4 أضعاف الحجم)
    val ringScale = remember { Animatable(4f) }
    val ringAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // 1. حركة الحلقة: تصغر من 4 إلى 0 (نقطة)
        launch {
            ringAlpha.snapTo(0.8f) // تظهر فوراً
            ringScale.animateTo(
                targetValue = 0f, // الهدف هو النقطة صفر
                animationSpec = tween(1000, easing = CubicBezierEasing(0.4f, 0.0f, 0.2f, 1f))
            )
            // بمجرد وصولها للصفر، نخفيها تماماً
            ringAlpha.snapTo(0f)
        }

        // 2. ظهور اللوجو: يبدأ "بالضبط" لحظة وصول الحلقة للمركز
        launch {
            delay(700) // ننتظر الحلقة وهي بتقترب من المركز (أقل من وقت الأنيميشن بشوي)

            alphaLogo.animateTo(1f, tween(300)) // يظهر اللوجو
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }

        // 3. النصوص
        launch {
            delay(1600)
            alphaText.animateTo(1f, tween(800))
        }

        delay(3500)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBlue),
        contentAlignment = Alignment.Center
    ) {
        // حلقة الضوء (تنكمش لنقطة)
        Box(
            modifier = Modifier
                .size(200.dp)
                .offset(y = -18.dp)
                .scale(ringScale.value)
                .alpha(ringAlpha.value)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Primary,
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(id = R.drawable.nuwa_logo),
                contentDescription = "NUWA Logo",
                modifier = Modifier
                    .size(200.dp)
                    .scale(scale.value)
                    .alpha(alphaLogo.value)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(alphaText.value)
            ) {
                Text(
                    text = "NUWA",
                    color = NuwaWhite,
                    style = MaterialTheme.typography.displayLarge,
                )
                Text(
                    text = "Offline Communication",
                    color = SoftGrayBlue,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}
