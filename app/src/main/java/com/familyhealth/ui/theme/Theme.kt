package com.familyhealth.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val AppTypography = Typography(
    displaySmall = TextStyle(fontWeight = FontWeight.Light, fontSize = 36.sp, lineHeight = 44.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 36.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp),
)

private val WarmLightColors = lightColorScheme(
    primary = Color(0xFF7B61FF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE9FF),
    onPrimaryContainer = Color(0xFF3D00E0),
    secondary = Color(0xFFFF6B9D),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE4EE),
    onSecondaryContainer = Color(0xFF8B0038),
    tertiary = Color(0xFF00BCD4),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0F7FA),
    onTertiaryContainer = Color(0xFF006064),
    background = Color(0xFFFFF8F5),
    onBackground = Color(0xFF1A1020),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1020),
    surfaceVariant = Color(0xFFF5F0FF),
    onSurfaceVariant = Color(0xFF6B6578),
    error = Color(0xFFE53E3E),
    onError = Color.White,
)

private val WarmDarkColors = darkColorScheme(
    primary = Color(0xFFB8AAFF),
    onPrimary = Color(0xFF2D00B3),
    primaryContainer = Color(0xFF4A2FCC),
    onPrimaryContainer = Color(0xFFEDE9FF),
    secondary = Color(0xFFFFABC8),
    onSecondary = Color(0xFF5C0026),
    secondaryContainer = Color(0xFF880040),
    onSecondaryContainer = Color(0xFFFFD9E4),
    background = Color(0xFF12101A),
    onBackground = Color(0xFFEAE5F0),
    surface = Color(0xFF1E1A2E),
    onSurface = Color(0xFFEAE5F0),
    error = Color(0xFFFF6B6B),
    onError = Color.White,
)

@Composable
fun FamilyHealthTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) WarmDarkColors else WarmLightColors
    MaterialTheme(colorScheme = colors, typography = AppTypography, content = content)
}