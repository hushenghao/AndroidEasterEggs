@file:OptIn(ExperimentalMaterial3Api::class)

package com.dede.android_eggs.views.main.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.DismissibleDrawerSheet
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.dede.android_eggs.composable.WindowWidthPane
import com.dede.android_eggs.composable.appbar.HazeScaffold
import com.dede.android_eggs.composable.appbar.HazeScaffoldDefaults.hazeAppBar
import com.dede.android_eggs.composable.appbar.LocalHazeState
import com.dede.android_eggs.composable.currentWindowWidthPane
import com.dede.android_eggs.data.EasterEggRepository
import com.dede.android_eggs.egg_stats.EggStatsRepository
import com.dede.android_eggs.egg_stats.EggStatsSummary
import com.dede.android_eggs.navigation.EasterEggsDestination
import com.dede.android_eggs.preferences.AppSettings
import com.dede.android_eggs.settings_state.rememberPrefValue
import com.dede.android_eggs.settings_ui.basic.SettingPrefUtil
import com.dede.android_eggs.ui.composes.ReverseDismissibleNavigationDrawer
import com.dede.android_eggs.ui.composes.ReverseModalNavigationDrawer
import com.dede.android_eggs.ui.composes.ReversePermanentNavigationDrawer
import com.dede.android_eggs.util.OrientationAngleSensor
import com.dede.android_eggs.util.compose.only
import com.dede.android_eggs.views.main.util.EasterEggLogoSensorMatrixConvert
import com.dede.android_eggs.views.settings.SettingsContent
import com.dede.android_eggs.views.settings.SettingsScreen
import com.dede.android_eggs.views.settings.compose.options.IconVisualEffectsPrefUtil
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch
import javax.inject.Inject

@Module
@InstallIn(SingletonComponent::class)
object EasterEggsScreen : EasterEggsDestination, EasterEggsDestination.Provider {
    override val route: NavKey = EasterEggsDestination.EasterEggs

    @Composable
    override fun Content(route: NavKey) {
        EasterEggScreen()
    }

    @IntoSet
    @Provides
    override fun provider(): EasterEggsDestination = this
}

@HiltViewModel
class EasterEggViewModel @Inject constructor(
    repository: EasterEggRepository,
    eggStatsRepository: EggStatsRepository,
) : ViewModel() {
    val easterEggs = repository.easterEggs
    val releaseDateLookup = repository::findReleaseDateByVersion
    val eggStatsSummaries = eggStatsRepository.observeSummaries()
}

@Composable
fun EasterEggScreen(
    viewModel: EasterEggViewModel = hiltViewModel(),
) {
    val context = LocalContext.current

    val logoSensor = remember { EasterEggLogoSensorMatrixConvert() }
    if (IconVisualEffectsPrefUtil.isSupported()) {
        val lifecycleOwner = LocalLifecycleOwner.current
        val iconVisualEffectsEnabled =
            rememberPrefValue(AppSettings.iconVisualEffects) == SettingPrefUtil.ON
        val privacyPolicyAgreed = rememberPrefValue(AppSettings.privacyPolicyAgreed)
        DisposableEffect(iconVisualEffectsEnabled, privacyPolicyAgreed) {
            var orientationAngleSensor: OrientationAngleSensor? = null
            if (iconVisualEffectsEnabled && privacyPolicyAgreed) {
                orientationAngleSensor = OrientationAngleSensor(
                    context, lifecycleOwner, logoSensor
                )
            }
            onDispose {
                orientationAngleSensor?.destroy()
                orientationAngleSensor = null
            }
        }
    }

    val konfettiController = LocalKonfettiState.current
    val highestCount = rememberPrefValue(AppSettings.highestEggCount)
    val summaries by viewModel.eggStatsSummaries.collectAsStateWithLifecycle()
    val statsMap = remember(summaries) {
        summaries.associateBy { it.eggKey }
    }
    CompositionLocalProvider(
        LocalEasterEggLogoSensor provides logoSensor,
    ) {
        when (currentWindowWidthPane()) {
            WindowWidthPane.COMPACT -> {
                EggScreenScaffoldCompact(viewModel, highestCount, statsMap)
            }
            WindowWidthPane.MEDIUM -> {
                EggScreenScaffoldMedium(viewModel, highestCount, statsMap)
            }
            WindowWidthPane.EXPANDED -> {
                EggScreenScaffoldExpanded(viewModel, highestCount, statsMap)
            }
        }

        Konfetti(
            visible = konfettiController.visible,
            onFinished = konfettiController::dismiss
        )
    }
}

