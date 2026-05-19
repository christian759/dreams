package com.ceo3.dreams.feature.editor

import androidx.compose.ui.graphics.Color
import com.ceo3.dreams.core.model.*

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
    val project: Project = Project("default", "Untitled Dreams"),
    val activeTrackId: String = "main_anim",
    val activeFrameIndex: Int = 0,
    val activeLayerId: String = "",
    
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
    val onionSkinOpacityDecay: Float = 0.6f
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
    // Styling & Presets
    data class SelectTool(val tool: EditorTool) : EditorIntent
    data class SelectBrush(val brush: BrushProfile) : EditorIntent
    data class SelectColor(val color: Color) : EditorIntent
    data class UpdateBrushSize(val size: Float) : EditorIntent
    
    // Multi-Touch Transformation
    data class UpdateCanvasTransform(val transform: com.ceo3.dreams.core.ui.gestures.CanvasTransformState) : EditorIntent
    
    // Drawing Actions
    data class StartStroke(val point: VectorPoint) : EditorIntent
    data class DragStroke(val point: VectorPoint) : EditorIntent
    object EndStroke : EditorIntent
    
    // Frame-by-Frame Timeline Actions
    object AddFrame : EditorIntent
    data class SelectFrame(val index: Int) : EditorIntent
    data class SetFPS(val fps: Int) : EditorIntent
    
    // History Actions
    object Undo : EditorIntent
    object Redo : EditorIntent
}

/**
 * Fire-and-forget side effects (e.g. show toast, trigger haptics on stylus double-tap).
 */
sealed interface EditorSideEffect {
    data class ShowToast(val message: String) : EditorSideEffect
    object TriggerHapticFeedback : EditorSideEffect
}
