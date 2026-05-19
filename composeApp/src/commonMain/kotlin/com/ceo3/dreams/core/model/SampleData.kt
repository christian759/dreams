package com.ceo3.dreams.core.model

import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

object SampleData {

    fun getSampleProjects(): List<Project> {
        return listOf(
            createFoxRunProject(),
            createWaveLoopProject(),
            createLeafSwayProject()
        )
    }

    fun createFoxRunProject(): Project {
        val trackId = "main_anim"
        val frames = (0 until 12).map { frameIdx ->
            val bgLayer = Layer(
                id = "layer_bg",
                name = "BG",
                strokes = listOf(
                    // Static ground line
                    Stroke(
                        id = "ground_stroke",
                        points = (0..10).map { xStep ->
                            VectorPoint(
                                x = xStep * 200f,
                                y = 800f,
                                pressure = 0.8f
                            )
                        },
                        brush = BrushProfile.CharcoalChalk.copy(size = 12f),
                        color = Color(0xFF26264C).value // Dark panel border color
                    )
                )
            )

            // Bouncing/moving fox head representation
            val progress = frameIdx / 11f
            val startX = 200f
            val endX = 1720f
            val foxX = startX + progress * (endX - startX)
            // Bouncing y: sine wave bouncing 3 times
            val foxY = 600f - kotlin.math.abs(sin(progress * PI * 3) * 180f).toFloat()

            val inkStrokes = mutableListOf<Stroke>()

            // 1. Fox Face/Head (Orange circle-ish)
            val headPoints = mutableListOf<VectorPoint>()
            val steps = 16
            val radius = 90f
            for (step in 0..steps) {
                val angle = (step / steps.toFloat()) * 2 * PI
                val px = foxX + kotlin.math.cos(angle).toFloat() * radius
                val py = foxY + sin(angle).toFloat() * radius
                headPoints.add(VectorPoint(px, py, pressure = 0.9f))
            }
            inkStrokes.add(
                Stroke(
                    id = "fox_head_${frameIdx}",
                    points = headPoints,
                    brush = BrushProfile.DreamInk.copy(size = 16f),
                    color = Color(0xFFF97316).value // Fox Orange
                )
            )

            // 2. Fox Ears
            // Left Ear (triangle)
            val leftEarPoints = listOf(
                VectorPoint(foxX - 60f, foxY - 60f),
                VectorPoint(foxX - 90f, foxY - 140f),
                VectorPoint(foxX - 20f, foxY - 80f)
            )
            inkStrokes.add(
                Stroke(
                    id = "fox_lear_${frameIdx}",
                    points = leftEarPoints,
                    brush = BrushProfile.DreamInk.copy(size = 14f),
                    color = Color(0xFFF97316).value
                )
            )

            // Right Ear (triangle)
            val rightEarPoints = listOf(
                VectorPoint(foxX + 20f, foxY - 80f),
                VectorPoint(foxX + 90f, foxY - 140f),
                VectorPoint(foxX + 60f, foxY - 60f)
            )
            inkStrokes.add(
                Stroke(
                    id = "fox_rear_${frameIdx}",
                    points = rightEarPoints,
                    brush = BrushProfile.DreamInk.copy(size = 14f),
                    color = Color(0xFFF97316).value
                )
            )

            // 3. Fox Eyes & Nose
            // Left Eye
            val leftEye = listOf(
                VectorPoint(foxX - 35f, foxY - 10f),
                VectorPoint(foxX - 25f, foxY - 10f)
            )
            inkStrokes.add(
                Stroke(
                    id = "fox_leye_${frameIdx}",
                    points = leftEye,
                    brush = BrushProfile.DreamInk.copy(size = 12f),
                    color = Color.Black.value
                )
            )

            // Right Eye
            val rightEye = listOf(
                VectorPoint(foxX + 25f, foxY - 10f),
                VectorPoint(foxX + 35f, foxY - 10f)
            )
            inkStrokes.add(
                Stroke(
                    id = "fox_reye_${frameIdx}",
                    points = rightEye,
                    brush = BrushProfile.DreamInk.copy(size = 12f),
                    color = Color.Black.value
                )
            )

            // Snout/Nose
            val nose = listOf(
                VectorPoint(foxX - 10f, foxY + 20f),
                VectorPoint(foxX + 10f, foxY + 20f),
                VectorPoint(foxX, foxY + 30f),
                VectorPoint(foxX - 10f, foxY + 20f)
            )
            inkStrokes.add(
                Stroke(
                    id = "fox_nose_${frameIdx}",
                    points = nose,
                    brush = BrushProfile.DreamInk.copy(size = 10f),
                    color = Color.Black.value
                )
            )

            // White snout highlight
            val whiteSnout = listOf(
                VectorPoint(foxX - 40f, foxY + 15f),
                VectorPoint(foxX, foxY + 35f),
                VectorPoint(foxX + 40f, foxY + 15f)
            )
            inkStrokes.add(
                Stroke(
                    id = "fox_snout_${frameIdx}",
                    points = whiteSnout,
                    brush = BrushProfile.Calligraphy.copy(size = 12f),
                    color = Color.White.value
                )
            )

            val inkLayer = Layer(
                id = "layer_sketch",
                name = "Ink",
                strokes = inkStrokes
            )

            val colorLayer = Layer(
                id = "layer_color",
                name = "Color",
                strokes = emptyList() // User can draw color here
            )

            Frame(
                id = "frame_${frameIdx}",
                index = frameIdx,
                layers = listOf(bgLayer, colorLayer, inkLayer)
            )
        }

        val animTrack = TimelineTrack(
            id = trackId,
            name = "Animation Track",
            type = TrackType.ANIMATION,
            frames = frames
        )

        return Project(
            id = "fox_run",
            name = "Fox Run",
            width = 1920,
            height = 1080,
            fps = 24,
            tracks = listOf(animTrack),
            brushPresets = listOf(
                BrushProfile.DreamInk,
                BrushProfile.CloudPencil,
                BrushProfile.NebulaSpray,
                BrushProfile.CharcoalChalk,
                BrushProfile.Calligraphy,
                BrushProfile.Watercolor,
                BrushProfile.NeonGlow,
                BrushProfile.PixelInk
            )
        )
    }

