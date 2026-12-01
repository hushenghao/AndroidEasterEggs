package com.android_l.egg;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.OvalShape;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;


public class SnapshotProvider extends com.dede.basic.provider.SnapshotProvider {

    @NonNull
    @Override
    public View create(@NonNull Context context) {
        return new LollipopSnapshotView(context);
    }

    private static class LollipopSnapshotView extends View {

        private final Paint mShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path mShadowPath = new Path();
        private final GradientDrawable mStickDrawable = new GradientDrawable();
        private final ShapeDrawable mPopBackground = new ShapeDrawable(new OvalShape());
        private final ShapeDrawable mHighlight = new ShapeDrawable(new OvalShape());
        @Nullable
        private final Drawable mPlatlogo;

        LollipopSnapshotView(@NonNull Context context) {
            super(context);
            mShadowPaint.setColor(0xFFAAAAAA);

            mStickDrawable.setOrientation(GradientDrawable.Orientation.LEFT_RIGHT);
            mStickDrawable.setColors(new int[]{0xFFFFFFFF, 0xFFAAAAAA});

            mPopBackground.getPaint().setColor(FLAVORS[newColorIndex()]);
            mHighlight.getPaint().setColor(0x10FFFFFF);
            mPlatlogo = ContextCompat.getDrawable(context, R.drawable.l_platlogo);
        }

        @Override
        protected void onDraw(@NonNull Canvas canvas) {
            super.onDraw(canvas);
            final int w = getWidth();
            final int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }

            final float size = Math.min(w, h) * 0.72f;
            final float cx = w / 2f;
            final float cy = h / 2f;
            final float stickW = Math.max(1f, size * 0.14f);
            final float stickLeft = cx - stickW / 2f;
            final float stickH = h - cy;

            if (stickH > 0f) {
                canvas.save();
                canvas.translate(stickLeft, cy);
                mStickDrawable.setGradientCenter(stickW * 0.75f, 0f);
                mStickDrawable.setBounds(0, 0, Math.round(stickW), Math.round(stickH));
                mStickDrawable.draw(canvas);

                mShadowPath.reset();
                mShadowPath.moveTo(0f, 0f);
                mShadowPath.lineTo(stickW, 0f);
                mShadowPath.lineTo(stickW, size / 2f + 1.5f * stickW);
                mShadowPath.lineTo(0f, size / 2f);
                mShadowPath.close();
                canvas.drawPath(mShadowPath, mShadowPaint);
                canvas.restore();
            }

            final int popLeft = Math.round(cx - size / 2f);
            final int popTop = Math.round(cy - size / 2f);
            final int popRight = Math.round(cx + size / 2f);
            final int popBottom = Math.round(cy + size / 2f);

            mPopBackground.setBounds(popLeft, popTop, popRight, popBottom);
            mPopBackground.draw(canvas);

            if (mPlatlogo != null) {
                mPlatlogo.setBounds(popLeft, popTop, popRight, popBottom);
                mPlatlogo.draw(canvas);
            }

            mHighlight.setBounds(
                    Math.round(popLeft + size * 0.15f),
                    Math.round(popTop + size * 0.15f),
                    Math.round(popLeft + size * 0.6f),
                    Math.round(popTop + size * 0.6f)
            );
            mHighlight.draw(canvas);
        }
    }

    final static int[] FLAVORS = {
            0xFF9C27B0, 0xFFBA68C8, // grape
            0xFFFF9800, 0xFFFFB74D, // orange
            0xFFF06292, 0xFFF8BBD0, // bubblegum
            0xFFAFB42B, 0xFFCDDC39, // lime
            0xFFFFEB3B, 0xFFFFF176, // lemon
            0xFF795548, 0xFFA1887F, // mystery flavor
    };

    static int newColorIndex() {
        return 2 * ((int) (Math.random() * FLAVORS.length / 2));
    }
}
