package com.example.caixadafeirinha.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import com.example.caixadafeirinha.domain.enumClass.ThemeMode
import com.example.caixadafeirinha.domain.model.AppSettings

private val DarkScheme = darkColorScheme(
    primary = PurpleAccent,
    onPrimary = Color.White,
    secondary = Lilac,
    background = PurpleBg,
    onBackground = Color.White,
    surface = PurpleCard,
    onSurface = Color.White,
    surfaceVariant = PurpleCardHigh,
    onSurfaceVariant = TextSecondary,
    outline = PurpleBorder,
    error = DarkRed
)

private val LightScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    secondary = PurpleSecondary,
    background = LightBg,
    onBackground = LightText,
    surface = LightCard,
    onSurface = LightText,
    surfaceVariant = LightCardHigh,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    error = LightError
)

private val SunScheme = lightColorScheme(
    primary = SunPrimary,
    onPrimary = Color.White,
    secondary = PurplePrimary,
    background = SunBg,
    onBackground = SunText,
    surface = SunBg,
    onSurface = SunText,
    surfaceVariant = SunCardHigh,
    onSurfaceVariant = SunTextSecondary,
    outline = SunBorder,
    error = SunError
)

@Immutable
data class AppColors(
    val success: Color,
    val danger: Color,
    val gold: Color,
    val bgTop: Color,
    val bgBottom: Color
)

private val DarkAppColors = AppColors(DarkGreen, DarkRed, DarkGold, PurpleBgTop, PurpleBg)
private val LightAppColors = AppColors(LightGreen, LightError, LightGold, LightBgTop, LightBg)
private val SunAppColors = AppColors(SunGreen, SunError, SunGold, SunBg, SunBg)

val LocalAppColors = staticCompositionLocalOf { DarkAppColors }

val LocalPrivacyMode = staticCompositionLocalOf { false }

@Composable
fun appBackgroundBrush(): Brush {
    val c = LocalAppColors.current
    return Brush.verticalGradient(listOf(c.bgTop, c.bgBottom))
}

private val AppTypography = Typography(
    labelSmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 20.sp),
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold)
)

@Composable
fun CaixaTheme(
    settings: AppSettings = AppSettings(),
    content: @Composable () -> Unit
) {
    val scheme = when (settings.themeMode) {
        ThemeMode.DARK -> DarkScheme
        ThemeMode.LIGHT -> LightScheme
        ThemeMode.SUN -> SunScheme
    }
    val appColors = when (settings.themeMode) {
        ThemeMode.DARK -> DarkAppColors
        ThemeMode.LIGHT -> LightAppColors
        ThemeMode.SUN -> SunAppColors
    }
    val base = LocalDensity.current
    val scaledDensity = remember(base, settings.fontScale) {
        Density(base.density, base.fontScale * settings.fontScale)
    }

    CompositionLocalProvider(
        LocalDensity provides scaledDensity,
        LocalPrivacyMode provides settings.privacyMode,
        LocalAppColors provides appColors
    ) {
        MaterialTheme(colorScheme = scheme, typography = AppTypography, content = content)
    }
}