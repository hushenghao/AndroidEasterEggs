package com.android_m.egg.preview;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Outline;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import com.android_m.egg.R;

public class SnapshotProvider extends com.dede.basic.provider.SnapshotProvider {
    @NonNull
    @Override
    public View create(@NonNull Context context) {
        final View im = new View(context);
        im.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                final int minSide = Math.min(view.getWidth(), view.getHeight());
                final int pad = Math.round(minSide * 0.04f);
                outline.setOval(pad, pad, view.getWidth() - pad, view.getHeight() - pad);
            }
        });
        final Drawable platlogo = context.getDrawable(R.drawable.m_platlogo_preview);
        im.setBackground(new RippleDrawable(
                ColorStateList.valueOf(0xFFFFFFFF),
                platlogo,
                null));

        FrameLayout layout = new FrameLayout(context) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                super.onMeasure(widthMeasureSpec, heightMeasureSpec);
                int childSize = Math.round(Math.min(getMeasuredWidth(), getMeasuredHeight()) * 0.85f);
                if (childSize > 0) {
                    int childSpec = MeasureSpec.makeMeasureSpec(childSize, MeasureSpec.EXACTLY);
                    im.measure(childSpec, childSpec);
                }
            }
        };
        layout.addView(im, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER));
        return layout;
    }
}
