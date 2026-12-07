package com.dede.android_eggs.views.settings.compose.prefs

import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallMerge
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.android.launcher2.RocketLauncher
import com.android.launcher2.RocketLauncherPrefUtil
import com.dede.android_eggs.icon_shape.IconShapePrefUtil
import com.dede.android_eggs.preferences.AppSettings
import com.dede.android_eggs.settings_state.rememberPrefIntState
import com.dede.android_eggs.settings_ui.basic.ExpandOptionsPref
import com.dede.android_eggs.settings_ui.basic.OptionShapes
import com.dede.android_eggs.settings_ui.basic.RadioOption
import com.dede.android_eggs.settings_ui.basic.imageVectorIconBlock
import com.dede.android_eggs.views.main.compose.rememberPrivacyPolicyGuard
import com.dede.android_eggs.resources.R as StringR

fun launchRocketLauncher(context: Context) {
    context.startActivity(Intent(context, RocketLauncher::class.java))
}

@Composable
fun RocketLauncherPref() {
    val context = LocalContext.current
    // D-pad navigation wiring: directional focus search only visits siblings, so the
    // trailing expand button (a descendant of the card's clickable) is unreachable
    // unless the card and the button are linked explicitly.
    val cardFocusRequester = remember { FocusRequester() }
    val expandFocusRequester = remember { FocusRequester() }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var currentIconsValue by rememberPrefIntState(AppSettings.rocketLauncherIconsSource)
    val privacyGuard = rememberPrivacyPolicyGuard()

    val onIconsSourceSelect: (Int) -> Unit = { selectedValue ->
        if (selectedValue == RocketLauncherPrefUtil.VALUE_EASTER_EGG_ICONS) {
            currentIconsValue = selectedValue
        } else {
            privacyGuard.requireAgreed {
                currentIconsValue = selectedValue
            }
        }
    }
    ExpandOptionsPref(
        modifier = Modifier
            .focusRequester(cardFocusRequester)
            .focusProperties { end = expandFocusRequester },
        expended = expanded,
        leadingIcon = Icons.Rounded.RocketLaunch,
        title = stringResource(com.android.launcher2.R.string.rocket_launcher_dream_name),
        desc = stringResource(com.android.launcher2.R.string.rocket_launcher_desc),
        onClick = {
            launchRocketLauncher(context)
        },
        trailingContent = { isExpanded ->
            val rotate by animateFloatAsState(
                targetValue = if (isExpanded) 180f else 0f,
                label = "Arrow"
            )
            FilledTonalIconButton(
                onClick = { expanded = !expanded },
                modifier = Modifier
                    .focusRequester(expandFocusRequester)
                    .focusProperties { start = cardFocusRequester }
                    .padding(end = 8.dp),
                shape = IconShapePrefUtil.getIconShape()
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    modifier = Modifier.rotate(rotate)
                )
            }
        }
    ) {
        RadioOption(
            leadingIcon = imageVectorIconBlock(imageVector = Icons.Rounded.Android),
            title = stringResource(StringR.string.rocket_launcher_easter_egg_icons),
            shape = OptionShapes.firstShape(),
            value = RocketLauncherPrefUtil.VALUE_EASTER_EGG_ICONS,
            currentValue = currentIconsValue,
            onOptionClick = onIconsSourceSelect
        )
        RadioOption(
            leadingIcon = imageVectorIconBlock(imageVector = Icons.Rounded.Apps),
            title = stringResource(StringR.string.rocket_launcher_all_app_icons),
            value = RocketLauncherPrefUtil.VALUE_ALL_APP_ICONS,
            desc = stringResource(StringR.string.rocket_launcher_query_all_app_desc),
            currentValue = currentIconsValue,
            onOptionClick = onIconsSourceSelect
        )
        RadioOption(
            leadingIcon = imageVectorIconBlock(imageVector = Icons.AutoMirrored.Rounded.CallMerge),
            title = stringResource(StringR.string.rocket_launcher_all_icons),
            shape = OptionShapes.lastShape(),
            value = RocketLauncherPrefUtil.VALUE_ALL_ICONS,
            desc = stringResource(StringR.string.rocket_launcher_query_all_app_desc),
            currentValue = currentIconsValue,
            onOptionClick = onIconsSourceSelect
        )
    }
}
