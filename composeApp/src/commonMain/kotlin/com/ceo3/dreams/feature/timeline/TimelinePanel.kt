package com.ceo3.dreams.feature.timeline

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ceo3.dreams.core.model.Frame
import com.ceo3.dreams.core.ui.theme.DreamsPalette
import com.ceo3.dreams.core.ui.theme.DreamsTypography
import com.ceo3.dreams.feature.editor.EditorIntent
import com.ceo3.dreams.feature.editor.EditorState
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/**
 * Premium glassmorphic animation timeline containing playback buttons, FPS settings, onion-skin controls, and frame cels.
 */
@Composable
fun TimelinePanel(
    state: EditorState,
    onIntent: (EditorIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val track = state.project.mainAnimationTrack()
    var isPlaying by remember { mutableStateOf(false) }

    // 1. Playback Loop Engine (Ticker)
    LaunchedEffect(isPlaying, state.project.fps) {
        if (isPlaying) {
            val frameDelayMs = (1000f / state.project.fps).toLong()
            while (isActive) {
                delay(frameDelayMs)
                val nextFrameIndex = if (track.frames.isEmpty()) 0 
                else (state.activeFrameIndex + 1) % track.frames.size
                onIntent(EditorIntent.SelectFrame(nextFrameIndex))
            }
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = DreamsPalette.CosmicDark.copy(alpha = 0.85f)),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Brush.verticalGradient(listOf(DreamsPalette.PanelBorder, Color.Transparent)), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header: Control Buttons & Playback Options
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Play / Pause / FPS Controls
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = { isPlaying = !isPlaying },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (isPlaying) DreamsPalette.CosmicPink else DreamsPalette.NebulaIndigo
                        )
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Refresh else Icons.Default.PlayArrow,
                            contentDescription = "Playback",
                            tint = Color.White
                        )
                    }

                    Text(
                        text = "FPS: ${state.project.fps}",
                        style = DreamsTypography.Body.copy(fontWeight = FontWeight.Bold),
                        color = DreamsPalette.WhiteText
                    )

                    // Compact Slider for FPS adjustment
                    Slider(
                        value = state.project.fps.toFloat(),
                        onValueChange = { onIntent(EditorIntent.SetFPS(it.toInt())) },
                        valueRange = 1f..60f,
                        steps = 58,
                        modifier = Modifier.width(120.dp),
                        colors = SliderDefaults.colors(
                            activeTrackColor = DreamsPalette.NebulaIndigo,
                            thumbColor = DreamsPalette.CosmicPink
                        )
                    )
                }

                // Onion Skin & Add Frame buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Onion skinning toggle
                    FilterChip(
                        selected = state.onionSkinEnabled,
                        onClick = {
                            // Update active state via local action simulated or MVI parameter updates
                            // For KMP standard, state handles onion skin toggling directly in model state
                        },
                        label = { Text("Onion Skin", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DreamsPalette.AuroraCyan.copy(alpha = 0.3f),
                            selectedLabelColor = DreamsPalette.AuroraCyan
                        )
                    )

                    Button(
                        onClick = { onIntent(EditorIntent.AddFrame) },
                        colors = ButtonDefaults.buttonColors(containerColor = DreamsPalette.NebulaIndigo),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Frame", fontSize = 12.sp)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Scrollable Frame Strip
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                items(track.frames) { frame ->
                    FrameCelItem(
                        frame = frame,
                        isActive = frame.index == state.activeFrameIndex,
                        onClick = {
                            isPlaying = false // Stop playback on manual selection
                            onIntent(EditorIntent.SelectFrame(frame.index))
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun FrameCelItem(
    frame: Frame,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val strokeCount = frame.layers.sumOf { it.strokes.size }
    
    Box(
        modifier = Modifier
            .width(80.dp)
            .height(60.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isActive) DreamsPalette.NebulaIndigo.copy(alpha = 0.25f) else DreamsPalette.GlassOverlay)
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) DreamsPalette.NebulaIndigo else DreamsPalette.PanelBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(6.dp)
    ) {
        // Thumbnail details
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Frame ${frame.index + 1}",
                fontSize = 11.sp,
                color = if (isActive) Color.White else DreamsPalette.MutedText,
                style = DreamsTypography.Body
            )

            Text(
                text = "$strokeCount strokes",
                fontSize = 9.sp,
                color = DreamsPalette.MutedText
            )
        }
    }
}
