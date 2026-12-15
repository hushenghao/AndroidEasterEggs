package com.dede.android_eggs.my_eggs.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import com.dede.android_eggs.egg_stats.EggLaunchSource
import com.dede.android_eggs.egg_stats.EggStatsRepository
import com.dede.android_eggs.egg_stats.EggStatsSummary
import com.dede.android_eggs.icon_shape.IconShapePrefUtil
import com.dede.android_eggs.my_eggs.MyEggLauncher
import com.dede.android_eggs.my_eggs.data.MyEggRepository
import com.dede.android_eggs.my_eggs.model.MyEgg
import com.dede.android_eggs.navigation.EasterEggsDestination
import com.dede.android_eggs.navigation.LocalNavigator
import com.dede.android_eggs.settings_ui.basic.ExpandOptionsPref
import com.dede.android_eggs.settings_ui.basic.OptionShapes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import com.dede.android_eggs.resources.R as StringsR

@HiltViewModel
class MyEggsPrefViewModel @Inject constructor(
    myEggRepository: MyEggRepository,
    eggStatsRepository: EggStatsRepository,
) : ViewModel() {
    val eggs = myEggRepository.eggs
    val summaries = eggStatsRepository.observeSummaries()
}

@Composable
fun MyEggsPref() {
    if (LocalInspectionMode.current) {
        MyEggsPrefContent(eggs = emptyList(), statsMap = emptyMap())
        return
    }
    val viewModel: MyEggsPrefViewModel = hiltViewModel()
    val eggs by viewModel.eggs.collectAsStateWithLifecycle()
    val summaries by viewModel.summaries.collectAsStateWithLifecycle()
    val sortedEggs = remember(eggs) {
        eggs.orEmpty().sortedByDescending { it.updatedAt }
    }
    val statsMap = remember(summaries) {
        summaries.associateBy { it.eggKey }
    }
    MyEggsPrefContent(
        eggs = sortedEggs,
        statsMap = statsMap,
    )
}

@Preview
@Composable
private fun MyEggsPrefContent(
    eggs: List<MyEgg> = emptyList(),
    statsMap: Map<String, EggStatsSummary> = emptyMap(),
) {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val onCreate = dropUnlessResumed {
        navigator.navigate(EasterEggsDestination.MyEggEditor())
    }
    val totalCount = eggs.size + 1

    ExpandOptionsPref(
        leadingIcon = Icons.Rounded.Egg,
        title = stringResource(StringsR.string.my_eggs_title),
    ) {
        eggs.forEachIndexed { index, egg ->
            MyEggCard(
                egg = egg,
                playCount = statsMap[egg.id]?.playCount ?: 0,
                shape = OptionShapes.indexOfShape(index, totalCount),
                containerColor = colorScheme.surface,
                onOpen = {
                    MyEggLauncher.launch(context, egg, EggLaunchSource.OTHER)
                },
                onEdit = dropUnlessResumed {
                    navigator.navigate(EasterEggsDestination.MyEggEditor(egg.id))
                },
            )
        }
        MyEggsEmptyInviteCard(
            shape = OptionShapes.indexOfShape(eggs.size, totalCount),
            onClick = onCreate,
        )
    }
}

@Composable
private fun MyEggsEmptyInviteCard(
    shape: Shape = OptionShapes.borderShape,
    onClick: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        shape = shape,
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 12.dp, end = 14.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(IconShapePrefUtil.getIconShape())
                    .background(colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddPhotoAlternate,
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(26.dp),
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
            ) {
                Text(
                    text = stringResource(StringsR.string.my_eggs_create),
                    style = typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(StringsR.string.my_eggs_section_hint),
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
    }
}
