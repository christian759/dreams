package com.ceo3.dreams.feature.editor

import androidx.compose.ui.graphics.Color
import com.ceo3.dreams.core.model.*
import com.ceo3.dreams.core.skia.DrawingEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class EditorViewModel {

    private val _state = MutableStateFlow(createInitialState())
    val state: StateFlow<EditorState> = _state.asStateFlow()

    fun onIntent(intent: EditorIntent) {
        when (intent) {
            is EditorIntent.SelectTool -> {
                _state.update { it.copy(activeTool = intent.tool) }
            }
            is EditorIntent.SelectBrush -> {
                _state.update { it.copy(selectedBrush = intent.brush) }
            }
            is EditorIntent.SelectColor -> {
                _state.update { it.copy(selectedColor = intent.color) }
            }
            is EditorIntent.UpdateBrushSize -> {
                _state.update {
                    it.copy(selectedBrush = it.selectedBrush.copy(size = intent.size))
                }
            }
            is EditorIntent.UpdateCanvasTransform -> {
                _state.update { it.copy(canvasTransform = intent.transform) }
            }
            is EditorIntent.StartStroke -> {
                _state.update {
                    it.copy(activeStrokePoints = listOf(intent.point))
                }
            }
            is EditorIntent.DragStroke -> {
                _state.update {
                    val updatedPoints = it.activeStrokePoints + intent.point
                    it.copy(activeStrokePoints = updatedPoints)
                }
            }
            is EditorIntent.EndStroke -> {
                finalizeStroke()
            }
            is EditorIntent.AddFrame -> {
                addFrame()
            }
            is EditorIntent.SelectFrame -> {
                _state.update { it.copy(activeFrameIndex = intent.index) }
            }
            is EditorIntent.SetFPS -> {
                saveToHistory()
                _state.update {
                    val updatedProj = it.project.copy(fps = intent.fps)
                    it.copy(project = updatedProj)
                }
            }
            is EditorIntent.Undo -> {
                performUndo()
            }
            is EditorIntent.Redo -> {
                performRedo()
            }
        }
    }

    private fun createInitialState(): EditorState {
        val defaultLayers = listOf(
            Layer(id = "layer_bg", name = "Background Layer"),
            Layer(id = "layer_sketch", name = "Lineart Layer")
        )
        val initialFrame = Frame(id = "frame_0", index = 0, layers = defaultLayers)
        val defaultTrack = TimelineTrack(
            id = "main_anim",
            name = "Animation Track",
            type = TrackType.ANIMATION,
            frames = listOf(initialFrame)
        )
        val defaultProject = Project(
            id = "default_project",
            name = "Untitled Dreams",
            tracks = listOf(defaultTrack),
            palettes = listOf(
                ColorPalette("Dreams Palette", listOf(
                    0xFF6366F1UL, 0xFFEC4899UL, 0xFF14B8A6UL, 0xFFF59E0BUL, 0xFFFFFFFFUL, 0xFF000000UL
                ))
            ),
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
        return EditorState(
            project = defaultProject,
            activeTrackId = "main_anim",
            activeFrameIndex = 0,
            activeLayerId = "layer_sketch"
        )
    }

    private fun saveToHistory() {
        _state.update {
            val currentProject = it.project
            val newUndo = it.undoStack + currentProject
            it.copy(
                undoStack = newUndo,
                redoStack = emptyList() // Redo stack gets cleared on new action
            )
        }
    }

    private fun finalizeStroke() {
        val points = _state.value.activeStrokePoints
        if (points.size < 2) {
            _state.update { it.copy(activeStrokePoints = emptyList()) }
            return
        }

        saveToHistory()

        // 1. Simplify path (Douglas-Peucker) for performance and reduced storage bounds
        val simplified = DrawingEngine.simplifyPath(points, epsilon = 1.0f)
        
        // 2. Smooth path (Chaikin Corner-Cutting) for elegant high-fidelity lines
        val smoothed = DrawingEngine.smoothPath(simplified, iterations = 2)

        _state.update { state ->
            val strokeColorVal = state.selectedColor.value
            val newStroke = Stroke(
                id = "stroke_${kotlin.random.Random.nextLong()}",
                points = smoothed,
                brush = state.selectedBrush,
                color = strokeColorVal,
                blendMode = when (state.activeTool) {
                    EditorTool.PEN -> BlendMode.NORMAL
                    else -> BlendMode.NORMAL
                },
                isEraser = state.activeTool == EditorTool.ERASER
            )

            // Update active frame cels
            val updatedTracks = state.project.tracks.map { track ->
                if (track.id == state.activeTrackId) {
                    val updatedFrames = track.frames.map { frame ->
                        if (frame.index == state.activeFrameIndex) {
                            val updatedLayers = frame.layers.map { layer ->
                                if (layer.id == state.activeLayerId) {
                                    val currentStrokes = layer.strokes + newStroke
                                    layer.copy(strokes = currentStrokes)
                                } else layer
                            }
                            frame.copy(layers = updatedLayers)
                        } else frame
                    }
                    track.copy(frames = updatedFrames)
                } else track
            }

            state.copy(
                project = state.project.copy(tracks = updatedTracks),
                activeStrokePoints = emptyList()
            )
        }
    }

    private fun addFrame() {
        saveToHistory()
        _state.update { state ->
            val track = state.project.mainAnimationTrack()
            val nextIndex = track.frames.size
            val defaultLayers = listOf(
                Layer(id = "layer_bg", name = "Background Layer"),
                Layer(id = "layer_sketch", name = "Lineart Layer")
            )
            val newFrame = Frame(
                id = "frame_${kotlin.random.Random.nextLong()}",
                index = nextIndex,
                layers = defaultLayers
            )

            val updatedTracks = state.project.tracks.map { t ->
                if (t.id == track.id) {
                    t.copy(frames = t.frames + newFrame)
                } else t
            }

            state.copy(
                project = state.project.copy(tracks = updatedTracks),
                activeFrameIndex = nextIndex
            )
        }
    }

    private fun performUndo() {
        _state.update { state ->
            if (state.undoStack.isEmpty()) return@update state
            val previousProject = state.undoStack.last()
            val remainingUndo = state.undoStack.subList(0, state.undoStack.size - 1)
            val newRedo = state.redoStack + state.project

            state.copy(
                project = previousProject,
                undoStack = remainingUndo,
                redoStack = newRedo,
                activeFrameIndex = activeFrameIndexCoerce(previousProject, state.activeTrackId, state.activeFrameIndex)
            )
        }
    }

    private fun performRedo() {
        _state.update { state ->
            if (state.redoStack.isEmpty()) return@update state
            val nextProject = state.redoStack.last()
            val remainingRedo = state.redoStack.subList(0, state.redoStack.size - 1)
            val newUndo = state.undoStack + state.project

            state.copy(
                project = nextProject,
                undoStack = newUndo,
                redoStack = remainingRedo,
                activeFrameIndex = activeFrameIndexCoerce(nextProject, state.activeTrackId, state.activeFrameIndex)
            )
        }
    }

    private fun activeFrameIndexCoerce(proj: Project, trackId: String, currentIdx: Int): Int {
        val framesCount = proj.tracks.firstOrNull { it.id == trackId }?.frames?.size ?: 1
        return currentIdx.coerceAtMost(framesCount - 1)
    }
}
