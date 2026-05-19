package com.ceo3.dreams.core.model

/**
 * Defines what physical input maps to a brush dynamic property.
 */
enum class DynamicSource {
    PRESSURE,
    VELOCITY,
    TILT,
    NONE
}

/**
 * Dynamics configuration for a single brush parameter (e.g. Size, Opacity).
 */
data class PropertyDynamics(
    val source: DynamicSource = DynamicSource.NONE,
    val minScale: Float = 0.1f, // The minimum scale factor when source value is at 0
    val maxScale: Float = 1.0f, // The maximum scale factor when source value is at 1
    val jitter: Float = 0f      // Random variance factor (0.0 to 1.0)
)

/**
 * Configuration for brush scattering.
 */
data class ScatterSettings(
    val enabled: Boolean = false,
    val scatterX: Float = 0f,      // Max scatter distance on X axis (pixels)
    val scatterY: Float = 0f,      // Max scatter distance on Y axis (pixels)
    val source: DynamicSource = DynamicSource.NONE
)

/**
 * Complete profile defining a creative drawing brush preset.
 */
data class BrushProfile(
    val id: String,
    val name: String,
    val size: Float = 12f,                 // Base size in pixels
    val flow: Float = 1.0f,                 // Base flow/wetness (0.0 to 1.0)
    val opacity: Float = 1.0f,              // Base opacity (0.0 to 1.0)
    val spacing: Float = 0.1f,              // Dabbing spacing factor (ratio of size, e.g. 0.1 means dab every 10% of brush size)
    val textureId: String? = null,          // Custom brush texture asset ID
    val sizeDynamics: PropertyDynamics = PropertyDynamics(DynamicSource.PRESSURE, 0.2f, 1.0f),
    val opacityDynamics: PropertyDynamics = PropertyDynamics(DynamicSource.PRESSURE, 0.0f, 1.0f),
    val flowDynamics: PropertyDynamics = PropertyDynamics(DynamicSource.VELOCITY, 0.5f, 1.0f),
    val scatter: ScatterSettings = ScatterSettings()
) {
    companion object {
        // Pre-defined premium brushes for the "Dreams" artistic workflow
        val DreamInk = BrushProfile(
            id = "dream_ink",
            name = "Dreamy Ink",
            size = 10f,
            spacing = 0.05f,
            sizeDynamics = PropertyDynamics(DynamicSource.PRESSURE, 0.1f, 1.0f),
            opacityDynamics = PropertyDynamics(DynamicSource.NONE, 1.0f, 1.0f),
            flowDynamics = PropertyDynamics(DynamicSource.VELOCITY, 0.4f, 1.0f)
        )

        val CloudPencil = BrushProfile(
            id = "cloud_pencil",
            name = "Cloud Pencil",
            size = 8f,
            spacing = 0.2f,
            sizeDynamics = PropertyDynamics(DynamicSource.PRESSURE, 0.5f, 1.0f),
            opacityDynamics = PropertyDynamics(DynamicSource.PRESSURE, 0.2f, 1.0f),
            flowDynamics = PropertyDynamics(DynamicSource.NONE, 1.0f, 1.0f),
            scatter = ScatterSettings(enabled = true, scatterX = 1.5f, scatterY = 1.5f, source = DynamicSource.PRESSURE)
        )

        val NebulaSpray = BrushProfile(
            id = "nebula_spray",
            name = "Nebula Spray",
            size = 45f,
            spacing = 0.4f,
            flow = 0.3f,
            opacity = 0.6f,
            sizeDynamics = PropertyDynamics(DynamicSource.TILT, 0.3f, 1.2f),
            opacityDynamics = PropertyDynamics(DynamicSource.PRESSURE, 0.1f, 1.0f),
            scatter = ScatterSettings(enabled = true, scatterX = 25f, scatterY = 25f, source = DynamicSource.PRESSURE)
        )

        val CharcoalChalk = BrushProfile(
            id = "charcoal_chalk",
            name = "Charcoal Chalk",
            size = 18f,
            spacing = 0.25f,
            flow = 0.8f,
            opacity = 0.7f,
            sizeDynamics = PropertyDynamics(DynamicSource.PRESSURE, 0.4f, 1.0f),
            opacityDynamics = PropertyDynamics(DynamicSource.PRESSURE, 0.2f, 0.9f),
            scatter = ScatterSettings(enabled = true, scatterX = 6.0f, scatterY = 6.0f, source = DynamicSource.PRESSURE)
        )

        val Calligraphy = BrushProfile(
            id = "calligraphy",
            name = "Calligraphy",
            size = 15f,
            spacing = 0.02f,
            flow = 1.0f,
            opacity = 1.0f,
            sizeDynamics = PropertyDynamics(DynamicSource.VELOCITY, 0.1f, 1.5f),
            opacityDynamics = PropertyDynamics(DynamicSource.NONE, 1.0f, 1.0f),
            flowDynamics = PropertyDynamics(DynamicSource.NONE, 1.0f, 1.0f)
        )

        val Watercolor = BrushProfile(
            id = "watercolor",
            name = "Watercolor",
            size = 35f,
            spacing = 0.12f,
            flow = 0.4f,
            opacity = 0.3f,
            sizeDynamics = PropertyDynamics(DynamicSource.PRESSURE, 0.7f, 1.3f),
            opacityDynamics = PropertyDynamics(DynamicSource.PRESSURE, 0.3f, 0.8f),
            flowDynamics = PropertyDynamics(DynamicSource.VELOCITY, 0.2f, 0.6f)
        )

        val NeonGlow = BrushProfile(
            id = "neon_glow",
            name = "Neon Glow",
            size = 24f,
            spacing = 0.05f,
            flow = 0.9f,
            opacity = 0.8f,
            sizeDynamics = PropertyDynamics(DynamicSource.PRESSURE, 0.3f, 1.2f),
            opacityDynamics = PropertyDynamics(DynamicSource.PRESSURE, 0.5f, 1.0f),
            scatter = ScatterSettings(enabled = false)
        )

        val PixelInk = BrushProfile(
            id = "pixel_ink",
            name = "Pixel Ink",
            size = 3f,
            spacing = 0.05f,
            flow = 1.0f,
            opacity = 1.0f,
            sizeDynamics = PropertyDynamics(DynamicSource.NONE, 1.0f, 1.0f),
            opacityDynamics = PropertyDynamics(DynamicSource.NONE, 1.0f, 1.0f),
            flowDynamics = PropertyDynamics(DynamicSource.NONE, 1.0f, 1.0f)
        )
    }
}
