package com.ceo3.dreams.core.model

import kotlin.math.sqrt

/**
 * Represents a high-fidelity touch or stylus point captured on the canvas.
 */
data class VectorPoint(
    val x: Float,
    val y: Float,
    val pressure: Float = 1f,      // Stylus pressure (0.0 to 1.0)
    val tilt: Float = 0f,          // Stylus tilt in radians
    val orientation: Float = 0f,   // Stylus orientation/angle in radians
    val timestamp: Long = 0L,      // Event timestamp in milliseconds
    val velocity: Float = 0f       // Computed velocity (pixels/ms)
) {
    fun distanceTo(other: VectorPoint): Float {
        val dx = x - other.x
        val dy = y - other.y
        return sqrt(dx * dx + dy * dy)
    }
}

/**
 * A cubic Bezier segment for mathematical stroke smoothing.
 * Formula: B(t) = (1-t)³P₀ + 3(1-t)²tP₁ + 3(1-t)t²P₂ + t³P₃
 */
data class BezierSegment(
    val p0: VectorPoint,
    val p1: VectorPoint, // Control point 1
    val p2: VectorPoint, // Control point 2
    val p3: VectorPoint
) {
    /**
     * Interpolates a point along the cubic bezier curve at time t (0.0 to 1.0).
     */
    fun evaluate(t: Float): VectorPoint {
        val u = 1f - t
        val tt = t * t
        val uu = u * u
        val uuu = uu * u
        val ttt = tt * t

        val rx = uuu * p0.x + 3 * uu * t * p1.x + 3 * u * tt * p2.x + ttt * p3.x
        val ry = uuu * p0.y + 3 * uu * t * p1.y + 3 * u * tt * p2.y + ttt * p3.y

        // Interpolate pressure, tilt, and orientation linearly
        val rPressure = uuu * p0.pressure + 3 * uu * t * p1.pressure + 3 * u * tt * p2.pressure + ttt * p3.pressure
        val rTilt = u * p0.tilt + t * p3.tilt
        val rOrientation = u * p0.orientation + t * p3.orientation

        return VectorPoint(
            x = rx,
            y = ry,
            pressure = rPressure,
            tilt = rTilt,
            orientation = rOrientation,
            timestamp = (p0.timestamp + t * (p3.timestamp - p0.timestamp)).toLong()
        )
    }
}