    fun createWaveLoopProject(): Project {
        val trackId = "main_anim"
        val frames = (0 until 8).map { frameIdx ->
            val bgLayer = Layer(
                id = "layer_bg",
                name = "BG",
                strokes = emptyList()
            )

            // Moving water wave
            val waveStrokes = mutableListOf<Stroke>()
            val wavePoints = mutableListOf<VectorPoint>()
            val steps = 30
            val width = 1920f
            val phaseShift = (frameIdx / 8f) * 2 * PI.toFloat()

            for (step in 0..steps) {
                val ratio = step / steps.toFloat()
                val x = ratio * width
                val y = 600f + sin(ratio * 3 * PI.toFloat() - phaseShift) * 120f
                wavePoints.add(VectorPoint(x, y, pressure = 0.8f))
            }

            waveStrokes.add(
                Stroke(
                    id = "wave_top_${frameIdx}",
                    points = wavePoints,
                    brush = BrushProfile.Watercolor.copy(size = 40f),
                    color = Color(0xFF0EA5E9).value // Water Blue
                )
            )

            // Add crest bubbles
            val bubblePoints = mutableListOf<VectorPoint>()
            for (step in 2..steps - 2 step 3) {
                val ratio = step / steps.toFloat()
                val x = ratio * width + Random.nextInt(-20, 20)
                val y = 560f + sin(ratio * 3 * PI.toFloat() - phaseShift) * 120f
                bubblePoints.add(VectorPoint(x, y, pressure = 0.5f))
            }
            waveStrokes.add(
                Stroke(
                    id = "wave_crest_${frameIdx}",
                    points = bubblePoints,
                    brush = BrushProfile.NeonGlow.copy(size = 20f),
                    color = Color(0xFFE0F2FE).value // Light Blue/White bubbles
                )
            )

            val waveLayer = Layer(
                id = "layer_sketch",
                name = "Ink",
                strokes = waveStrokes
            )

            val colorLayer = Layer(
                id = "layer_color",
                name = "Color",
                strokes = emptyList()
            )

            Frame(
                id = "frame_${frameIdx}",
                index = frameIdx,
                layers = listOf(bgLayer, colorLayer, waveLayer)
            )
        }

        val animTrack = TimelineTrack(
            id = trackId,
            name = "Animation Track",
            type = TrackType.ANIMATION,
            frames = frames
        )

        return Project(
            id = "wave_loop",
            name = "Wave Loop",
            width = 1920,
            height = 1080,
            fps = 12,
            tracks = listOf(animTrack),
            brushPresets = listOf(
                BrushProfile.DreamInk,
                BrushProfile.CloudPencil,
                BrushProfile.NebulaSpray,
                BrushProfile.CharcoalChalk,
                BrushProfile.Calligraphy,
                BrushProfile.Watercolor,
                BrushProfile.NeonGlow,
                BrushProfile.PixelInk
            )
        )
    }

