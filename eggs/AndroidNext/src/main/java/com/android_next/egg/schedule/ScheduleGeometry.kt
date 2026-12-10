package com.android_next.egg.schedule

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android_next.egg.getArcEndPoint
import com.android_next.egg.getFixedSize
import com.android_next.egg.getMinLineLeft
import com.android_next.egg.toDegrees
import kotlin.math.max
import kotlin.math.min

/**
 * Precomputed pixel dimensions, anchor coordinates, and cached serpentine [Path]/[PathMeasure]
 * instances for a fixed canvas size.
 */
internal class ScheduleGeometry(
    val width: Float,
    rectTop: Float,
    height: Float,
    density: Density,
) {
    val fullStroke: Float = with(density) { ScheduleDimens.FullStrokeDp.toPx() }
    val innerStroke: Float = with(density) { 14.dp.toPx() }
    val lineStroke: Float = with(density) { 1.5.dp.toPx() }
    val labelSpace: Float = with(density) { 6.dp.toPx() }
    val linePointRadius: Float = with(density) { 2.dp.toPx() }
    val pointRadius: Float = with(density) { 11.dp.toPx() }
    val edgePadding: Float = with(density) { 2.dp.toPx() }
    val bubblePaddingHorizontal: Float = with(density) { ScheduleDimens.BubblePaddingHorizontalDp.toPx() }
    val bubblePaddingVertical: Float = with(density) { ScheduleDimens.BubblePaddingVerticalDp.toPx() }
    val bubbleAnchorSpace: Float = with(density) { ScheduleDimens.BubbleAnchorSpaceDp.toPx() }
    val nodeHitRadius: Float = max(pointRadius * 2.2f, with(density) { 24.dp.toPx() })
    val bubbleHitPadding: Float = with(density) { 6.dp.toPx() }
    val selectedStrokeWidth: Float = with(density) { 1.5.dp.toPx() }
    val nodeInnerStrokeWidth: Float = with(density) { 2.dp.toPx() }

    val pathLabelSize = 12.sp
    val bubbleLabelSize = ScheduleDimens.BubbleLabelSize

    val rect: Rect = Rect(
        top = rectTop,
        left = fullStroke / 2f,
        right = width - fullStroke / 2f,
        bottom = height - fullStroke / 2f,
    )
    val endOffsetX: Float = rect.left + rect.width * 0.7f
    val arcRadius: Float = rect.height / 2f / 2f

    // Angular gap between the beta and release arcs on the lower-left turn.
    val arcGapDegrees: Float = (innerStroke * 0.8f / arcRadius).toDegrees() / 2f

    val rightArcRect: Rect = Rect(
        center = Offset(rect.right - arcRadius, rect.top + arcRadius),
        radius = arcRadius,
    )
    val leftArcRect: Rect = Rect(
        center = Offset(rect.left + arcRadius, rect.top + arcRadius * 3f),
        radius = arcRadius,
    )

    val betaNodeCenter: Offset = Offset(rect.left, rect.top)
    val stabilityNodeCenter: Offset = rect.center
    val releaseNodeCenter: Offset = Offset(endOffsetX, rect.bottom)

    /**
     * Builds a clockwise-then-counterclockwise S-curve starting at [startX] along the top track,
     * wrapping both 180-degree turns, and optionally extending straight to [endX] on the bottom track.
     */
    fun buildSerpentinePath(
        startX: Float,
        lowerLeftSweepDegrees: Float,
        endX: Float? = null,
    ): Path {
        return Path().apply {
            moveTo(startX, rect.top)
            arcTo(rightArcRect, -90f, 180f, false)
            arcTo(leftArcRect, -90f, lowerLeftSweepDegrees, false)
            if (endX != null) {
                lineTo(endX, rect.bottom)
            }
        }
    }

    val fullPath: Path = buildSerpentinePath(
        startX = rect.left,
        lowerLeftSweepDegrees = -180f,
        endX = endOffsetX,
    )
    val fullPathMeasure: PathMeasure = PathMeasure().apply { setPath(fullPath, false) }

    val platformStabilityBgPath: Path = Path().apply {
        moveTo(rect.left + rect.width * 0.6f, rect.top + arcRadius * 2f)
        arcTo(leftArcRect, -90f, -180f, false)
        lineTo(endOffsetX, rect.bottom)
    }
    val platformStabilityBgPathMeasure: PathMeasure =
        PathMeasure().apply { setPath(platformStabilityBgPath, false) }

    val betaPath: Path = buildSerpentinePath(
        startX = rect.left,
        lowerLeftSweepDegrees = -(90f - arcGapDegrees),
    )
    val betaPathMeasure: PathMeasure = PathMeasure().apply { setPath(betaPath, false) }

    // Construct chronologically from the lower-left arc start to endOffsetX so PathMeasure grows forward.
    val releasePath: Path = Path().apply {
        val sweep = 80f - arcGapDegrees
        arcTo(leftArcRect, 90f + sweep, -sweep, true)
        lineTo(endOffsetX, rect.bottom)
    }
    val releasePathMeasure: PathMeasure = PathMeasure().apply { setPath(releasePath, false) }
}

