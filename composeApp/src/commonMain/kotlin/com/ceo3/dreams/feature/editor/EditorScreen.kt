package com.ceo3.dreams.feature.editor

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ceo3.dreams.core.model.Frame
import com.ceo3.dreams.core.model.Layer
import com.ceo3.dreams.core.ui.components.ColorWheel
import com.ceo3.dreams.core.ui.theme.DreamsPalette
import com.ceo3.dreams.core.ui.theme.DreamsTypography
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    state: EditorState,
    onIntent: (EditorIntent) -> Unit
) {
    val track = state.project.mainAnimationTrack()
    val frames = track.frames
    val currentFrame = state.currentFrame
    var isPlaying by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }

    // Playback Ticker Loop
    LaunchedEffect(isPlaying, state.project.fps) {
        if (isPlaying) {
            val delayMs = (1000f / state.project.fps).toLong()
            while (isActive) {
                delay(delayMs)
                val nextIdx = if (frames.isEmpty()) 0 else (state.activeFrameIndex + 1) % frames.size
                onIntent(EditorIntent.SelectFrame(nextIdx))
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DreamsPalette.DeepSpace)
    ) {
        // 1. Drawing Canvas (Central Space)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 90.dp, end = 260.dp, top = 60.dp, bottom = 120.dp)
        ) {
            DrawingCanvas(
                state = state,
                onIntent = onIntent,
                modifier = Modifier.fillMaxSize()
            )

            // F4 / 12 Tag on Canvas Corner
            Box(
                modifier = Modifier
                    .padding(16.dp)
                    .align(Alignment.TopStart)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "F${state.activeFrameIndex + 1} / ${frames.size}",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 2. Top Header Status Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(DreamsPalette.CosmicDark.copy(alpha = 0.9f))
                .border(1.dp, DreamsPalette.PanelBorder, RoundedCornerShape(0.dp))
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${state.project.name} · Frame ${state.activeFrameIndex + 1}",
                style = DreamsTypography.Headline.copy(fontSize = 16.sp),
                color = Color.White
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // FPS Status Indicator
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(DreamsPalette.AuroraCyan.copy(alpha = 0.15f))
                        .border(1.dp, DreamsPalette.AuroraCyan.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${state.project.fps} fps",
                        color = DreamsPalette.AuroraCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Onion Toggle Button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (state.onionSkinEnabled) DreamsPalette.CosmicPink.copy(alpha = 0.15f) else Color.Transparent)
                        .border(
                            width = 1.dp,
                            color = if (state.onionSkinEnabled) DreamsPalette.CosmicPink.copy(alpha = 0.4f) else DreamsPalette.PanelBorder,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onIntent(EditorIntent.ToggleOnionSkin) }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Onion",
                        color = if (state.onionSkinEnabled) DreamsPalette.CosmicPink else DreamsPalette.MutedText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 3. Left Toolbar Panel (Stylus / Color Tools)
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 12.dp)
                .width(64.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(DreamsPalette.CosmicDark.copy(alpha = 0.9f))
                .border(1.dp, DreamsPalette.PanelBorder, RoundedCornerShape(20.dp))
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Home Screen button
            IconButton(onClick = { onIntent(EditorIntent.NavigateTo(AppScreen.HOME)) }) {
                Icon(Icons.Default.Home, contentDescription = "Home", tint = DreamsPalette.MutedText)
            }

            Divider(color = DreamsPalette.PanelBorder, modifier = Modifier.padding(horizontal = 8.dp))

            // Color Swatch Button (Toggles Popover)
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(state.selectedColor)
                    .border(2.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                    .clickable { showColorPicker = !showColorPicker }
            )

            // Drawing Tool selectors
            ToolSelectIcon(
                icon = Icons.Default.Create,
                isSelected = state.activeTool == EditorTool.PEN,
                onClick = { onIntent(EditorIntent.SelectTool(EditorTool.PEN)) }
            )

            ToolSelectIcon(
                icon = Icons.Default.Clear,
                isSelected = state.activeTool == EditorTool.ERASER,
                onClick = { onIntent(EditorIntent.SelectTool(EditorTool.ERASER)) }
            )

            ToolSelectIcon(
                icon = Icons.Default.Refresh,
                isSelected = state.activeTool == EditorTool.NAVIGATE,
                onClick = { onIntent(EditorIntent.SelectTool(EditorTool.NAVIGATE)) }
            )

            Divider(color = DreamsPalette.PanelBorder, modifier = Modifier.padding(horizontal = 8.dp))

            // Undo / Redo
            IconButton(
                onClick = { onIntent(EditorIntent.Undo) },
                enabled = state.undoStack.isNotEmpty()
            ) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Undo",
                    tint = if (state.undoStack.isNotEmpty()) Color.White else DreamsPalette.MutedText.copy(alpha = 0.4f)
                )
            }

            IconButton(
                onClick = { onIntent(EditorIntent.Redo) },
                enabled = state.redoStack.isNotEmpty()
            ) {
                Icon(
                    Icons.Default.ArrowForward,
                    contentDescription = "Redo",
                    tint = if (state.redoStack.isNotEmpty()) Color.White else DreamsPalette.MutedText.copy(alpha = 0.4f)
                )
            }

            Divider(color = DreamsPalette.PanelBorder, modifier = Modifier.padding(horizontal = 8.dp))

            // Export Screen Trigger
            IconButton(onClick = { onIntent(EditorIntent.NavigateTo(AppScreen.EXPORT)) }) {
                Icon(Icons.Default.Share, contentDescription = "Export", tint = DreamsPalette.AuroraCyan)
            }
        }

        // Color Picker Floating Window Overlay
        AnimatedVisibility(
            visible = showColorPicker,
            enter = fadeIn() + expandIn(),
            exit = fadeOut() + shrinkOut(),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 84.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DreamsPalette.CosmicDark),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .width(200.dp)
                    .border(1.dp, DreamsPalette.PanelBorder, RoundedCornerShape(20.dp))
                    .padding(16.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Select Color", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    
                    ColorWheel(
                        selectedColor = state.selectedColor,
                        onColorChanged = { onIntent(EditorIntent.SelectColor(it)) },
                        modifier = Modifier.fillMaxWidth().height(120.dp)
                    )

                    // Swatches list
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val swatches = listOf(
                            Color(0xFF6366F1), Color(0xFFEC4899), Color(0xFF14B8A6),
                            Color(0xFFF59E0B), Color.White, Color.Black
                        )
                        swatches.forEach { sw ->
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(sw)
                                    .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                                    .clickable { onIntent(EditorIntent.SelectColor(sw)) }
                            )
                        }
                    }
                }
            }
        }

        // 4. Right Brush Sizing & Layer Panel Sidebar
        Card(
            colors = CardDefaults.cardColors(containerColor = DreamsPalette.CosmicDark.copy(alpha = 0.9f)),
            shape = RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(248.dp)
                .fillMaxHeight()
                .padding(top = 60.dp, bottom = 120.dp)
                .border(
                    width = 1.dp,
                    color = DreamsPalette.PanelBorder,
                    shape = RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                
                // LAYERS SECTION
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LAYERS",
                            style = DreamsTypography.Subtitle.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = DreamsPalette.MutedText
                        )
                        
                        Text(
                            text = "Edit All",
                            color = DreamsPalette.NebulaIndigo,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onIntent(EditorIntent.NavigateTo(AppScreen.LAYERS_PANEL)) }
                        )
                    }

                    // Display quick preview layers
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        currentFrame?.layers?.asReversed()?.take(3)?.forEach { layer ->
                            val isActive = state.activeLayerId == layer.id
                            val swatchColor = when (layer.name) {
                                "Ink" -> Color(0xFF6366F1)
                                "Color" -> Color(0xFFEC4899)
                                "BG" -> Color(0xFF14B8A6)
                                else -> Color(0xFFF59E0B)
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isActive) DreamsPalette.NebulaIndigo.copy(alpha = 0.15f) else Color.Transparent)
                                    .border(
                                        width = 1.dp,
                                        color = if (isActive) DreamsPalette.NebulaIndigo else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { onIntent(EditorIntent.SelectLayer(layer.id)) }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(swatchColor)
                                    )
                                    Text(
                                        text = layer.name,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                
                                Icon(
                                    imageVector = if (layer.isVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = null,
                                    tint = if (layer.isVisible) Color.White else DreamsPalette.MutedText,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                Divider(color = DreamsPalette.PanelBorder)

                // BRUSH SIZE SECTION
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "BRUSH SIZE",
                            style = DreamsTypography.Subtitle.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = DreamsPalette.MutedText
                        )
                        Text(
                            text = "${state.selectedBrush.size.toInt()}px",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Slider(
                        value = state.selectedBrush.size,
                        onValueChange = { onIntent(EditorIntent.UpdateBrushSize(it)) },
                        valueRange = 1f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = DreamsPalette.NebulaIndigo,
                            inactiveTrackColor = DreamsPalette.PanelBorder
                        )
                    )
                }

                // OPACITY SECTION
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "OPACITY",
                            style = DreamsTypography.Subtitle.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = DreamsPalette.MutedText
                        )
                        Text(
                            text = "${(state.selectedBrush.opacity * 100).toInt()}%",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Slider(
                        value = state.selectedBrush.opacity,
                        onValueChange = { onIntent(EditorIntent.UpdateBrushOpacity(it)) },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = DreamsPalette.NebulaIndigo,
                            inactiveTrackColor = DreamsPalette.PanelBorder
                        )
                    )
                }
            }
        }

        // 5. Bottom Timeline Panel (Frame cells and playback)
        Card(
            colors = CardDefaults.cardColors(containerColor = DreamsPalette.CosmicDark.copy(alpha = 0.9f)),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(110.dp)
                .border(
                    width = 1.dp,
                    color = DreamsPalette.PanelBorder,
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Play & FPS control panel
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = { isPlaying = !isPlaying },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (isPlaying) DreamsPalette.CosmicPink else DreamsPalette.NebulaIndigo
                        ),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Refresh else Icons.Default.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = Color.White
                        )
                    }

                    Column(verticalArrangement = Arrangement.Center) {
                        Text(
                            text = "${state.project.fps} fps",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Slider(
                            value = state.project.fps.toFloat(),
                            onValueChange = { onIntent(EditorIntent.SetFPS(it.toInt())) },
                            valueRange = 1f..60f,
                            modifier = Modifier.width(90.dp),
                            colors = SliderDefaults.colors(
                                activeTrackColor = DreamsPalette.NebulaIndigo,
                                thumbColor = DreamsPalette.CosmicPink
                            )
                        )
                    }
                }

                Spacer(Modifier.width(16.dp))

                // Scrollable frames strip list
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(frames) { frame ->
                        var showMenu by remember { mutableStateOf(false) }

                        Box {
                            FrameCell(
                                frame = frame,
                                isActive = frame.index == state.activeFrameIndex,
                                onClick = {
                                    isPlaying = false
                                    onIntent(EditorIntent.SelectFrame(frame.index))
                                },
                                onLongClick = { showMenu = true }
                            )

                            // Long press action menu (Duplicate/Delete)
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                                modifier = Modifier.background(DreamsPalette.CosmicDark)
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Duplicate Frame", color = Color.White) },
                                    onClick = {
                                        onIntent(EditorIntent.DuplicateFrame(frame.index))
                                        showMenu = false
                                    }
                                )
                                if (frames.size > 1) {
                                    DropdownMenuItem(
                                        text = { Text("Delete Frame", color = Color.Red) },
                                        onClick = {
                                            onIntent(EditorIntent.DeleteFrame(frame.index))
                                            showMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // "+ Add Frame" Dotted Card
                    item {
                        Box(
                            modifier = Modifier
                                .width(72.dp)
                                .height(72.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DreamsPalette.CosmicDark.copy(alpha = 0.5f))
                                .border(
                                    width = 1.dp,
                                    color = DreamsPalette.NebulaIndigo.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(12.dp),
                                    style = Stroke(
                                        width = 1.dp.value,
                                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                                    )
                                )
                                .clickable { onIntent(EditorIntent.AddFrame) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = DreamsPalette.NebulaIndigo)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ToolSelectIcon(
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) DreamsPalette.NebulaIndigo else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isSelected) Color.White else DreamsPalette.MutedText
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FrameCell(
    frame: Frame,
    isActive: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val totalStrokes = frame.layers.sumOf { it.strokes.size }
    
    Box(
        modifier = Modifier
            .width(72.dp)
            .height(72.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isActive) DreamsPalette.NebulaIndigo.copy(alpha = 0.2f) else DreamsPalette.GlassOverlay)
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) DreamsPalette.NebulaIndigo else DreamsPalette.PanelBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(6.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${frame.index + 1}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isActive) Color.White else DreamsPalette.MutedText
            )
            
            Text(
                text = "$totalStrokes cels",
                fontSize = 9.sp,
                color = DreamsPalette.MutedText
            )
        }
    }
}
