package com.tuanfeng.bus.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LightColors = lightColorScheme(
    primary = Color(0xFF1565C0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7E8FF),
    onPrimaryContainer = Color(0xFF004493),
    secondary = Color(0xFF00897B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC4E9E3),
    onSecondaryContainer = Color(0xFF00695C),
    tertiary = Color(0xFFF4911E),
    onTertiary = Color(0xFF3F2400),
    tertiaryContainer = Color(0xFFFFDDB0),
    onTertiaryContainer = Color(0xFF6B3D00),
    background = Color(0xFFF6F8FC),
    onBackground = Color(0xFF101828),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF101828),
    surfaceVariant = Color(0xFFE7EEF7),
    onSurfaceVariant = Color(0xFF44546B),
    outline = Color(0xFFCAD6E5),
    error = Color(0xFFC62828),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8AB4F8),
    onPrimary = Color(0xFF082B5B),
    primaryContainer = Color(0xFF144184),
    onPrimaryContainer = Color(0xFFD7E8FF),
    secondary = Color(0xFF6FD6C7),
    onSecondary = Color(0xFF003732),
    secondaryContainer = Color(0xFF0A514A),
    onSecondaryContainer = Color(0xFFC4E9E3),
    tertiary = Color(0xFFFFB95C),
    onTertiary = Color(0xFF4A2A00),
    tertiaryContainer = Color(0xFF714200),
    onTertiaryContainer = Color(0xFFFFDDB0),
    background = Color(0xFF0B1220),
    onBackground = Color(0xFFE8EDF6),
    surface = Color(0xFF141D2E),
    onSurface = Color(0xFFE8EDF6),
    surfaceVariant = Color(0xFF223047),
    onSurfaceVariant = Color(0xFFB3C2D6),
    outline = Color(0xFF40536E),
    error = Color(0xFFFF8A80),
)

private val AppTypography = Typography(
    displayLarge = TextStyle(fontSize = 34.sp, fontWeight = FontWeight.Bold, lineHeight = 42.sp),
    headlineLarge = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold, lineHeight = 36.sp),
    headlineMedium = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.SemiBold, lineHeight = 30.sp),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, lineHeight = 28.sp),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, lineHeight = 24.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun TuanfengBusTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