/**
 * Cached text layouts, bubble bounds, detail line measures, and milestone hit-test targets
 * derived from [ScheduleGeometry] and [ScheduleLabels].
 */
internal class ScheduleMeasuredLayout(
    val geometry: ScheduleGeometry,
    val milestones: List<MilestoneRenderInfo>,
    val betaTextLayout: TextLayoutResult,
    val betaTextTopLeft: Offset,
    val betaInnerPathMeasure: PathMeasure,
    val betaArcEndPoint: Offset,
    val platformStabilityTextLayout: TextLayoutResult,
    val platformStabilityTextTopLeft: Offset,
    val platformStabilityLinePathMeasure: PathMeasure?,
    val platformStabilityLineEndPoint: Offset?,
) {
    fun hitTest(offset: Offset): TimelineMilestone? {
        val hitRadiusSq = geometry.nodeHitRadius * geometry.nodeHitRadius
        for (item in milestones) {
            val dx = offset.x - item.center.x
            val dy = offset.y - item.center.y
            if (dx * dx + dy * dy <= hitRadiusSq) {
                return item.milestone
            }
            if (item.bubble.rect.inflate(geometry.bubbleHitPadding).contains(offset)) {
                return item.milestone
            }
        }
        return null
    }
}

/**
 * Shrinks font size in [stepSp] increments until [text] fits within [maxWidthPx] and [maxHeightPx].
 */
private fun TextMeasurer.measureFittingText(
    text: String,
    initialFontSize: TextUnit,
    minFontSize: TextUnit,
    maxWidthPx: Int,
    maxHeightPx: Int = Int.MAX_VALUE,
    maxLines: Int = 1,
    stepSp: Float = 0.5f,
): TextLayoutResult {
    val safeMaxWidth = maxWidthPx.coerceAtLeast(1)
    val safeMaxHeight = maxHeightPx.coerceAtLeast(1)
    val constraints = Constraints(maxWidth = safeMaxWidth, maxHeight = safeMaxHeight)

    var fontSizeSp = initialFontSize.value
    val minSp = minFontSize.value
    while (fontSizeSp > minSp) {
        val result = measure(
            text = text,
            style = TextStyle(fontSize = fontSizeSp.sp),
            maxLines = maxLines,
            softWrap = maxLines > 1,
            overflow = TextOverflow.Ellipsis,
            constraints = constraints,
        )
        if (!result.hasVisualOverflow && result.getFixedSize().height <= safeMaxHeight) {
            return result
        }
        fontSizeSp = (fontSizeSp - stepSp).coerceAtLeast(minSp)
    }

    return measure(
        text = text,
        style = TextStyle(fontSize = minSp.sp),
        maxLines = maxLines,
        softWrap = maxLines > 1,
        overflow = TextOverflow.Ellipsis,
        constraints = constraints,
    )
}

