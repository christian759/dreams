package com.ceo3.dreams.feature.export

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ceo3.dreams.core.ui.theme.DreamsPalette
import com.ceo3.dreams.core.ui.theme.DreamsTypography
import com.ceo3.dreams.feature.editor.AppScreen
import com.ceo3.dreams.feature.editor.EditorIntent
import com.ceo3.dreams.feature.editor.EditorState

@Composable
fun ExportScreen(
    state: EditorState,
    onIntent: (EditorIntent) -> Unit
) {
    val project = state.project
    val frameCount = project.mainAnimationTrack().frames.size
    val emoji = when (project.id) {
        "fox_run" -> "🦊"
        "wave_loop" -> "🌊"
        "leaf_sway" -> "🌿"
        else -> "🎨"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DreamsPalette.DeepSpace)
            .padding(24.dp)
    ) {
        // Back Button
        IconButton(
            onClick = {
                onIntent(EditorIntent.ResetExport)
                onIntent(EditorIntent.NavigateTo(AppScreen.EDITOR))
            },
            modifier = Modifier
                .align(Alignment.TopStart)
                .background(DreamsPalette.CosmicDark, RoundedCornerShape(12.dp))
                .border(1.dp, DreamsPalette.PanelBorder, RoundedCornerShape(12.dp))
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
        }

        if (state.isExporting) {
            // EXPORTING PROGRESS SCREEN
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Exporting animation...",
                    style = DreamsTypography.Headline.copy(fontSize = 20.sp)
                )
                
                CircularProgressIndicator(
                    progress = state.exportProgress,
                    color = DreamsPalette.NebulaIndigo,
                    trackColor = DreamsPalette.PanelBorder,
                    modifier = Modifier.size(72.dp)
                )
                
                Text(
                    text = "${(state.exportProgress * 100).toInt()}%",
                    style = DreamsTypography.Body.copy(fontWeight = FontWeight.Bold, color = DreamsPalette.AuroraCyan)
                )
            }
        } else if (state.exportSuccess) {
            // SUCCESS SCREEN
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Success",
                    tint = DreamsPalette.AuroraCyan,
                    modifier = Modifier.size(80.dp)
                )
                
                Text(
                    text = "Export Complete!",
                    style = DreamsTypography.Headline.copy(fontSize = 22.sp)
                )
                
                Text(
                    text = "Saved successfully to your camera roll.",
                    style = DreamsTypography.Caption,
                    color = DreamsPalette.MutedText
                )

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        onIntent(EditorIntent.ResetExport)
                        onIntent(EditorIntent.NavigateTo(AppScreen.EDITOR))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DreamsPalette.NebulaIndigo),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 32.dp, vertical = 14.dp)
                ) {
                    Text("Done", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            // MAIN EXPORT SETTINGS CONFIGURATION
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 64.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Text(
                    text = "Export animation",
                    style = DreamsTypography.Headline.copy(fontSize = 24.sp),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Left Column: Project Thumbnail Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DreamsPalette.CosmicDark),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .width(200.dp)
                            .fillMaxHeight()
                            .border(1.dp, DreamsPalette.PanelBorder, RoundedCornerShape(20.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            // Inner white card containing the emoji thumbnail
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White)
                                    .border(1.dp, DreamsPalette.PanelBorder.copy(alpha = 0.2f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(emoji, fontSize = 48.sp)
                            }

                            Spacer(Modifier.height(18.dp))

                            Text(
                                text = project.name,
                                style = DreamsTypography.Headline.copy(fontSize = 16.sp),
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(4.dp))

                            Text(
                                text = "$frameCount frames",
                                style = DreamsTypography.Caption,
                                color = DreamsPalette.MutedText
                            )
                        }
                    }

                    // Right Column: Export Details & Settings
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            // 1. Format Select Tabs (GIF, MP4, WebP, PNG seq)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(DreamsPalette.CosmicDark)
                                    .border(1.dp, DreamsPalette.PanelBorder, RoundedCornerShape(14.dp)),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val formats = listOf("GIF", "MP4", "WebP", "PNG seq")
                                formats.forEach { fmt ->
                                    val isSelected = state.exportFormat == fmt
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSelected) DreamsPalette.NebulaIndigo else Color.Transparent)
                                            .clickable { onIntent(EditorIntent.SetExportFormat(fmt)) }
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = fmt,
                                            color = Color.White,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }

                            // 2. Settings Rows
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(DreamsPalette.CosmicDark)
                                    .border(1.dp, DreamsPalette.PanelBorder, RoundedCornerShape(16.dp))
                            ) {
                                // Row 1: Resolution
                                ExportSettingRow(
                                    label = "Resolution",
                                    value = state.exportResolution,
                                    onClick = {
                                        val nextRes = when (state.exportResolution) {
                                            "1080 x 1080" -> "1920 x 1080"
                                            "1920 x 1080" -> "720 x 1280"
                                            else -> "1080 x 1080"
                                        }
                                        onIntent(EditorIntent.SetExportResolution(nextRes))
                                    }
                                )

                                Divider(color = DreamsPalette.PanelBorder)

                                // Row 2: Frame rate
                                ExportSettingRow(
                                    label = "Frame rate",
                                    value = "${state.exportFps} fps",
                                    onClick = {
                                        val nextFps = when (state.exportFps) {
                                            12 -> 24
                                            24 -> 30
                                            30 -> 60
                                            else -> 12
                                        }
                                        onIntent(EditorIntent.SetExportFps(nextFps))
                                    }
                                )

                                Divider(color = DreamsPalette.PanelBorder)

                                // Row 3: Loop
                                ExportSettingRow(
                                    label = "Loop",
                                    value = if (state.exportLoop) "On" else "Off",
                                    onClick = { onIntent(EditorIntent.SetExportLoop(!state.exportLoop)) }
                                )

                                Divider(color = DreamsPalette.PanelBorder)

                                // Row 4: Quality
                                ExportSettingRow(
                                    label = "Quality",
                                    value = state.exportQuality,
                                    onClick = {
                                        val nextQual = when (state.exportQuality) {
                                            "High" -> "Medium"
                                            "Medium" -> "Low"
                                            else -> "High"
                                        }
                                        onIntent(EditorIntent.SetExportQuality(nextQual))
                                    }
                                )
                            }
                        }

                        // Export Button
                        Button(
                            onClick = { onIntent(EditorIntent.StartExport) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFF97316) // Orange/coral CTA color
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        ) {
                            Text(
                                text = "Export to camera roll",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExportSettingRow(
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = DreamsPalette.WhiteText,
            fontSize = 14.sp
        )
        Text(
            text = value,
            color = DreamsPalette.NebulaIndigo,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
