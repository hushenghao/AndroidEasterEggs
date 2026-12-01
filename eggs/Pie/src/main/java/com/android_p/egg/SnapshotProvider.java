package com.android_p.egg;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class SnapshotProvider extends com.dede.basic.provider.SnapshotProvider {

    @Override
    public boolean getIncludeBackground() {
        return true;
    }

    @NonNull
    @Override
    public View create(@NonNull Context context) {
        FrameLayout layout = new FrameLayout(context);
        layout.setBackground(new SnapshotPBackground());
        return layout;
    }

    private static class SnapshotPBackground extends Drawable {

        private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path mPath = new Path();
        private int[] mPalette;
        private int mDarkest;

        SnapshotPBackground() {
            mPaint.setStrokeCap(Paint.Cap.BUTT);
            randomizePalette();
        }

        private static float lum(int rgb) {
            return ((Color.red(rgb) * 299f)
                    + (Color.green(rgb) * 587f)
                    + (Color.blue(rgb) * 114f)) / 1000f;
        }

        private void randomizePalette() {
            final int slots = 2 + (int) (Math.random() * 2);
            float[] color = new float[]{(float) Math.random() * 360f, 1f, 1f};
            mPalette = new int[slots];
            mDarkest = 0;
            for (int i = 0; i < slots; i++) {
                mPalette[i] = Color.HSVToColor(color);
                color[0] = (color[0] + 360f / slots) % 360f;
                if (lum(mPalette[i]) < lum(mPalette[mDarkest])) {
                    mDarkest = i;
                }
            }
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            final Rect bounds = getBounds();
            final float width = bounds.width();
            final float height = bounds.height();
            if (width <= 0f || height <= 0f) {
                return;
            }

            final float radius = Math.min(width, height) / 6f;
            final float innerW = radius * 0.667f;
            if (innerW <= 0f) {
                return;
            }

            canvas.save();
            canvas.clipRect(bounds);
            canvas.translate(bounds.exactCenterX(), bounds.exactCenterY());

            float w = (float) Math.hypot(width, height);
            mPaint.setStyle(Paint.Style.FILL);

            int i = 0;
            while (w > radius * 2f + innerW * 2f) {
                mPaint.setColor(0xFF000000 | mPalette[i % mPalette.length]);
                canvas.drawOval(-w / 2f, -w / 2f, w / 2f, w / 2f, mPaint);
                w -= innerW * (1.1f + (float) Math.sin((i / 20f) * Math.PI));
                i++;
            }

            mPaint.setColor(0xFF000000 | mPalette[(mDarkest + 1) % mPalette.length]);
            canvas.drawOval(-radius, -radius, radius, radius, mPaint);

            mPath.reset();
            mPath.moveTo(-radius, height);
            mPath.lineTo(-radius, 0f);
            mPath.arcTo(-radius, -radius, radius, radius, -180f, 270f, false);
            mPath.lineTo(-radius + innerW, radius);

            mPaint.setStyle(Paint.Style.STROKE);
            mPaint.setStrokeWidth(innerW * 2f);
            mPaint.setColor(mPalette[mDarkest]);
            canvas.drawPath(mPath, mPaint);
            mPaint.setStrokeWidth(innerW);
            mPaint.setColor(0xFFFFFFFF);
            canvas.drawPath(mPath, mPaint);

            canvas.restore();
        }

        @Override
        public void setAlpha(int alpha) {
            mPaint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
            mPaint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.OPAQUE;
        }
    }
}