/**
 * Measures a callout pill anchored above [anchorOffset], falling back to [fallbackLabel] if the
 * full label overflows the available horizontal bounds.
 */
private fun measureBubble(
    geometry: ScheduleGeometry,
    textMeasurer: TextMeasurer,
    label: String,
    fallbackLabel: String? = null,
    anchorOffset: Offset,
    minLeft: Float,
    maxRight: Float,
    maxHeight: Int = Int.MAX_VALUE,
    maxLines: Int = 1,
    minFontSize: TextUnit = 10.sp,
    horizontalAlign: BubbleHorizontalAlign = BubbleHorizontalAlign.Start,
): BubbleLayout {
    val paddingHorizontal = geometry.bubblePaddingHorizontal
    val paddingVertical = geometry.bubblePaddingVertical
    val lineLength = geometry.bubbleAnchorSpace

    val maxTextWidth = (maxRight - minLeft - paddingHorizontal * 2f).toInt().coerceAtLeast(1)
    val maxTextHeight = if (maxHeight == Int.MAX_VALUE) {
        Int.MAX_VALUE
    } else {
        (maxHeight - paddingVertical * 2f).toInt().coerceAtLeast(1)
    }

    var activeLabel = label
    var cachedDefaultMeasure: TextLayoutResult? = null
    if (fallbackLabel != null) {
        val defaultMeasure = textMeasurer.measure(
            text = label,
            style = TextStyle(fontSize = geometry.bubbleLabelSize),
            maxLines = maxLines,
            softWrap = maxLines > 1,
            overflow = TextOverflow.Ellipsis,
            constraints = Constraints(maxWidth = maxTextWidth, maxHeight = maxTextHeight),
        )
        if (!defaultMeasure.hasVisualOverflow && defaultMeasure.getFixedSize().height <= maxTextHeight) {
            cachedDefaultMeasure = defaultMeasure
        } else {
            activeLabel = fallbackLabel
        }
    }

    val layoutResult = cachedDefaultMeasure ?: textMeasurer.measureFittingText(
        text = activeLabel,
        initialFontSize = geometry.bubbleLabelSize,
        minFontSize = minFontSize,
        maxWidthPx = maxTextWidth,
        maxHeightPx = maxTextHeight,
        maxLines = maxLines,
    )
    val textSize = layoutResult.getFixedSize()
    val roundRectSize = Size(
        textSize.width + paddingHorizontal * 2f,
        textSize.height + paddingVertical * 2f,
    )

    val rawLeft = when (horizontalAlign) {
        BubbleHorizontalAlign.Start -> anchorOffset.x - paddingHorizontal
        BubbleHorizontalAlign.Center -> anchorOffset.x - roundRectSize.width / 2f
    }
    val clampedMaxLeft = max(minLeft, maxRight - roundRectSize.width)
    val rectLeft = rawLeft.coerceIn(minLeft, clampedMaxLeft)
    val rectTop = anchorOffset.y - lineLength - roundRectSize.height

    return BubbleLayout(
        textLayout = layoutResult,
        rectTopLeft = Offset(rectLeft, rectTop),
        rectSize = roundRectSize,
        anchorOffset = anchorOffset,
        paddingHorizontal = paddingHorizontal,
        paddingVertical = paddingVertical,
    )
}

