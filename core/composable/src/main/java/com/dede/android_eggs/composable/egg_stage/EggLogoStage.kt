package com.dede.android_eggs.composable.egg_stage

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.dede.android_eggs.views.theme.blend
import kotlinx.coroutines.launch
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.compose.OnParticleSystemUpdateListener
import nl.dionsegijn.konfetti.core.Angle
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.PartySystem
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.Spread
import nl.dionsegijn.konfetti.core.emitter.Emitter
import nl.dionsegijn.konfetti.core.models.Shape as KonfettiShape
import java.util.concurrent.TimeUnit

private val DefaultKonfettiColors = listOf(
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

/**
 * Shared stage that renders an Easter egg logo/image centered on a configurable background
 * and plays the selected [EggRevealEffect] when tapped.
 */
@Composable
fun EggLogoStage(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    effect: EggRevealEffect = EggRevealEffect.TOAST,
    backgroundColor: Color = Color.Transparent,
    cropShape: Shape? = null,
    cropBackgroundColor: Color = Color.Unspecified,
    colorFilter: ColorFilter? = null,
    onClick: () -> Unit = {},
) {
    var tapCount by remember { mutableIntStateOf(0) }
    var confettiActive by remember { mutableStateOf(false) }

    val scaleAnim = remember { Animatable(1f) }
    val rotationAnim = remember { Animatable(0f) }
    val rippleProgress = remember { Animatable(0f) }

    LaunchedEffect(tapCount, effect) {
        if (tapCount == 0) {
            return@LaunchedEffect
        }
        when (effect) {
            EggRevealEffect.TOAST -> Unit
            EggRevealEffect.BOUNCE_ZOOM -> {
                val rotationKick = if (tapCount % 2 == 0) -6f else 6f
                launch {
                    scaleAnim.snapTo(1.18f)
                    scaleAnim.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                    )
                }
                launch {
                    rotationAnim.snapTo(rotationKick)
                    rotationAnim.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                    )
                }
            }
            EggRevealEffect.CONFETTI -> {
                confettiActive = true
                scaleAnim.snapTo(1.1f)
                scaleAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                )
            }
            EggRevealEffect.RIPPLE_PULSE -> {
                launch {
                    rippleProgress.snapTo(0f)
                    rippleProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
                    )
                }
                launch {
                    scaleAnim.snapTo(1.06f)
                    scaleAnim.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                    )
                }
            }
        }
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    BoxWithConstraints(
        modifier = modifier.background(backgroundColor),
        contentAlignment = Alignment.Center,
    ) {
        val imageSize = remember(maxWidth, maxHeight) {
            minOf(maxWidth, maxHeight) * 0.6f
        }

        if (effect == EggRevealEffect.RIPPLE_PULSE && rippleProgress.value > 0f && rippleProgress.value < 1f) {
            val progress = rippleProgress.value
            val fadeIn = (progress / 0.15f).coerceIn(0f, 1f)
            val fadeOut = (1f - progress) * (1f - progress)
            val envelope = fadeIn * fadeOut
            Canvas(modifier = Modifier.fillMaxSize()) {
                val baseRadius = imageSize.toPx() * 0.5f
                val maxRadius = maxOf(size.width, size.height) * 0.55f
                val radius = baseRadius + (maxRadius - baseRadius) * progress
                drawCircle(
                    brush = Brush.radialGradient(
                        0.62f to Color.Transparent,
                        0.85f to primaryColor.copy(alpha = envelope * 0.26f),
                        1.0f to Color.Transparent,
                        center = center,
                        radius = radius,
                    ),
                    radius = radius,
                )
                drawCircle(
                    color = primaryColor.copy(alpha = envelope * 0.28f),
                    radius = radius,
                    style = Stroke(width = 2.dp.toPx() * (1f - progress * 0.6f)),
                )
                if (progress > 0.22f) {
                    val subProgress = ((progress - 0.22f) / 0.78f).coerceIn(0f, 1f)
                    val subFadeOut = (1f - subProgress) * (1f - subProgress)
                    val subRadius = baseRadius + (maxRadius - baseRadius) * subProgress * 0.85f
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.60f to Color.Transparent,
                            0.85f to primaryColor.copy(alpha = subFadeOut * 0.16f),
                            1.0f to Color.Transparent,
                            center = center,
                            radius = subRadius,
                        ),
                        radius = subRadius,
                    )
                }
            }
        }

        val stageTargetModifier = Modifier
            .size(imageSize)
            .graphicsLayer {
                scaleX = scaleAnim.value
                scaleY = scaleAnim.value
                rotationZ = rotationAnim.value
            }
            .let { baseModifier ->
                if (cropShape != null) {
                    baseModifier.clip(cropShape)
                } else {
                    baseModifier
                }
            }
            .clickable(
                indication = null,
                interactionSource = null,
                onClick = {
                    tapCount += 1
                    onClick()
                },
            )

        if (cropShape != null && cropBackgroundColor != Color.Unspecified) {
            Box(
                modifier = stageTargetModifier.background(cropBackgroundColor),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painter,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    colorFilter = colorFilter,
                    modifier = Modifier.fillMaxSize(0.62f),
                )
            }
        } else {
            Image(
                painter = painter,
                contentDescription = contentDescription,
                contentScale = if (cropShape != null) ContentScale.Crop else ContentScale.Fit,
                colorFilter = colorFilter,
                modifier = stageTargetModifier,
            )
        }

        if (confettiActive) {
            val listener = remember {
                object : OnParticleSystemUpdateListener {
                    override fun onParticleSystemEnded(system: PartySystem, activeSystems: Int) {
                        if (activeSystems == 0) {
                            confettiActive = false
                        }
                    }
                }
            }
            val parties = remember(primaryColor, tapCount) {
                buildConfettiParties(primaryColor.toArgb())
            }
            KonfettiView(
                modifier = Modifier.fillMaxSize(),
                parties = parties,
                updateListener = listener,
            )
        }
    }
}

private fun buildConfettiParties(primary: Int): List<Party> {
    val colors = DefaultKonfettiColors.map { it.blend(primary, 0.3f) }
    return listOf(
        Party(
            speed = 10f,
            maxSpeed = 35f,
            damping = 0.9f,
            angle = Angle.TOP,
            spread = Spread.ROUND,
            colors = colors,
            emitter = Emitter(duration = 1200, TimeUnit.MILLISECONDS).perSecond(90),
            position = Position.Relative(0.5, 0.5),
            shapes = listOf(KonfettiShape.Square, KonfettiShape.Circle),
        ),
        Party(
            speed = 0f,
            maxSpeed = 12f,
            damping = 0.9f,
            angle = Angle.BOTTOM,
            spread = Spread.ROUND,
            colors = colors,
            emitter = Emitter(duration = 1600, TimeUnit.MILLISECONDS).perSecond(60),
            position = Position.Relative(0.0, 0.0).between(Position.Relative(1.0, 0.0)),
            shapes = listOf(KonfettiShape.Square),
        ),
    )
}
