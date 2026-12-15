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
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.dede.android_eggs.composable.appbar.LocalHazeEnabled
import com.dede.android_eggs.composable.appbar.LocalOverlayHazeState
import com.dede.android_eggs.local_provider.rememberCustomTabsUriHandler
import com.dede.android_eggs.navigation.EasterEggsDestination
import com.dede.android_eggs.navigation.EasterEggsDestination.EasterEggs
import com.dede.android_eggs.navigation.LocalNavigator
import com.dede.android_eggs.navigation.LocalOverlayManager
import com.dede.android_eggs.navigation.LocalResultStore
import com.dede.android_eggs.navigation.Navigator
import com.dede.android_eggs.navigation.Navigator.Companion.rememberNavigator
import com.dede.android_eggs.navigation.OverlayContentProvider
import com.dede.android_eggs.navigation.OverlayManager
import com.dede.android_eggs.navigation.OverlayRoute
import com.dede.android_eggs.navigation.rememberResultStore
import com.dede.android_eggs.preferences.AppSettings
import com.dede.android_eggs.settings_state.rememberPrefValue
import com.dede.android_eggs.views.main.compose.LocalKonfettiState
import com.dede.android_eggs.views.main.compose.rememberKonfettiController
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.LocalHazeBlurStyle
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

// TODO: Replace custom transitions with Material 3 HorizontalSharedAxisNavigationTransitions
//  (forwardTransform / backwardTransform, and predictiveBackTransform once nav3 1.3+ is stable)
//  after upgrading compose-bom to a version that includes material3 1.6+.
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
    val navigator = rememberNavigator(startRoute = EasterEggs)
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
        // Destinations are contributed via Hilt @IntoSet multibinding at runtime, so Nav3's
        // compile-time reified entry<K>() DSL cannot be used directly. Resolving by key::class
        // still supports parameterized routes such as CatEditor(seed).
        val entryProvider = remember(destinations) {
            val destinationsByClass = buildMap(destinations.size) {
                for (destination in destinations) {
                    val previous = put(destination.route::class, destination)
                    require(previous == null) {
                        "Duplicate destination registered for route ${destination.route::class}"
                    }
                }
            }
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
            OverlayAccessibilityContainer(
                overlayManager = overlayManager,
                modifier = Modifier.fillMaxSize(),
            ) {
                EasterEggsNavDisplay(
                    navigator = navigator,
                    entryProvider = entryProvider,
                    hazeEnabled = hazeEnabled,
                    overlayHazeState = overlayHazeState,
                )
            }

            LaunchOverlayFlow(overlayManager = overlayManager, navigator = navigator)

            OverlayHost(
                overlayManager = overlayManager,
                contentProviders = overlayContentProviders,
            )
        }
    }
}

@Composable
private fun OverlayAccessibilityContainer(
    overlayManager: OverlayManager,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val overlayRoute by overlayManager.currentRoute.collectAsStateWithLifecycle()
    Box(
        modifier = modifier.then(
            // A window of its own already keeps the content behind it out of reach
            // of accessibility services, an overlay in this window does not.
            if (overlayRoute is OverlayRoute.InWindowOverlay) {
                Modifier.semantics { hideFromAccessibility() }
            } else {
                Modifier
            }
        ),
    ) {
        content()
    }
}

@Composable
private fun EasterEggsNavDisplay(
    navigator: Navigator,
    entryProvider: (NavKey) -> NavEntry<NavKey>,
    hazeEnabled: Boolean,
    overlayHazeState: HazeState,
) {
    NavDisplay(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (hazeEnabled) {
                    Modifier.hazeSource(overlayHazeState)
                } else {
                    Modifier
                }
            ),
        backStack = navigator.backStack,
        onBack = { navigator.goBack() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider,
        transitionSpec = { navTransition() },
        popTransitionSpec = { popTransition() },
        predictivePopTransitionSpec = { popTransition() },
    )
}
