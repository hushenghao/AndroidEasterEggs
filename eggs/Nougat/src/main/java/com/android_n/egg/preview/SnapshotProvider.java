package com.android_n.egg.preview;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.android_n.egg.R;
import com.dede.basic.DrawableKt;

public class SnapshotProvider extends com.dede.basic.provider.SnapshotProvider {
    @NonNull
    @Override
    public View create(@NonNull Context context) {
        FrameLayout mLayout = new FrameLayout(context);

        final ImageView im = new ImageView(context);
        im.setAdjustViewBounds(true);
        im.setTranslationZ(20);

        Drawable bg = DrawableKt.requireDrawable(context, R.drawable.n_platlogo_preview);
        Drawable fg = DrawableKt.requireDrawable(context, R.drawable.n_platlogo_m);
        im.setImageDrawable(new LayerDrawable(new Drawable[]{bg, fg}));

        mLayout.addView(im, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER));
        return mLayout;
    }
}
