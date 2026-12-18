@file:OptIn(ExperimentalLayoutApi::class)

package com.dede.android_eggs.views.main.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dede.android_eggs.egg_stats.EggLaunchSource
import com.dede.android_eggs.egg_stats.EggStatsSummary
import com.dede.android_eggs.icon_shape.IconShapePrefUtil
import com.dede.android_eggs.preferences.AppSettings
import com.dede.android_eggs.settings_state.rememberPrefValue
import com.dede.android_eggs.ui.composes.PHI
import com.dede.android_eggs.ui.composes.SnapshotView
import com.dede.android_eggs.ui.composes.icons.rounded.BookmarkAddOutline
import com.dede.android_eggs.views.main.util.EasterEggHelp
import com.dede.android_eggs.views.main.util.EasterEggShortcutsHelp
import com.dede.android_eggs.views.main.util.EggActionHelp
import com.dede.basic.provider.AndroidVersion
import com.dede.basic.provider.BaseEasterEgg
import com.dede.basic.provider.EasterEgg
import com.dede.basic.provider.EasterEggGroup
import com.dede.basic.provider.ReleaseType
import com.dede.basic.utils.AppLocaleDateFormatter
import java.time.YearMonth
import com.dede.android_eggs.resources.R as StringsR

@Composable
@Preview
fun EasterEggHighestItem(
    modifier: Modifier = Modifier,
    base: BaseEasterEgg = EasterEggHelp.previewEasterEggs().first(),
    releaseDateLookup: (AndroidVersion) -> YearMonth? = { null },
    statsMap: Map<String, EggStatsSummary> = emptyMap(),
    launchSource: EggLaunchSource = EggLaunchSource.LIST,
) {
    val context = LocalContext.current
    val privacyGuard = rememberPrivacyPolicyGuard()
    val easterEggState = rememberEasterEggState(base)
    val egg = easterEggState.getEasterEgg()
    Card(
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surfaceColorAtElevation(2.dp),
            contentColor = colorScheme.onSurface,
        ),
        shape = shapes.extraLarge,
        modifier = modifier
            .fillMaxWidth(),
        onClick = {
            EggActionHelp.launchEgg(context, egg, launchSource, privacyGuard)
        }
    ) {
        val snapshot = remember(egg) {
            egg.provideSnapshotProvider()
        }
        SnapshotView(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(PHI),
            shape = RoundedCornerShape(0f),
            snapshot = snapshot
        )

        EasterEggItemContent(
            eggState = easterEggState,
            releaseDateLookup = releaseDateLookup,
            playCount = statsMap[egg.id]?.playCount ?: 0,
        )
    }
}

@Composable
@Preview
fun EasterEggSimpleItem(
    modifier: Modifier = Modifier,
    base: BaseEasterEgg = EasterEggHelp.previewEasterEggs().first(),
    releaseDateLookup: (AndroidVersion) -> YearMonth? = { null },
    statsMap: Map<String, EggStatsSummary> = emptyMap(),
    launchSource: EggLaunchSource = EggLaunchSource.LIST,
    interactive: Boolean = true,
) {
    val context = LocalContext.current
    val privacyGuard = rememberPrivacyPolicyGuard()
    val easterEggState = rememberEasterEggState(base)
    val egg = easterEggState.getEasterEgg()
    val cardColors = CardDefaults.cardColors(
        containerColor = colorScheme.surfaceColorAtElevation(2.dp),
        contentColor = colorScheme.onSurface,
    )
    val cardContent: @Composable () -> Unit = {
        EasterEggItemContent(
            eggState = easterEggState,
            releaseDateLookup = releaseDateLookup,
            playCount = statsMap[egg.id]?.playCount ?: 0,
            interactive = interactive,
        )
    }
    if (interactive) {
        Card(
            colors = cardColors,
            shape = shapes.extraLarge,
            modifier = modifier.fillMaxWidth(),
            onClick = {
                EggActionHelp.launchEgg(context, egg, launchSource, privacyGuard)
            },
        ) {
            cardContent()
        }
    } else {
        Card(
            colors = cardColors,
            shape = shapes.extraLarge,
            modifier = modifier.fillMaxWidth(),
        ) {
            cardContent()
        }
    }
}

