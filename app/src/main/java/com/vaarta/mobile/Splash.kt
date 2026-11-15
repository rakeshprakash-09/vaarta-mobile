package com.vaarta.mobile

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.abs

/** Deterministic 0..1 noise (murmur3 finaliser), so the letter field is the same on every launch. */
private fun noise(i: Int, k: Int): Float {
    var h = i * -0x61c88647 + k * -0x7a143589
    h = (h xor (h ushr 16)) * -0x7a143595
    h = (h xor (h ushr 13)) * -0x3d4d51cb
    h = h xor (h ushr 16)
    return (h ushr 8) / 16777216f
}

/**
 * "Ka" in each of India's 12 scripts, one entry per script so no script outweighs another:
 * Devanagari, Bengali-Assamese, Gurmukhi, Gujarati, Odia, Tamil, Telugu, Kannada, Malayalam,
 * Perso-Arabic (Urdu, Kashmiri, Sindhi), Ol Chiki (Santali), Meetei Mayek (Manipuri).
 * Deliberately wider than the transcription picker: the splash is about India's languages.
 */
internal val SCRIPT_KA = listOf("क", "ক", "ਕ", "ક", "କ", "க", "క", "ಕ", "ക", "ک", "ᱠ", "ꯀ")

/** Cold-start splash: the name in the centre, on a field of one letter from each Indian script. */
@Composable
fun Splash(onDone: () -> Unit) {
    val motion = motionOn()
    val shown = remember { Animatable(if (motion) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (motion) shown.animateTo(1f, tween(650, easing = Emphasized))
        delay(450)
        onDone()
    }
    val ink = Ink
    val mark = Accent
    Box(Modifier.fillMaxSize().background(Ground), contentAlignment = Alignment.Center) {
        BoxWithConstraints(Modifier.fillMaxSize().clearAndSetSemantics { }) {
            val cols = 5
            val cell = maxWidth / cols
            val rows = (maxHeight / cell).toInt() + 1
            for (r in 0 until rows) for (c in 0 until cols) {
                val i = r * cols + c
                val cx = cell * (c + 0.5f) + cell * (noise(i, 1) - 0.5f) * 0.36f
                val cy = cell * (r + 0.5f) + cell * (noise(i, 2) - 0.5f) * 0.36f
                // Keep a clear band around the name.
                if (abs((cy - maxHeight / 2).value) < 44 && abs((cx - maxWidth / 2).value) < maxWidth.value * 0.36f) continue
                // One orange letter per run of 12, a different script each run, so no script gets more colour.
                val accent = i % SCRIPT_KA.size == (i / SCRIPT_KA.size * 5 + 5) % SCRIPT_KA.size   // first run: Tamil
                val base = if (accent) 0.55f else 0.10f + noise(i, 4) * 0.06f
                // Letters arrive one after another, then hold.
                val a = ((shown.value * 1.7f) - noise(i, 5) * 0.7f).coerceIn(0f, 1f)
                Box(Modifier.offset(cx - cell / 2, cy - cell / 2).size(cell), contentAlignment = Alignment.Center) {
                    Text(
                        SCRIPT_KA[i % SCRIPT_KA.size],   // reading order: 12 letters over 5 columns, so rows never line up
                        color = (if (accent) mark else ink).copy(alpha = base * a),
                        fontSize = (20 + noise(i, 6) * 24).sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                alpha = shown.value
                translationY = (1f - shown.value) * 12.dp.toPx()
            },
        ) {
            Text(
                "Vaarta",
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 48.sp, letterSpacing = (-1).sp),
                color = ink,
            )
            // The head rule under the name, the way a specimen sheet rules off its title.
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(Modifier.width(104.dp), color = ink.copy(alpha = 0.45f))
            Spacer(Modifier.height(3.dp))
            HorizontalDivider(Modifier.width(104.dp), color = ink.copy(alpha = 0.45f))
        }
    }
}
