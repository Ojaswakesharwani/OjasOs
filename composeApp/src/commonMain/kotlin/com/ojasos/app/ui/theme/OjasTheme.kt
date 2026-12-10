package com.ojasos.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object OjasColors {
    val CanvasBackground = Color(0xFFF7F5F0)
    val ElevatedSurface = Color(0xFFFFFFFF)
    val HairlineBorder = Color(0xFFE8E4DC)
    val SecondarySurface = Color(0xFFEFECE6)
    val PrimaryInk = Color(0xFF1C1C1E)
    val SecondaryInk = Color(0xFF6E6E73)
    val AccentPrimary = Color(0xFFC85A32)
    val AccentSuccess = Color(0xFF2A5C43)
    val AccentDanger = Color(0xFFB83A3A)

    val CallCanvasDeep = Color(0xFF0F1115)
    val CallAmbientGlow = Color(0xFF261B16)
    val GlassCardSurface = Color(0xC71C1F26)
    val GlassBorder = Color(0x1FFFFFFF)
}

private val LightColorScheme = lightColorScheme(
    primary = OjasColors.AccentPrimary,
    onPrimary = Color.White,
    secondary = OjasColors.AccentSuccess,
    onSecondary = Color.White,
    background = OjasColors.CanvasBackground,
    onBackground = OjasColors.PrimaryInk,
    surface = OjasColors.ElevatedSurface,
    onSurface = OjasColors.PrimaryInk,
    surfaceVariant = OjasColors.SecondarySurface,
    onSurfaceVariant = OjasColors.SecondaryInk,
    outline = OjasColors.HairlineBorder,
    error = OjasColors.AccentDanger
)

val OjasTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    )
)

@Composable
fun OjasOsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = OjasTypography,
        content = content
    )
}
