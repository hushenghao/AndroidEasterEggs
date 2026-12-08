package com.android_next.egg

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.DrawScopeMarker
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Month
import kotlin.math.max
import kotlin.math.min

private val FullStrokeDp = 30.dp
private val BubbleAnchorSpaceDp = 28.dp
private val BubblePaddingHorizontalDp = 12.dp
private val BubblePaddingVerticalDp = 4.dp
private val BubbleLabelSize = 14.sp

private enum class BubbleHorizontalAlign {
    Start,
    Center,
}

private class BubbleLayout(
    val textLayout: TextLayoutResult,
    val rectTopLeft: Offset,
    val rectSize: Size,
    val anchorOffset: Offset,
    val paddingHorizontal: Float,
    val paddingVertical: Float,
)

@DrawScopeMarker
private class ArtistDrawScope(
    private val delegate: DrawScope,
    rectTop: Float,
) : DrawScope by delegate {

    val width: Float = size.width
    val height: Float = size.height

    val fullStroke: Float = FullStrokeDp.toPx()
    val innerStroke: Float = 14.dp.toPx()
    val lineStroke: Float = 1.5.dp.toPx()

    val labelSpace: Float = 6.dp.toPx()

    val linePointRadius: Float = 2.dp.toPx()
    val pointRadius = 11.dp.toPx()

    val rect: Rect = Rect(
        top = rectTop,
        left = fullStroke / 2f,
        right = width - fullStroke / 2f,
        bottom = height - fullStroke / 2f,
    )
    val endOffsetX: Float = rect.left + rect.width * 0.7f
    val arcRadius: Float = rect.height / 2f / 2f

    // beta 与 release 两个弧度之间距离的角度差
    val arcGapDegrees: Float = (innerStroke * 0.8f / arcRadius).toDegrees() / 2f

    val pathLabelSize = 12.sp
    val bubbleLabelSize = BubbleLabelSize

    val bubbleAnchorSpace = BubbleAnchorSpaceDp
}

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

private fun ArtistDrawScope.drawFullPath() {
    val fullPath = Path().apply {
        var y = rect.top
        moveTo(rect.left, y)
        y += arcRadius
        arcTo(
            Rect(
                center = Offset(rect.right - arcRadius, y),
                radius = arcRadius,
            ),
            -90f,
            180f,
            false,
        )

        y += arcRadius * 2
        arcTo(
            Rect(
                center = Offset(rect.left + arcRadius, y),
                radius = arcRadius,
            ),
            -90f,
            -180f,
            false,
        )
        y += arcRadius
        lineTo(endOffsetX, y)
    }
    drawPath(
        path = fullPath,
        color = Color(0x22_2E9B49),
        style = Stroke(width = fullStroke, cap = StrokeCap.Round),
    )
}

