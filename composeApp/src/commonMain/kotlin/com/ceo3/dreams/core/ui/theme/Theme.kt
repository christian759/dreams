package com.ceo3.dreams.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Dreams Premium Palette: Dark Galactic Aesthetics
object DreamsPalette {
    val DeepSpace = Color(0xFF060713)       // Deepest background
    val CosmicDark = Color(0xFF0F0F25)      // UI Panel Background
    val NebulaIndigo = Color(0xFF6366F1)    // Main brand accent
    val CosmicPink = Color(0xFFEC4899)      // Secondary accent (active keyframe, brush flow)
    val AuroraCyan = Color(0xFF14B8A6)      // Tertiary accent (onion skin back, success)
    val StarlightGold = Color(0xFFF59E0B)   // Warning, onion skin forward, highlighted state
    
    val PanelBorder = Color(0xFF26264C)     // High-end glowing panel borders
    val GlassOverlay = Color(0x330B0B1E)    // Frosted glass panel backdrop
    val MutedText = Color(0xFF8B8BA7)       // Subtitles
    val WhiteText = Color(0xFFF1F1F7)       // Primary titles
}

val DreamsColorScheme: ColorScheme = darkColorScheme(
    primary = DreamsPalette.NebulaIndigo,
    secondary = DreamsPalette.CosmicPink,
    tertiary = DreamsPalette.AuroraCyan,
    background = DreamsPalette.DeepSpace,
    surface = DreamsPalette.CosmicDark,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = DreamsPalette.WhiteText,
    onSurface = DreamsPalette.WhiteText
)

object DreamsTypography {
    val Headline = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        color = DreamsPalette.WhiteText
    )
    val Subtitle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        color = DreamsPalette.MutedText
    )
    val Body = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = DreamsPalette.WhiteText
    )
    val Caption = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
        fontSize = 12.sp,
        color = DreamsPalette.MutedText
    )
}
