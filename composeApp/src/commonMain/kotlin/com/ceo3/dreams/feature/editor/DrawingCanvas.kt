package com.ceo3.dreams.feature.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke as ComposeStrokeStyle
import androidx.compose.ui.graphics.graphicsLayer
import com.ceo3.dreams.core.model.*
import com.ceo3.dreams.core.ui.gestures.CanvasTransformState
import com.ceo3.dreams.core.ui.gestures.canvasGestures
import com.ceo3.dreams.core.ui.theme.DreamsPalette
import kotlin.math.sqrt

/**
 * Premium frame-by-frame 2D Drawing Canvas with continuous transformation and stylus pressure-sensitive brush dabbing.
 */
@Composable
fun DrawingCanvas(
    state: EditorState,
    onIntent: (EditorIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentFrame = state.currentFrame

    // Gestures processing
    val gestureModifier = Modifier
        .fillMaxSize()
        .background(DreamsPalette.DeepSpace)
        .canvasGestures(
            transformState = state.canvasTransform,
            onTransformChange = { newTransform ->
                onIntent(EditorIntent.UpdateCanvasTransform(newTransform))
            },
            onDrawingStart = { startPoint ->
                if (state.activeTool != EditorTool.NAVIGATE) {
                    onIntent(EditorIntent.StartStroke(startPoint))
                }
            },
            onDrawingDrag = { dragPoint ->
                if (state.activeTool != EditorTool.NAVIGATE) {
                    onIntent(EditorIntent.DragStroke(dragPoint))
                }
            },
            onDrawingEnd = {
                if (state.activeTool != EditorTool.NAVIGATE) {
                    onIntent(EditorIntent.EndStroke)
                }
            }
        )

    Canvas(
        modifier = modifier
            .then(gestureModifier)
            .graphicsLayer {
                // Apply the infinite zoomable canvas translation, scaling, and rotation
                translationX = state.canvasTransform.offset.x
                translationY = state.canvasTransform.offset.y
                scaleX = state.canvasTransform.scale
                scaleY = state.canvasTransform.scale
                rotationZ = state.canvasTransform.rotation
            }
    ) {
        // Draw the white paper boundary
        drawRect(
            color = Color.White,
            topLeft = Offset(0f, 0f),
            size = androidx.compose.ui.geometry.Size(state.project.width.toFloat(), state.project.height.toFloat())
        )

        // 1. Draw Onion Skinning (Past and Future frames)
        if (state.onionSkinEnabled) {
            drawOnionSkinning(state)
        }

        // 2. Draw Current Frame Layers (Bottom to Top)
        currentFrame?.layers?.forEach { layer ->
            if (layer.isVisible) {
                drawLayer(layer, layerAlpha = layer.opacity)
            }
        }

        // 3. Draw Active Real-Time Drawing Stroke
        if (state.activeStrokePoints.isNotEmpty()) {
            drawActiveStroke(
                points = state.activeStrokePoints,
                brush = state.selectedBrush,
                color = state.selectedColor,
                isEraser = state.activeTool == EditorTool.ERASER
            )
        }
    }
}

/**
 * Draws the onion skin overlays for past and future frames with decaying transparencies.
 */
private fun DrawScope.drawOnionSkinning(state: EditorState) {
    val track = state.project.mainAnimationTrack()
    val currentIndex = state.activeFrameIndex

    // Onion Skin Backwards (Past Frames: Tinted in Aurora Orange/Red)
    val startBack = (currentIndex - state.onionSkinCountBefore).coerceAtLeast(0)
    for (i in startBack until currentIndex) {
        val frame = track.frames.getOrNull(i) ?: continue
        val distance = currentIndex - i
        val alpha = (state.onionSkinOpacityDecay / distance).coerceIn(0.05f, 0.8f)
        val onionColor = DreamsPalette.StarlightGold.copy(alpha = alpha) // Past frame color override

        frame.layers.forEach { layer ->
            if (layer.isVisible) {
                drawLayerOverride(layer, onionColor)
            }
        }
    }

    // Onion Skin Forwards (Future Frames: Tinted in Cosmic Cyan/Blue)
    val endForward = (currentIndex + state.onionSkinCountAfter).coerceAtMost(track.frames.size - 1)
    for (i in currentIndex + 1..endForward) {
        val frame = track.frames.getOrNull(i) ?: continue
        val distance = i - currentIndex
        val alpha = (state.onionSkinOpacityDecay / distance).coerceIn(0.05f, 0.8f)
        val onionColor = DreamsPalette.AuroraCyan.copy(alpha = alpha) // Future frame color override

        frame.layers.forEach { layer ->
            if (layer.isVisible) {
                drawLayerOverride(layer, onionColor)
            }
        }
    }
}

/**
 * Renders a complete animation layer by blending and drawing all its vector strokes.
 */
private fun DrawScope.drawLayer(layer: Layer, layerAlpha: Float) {
    layer.strokes.forEach { stroke ->
        val strokeColor = Color(stroke.color).copy(alpha = Color(stroke.color).alpha * layerAlpha)
        if (stroke.isEraser) {
            // Draw Eraser strokes in Paper-White to simulate clipping/erasure
            drawStrokeDabs(stroke.points, stroke.brush, Color.White)
        } else {
            drawStrokeDabs(stroke.points, stroke.brush, strokeColor)
        }
    }
}

/**
 * Renders a layer overriding all stroke colors (used for Onion Skinning).
 */
private fun DrawScope.drawLayerOverride(layer: Layer, overrideColor: Color) {
    layer.strokes.forEach { stroke ->
        if (!stroke.isEraser) {
            drawStrokeDabs(stroke.points, stroke.brush, overrideColor)
        }
    }
}

/**
 * Renders the real-time active drawing stroke (before it is finalized).
 */
private fun DrawScope.drawActiveStroke(
    points: List<VectorPoint>,
    brush: BrushProfile,
    color: Color,
    isEraser: Boolean
) {
    if (isEraser) {
        drawStrokeDabs(points, brush, Color.White)
    } else {
        drawStrokeDabs(points, brush, color)
    }
}

/**
 * Premium Brush Dabbing Engine. Connects points via high-frequency dabs,
 * interpolating pressure for smooth vector strokes.
 */
private fun DrawScope.drawStrokeDabs(
    points: List<VectorPoint>,
    brush: BrushProfile,
    color: Color
) {
    if (points.isEmpty()) return
    if (points.size == 1) {
        val pt = points[0]
        val dabSize = brush.size * pt.pressure
        drawCircle(
            color = color,
            radius = dabSize / 2,
            center = Offset(pt.x, pt.y)
        )
        return
    }

    // Step through each line segment and dab
    for (i in 0 until points.size - 1) {
        val p0 = points[i]
        val p1 = points[i + 1]

        val dist = p0.distanceTo(p1)
        val baseSize = brush.size

        // Calculate step spacing based on brush profile spacing parameter
        val stepSpacing = (baseSize * brush.spacing).coerceAtLeast(1.0f)
        var currentDist = 0.0f

        while (currentDist <= dist) {
            val t = if (dist == 0f) 0f else currentDist / dist
            
            // Interpolate position and stylus pressure
            val interpX = p0.x + t * (p1.x - p0.x)
            val interpY = p0.y + t * (p1.y - p0.y)
            val interpPressure = p0.pressure + t * (p1.pressure - p0.pressure)

            // Dynamic size mapping based on pressure dynamics
            val sizeScale = if (brush.sizeDynamics.source == DynamicSource.PRESSURE) {
                brush.sizeDynamics.minScale + interpPressure * (brush.sizeDynamics.maxScale - brush.sizeDynamics.minScale)
            } else 1.0f

            val finalDabSize = baseSize * sizeScale
            val finalOpacity = if (brush.opacityDynamics.source == DynamicSource.PRESSURE) {
                brush.opacityDynamics.minScale + interpPressure * (brush.opacityDynamics.maxScale - brush.opacityDynamics.minScale)
            } else brush.opacity

            // Scatter calculations
            var dabX = interpX
            var dabY = interpY
            if (brush.scatter.enabled) {
                val scatterIntensity = if (brush.scatter.source == DynamicSource.PRESSURE) {
                    interpPressure
                } else 1.0f
                val rx = ((kotlin.random.Random.nextDouble() * 2) - 1.0).toFloat() * brush.scatter.scatterX * scatterIntensity
                val ry = ((kotlin.random.Random.nextDouble() * 2) - 1.0).toFloat() * brush.scatter.scatterY * scatterIntensity
                dabX += rx
                dabY += ry
            }

            drawCircle(
                color = color.copy(alpha = color.alpha * finalOpacity),
                radius = finalDabSize / 2,
                center = Offset(dabX, dabY)
            )

            currentDist += stepSpacing
        }
    }
}
