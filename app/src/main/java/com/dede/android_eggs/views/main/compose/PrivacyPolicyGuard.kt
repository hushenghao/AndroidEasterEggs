package com.dede.android_eggs.views.main.compose

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.dede.android_eggs.local_provider.currentOutInspectionMode
import com.dede.android_eggs.navigation.LocalOverlayManager
import com.dede.android_eggs.navigation.OverlayManager
import com.dede.android_eggs.navigation.OverlayRoute
import com.dede.android_eggs.preferences.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Stable
class PrivacyPolicyGuard internal constructor(
    private val context: Context,
    private val overlayManager: OverlayManager?,
    private val scope: CoroutineScope,
) {
    val isAgreed: Boolean
        get() = AppSettings.isPrivacyPolicyAgreed(context)

    fun requireAgreed(onAgreed: () -> Unit) {
        if (isAgreed) {
            onAgreed()
            return
        }
        scope.launch {
            if (awaitAgreed()) {
                onAgreed()
            }
        }
    }

    suspend fun awaitAgreed(): Boolean {
        if (isAgreed) {
            return true
        }
        overlayManager?.awaitDialog(OverlayRoute.WelcomeDialog)
        return isAgreed
    }
}

@Composable
fun rememberPrivacyPolicyGuard(): PrivacyPolicyGuard {
    val context = LocalContext.current
    val overlayManager = LocalOverlayManager.currentOutInspectionMode
    val scope = rememberCoroutineScope()
    return remember(context, overlayManager, scope) {
        PrivacyPolicyGuard(
            context = context,
            overlayManager = overlayManager,
            scope = scope,
        )
    }
}
