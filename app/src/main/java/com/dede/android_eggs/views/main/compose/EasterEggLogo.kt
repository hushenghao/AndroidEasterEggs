package com.dede.android_eggs.views.main.compose

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dede.android_eggs.alterable_adaptive_icon.AlterableAdaptiveIcon
import com.dede.android_eggs.icon_shape.IconShapePrefUtil
import com.dede.android_eggs.local_provider.currentOutInspectionMode
import com.dede.android_eggs.views.main.util.EasterEggHelp
import com.dede.basic.isAdaptiveIconDrawable
import com.dede.basic.provider.EasterEgg
import com.dede.basic.requireDrawable
import com.dede.basic.withBackground
import com.google.accompanist.drawablepainter.rememberDrawablePainter


@Preview(widthDp = 200)
@Composable
fun PreviewEasterEggLogo() {
    val easterEggs = EasterEggHelp.previewEasterEggs()
    LazyVerticalGrid(columns = GridCells.Adaptive(44.dp)) {
        items(easterEggs) {
            EasterEggLogo(egg = it)
        }
    }
}

@Composable
fun EasterEggLogo(
    modifier: Modifier = Modifier,
    @DrawableRes res: Int,
    sensor: Boolean = false,
    contentDescription: String? = null,
    iconShape: Shape? = null,
) {
    val context = LocalContext.current
    val shape = iconShape ?: IconShapePrefUtil.getIconShape()
    val isAdaptiveIcon = remember(res) { context.isAdaptiveIconDrawable(res) }
    if (isAdaptiveIcon) {
        val sensorGroup = if (sensor) LocalEasterEggLogoSensor.currentOutInspectionMode else null
        val foregroundOffsetFraction: (() -> Offset)? = remember(sensorGroup) {
            sensorGroup?.let { { it.readOffsetFraction() } }
        }
        AlterableAdaptiveIcon(
            modifier = modifier,
            clipShape = shape,
            foregroundOffsetFraction = foregroundOffsetFraction,
            res = res,
        )
    } else {
        val colorScheme = MaterialTheme.colorScheme
        val drawable = remember(res, context, colorScheme) { context.requireDrawable(res) }
        val withBackground = remember(res) { context.withBackground(res) }
        var modifier = modifier
        if (withBackground) {
            modifier = Modifier
                .then(modifier)
                .clip(shape)
        }
        Image(
            painter = rememberDrawablePainter(drawable),
            contentDescription = contentDescription,
            modifier = modifier
        )
    }
}

@Composable
fun EasterEggLogo(egg: EasterEgg, size: Dp = 50.dp, sensor: Boolean = false) {
    EasterEggLogo(
        modifier = Modifier.size(size),
        res = egg.iconRes,
        contentDescription = stringResource(egg.nicknameRes),
        sensor = sensor
    )
}
