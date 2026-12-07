package com.dede.android_eggs.views.settings.compose.options

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.RemoveModerator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import com.dede.android_eggs.R
import com.dede.android_eggs.preferences.AppSettings
import com.dede.android_eggs.settings_state.rememberPrefValue
import com.dede.android_eggs.settings_ui.basic.Option
import com.dede.android_eggs.settings_ui.basic.imageVectorIconBlock
import com.dede.android_eggs.system_colors.wallpaper.WallpaperTonalColors
import com.dede.android_eggs.resources.R as StringsR

@Composable
fun PrivacyPolicyOption() {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val privacyUrl = stringResource(R.string.url_privacy)
    val privacyPolicyAgreed = rememberPrefValue(AppSettings.privacyPolicyAgreed)
    var showRevokeDialog by remember { mutableStateOf(false) }

    Option(
        leadingIcon = imageVectorIconBlock(
            imageVector = Icons.Rounded.Policy,
            contentDescription = stringResource(StringsR.string.label_privacy_policy),
        ),
        title = stringResource(StringsR.string.label_privacy_policy),
        onClick = {
            uriHandler.openUri(privacyUrl)
        }
    )

    if (privacyPolicyAgreed) {
        Option(
            leadingIcon = imageVectorIconBlock(
                imageVector = Icons.Rounded.RemoveModerator,
                contentDescription = stringResource(StringsR.string.label_revoke_privacy_policy),
            ),
            title = stringResource(StringsR.string.label_revoke_privacy_policy),
            onClick = {
                showRevokeDialog = true
            }
        )
    }

    if (showRevokeDialog) {
        AlertDialog(
            onDismissRequest = { showRevokeDialog = false },
            title = {
                Text(text = stringResource(StringsR.string.label_revoke_privacy_policy))
            },
            text = {
                Text(text = stringResource(StringsR.string.summary_revoke_privacy_policy))
            },
            dismissButton = {
                TextButton(onClick = { showRevokeDialog = false }) {
                    Text(text = stringResource(android.R.string.cancel))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        AppSettings.edit(context) {
                            set(AppSettings.privacyPolicyAgreed, false)
                            set(AppSettings.iconVisualEffects, AppSettings.iconVisualEffects.default)
                            set(
                                AppSettings.rocketLauncherIconsSource,
                                AppSettings.rocketLauncherIconsSource.default,
                            )
                        }
                        WallpaperTonalColors.reset(context)
                        showRevokeDialog = false
                    }
                ) {
                    Text(text = stringResource(StringsR.string.action_revoke))
                }
            },
        )
    }
}
