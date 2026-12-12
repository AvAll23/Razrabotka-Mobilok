package com.example.pz8_muchin_pr25106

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
    primary = Color(0xFF7652C8), secondary = Color(0xFF9A7BE0),
    tertiary = Color(0xFFCE8BCB), background = Color(0xFFF8F6FC),
    surface = Color(0xFFFFFFFF), surfaceVariant = Color(0xFFEDE7F8),
    onBackground = Color(0xFF24202D), onSurfaceVariant = Color(0xFF514866)
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFFC6AEFF), secondary = Color(0xFFB69AEF),
    tertiary = Color(0xFFE4A9D9), background = Color(0xFF17131F),
    surface = Color(0xFF211B2C), surfaceVariant = Color(0xFF352B46),
    onBackground = Color(0xFFF2ECFA), onSurfaceVariant = Color(0xFFE0D4F5)
)
private val AppTypography = Typography(
    headlineLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold,
        fontSize = 32.sp, letterSpacing = (-0.5).sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 18.sp, letterSpacing = 0.2.sp)
)
@Composable
fun DayClockTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography, content = content)
}
