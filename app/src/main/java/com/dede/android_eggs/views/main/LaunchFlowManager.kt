package com.dede.android_eggs.views.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.dede.android_eggs.navigation.DeepLink
import com.dede.android_eggs.navigation.Navigator
import com.dede.android_eggs.navigation.OverlayManager
import com.dede.android_eggs.navigation.OverlayRoute
import com.dede.android_eggs.views.main.compose.AnimatorAlertPrefs
import com.dede.android_eggs.views.main.compose.rememberPrivacyPolicyGuard
import com.dede.basic.Utils
import kotlinx.coroutines.flow.filterNotNull

@Composable
fun LaunchOverlayFlow(
    overlayManager: OverlayManager,
    navigator: Navigator,
) {
    val context = LocalContext.current
    val privacyGuard = rememberPrivacyPolicyGuard()

    // Observe pending deep links via StateFlow so onNewIntent works even when the
    // singleTask activity is already in the RESUMED state.
    LaunchedEffect(navigator) {
        DeepLink.pendingNavKey
            .filterNotNull()
            .collect {
                DeepLink.handleNavKey(navigator)
            }
    }

    LaunchedEffect(Unit) {
        // Normal startup enables confetti and shares any in-flight dialog with cold-start intents.
        privacyGuard.awaitAgreed(showKonfetti = true)
        if (!Utils.areAnimatorEnabled(context)
            && !AnimatorAlertPrefs.isDontShowAgain(context)
        ) {
            overlayManager.awaitDialog(OverlayRoute.AnimatorAlertDialog)
        }
    }
}
