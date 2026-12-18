package com.example.vpnapp.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val GraphiteBg = Color(0xFF0D0F10)
val GraphiteCard = Color(0xFF16191D)
val GraphiteBorder = Color(0xFF252A30)
val NeonGreen = Color(0xFF39FF14)
val NeonGreenText = Color(0xFF061405)
val TextPrimary = Color(0xFFF3F5F7)
val TextSecondary = Color(0xFF8E96A0)
val ErrorCoral = Color(0xFFFF5A5F)

private val VpnDarkScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = NeonGreenText,
    background = GraphiteBg,
    onBackground = TextPrimary,
    surface = GraphiteCard,
    onSurface = TextPrimary,
    outline = GraphiteBorder,
    error = ErrorCoral
)

val PremiumTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        letterSpacing = (-0.5).sp,
        color = TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        letterSpacing = 0.1.sp,
        color = TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = TextPrimary
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 0.4.sp,
        color = TextSecondary
    )
)

@Composable
fun VpnTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VpnDarkScheme,
        typography = PremiumTypography,
        content = content
    )
}
