package com.vaarta.mobile

import android.provider.Settings
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/* Indigo & Haldi. Contrast on white: Ink 17.4 · Indigo 10.0 · Muted 6.3 · HaldiDeep 5.9 · white-on-Indigo 10.0.
   Haldi itself is 2.2:1 on white, so it is a fill only, never text, and only for live state + the logo. */
val Indigo = Color(0xFF2B3990)
val IndigoSoft = Color(0xFFE8EAF6)
val Haldi = Color(0xFFE8A317)
val HaldiDeep = Color(0xFF8A5A00)
val Ink = Color(0xFF151833)
val Muted = Color(0xFF5A5F78)
val Paper = Color(0xFFFFFFFF)
val Tint = Color(0xFFF4F5FB)
val Line = Color(0xFFE3E5EF)
val Danger = Color(0xFFC2410C)

// System face: 0 KB, and the platform Noto fallbacks already cover all 22 scripts.
private val Sans = FontFamily.Default

val VaartaTypography = Typography(
    displayMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Light, fontSize = 56.sp, lineHeight = 60.sp, letterSpacing = (-1.5).sp, fontFeatureSettings = "tnum"),
    headlineMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.6).sp),
    titleLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 25.sp),
    bodyMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 18.sp),
    labelSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.2.sp, fontFeatureSettings = "tnum"),
)

val VaartaScheme = lightColorScheme(
    primary = Indigo,
    onPrimary = Paper,
    primaryContainer = IndigoSoft,
    onPrimaryContainer = Indigo,
    secondary = Haldi,
    onSecondary = Ink,
    secondaryContainer = IndigoSoft,
    onSecondaryContainer = Indigo,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Tint,
    onSurfaceVariant = Muted,
    surfaceContainerLowest = Paper,
    surfaceContainerLow = Tint,
    surfaceContainer = Tint,
    surfaceContainerHigh = Tint,
    surfaceContainerHighest = Line,
    outline = Line,
    outlineVariant = Line,
    error = Danger,
    onError = Paper,
)

/** Android "Remove animations" (animator scale 0): transitions cut, loops stop. Live level still moves; it's data. */
@Composable
fun motionOn(): Boolean {
    val ctx = LocalContext.current
    return remember(ctx) {
        Settings.Global.getFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }
}
