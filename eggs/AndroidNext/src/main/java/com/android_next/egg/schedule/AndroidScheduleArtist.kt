package com.android_next.egg.schedule

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.android_next.egg.AndroidNextEasterEgg
import com.android_next.egg.R
import com.android_next.egg.getFixedSize
import com.android_next.egg.getLocaleFormatMonth
import java.time.LocalDate
import java.time.Month
import kotlin.math.max
import kotlin.math.min

/**
 * Interactive serpentine Android release schedule with entry growth, idle track shimmer,
 * current-date milestone highlighting, and tap-to-inspect milestone descriptions.
 */
@Composable
internal fun AndroidScheduleArtist(
    modifier: Modifier = Modifier,
    releaseYear: Int = AndroidNextEasterEgg.RELEASE_YEAR,
    betaReleaseMonth: Month = AndroidNextEasterEgg.BETA_RELEASE_MONTH,
    platformStabilityMonth: Month = AndroidNextEasterEgg.PLATFORM_STABILITY_MONTH,
    releaseMonth: Month = AndroidNextEasterEgg.RELEASE_MONTH,
    currentDate: LocalDate = remember { LocalDate.now() },
) {
    val labelBetaRelease = stringResource(R.string.label_timeline_beta_release)
    val labelPlatformStability = stringResource(R.string.label_timeline_platform_stability)
    val labelFinalRelease = stringResource(R.string.label_timeline_final_release)
    val descBetaRelease = stringResource(R.string.desc_timeline_beta_release)
    val descPlatformStability = stringResource(R.string.desc_timeline_platform_stability)
    val descFinalRelease = stringResource(R.string.desc_timeline_final_release)
    val betaMonthLabel = getLocaleFormatMonth(betaReleaseMonth)
    val betaMonthShortLabel = getLocaleFormatMonth(betaReleaseMonth, short = true)
    val platformStabilityMonthLabel = getLocaleFormatMonth(platformStabilityMonth)
    val platformStabilityMonthShortLabel = getLocaleFormatMonth(platformStabilityMonth, short = true)

    val labels = remember(
        labelBetaRelease,
        labelPlatformStability,
        labelFinalRelease,
        descBetaRelease,
        descPlatformStability,
        descFinalRelease,
        betaMonthLabel,
        betaMonthShortLabel,
        platformStabilityMonthLabel,
        platformStabilityMonthShortLabel,
    ) {
        ScheduleLabels(
            betaRelease = labelBetaRelease,
            platformStability = labelPlatformStability,
            finalRelease = labelFinalRelease,
            betaDescription = descBetaRelease,
            platformStabilityDescription = descPlatformStability,
            finalReleaseDescription = descFinalRelease,
            betaMonth = betaMonthLabel,
            betaMonthShort = betaMonthShortLabel,
            platformStabilityMonth = platformStabilityMonthLabel,
            platformStabilityMonthShort = platformStabilityMonthShortLabel,
        )
    }

    val currentMilestone = remember(
        currentDate,
        releaseYear,
        betaReleaseMonth,
        platformStabilityMonth,
        releaseMonth,
    ) {
        resolveCurrentMilestone(
            currentDate = currentDate,
            releaseYear = releaseYear,
            betaReleaseMonth = betaReleaseMonth,
            platformStabilityMonth = platformStabilityMonth,
            releaseMonth = releaseMonth,
        )
    }

    AndroidScheduleArtistContent(
        labels = labels,
        modifier = modifier,
        initialSelectedMilestone = currentMilestone,
    )
}

/**
 * Resolves the active [TimelineMilestone] for [currentDate], accounting for beta or stability
 * months that fall in the calendar year preceding [releaseYear].
 */
internal fun resolveCurrentMilestone(
    currentDate: LocalDate,
    releaseYear: Int,
    betaReleaseMonth: Month,
    platformStabilityMonth: Month,
    releaseMonth: Month,
): TimelineMilestone? {
    val finalReleaseDate = LocalDate.of(releaseYear, releaseMonth, 1)
    val stabilityYear = if (platformStabilityMonth > releaseMonth) releaseYear - 1 else releaseYear
    val platformStabilityDate = LocalDate.of(stabilityYear, platformStabilityMonth, 1)
    val betaYear = if (betaReleaseMonth > platformStabilityMonth) stabilityYear - 1 else stabilityYear
    val betaReleaseDate = LocalDate.of(betaYear, betaReleaseMonth, 1)

    return when {
        !currentDate.isBefore(finalReleaseDate) -> TimelineMilestone.FinalRelease
        !currentDate.isBefore(platformStabilityDate) -> TimelineMilestone.PlatformStability
        !currentDate.isBefore(betaReleaseDate) -> TimelineMilestone.BetaReleases
        else -> null
    }
}

