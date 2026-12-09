package com.android_next.egg

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dede.android_eggs.composable.ComposeSnapshotProvider
import com.dede.basic.requireDrawable
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class Star(
    val angle: Double,
    val distanceFraction: Float,
)

@Composable
internal fun Starfield(
    modifier: Modifier = Modifier,
    numStars: Int = 64,
    numPlanes: Int = 4,
    rotationDegrees: Float = 45f,
    starBaseSize: Dp = 2.dp,
    backgroundColor: Color = Color.Black,
) {
    val stars = remember(numStars) {
        List(numStars) {
            Star(
                angle = Random.nextDouble() * 2.0 * PI,
                distanceFraction = Random.nextFloat(),
            )
        }
    }

    Canvas(modifier = modifier) {
        clipRect {
            drawRect(backgroundColor)

            if (numPlanes <= 0 || numStars <= 0) {
                return@clipRect
            }

            val starsPerPlane = numStars / numPlanes
            if (starsPerPlane <= 0) {
                return@clipRect
            }

            val radius = hypot(size.width, size.height) / 2f
            withTransform({
                translate(left = size.width / 2f, top = size.height / 2f)
                rotate(degrees = rotationDegrees, pivot = Offset.Zero)
            }) {
                for (plane in 0 until numPlanes) {
                    val brightness = if (numPlanes <= 1) {
                        1f
                    } else {
                        ((plane + 1f) / (numPlanes - 1)).coerceIn(0f, 1f)
                    }
                    val color = Color(
                        red = brightness,
                        green = brightness,
                        blue = brightness,
                        alpha = 1f,
                    )
                    val strokeWidth = (starBaseSize * (plane + 1)).toPx()
                    val startIndex = plane * starsPerPlane
                    val points = List(starsPerPlane) { offset ->
                        val star = stars[startIndex + offset]
                        val distance = star.distanceFraction * radius
                        Offset(
                            x = (cos(star.angle) * distance).toFloat(),
                            y = (sin(star.angle) * distance).toFloat(),
                        )
                    }
                    drawPoints(
                        points = points,
                        pointMode = PointMode.Points,
                        color = color,
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Butt,
                    )
                }
            }
        }
    }
}

class StarfieldSnapshotProvider(@DrawableRes private val platlogo: Int) : ComposeSnapshotProvider() {

    override val includeBackground: Boolean
        get() = true

    @Composable
    override fun Content(modifier: Modifier) {
        val context = LocalContext.current
        val drawable = remember(context, platlogo) {
            context.requireDrawable(platlogo)
        }

        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center,
        ) {
            Starfield(modifier = Modifier.fillMaxSize())

            Image(
                painter = rememberDrawablePainter(drawable),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
            )
        }
    }
}
