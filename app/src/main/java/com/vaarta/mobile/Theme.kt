package com.vaarta.mobile

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.provider.Settings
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
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import kotlin.math.floor

/* "Inland Letter". Every meeting is a letter: pale blue paper, blue printed ink, a white stamp that carries
   the language, a round postmark that carries the date and length, and one red for what is live.
   Blue ink is the key: everything you can press and every stamp mark. Red prints only live and destructive.
   Contrast on the ground, light / dark: Ink 12.4 / 14.9 · Muted 5.4 / 6.9 · Blue ink 7.7 / 8.9 · Red 4.6 / 5.9
   · OnAccent on Accent 10.1 / 8.9 · Blue on the stamp 9.6 / 7.5. */
data class Palette(
    val ground: Color, val container: Color, val containerHigh: Color,
    val ink: Color, val muted: Color, val rule: Color, val outline: Color,
    val accent: Color, val onAccent: Color, val accentSoft: Color, val onAccentSoft: Color,
    val second: Color, val danger: Color, val live: Color, val stamp: Color, val onStamp: Color,
)

private val Light = Palette(
    ground = Color(0xFFD3E3EC), container = Color(0xFFE6EFF4), containerHigh = Color(0xFFC3D6E1),
    ink = Color(0xFF132036), muted = Color(0xFF465A70), rule = Color(0xFFA9C0CF), outline = Color(0xFF6F869A),
    accent = Color(0xFF23407A), onAccent = Color(0xFFFFFFFF), accentSoft = Color(0xFF23407A), onAccentSoft = Color(0xFFFFFFFF),
    second = Color(0xFF23407A), danger = Color(0xFFB8301F), live = Color(0xFFB8301F), stamp = Color(0xFFF7FAFC), onStamp = Color(0xFF23407A),
)

private val Dark = Palette(
    ground = Color(0xFF0E1824), container = Color(0xFF15222F), containerHigh = Color(0xFF1F3042),
    ink = Color(0xFFE3ECF2), muted = Color(0xFF93A3B4), rule = Color(0xFF253546), outline = Color(0xFF5F7488),
    accent = Color(0xFF9DB8E8), onAccent = Color(0xFF0E1824), accentSoft = Color(0xFF9DB8E8), onAccentSoft = Color(0xFF0E1824),
    second = Color(0xFF9DB8E8), danger = Color(0xFFF06A5C), live = Color(0xFFF06A5C), stamp = Color(0xFFB9CBDD), onStamp = Color(0xFF1B3263),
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
/** Blue ink for marks that are not pressed: the stamp letter, the postmark, section heads. */
val Second: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.second
/** Postmark red: anything destructive. */
val Danger: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.danger
/** Postmark red: the mic is on. */
val Live: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.live
/** The white stamp paper. */
val Stamp: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.stamp
/** The stamp's printed letter. The stamp stays pale in dark too, so this stays dark blue. */
val OnStamp: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.onStamp

/** The system sans (Roboto, with the platform Noto faces for every Indian script) sets titles, labels, figures. */
private val Sans = FontFamily.Default

/**
 * The letter voice: Tiro (Tiro Typeworks, OFL). Tiro Devanagari Hindi carries Latin and Devanagari, Tiro Tamil
 * carries Tamil, and every other script takes the system serif (Noto Serif). Regular only; never bold it.
 * shortcut: Android 8–9 has no custom fallback chain, so Tamil there uses the system face; fine at minSdk 26.
 */
private fun letterFamily(ctx: Context): FontFamily {
    if (Build.VERSION.SDK_INT < 29) return FontFamily(Font(R.font.tiro_devanagari))
    fun fam(id: Int) = android.graphics.fonts.FontFamily.Builder(android.graphics.fonts.Font.Builder(ctx.resources, id).build()).build()
    val tf = android.graphics.Typeface.CustomFallbackBuilder(fam(R.font.tiro_devanagari))
        .addCustomFallback(fam(R.font.tiro_tamil))
        .setSystemFallback("serif")
        .build()
    return FontFamily(androidx.compose.ui.text.font.Typeface(tf))
}

/** Field labels: short, tabular, lightly tracked. Dates, lengths, the recording state. */
val Label = TextStyle(
    fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 12.5.sp, lineHeight = 17.sp,
    letterSpacing = 0.6.sp, fontFeatureSettings = "tnum",
)

/** The label on a key: Record, Stop, Save. */
val LabelKey = TextStyle(
    fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 20.sp,
    letterSpacing = 0.2.sp,
)

/** The recording timer: the letter's length, set like the postmark figures: semibold, tabular. */
val Total = TextStyle(
    fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 56.sp, lineHeight = 62.sp,
    letterSpacing = (-0.5).sp, fontFeatureSettings = "tnum",
)

private fun typography(letter: FontFamily) = Typography(
    displayMedium = Total,
    headlineMedium = TextStyle(fontFamily = letter, fontWeight = FontWeight.Normal, fontSize = 30.sp, lineHeight = 36.sp),
    titleLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 21.sp),
    bodyLarge = TextStyle(fontFamily = letter, fontWeight = FontWeight.Normal, fontSize = 17.sp, lineHeight = 27.sp),
    bodyMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 1.sp),
    labelSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 11.5.sp, lineHeight = 15.sp, letterSpacing = 0.3.sp, fontFeatureSettings = "tnum"),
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
    val type = remember(base) { typography(letterFamily(base)) }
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
        MaterialTheme(colorScheme = remember(dark) { scheme(p, dark) }, typography = type, content = content)
    }
}

/** Material "emphasized decelerate": things move fast and settle. Used for containers and the postmark. */
val Emphasized = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
/** Material "emphasized accelerate", for exits. */
val EmphasizedExit = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
/** A stamp is pressed, not slid: a two-step change, no curve. Stamps and new text arrive this way. */
val Steps = Easing { f -> floor(f * 2f) / 2f }

/** Android "Remove animations" (animator scale 0): transitions cut, loops stop. Live level still moves; it's data. */
@Composable
fun motionOn(): Boolean {
    val ctx = LocalContext.current
    return remember(ctx) {
        Settings.Global.getFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }
}