    fun createLeafSwayProject(): Project {
        val trackId = "main_anim"
        val frames = (0 until 6).map { frameIdx ->
            val bgLayer = Layer(
                id = "layer_bg",
                name = "BG",
                strokes = emptyList()
            )

            val swayStrokes = mutableListOf<Stroke>()
            val progress = frameIdx / 5f
            // Sway back and forth using sin
            val swayAngle = sin(progress * 2 * PI.toFloat()) * 0.25f // Sways left/right

            // Main Stem
            val stemPoints = mutableListOf<VectorPoint>()
            val startX = 960f
            val startY = 900f
            val stemLength = 500f
            val steps = 10
            for (step in 0..steps) {
                val ratio = step / steps.toFloat()
                // Bend the stem based on swayAngle
                val xOffset = sin(ratio * PI.toFloat() / 2) * stemLength * swayAngle
                val x = startX + xOffset
                val y = startY - ratio * stemLength
                stemPoints.add(VectorPoint(x, y, pressure = 1.0f - ratio * 0.5f))
            }
            swayStrokes.add(
                Stroke(
                    id = "stem_${frameIdx}",
                    points = stemPoints,
                    brush = BrushProfile.Calligraphy.copy(size = 20f),
                    color = Color(0xFF15803D).value // Stem Dark Green
                )
            )

            // Add leaves at nodes
            val nodeIndices = listOf(4, 7, 10)
            nodeIndices.forEach { nodeIdx ->
                val nodePt = stemPoints[nodeIdx]
                val direction = if (nodeIdx % 2 == 0) 1f else -1f
                val leafPoints = listOf(
                    nodePt,
                    VectorPoint(nodePt.x + direction * 100f, nodePt.y - 50f - swayAngle * 50f),
                    VectorPoint(nodePt.x + direction * 180f, nodePt.y - 120f - swayAngle * 100f),
                    VectorPoint(nodePt.x + direction * 100f, nodePt.y - 90f - swayAngle * 50f),
                    nodePt
                )
                swayStrokes.add(
                    Stroke(
                        id = "leaf_${nodeIdx}_${frameIdx}",
                        points = leafPoints,
                        brush = BrushProfile.DreamInk.copy(size = 12f),
                        color = Color(0xFF22C55E).value // Leaf Bright Green
                    )
                )
            }

            val inkLayer = Layer(
                id = "layer_sketch",
                name = "Ink",
                strokes = swayStrokes
            )

            val colorLayer = Layer(
                id = "layer_color",
                name = "Color",
                strokes = emptyList()
            )

            Frame(
                id = "frame_${frameIdx}",
                index = frameIdx,
                layers = listOf(bgLayer, colorLayer, inkLayer)
            )
        }

        val animTrack = TimelineTrack(
            id = trackId,
            name = "Animation Track",
            type = TrackType.ANIMATION,
            frames = frames
        )

        return Project(
            id = "leaf_sway",
            name = "Leaf Sway",
            width = 1920,
            height = 1080,
            fps = 8,
            tracks = listOf(animTrack),
            brushPresets = listOf(
                BrushProfile.DreamInk,
                BrushProfile.CloudPencil,
                BrushProfile.NebulaSpray,
                BrushProfile.CharcoalChalk,
                BrushProfile.Calligraphy,
                BrushProfile.Watercolor,
                BrushProfile.NeonGlow,
                BrushProfile.PixelInk
            )
        )
    }

    fun createTemplateProject(templateId: String, name: String): Project {
        val trackId = "main_anim"
        val bgLayer = Layer(
            id = "layer_bg",
            name = "BG",
            strokes = if (templateId == "title_card") {
                // Title card template has a border
                listOf(
                    Stroke(
                        id = "border",
                        points = listOf(
                            VectorPoint(100f, 100f),
                            VectorPoint(1820f, 100f),
                            VectorPoint(1820f, 980f),
                            VectorPoint(100f, 980f),
                            VectorPoint(100f, 100f)
                        ),
                        brush = BrushProfile.Calligraphy.copy(size = 24f),
                        color = Color(0xFF6366F1).value
                    )
                )
            } else emptyList()
        )
        val initialFrame = Frame(
            id = "frame_0",
            index = 0,
            layers = listOf(
                bgLayer,
                Layer(id = "layer_color", name = "Color"),
                Layer(id = "layer_sketch", name = "Ink")
            )
        )
        val defaultTrack = TimelineTrack(
            id = trackId,
            name = "Animation Track",
            type = TrackType.ANIMATION,
            frames = listOf(initialFrame)
        )
        return Project(
            id = "template_${Random.nextLong()}",
            name = name,
            width = 1920,
            height = 1080,
            fps = 24,
            tracks = listOf(defaultTrack),
            brushPresets = listOf(
                BrushProfile.DreamInk,
                BrushProfile.CloudPencil,
                BrushProfile.NebulaSpray,
                BrushProfile.CharcoalChalk,
                BrushProfile.Calligraphy,
                BrushProfile.Watercolor,
                BrushProfile.NeonGlow,
                BrushProfile.PixelInk
            )
        )
    }
}
