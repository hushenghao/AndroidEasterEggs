package com.android_t.egg.beta

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import com.dede.android_eggs.system_colors.SystemColor
import com.dede.android_eggs.system_colors.SystemColors
import com.android_t.egg.R
import com.dede.basic.provider.SnapshotProvider

class SnapshotProvider : SnapshotProvider() {

    override fun create(context: Context): View {
        val layout = FrameLayout(context)

        val logo = ImageView(context)
        logo.setImageDrawable(
            SystemColors.createDrawable(
                context,
                SystemColor.ACCENT3_400,
                R.drawable.t_platlogo_bg,
                R.drawable.t_platlogo_beta_nobg,
                R.drawable.t_platlogo_beta,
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