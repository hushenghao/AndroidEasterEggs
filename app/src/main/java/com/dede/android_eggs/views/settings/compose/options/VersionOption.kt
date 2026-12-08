package com.dede.android_eggs.views.settings.compose.options

import android.util.Log
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dede.android_eggs.R
import com.dede.android_eggs.composable.markdown.MarkdownText
import com.dede.android_eggs.flavor.FlavorFeatures
import com.dede.android_eggs.flavor.LatestVersion
import com.dede.android_eggs.icon_shape.IconShapePrefUtil
import com.dede.android_eggs.settings_ui.basic.Option
import com.dede.android_eggs.settings_ui.basic.OptionShapes
import com.dede.android_eggs.settings_ui.basic.imageVectorIconBlock
import com.dede.android_eggs.util.AGPUtils
import com.dede.android_eggs.util.CustomTabsBrowser
import com.dede.android_eggs.util.compareStringVersion
import com.dede.android_eggs.views.main.compose.rememberPrivacyPolicyGuard
import com.dede.basic.Utils
import com.dede.basic.toast
import kotlinx.coroutines.launch
import com.dede.android_eggs.resources.R as StringR


@Composable
fun VersionOption(shape: Shape = OptionShapes.defaultShape) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val [versionName, versionCode] = remember(context) { Utils.getAppVersionPair(context) }
    var newVersion: LatestVersion? by remember { mutableStateOf(null) }
    val resources = LocalResources.current
    Option(
        shape = shape,
        leadingIcon = imageVectorIconBlock(imageVector = Icons.Outlined.NewReleases),
        title = stringResource(R.string.label_version, versionName, versionCode),
        desc = AGPUtils.getVcsRevision(7),
        trailingContent = {
            UpgradeIconButton(
                onNewVersion = { newVersion = it },
            )
        },
        onClick = {
            val revision = AGPUtils.getVcsRevision()
            val uri = if (revision == null) {
                resources.getString(R.string.url_github)
            } else {
                resources.getString(R.string.url_github_commit, revision)
            }
            uriHandler.openUri(uri)
        }
    )
    if (newVersion != null) {
        UpgradeDialog(version = newVersion!!, onDismiss = { newVersion = null })
    }
}

@Composable
private fun UpgradeIconButton(onNewVersion: (LatestVersion) -> Unit) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val privacyGuard = rememberPrivacyPolicyGuard()

    var enabled by remember { mutableStateOf(true) }
    val coroutineScope = rememberCoroutineScope()

    FilledTonalIconButton(
        modifier = Modifier
            .offset(x = 4.dp),// fix padding end of Option
        shape = IconShapePrefUtil.getIconShape(),
        enabled = enabled,
        onClick = onClick@{
            if (activity == null) {
                return@onClick
            }
            coroutineScope.launch {
                enabled = false
                if (!privacyGuard.awaitAgreed()) {
                    enabled = true
                    return@launch
                }

                FlavorFeatures.get().checkUpdate(activity)
                    .onSuccess { latestVersion ->
                        if (compareStringVersion(
                                latestVersion.versionName,
                                Utils.getAppVersionPair(context).first
                            ) > 0
                        ) {
                            onNewVersion(latestVersion)
                        } else {
                            context.toast(StringR.string.toast_no_update_found)
                        }
                    }
                    .onFailure {
                        Log.w(FlavorFeatures.TAG, "checkUpdate failed: ${it.message}", it)
                    }
                enabled = true
            }
        }
    ) {
        Icon(imageVector = Icons.Rounded.Upgrade, contentDescription = null)
    }
}

@Composable
private fun UpgradeDialog(version: LatestVersion, onDismiss: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.NewReleases,
                    contentDescription = null,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(text = version.versionName)
            }
        },
        text = {
            val scrollState = rememberScrollState()
            val resources = LocalResources.current
            val containerSize = LocalWindowInfo.current.containerSize
            val maxContentHeight = with(LocalDensity.current) {
                (containerSize.height.toDp() * 0.48f).coerceAtMost(380.dp)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = maxContentHeight)
                    .verticalScroll(scrollState),
            ) {
                MarkdownText(
                    markdown = version.changelog,
                    issueUrlProvider = { id ->
                        resources.getString(R.string.url_github_issues_id, id)
                    },
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    CustomTabsBrowser.launchUrlByBrowser(context, version.downloadUrl)
                }
            ) {
                Text(text = stringResource(StringR.string.label_update))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(android.R.string.cancel))
            }
        },
    )
}
