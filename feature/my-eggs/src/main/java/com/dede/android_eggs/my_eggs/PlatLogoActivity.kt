package com.dede.android_eggs.my_eggs

import android.graphics.Bitmap
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import com.dede.android_eggs.composable.egg_stage.EggBackgroundMode
import com.dede.android_eggs.composable.egg_stage.EggImageCropMode
import com.dede.android_eggs.composable.egg_stage.EggLogoStage
import com.dede.android_eggs.icon_shape.IconShapePrefUtil
import com.dede.android_eggs.my_eggs.data.MyEggRepository
import com.dede.android_eggs.my_eggs.data.decodeSampledImage
import com.dede.android_eggs.my_eggs.model.MyEgg
import com.dede.android_eggs.my_eggs.model.MyEggPresetIcons
import com.dede.android_eggs.views.theme.EasterEggsTheme
import com.dede.basic.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import javax.inject.Inject

private const val PLAYBACK_IMAGE_EDGE = 2048

/**
 * Dedicated full-screen activity for playing user-created custom Easter eggs.
 *
 * Named `PlatLogoActivity` so `EggActivityAction` applies edge-to-edge and wallpaper
 * back-exit animations automatically.
 */
@AndroidEntryPoint
class PlatLogoActivity : ComponentActivity() {

    @Inject
    lateinit var repository: MyEggRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val eggId = intent.getStringExtra(MyEggLauncher.EXTRA_MY_EGG_ID)
        val egg = if (!eggId.isNullOrBlank()) {
            runBlocking { repository.getById(eggId) }
        } else {
            null
        }

        if (egg == null) {
            finish()
            return
        }

        if (egg.backgroundMode != EggBackgroundMode.WALLPAPER) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
        }

        setContent {
            EasterEggsTheme {
                val backgroundColor = when (egg.backgroundMode) {
                    EggBackgroundMode.WALLPAPER -> Color.Transparent
                    EggBackgroundMode.THEME -> MaterialTheme.colorScheme.background
                    EggBackgroundMode.SOLID_COLOR -> Color(egg.backgroundColor ?: 0xFF1F1F1F.toInt())
                }
                Scaffold(
                    containerColor = backgroundColor,
                ) { contentPadding ->
                    MyEggStageContent(
                        egg = egg,
                        repository = repository,
                        backgroundColor = backgroundColor,
                        modifier = Modifier
                            .padding(contentPadding)
                            .fillMaxSize(),
                    )
                }
            }
        }
    }
}

@Composable
private fun MyEggStageContent(
    egg: MyEgg,
    repository: MyEggRepository,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val cropShape = if (egg.cropMode == EggImageCropMode.ICON_SHAPE) {
        IconShapePrefUtil.getIconShape()
    } else {
        null
    }
    val presetIcon = MyEggPresetIcons.resolve(egg.imageSource)
    if (presetIcon != null) {
        EggLogoStage(
            painter = rememberVectorPainter(presetIcon.imageVector),
            contentDescription = egg.name,
            modifier = modifier,
            effect = egg.effect,
            backgroundColor = backgroundColor,
            cropShape = cropShape,
            cropBackgroundColor = if (cropShape != null) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                Color.Unspecified
            },
            colorFilter = ColorFilter.tint(presetIcon.tint),
            onClick = {
                if (egg.message.isNotBlank()) {
                    context.toast(egg.message)
                }
            },
        )
    } else {
        val bitmap by produceState<Bitmap?>(initialValue = null, egg.id, egg.imageSource) {
            value = withContext(Dispatchers.IO) {
                decodeSampledImage(repository.imageFile(egg.imageSource), PLAYBACK_IMAGE_EDGE)
            }
        }
        val loaded = bitmap
        if (loaded != null) {
            EggLogoStage(
                painter = BitmapPainter(loaded.asImageBitmap()),
                contentDescription = egg.name,
                modifier = modifier,
                effect = egg.effect,
                backgroundColor = backgroundColor,
                cropShape = cropShape,
                onClick = {
                    if (egg.message.isNotBlank()) {
                        context.toast(egg.message)
                    }
                },
            )
        } else {
            Box(
                modifier = modifier,
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }
    }
}
