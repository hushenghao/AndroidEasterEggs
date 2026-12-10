package com.android_next.egg.schedule

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.drawText
import com.android_next.egg.getMinLineLeft
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Draws the schedule in four layers: track segments, detail lines/labels, idle shimmer, and
 * interactive milestone bubbles/nodes.
 */
internal fun DrawScope.drawSchedule(
    measuredLayout: ScheduleMeasuredLayout,
    reusableSegmentPath: Path,
    entryProgress: Float,
    shimmerPhase: Float?,
    highlightFor: (TimelineMilestone) -> Float,
) {
    val geometry = measuredLayout.geometry
    val progress = entryProgress.coerceIn(0f, 1f)
    val betaProgress = progress.subProgress(0f, ScheduleTiming.BetaTrackEnd)
    val stabilityProgress = progress.subProgress(
        ScheduleTiming.StabilityTrackStart,
        ScheduleTiming.StabilityTrackEnd,
    )
    val releaseProgress = progress.subProgress(
        ScheduleTiming.ReleaseTrackStart,
        ScheduleTiming.ReleaseTrackEnd,
    )

    drawTrackSegments(
        geometry = geometry,
        reusablePath = reusableSegmentPath,
        trackBgAlpha = progress.subProgress(0f, ScheduleTiming.TrackBgFadeEnd),
        betaProgress = betaProgress,
        stabilityProgress = stabilityProgress,
        releaseProgress = releaseProgress,
    )
    drawTrackDetails(
        measuredLayout = measuredLayout,
        reusablePath = reusableSegmentPath,
        betaProgress = betaProgress,
        stabilityProgress = stabilityProgress,
    )
    if (shimmerPhase != null && progress > ScheduleTiming.ShimmerGateStart) {
        drawTrackShimmer(
            geometry = geometry,
            reusablePath = reusableSegmentPath,
            shimmerPhase = shimmerPhase,
        )
    }
    drawMilestones(
        measuredLayout = measuredLayout,
        entryProgress = progress,
        highlightFor = highlightFor,
    )
}

private fun DrawScope.drawTrackSegments(
    geometry: ScheduleGeometry,
    reusablePath: Path,
    trackBgAlpha: Float,
    betaProgress: Float,
    stabilityProgress: Float,
    releaseProgress: Float,
) {
    if (trackBgAlpha > 0.01f) {
        drawPath(
            path = geometry.fullPath,
            color = ScheduleColors.FullTrack.copy(alpha = ScheduleColors.FullTrack.alpha * trackBgAlpha),
            style = Stroke(width = geometry.fullStroke, cap = StrokeCap.Round),
        )
    }

    drawSegment(
        pathMeasure = geometry.betaPathMeasure,
        reusablePath = reusablePath,
        startFraction = 0f,
        stopFraction = betaProgress,
        color = ScheduleColors.BetaTrack,
        strokeWidth = geometry.innerStroke,
    )

    if (stabilityProgress > 0f) {
        drawSegment(
            pathMeasure = geometry.platformStabilityBgPathMeasure,
            reusablePath = reusablePath,
            startFraction = 0f,
            stopFraction = stabilityProgress,
            color = ScheduleColors.StabilityTrack,
            strokeWidth = geometry.fullStroke,
        )
    }

    if (releaseProgress > 0f) {
        drawSegment(
            pathMeasure = geometry.releasePathMeasure,
            reusablePath = reusablePath,
            startFraction = 0f,
            stopFraction = releaseProgress,
            color = ScheduleColors.ReleaseTrack,
            strokeWidth = geometry.innerStroke,
        )
    }
}

