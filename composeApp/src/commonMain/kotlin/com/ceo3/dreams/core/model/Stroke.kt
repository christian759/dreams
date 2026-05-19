package com.ceo3.dreams.core.model

/**
 * Supported brush blend modes for blending stroke layers on the canvas.
 */
enum class BlendMode {
    NORMAL,
    MULTIPLY,
    SCREEN,
    OVERLAY,
    ADD,          // Useful for Glow / Light bloom effects
    DARKEN,
    LIGHTEN
}

/**
 * A vector drawing stroke. Non-destructive and fully serializable.
 */
data class Stroke(
    val id: String,
    val points: List<VectorPoint>,
    val brush: BrushProfile,
    val color: ULong,               // RGBA color formatted as a ULong (for KMP serialization)
    val blendMode: BlendMode = BlendMode.NORMAL,
    val isEraser: Boolean = false
) {
    // Computed bounding box of the stroke for dirty-rect repaints
    val bounds: Rect by lazy {
        if (points.isEmpty()) return@lazy Rect(0f, 0f, 0f, 0f)
        var minX = Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE

        val padding = brush.size * 2f // Add padding for brush dabs and scattering

        for (pt in points) {
            if (pt.x < minX) minX = pt.x
            if (pt.y < minY) minY = pt.y
            if (pt.x > maxX) maxX = pt.x
            if (pt.y > maxY) maxY = pt.y
        }

        Rect(
            left = minX - padding,
            top = minY - padding,
            right = maxX + padding,
            bottom = maxY + padding
        )
    }
}

/**
 * Simple multiplatform mathematical bounding box.
 */
data class Rect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top

    fun intersects(other: Rect): Boolean {
        return left < other.right && other.left < right && top < other.bottom && other.top < bottom
    }
}
