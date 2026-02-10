package com.nuwa.mesh.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.nuwa.mesh.R

// 1. تعريف عائلة الخط وربط كل ملف بوزنه الصحيح
val Montserrat = FontFamily(
    Font(R.font.montserrat_thin, FontWeight.Thin),           // 100
    Font(R.font.montserrat_light, FontWeight.Light),         // 300 (الجديد)
    Font(R.font.montserrat_regular, FontWeight.Normal),      // 400 (الجديد)
    Font(R.font.montserrat_medium, FontWeight.Medium),       // 500
    Font(R.font.montserrat_semibold, FontWeight.SemiBold),   // 600
    Font(R.font.montserrat_bold, FontWeight.Bold),           // 700
    Font(R.font.montserrat_extrabold, FontWeight.ExtraBold)  // 800
)
val Typography = Typography(
    // للعناوين الضخمة
    displayLarge = TextStyle(
        fontFamily = Montserrat,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 32.sp
    ),
    // للعناوين الرئيسية
    titleLarge = TextStyle(
        fontFamily = Montserrat,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp
    ),
    // للعناوين الفرعية
    titleMedium = TextStyle(
        fontFamily = Montserrat,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp
    ),
    // للنصوص العادية
    bodyLarge = TextStyle(
        fontFamily = Montserrat,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp
    ),
    // للأزرار أو النصوص البارزة قليلاً
    labelLarge = TextStyle(
        fontFamily = Montserrat,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp
    ),

    // --- الإضافات الجديدة ---

    // ليبل ميديم (حجم 12 وميديم)
    labelMedium = TextStyle(
        fontFamily = Montserrat,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp
    ),

    // ليبل سمول (حجم 10 وريجيولر)
    labelSmall = TextStyle(
        fontFamily = Montserrat,
        fontWeight = FontWeight.Normal, // ريجيولر هو Normal برمجياً
        fontSize = 10.sp
    )
)