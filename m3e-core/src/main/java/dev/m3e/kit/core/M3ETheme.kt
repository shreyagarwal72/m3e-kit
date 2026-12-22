package dev.m3e.kit.core

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

enum class M3ESeedPalette(val label: String, val seed: Color) {
    INDIGO("Spectra Indigo", Color(0xFF4F6BF6)),
    ROSE("Petal Rose", Color(0xFFD84B78)),
    EMERALD("Zenith Mint", Color(0xFF1B8A6B)),
    AMBER("Warm Amber", Color(0xFFD97706)),
    VIOLET("Soft Violet", Color(0xFF7C4DFF)),
}

private fun buildLightScheme(seed: Color): ColorScheme = lightColorScheme(
    primary = seed,
    onPrimary = Color.White,
    primaryContainer = seed.copy(alpha = 0.16f),
    onPrimaryContainer = Color(0xFF111827),
    secondary = Color(0xFF5A5D72),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE7E8F2),
    onSecondaryContainer = Color(0xFF1B1C28),
    background = Color(0xFFF6F7FB),
    onBackground = Color(0xFF11131C),
    surface = Color(0xFFF6F7FB),
    onSurface = Color(0xFF11131C),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF0F2F8),
    surfaceContainer = Color(0xFFE9ECF4),
    surfaceContainerHigh = Color(0xFFE1E5EF),
    surfaceContainerHighest = Color(0xFFD9DEE9),
)

private fun buildDarkScheme(seed: Color): ColorScheme = darkColorScheme(
    primary = seed,
    onPrimary = Color(0xFF0A0F1F),
    primaryContainer = seed.copy(alpha = 0.24f),
    onPrimaryContainer = Color(0xFFF2F4FF),
    secondary = Color(0xFFC2C5DD),
    onSecondary = Color(0xFF282B3E),
    secondaryContainer = Color(0xFF2B2E40),
    onSecondaryContainer = Color(0xFFE4E6F5),
    background = Color(0xFF0E1016),
    onBackground = Color(0xFFECEEF6),
    surface = Color(0xFF0E1016),
    onSurface = Color(0xFFECEEF6),
    surfaceContainerLowest = Color(0xFF0A0B10),
    surfaceContainerLow = Color(0xFF141720),
    surfaceContainer = Color(0xFF1B1F2B),
    surfaceContainerHigh = Color(0xFF232836),
    surfaceContainerHighest = Color(0xFF2C3243),
)

val M3ETypography = Typography(
    displaySmall = TextStyle(fontSize = 36.sp, lineHeight = 42.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp),
    headlineLarge = TextStyle(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.3).sp),
    titleLarge = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
)

@Composable
fun M3ETheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    seedPalette: M3ESeedPalette = M3ESeedPalette.INDIGO,
    solidIcons: Boolean = true,
    expressiveHeader: Boolean = true,
    hapticsEnabled: Boolean = true,
    bloomEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> buildDarkScheme(seedPalette.seed)
        else -> buildLightScheme(seedPalette.seed)
    }

    CompositionLocalProvider(
        LocalIconStyleSolid provides solidIcons,
        LocalHeaderExpressive provides expressiveHeader,
        LocalHapticsEnabled provides hapticsEnabled,
        LocalBloomEnabled provides bloomEnabled,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = M3ETypography,
            content = content,
        )
    }
}