@Composable
private fun Chip(
    text: String,
    colors: CardColors = CardDefaults.cardColors(),
) {
    Card(
        shape = CircleShape,
        colors = colors,
    ) {
        Text(
            text = text,
            style = typography.labelMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Stable
private class EasterEggState(val base: BaseEasterEgg, index: Int) {
    private val indexState: MutableState<Int> = mutableIntStateOf(index)

    val isGroup: Boolean get() = base is EasterEggGroup

    fun getEasterEgg(): EasterEgg {
        return when (base) {
            is EasterEgg -> base
            is EasterEggGroup -> base.eggs[indexState.value]
            else -> throw IllegalArgumentException("Unknown EasterEgg type: ${base::class.java.name}")
        }
    }

    fun selectedEgg(newIndex: Int) {
        if (base is EasterEggGroup) {
            val index = newIndex.coerceIn(0, base.eggs.size - 1)
            base.selectedIndex = index
            indexState.value = index
        }
    }
}

@Composable
private fun rememberEasterEggState(base: BaseEasterEgg): EasterEggState {
    return remember(base) {
        EasterEggState(base, if (base is EasterEggGroup) base.selectedIndex else 0)
    }
}

@Composable
private fun EasterEggItemContent(
    modifier: Modifier = Modifier,
    eggState: EasterEggState,
    releaseDateLookup: (AndroidVersion) -> YearMonth?,
    playCount: Int,
    interactive: Boolean = true,
) {
    val context = LocalContext.current
    val egg = eggState.getEasterEgg()

    val androidVersion = remember(egg.versions, context) {
        EasterEggHelp.VersionFormatter.create(egg.versions, egg.nicknameRes)
            .format(context)
    }
    val apiLevel = remember(egg.versions, context) {
        EasterEggHelp.ApiLevelFormatter.create(egg.versions).format(context)
    }
    val dateFormat = remember(LocalConfiguration.current) {
        AppLocaleDateFormatter.getInstance("MMM yyyy")
    }
    Box(modifier = modifier) {
        if (rememberPrefValue(AppSettings.eggItemBackdropBlur)) {
            Box(
                modifier = Modifier.matchParentSize(),
                contentAlignment = Alignment.CenterEnd,
            ) {
                EasterEggLogoBackdrop(
                    res = egg.iconRes,
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(1f),
                )
            }
        }
        Column {
            Row(
                modifier = Modifier
                    .padding(start = 18.dp, top = 14.dp, end = 18.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .weight(1f, true)
                ) {
                    Text(
                        text = stringResource(id = egg.nameRes),
                        style = typography.headlineSmall,
                    )
                    Row(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .clip(shapes.extraSmall)
                            .let {
                                if (interactive) {
                                    it.withEasterEggGroupSelector(eggState.base) { index ->
                                        eggState.selectedEgg(index)
                                    }
                                } else {
                                    it
                                }
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = androidVersion,
                            style = typography.bodyMedium,
                            // Weighted children are measured last, so the group
                            // arrow icon keeps its space when the text wraps.
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (eggState.isGroup) {
                            Icon(
                                modifier = Modifier
                                    .padding(start = 4.dp)
                                    .size(22.dp),
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = stringResource(StringsR.string.pref_title_language_more)
                            )
                        }
                    }
                }
                EasterEggLogo(egg = egg, sensor = interactive)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FlowRow(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 18.dp, end = 0.dp, top = 12.dp, bottom = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Chip(text = apiLevel)
                    val releaseDate = if (LocalInspectionMode.current) {
                        YearMonth.now()
                    } else {
                        releaseDateLookup(egg.primaryVersion)
                    }
                    if (releaseDate != null) {
                        Chip(text = dateFormat.format(releaseDate))
                    }
                    if (egg.version.releaseType == ReleaseType.DEV) {
                        Chip(
                            text = stringResource(StringsR.string.label_egg_unplayable),
                            colors = CardDefaults.cardColors(
                                containerColor = colorScheme.secondaryContainer,
                                contentColor = colorScheme.onSecondaryContainer,
                            ),
                        )
                    } else if (playCount > 0) {
                        Chip(
                            text = stringResource(
                                StringsR.string.egg_stats_played_count,
                                playCount,
                            )
                        )
                    }
                }

                val isSupportShortcut = remember(egg) {
                    EasterEggShortcutsHelp.isSupportShortcut(egg)
                }
                if (isSupportShortcut) {
                    if (interactive) {
                        IconButton(
                            onClick = {
                                EasterEggShortcutsHelp.pinShortcut(context, egg)
                            },
                            shape = IconShapePrefUtil.getIconShape(),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BookmarkAddOutline,
                                contentDescription = stringResource(id = StringsR.string.label_add_shortcut)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier.size(48.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BookmarkAddOutline,
                                contentDescription = stringResource(id = StringsR.string.label_add_shortcut)
                            )
                        }
                    }
                }
            }
        }
    }
}
