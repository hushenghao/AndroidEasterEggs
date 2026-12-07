package com.dede.android_eggs.views.main.compose

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.lifecycleScope
import com.dede.android_eggs.local_provider.currentOutInspectionMode
import com.dede.android_eggs.navigation.LocalOverlayManager
import com.dede.android_eggs.navigation.OverlayManager
import com.dede.android_eggs.navigation.OverlayRoute
import com.dede.android_eggs.preferences.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Coordinates [AppSettings.isPrivacyPolicyAgreed] checks with [OverlayRoute.WelcomeDialog] across
 * Compose UI and [ComponentActivity] entry points.
 */
@Stable
class PrivacyPolicyGuard internal constructor(
    private val context: Context,
    private val overlayManager: OverlayManager?,
    private val scope: CoroutineScope,
) {
    val isAgreed: Boolean
        get() = AppSettings.isPrivacyPolicyAgreed(context)

    /**
     * Invokes [onAgreed] immediately if consent is already granted; otherwise shows the welcome
     * dialog and invokes [onAgreed] only if the user agrees.
     */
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

    /**
     * Prompts with the welcome dialog if not yet agreed, then always invokes [onComplete] with the
     * resulting agreement state so non-blocking flows can proceed in degraded mode.
     */
    fun promptIfNeeded(
        showKonfetti: Boolean = false,
        onComplete: (agreed: Boolean) -> Unit,
    ) {
        if (isAgreed) {
            onComplete(true)
            return
        }
        scope.launch {
            val agreed = awaitAgreed(showKonfetti = showKonfetti)
            onComplete(agreed)
        }
    }

    /**
     * Suspends until privacy policy agreement is resolved. Reuses an already open
     * [OverlayRoute.WelcomeDialog] to avoid duplicate dialogs during cold start; [showKonfetti]
     * defaults to `false` so feature-triggered prompts do not play launch confetti.
     */
    suspend fun awaitAgreed(showKonfetti: Boolean = false): Boolean {
        if (isAgreed) {
            return true
        }
        val manager = overlayManager ?: return false
        if (manager.currentRoute.value is OverlayRoute.WelcomeDialog) {
            manager.currentRoute.first { it == null }
        } else {
            manager.awaitDialog(OverlayRoute.WelcomeDialog(showKonfetti = showKonfetti))
        }
        return isAgreed
    }

    companion object {
        /**
         * Creates a [PrivacyPolicyGuard] bound to [activity]'s lifecycle scope for non-Compose
         * callers such as [com.dede.android_eggs.views.main.util.IntentHandler].
         */
        fun from(
            activity: ComponentActivity,
            overlayManager: OverlayManager,
        ): PrivacyPolicyGuard {
            return PrivacyPolicyGuard(
                context = activity,
                overlayManager = overlayManager,
                scope = activity.lifecycleScope,
            )
        }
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