private fun DrawScope.drawTrackDetails(
    measuredLayout: ScheduleMeasuredLayout,
    reusablePath: Path,
    betaProgress: Float,
    stabilityProgress: Float,
) {
    val geometry = measuredLayout.geometry

    if (betaProgress > 0.1f) {
        val betaTextAlpha = betaProgress.subProgress(0.1f, 0.35f)
        drawText(
            textLayoutResult = measuredLayout.betaTextLayout,
            color = ScheduleColors.InnerLine.copy(alpha = betaTextAlpha),
            topLeft = measuredLayout.betaTextTopLeft,
        )
    }
    val betaInnerProgress = betaProgress.subProgress(0.18f, 1f)
    if (betaInnerProgress > 0f) {
        drawSegment(
            pathMeasure = measuredLayout.betaInnerPathMeasure,
            reusablePath = reusablePath,
            startFraction = 0f,
            stopFraction = betaInnerProgress,
            color = ScheduleColors.InnerLine,
            strokeWidth = geometry.lineStroke,
        )
    }
    if (betaInnerProgress > 0.92f) {
        val endPointAlpha = betaInnerProgress.subProgress(0.92f, 1f)
        drawCircle(
            color = ScheduleColors.BetaArcEndDot.copy(
                alpha = ScheduleColors.BetaArcEndDot.alpha * endPointAlpha,
            ),
            radius = geometry.linePointRadius,
            center = measuredLayout.betaArcEndPoint,
        )
    }

    if (stabilityProgress > 0.15f) {
        val stabilityTextAlpha = stabilityProgress.subProgress(0.15f, 0.40f)
        drawText(
            textLayoutResult = measuredLayout.platformStabilityTextLayout,
            color = ScheduleColors.ReleaseTrack.copy(alpha = stabilityTextAlpha),
            topLeft = measuredLayout.platformStabilityTextTopLeft,
        )
    }
    val stabilityLineMeasure = measuredLayout.platformStabilityLinePathMeasure
    val stabilityLineEnd = measuredLayout.platformStabilityLineEndPoint
    val stabilityLineProgress = stabilityProgress.subProgress(0.25f, 1f)
    if (stabilityLineMeasure != null && stabilityLineProgress > 0f) {
        drawSegment(
            pathMeasure = stabilityLineMeasure,
            reusablePath = reusablePath,
            startFraction = 0f,
            stopFraction = stabilityLineProgress,
            color = ScheduleColors.ReleaseTrack,
            strokeWidth = geometry.lineStroke,
        )
    }
    if (stabilityLineEnd != null && stabilityLineProgress > 0.92f) {
        val dotAlpha = stabilityLineProgress.subProgress(0.92f, 1f)
        drawCircle(
            color = ScheduleColors.ReleaseTrack.copy(alpha = dotAlpha),
            radius = geometry.linePointRadius,
            center = stabilityLineEnd,
        )
    }
}

private fun DrawScope.drawMilestones(
    measuredLayout: ScheduleMeasuredLayout,
    entryProgress: Float,
    highlightFor: (TimelineMilestone) -> Float,
) {
    val geometry = measuredLayout.geometry
    for (item in measuredLayout.milestones) {
        val alpha = entryProgress.subProgress(item.appearStart, item.appearEnd)
        val highlight = highlightFor(item.milestone)
        // Derive node scale directly from highlight so the spring bounce stays synced with the halo.
        val scale = 1f + 0.28f * highlight
        drawBubble(
            geometry = geometry,
            layout = item.bubble,
            textColor = item.bubbleTextColor,
            bubbleColor = item.bubbleColor,
            alpha = alpha,
            highlightProgress = highlight,
            highlightColor = item.haloColor,
        )
        drawMilestoneNode(
            geometry = geometry,
            center = item.center,
            nodeColor = item.nodeColor,
            haloColor = item.haloColor,
            alpha = alpha,
            scale = scale,
            highlightProgress = highlight,
        )
    }
}

