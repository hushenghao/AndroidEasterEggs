package com.dede.android_eggs.composable

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.dede.android_eggs.views.theme.blend
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.compose.OnParticleSystemUpdateListener
import nl.dionsegijn.konfetti.core.Angle
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.PartySystem
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.Spread
import nl.dionsegijn.konfetti.core.emitter.Emitter
import nl.dionsegijn.konfetti.core.models.Shape
import java.util.concurrent.TimeUnit

@Stable
class KonfettiController internal constructor(visible: Boolean) {
    var visible by mutableStateOf(visible)
        private set

    fun trigger() {
        visible = true
    }

    fun dismiss() {
        visible = false
    }
}

@Composable
fun rememberKonfettiController(visible: Boolean = false): KonfettiController {
    return remember { KonfettiController(visible) }
}

@Composable
fun Konfetti(
    visible: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Color = MaterialTheme.colorScheme.primary,
    parties: List<Party> = remember(primary) { defaultKonfettiParties(primary.toArgb()) },
) {
    if (!visible) {
        return
    }
    val listener = remember(onFinished) {
        object : OnParticleSystemUpdateListener {
            override fun onParticleSystemEnded(system: PartySystem, activeSystems: Int) {
                if (activeSystems == 0) {
                    onFinished()
                }
            }
        }
    }
    KonfettiView(
        modifier = Modifier
            .fillMaxSize()
            .then(modifier),
        parties = parties,
        updateListener = listener,
    )
}

internal val DefaultKonfettiColors = listOf(
    0xfce18a,
    0x009688,
    0xff726d,
    0xf4306d,
    0xb48def,
    0x95FF82,
    0x82ECFF,
    0xFF9800,
    0x0E008A,
)
private const val COLOR_BLEND_FRACTION = 0.3f

internal fun blendKonfettiColors(primary: Int): List<Int> {
    return DefaultKonfettiColors.map { it.blend(primary, COLOR_BLEND_FRACTION) }
}

private fun defaultKonfettiParties(primary: Int): List<Party> {
    val colors = blendKonfettiColors(primary)
    return listOf(
        Party(
            speed = 0f,
            maxSpeed = 12f,
            damping = 0.9f,
            angle = Angle.BOTTOM,
            spread = Spread.ROUND,
            colors = colors,
            emitter = Emitter(duration = 2, TimeUnit.SECONDS).perSecond(80),
            position = Position.Relative(0.0, 0.0).between(Position.Relative(1.0, 0.0)),
            shapes = listOf(Shape.Square),
        ),
        Party(
            speed = 10f,
            maxSpeed = 35f,
            damping = 0.9f,
            angle = Angle.RIGHT - 55,
            spread = 60,
            colors = colors,
            emitter = Emitter(duration = 2, TimeUnit.SECONDS).perSecond(60),
            position = Position.Relative(0.0, 1.0),
            shapes = listOf(Shape.Square),
        ),
        Party(
            speed = 10f,
            maxSpeed = 35f,
            damping = 0.9f,
            angle = Angle.RIGHT - 125,
            spread = 60,
            colors = colors,
            emitter = Emitter(duration = 2, TimeUnit.SECONDS).perSecond(60),
            position = Position.Relative(1.0, 1.0),
            shapes = listOf(Shape.Square),
        ),
    )
}
