package com.android_next.egg

import android.content.Context
import android.view.View
import android.widget.ImageView
import com.dede.basic.provider.SnapshotProvider
import com.dede.basic.requireDrawable

internal class PlatLogoSnapshotProvider(
    private val resId: Int,
    override val includeBackground: Boolean = false
) : SnapshotProvider() {
    override fun create(context: Context): View {
        return ImageView(context).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            setImageDrawable(context.requireDrawable(resId))
        }
    }
}
