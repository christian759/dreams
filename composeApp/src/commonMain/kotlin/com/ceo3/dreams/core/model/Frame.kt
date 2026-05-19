package com.ceo3.dreams.core.model

/**
 * Represents a single frame in the 2D animation, containing a local stack of layers.
 */
data class Frame(
    val id: String,
    val index: Int,                     // Timeline frame index (0-indexed)
    val layers: List<Layer> = emptyList(),
    val durationFrames: Int = 1         // Exposure sheet length (how long this frame is held)
)

/**
 * Type of track on the timeline.
 */
enum class TrackType {
    ANIMATION,
    AUDIO,
    EFFECTS
}

/**
 * Represents a track in the master multi-track timeline.
 */
data class TimelineTrack(
    val id: String,
    val name: String,
    val type: TrackType = TrackType.ANIMATION,
    val frames: List<Frame> = emptyList(),
    val isMuted: Boolean = false,
    val isLocked: Boolean = false
)
