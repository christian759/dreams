package com.ceo3.dreams.feature.editor

import androidx.compose.ui.graphics.Color
import com.ceo3.dreams.core.model.*
import com.ceo3.dreams.core.skia.DrawingEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EditorViewModel {

    private val scope = CoroutineScope(Dispatchers.Default)
    private val _state = MutableStateFlow(createInitialState())
    val state: StateFlow<EditorState> = _state.asStateFlow()

    fun onIntent(intent: EditorIntent) {
        when (intent) {
            is EditorIntent.NavigateTo -> {
                _state.update { it.copy(currentScreen = intent.screen) }
            }
            is EditorIntent.SelectProject -> {
                _state.update { state ->
                    val proj = state.projectsList.firstOrNull { it.id == intent.projectId } ?: state.project
                    val firstFrame = proj.mainAnimationTrack().frames.firstOrNull()
                    val activeLayerId = firstFrame?.layers?.lastOrNull()?.id ?: "layer_sketch"
                    state.copy(
                        project = proj,
                        activeFrameIndex = 0,
                        activeLayerId = activeLayerId,
                        currentScreen = AppScreen.EDITOR,
                        undoStack = emptyList(),
                        redoStack = emptyList()
                    )
                }
            }
            is EditorIntent.CreateNewProject -> {
                _state.update { state ->
                    val newProj = Project(
                        id = "proj_${kotlin.random.Random.nextLong()}",
                        name = intent.name,
                        width = intent.width,
                        height = intent.height,
                        fps = intent.fps,
                        tracks = listOf(
                            TimelineTrack(
                                id = "main_anim",
                                name = "Animation Track",
                                type = TrackType.ANIMATION,
                                frames = listOf(
                                    Frame(
                                        id = "frame_0",
                                        index = 0,
                                        layers = listOf(
                                            Layer(id = "layer_bg", name = "BG"),
                                            Layer(id = "layer_color", name = "Color"),
                                            Layer(id = "layer_sketch", name = "Ink")
                                        )
                                    )
                                )
                            )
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
                    state.copy(
                        projectsList = state.projectsList + newProj,
                        project = newProj,
                        activeFrameIndex = 0,
                        activeLayerId = "layer_sketch",
                        currentScreen = AppScreen.EDITOR,
                        undoStack = emptyList(),
                        redoStack = emptyList()
                    )
                }
            }
            is EditorIntent.LoadTemplate -> {
                _state.update { state ->
                    val newProj = SampleData.createTemplateProject(intent.templateId, intent.templateName)
                    state.copy(
                        projectsList = state.projectsList + newProj,
                        project = newProj,
                        activeFrameIndex = 0,
                        activeLayerId = "layer_sketch",
                        currentScreen = AppScreen.EDITOR,
                        undoStack = emptyList(),
                        redoStack = emptyList()
                    )
                }
            }
            is EditorIntent.DeleteProject -> {
                _state.update { state ->
                    val newList = state.projectsList.filterNot { it.id == intent.projectId }
                    val defaultProj = newList.firstOrNull() ?: SampleData.createFoxRunProject()
                    state.copy(
                        projectsList = newList,
                        project = if (state.project.id == intent.projectId) defaultProj else state.project,
                        activeFrameIndex = 0,
                        activeLayerId = "layer_sketch"
                    )
                }
            }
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
            is EditorIntent.UpdateBrushOpacity -> {
                _state.update {
                    it.copy(selectedBrush = it.selectedBrush.copy(opacity = intent.opacity))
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
            is EditorIntent.DeleteFrame -> {
                saveToHistory()
                _state.update { state ->
                    val track = state.project.mainAnimationTrack()
                    if (track.frames.size <= 1) return@update state // Keep at least one frame
                    
                    val updatedFrames = track.frames.filterNot { it.index == intent.index }
                        .mapIndexed { idx, frame -> frame.copy(index = idx) }
                    
                    val updatedTracks = state.project.tracks.map { t ->
                        if (t.id == track.id) t.copy(frames = updatedFrames) else t
                    }
                    
                    val newIndex = if (state.activeFrameIndex >= updatedFrames.size) updatedFrames.size - 1 else state.activeFrameIndex
                    
                    state.copy(
                        project = state.project.copy(tracks = updatedTracks),
                        activeFrameIndex = newIndex
                    )
                }
            }
            is EditorIntent.DuplicateFrame -> {
                saveToHistory()
                _state.update { state ->
                    val track = state.project.mainAnimationTrack()
                    val srcFrame = track.frames.getOrNull(intent.index) ?: return@update state
                    
                    val newFrame = srcFrame.copy(
                        id = "frame_${kotlin.random.Random.nextLong()}",
                        index = intent.index + 1
                    )
                    
                    val updatedFrames = mutableListOf<Frame>()
                    track.frames.forEach { f ->
                        if (f.index <= intent.index) {
                            updatedFrames.add(f)
                        } else {
                            updatedFrames.add(f.copy(index = f.index + 1))
                        }
                    }
                    updatedFrames.add(intent.index + 1, newFrame)
                    
                    val updatedTracks = state.project.tracks.map { t ->
                        if (t.id == track.id) t.copy(frames = updatedFrames) else t
                    }
                    
                    state.copy(
                        project = state.project.copy(tracks = updatedTracks),
                        activeFrameIndex = intent.index + 1
                    )
                }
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
            is EditorIntent.SelectLayer -> {
                _state.update { it.copy(activeLayerId = intent.layerId) }
            }
            is EditorIntent.AddLayer -> {
                saveToHistory()
                _state.update { state ->
                    val newLayerId = "layer_${kotlin.random.Random.nextLong()}"
                    val newLayer = Layer(id = newLayerId, name = intent.name)
                    
                    val updatedTracks = state.project.tracks.map { track ->
                        if (track.id == state.activeTrackId) {
                            val updatedFrames = track.frames.map { frame ->
                                frame.copy(layers = frame.layers + newLayer)
                            }
                            track.copy(frames = updatedFrames)
                        } else track
                    }
                    
                    state.copy(
                        project = state.project.copy(tracks = updatedTracks),
                        activeLayerId = newLayerId
                    )
                }
            }
            is EditorIntent.DeleteLayer -> {
                saveToHistory()
                _state.update { state ->
                    val updatedTracks = state.project.tracks.map { track ->
                        if (track.id == state.activeTrackId) {
                            val updatedFrames = track.frames.map { frame ->
                                frame.copy(layers = frame.layers.filterNot { it.id == intent.layerId })
                            }
                            track.copy(frames = updatedFrames)
                        } else track
                    }
                    
                    val firstFrame = updatedTracks.firstOrNull { it.id == state.activeTrackId }?.frames?.firstOrNull()
                    val newActiveLayerId = if (state.activeLayerId == intent.layerId) {
                        firstFrame?.layers?.lastOrNull()?.id ?: ""
                    } else {
                        state.activeLayerId
                    }
                    
                    state.copy(
                        project = state.project.copy(tracks = updatedTracks),
                        activeLayerId = newActiveLayerId
                    )
                }
            }
            is EditorIntent.SetLayerOpacity -> {
                _state.update { state ->
                    val updatedTracks = state.project.tracks.map { track ->
                        if (track.id == state.activeTrackId) {
                            val updatedFrames = track.frames.map { frame ->
                                if (frame.index == state.activeFrameIndex) {
                                    val updatedLayers = frame.layers.map { layer ->
                                        if (layer.id == intent.layerId) layer.copy(opacity = intent.opacity) else layer
                                    }
                                    frame.copy(layers = updatedLayers)
                                } else frame
                            }
                            track.copy(frames = updatedFrames)
                        } else track
                    }
                    state.copy(project = state.project.copy(tracks = updatedTracks))
                }
            }
            is EditorIntent.ToggleLayerVisibility -> {
                _state.update { state ->
                    val updatedTracks = state.project.tracks.map { track ->
                        if (track.id == state.activeTrackId) {
                            val updatedFrames = track.frames.map { frame ->
                                if (frame.index == state.activeFrameIndex) {
                                    val updatedLayers = frame.layers.map { layer ->
                                        if (layer.id == intent.layerId) layer.copy(isVisible = !layer.isVisible) else layer
                                    }
                                    frame.copy(layers = updatedLayers)
                                } else frame
                            }
                            track.copy(frames = updatedFrames)
                        } else track
                    }
                    state.copy(project = state.project.copy(tracks = updatedTracks))
                }
            }
            is EditorIntent.ToggleOnionSkin -> {
                _state.update { it.copy(onionSkinEnabled = !it.onionSkinEnabled) }
            }
            is EditorIntent.Undo -> {
                performUndo()
            }
            is EditorIntent.Redo -> {
                performRedo()
            }
            is EditorIntent.SetExportFormat -> {
                _state.update { it.copy(exportFormat = intent.format) }
            }
            is EditorIntent.SetExportResolution -> {
                _state.update { it.copy(exportResolution = intent.resolution) }
            }
            is EditorIntent.SetExportFps -> {
                _state.update { it.copy(exportFps = intent.fps) }
            }
            is EditorIntent.SetExportLoop -> {
                _state.update { it.copy(exportLoop = intent.loop) }
            }
            is EditorIntent.SetExportQuality -> {
                _state.update { it.copy(exportQuality = intent.quality) }
            }
            is EditorIntent.StartExport -> {
                _state.update { it.copy(isExporting = true, exportProgress = 0f, exportSuccess = false) }
                scope.launch {
                    for (i in 1..10) {
                        kotlinx.coroutines.delay(200)
                        _state.update { it.copy(exportProgress = i * 0.1f) }
                    }
                    _state.update { it.copy(isExporting = false, exportSuccess = true) }
                }
            }
            is EditorIntent.ResetExport -> {
                _state.update { it.copy(isExporting = false, exportProgress = 0f, exportSuccess = false) }
            }
        }
    }

    private fun createInitialState(): EditorState {
        val sampleProjects = SampleData.getSampleProjects()
        val defaultProject = sampleProjects.firstOrNull() ?: Project("default", "Untitled Dreams")
        val firstFrame = defaultProject.mainAnimationTrack().frames.firstOrNull()
        val activeLayerId = firstFrame?.layers?.lastOrNull()?.id ?: "layer_sketch"
        
        return EditorState(
            currentScreen = AppScreen.HOME,
            projectsList = sampleProjects,
            project = defaultProject,
            activeTrackId = "main_anim",
            activeFrameIndex = 0,
            activeLayerId = activeLayerId
        )
    }

    private fun saveToHistory() {
        _state.update {
            val currentProject = it.project
            val newUndo = it.undoStack + currentProject
            it.copy(
                undoStack = newUndo,
                redoStack = emptyList()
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

        val simplified = DrawingEngine.simplifyPath(points, epsilon = 1.0f)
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
                Layer(id = "layer_bg", name = "BG"),
                Layer(id = "layer_color", name = "Color"),
                Layer(id = "layer_sketch", name = "Ink")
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

