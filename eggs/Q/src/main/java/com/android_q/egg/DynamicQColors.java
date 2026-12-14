package com.android_q.egg;

import android.content.Context;
import android.content.res.Configuration;

import com.dede.android_eggs.preferences.AppSettings;
import com.dede.android_eggs.system_colors.SystemColor;
import com.dede.android_eggs.system_colors.SystemColors;

/**
 * Material You coloring helper for the Android 10 (Q) PlatLogo and Snapshot.
 */
final class DynamicQColors {

    private DynamicQColors() {
    }

    static boolean isEnabled(Context context) {
        return AppSettings.INSTANCE.getDynamicEggColors().get(context);
    }

    static boolean isNightMode(Context context) {
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    static int getBackgroundColor(Context context, int fallback) {
        SystemColor source = isNightMode(context)
                ? SystemColor.NEUTRAL1_900
                : SystemColor.NEUTRAL1_50;
        try {
            return SystemColors.getColor(context, source);
        } catch (Exception ignore) {
            return fallback;
        }
    }

    static int getForegroundColor(Context context, int fallback) {
        SystemColor source = isNightMode(context)
                ? SystemColor.ACCENT1_200
                : SystemColor.ACCENT1_700;
        try {
            return SystemColors.getColor(context, source);
        } catch (Exception ignore) {
            return fallback;
        }
    }
}
