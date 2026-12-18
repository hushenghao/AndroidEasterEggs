@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.android_next.egg

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.android_next.egg.schedule.AndroidScheduleArtist
import com.dede.android_eggs.alterable_adaptive_icon.AlterableAdaptiveIcon
import com.dede.android_eggs.composable.DrawableImage
import com.dede.android_eggs.composable.ScrollableModalBottomSheet
import com.dede.android_eggs.icon_shape.IconShapePrefUtil
import com.dede.android_eggs.navigation.OverlayContentProvider
import com.dede.android_eggs.navigation.OverlayRoute
import com.dede.basic.isAdaptiveIconDrawable
import com.dede.basic.requireDrawable
import com.dede.basic.withBackground
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import kotlinx.coroutines.launch
import java.time.LocalDate

object AndroidNextTimelineRoute : OverlayRoute

@Module
@InstallIn(SingletonComponent::class)
object AndroidNextOverlayProvider : OverlayContentProvider {

    override val route: OverlayRoute = AndroidNextTimelineRoute

    @Provides
    @IntoSet
    fun provide(): OverlayContentProvider = this

    @Composable
    override fun Content(onDismiss: () -> Unit) {
        AndroidNextTimelineDialog(
            logoRes = R.drawable.android_18_platlogo,
            onDismiss = onDismiss
        )
    }
}

@Composable
fun AndroidNextTimelineDialog(
    @DrawableRes logoRes: Int = R.drawable.ic_droid_logo,
    @StringRes titleRes: Int = R.string.nickname_android_next,
    onDismiss: () -> Unit = {},
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val androidReleasesUrl = stringResource(R.string.url_android_releases)
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val paddingValues = WindowInsets.safeDrawing.asPaddingValues()
    val released = remember { isReleased() }

    ScrollableModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        scrollState = scrollState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(state = scrollState)
                .padding(horizontal = 24.dp)
                .padding(bottom = 12.dp + paddingValues.calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val isAdaptiveIcon = remember(logoRes) { context.isAdaptiveIconDrawable(logoRes) }
                val iconShape = IconShapePrefUtil.getIconShape()
                if (isAdaptiveIcon) {
                    AlterableAdaptiveIcon(
                        modifier = Modifier.size(42.dp),
                        clipShape = iconShape,
                        res = logoRes,
                    )
                } else {
                    val colorScheme = MaterialTheme.colorScheme
                    val drawable = remember(logoRes, context, colorScheme) {
                        context.requireDrawable(logoRes)
                    }
                    val withBackground = remember(logoRes) { context.withBackground(logoRes) }
                    val logoModifier = if (withBackground) {
                        Modifier
                            .size(42.dp)
                            .clip(iconShape)
                    } else {
                        Modifier.size(42.dp)
                    }
                    DrawableImage(
                        drawable = drawable,
                        contentDescription = null,
                        modifier = logoModifier,
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(id = titleRes),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        itemVerticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Android ${AndroidNextEasterEgg.VERSION.versionName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TimelineStatusChip(
                            isReleased = released,
                            label = stringResource(
                                id = if (released) {
                                    R.string.status_android_released
                                } else {
                                    R.string.summary_android_waiting
                                }
                            ),
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Text(
                    text = stringResource(
                        id = if (released) {
                            R.string.desc_android_released_egg
                        } else {
                            R.string.desc_android_waiting_egg
                        }
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                )
            }

            AndroidScheduleArtist(
                releaseYear = AndroidNextEasterEgg.RELEASE_YEAR,
                betaReleaseMonth = AndroidNextEasterEgg.BETA_RELEASE_MONTH,
                platformStabilityMonth = AndroidNextEasterEgg.PLATFORM_STABILITY_MONTH,
                releaseMonth = AndroidNextEasterEgg.RELEASE_MONTH,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = {
                    scope.launch {
                        sheetState.hide()
                        onDismiss()
                    }
                }) {
                    Text(text = stringResource(id = android.R.string.cancel))
                }
                TextButton(onClick = {
                    scope.launch {
                        sheetState.hide()
                        onDismiss()
                    }
                    uriHandler.openUri(androidReleasesUrl)
                }) {
                    Text(text = stringResource(id = R.string.label_timeline_releases))
                }
            }
        }
    }
}

/**
 * Compact status pill indicating whether the target Android version has shipped yet.
 */
@Composable
private fun TimelineStatusChip(
    isReleased: Boolean,
    label: String,
) {
    val containerColor = if (isReleased) {
        Color(0x1A_2E9B49)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val borderColor = if (isReleased) {
        Color(0x4D_2E9B49)
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    }
    val dotColor = if (isReleased) {
        Color(0xFF_2E9B49)
    } else {
        Color(0xFF_3B78EF)
    }
    val textColor = if (isReleased) {
        Color(0xFF_2E9B49)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = BorderStroke(width = 0.5.dp, color = borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(color = dotColor, shape = CircleShape),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun isReleased(): Boolean {
    return LocalDate.now().isAfter(getReleaseDate())
}