internal fun buildScheduleMeasuredLayout(
    geometry: ScheduleGeometry,
    textMeasurer: TextMeasurer,
    labels: ScheduleLabels,
): ScheduleMeasuredLayout {
    val rect = geometry.rect
    val arcRadius = geometry.arcRadius
    val labelSpace = geometry.labelSpace

    val betaBubble = measureBubble(
        geometry = geometry,
        textMeasurer = textMeasurer,
        label = labels.betaMonth,
        fallbackLabel = labels.betaMonthShort,
        anchorOffset = geometry.betaNodeCenter,
        minLeft = 0f,
        maxRight = geometry.width,
        horizontalAlign = BubbleHorizontalAlign.Start,
    )

    // Measure the final-release bubble first so the lower stability label can clamp its right edge against it.
    val releaseBubble = measureBubble(
        geometry = geometry,
        textMeasurer = textMeasurer,
        label = labels.finalRelease,
        anchorOffset = geometry.releaseNodeCenter,
        minLeft = rect.left + rect.width * 0.52f,
        maxRight = geometry.width - geometry.edgePadding,
        maxHeight = (arcRadius * 2f - geometry.fullStroke / 2f - geometry.bubbleAnchorSpace - geometry.edgePadding * 2f)
            .toInt()
            .coerceAtLeast(1),
        maxLines = 2,
        minFontSize = 10.sp,
        horizontalAlign = BubbleHorizontalAlign.Start,
    )

    val stabilityBubble = measureBubble(
        geometry = geometry,
        textMeasurer = textMeasurer,
        label = labels.platformStabilityMonth,
        fallbackLabel = labels.platformStabilityMonthShort,
        anchorOffset = geometry.stabilityNodeCenter,
        minLeft = rect.left + arcRadius,
        maxRight = rect.right - geometry.innerStroke / 2f - labelSpace,
        horizontalAlign = BubbleHorizontalAlign.Center,
    )

    val betaLabelOffsetX = rect.left + geometry.pointRadius + labelSpace
    val arcStartX = rect.right - arcRadius
    val maxBetaLabelWidth = (arcStartX - betaLabelOffsetX - labelSpace).toInt().coerceAtLeast(1)
    val betaTextLayout = textMeasurer.measureFittingText(
        text = labels.betaRelease,
        initialFontSize = geometry.pathLabelSize,
        minFontSize = 8.sp,
        maxWidthPx = maxBetaLabelWidth,
        maxHeightPx = geometry.innerStroke.toInt().coerceAtLeast(1),
        maxLines = 1,
    )
    val betaTextSize = betaTextLayout.getFixedSize()
    val betaTextTopLeft = Offset(
        betaLabelOffsetX - betaTextLayout.getMinLineLeft(),
        rect.top - betaTextSize.height / 2f,
    )

    val betaLineStartX = min(betaLabelOffsetX + betaTextSize.width + labelSpace, arcStartX)
    val betaInnerSweep = -(90f - geometry.arcGapDegrees)
    val betaInnerPath = geometry.buildSerpentinePath(
        startX = betaLineStartX,
        lowerLeftSweepDegrees = betaInnerSweep,
    )
    val betaInnerPathMeasure = PathMeasure().apply { setPath(betaInnerPath, false) }
    val betaArcEndPoint = getArcEndPoint(geometry.leftArcRect, -90f, betaInnerSweep)

    val minTextLeft = rect.left + arcRadius + labelSpace
    val maxTextRight = min(rect.right - labelSpace, releaseBubble.rectTopLeft.x - labelSpace)
    val maxTextWidth = (maxTextRight - minTextLeft).toInt().coerceAtLeast(1)
    val labelOffsetY = rect.center.y + geometry.pointRadius + labelSpace
    val lineEndY = rect.bottom - geometry.fullStroke / 2f - labelSpace
    val maxTextHeight = (lineEndY - labelOffsetY - labelSpace)
        .toInt()
        .coerceAtLeast(1)

    val platformStabilityTextLayout = textMeasurer.measureFittingText(
        text = labels.platformStability,
        initialFontSize = geometry.pathLabelSize,
        minFontSize = 9.sp,
        maxWidthPx = maxTextWidth,
        maxHeightPx = maxTextHeight,
        maxLines = 2,
    )
    val stabilityTextSize = platformStabilityTextLayout.getFixedSize()
    val clampedMaxTextLeft = max(minTextLeft, maxTextRight - stabilityTextSize.width)
    val stabilityLabelOffsetX = (rect.center.x - stabilityTextSize.width / 2f)
        .coerceIn(minTextLeft, clampedMaxTextLeft)
    val platformStabilityTextTopLeft = Offset(
        stabilityLabelOffsetX - platformStabilityTextLayout.getMinLineLeft(),
        labelOffsetY,
    )

    var platformStabilityLinePathMeasure: PathMeasure? = null
    var platformStabilityLineEndPoint: Offset? = null
    if (platformStabilityTextLayout.lineCount > 0) {
        val firstLineHeight = platformStabilityTextLayout.getLineBottom(0)
        val lineStartY = labelOffsetY + firstLineHeight / 2f
        val lineArcRadius = (lineEndY - lineStartY) / 2f
        if (lineArcRadius > geometry.lineStroke) {
            val linePath = Path().apply {
                var y = lineStartY
                moveTo(max(stabilityLabelOffsetX - labelSpace, rect.left + arcRadius), y)
                y += lineArcRadius
                arcTo(
                    Rect(
                        center = Offset(rect.left + arcRadius, y),
                        radius = lineArcRadius,
                    ),
                    -90f,
                    -180f,
                    false,
                )
                y += lineArcRadius
                lineTo(geometry.endOffsetX - labelSpace, y)
            }
            platformStabilityLinePathMeasure = PathMeasure().apply { setPath(linePath, false) }
            platformStabilityLineEndPoint = Offset(geometry.endOffsetX - labelSpace, lineEndY)
        }
    }

    val milestones = listOf(
        MilestoneRenderInfo(
            milestone = TimelineMilestone.BetaReleases,
            center = geometry.betaNodeCenter,
            bubble = betaBubble,
            nodeColor = ScheduleColors.BetaNode,
            haloColor = ScheduleColors.BetaTrack,
            bubbleColor = ScheduleColors.BetaBubble,
            bubbleTextColor = ScheduleColors.BetaBubbleText,
            appearStart = ScheduleTiming.BetaBubbleStart,
            appearEnd = ScheduleTiming.BetaBubbleEnd,
        ),
        MilestoneRenderInfo(
            milestone = TimelineMilestone.PlatformStability,
            center = geometry.stabilityNodeCenter,
            bubble = stabilityBubble,
            nodeColor = ScheduleColors.StabilityNode,
            haloColor = ScheduleColors.ReleaseTrack,
            bubbleColor = ScheduleColors.StabilityBubble,
            bubbleTextColor = ScheduleColors.StabilityBubbleText,
            appearStart = ScheduleTiming.StabilityBubbleStart,
            appearEnd = ScheduleTiming.StabilityBubbleEnd,
        ),
        MilestoneRenderInfo(
            milestone = TimelineMilestone.FinalRelease,
            center = geometry.releaseNodeCenter,
            bubble = releaseBubble,
            nodeColor = ScheduleColors.ReleaseNode,
            haloColor = ScheduleColors.ReleaseTrack,
            bubbleColor = ScheduleColors.ReleaseBubble,
            bubbleTextColor = ScheduleColors.ReleaseBubbleText,
            appearStart = ScheduleTiming.ReleaseBubbleStart,
            appearEnd = ScheduleTiming.ReleaseBubbleEnd,
        ),
    )

    return ScheduleMeasuredLayout(
        geometry = geometry,
        milestones = milestones,
        betaTextLayout = betaTextLayout,
        betaTextTopLeft = betaTextTopLeft,
        betaInnerPathMeasure = betaInnerPathMeasure,
        betaArcEndPoint = betaArcEndPoint,
        platformStabilityTextLayout = platformStabilityTextLayout,
        platformStabilityTextTopLeft = platformStabilityTextTopLeft,
        platformStabilityLinePathMeasure = platformStabilityLinePathMeasure,
        platformStabilityLineEndPoint = platformStabilityLineEndPoint,
    )
}
