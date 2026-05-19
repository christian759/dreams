package com.ceo3.dreams.feature.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ceo3.dreams.core.model.BlendMode
import com.ceo3.dreams.core.model.BrushProfile
import com.ceo3.dreams.core.model.DynamicSource
import com.ceo3.dreams.core.model.VectorPoint
import com.ceo3.dreams.core.ui.theme.DreamsPalette
import com.ceo3.dreams.core.ui.theme.DreamsTypography

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayersPanel(
    state: EditorState,
    onIntent: (EditorIntent) -> Unit
) {
    val currentFrame = state.currentFrame
    val layers = currentFrame?.layers ?: emptyList()
    var showAddLayerDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DreamsPalette.DeepSpace)
            .padding(16.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Layers — ${state.project.name} · F${state.activeFrameIndex + 1}",
                style = DreamsTypography.Headline.copy(fontSize = 18.sp),
                color = Color.White
            )

            Button(
                onClick = { onIntent(EditorIntent.NavigateTo(AppScreen.EDITOR)) },
                colors = ButtonDefaults.buttonColors(containerColor = DreamsPalette.NebulaIndigo),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Done", fontWeight = FontWeight.Bold)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 64.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Left/Center: Canvas Preview Box
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(20.dp))
                    .background(DreamsPalette.CosmicDark)
                    .border(1.dp, DreamsPalette.PanelBorder, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Skia Canvas representation for preview
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .fillMaxHeight(0.9f)
                        .background(Color.White, RoundedCornerShape(8.dp))
                        .border(1.dp, DreamsPalette.PanelBorder.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                ) {
                    val scaleX = size.width / state.project.width
                    val scaleY = size.height / state.project.height
                    val minScale = kotlin.math.min(scaleX, scaleY)

                    // Draw all visible layers
                    currentFrame?.layers?.forEach { layer ->
                        if (layer.isVisible) {
                            layer.strokes.forEach { stroke ->
                                val strokeColor = Color(stroke.color).copy(alpha = Color(stroke.color).alpha * layer.opacity)
                                val finalColor = if (stroke.isEraser) Color.White else strokeColor

                                stroke.points.forEachIndexed { index, pt ->
                                    if (index == 0) {
                                        drawCircle(
                                            color = finalColor,
                                            radius = (stroke.brush.size * pt.pressure * minScale / 2).coerceAtLeast(1f),
                                            center = Offset(pt.x * minScale, pt.y * minScale)
                                        )
                                    } else {
                                        val p0 = stroke.points[index - 1]
                                        val p1 = pt
                                        // Draw a line connecting the points
                                        drawLine(
                                            color = finalColor,
                                            start = Offset(p0.x * minScale, p0.y * minScale),
                                            end = Offset(p1.x * minScale, p1.y * minScale),
                                            strokeWidth = stroke.brush.size * pt.pressure * minScale
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Right: Layers List Panel
            Card(
                colors = CardDefaults.cardColors(containerColor = DreamsPalette.CosmicDark),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .width(320.dp)
                    .fillMaxHeight()
                    .border(1.dp, DreamsPalette.PanelBorder, RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "LAYERS",
                            style = DreamsTypography.Subtitle.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = DreamsPalette.MutedText,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        // Scrollable Layers List
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(layers.asReversed()) { layer ->
                                val isActive = state.activeLayerId == layer.id
                                
                                // Color swatches for visual identifier
                                val swatchColor = when (layer.name) {
                                    "Ink" -> Color(0xFF6366F1)
                                    "Color" -> Color(0xFFEC4899)
                                    "BG" -> Color(0xFF14B8A6)
                                    else -> Color(0xFFF59E0B)
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isActive) DreamsPalette.NebulaIndigo.copy(alpha = 0.15f) else Color.Transparent)
                                        .border(
                                            width = 1.dp,
                                            color = if (isActive) DreamsPalette.NebulaIndigo else DreamsPalette.PanelBorder,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { onIntent(EditorIntent.SelectLayer(layer.id)) }
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            // Swatch circle
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(swatchColor)
                                            )

                                            Column {
                                                Text(
                                                    text = layer.name,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp
                                                )
                                                Text(
                                                    text = "${layer.blendMode.name} · ${(layer.opacity * 100).toInt()}%",
                                                    color = DreamsPalette.MutedText,
                                                    fontSize = 10.sp
                                                )
                                            }
                                        }

                                        // Layer controls (Visibility & Delete)
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            IconButton(
                                                onClick = { onIntent(EditorIntent.ToggleLayerVisibility(layer.id)) },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (layer.isVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                    contentDescription = "Toggle Visibility",
                                                    tint = if (layer.isVisible) DreamsPalette.AuroraCyan else DreamsPalette.MutedText,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }

                                            if (layers.size > 1) {
                                                IconButton(
                                                    onClick = { onIntent(EditorIntent.DeleteLayer(layer.id)) },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = "Delete Layer",
                                                        tint = Color.Red.copy(alpha = 0.7f),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Active layer opacity adjuster
                                    if (isActive) {
                                        Spacer(Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text("Opacity", fontSize = 10.sp, color = DreamsPalette.MutedText)
                                            Slider(
                                                value = layer.opacity,
                                                onValueChange = { onIntent(EditorIntent.SetLayerOpacity(layer.id, it)) },
                                                valueRange = 0f..1f,
                                                colors = SliderDefaults.colors(
                                                    thumbColor = DreamsPalette.CosmicPink,
                                                    activeTrackColor = DreamsPalette.NebulaIndigo,
                                                    inactiveTrackColor = DreamsPalette.PanelBorder
                                                ),
                                                modifier = Modifier.height(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Add Layer Button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DreamsPalette.CosmicDark)
                            .border(
                                width = 1.dp,
                                color = DreamsPalette.NebulaIndigo.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(12.dp),
                                style = Stroke(
                                    width = 1.dp.value,
                                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                                )
                            )
                            .clickable { showAddLayerDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = DreamsPalette.NebulaIndigo, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Add layer",
                                color = DreamsPalette.NebulaIndigo,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // Add Layer Dialog
        if (showAddLayerDialog) {
            var newLayerName by remember { mutableStateOf("New Layer") }

            AlertDialog(
                onDismissRequest = { showAddLayerDialog = false },
                containerColor = DreamsPalette.CosmicDark,
                title = {
                    Text(
                        text = "Add New Layer",
                        style = DreamsTypography.Headline.copy(fontSize = 16.sp),
                        color = Color.White
                    )
                },
                text = {
                    OutlinedTextField(
                        value = newLayerName,
                        onValueChange = { newLayerName = it },
                        label = { Text("Layer Name", color = DreamsPalette.MutedText) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = DreamsPalette.NebulaIndigo,
                            unfocusedBorderColor = DreamsPalette.PanelBorder
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newLayerName.isNotBlank()) {
                                onIntent(EditorIntent.AddLayer(newLayerName))
                                showAddLayerDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DreamsPalette.NebulaIndigo)
                    ) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddLayerDialog = false }) {
                        Text("Cancel", color = DreamsPalette.MutedText)
                    }
                }
            )
        }
    }
}
