package com.dede.android_eggs.system_colors

import android.content.Context
import android.content.res.Resources
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import com.dede.android_eggs.system_colors.overlay.SystemColorResourcesOverlay
import com.dede.basic.requireDrawable

/**
 * Resolve dynamic system colors ([SystemColor]) and compose/tint egg drawables:
 *
 * 1. The runtime tonal palette ([SystemTonalColors]) when it overrides the framework
 *    colors: the wallpaper seed on API 27-30, and on every API the app color source
 *    while it is not the system one (custom seed or brand default), so the eggs match
 *    the theme the user picked.
 * 2. The static fallbacks (values, values-night) of the bundled palette on API < 31.
 * 3. The framework resources on API 31+, forwarded by the values-v31 aliases, so the
 *    egg colors follow the real system dynamic colors.
 */
object SystemColors {

    @JvmStatic
    @Throws(Resources.NotFoundException::class)
    fun getColor(context: Context, color: SystemColor): Int {
        SystemTonalColors.syncWithSettings(context)
        return SystemTonalColors.getColor(color.resName)
            ?: ContextCompat.getColor(context, color.resId)
    }

    /**
     * Resolve the Material 3 `surfaceContainer` color matching the active app color source
     * and night mode for non-Compose callers (such as the Custom Tabs toolbar).
     */
    @JvmStatic
    @ColorInt
    fun getSurfaceContainerColor(context: Context): Int {
        return SystemTonalColors.getSurfaceContainerColor(context)
    }

    /**
     * Compose an egg logo drawable with the dynamic system color as the background:
     * the [background] builder is invoked only when the color resolves, its drawable
     * is tinted with the resolved [getColor] and layered under the static foreground;
     * falls back to [fallbackRes] when the color cannot be resolved. On API 30+,
     * `ResourcesLoader` resolves `@color/system_*` directly in XML.
     */
    @JvmStatic
    fun createDrawable(
        context: Context,
        systemColor: SystemColor,
        background: () -> Drawable,
        @DrawableRes foregroundRes: Int,
        @DrawableRes fallbackRes: Int,
    ): Drawable {
        if (SystemColorResourcesOverlay.isSupported()) {
            // API 30+ resolves @color/system_* via ResourcesLoader, including foreground strokes.
            SystemTonalColors.syncWithSettings(context)
            return context.requireDrawable(fallbackRes)
        }
        val color = try {
            getColor(context, systemColor)
        } catch (_: Resources.NotFoundException) {
            -1
        }
        if (color == -1) {
            return context.requireDrawable(fallbackRes)
        }
        val bg = background().mutate().apply {
            if (this is GradientDrawable) {
                // GradientDrawable does not apply ColorFilter, fill directly
                setColor(color)
            } else {
                colorFilter = PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN)
            }
        }
        return LayerDrawable(arrayOf(bg, context.requireDrawable(foregroundRes)))
    }

    @JvmStatic
    fun createDrawable(
        context: Context,
        systemColor: SystemColor,
        @DrawableRes backgroundRes: Int,
        @DrawableRes foregroundRes: Int,
        @DrawableRes fallbackRes: Int,
    ): Drawable = createDrawable(
        context,
        systemColor,
        { context.requireDrawable(backgroundRes) },
        foregroundRes,
        fallbackRes,
    )

    @JvmStatic
    fun loadTintedDrawable(
        context: Context,
        @DrawableRes resId: Int,
        systemColor: SystemColor,
    ): Drawable {
        if (SystemColorResourcesOverlay.isSupported()) {
            SystemTonalColors.syncWithSettings(context)
            return context.requireDrawable(resId)
        }
        val drawable = context.requireDrawable(resId).mutate()
        try {
            drawable.setTint(getColor(context, systemColor))
        } catch (_: Exception) {
        }
        return drawable
    }
}

@Throws(Resources.NotFoundException::class)
fun Context.getSystemColor(color: SystemColor): Int = SystemColors.getColor(this, color)