private fun ArtistDrawScope.measureBubble(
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
    anchorSpace: Dp = bubbleAnchorSpace,
): BubbleLayout {
    val paddingHorizontal = BubblePaddingHorizontalDp.toPx()
    val paddingVertical = BubblePaddingVerticalDp.toPx()
    val lineLength = anchorSpace.toPx()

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
            style = TextStyle(fontSize = bubbleLabelSize),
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
        initialFontSize = bubbleLabelSize,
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

private fun ArtistDrawScope.drawBubble(
    layout: BubbleLayout,
    textColor: Color,
    bubbleColor: Color,
) {
    val radius = min(layout.rectSize.width, layout.rectSize.height) / 2f
    val lineEndMinX = layout.rectTopLeft.x + radius
    val lineEndMaxX = max(lineEndMinX, layout.rectTopLeft.x + layout.rectSize.width - radius)
    val lineEndX = layout.anchorOffset.x.coerceIn(lineEndMinX, lineEndMaxX)
    drawLine(
        color = bubbleColor,
        start = layout.anchorOffset,
        end = Offset(lineEndX, layout.rectTopLeft.y + layout.rectSize.height / 2f),
        strokeWidth = lineStroke,
    )

    drawRoundRect(
        color = bubbleColor,
        size = layout.rectSize,
        topLeft = layout.rectTopLeft,
        cornerRadius = CornerRadius(radius, radius),
    )

    drawText(
        textLayoutResult = layout.textLayout,
        color = textColor,
        topLeft = Offset(
            layout.rectTopLeft.x + layout.paddingHorizontal - layout.textLayout.getMinLineLeft(),
            layout.rectTopLeft.y + layout.paddingVertical,
        ),
    )
}

private fun ArtistDrawScope.drawPlatformStabilityPath(
    textMeasurer: TextMeasurer,
    labelPlatformStability: String,
    platformStabilityMonthLabel: String,
    platformStabilityMonthShortLabel: String,
    releaseBubbleLayout: BubbleLayout,
) {
    val platformStabilityPath = Path().apply {
        var y = rect.top + arcRadius * 2
        moveTo(rect.left + rect.width * 0.6f, y)
        y += arcRadius
        arcTo(
            Rect(
                center = Offset(rect.left + arcRadius, y),
                radius = arcRadius,
            ),
            -90f,
            -180f,
            false,
        )
        y += arcRadius
        lineTo(endOffsetX, y)
    }
    drawPath(
        path = platformStabilityPath,
        color = Color(0x20_2E9B49),
        style = Stroke(width = fullStroke, cap = StrokeCap.Round),
    )

    val stabilityBubble = measureBubble(
        textMeasurer = textMeasurer,
        label = platformStabilityMonthLabel,
        fallbackLabel = platformStabilityMonthShortLabel,
        anchorOffset = rect.center,
        minLeft = rect.left + arcRadius,
        maxRight = rect.right - innerStroke / 2f - labelSpace,
        horizontalAlign = BubbleHorizontalAlign.Center,
    )
    drawBubble(
        layout = stabilityBubble,
        textColor = Color(0xFF_575B5E),
        bubbleColor = Color(0xFF_D3D3D3),
    )

    drawCircle(
        color = Color(0xFF_AFCFFF),
        radius = pointRadius,
        center = rect.center,
    )

    val minTextLeft = rect.left + arcRadius + labelSpace
    val maxTextRight = min(rect.right - labelSpace, releaseBubbleLayout.rectTopLeft.x - labelSpace)
    val maxTextWidth = (maxTextRight - minTextLeft).toInt().coerceAtLeast(1)
    val labelOffsetY = rect.center.y + pointRadius + labelSpace
    val lineEndY = rect.bottom - fullStroke / 2f - labelSpace
    val maxTextHeight = (lineEndY - labelOffsetY - labelSpace)
        .toInt()
        .coerceAtLeast(1)

    val layoutResultPlatformStability = textMeasurer.measureFittingText(
        text = labelPlatformStability,
        initialFontSize = pathLabelSize,
        minFontSize = 9.sp,
        maxWidthPx = maxTextWidth,
        maxHeightPx = maxTextHeight,
        maxLines = 2,
    )
    val layoutResultSize = layoutResultPlatformStability.getFixedSize()
    val clampedMaxTextLeft = max(minTextLeft, maxTextRight - layoutResultSize.width)
    val labelOffsetX = (rect.center.x - layoutResultSize.width / 2f)
        .coerceIn(minTextLeft, clampedMaxTextLeft)
    drawText(
        textLayoutResult = layoutResultPlatformStability,
        color = Color(0xFF_2E9B49),
        topLeft = Offset(labelOffsetX - layoutResultPlatformStability.getMinLineLeft(), labelOffsetY),
    )

    if (layoutResultPlatformStability.lineCount > 0) {
        val firstLineHeight = layoutResultPlatformStability.getLineBottom(0)
        val lineStartY = labelOffsetY + firstLineHeight / 2f
        val platformStabilityLineArcRadius = (lineEndY - lineStartY) / 2f
        if (platformStabilityLineArcRadius > lineStroke) {
            val platformStabilityLinePath = Path().apply {
                var y = lineStartY
                moveTo(max(labelOffsetX - labelSpace, rect.left + arcRadius), y)
                y += platformStabilityLineArcRadius
                arcTo(
                    Rect(
                        center = Offset(rect.left + arcRadius, y),
                        radius = platformStabilityLineArcRadius,
                    ),
                    -90f,
                    -180f,
                    false,
                )
                y += platformStabilityLineArcRadius
                lineTo(endOffsetX - labelSpace, y)
            }
            drawCircle(
                color = Color(0xFF_2E9B49),
                radius = linePointRadius,
                center = Offset(endOffsetX - labelSpace, lineEndY),
            )
            drawPath(
                path = platformStabilityLinePath,
                color = Color(0xFF_2E9B49),
                style = Stroke(width = lineStroke, cap = StrokeCap.Round),
            )
        }
    }
}

private fun ArtistDrawScope.drawBetaPath(
    textMeasurer: TextMeasurer,
    labelBetaRelease: String,
    betaMonthLabel: String,
    betaMonthShortLabel: String,
) {
    val betaPath = Path().apply {
        var y = rect.top
        moveTo(rect.left, y)
        y += arcRadius
        arcTo(
            Rect(
                center = Offset(rect.right - arcRadius, y),
                radius = arcRadius,
            ),
            -90f,
            180f,
            false,
        )

        y += arcRadius * 2
        val arcRect = Rect(
            center = Offset(rect.left + arcRadius, y),
            radius = arcRadius,
        )
        arcTo(
            arcRect,
            -90f,
            -(90f - arcGapDegrees),
            false,
        )
    }
    drawPath(
        path = betaPath,
        color = Color(0xFF_3B78EF),
        style = Stroke(width = innerStroke, cap = StrokeCap.Round),
    )

    val labelOffsetX = rect.left + pointRadius + labelSpace
    val arcStartX = rect.right - arcRadius
    val maxBetaLabelWidth = (arcStartX - labelOffsetX - labelSpace).toInt().coerceAtLeast(1)
    val layoutResultBeta = textMeasurer.measureFittingText(
        text = labelBetaRelease,
        initialFontSize = pathLabelSize,
        minFontSize = 8.sp,
        maxWidthPx = maxBetaLabelWidth,
        maxHeightPx = innerStroke.toInt().coerceAtLeast(1),
        maxLines = 1,
    )
    val betaTextSize = layoutResultBeta.getFixedSize()
    drawText(
        textLayoutResult = layoutResultBeta,
        color = Color(0xFF_F6FEFF),
        topLeft = Offset(
            labelOffsetX - layoutResultBeta.getMinLineLeft(),
            rect.top - betaTextSize.height / 2f,
        ),
    )

    val lineStartX = min(labelOffsetX + betaTextSize.width + labelSpace, arcStartX)
    val betaInnerPath = Path().apply {
        var y = rect.top
        moveTo(lineStartX, y)
        y += arcRadius
        arcTo(
            Rect(
                center = Offset(rect.right - arcRadius, y),
                radius = arcRadius,
            ),
            -90f,
            180f,
            false,
        )

        y += arcRadius * 2
        val arcRect = Rect(
            center = Offset(rect.left + arcRadius, y),
            radius = arcRadius,
        )
        arcTo(
            arcRect,
            -90f,
            -(90f - arcGapDegrees),
            false,
        )
        // 获取圆弧终点坐标
        val betaArcEndPoint = getArcEndPoint(arcRect, -90f, -(90f - arcGapDegrees))
        drawCircle(
            color = Color(0xEE_FFFFFF),
            radius = linePointRadius,
            center = betaArcEndPoint,
        )
    }
    drawPath(
        path = betaInnerPath,
        color = Color(0xFF_F6FEFF),
        style = Stroke(width = lineStroke, cap = StrokeCap.Round),
    )

    val betaBubble = measureBubble(
        textMeasurer = textMeasurer,
        label = betaMonthLabel,
        fallbackLabel = betaMonthShortLabel,
        anchorOffset = Offset(rect.left, rect.top),
        minLeft = 0f,
        maxRight = width,
        horizontalAlign = BubbleHorizontalAlign.Start,
    )
    drawBubble(
        layout = betaBubble,
        textColor = Color(0xFF_00397E),
        bubbleColor = Color(0xFF_72A9FE),
    )

    drawCircle(
        color = Color(0xFF_AFCFFF),
        radius = pointRadius,
        center = Offset(rect.left, rect.top),
    )
}

private fun ArtistDrawScope.drawReleasePath(releaseBubbleLayout: BubbleLayout) {
    val releasePath = Path().apply {
        moveTo(endOffsetX, rect.bottom)
        arcTo(
            Rect(
                center = Offset(rect.left + arcRadius, rect.bottom - arcRadius),
                radius = arcRadius,
            ),
            90f,
            80f - arcGapDegrees,
            false,
        )
    }
    drawPath(
        path = releasePath,
        color = Color(0xFF_2E9B49),
        style = Stroke(width = innerStroke, cap = StrokeCap.Round),
    )

    drawBubble(
        layout = releaseBubbleLayout,
        textColor = Color(0xFF_095A16),
        bubbleColor = Color(0xFF_76D386),
    )

    drawCircle(
        color = Color(0xFF_76D28A),
        radius = pointRadius,
        center = Offset(endOffsetX, rect.bottom),
    )
}

@Composable
internal fun AndroidScheduleArtist(
    modifier: Modifier = Modifier,
    betaReleaseMonth: Month = Month.FEBRUARY,
    platformStabilityMonth: Month = Month.MARCH,
) {
    val labelBetaRelease = stringResource(R.string.label_timeline_beta_release)
    val labelPlatformStability = stringResource(R.string.label_timeline_platform_stability)
    val labelFinalRelease = stringResource(R.string.label_timeline_final_release)
    val betaMonthLabel = getLocaleFormatMonth(betaReleaseMonth)
    val betaMonthShortLabel = getLocaleFormatMonth(betaReleaseMonth, short = true)
    val platformStabilityMonthLabel = getLocaleFormatMonth(platformStabilityMonth)
    val platformStabilityMonthShortLabel = getLocaleFormatMonth(platformStabilityMonth, short = true)

    AndroidScheduleArtistContent(
        modifier = modifier,
        labelBetaRelease = labelBetaRelease,
        labelPlatformStability = labelPlatformStability,
        labelFinalRelease = labelFinalRelease,
        betaMonthLabel = betaMonthLabel,
        betaMonthShortLabel = betaMonthShortLabel,
        platformStabilityMonthLabel = platformStabilityMonthLabel,
        platformStabilityMonthShortLabel = platformStabilityMonthShortLabel,
    )
}

@Composable
private fun AndroidScheduleArtistContent(
    labelBetaRelease: String,
    labelPlatformStability: String,
    labelFinalRelease: String,
    betaMonthLabel: String,
    betaMonthShortLabel: String,
    platformStabilityMonthLabel: String,
    platformStabilityMonthShortLabel: String,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer(cacheSize = 16)
    val density = LocalDensity.current

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Ltr,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .then(modifier),
        ) {
            val widthPx = if (constraints.hasBoundedWidth) {
                constraints.maxWidth.toFloat()
            } else {
                with(density) { 360.dp.toPx() }
            }

            val fullStrokePx = with(density) { FullStrokeDp.toPx() }
            val bubbleAnchorSpacePx = with(density) { BubbleAnchorSpaceDp.toPx() }
            val bubbleVerticalPaddingPx = with(density) { BubblePaddingVerticalDp.toPx() }
            val estimatedBubbleTextHeight = textMeasurer.measure(
                text = betaMonthLabel,
                style = TextStyle(fontSize = BubbleLabelSize),
                maxLines = 1,
            ).getFixedSize().height
            val estimatedBubbleHeight = estimatedBubbleTextHeight + bubbleVerticalPaddingPx * 2f

            val baseHeight = widthPx * 3f / 4f
            val minTopInset = with(density) { 4.dp.toPx() } + bubbleAnchorSpacePx + estimatedBubbleHeight
            val rectTop = max(baseHeight * 0.2f, minTopInset)

            // Guarantee enough vertical room for the middle month bubble and lower labels.
            val minArcRadius = max(
                with(density) { 42.dp.toPx() },
                (fullStrokePx / 2f + bubbleAnchorSpacePx + estimatedBubbleHeight + with(density) { 8.dp.toPx() }) / 2f,
            )
            val rectHeight = max(baseHeight - rectTop - fullStrokePx / 2f, minArcRadius * 4f)
            val canvasHeightPx = rectTop + rectHeight + fullStrokePx / 2f
            val canvasHeightDp = with(density) { canvasHeightPx.toDp() }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(canvasHeightDp),
            ) {
                val drawScope = ArtistDrawScope(this, rectTop)
                with(drawScope) {
                    drawFullPath()
                    drawBetaPath(
                        textMeasurer = textMeasurer,
                        labelBetaRelease = labelBetaRelease,
                        betaMonthLabel = betaMonthLabel,
                        betaMonthShortLabel = betaMonthShortLabel,
                    )
                    val releaseBubbleLayout = measureBubble(
                        textMeasurer = textMeasurer,
                        label = labelFinalRelease,
                        anchorOffset = Offset(endOffsetX, rect.bottom),
                        minLeft = rect.left + rect.width * 0.52f,
                        maxRight = width - 2.dp.toPx(),
                        maxHeight = (arcRadius * 2f - fullStroke / 2f - bubbleAnchorSpace.toPx() - 4.dp.toPx())
                            .toInt()
                            .coerceAtLeast(1),
                        maxLines = 2,
                        minFontSize = 10.sp,
                        horizontalAlign = BubbleHorizontalAlign.Start,
                    )
                    drawPlatformStabilityPath(
                        textMeasurer = textMeasurer,
                        labelPlatformStability = labelPlatformStability,
                        platformStabilityMonthLabel = platformStabilityMonthLabel,
                        platformStabilityMonthShortLabel = platformStabilityMonthShortLabel,
                        releaseBubbleLayout = releaseBubbleLayout,
                    )
                    drawReleasePath(releaseBubbleLayout)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AndroidScheduleArtistPreview() {
    AndroidScheduleArtistContent(
        labelBetaRelease = "Beta Releases",
        labelPlatformStability = "Platform Stability",
        labelFinalRelease = "Final Release",
        betaMonthLabel = "December",
        betaMonthShortLabel = "Dec",
        platformStabilityMonthLabel = "February",
        platformStabilityMonthShortLabel = "Feb",
    )
}

@Preview(showBackground = true, name = "Long Locale Labels")
@Composable
private fun AndroidScheduleArtistLongLocalePreview() {
    AndroidScheduleArtistContent(
        labelBetaRelease = "Δοκιμαστικές Κυκλοφορίες",
        labelPlatformStability = "Estabilidad de la Plataforma",
        labelFinalRelease = "Version définitive",
        betaMonthLabel = "Δεκέμβριος",
        betaMonthShortLabel = "Δεκ",
        platformStabilityMonthLabel = "Φεβρουάριος",
        platformStabilityMonthShortLabel = "Φεβ",
    )
}

@Preview(showBackground = true, name = "Arabic RTL")
@Composable
private fun AndroidScheduleArtistRtlPreview() {
    AndroidScheduleArtistContent(
        labelBetaRelease = "إصدارات بيتا",
        labelPlatformStability = "استقرار المنصة",
        labelFinalRelease = "الإصدار النهائي",
        betaMonthLabel = "ديسمبر",
        betaMonthShortLabel = "ديسمبر",
        platformStabilityMonthLabel = "فبراير",
        platformStabilityMonthShortLabel = "فبراير",
    )
}

@Preview(showBackground = true, widthDp = 320, fontScale = 1.35f, name = "Narrow Large Font")
@Composable
private fun AndroidScheduleArtistNarrowLargeFontPreview() {
    AndroidScheduleArtistContent(
        labelBetaRelease = "Erken erişim sürümleri",
        labelPlatformStability = "Stabilità della piattaforma",
        labelFinalRelease = "Финальный релиз",
        betaMonthLabel = "Aralık",
        betaMonthShortLabel = "Ara",
        platformStabilityMonthLabel = "Şubat",
        platformStabilityMonthShortLabel = "Şub",
    )
}