@Composable
private fun AndroidScheduleArtistContent(
    labels: ScheduleLabels,
    modifier: Modifier = Modifier,
    initialSelectedMilestone: TimelineMilestone? = null,
) {
    val textMeasurer = rememberTextMeasurer(cacheSize = 16)
    val density = LocalDensity.current
    val hapticFeedback = LocalHapticFeedback.current
    val isInspectionMode = LocalInspectionMode.current

    var selectedMilestone by remember(initialSelectedMilestone) {
        mutableStateOf(initialSelectedMilestone)
    }

    val entryProgress = remember(isInspectionMode) {
        Animatable(if (isInspectionMode) 1f else 0f)
    }
    LaunchedEffect(isInspectionMode) {
        if (!isInspectionMode) {
            entryProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = ScheduleTiming.EntryDurationMillis,
                    easing = FastOutSlowInEasing,
                ),
            )
        }
    }

    // Keep State<Float> references and read .value only inside Canvas draw scope to avoid recomposition.
    val shimmerPhaseState: State<Float>? = if (isInspectionMode) {
        null
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "schedule_shimmer")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = ScheduleTiming.ShimmerDurationMillis,
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "shimmer_phase",
        )
    }

    val selectionSpec = remember {
        spring<Float>(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        )
    }
    val highlightStates: Map<TimelineMilestone, State<Float>> =
        TimelineMilestone.entries.associateWith { milestone ->
            animateFloatAsState(
                targetValue = if (selectedMilestone == milestone) 1f else 0f,
                animationSpec = selectionSpec,
                label = "milestone_highlight_${milestone.name}",
            )
        }

    val reusableSegmentPath = remember { Path() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(modifier),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Force LTR on the timeline canvas so chronological flow stays left-to-right;
        // MilestoneDetailCard remains outside to preserve natural RTL text layout.
        CompositionLocalProvider(
            LocalLayoutDirection provides LayoutDirection.Ltr,
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopCenter,
            ) {
                val availableWidthPx = if (constraints.hasBoundedWidth) {
                    constraints.maxWidth.toFloat()
                } else {
                    with(density) { 360.dp.toPx() }
                }
                // Cap canvas dimensions so landscape/tablet sheets do not over-scale the track.
                val widthPx = min(
                    availableWidthPx,
                    with(density) { ScheduleDimens.MaxCanvasWidthDp.toPx() },
                )
                val canvasWidthDp = with(density) { widthPx.toDp() }

                val fullStrokePx = with(density) { ScheduleDimens.FullStrokeDp.toPx() }
                val bubbleAnchorSpacePx = with(density) { ScheduleDimens.BubbleAnchorSpaceDp.toPx() }
                val bubbleVerticalPaddingPx = with(density) { ScheduleDimens.BubblePaddingVerticalDp.toPx() }
                val estimatedBubbleTextHeight = remember(labels.betaMonth, textMeasurer) {
                    textMeasurer.measure(
                        text = labels.betaMonth,
                        style = TextStyle(fontSize = ScheduleDimens.BubbleLabelSize),
                        maxLines = 1,
                    ).getFixedSize().height
                }
                val estimatedBubbleHeight = estimatedBubbleTextHeight + bubbleVerticalPaddingPx * 2f

                val baseHeight = min(
                    widthPx * 3f / 4f,
                    with(density) { ScheduleDimens.MaxCanvasBaseHeightDp.toPx() },
                )
                val rectTop = with(density) { 4.dp.toPx() } + bubbleAnchorSpacePx + estimatedBubbleHeight

                // Guarantee enough vertical room for the middle month bubble and lower labels.
                val minArcRadius = max(
                    with(density) { 42.dp.toPx() },
                    (fullStrokePx / 2f + bubbleAnchorSpacePx + estimatedBubbleHeight + with(density) { 8.dp.toPx() }) / 2f,
                )
                val rectHeight = max(baseHeight - rectTop - fullStrokePx / 2f, minArcRadius * 4f)
                val canvasHeightPx = rectTop + rectHeight + fullStrokePx / 2f
                val canvasHeightDp = with(density) { canvasHeightPx.toDp() }

                val geometry = remember(widthPx, rectTop, canvasHeightPx, density) {
                    ScheduleGeometry(
                        width = widthPx,
                        rectTop = rectTop,
                        height = canvasHeightPx,
                        density = density,
                    )
                }

                val measuredLayout = remember(geometry, labels, textMeasurer) {
                    buildScheduleMeasuredLayout(
                        geometry = geometry,
                        textMeasurer = textMeasurer,
                        labels = labels,
                    )
                }

                Canvas(
                    modifier = Modifier
                        .width(canvasWidthDp)
                        .height(canvasHeightDp)
                        .pointerInput(measuredLayout) {
                            detectTapGestures { tapOffset ->
                                val hit = measuredLayout.hitTest(tapOffset)
                                if (hit != null) {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedMilestone = if (selectedMilestone == hit) null else hit
                                } else if (selectedMilestone != null) {
                                    selectedMilestone = null
                                }
                            }
                        },
                ) {
                    drawSchedule(
                        measuredLayout = measuredLayout,
                        reusableSegmentPath = reusableSegmentPath,
                        entryProgress = entryProgress.value,
                        shimmerPhase = shimmerPhaseState?.value,
                        highlightFor = { milestone -> highlightStates[milestone]?.value ?: 0f },
                    )
                }
            }
        }

        MilestoneDetailCard(
            selectedMilestone = selectedMilestone,
            labels = labels,
        )
    }
}

