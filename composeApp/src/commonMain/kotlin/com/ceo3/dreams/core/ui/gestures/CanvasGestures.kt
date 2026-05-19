package com.ceo3.dreams.core.ui.gestures

import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.*
import com.ceo3.dreams.core.model.VectorPoint
import kotlin.math.PI
import kotlin.math.atan2

/**
 * Visual canvas transform matrix state (scale, 2D translation offset, rotation angle).
 */
data class CanvasTransformState(
    val scale: Float = 1f,
    val offset: Offset = Offset.Zero,
    val rotation: Float = 0f // Degrees
) {
    fun reset(): CanvasTransformState = CanvasTransformState(1f, Offset.Zero, 0f)
}

/**
 * Processes complex drawing pointer events and canvas translation concurrently.
 */
fun Modifier.canvasGestures(
    transformState: CanvasTransformState,
    onTransformChange: (CanvasTransformState) -> Unit,
    onDrawingStart: (VectorPoint) -> Unit,
    onDrawingDrag: (VectorPoint) -> Unit,
    onDrawingEnd: () -> Unit
): Modifier = this.pointerInput(transformState) {
    awaitPointerEventScope {
        var activeStrokeId: PointerId? = null
        while (true) {
            val event = awaitPointerEvent()
            val changes = event.changes
            val activeChanges = changes.filter { it.pressed }

            if (activeChanges.isEmpty()) {
                // All pointers released
                if (activeStrokeId != null) {
                    onDrawingEnd()
                    activeStrokeId = null
                }
                continue
            }

            if (activeChanges.size >= 2) {
                // Multi-touch gestures: Zoom, Pan, Rotate
                if (activeStrokeId != null) {
                    // Cancel active drawing stroke immediately if a second finger touches down
                    onDrawingEnd()
                    activeStrokeId = null
                }

                // Compute transformation math manually for optimal responsiveness
                val centroid = activeChanges.centroid()
                val oldDistance = activeChanges.distance(centroid)

                // Wait for the next motion event to calculate ratios
                val nextEvent = awaitPointerEvent()
                val nextChanges = nextEvent.changes.filter { it.pressed }
                if (nextChanges.size >= 2) {
                    val nextCentroid = nextChanges.centroid()
                    val newDistance = nextChanges.distance(nextCentroid)

                    // Panning delta
                    val panDelta = nextCentroid - centroid

                    // Scaling factor
                    val scaleDelta = if (oldDistance > 0) newDistance / oldDistance else 1f

                    // Rotation delta (angle between two fingers)
                    val oldAngle = activeChanges.angle()
                    val newAngle = nextChanges.angle()
                    var rotationDelta = (newAngle - oldAngle) * (180f / PI.toFloat())
                    if (rotationDelta.isNaN()) rotationDelta = 0f

                    val nextScale = (transformState.scale * scaleDelta).coerceIn(0.1f, 30f)
                    val nextOffset = transformState.offset + panDelta
                    val nextRotation = (transformState.rotation + rotationDelta) % 360f

                    onTransformChange(
                        CanvasTransformState(
                            scale = nextScale,
                            offset = nextOffset,
                            rotation = nextRotation
                        )
                    )
                }
            } else {
                // Single-touch / Stylus drawing
                val touchPoint = activeChanges.first()
                val position = touchPoint.position

                // Convert canvas view-space coordinates to project document space
                val docX = (position.x - transformState.offset.x) / transformState.scale
                val docY = (position.y - transformState.offset.y) / transformState.scale

                // Read pressure. Compose supports native pen pressure (defaults to 1.0f on non-stylus)
                val pressure = touchPoint.pressure
                
                val vectorPoint = VectorPoint(
                    x = docX,
                    y = docY,
                    pressure = pressure,
                    timestamp = event.nativeEvent.let { System.currentTimeMillis() } // Time tick
                )

                if (touchPoint.changedToDown()) {
                    activeStrokeId = touchPoint.id
                    onDrawingStart(vectorPoint)
                } else if (touchPoint.changedToUp()) {
                    if (activeStrokeId == touchPoint.id) {
                        onDrawingEnd()
                        activeStrokeId = null
                    }
                } else if (touchPoint.id == activeStrokeId) {
                    onDrawingDrag(vectorPoint)
                }
            }
        }
    }
}

// Helpers for multi-touch mathematics
private fun List<PointerInputChange>.centroid(): Offset {
    var sumX = 0f
    var sumY = 0f
    for (change in this) {
        sumX += change.position.x
        sumY += change.position.y
    }
    return Offset(sumX / size, sumY / size)
}

private fun List<PointerInputChange>.distance(centroid: Offset): Float {
    var sumDistance = 0f
    for (change in this) {
        val dx = change.position.x - centroid.x
        val dy = change.position.y - centroid.y
        sumDistance += kotlin.math.sqrt(dx * dx + dy * dy)
    }
    return sumDistance / size
}

private fun List<PointerInputChange>.angle(): Float {
    if (size < 2) return 0f
    val p1 = this[0].position
    val p2 = this[1].position
    return atan2(p2.y - p1.y, p2.x - p1.x)
}
