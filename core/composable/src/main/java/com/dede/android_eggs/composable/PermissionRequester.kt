package com.dede.android_eggs.composable

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import com.dede.android_eggs.local_provider.currentOutInspectionMode
import com.dede.android_eggs.navigation.LocalOverlayManager
import com.dede.android_eggs.navigation.OverlayRoute
import com.dede.android_eggs.preferences.AppSettings
import com.dede.basic.checkSelfPermissions
import com.dede.basic.toast
import kotlinx.coroutines.launch
import com.dede.android_eggs.resources.R as StringsR

@Stable
class PermissionRequester internal constructor(
    private val onRequest: (onGranted: () -> Unit) -> Unit,
) {
    fun request(onGranted: () -> Unit) {
        onRequest(onGranted)
    }
}

@Composable
fun rememberPermissionRequester(
    permissions: Array<String>,
    isNotRequire: Boolean = false,
    requirePrivacyPolicy: Boolean = true,
    title: String = stringResource(StringsR.string.dialog_permission_required_title),
    rationaleMessage: String = stringResource(StringsR.string.dialog_permission_required_message),
    settingsMessage: String = stringResource(StringsR.string.dialog_permission_denied_settings_message),
    onDenied: () -> Unit = {},
): PermissionRequester {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val overlayManager = LocalOverlayManager.currentOutInspectionMode
    val scope = rememberCoroutineScope()
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showRationaleDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val pending = pendingAction
        pendingAction = null
        if (result.all { it.value }) {
            pending?.invoke()
        } else {
            val canAskAgain = activity != null && permissions.any { permission ->
                ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
            }
            if (!canAskAgain) {
                showSettingsDialog = true
            } else {
                onDenied()
            }
        }
    }

    if (showRationaleDialog) {
        AlertDialog(
            onDismissRequest = {
                pendingAction = null
                showRationaleDialog = false
            },
            title = {
                Text(text = title)
            },
            text = {
                Text(text = rationaleMessage)
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingAction = null
                        showRationaleDialog = false
                    }
                ) {
                    Text(text = stringResource(android.R.string.cancel))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRationaleDialog = false
                        launcher.launch(permissions)
                    }
                ) {
                    Text(text = stringResource(android.R.string.ok))
                }
            },
        )
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = {
                Text(text = title)
            },
            text = {
                Text(text = settingsMessage)
            },
            dismissButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text(text = stringResource(android.R.string.cancel))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSettingsDialog = false
                        openAppDetailsSettings(context, onFailure = onDenied)
                    }
                ) {
                    Text(text = stringResource(StringsR.string.action_goto_settings))
                }
            },
        )
    }

    fun proceedWithPermissionCheck(onGranted: () -> Unit) {
        val shouldShowRationale = activity != null && permissions.any { permission ->
            ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
        }
        pendingAction = onGranted
        if (shouldShowRationale) {
            showRationaleDialog = true
        } else {
            launcher.launch(permissions)
        }
    }

    return remember(
        permissions,
        isNotRequire,
        requirePrivacyPolicy,
        context,
        activity,
        overlayManager,
        scope,
        launcher,
    ) {
        PermissionRequester { onGranted ->
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M ||
                isNotRequire ||
                context.checkSelfPermissions(*permissions)
            ) {
                onGranted()
                return@PermissionRequester
            }
            if (requirePrivacyPolicy && !AppSettings.isPrivacyPolicyAgreed(context)) {
                if (overlayManager == null) {
                    onDenied()
                    return@PermissionRequester
                }
                scope.launch {
                    overlayManager.awaitDialog(OverlayRoute.WelcomeDialog())
                    if (AppSettings.isPrivacyPolicyAgreed(context)) {
                        proceedWithPermissionCheck(onGranted)
                    } else {
                        onDenied()
                    }
                }
                return@PermissionRequester
            }
            proceedWithPermissionCheck(onGranted)
        }
    }
}

private fun openAppDetailsSettings(context: Context, onFailure: () -> Unit) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null),
    )
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        context.toast("🚫")
        onFailure()
    }
}