/**
 * Expandable description card shown beneath the timeline when a milestone is selected.
 */
@Composable
private fun MilestoneDetailCard(
    selectedMilestone: TimelineMilestone?,
    labels: ScheduleLabels,
) {
    AnimatedVisibility(
        visible = selectedMilestone != null,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = ScheduleDimens.MaxCanvasWidthDp)
                .fillMaxWidth(),
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                AnimatedContent(
                    targetState = selectedMilestone,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
                    },
                    label = "milestone_detail_card",
                ) { milestone ->
                    if (milestone != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(
                                            color = labels.accentColorFor(milestone),
                                            shape = CircleShape,
                                        ),
                                )
                                Text(
                                    text = labels.titleFor(milestone),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                text = labels.descriptionFor(milestone),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

private val PreviewDefaultLabels = ScheduleLabels(
    betaRelease = "Beta Releases",
    platformStability = "Platform Stability",
    finalRelease = "Final Release",
    betaDescription = "Early testing builds for developers and early adopters to try new features and share feedback.",
    platformStabilityDescription = "Final SDK and NDK APIs, app-facing system behaviors, and non-SDK lists are locked for compatibility testing.",
    finalReleaseDescription = "Public release to AOSP and the wider Android ecosystem after compatibility testing is complete.",
    betaMonth = "December",
    betaMonthShort = "Dec",
    platformStabilityMonth = "February",
    platformStabilityMonthShort = "Feb",
)

@Preview(showBackground = true)
@Composable
private fun AndroidScheduleArtistPreview() {
    AndroidScheduleArtistContent(labels = PreviewDefaultLabels)
}

@Preview(showBackground = true, name = "Selected Milestone")
@Composable
private fun AndroidScheduleArtistSelectedPreview() {
    AndroidScheduleArtistContent(
        labels = PreviewDefaultLabels,
        initialSelectedMilestone = TimelineMilestone.BetaReleases,
    )
}

@Preview(showBackground = true, name = "Long Locale Labels")
@Composable
private fun AndroidScheduleArtistLongLocalePreview() {
    AndroidScheduleArtistContent(
        labels = PreviewDefaultLabels.copy(
            betaRelease = "Δοκιμαστικές Κυκλοφορίες",
            platformStability = "Estabilidad de la Plataforma",
            finalRelease = "Version définitive",
            betaMonth = "Δεκέμβριος",
            betaMonthShort = "Δεκ",
            platformStabilityMonth = "Φεβρουάριος",
            platformStabilityMonthShort = "Φεβ",
        ),
    )
}

@Preview(showBackground = true, name = "Arabic RTL")
@Composable
private fun AndroidScheduleArtistRtlPreview() {
    AndroidScheduleArtistContent(
        labels = ScheduleLabels(
            betaRelease = "إصدارات بيتا",
            platformStability = "استقرار المنصة",
            finalRelease = "الإصدار النهائي",
            betaDescription = "إصدارات اختبار مبكرة للمطورين والمستخدمين الأوائل.",
            platformStabilityDescription = "تم تثبيت واجهات برمجة التطبيقات النهائية لـ SDK وNDK.",
            finalReleaseDescription = "الإصدار العام لـ AOSP ومنظومة Android.",
            betaMonth = "ديسمبر",
            betaMonthShort = "ديسمبر",
            platformStabilityMonth = "فبراير",
            platformStabilityMonthShort = "فبراير",
        ),
    )
}

@Preview(showBackground = true, widthDp = 320, fontScale = 1.35f, name = "Narrow Large Font")
@Composable
private fun AndroidScheduleArtistNarrowLargeFontPreview() {
    AndroidScheduleArtistContent(
        labels = PreviewDefaultLabels.copy(
            betaRelease = "Erken erişim sürümleri",
            platformStability = "Stabilità della piattaforma",
            finalRelease = "Финальный релиз",
            betaMonth = "Aralık",
            betaMonthShort = "Ara",
            platformStabilityMonth = "Şubat",
            platformStabilityMonthShort = "Şub",
        ),
    )
}

@Preview(showBackground = true, widthDp = 640, name = "Landscape Wide")
@Composable
private fun AndroidScheduleArtistLandscapePreview() {
    AndroidScheduleArtistContent(
        labels = PreviewDefaultLabels,
        initialSelectedMilestone = TimelineMilestone.BetaReleases,
    )
}
