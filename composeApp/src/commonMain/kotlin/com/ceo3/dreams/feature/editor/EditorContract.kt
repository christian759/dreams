package com.ceo3.dreams.feature.editor

import androidx.compose.ui.graphics.Color
import com.ceo3.dreams.core.model.*

/**
 * Screens available in the application.
 */
enum class AppScreen {
    HOME,
    EDITOR,
    EXPORT,
    LAYERS_PANEL
}

/**
 * Current tools available for the creative workflow.
 */
enum class EditorTool {
    PEN,
    ERASER,
    SELECT,
    NAVIGATE
}

/**
 * Immutable State for the MVI Editor workflow.
 */
data class EditorState(
    val currentScreen: AppScreen = AppScreen.HOME,
    val projectsList: List<Project> = emptyList(),
    
    val project: Project = Project("default", "Untitled Dreams"),
    val activeTrackId: String = "main_anim",
    val activeFrameIndex: Int = 0,
    val activeLayerId: String = "layer_sketch",
    
    // Tools State
    val activeTool: EditorTool = EditorTool.PEN,
    val selectedBrush: BrushProfile = BrushProfile.DreamInk,
    val selectedColor: Color = Color(0xFF6366F1), // Nebula Indigo
    
    // Canvas View State
    val canvasTransform: com.ceo3.dreams.core.ui.gestures.CanvasTransformState = com.ceo3.dreams.core.ui.gestures.CanvasTransformState(),
    
    // Real-time active drawing stroke
    val activeStrokePoints: List<VectorPoint> = emptyList(),
    
    // Undo / Redo History Stacks (Non-Destructive Stack of Project entities)
    val undoStack: List<Project> = emptyList(),
    val redoStack: List<Project> = emptyList(),
    
    // Onion Skinning Settings
    val onionSkinEnabled: Boolean = true,
    val onionSkinCountBefore: Int = 2,
    val onionSkinCountAfter: Int = 1,
    val onionSkinOpacityDecay: Float = 0.6f,

    // Export Settings State
    val exportFormat: String = "GIF", // GIF, MP4, WebP, PNG seq
    val exportResolution: String = "1080 x 1080",
    val exportFps: Int = 24,
    val exportLoop: Boolean = true,
    val exportQuality: String = "High", // High, Medium, Low
    val isExporting: Boolean = false,
    val exportProgress: Float = 0f,
    val exportSuccess: Boolean = false
) {
    val currentFrame: Frame?
        get() = project.getFrameAtIndex(activeTrackId, activeFrameIndex)

    val activeLayer: Layer?
        get() = currentFrame?.layers?.firstOrNull { it.id == activeLayerId }
}

/**
 * User intents originating from touch, stylus, keyboard, or UI panels.
 */
sealed interface EditorIntent {
    // Navigation & Project management
    data class NavigateTo(val screen: AppScreen) : EditorIntent
    data class SelectProject(val projectId: String) : EditorIntent
    data class CreateNewProject(val name: String, val width: Int, val height: Int, val fps: Int) : EditorIntent
    data class LoadTemplate(val templateId: String, val templateName: String) : EditorIntent
    data class DeleteProject(val projectId: String) : EditorIntent

    // Styling & Presets
    data class SelectTool(val tool: EditorTool) : EditorIntent
    data class SelectBrush(val brush: BrushProfile) : EditorIntent
    data class SelectColor(val color: Color) : EditorIntent
    data class UpdateBrushSize(val size: Float) : EditorIntent
    data class UpdateBrushOpacity(val opacity: Float) : EditorIntent
    
    // Multi-Touch Transformation
    data class UpdateCanvasTransform(val transform: com.ceo3.dreams.core.ui.gestures.CanvasTransformState) : EditorIntent
    
    // Drawing Actions
    data class StartStroke(val point: VectorPoint) : EditorIntent
    data class DragStroke(val point: VectorPoint) : EditorIntent
    object EndStroke : EditorIntent
    
    // Frame-by-Frame Timeline Actions
    object AddFrame : EditorIntent
    data class DeleteFrame(val index: Int) : EditorIntent
    data class DuplicateFrame(val index: Int) : EditorIntent
    data class SelectFrame(val index: Int) : EditorIntent
    data class SetFPS(val fps: Int) : EditorIntent
    
    // Layers Actions
    data class SelectLayer(val layerId: String) : EditorIntent
    data class AddLayer(val name: String) : EditorIntent
    data class DeleteLayer(val layerId: String) : EditorIntent
    data class SetLayerOpacity(val layerId: String, val opacity: Float) : EditorIntent
    data class ToggleLayerVisibility(val layerId: String) : EditorIntent

    // Onion Skin actions
    object ToggleOnionSkin : EditorIntent

    // History Actions
    object Undo : EditorIntent
    object Redo : EditorIntent

    // Export Actions
    data class SetExportFormat(val format: String) : EditorIntent
    data class SetExportResolution(val resolution: String) : EditorIntent
    data class SetExportFps(val fps: Int) : EditorIntent
    data class SetExportLoop(val loop: Boolean) : EditorIntent
    data class SetExportQuality(val quality: String) : EditorIntent
    object StartExport : EditorIntent
    object ResetExport : EditorIntent
}

/**
 * Fire-and-forget side effects (e.g. show toast, trigger haptics on stylus double-tap).
 */
sealed interface EditorSideEffect {
    data class ShowToast(val message: String) : EditorSideEffect
    object TriggerHapticFeedback : EditorSideEffect
}

