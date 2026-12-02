package com.dede.android_eggs.my_eggs.model

import com.dede.android_eggs.composable.egg_stage.EggBackgroundMode
import com.dede.android_eggs.composable.egg_stage.EggImageCropMode
import com.dede.android_eggs.composable.egg_stage.EggRevealEffect

/**
 * A user-created custom Easter egg stored locally.
 *
 * [imageSource] is either a `preset:<key>` identifier for a built-in icon or a relative
 * filename inside `files/my_eggs/`.
 */
data class MyEgg(
    val id: String,
    val name: String,
    val message: String = "",
    val imageSource: String,
    val effect: EggRevealEffect = EggRevealEffect.BOUNCE_ZOOM,
    val backgroundMode: EggBackgroundMode = EggBackgroundMode.WALLPAPER,
    val backgroundColor: Int? = null,
    val cropMode: EggImageCropMode = EggImageCropMode.FIT,
    val createdAt: Long,
    val updatedAt: Long,
) {
    val isPresetImage: Boolean
        get() = imageSource.startsWith(PRESET_PREFIX)

    val presetKey: String?
        get() = if (isPresetImage) imageSource.removePrefix(PRESET_PREFIX) else null

    companion object {
        const val PRESET_PREFIX = "preset:"

        fun presetSource(key: String): String = "$PRESET_PREFIX$key"
    }
}
