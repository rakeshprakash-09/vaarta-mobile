package com.vaarta.mobile

import android.app.Activity
import android.content.res.Configuration
import android.provider.Settings
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/* Graphite & Orange. Grey everywhere; orange only on what you can press (Record, Stop, Save, switches)
   and on "Summary ready". Contrast, light / dark: Ink on Ground 16.9 / 15.4 · Muted 8.8 / 10.9 ·
   Orange on Ground 5.6 / 10.9 · OnOrange on Orange 6.0 / 7.7. */
data class Palette(
    val ground: Color, val container: Color, val containerHigh: Color,
    val ink: Color, val muted: Color, val rule: Color, val outline: Color,
    val orange: Color, val onOrange: Color, val orangeSoft: Color, val onOrangeSoft: Color,
    val danger: Color, val live: Color,
)

private val Light = Palette(
    ground = Color(0xFFF7F8F9), container = Color(0xFFECEEF0), containerHigh = Color(0xFFE2E2E6),
    ink = Color(0xFF1B1C1E), muted = Color(0xFF45474A), rule = Color(0xFFE0E2E5), outline = Color(0xFF75777A),
    orange = Color(0xFFA6470A), onOrange = Color(0xFFFFFFFF), orangeSoft = Color(0xFFFFDBC9), onOrangeSoft = Color(0xFF351000),
    danger = Color(0xFFBA1A1A), live = Color(0xFFBA1A1A),
)

private val Dark = Palette(
    ground = Color(0xFF121314), container = Color(0xFF1E2022), containerHigh = Color(0xFF3A3C3F),
    ink = Color(0xFFE3E3E5), muted = Color(0xFFC5C6C9), rule = Color(0xFF2E3033), outline = Color(0xFF8F9194),
    orange = Color(0xFFFFB68A), onOrange = Color(0xFF552100), orangeSoft = Color(0xFF7A3000), onOrangeSoft = Color(0xFFFFDBC9),
    danger = Color(0xFFFFB4AB), live = Color(0xFFFFB4AB),
)

private val LocalPalette = staticCompositionLocalOf { Light }

val Ground: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.ground
val Container: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.container
val ContainerHigh: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.containerHigh
val Ink: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.ink
val Muted: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.muted
val Rule: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.rule
val Outline: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.outline
val Orange: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.orange
val OnOrange: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.onOrange
val Danger: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.danger
/** Recording dot. Red, not orange: orange means "press me", the dot means "mic is on". */
val Live: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.live

// Wix Madefor Text, one variable file (155 KB). Indic scripts fall back to the platform Noto faces.
@OptIn(ExperimentalTextApi::class)
private fun wix(w: Int) = Font(R.font.wix_madefor_text, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))
private val Sans = FontFamily(wix(400), wix(500), wix(600), wix(700))

val VaartaTypography = Typography(
    displayMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 56.sp, lineHeight = 62.sp, letterSpacing = (-1).sp, fontFeatureSettings = "tnum"),
    headlineMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = (-0.3).sp),
    titleLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 25.sp),
    bodyMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp),
    labelSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, fontFeatureSettings = "tnum"),
)

private fun scheme(p: Palette, dark: Boolean): ColorScheme = (if (dark) darkColorScheme() else lightColorScheme()).copy(
    primary = p.orange, onPrimary = p.onOrange,
    primaryContainer = p.orangeSoft, onPrimaryContainer = p.onOrangeSoft,
    secondary = p.ink, onSecondary = p.ground,
    secondaryContainer = p.containerHigh, onSecondaryContainer = p.ink,
    background = p.ground, onBackground = p.ink,
    surface = p.ground, onSurface = p.ink,
    surfaceVariant = p.container, onSurfaceVariant = p.muted,
    surfaceContainerLowest = p.ground, surfaceContainerLow = p.container, surfaceContainer = p.container,
    surfaceContainerHigh = p.container, surfaceContainerHighest = p.containerHigh,
    outline = p.outline, outlineVariant = p.rule,
    error = p.danger, onError = p.ground,
)

/** "system", "light" or "dark". Set from Settings; MainActivity loads it at start. */
var themeMode by mutableStateOf("system")

/** Light or dark follows the Settings choice, which defaults to the phone. */
@Composable
fun VaartaTheme(content: @Composable () -> Unit) {
    val dark = when (themeMode) { "dark" -> true; "light" -> false; else -> isSystemInDarkTheme() }
    val p = if (dark) Dark else Light
    // Re-resolve night-qualified resources (the logo) against the chosen mode, not the phone's.
    val base = LocalContext.current
    val cfg = remember(base, dark) {
        Configuration(base.resources.configuration).apply {
            uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                if (dark) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
        }
    }
    // Wrap, don't replace: Compose finds the Activity (result registry, back dispatcher) by walking baseContext.
    val ctx = remember(base, cfg) {
        val res = base.createConfigurationContext(cfg).resources
        object : android.content.ContextWrapper(base) { override fun getResources() = res }
    }
    val view = LocalView.current
    SideEffect {
        val w = (base as? Activity)?.window ?: return@SideEffect
        w.statusBarColor = p.ground.toArgb()
        w.navigationBarColor = p.ground.toArgb()
        WindowCompat.getInsetsController(w, view).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
    CompositionLocalProvider(LocalPalette provides p, LocalContext provides ctx, LocalConfiguration provides cfg) {
        MaterialTheme(colorScheme = remember(dark) { scheme(p, dark) }, typography = VaartaTypography, content = content)
    }
}

/** Material "emphasized decelerate": things arrive fast and settle. Every entrance uses it. */
val Emphasized = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
/** Material "emphasized accelerate", for exits. */
val EmphasizedExit = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

/** Android "Remove animations" (animator scale 0): transitions cut, loops stop. Live level still moves; it's data. */
@Composable
fun motionOn(): Boolean {
    val ctx = LocalContext.current
    return remember(ctx) {
        Settings.Global.getFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }
}
