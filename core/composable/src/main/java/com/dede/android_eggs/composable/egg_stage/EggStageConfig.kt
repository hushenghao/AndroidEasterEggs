package com.dede.android_eggs.composable.egg_stage

/**
 * Visual reveal effect played when tapping an egg on [EggLogoStage].
 */
enum class EggRevealEffect {
    TOAST,
    BOUNCE_ZOOM,
    CONFETTI,
    RIPPLE_PULSE,
}

/**
 * Background rendering mode for a custom egg playback screen.
 */
enum class EggBackgroundMode {
    WALLPAPER,
    THEME,
    SOLID_COLOR,
}

/**
 * Image scaling and clipping mode on [EggLogoStage].
 */
enum class EggImageCropMode {
    FIT,
    ICON_SHAPE,
}