@Composable
private fun EggScreenScaffoldCompact(
    viewModel: EasterEggViewModel,
    highestCount: Int,
    statsMap: Map<String, EggStatsSummary>,
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    ReverseModalNavigationDrawer(
        drawerContent = {
            ModalDrawerSheet(
                drawerShape = MaterialTheme.shapes.extraLarge.copy(
                    topEnd = CornerSize(0.dp),
                    bottomEnd = CornerSize(0.dp),
                ),
                windowInsets = WindowInsets(0, 0, 0, 0),
            ) {
                val containerSize = LocalWindowInfo.current.containerSize
                val maxWidth = with(LocalDensity.current) {
                    minOf(containerSize.width, containerSize.height).toDp() * 0.8f
                }
                Box(modifier = Modifier.sizeIn(maxWidth = maxWidth)) {
                    SettingsScreen(drawerState)
                }
            }
            CloseDrawerOnBack(drawerState)
        },
        drawerState = drawerState,
    ) {
        val searchBarState = rememberBottomSearchBarState()
        EggScreenScaffold(
            drawerState = drawerState,
            searchBarState = searchBarState,
        ) { contentPadding ->
            EasterEggList(
                easterEggs = viewModel.easterEggs,
                releaseDateLookup = viewModel.releaseDateLookup,
                searchText = searchBarState.text,
                contentPadding = contentPadding,
                highestCount = highestCount,
                searchBarVisible = searchBarState.visible,
                statsMap = statsMap,
            )
        }
    }
}

private val MaxDrawerWidth = 300.dp

@Composable
fun SettingsDrawerEndPane(contentPadding: PaddingValues) {
    SettingsContent(
        modifier = Modifier
            .sizeIn(maxWidth = MaxDrawerWidth)
            .padding(end = 12.dp),
        contentPadding = contentPadding.only(WindowInsetsSides.Vertical + WindowInsetsSides.End),
    )
}

@Composable
private fun EggScreenScaffoldMedium(
    viewModel: EasterEggViewModel,
    highestCount: Int,
    statsMap: Map<String, EggStatsSummary>,
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val searchBarState = rememberBottomSearchBarState()
    EggScreenScaffold(
        drawerState = drawerState,
        searchBarState = searchBarState,
    ) { contentPadding ->
        ReverseDismissibleNavigationDrawer(
            drawerContent = {
                DismissibleDrawerSheet(
                    drawerState = drawerState,
                    windowInsets = WindowInsets(0, 0, 0, 0),
                ) {
                    SettingsDrawerEndPane(contentPadding)
                }
                CloseDrawerOnBack(drawerState)
            },
            drawerState = drawerState,
        ) {
            EasterEggList(
                easterEggs = viewModel.easterEggs,
                releaseDateLookup = viewModel.releaseDateLookup,
                searchText = searchBarState.text,
                contentPadding = contentPadding.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start),
                highestCount = highestCount,
                searchBarVisible = searchBarState.visible,
                statsMap = statsMap,
            )
        }
    }
}

@Composable
private fun EggScreenScaffoldExpanded(
    viewModel: EasterEggViewModel,
    highestCount: Int,
    statsMap: Map<String, EggStatsSummary>,
) {
    val searchBarState = rememberBottomSearchBarState()
    EggScreenScaffold(
        drawerState = null,
        showSettingsAction = false,
        searchBarState = searchBarState,
    ) { contentPadding ->
        ReversePermanentNavigationDrawer(
            drawerContent = {
                PermanentDrawerSheet(
                    windowInsets = WindowInsets(0, 0, 0, 0)
                ) {
                    SettingsDrawerEndPane(contentPadding)
                }
            },
        ) {
            EasterEggList(
                easterEggs = viewModel.easterEggs,
                releaseDateLookup = viewModel.releaseDateLookup,
                searchText = searchBarState.text,
                contentPadding = contentPadding.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start),
                highestCount = highestCount,
                searchBarVisible = searchBarState.visible,
                statsMap = statsMap,
            )
        }
    }
}

@Composable
private fun EggScreenScaffold(
    searchBarState: BottomSearchBarState,
    drawerState: DrawerState? = null,
    showSettingsAction: Boolean = true,
    content: @Composable (contentPadding: PaddingValues) -> Unit,
) {
    val contentHazeState = rememberHazeState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    CompositionLocalProvider(LocalHazeState provides contentHazeState) {
        Box(modifier = Modifier.fillMaxSize()) {
            HazeScaffold(
                contentHazeState = contentHazeState,
                scrollBehavior = scrollBehavior,
                topBar = {
                    MainTitleBar(
                        modifier = Modifier.hazeAppBar(contentHazeState),
                        searchBarState = searchBarState,
                        drawerState = drawerState,
                        showSettingsAction = showSettingsAction,
                        scrollBehavior = scrollBehavior,
                    )
                },
            ) { contentPadding ->
                content(contentPadding)
            }

            BottomSearchBar(
                modifier = Modifier.align(Alignment.BottomCenter),
                state = searchBarState,
            )
        }
    }
}

/**
 * Closes the navigation drawer on system back while it is open.
 *
 * Uses the navigationevent [NavigationBackHandler] (not the legacy
 * `BackHandler`) so it takes priority over [androidx.navigation3.ui.NavDisplay]'s
 * own back handling, which would otherwise swallow the event.
 */
@Composable
private fun CloseDrawerOnBack(drawerState: DrawerState) {
    val scope = rememberCoroutineScope()
    val state = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = state,
        isBackEnabled = drawerState.targetValue == DrawerValue.Open,
        onBackCompleted = { scope.launch { drawerState.close() } },
    )
}
