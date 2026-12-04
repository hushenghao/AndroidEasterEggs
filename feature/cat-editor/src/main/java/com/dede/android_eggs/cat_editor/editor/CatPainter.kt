package com.dede.android_eggs.cat_editor.editor

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.dede.android_eggs.cat_editor.Cat
import com.dede.android_eggs.cat_editor.model.CatParts

@Composable
internal fun rememberCatPainter(cat: Cat): CatPainter {
    return remember(cat) { CatPainter(cat) }
}

internal fun Cat.renderToBitmap(size: Int = 600): Bitmap {
    val imageBitmap = ImageBitmap(size, size)
    val canvas = Canvas(imageBitmap)
    val drawScope = CanvasDrawScope()
    val painter = CatPainter(this, useSharedPathCache = false)
    drawScope.draw(
        density = Density(1f),
        layoutDirection = LayoutDirection.Ltr,
        canvas = canvas,
        size = Size(size.toFloat(), size.toFloat()),
    ) {
        with(painter) {
            draw(this@draw.size)
        }
    }
    return imageBitmap.asAndroidBitmap()
}

private object CatPathCache {
    private const val MAX_CACHE_ENTRIES = 4
    private val cache = LinkedHashMap<Float, List<Path>>(MAX_CACHE_ENTRIES, 0.75f, true)

    fun getOrCreate(minDimension: Float): List<Path> {
        val existing = cache[minDimension]
        if (existing != null) {
            return existing
        }
        val canvasSize = Size(minDimension, minDimension)
        val canvasMatrix = createCanvasMatrix(canvasSize)
        val created = createTransformedCatPaths(canvasMatrix)
        if (cache.size >= MAX_CACHE_ENTRIES) {
            val eldestKey = cache.keys.firstOrNull()
            if (eldestKey != null) {
                cache.remove(eldestKey)
            }
        }
        cache[minDimension] = created
        return created
    }
}

internal class CatPainter(
    private val cat: Cat,
    private val useSharedPathCache: Boolean = true,
) : Painter() {

    private val partColor: (index: Int) -> Color = { cat.colors[it] }

    private var lastSize: Size = Size.Unspecified
    private var cachedPaths: List<Path> = emptyList()
    private var cachedScale: Float = 0f

    override val intrinsicSize: Size = Size.Unspecified

    override fun DrawScope.onDraw() {
        val minDimension = this.size.minDimension
        if (minDimension <= 0f) return

        if (lastSize != this.size) {
            lastSize = this.size
            cachedPaths = if (useSharedPathCache) {
                CatPathCache.getOrCreate(minDimension)
            } else {
                val canvasSize = Size(minDimension, minDimension)
                val canvasMatrix = createCanvasMatrix(canvasSize)
                createTransformedCatPaths(canvasMatrix)
            }
            cachedScale = minDimension / CatParts.VIEW_PORT_SIZE
        }

        if (cat.isMirrorMode) {
            this.drawContext.transform.scale(-1f, 1f)
        }

        composeCanvasDraw(cachedPaths, cachedScale, partColor)
    }
}
