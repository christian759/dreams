package com.ceo3.dreams.core.skia

import com.ceo3.dreams.core.model.VectorPoint
import kotlin.math.abs
import kotlin.math.sqrt

object DrawingEngine {

    /**
     * Applies Chaikin's corner-cutting algorithm to smooth out a jagged touch/stylus path.
     * Iterations = 1 or 2 typically provides a beautiful, natural aesthetic.
     */
    fun smoothPath(points: List<VectorPoint>, iterations: Int = 2): List<VectorPoint> {
        if (points.size < 3) return points
        var current = points
        repeat(iterations) {
            val smoothed = mutableListOf<VectorPoint>()
            // Always preserve the exact start point
            smoothed.add(current.first())

            for (i in 0 until current.size - 1) {
                val p0 = current[i]
                val p1 = current[i + 1]

                // Cut corners at 25% and 75% along the segment
                val q = VectorPoint(
                    x = 0.75f * p0.x + 0.25f * p1.x,
                    y = 0.75f * p0.y + 0.25f * p1.y,
                    pressure = 0.75f * p0.pressure + 0.25f * p1.pressure,
                    tilt = 0.75f * p0.tilt + 0.25f * p1.tilt,
                    orientation = 0.75f * p0.orientation + 0.25f * p1.orientation,
                    timestamp = (0.75f * p0.timestamp + 0.25f * p1.timestamp).toLong(),
                    velocity = 0.75f * p0.velocity + 0.25f * p1.velocity
                )

                val r = VectorPoint(
                    x = 0.25f * p0.x + 0.75f * p1.x,
                    y = 0.25f * p0.y + 0.75f * p1.y,
                    pressure = 0.25f * p0.pressure + 0.75f * p1.pressure,
                    tilt = 0.25f * p0.tilt + 0.75f * p1.tilt,
                    orientation = 0.25f * p0.orientation + 0.75f * p1.orientation,
                    timestamp = (0.25f * p0.timestamp + 0.75f * p1.timestamp).toLong(),
                    velocity = 0.25f * p0.velocity + 0.75f * p1.velocity
                )

                smoothed.add(q)
                smoothed.add(r)
            }

            // Always preserve the exact end point
            smoothed.add(current.last())
            current = smoothed
        }
        return current
    }

    /**
     * Ramer-Douglas-Peucker algorithm to simplify the path and minimize vertex count.
     * epsilon is the perpendicular distance threshold (typically 1.0f to 3.0f pixels).
     */
    fun simplifyPath(points: List<VectorPoint>, epsilon: Float): List<VectorPoint> {
        if (points.size < 3) return points

        // Find the point with the maximum distance from the line segment between start and end
        var maxDistance = 0f
        var index = 0
        val end = points.size - 1

        for (i in 1 until end) {
            val distance = perpendicularDistance(points[i], points[0], points[end])
            if (distance > maxDistance) {
                index = i
                maxDistance = distance
            }
        }

        // If max distance is greater than epsilon, recursively simplify
        return if (maxDistance > epsilon) {
            val results1 = simplifyPath(points.subList(0, index + 1), epsilon)
            val results2 = simplifyPath(points.subList(index, points.size), epsilon)

            // Combine results (avoid duplicate of the splitting node)
            results1.subList(0, results1.size - 1) + results2
        } else {
            listOf(points.first(), points.last())
        }
    }

    /**
     * Predicts next points in real-time drawing to negate touch hardware latency.
     * Looks at the latest 3 points to project path progression.
     */
    fun predictPoints(points: List<VectorPoint>, predictionFactor: Float = 0.6f): List<VectorPoint> {
        if (points.size < 3) return emptyList()

        val p2 = points[points.size - 1]
        val p1 = points[points.size - 2]
        val p0 = points[points.size - 3]

        // Calculate velocity and direction
        val vx = (p2.x - p1.x) * predictionFactor
        val vy = (p2.y - p1.y) * predictionFactor

        val ax = ((p2.x - p1.x) - (p1.x - p0.x)) * 0.2f
        val ay = ((p2.y - p1.y) - (p1.y - p0.y)) * 0.2f

        // Predict the next 2 virtual coordinates
        val pred1 = VectorPoint(
            x = p2.x + vx + ax,
            y = p2.y + vy + ay,
            pressure = p2.pressure,
            tilt = p2.tilt,
            orientation = p2.orientation,
            timestamp = p2.timestamp + 8, // ~120Hz frame prediction
            velocity = p2.velocity
        )

        val pred2 = VectorPoint(
            x = pred1.x + vx * 0.8f + ax,
            y = pred1.y + vy * 0.8f + ay,
            pressure = p2.pressure,
            tilt = p2.tilt,
            orientation = p2.orientation,
            timestamp = pred1.timestamp + 8,
            velocity = p2.velocity
        )

        return listOf(pred1, pred2)
    }

    private fun perpendicularDistance(pt: VectorPoint, lineStart: VectorPoint, lineEnd: VectorPoint): Float {
        val dx = lineEnd.x - lineStart.x
        val dy = lineEnd.y - lineStart.y

        val denominator = sqrt(dx * dx + dy * dy)
        if (denominator == 0f) {
            return pt.distanceTo(lineStart)
        }

        // Distance from point to line: |(y2-y1)x0 - (x2-x1)y0 + x2y1 - y2x1| / denominator
        val numerator = abs(dy * pt.x - dx * pt.y + lineEnd.x * lineStart.y - lineEnd.y * lineStart.x)
        return numerator / denominator
    }
}
