package com.vaarta.mobile

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.floor

/**
 * "Ka" in each of India's 12 scripts, one entry per script so no script outweighs another:
 * Devanagari, Bengali-Assamese, Gurmukhi, Gujarati, Odia, Tamil, Telugu, Kannada, Malayalam,
 * Perso-Arabic (Urdu, Kashmiri, Sindhi), Ol Chiki (Santali), Meetei Mayek (Manipuri).
 * Deliberately wider than the transcription picker: the splash is about India's languages.
 */
internal val SCRIPT_KA = listOf("क", "ক", "ਕ", "ક", "କ", "க", "క", "ಕ", "ക", "ک", "ᱠ", "ꯀ")

private const val STAMP_GAP = 50     // ms between stamps
private const val STAMP_MS = 160     // one stamp, two steps
private const val MARK_AT = 700      // the postmark lands after the sheet is down
private const val MARK_MS = 300
private const val RUN_MS = MARK_AT + MARK_MS

/** Cold-start splash: a sheet of twelve stamps, one "ka" per script, then today's postmark lands on it. */
@Composable
fun Splash(onDone: () -> Unit) {
    val motion = motionOn()
    val t = remember { Animatable(if (motion) 0f else RUN_MS.toFloat()) }
    LaunchedEffect(Unit) {
        if (motion) t.animateTo(RUN_MS.toFloat(), tween(RUN_MS, easing = LinearEasing))
        delay(450)
        onDone()
    }
    val date = remember { SimpleDateFormat("d MMM yy", Locale.getDefault()).format(Date()).uppercase(Locale.getDefault()) }
    val red = Live
    Box(Modifier.fillMaxSize().background(Ground), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box {
                Column(Modifier.clearAndSetSemantics { }, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (r in 0 until 3) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (c in 0 until 4) {
                            val i = r * 4 + c
                            // Each stamp is pressed down in two steps, 50 ms after the one before it.
                            val a = floor(((t.value - STAMP_GAP * i) / STAMP_MS).coerceIn(0f, 1f) * 2f) / 2f
                            StampMark(Modifier.size(width = 58.dp, height = 66.dp).graphicsLayer { alpha = a }) {
                                Text(SCRIPT_KA[i], style = MaterialTheme.typography.bodyLarge.copy(fontSize = 26.sp, lineHeight = 32.sp), color = OnStamp)
                            }
                        }
                    }
                }
                // The postmark: one firm press, from 1.5x to rest.
                val p = Emphasized.transform(((t.value - MARK_AT) / MARK_MS).coerceIn(0f, 1f))
                Box(
                    Modifier.align(Alignment.TopEnd).offset(x = 30.dp, y = (-30).dp).size(104.dp)
                        .graphicsLayer { alpha = if (t.value < MARK_AT) 0f else 0.92f; rotationZ = -12f; scaleX = 1.5f - 0.5f * p; scaleY = scaleX }
                        .border(3.dp, red, CircleShape)
                        .clearAndSetSemantics { },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "VAARTA\n$date", color = red, textAlign = TextAlign.Center,
                        style = Label.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp, lineHeight = 15.sp, letterSpacing = 1.5.sp),
                    )
                }
            }
            Spacer(Modifier.height(36.dp))
            Text(
                "Vaarta",
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 42.sp, lineHeight = 48.sp),
                color = Accent,
                modifier = Modifier.graphicsLayer { alpha = (t.value / 400f).coerceIn(0f, 1f) },
            )
        }
    }
}
