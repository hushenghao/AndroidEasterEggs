package com.dede.android_eggs.views.main

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.NavDisplay
import com.dede.android_eggs.composable.appbar.LocalHazeEnabled
import com.dede.android_eggs.composable.appbar.LocalOverlayHazeState
import com.dede.android_eggs.local_provider.rememberCustomTabsUriHandler
import com.dede.android_eggs.navigation.EasterEggsDestination
import com.dede.android_eggs.navigation.EasterEggsDestination.EasterEggs
import com.dede.android_eggs.navigation.LocalNavigator
import com.dede.android_eggs.navigation.LocalOverlayManager
import com.dede.android_eggs.navigation.LocalResultStore
import com.dede.android_eggs.navigation.Navigator.Companion.rememberNavigator
import com.dede.android_eggs.navigation.OverlayContentProvider
import com.dede.android_eggs.navigation.OverlayManager
import com.dede.android_eggs.navigation.OverlayRoute
import com.dede.android_eggs.navigation.rememberNavigationState
import com.dede.android_eggs.navigation.rememberResultStore
import com.dede.android_eggs.navigation.toEntries
import com.dede.android_eggs.preferences.AppSettings
import com.dede.android_eggs.settings_state.rememberPrefValue
import com.dede.android_eggs.views.main.compose.LocalKonfettiState
import com.dede.android_eggs.views.main.compose.rememberKonfettiController
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.LocalHazeBlurStyle
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

private const val DURATION = 400
private const val SCALE = 0.88f
private const val ALPHA = 0.6f

private fun navTransition(): ContentTransform {
    return ContentTransform(
        targetContentEnter = fadeIn(animationSpec = tween(DURATION), initialAlpha = ALPHA) +
                scaleIn(animationSpec = tween(DURATION), initialScale = SCALE) +
                slideInHorizontally(animationSpec = tween(DURATION)) { it },
        initialContentExit = slideOutHorizontally(animationSpec = tween(DURATION))
    )
}

private fun popTransition(): ContentTransform {
    return ContentTransform(
        targetContentEnter = fadeIn(animationSpec = tween(DURATION), initialAlpha = ALPHA) +
                scaleIn(animationSpec = tween(DURATION), initialScale = SCALE) +
                slideInHorizontally(animationSpec = tween(DURATION)),
        initialContentExit = slideOutHorizontally(animationSpec = tween(DURATION)) { it }
    )
}

@Composable
fun EasterEggsNavHost(
    destinations: Set<@JvmSuppressWildcards EasterEggsDestination>,
    overlayContentProviders: Set<@JvmSuppressWildcards OverlayContentProvider>,
    overlayManager: OverlayManager,
    modifier: Modifier = Modifier,
) {
    val navigationState = rememberNavigationState(startRoute = EasterEggs)
    val navigator = rememberNavigator(navigationState)
    val resultStore = rememberResultStore()
    val konfettiController = rememberKonfettiController()
    val uriHandler = rememberCustomTabsUriHandler()
    // Sources everything the window draws, so a full screen overlay can blur the whole screen
    // behind it. Screens keep their own content scoped state, see HazeScaffold.
    val overlayHazeState = rememberHazeState()
    val hazeEnabled = rememberPrefValue(AppSettings.hazeBlur)
    val localHazeBlurStyle = LocalHazeBlurStyle.current
    val hazeBlurStyle = remember(localHazeBlurStyle, hazeEnabled) {
        localHazeBlurStyle.then(HazeBlurStyle { blurEnabled(hazeEnabled) })
    }
    CompositionLocalProvider(
        LocalUriHandler provides uriHandler,
        LocalNavigator provides navigator,
        LocalResultStore provides resultStore,
        LocalOverlayManager provides overlayManager,
        LocalKonfettiState provides konfettiController,
        LocalOverlayHazeState provides overlayHazeState,
        LocalHazeBlurStyle provides hazeBlurStyle,
        LocalHazeEnabled provides hazeEnabled,
    ) {
        // Entries are resolved by route class, mirroring the official "direct entry provider
        // function" pattern from the Navigation3 docs (developer.android.com/guide/navigation/
        // navigation-3/basics): parameterized routes like CatEditor(seed) navigate with
        // instances that differ from dest.route, so the nav3 DSL's instance-keyed entry()
        // cannot match them and NavEntry(key) is built manually per resolved destination.
        val entryProvider = remember(destinations) {
            val destinationsByClass = destinations.associateBy { it.route::class }
            val fallback: (NavKey) -> Nothing = { throw IllegalStateException("Unknown screen $it") }
            val lookup: (NavKey) -> NavEntry<NavKey> = { key ->
                val destination = destinationsByClass[key::class] ?: fallback(key)
                NavEntry(key) { destination.Content(key) }
            }
            lookup
        }
        // Overlays which are not windows of their own draw in this Box, above the navigation
        // content, and being the topmost hit target they also keep it from being touched.
        Box(modifier = modifier.fillMaxSize()) {
            val overlayRoute by overlayManager.currentRoute.collectAsStateWithLifecycle()
            NavDisplay(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (hazeEnabled) {
                            Modifier.hazeSource(overlayHazeState)
                        } else {
                            Modifier
                        }
                    )
                    .then(
                        // A window of its own already keeps the content behind it out of reach
                        // of accessibility services, an overlay in this window does not.
                        if (overlayRoute is OverlayRoute.InWindowOverlay) {
                            Modifier.semantics { hideFromAccessibility() }
                        } else {
                            Modifier
                        }
                    ),
                entries = navigationState.toEntries(entryProvider),
                onBack = { navigator.goBack() },
                transitionSpec = { navTransition() },
                popTransitionSpec = { popTransition() },
                predictivePopTransitionSpec = { popTransition() },
            )

            LaunchOverlayFlow(overlayManager = overlayManager, navigator = navigator)

            OverlayHost(
                overlayManager = overlayManager,
                contentProviders = overlayContentProviders,
            )
        }
    }
}
