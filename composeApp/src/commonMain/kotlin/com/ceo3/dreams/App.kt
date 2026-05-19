package com.ceo3.dreams

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.ceo3.dreams.core.model.*
import com.ceo3.dreams.core.ui.components.ColorWheel
import com.ceo3.dreams.core.ui.theme.DreamsColorScheme
import com.ceo3.dreams.core.ui.theme.DreamsPalette
import com.ceo3.dreams.core.ui.theme.DreamsTypography
import com.ceo3.dreams.feature.editor.*
import com.ceo3.dreams.feature.timeline.TimelinePanel
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    val viewModel = remember { EditorViewModel() }
    val state by viewModel.state.collectAsState()

    MaterialTheme(colorScheme = DreamsColorScheme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DreamsPalette.DeepSpace)
        ) {
            // 1. Core Interactive Drawing Canvas (Middle Layer)
            DrawingCanvas(
                state = state,
                onIntent = { viewModel.onIntent(it) },
                modifier = Modifier.fillMaxSize()
            )

            // 2. High-End Floating HUD Panels (Overlay Layer)
            
            // Left Column: Toolbar + Expandable Brush Settings Panel
            Row(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Toolbar Card (Tool selection & Undo/Redo)
                Card(
                    colors = CardDefaults.cardColors(containerColor = DreamsPalette.CosmicDark.copy(alpha = 0.8f)),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .width(76.dp)
                        .border(1.dp, DreamsPalette.PanelBorder.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Tool Switchers
                        ToolIcon(
                            icon = Icons.Default.Create,
                            label = "Pen",
                            isSelected = state.activeTool == EditorTool.PEN,
                            onClick = { viewModel.onIntent(EditorIntent.SelectTool(EditorTool.PEN)) }
                        )

                        ToolIcon(
                            icon = Icons.Default.Clear,
                            label = "Eraser",
                            isSelected = state.activeTool == EditorTool.ERASER,
                            onClick = { viewModel.onIntent(EditorIntent.SelectTool(EditorTool.ERASER)) }
                        )

                        ToolIcon(
                            icon = Icons.Default.Refresh,
                            label = "Move",
                            isSelected = state.activeTool == EditorTool.NAVIGATE,
                            onClick = { viewModel.onIntent(EditorIntent.SelectTool(EditorTool.NAVIGATE)) }
                        )

                        HorizontalDivider(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            color = DreamsPalette.PanelBorder
                        )

                        // Undo & Redo Actions
                        IconButton(
                            onClick = { viewModel.onIntent(EditorIntent.Undo) },
                            enabled = state.undoStack.isNotEmpty()
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Undo",
                                tint = if (state.undoStack.isNotEmpty()) Color.White else DreamsPalette.MutedText
                            )
                        }

                        IconButton(
                            onClick = { viewModel.onIntent(EditorIntent.Redo) },
                            enabled = state.redoStack.isNotEmpty()
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = "Redo",
                                tint = if (state.redoStack.isNotEmpty()) Color.White else DreamsPalette.MutedText
                            )
                        }
                    }
                }

                // Expandable Brush Preset and Size Configuration Drawer
                AnimatedVisibility(
                    visible = state.activeTool == EditorTool.PEN || state.activeTool == EditorTool.ERASER,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DreamsPalette.CosmicDark.copy(alpha = 0.85f)),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .width(260.dp)
                            .border(1.dp, DreamsPalette.PanelBorder.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "Brushes",
                                style = DreamsTypography.Headline.copy(fontSize = 16.sp)
                            )
                            
                            // Scrollable list of creative brushes
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(240.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                state.project.brushPresets.forEach { brush ->
                                    val isSelected = state.selectedBrush.id == brush.id
                                    
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSelected) DreamsPalette.NebulaIndigo.copy(alpha = 0.2f) else Color.Transparent)
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) DreamsPalette.NebulaIndigo else Color.Transparent,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable { viewModel.onIntent(EditorIntent.SelectBrush(brush)) }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = brush.name,
                                                color = if (isSelected) Color.White else DreamsPalette.WhiteText,
                                                style = DreamsTypography.Body.copy(
                                                    fontSize = 13.sp, 
                                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                                )
                                            )
                                            Text(
                                                text = "${brush.size.toInt()}px · Spacing ${(brush.spacing * 100).toInt()}%",
                                                color = DreamsPalette.MutedText,
                                                style = DreamsTypography.Caption.copy(fontSize = 10.sp)
                                            )
                                        }
                                        
                                        // Visual representation of the brush tip sizing
                                        Box(
                                            modifier = Modifier
                                                .size((brush.size / 2).coerceIn(4f, 16f).dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) DreamsPalette.CosmicPink else DreamsPalette.PanelBorder)
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = DreamsPalette.PanelBorder)

                            // Interactive Size Tuning Slider
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Brush Size",
                                        style = DreamsTypography.Subtitle.copy(fontSize = 12.sp)
                                    )
                                    Text(
                                        text = "${state.selectedBrush.size.toInt()} px",
                                        style = DreamsTypography.Body.copy(fontSize = 12.sp, color = DreamsPalette.AuroraCyan)
                                    )
                                }
                                
                                Slider(
                                    value = state.selectedBrush.size,
                                    onValueChange = { viewModel.onIntent(EditorIntent.UpdateBrushSize(it)) },
                                    valueRange = 1f..100f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = DreamsPalette.CosmicPink,
                                        activeTrackColor = DreamsPalette.NebulaIndigo,
                                        inactiveTrackColor = DreamsPalette.PanelBorder
                                    ),
                                    modifier = Modifier.height(24.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Right Column: Gorgeous Color Wheel selection drawer
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 16.dp)
                    .width(220.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DreamsPalette.CosmicDark.copy(alpha = 0.8f)),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, DreamsPalette.PanelBorder.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Color Palette",
                            style = DreamsTypography.Headline.copy(fontSize = 16.sp),
                            modifier = Modifier.align(Alignment.Start)
                        )

                        // Interactive HSV color wheel Composable
                        ColorWheel(
                            selectedColor = state.selectedColor,
                            onColorChanged = { viewModel.onIntent(EditorIntent.SelectColor(it)) },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Selected Color Swatch Showcase
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(state.selectedColor)
                                .border(1.dp, DreamsPalette.PanelBorder, RoundedCornerShape(12.dp))
                        )

                        // Color swatches (Quick Palette)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val swatches = listOf(
                                Color(0xFF6366F1), // Indigo
                                Color(0xFFEC4899), // Pink
                                Color(0xFF14B8A6), // Cyan
                                Color(0xFFF59E0B), // Gold
                                Color.White,
                                Color.Black
                            )
                            swatches.forEach { swatch ->
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                        .border(
                                            width = if (state.selectedColor == swatch) 2.dp else 1.dp,
                                            color = if (state.selectedColor == swatch) Color.White else DreamsPalette.PanelBorder,
                                            shape = CircleShape
                                        )
                                        .clickable { viewModel.onIntent(EditorIntent.SelectColor(swatch)) }
                                )
                            }
                        }
                    }
                }
            }

            // Top Header Panel: Project Name & View Reset Options
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DreamsPalette.CosmicDark.copy(alpha = 0.8f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .border(1.dp, DreamsPalette.PanelBorder.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = state.project.name,
                            style = DreamsTypography.Headline.copy(fontSize = 16.sp, color = DreamsPalette.WhiteText)
                        )
                        VerticalDivider(
                            modifier = Modifier
                                .height(16.dp)
                                .width(1.dp),
                            color = DreamsPalette.PanelBorder
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(DreamsPalette.GlassOverlay)
                                .clickable {
                                    viewModel.onIntent(
                                        EditorIntent.UpdateCanvasTransform(com.ceo3.dreams.core.ui.gestures.CanvasTransformState())
                                    )
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset Canvas",
                                tint = DreamsPalette.AuroraCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Reset View",
                                fontSize = 11.sp,
                                color = DreamsPalette.WhiteText,
                                style = DreamsTypography.Body
                            )
                        }
                    }
                }
            }

            // 3. Frame Timeline Panel at the bottom
            TimelinePanel(
                state = state,
                onIntent = { viewModel.onIntent(it) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            )
        }
    }
}

@Composable
fun ToolIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isSelected) DreamsPalette.NebulaIndigo else Color.Transparent)
                .border(
                    width = if (isSelected) 0.dp else 1.dp,
                    color = if (isSelected) Color.Transparent else DreamsPalette.PanelBorder,
                    shape = RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) Color.White else DreamsPalette.MutedText
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 9.sp,
            color = if (isSelected) Color.White else DreamsPalette.MutedText,
            style = DreamsTypography.Body
        )
    }
}