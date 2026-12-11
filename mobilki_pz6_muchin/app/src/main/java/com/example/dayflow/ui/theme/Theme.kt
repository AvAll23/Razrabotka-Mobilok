package com.example.dayflow.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val LightColors = lightColorScheme(
    primary = Color(0xFF6A1BCE),
    onPrimary = Color.White,
    secondary = Color(0xFF625B71),
    onSecondary = Color.White,
    tertiary = Color(0xFF76558F),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF19161F),
    surface = Color(0xFFF7F5FA),
    onSurface = Color(0xFF19161F),
    surfaceVariant = Color(0xFFECE8F1),
    onSurfaceVariant = Color(0xFF625D68)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFD0B5FF),
    onPrimary = Color(0xFF3B087C),
    secondary = Color(0xFFCBC2D8),
    onSecondary = Color(0xFF332D3D),
    tertiary = Color(0xFFE2B9F2),
    background = Color(0xFF17151B),
    onBackground = Color(0xFFF0ECF4),
    surface = Color(0xFF24212A),
    onSurface = Color(0xFFF0ECF4),
    surfaceVariant = Color(0xFF494451),
    onSurfaceVariant = Color(0xFFCAC3D1)
)

// Небольшая собственная настройка типографики вместо стандартной.
private val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 16.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontSize = 13.sp
    )
)

@Composable
fun DayflowTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
