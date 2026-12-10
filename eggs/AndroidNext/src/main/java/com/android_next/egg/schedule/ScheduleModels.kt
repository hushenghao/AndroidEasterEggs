package com.android_next.egg.schedule

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal object ScheduleColors {
    val FullTrack = Color(0x22_2E9B49)
    val StabilityTrack = Color(0x20_2E9B49)
    val BetaTrack = Color(0xFF_3B78EF)
    val BetaNode = Color(0xFF_AFCFFF)
    val BetaBubble = Color(0xFF_72A9FE)
    val BetaBubbleText = Color(0xFF_00397E)
    val StabilityNode = Color(0xFF_AFCFFF)
    val StabilityBubble = Color(0xFF_D3D3D3)
    val StabilityBubbleText = Color(0xFF_575B5E)
    val ReleaseTrack = Color(0xFF_2E9B49)
    val ReleaseNode = Color(0xFF_76D28A)
    val ReleaseBubble = Color(0xFF_76D386)
    val ReleaseBubbleText = Color(0xFF_095A16)
    val InnerLine = Color(0xFF_F6FEFF)
    val BetaArcEndDot = Color(0xEE_FFFFFF)
}

internal object ScheduleDimens {
    val FullStrokeDp = 30.dp
    val BubbleAnchorSpaceDp = 28.dp
    val BubblePaddingHorizontalDp = 12.dp
    val BubblePaddingVerticalDp = 4.dp
    val BubbleLabelSize = 14.sp
    val MaxCanvasWidthDp = 420.dp
    val MaxCanvasBaseHeightDp = 280.dp
}

/**
 * Normalized [0f..1f] timing windows for the sequential entry growth and idle track shimmer.
 */
internal object ScheduleTiming {
    const val EntryDurationMillis = 900
    const val ShimmerDurationMillis = 3400
    const val ShimmerActiveWindow = 0.68f
    const val ShimmerSegmentFraction = 0.08f
    const val ShimmerGateStart = 0.85f

    const val TrackBgFadeEnd = 0.40f
    const val BetaTrackEnd = 0.72f
    const val StabilityTrackStart = 0.35f
    const val StabilityTrackEnd = 0.90f
    const val ReleaseTrackStart = 0.70f
    const val ReleaseTrackEnd = 1.0f

    const val BetaBubbleStart = 0.0f
    const val BetaBubbleEnd = 0.22f
    const val StabilityBubbleStart = 0.35f
    const val StabilityBubbleEnd = 0.60f
    const val ReleaseBubbleStart = 0.72f
    const val ReleaseBubbleEnd = 1.0f
}

/**
 * Maps an overall [0f..1f] progress value into a local [0f..1f] sub-range between [start] and [end].
 */
internal fun Float.subProgress(start: Float, end: Float): Float {
    if (end <= start) {
        return if (this >= end) 1f else 0f
    }
    return ((this - start) / (end - start)).coerceIn(0f, 1f)
}

internal enum class TimelineMilestone {
    BetaReleases,
    PlatformStability,
    FinalRelease,
}

/**
 * Immutable bundle of localized strings and month labels used as a stable remember key
 * for text measurement and milestone detail cards.
 */
@Immutable
internal data class ScheduleLabels(
    val betaRelease: String,
    val platformStability: String,
    val finalRelease: String,
    val betaDescription: String,
    val platformStabilityDescription: String,
    val finalReleaseDescription: String,
    val betaMonth: String,
    val betaMonthShort: String,
    val platformStabilityMonth: String,
    val platformStabilityMonthShort: String,
) {
    fun titleFor(milestone: TimelineMilestone): String {
        return when (milestone) {
            TimelineMilestone.BetaReleases -> "$betaRelease · $betaMonth"
            TimelineMilestone.PlatformStability -> "$platformStability · $platformStabilityMonth"
            TimelineMilestone.FinalRelease -> finalRelease
        }
    }

    fun descriptionFor(milestone: TimelineMilestone): String {
        return when (milestone) {
            TimelineMilestone.BetaReleases -> betaDescription
            TimelineMilestone.PlatformStability -> platformStabilityDescription
            TimelineMilestone.FinalRelease -> finalReleaseDescription
        }
    }

    fun accentColorFor(milestone: TimelineMilestone): Color {
        return when (milestone) {
            TimelineMilestone.BetaReleases -> ScheduleColors.BetaTrack
            TimelineMilestone.PlatformStability,
            TimelineMilestone.FinalRelease,
            -> ScheduleColors.ReleaseTrack
        }
    }
}

internal enum class BubbleHorizontalAlign {
    Start,
    Center,
}

internal class BubbleLayout(
    val textLayout: TextLayoutResult,
    val rectTopLeft: Offset,
    val rectSize: Size,
    val anchorOffset: Offset,
    val paddingHorizontal: Float,
    val paddingVertical: Float,
) {
    val rect: Rect = Rect(rectTopLeft, rectSize)
}

internal data class MilestoneRenderInfo(
    val milestone: TimelineMilestone,
    val center: Offset,
    val bubble: BubbleLayout,
    val nodeColor: Color,
    val haloColor: Color,
    val bubbleColor: Color,
    val bubbleTextColor: Color,
    val appearStart: Float,
    val appearEnd: Float,
)
