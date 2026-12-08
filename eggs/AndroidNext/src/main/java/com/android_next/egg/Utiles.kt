package com.android_next.egg

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.TextLayoutResult
import com.dede.basic.utils.AppLocaleDateFormatter
import java.time.LocalDate
import java.time.Month
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

internal fun getReleaseDate(): LocalDate {
    return LocalDate.of(AndroidNextEasterEgg.RELEASE_YEAR, AndroidNextEasterEgg.RELEASE_MONTH, 1)
}

internal fun getLocaleFormatMonth(month: Month, short: Boolean = false): String {
    val pattern = if (short) {
        "MMM"
    } else {
        "MMMM"
    }
    return AppLocaleDateFormatter.getInstance(pattern).format(month)
}

internal fun TextLayoutResult.getFixedSize(): Size {
    if (lineCount == 0) {
        return Size.Zero
    }
    val height = getLineBottom(lineCount - 1)
    var width = 0f
    for (index in 0..<lineCount) {
        width = max(getLineRight(index) - getLineLeft(index), width)
    }
    return Size(width, height)
}

internal fun TextLayoutResult.getMinLineLeft(): Float {
    if (lineCount == 0) {
        return 0f
    }
    var minLeft = getLineLeft(0)
    for (index in 1..<lineCount) {
        minLeft = min(minLeft, getLineLeft(index))
    }
    return minLeft
}

internal fun Float.toRadians(): Float = Math.toRadians(this.toDouble()).toFloat()

internal fun Float.toDegrees(): Float = Math.toDegrees(this.toDouble()).toFloat()

// 获取圆弧终点
internal fun getArcEndPoint(
    rect: Rect,
    startAngleDegrees: Float,
    sweepAngleDegrees: Float
): Offset {
    // 1. 计算最终角度
    val endAngleDegrees = startAngleDegrees + sweepAngleDegrees

    // 2. 计算椭圆中心
    val centerX = rect.left + rect.width / 2f
    val centerY = rect.top + rect.height / 2f

    // 3. 计算半轴半径
    val radiusX = rect.width / 2f
    val radiusY = rect.height / 2f

    // 4. 转为弧度并计算坐标（注意：Y轴向下为正，正角度在屏幕坐标中顺时针旋转，直接套用数学公式即可）
    val rad = endAngleDegrees.toRadians()
    val endX = centerX + radiusX * cos(rad)
    val endY = centerY + radiusY * sin(rad)

    return Offset(endX, endY)
}
