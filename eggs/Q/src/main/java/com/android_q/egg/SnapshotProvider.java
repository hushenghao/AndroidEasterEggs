package com.android_q.egg;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.dede.basic.DimenUtils;


public class SnapshotProvider extends com.dede.basic.provider.SnapshotProvider {

    @Override
    public boolean getIncludeBackground() {
        return true;
    }

    @NonNull
    @Override
    public View create(@NonNull Context context) {
        PlatLogoSnapshotView view = new PlatLogoSnapshotView(context);

        PlatLogoActivity.BackslashDrawable mBackslash =
                new PlatLogoActivity.BackslashDrawable(DimenUtils.getDp(50));
        mBackslash.setAlpha(0x20);

        // Use the Q palette by default so the preview stays independent of the app theme,
        // or follow the Material You egg palette when enabled.
        int defaultBg = ContextCompat.getColor(context, R.color.q_clue_bg);
        int color = defaultBg;
        if (DynamicQColors.isEnabled(context)) {
            color = DynamicQColors.getBackgroundColor(context, defaultBg);
            int defaultFg = ContextCompat.getColor(context, R.color.q_clue_text);
            mBackslash.setColor(DynamicQColors.getForegroundColor(context, defaultFg));
        }
        Drawable bg = new LayerDrawable(new Drawable[]{
                new ColorDrawable(color),
                mBackslash,
        });

        view.setBackground(bg);
        return view;
    }

    private static class PlatLogoSnapshotView extends View {

        private static final float DESIGN_WIDTH = 270f;
        private static final float TEXT_HEIGHT = DESIGN_WIDTH * 64f / 290f;
        private static final float TEXT_DIGIT_GAP = 16f;
        private static final float DIGIT_SIZE = 120f;
        private static final float ONE_MARGIN_LEFT = 24f;
        private static final float ZERO_MARGIN_RIGHT = 34f;
        private static final float DESIGN_HEIGHT = TEXT_HEIGHT + TEXT_DIGIT_GAP + DIGIT_SIZE;
        private static final float PADDING_RATIO = 0.1f;

        @Nullable
        private final Drawable mTextDrawable;
        private final Drawable mOneDrawable;
        private final Drawable mZeroDrawable;

        PlatLogoSnapshotView(@NonNull Context context) {
            super(context);
            int defaultTextColor = ContextCompat.getColor(context, R.color.q_clue_text);
            int textColor = DynamicQColors.isEnabled(context)
                    ? DynamicQColors.getForegroundColor(context, defaultTextColor)
                    : defaultTextColor;

            Drawable textDrawable = ContextCompat.getDrawable(context, R.drawable.q_android_logotype);
            if (textDrawable != null) {
                textDrawable = textDrawable.mutate();
                textDrawable.setTint(textColor);
            }
            mTextDrawable = textDrawable;

            ColorStateList tintList = ColorStateList.valueOf(textColor);
            mOneDrawable = new PlatLogoActivity.OneDrawable();
            mOneDrawable.setTintList(tintList);
            mZeroDrawable = new PlatLogoActivity.ZeroDrawable();
            mZeroDrawable.setTintList(tintList);
        }

        @Override
        protected void onDraw(@NonNull Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }

            float padding = Math.min(w, h) * PADDING_RATIO;
            float availW = w - padding * 2f;
            float availH = h - padding * 2f;
            if (availW <= 0f || availH <= 0f) {
                return;
            }

            float scale = Math.min(availW / DESIGN_WIDTH, availH / DESIGN_HEIGHT);
            float contentW = DESIGN_WIDTH * scale;
            float contentH = DESIGN_HEIGHT * scale;
            float originX = (w - contentW) / 2f;
            float originY = (h - contentH) / 2f;

            if (mTextDrawable != null) {
                int textW = Math.round(contentW);
                int textH = Math.round(TEXT_HEIGHT * scale);
                canvas.save();
                canvas.translate(originX, originY);
                mTextDrawable.setBounds(0, 0, textW, textH);
                mTextDrawable.draw(canvas);
                canvas.restore();
            }

            int digitSize = Math.round(DIGIT_SIZE * scale);
            float digitTop = originY + (TEXT_HEIGHT + TEXT_DIGIT_GAP) * scale;
            float oneLeft = originX + ONE_MARGIN_LEFT * scale;
            float zeroLeft = originX + (DESIGN_WIDTH - ZERO_MARGIN_RIGHT - DIGIT_SIZE) * scale;

            // OneDrawable and ZeroDrawable scale relative to (0, 0) without translating bounds.left/top.
            drawTranslatedDrawable(canvas, mOneDrawable, oneLeft, digitTop, digitSize, digitSize);
            drawTranslatedDrawable(canvas, mZeroDrawable, zeroLeft, digitTop, digitSize, digitSize);
        }

        private static void drawTranslatedDrawable(
                @NonNull Canvas canvas,
                @NonNull Drawable drawable,
                float left,
                float top,
                int width,
                int height
        ) {
            canvas.save();
            canvas.translate(left, top);
            drawable.setBounds(0, 0, width, height);
            drawable.draw(canvas);
            canvas.restore();
        }
    }
}
