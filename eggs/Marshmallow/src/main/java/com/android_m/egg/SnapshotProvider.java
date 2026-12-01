package com.android_m.egg;

import static com.android_m.egg.PlatLogoActivity.HSBtoColor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class SnapshotProvider extends com.dede.basic.provider.SnapshotProvider {
    @NonNull
    @Override
    public View create(@NonNull Context context) {
        final View im = new View(context);
        im.setTranslationZ(20);
        final float hue = (float) Math.random();
        final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setColor(HSBtoColor(hue, 0.4f, 1f));
        final Paint fgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fgPaint.setColor(HSBtoColor(hue, 0.5f, 1f));
        final Drawable mDrawable = context.getDrawable(R.drawable.m_platlogo_m);
        final Drawable platlogo = new Drawable() {
            @Override
            public void setAlpha(int alpha) {
            }

            @Override
            public void setColorFilter(@Nullable ColorFilter colorFilter) {
            }

            @Override
            public int getOpacity() {
                return PixelFormat.TRANSLUCENT;
            }

            @Override
            public void draw(@NonNull Canvas c) {
                final Rect bounds = getBounds();
                final int w = bounds.width();
                final int h = bounds.height();
                if (w <= 0 || h <= 0) {
                    return;
                }
                final float r = Math.min(w, h) / 2f;
                c.drawCircle(r, r, r, bgPaint);
                c.drawArc(0f, 0f, 2f * r, 2f * r, 135f, 180f, false, fgPaint);
                if (mDrawable != null) {
                    mDrawable.setBounds(0, 0, w, h);
                    mDrawable.draw(c);
                }
            }
        };
        im.setBackground(platlogo);
        im.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setOval(0, 0, view.getWidth(), view.getHeight());
            }
        });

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
