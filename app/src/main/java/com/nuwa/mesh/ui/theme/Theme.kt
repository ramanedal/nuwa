package com.nuwa.mesh.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
private val DarkColorScheme = darkColorScheme(
    primary = Primary,
    secondary = Secondary,
    tertiary = Purple,
    background = NuwaDark,
    surface = DarkBlue,
    onPrimary = NuwaWhite,
    onSecondary = SoftGrayBlue,
    onBackground = NuwaWhite,
    onSurface = FadedBlue,
    error = NuwaRed
)

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    secondary = Secondary,
    tertiary = Purple,
    background = NuwaWhite,
    surface = SoftGrayBlue.copy(alpha = 0.2f),
    onPrimary = NuwaWhite,
    onSecondary = NuwaWhite,
    onBackground = DarkBlue,
    onSurface = DarkBlue,
    error = NuwaRed
)

@Composable
fun NUWATheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}