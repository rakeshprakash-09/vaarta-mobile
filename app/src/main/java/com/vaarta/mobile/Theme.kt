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
import androidx.compose.animation.core.Easing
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
import kotlin.math.floor

/* "The Specimen Sheet". A printer's specimen page: pale stock, ink text, one press red and one second
   ink, a script strip at the head, mono edition fields. Two voices: Mukta (Ek Type) sets the text in
   Latin and Devanagari, Fragment Mono prints every field the edition carries.
   Contrast, light / dark: Ink 14.2 / 15.2 · Muted 5.1 / 6.0 · press red 4.7 / 5.1 · second ink 5.6 / 7.6
   · OnAccent on Accent 14.2 / 15.2. */
data class Palette(
    val ground: Color, val container: Color, val containerHigh: Color,
    val ink: Color, val muted: Color, val rule: Color, val outline: Color,
    val accent: Color, val onAccent: Color, val accentSoft: Color, val onAccentSoft: Color,
    val second: Color, val danger: Color, val live: Color,
)

private val Light = Palette(
    ground = Color(0xFFEDEEF0), container = Color(0xFFF6F7F8), containerHigh = Color(0xFFDFE2E5),
    ink = Color(0xFF16202A), muted = Color(0xFF5B666F), rule = Color(0xFFC6C9CC), outline = Color(0xFF6C7883),
    accent = Color(0xFF16202A), onAccent = Color(0xFFEDEEF0), accentSoft = Color(0xFFDFE2E5), onAccentSoft = Color(0xFF16202A),
    second = Color(0xFF1F5FA8), danger = Color(0xFFC3331F), live = Color(0xFFC3331F),
)

private val Dark = Palette(
    ground = Color(0xFF0F151B), container = Color(0xFF151C23), containerHigh = Color(0xFF232C35),
    ink = Color(0xFFE7EAEC), muted = Color(0xFF8B959C), rule = Color(0xFF2B343C), outline = Color(0xFF7C8A94),
    accent = Color(0xFFE7EAEC), onAccent = Color(0xFF0F151B), accentSoft = Color(0xFF232C35), onAccentSoft = Color(0xFFE7EAEC),
    second = Color(0xFF7FA9DE), danger = Color(0xFFE4593F), live = Color(0xFFE4593F),
)

private val LocalPalette = staticCompositionLocalOf { Light }

val Ground: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.ground
val Container: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.container
val ContainerHigh: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.containerHigh
val Ink: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.ink
val Muted: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.muted
val Rule: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.rule
val Outline: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.outline
val Accent: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.accent
val OnAccent: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.onAccent
val AccentSoft: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.accentSoft
val OnAccentSoft: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.onAccentSoft
/** The second ink prints the entry numbers and the summary state. It is never on something you press. */
val Second: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.second
/** Press red: the edition line, section labels, the recording stamp, anything destructive. */
val Danger: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.danger
val Live: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.live

// Mukta (Ek Type, OFL, 422 KB) sets Latin and Devanagari text; Fragment Mono (OFL, 122 KB) prints the
// edition fields. Other scripts fall back to the platform Noto faces, as the splash already does.
private fun mukta() = Font(R.font.mukta_regular, FontWeight.Normal)
private fun muktaBold() = Font(R.font.mukta_bold, FontWeight.Bold)
private fun mono() = Font(R.font.fragment_mono, FontWeight.Normal)
private val Sans = FontFamily(mukta(), muktaBold())
private val Mono = FontFamily(mono())

/** The machine's voice: the edition fields, tabular and letter-spaced. */
val Machine = TextStyle(
    fontFamily = Mono, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 17.sp,
    letterSpacing = 0.5.sp, fontFeatureSettings = "tnum",
)

/** The primary key: the only label the specimen shouts. */
val MachineKey = TextStyle(
    fontFamily = Mono, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 20.sp,
    letterSpacing = 0.8.sp,
)

/** The printed total: monumental tabular figures. */
val MachineTotal = TextStyle(
    fontFamily = Mono, fontWeight = FontWeight.Normal, fontSize = 54.sp, lineHeight = 60.sp,
    letterSpacing = (-0.5).sp, fontFeatureSettings = "tnum",
)

val VaartaTypography = Typography(
    displayMedium = MachineTotal,
    headlineMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = (-0.4).sp),
    titleLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 25.sp),
    bodyMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 12.5.sp, lineHeight = 17.sp),
    labelLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = Mono, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 17.sp, letterSpacing = 0.5.sp),
    labelSmall = TextStyle(fontFamily = Mono, fontWeight = FontWeight.Normal, fontSize = 11.5.sp, lineHeight = 16.sp, letterSpacing = 0.3.sp, fontFeatureSettings = "tnum"),
)

private fun scheme(p: Palette, dark: Boolean): ColorScheme = (if (dark) darkColorScheme() else lightColorScheme()).copy(
    primary = p.accent, onPrimary = p.onAccent,
    primaryContainer = p.accentSoft, onPrimaryContainer = p.onAccentSoft,
    secondary = p.second, onSecondary = p.ground,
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

/** Material "emphasized decelerate": things move fast and settle. Used for containers, never for ink. */
val Emphasized = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
/** Material "emphasized accelerate", for exits. */
val EmphasizedExit = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
/** The print head strikes twice: a two-step change, no curve. Ink and rules arrive this way. */
val Steps = Easing { f -> floor(f * 2f) / 2f }

/** Android "Remove animations" (animator scale 0): transitions cut, loops stop. Live level still moves; it's data. */
@Composable
fun motionOn(): Boolean {
    val ctx = LocalContext.current
    return remember(ctx) {
        Settings.Global.getFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }
}
