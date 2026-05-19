package com.ceo3.dreams.core.model

/**
 * Palette representing a customized list of colors.
 */
data class ColorPalette(
    val name: String,
    val colors: List<ULong>
)

/**
 * Root project format representing a complete animation workspace (.dreams).
 */
data class Project(
    val id: String,
    val name: String,
    val width: Int = 1920,
    val height: Int = 1080,
    val fps: Int = 24,
    val tracks: List<TimelineTrack> = emptyList(),
    val palettes: List<ColorPalette> = emptyList(),
    val brushPresets: List<BrushProfile> = emptyList(),
    val version: Int = 1
) {
    /**
     * Gets the main animation track. If none exists, creates a default empty one.
     */
    fun mainAnimationTrack(): TimelineTrack {
        return tracks.firstOrNull { it.type == TrackType.ANIMATION }
            ?: TimelineTrack("main_anim", "Animation Track", TrackType.ANIMATION)
    }

    /**
     * Helper to find a specific frame across the animation tracks by its timeline index.
     */
    fun getFrameAtIndex(trackId: String, index: Int): Frame? {
        return tracks.firstOrNull { it.id == trackId }?.frames?.firstOrNull { it.index == index }
    }
}
