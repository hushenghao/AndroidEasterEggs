package com.dede.android_eggs.views.settings.compose.options

import android.content.Context
import android.os.Build
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import com.dede.android_eggs.preferences.AppSettings
import com.dede.android_eggs.settings_state.rememberPrefIntState
import com.dede.android_eggs.settings_ui.basic.OptionShapes
import com.dede.android_eggs.settings_ui.basic.SettingPrefUtil
import com.dede.android_eggs.settings_ui.basic.SwitchOption
import com.dede.android_eggs.settings_ui.basic.imageVectorIconBlock
import com.dede.android_eggs.util.OrientationAngleSensor
import com.dede.android_eggs.views.main.compose.rememberPrivacyPolicyGuard
import com.dede.android_eggs.resources.R as StringsR

object IconVisualEffectsPrefUtil {

    // The effect matrix only applies to an adaptive icon's foreground layer
    // (AlterableAdaptiveIconDrawable#setForegroundMatrix), and adaptive icons
    // (AdaptiveIconDrawable) only exist from API 26. Simulating adaptive icons
    // below API 26 with VectorDrawable + layer-list looked bad, so the feature
    // is simply hidden on Android 8.0-.
    fun isSupported(context: Context): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            OrientationAngleSensor.isSupported(context)
    }
}

@Composable
fun IconVisualEffectsOption(shape: Shape = OptionShapes.defaultShape) {
    val privacyGuard = rememberPrivacyPolicyGuard()
    var intState by rememberPrefIntState(AppSettings.iconVisualEffects)
    SwitchOption(
        shape = shape,
        leadingIcon = imageVectorIconBlock(imageVector = Icons.Rounded.Animation),
        title = stringResource(StringsR.string.pref_title_icon_visual_effects),
        checked = intState == SettingPrefUtil.ON,
        onCheckedChange = { checked ->
            if (!checked) {
                intState = SettingPrefUtil.OFF
            } else {
                privacyGuard.requireAgreed {
                    intState = SettingPrefUtil.ON
                }
            }
        },
    )
}
