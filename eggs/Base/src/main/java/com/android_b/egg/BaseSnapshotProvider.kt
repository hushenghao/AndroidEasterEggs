package com.android_b.egg

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.annotation.DrawableRes
import com.dede.basic.dp
import com.dede.basic.provider.SnapshotProvider
import com.dede.basic.requireDrawable

class BaseSnapshotProvider(
    @DrawableRes private val iconRes: Int,
) : SnapshotProvider() {

    override fun create(context: Context): View {
        val image = ImageView(context).apply {
            setImageDrawable(context.requireDrawable(iconRes))
            scaleType = ImageView.ScaleType.CENTER_INSIDE
        }
        val maxSize = 150.dp
        val layout = object : FrameLayout(context) {
            override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
                super.onMeasure(widthMeasureSpec, heightMeasureSpec)
                val childSize = minOf(maxSize, measuredWidth, measuredHeight)
                if (childSize > 0) {
                    val childSpec = MeasureSpec.makeMeasureSpec(childSize, MeasureSpec.EXACTLY)
                    image.measure(childSpec, childSpec)
                }
            }
        }
        val params = FrameLayout.LayoutParams(maxSize, maxSize).apply {
            gravity = Gravity.CENTER
        }
        layout.addView(image, params)
        return layout
    }
}
