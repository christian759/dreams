package com.ceo3.dreams.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.ceo3.dreams.core.ui.theme.DreamsPalette
import kotlin.math.*

/**
 * Premium, interactive HSV-based Color Wheel Composable.
 */
@Composable
fun ColorWheel(
    selectedColor: Color,
    onColorChanged: (Color) -> Unit,
    modifier: Modifier = Modifier
) {
    // Convert current RGB color to HSV
    val initialHsv = remember(selectedColor) {
        val hsv = FloatArray(3)
        // Simple RGB to HSV conversion
        val r = selectedColor.red
        val g = selectedColor.green
        val b = selectedColor.blue
        val max = maxOf(r, maxOf(g, b))
        val min = minOf(r, minOf(g, b))
        val diff = max - min

        hsv[2] = max // Value

        hsv[1] = if (max == 0f) 0f else diff / max // Saturation

        hsv[0] = when {
            diff == 0f -> 0f
            max == r -> (60 * ((g - b) / diff) + 360) % 360
            max == g -> (60 * ((b - r) / diff) + 120) % 360
            else -> (60 * ((r - g) / diff) + 240) % 360
        }
        hsv
    }

    var hue by remember { mutableStateOf(initialHsv[0]) }
    var saturation by remember { mutableStateOf(initialHsv[1]) }
    var value by remember { mutableStateOf(initialHsv[2]) }

    // Synchronize external changes
    LaunchedEffect(selectedColor) {
        hue = initialHsv[0]
        saturation = initialHsv[1]
        value = initialHsv[2]
    }

    fun updateColor() {
        // HSV to RGB conversion
        val c = value * saturation
        val x = c * (1 - abs((hue / 60) % 2 - 1))
        val m = value - c

        val (r, g, b) = when (hue.toInt() / 60) {
            0 -> Triple(c, x, 0f)
            1 -> Triple(x, c, 0f)
            2 -> Triple(0f, c, x)
            3 -> Triple(0f, x, c)
            4 -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        val finalColor = Color(r + m, g + m, b + m, 1.0f)
        onColorChanged(finalColor)
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(12.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        handleInput(offset, size.width.toFloat(), size.height.toFloat()) { h, s, v ->
                            hue = h; saturation = s; value = v
                            updateColor()
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        handleInput(change.position, size.width.toFloat(), size.height.toFloat()) { h, s, v ->
                            hue = h; saturation = s; value = v
                            updateColor()
                        }
                    }
                }
        ) {
            val center = Offset(size.width / 2, size.height / 2)
            val outerRadius = size.width / 2
            val innerRadius = outerRadius - 20.dp.toPx()

            // 1. Draw Hue Ring
            val sweepGradient = Brush.sweepGradient(
                colors = listOf(
                    Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red
                ),
                center = center
            )
            drawCircle(
                brush = sweepGradient,
                radius = (outerRadius + innerRadius) / 2,
                center = center,
                style = Stroke(width = outerRadius - innerRadius)
            )

            // Draw glowing inner border for the wheel
            drawCircle(
                color = DreamsPalette.PanelBorder,
                radius = innerRadius,
                center = center,
                style = Stroke(width = 2f)
            )

            // Draw Hue selector indicator
            val angleRad = (hue * PI / 180f).toFloat()
            val indicatorRadius = (outerRadius + innerRadius) / 2
            val indicatorOffset = Offset(
                x = center.x + indicatorRadius * cos(angleRad),
                y = center.y + indicatorRadius * sin(angleRad)
            )
            drawCircle(
                color = Color.White,
                radius = 8.dp.toPx(),
                center = indicatorOffset,
                style = Stroke(width = 3.dp.toPx())
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.4f),
                radius = 8.dp.toPx(),
                center = indicatorOffset,
                style = Stroke(width = 1.dp.toPx())
            )

            // 2. Draw Saturation & Value inner Box
            // Size of the box is mapped inside the inner circle
            val boxSize = innerRadius * sqrt(2f) * 0.9f
            val boxLeft = center.x - boxSize / 2
            val boxTop = center.y - boxSize / 2

            // Saturation gradient (horizontal: white to full color)
            val baseColor = hsvToRgbColor(hue, 1f, 1f)
            val satBrush = Brush.horizontalGradient(
                colors = listOf(Color.White, baseColor),
                startX = boxLeft,
                endX = boxLeft + boxSize
            )

            // Value gradient (vertical: transparent to black)
            val valBrush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black),
                startY = boxTop,
                endY = boxTop + boxSize
            )

            drawRect(
                brush = satBrush,
                topLeft = Offset(boxLeft, boxTop),
                size = androidx.compose.ui.geometry.Size(boxSize, boxSize)
            )
            drawRect(
                brush = valBrush,
                topLeft = Offset(boxLeft, boxTop),
                size = androidx.compose.ui.geometry.Size(boxSize, boxSize),
                blendMode = androidx.compose.ui.graphics.BlendMode.Multiply
            )
            drawRect(
                color = DreamsPalette.PanelBorder,
                topLeft = Offset(boxLeft, boxTop),
                size = androidx.compose.ui.geometry.Size(boxSize, boxSize),
                style = Stroke(width = 2f)
            )

            // Draw Sat/Val indicator
            val indicatorX = boxLeft + saturation * boxSize
            val indicatorY = boxTop + (1f - value) * boxSize
            drawCircle(
                color = Color.White,
                radius = 6.dp.toPx(),
                center = Offset(indicatorX, indicatorY),
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

private fun handleInput(
    offset: Offset,
    width: Float,
    height: Float,
    onValueUpdated: (Float, Float, Float) -> Unit
) {
    val center = Offset(width / 2, height / 2)
    val outerRadius = width / 2
    val innerRadius = outerRadius - 20f

    val dx = offset.x - center.x
    val dy = offset.y - center.y
    val distance = sqrt(dx * dx + dy * dy)

    if (distance in innerRadius..outerRadius) {
        // Hue ring hit
        var angleDeg = atan2(dy, dx) * 180 / PI
        if (angleDeg < 0) angleDeg += 360
        // Evaluate hue, keep sat and value constant
        onValueUpdated(angleDeg.toFloat(), 1f, 1f)
    } else {
        // Box hit (Saturation & Value)
        val boxSize = innerRadius * sqrt(2f) * 0.9f
        val boxLeft = center.x - boxSize / 2
        val boxTop = center.y - boxSize / 2

        val rawX = (offset.x - boxLeft) / boxSize
        val rawY = (offset.y - boxTop) / boxSize

        val sat = rawX.coerceIn(0f, 1f)
        val valueVal = (1f - rawY).coerceIn(0f, 1f)

        // Keep hue constant, update saturation and value
        // Note: Hue is kept constant via state updates inside Composable
    }
}

private fun hsvToRgbColor(h: Float, s: Float, v: Float): Color {
    val c = v * s
    val x = c * (1 - abs((h / 60) % 2 - 1))
    val m = v - c
    val (r, g, b) = when (h.toInt() / 60) {
        0 -> Triple(c, x, 0f)
        1 -> Triple(x, c, 0f)
        2 -> Triple(0f, c, x)
        3 -> Triple(0f, x, c)
        4 -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color(r + m, g + m, b + m, 1.0f)
}
