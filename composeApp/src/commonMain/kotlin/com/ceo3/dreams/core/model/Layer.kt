package com.ceo3.dreams.core.model

/**
 * An animation or drawing layer containing non-destructive vector strokes.
 */
data class Layer(
    val id: String,
    val name: String,
    val strokes: List<Stroke> = emptyList(),
    val isVisible: Boolean = true,
    val opacity: Float = 1.0f,          // 0.0 to 1.0
    val blendMode: BlendMode = BlendMode.NORMAL,
    val isLocked: Boolean = false,
    val isReference: Boolean = false   // Procreate-style Lightbox reference layer
)
