package com.android_s.egg

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import com.dede.android_eggs.system_colors.SystemColor
import com.dede.android_eggs.system_colors.SystemColors
import com.dede.basic.provider.SnapshotProvider

class SnapshotProvider : SnapshotProvider() {

    override fun create(context: Context): View {
        val layout = FrameLayout(context)

        val logo = ImageView(context)
        logo.setImageDrawable(
            SystemColors.createDrawable(
                context,
                SystemColor.ACCENT3_500,
                {
                    GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                    }
                },
                R.drawable.s_platlogo_nobg,
                R.drawable.s_platlogo,
            )
        )
        val lp: FrameLayout.LayoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )
        lp.gravity = Gravity.CENTER
        layout.addView(logo, lp)

        return layout
    }
}