private fun DrawScope.drawSegment(
    pathMeasure: PathMeasure,
    reusablePath: Path,
    startFraction: Float,
    stopFraction: Float,
    color: Color,
    strokeWidth: Float,
) {
    val length = pathMeasure.length
    val startDist = (length * startFraction).coerceIn(0f, length)
    val stopDist = (length * stopFraction).coerceIn(0f, length)
    // Skip near-zero segments because StrokeCap.Round renders a stray dot even at zero length.
    if (stopDist <= startDist + 0.5f) {
        return
    }
    reusablePath.reset()
    if (pathMeasure.getSegment(startDist, stopDist, reusablePath, startWithMoveTo = true)) {
        drawPath(
            path = reusablePath,
            color = color,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.drawBubble(
    geometry: ScheduleGeometry,
    layout: BubbleLayout,
    textColor: Color,
    bubbleColor: Color,
    alpha: Float = 1f,
    highlightProgress: Float = 0f,
    highlightColor: Color = bubbleColor,
) {
    if (alpha <= 0.01f) {
        return
    }
    val radius = min(layout.rectSize.width, layout.rectSize.height) / 2f
    val lineEndMinX = layout.rectTopLeft.x + radius
    val lineEndMaxX = max(lineEndMinX, layout.rectTopLeft.x + layout.rectSize.width - radius)
    val lineEndX = layout.anchorOffset.x.coerceIn(lineEndMinX, lineEndMaxX)
    drawLine(
        color = bubbleColor.copy(alpha = bubbleColor.alpha * alpha),
        start = layout.anchorOffset,
        end = Offset(lineEndX, layout.rectTopLeft.y + layout.rectSize.height / 2f),
        strokeWidth = geometry.lineStroke,
    )

    drawRoundRect(
        color = bubbleColor.copy(alpha = bubbleColor.alpha * alpha),
        size = layout.rectSize,
        topLeft = layout.rectTopLeft,
        cornerRadius = CornerRadius(radius, radius),
    )

    if (highlightProgress > 0.01f) {
        drawRoundRect(
            color = highlightColor.copy(alpha = 0.65f * highlightProgress * alpha),
            size = layout.rectSize,
            topLeft = layout.rectTopLeft,
            cornerRadius = CornerRadius(radius, radius),
            style = Stroke(width = geometry.selectedStrokeWidth),
        )
    }

    drawText(
        textLayoutResult = layout.textLayout,
        color = textColor.copy(alpha = textColor.alpha * alpha),
        topLeft = Offset(
            layout.rectTopLeft.x + layout.paddingHorizontal - layout.textLayout.getMinLineLeft(),
            layout.rectTopLeft.y + layout.paddingVertical,
        ),
    )
}

private fun DrawScope.drawMilestoneNode(
    geometry: ScheduleGeometry,
    center: Offset,
    nodeColor: Color,
    haloColor: Color,
    alpha: Float,
    scale: Float,
    highlightProgress: Float,
) {
    if (alpha <= 0.01f) {
        return
    }
    val scaledRadius = geometry.pointRadius * scale
    if (highlightProgress > 0.01f) {
        drawCircle(
            color = haloColor.copy(alpha = 0.24f * highlightProgress * alpha),
            radius = scaledRadius + geometry.pointRadius * 0.55f * highlightProgress,
            center = center,
        )
    }
    drawCircle(
        color = nodeColor.copy(alpha = nodeColor.alpha * alpha),
        radius = scaledRadius,
        center = center,
    )
    if (highlightProgress > 0.01f) {
        drawCircle(
            color = Color.White.copy(alpha = 0.9f * highlightProgress * alpha),
            radius = max(1f, scaledRadius - geometry.nodeInnerStrokeWidth / 2f),
            center = center,
            style = Stroke(width = geometry.nodeInnerStrokeWidth),
        )
    }
}

private fun DrawScope.drawTrackShimmer(
    geometry: ScheduleGeometry,
    reusablePath: Path,
    shimmerPhase: Float,
) {
    // Sweep across the track during the active window, leaving the rest of the cycle as a quiet pause.
    val activeWindow = ScheduleTiming.ShimmerActiveWindow
    if (shimmerPhase > activeWindow) {
        return
    }
    val activeT = (shimmerPhase / activeWindow).coerceIn(0f, 1f)
    val segmentFraction = ScheduleTiming.ShimmerSegmentFraction
    val startFraction = (activeT * (1f + segmentFraction) - segmentFraction).coerceIn(0f, 1f)
    val stopFraction = (activeT * (1f + segmentFraction)).coerceIn(0f, 1f)
    // Sine envelope smoothly fades the shimmer in at entry and out at exit.
    val envelope = sin(activeT * PI).toFloat().coerceIn(0f, 1f)
    if (envelope <= 0.01f) {
        return
    }

    drawSegment(
        pathMeasure = geometry.fullPathMeasure,
        reusablePath = reusablePath,
        startFraction = startFraction,
        stopFraction = stopFraction,
        color = Color.White.copy(alpha = 0.16f * envelope),
        strokeWidth = geometry.innerStroke * 0.7f,
    )
    drawSegment(
        pathMeasure = geometry.fullPathMeasure,
        reusablePath = reusablePath,
        startFraction = startFraction,
        stopFraction = stopFraction,
        color = Color.White.copy(alpha = 0.38f * envelope),
        strokeWidth = geometry.innerStroke * 0.28f,
    )

    val headDistance = (geometry.fullPathMeasure.length * stopFraction)
        .coerceIn(0f, geometry.fullPathMeasure.length)
    val headPos = geometry.fullPathMeasure.getPosition(headDistance)
    if (headPos != Offset.Unspecified) {
        drawCircle(
            color = Color.White.copy(alpha = 0.42f * envelope),
            radius = geometry.innerStroke * 0.26f,
            center = headPos,
        )
    }
}
