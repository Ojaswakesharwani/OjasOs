package com.ojasos.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class IosSystemPalette(
    val systemGroupedBackground: Color,
    val secondarySystemGroupedBackground: Color,
    val tertiarySystemGroupedBackground: Color,
    val labelPrimary: Color,
    val labelSecondary: Color,
    val labelTertiary: Color,
    val separatorHairline: Color,
    val systemBlue: Color,
    val systemGreen: Color,
    val systemRed: Color,
    val systemOrange: Color,
    val checkboxBorder: Color
)

val LightIosPalette = IosSystemPalette(
    systemGroupedBackground = Color(0xFFF2F2F7),
    secondarySystemGroupedBackground = Color(0xFFFFFFFF),
    tertiarySystemGroupedBackground = Color(0xFFE5E5EA),
    labelPrimary = Color(0xFF000000),
    labelSecondary = Color(0x993C3C43),
    labelTertiary = Color(0x4D3C3C43),
    separatorHairline = Color(0x4A3C3C43),
    systemBlue = Color(0xFF007AFF),
    systemGreen = Color(0xFF34C759),
    systemRed = Color(0xFFFF3B30),
    systemOrange = Color(0xFFFF9500),
    checkboxBorder = Color(0xFFC7C7CC)
)

val DarkIosPalette = IosSystemPalette(
    systemGroupedBackground = Color(0xFF000000),
    secondarySystemGroupedBackground = Color(0xFF1C1C1E),
    tertiarySystemGroupedBackground = Color(0xFF2C2C2E),
    labelPrimary = Color(0xFFFFFFFF),
    labelSecondary = Color(0x99EBEBF5),
    labelTertiary = Color(0x4DEBEBF5),
    separatorHairline = Color(0x99545458),
    systemBlue = Color(0xFF0A84FF),
    systemGreen = Color(0xFF30D158),
    systemRed = Color(0xFFFF453A),
    systemOrange = Color(0xFFFF9F0A),
    checkboxBorder = Color(0xFF48484A)
)

val LocalIosPalette = staticCompositionLocalOf { LightIosPalette }

object OjasColors {
    val palette: IosSystemPalette
        @Composable get() = LocalIosPalette.current

    val CallCanvasDeep = Color(0xFF000000)
    val CallAmbientGlow = Color(0xFF1C1C1E)
    val GlassCardSurface = Color(0xCC1C1C1E)
    val GlassBorder = Color(0x26FFFFFF)
}

val IosTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 42.sp,
        lineHeight = 48.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 25.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.2).sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.2).sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.4.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun OjasOsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkIosPalette else LightIosPalette
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.systemBlue,
            onPrimary = Color.White,
            secondary = palette.systemGreen,
            onSecondary = Color.White,
            background = palette.systemGroupedBackground,
            onBackground = palette.labelPrimary,
            surface = palette.secondarySystemGroupedBackground,
            onSurface = palette.labelPrimary,
            surfaceVariant = palette.tertiarySystemGroupedBackground,
            onSurfaceVariant = palette.labelSecondary,
            outline = palette.separatorHairline,
            error = palette.systemRed
        )
    } else {
        lightColorScheme(
            primary = palette.systemBlue,
            onPrimary = Color.White,
            secondary = palette.systemGreen,
            onSecondary = Color.White,
            background = palette.systemGroupedBackground,
            onBackground = palette.labelPrimary,
            surface = palette.secondarySystemGroupedBackground,
            onSurface = palette.labelPrimary,
            surfaceVariant = palette.tertiarySystemGroupedBackground,
            onSurfaceVariant = palette.labelSecondary,
            outline = palette.separatorHairline,
            error = palette.systemRed
        )
    }

    CompositionLocalProvider(LocalIosPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = IosTypography,
            content = content
        )
    }
}
