package com.ceo3.dreams.feature.home

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ceo3.dreams.core.model.Project
import com.ceo3.dreams.core.ui.theme.DreamsPalette
import com.ceo3.dreams.core.ui.theme.DreamsTypography
import com.ceo3.dreams.feature.editor.AppScreen
import com.ceo3.dreams.feature.editor.EditorIntent
import com.ceo3.dreams.feature.editor.EditorState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: EditorState,
    onIntent: (EditorIntent) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showCreateDialog by remember { mutableStateOf(false) }
    
    // Left menu selection state
    var selectedMenu by remember { mutableStateOf("Home") }

    val filteredProjects = state.projectsList.filter {
        it.name.contains(searchQuery, ignoreCase = true)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DreamsPalette.DeepSpace)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            
            // 1. Sidebar Navigation (Left Panel)
            Card(
                colors = CardDefaults.cardColors(containerColor = DreamsPalette.CosmicDark),
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier
                    .fillMaxHeight()
                    .width(180.dp)
                    .border(1.dp, DreamsPalette.PanelBorder, RoundedCornerShape(0.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 24.dp, horizontal = 12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                        // Brand Logo
                        Text(
                            text = "FrameDrop",
                            style = DreamsTypography.Headline.copy(
                                fontSize = 22.sp,
                                color = DreamsPalette.NebulaIndigo,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )

                        Spacer(Modifier.height(12.dp))

                        // Navigation Items
                        val menuItems = listOf("Home", "Projects", "Preview", "Settings")
                        menuItems.forEach { menuItem ->
                            val isSelected = selectedMenu == menuItem
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) DreamsPalette.NebulaIndigo.copy(alpha = 0.15f) else Color.Transparent)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) DreamsPalette.NebulaIndigo.copy(alpha = 0.5f) else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedMenu = menuItem }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = menuItem,
                                    color = if (isSelected) Color.White else DreamsPalette.MutedText,
                                    style = DreamsTypography.Body.copy(
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        fontSize = 14.sp
                                    )
                                )
                            }
                        }
                    }

                    // System Info / Branding Footer
                    Text(
                        text = "v1.2.0 · KMP",
                        style = DreamsTypography.Caption,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }

            // 2. Main Content Area
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 32.dp, vertical = 24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                // Header Row (Search & User Profile)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Search bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search projects...", color = DreamsPalette.MutedText) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = DreamsPalette.MutedText) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = DreamsPalette.NebulaIndigo,
                            unfocusedBorderColor = DreamsPalette.PanelBorder,
                            focusedContainerColor = DreamsPalette.CosmicDark,
                            unfocusedContainerColor = DreamsPalette.CosmicDark
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .width(280.dp)
                            .height(50.dp),
                        singleLine = true
                    )

                    // Profile Icon
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(DreamsPalette.NebulaIndigo)
                            .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "CK",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                // Recent Projects Section
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "RECENT",
                        style = DreamsTypography.Subtitle.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = DreamsPalette.MutedText
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Predefined/User projects list
                        filteredProjects.forEach { proj ->
                            ProjectCard(
                                project = proj,
                                onClick = { onIntent(EditorIntent.SelectProject(proj.id)) },
                                onDelete = { onIntent(EditorIntent.DeleteProject(proj.id)) }
                            )
                        }

                        // "New" Project card
                        Box(
                            modifier = Modifier
                                .width(220.dp)
                                .height(150.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(DreamsPalette.CosmicDark.copy(alpha = 0.4f))
                                .border(
                                    width = 1.dp,
                                    brush = Brush.linearGradient(
                                        listOf(DreamsPalette.NebulaIndigo, DreamsPalette.CosmicPink)
                                    ),
                                    shape = RoundedCornerShape(20.dp),
                                    style = Stroke(
                                        width = 1.dp.value,
                                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                                    )
                                )
                                .clickable { showCreateDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "New",
                                    color = DreamsPalette.NebulaIndigo,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Templates Section
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "TEMPLATES",
                        style = DreamsTypography.Subtitle.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = DreamsPalette.MutedText
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        TemplateCard(
                            title = "Character",
                            subtitle = "Template",
                            emoji = "🎭",
                            bgColor = Color(0xFFFDF2F8), // Pink tint
                            textColor = Color(0xFFBE185D),
                            onClick = { onIntent(EditorIntent.LoadTemplate("character", "New Character")) }
                        )

                        TemplateCard(
                            title = "Sticker",
                            subtitle = "Template",
                            emoji = "💬",
                            bgColor = Color(0xFFF0F9FF), // Blue tint
                            textColor = Color(0xFF0369A1),
                            onClick = { onIntent(EditorIntent.LoadTemplate("sticker", "New Sticker")) }
                        )

                        TemplateCard(
                            title = "Particle",
                            subtitle = "Template",
                            emoji = "✨",
                            bgColor = Color(0xFFFEFCE8), // Yellow tint
                            textColor = Color(0xFFA16207),
                            onClick = { onIntent(EditorIntent.LoadTemplate("particle", "New Particle")) }
                        )

                        TemplateCard(
                            title = "Title card",
                            subtitle = "Template",
                            emoji = "🔤",
                            bgColor = Color(0xFFFFF7ED), // Peach tint
                            textColor = Color(0xFFC2410C),
                            onClick = { onIntent(EditorIntent.LoadTemplate("title_card", "New Title Card")) }
                        )
                    }
                }
            }
        }

        // 3. New Project Customizer Dialog
        if (showCreateDialog) {
            var newProjName by remember { mutableStateOf("Untitled Animation") }
            var selectedResolution by remember { mutableStateOf("1920 x 1080") }
            var selectedFps by remember { mutableStateOf(24) }

            AlertDialog(
                onDismissRequest = { showCreateDialog = false },
                containerColor = DreamsPalette.CosmicDark,
                title = {
                    Text(
                        text = "Create New Project",
                        style = DreamsTypography.Headline.copy(fontSize = 18.sp),
                        color = Color.White
                    )
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = newProjName,
                            onValueChange = { newProjName = it },
                            label = { Text("Project Name", color = DreamsPalette.MutedText) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = DreamsPalette.NebulaIndigo,
                                unfocusedBorderColor = DreamsPalette.PanelBorder
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Resolution Selector
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Resolution",
                                style = DreamsTypography.Subtitle.copy(fontSize = 12.sp)
                            )
                            val resOptions = listOf("1920 x 1080", "1080 x 1080", "720 x 1280")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                resOptions.forEach { opt ->
                                    val isSelected = selectedResolution == opt
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isSelected) DreamsPalette.NebulaIndigo else DreamsPalette.PanelBorder)
                                            .clickable { selectedResolution = opt }
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = opt,
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // FPS Selector
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Frame Rate",
                                style = DreamsTypography.Subtitle.copy(fontSize = 12.sp)
                            )
                            val fpsOptions = listOf(12, 24, 30)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                fpsOptions.forEach { opt ->
                                    val isSelected = selectedFps == opt
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isSelected) DreamsPalette.NebulaIndigo else DreamsPalette.PanelBorder)
                                            .clickable { selectedFps = opt }
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$opt fps",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val parts = selectedResolution.split(" x ")
                            val w = parts.getOrNull(0)?.toIntOrNull() ?: 1920
                            val h = parts.getOrNull(1)?.toIntOrNull() ?: 1080
                            onIntent(
                                EditorIntent.CreateNewProject(
                                    name = newProjName,
                                    width = w,
                                    height = h,
                                    fps = selectedFps
                                )
                            )
                            showCreateDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DreamsPalette.NebulaIndigo)
                    ) {
                        Text("Create")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCreateDialog = false }) {
                        Text("Cancel", color = DreamsPalette.MutedText)
                    }
                }
            )
        }
    }
}

@Composable
fun ProjectCard(
    project: Project,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    // Select thumbnail emoji
    val emoji = when (project.id) {
        "fox_run" -> "🦊"
        "wave_loop" -> "🌊"
        "leaf_sway" -> "🌿"
        else -> "🎨"
    }

    val frameCount = project.mainAnimationTrack().frames.size
    val fps = project.fps

    // Premium styling matching mockup
    val cardBg = when (project.id) {
        "fox_run" -> Color(0xFFFFF7ED) // Orange tint
        "wave_loop" -> Color(0xFFF0F9FF) // Blue tint
        "leaf_sway" -> Color(0xFFF0FDF4) // Green tint
        else -> DreamsPalette.CosmicDark
    }

    val titleColor = when (project.id) {
        "fox_run", "wave_loop", "leaf_sway" -> Color(0xFF1E293B) // Dark text for light cards
        else -> Color.White
    }

    val subtitleColor = when (project.id) {
        "fox_run", "wave_loop", "leaf_sway" -> Color(0xFF64748B)
        else -> DreamsPalette.MutedText
    }

    Box(
        modifier = Modifier
            .width(220.dp)
            .height(150.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(cardBg)
            .border(1.dp, DreamsPalette.PanelBorder, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        // Thumbnail emoji in center
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 50.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 42.sp)
        }

        // Details Panel at the bottom
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color.White)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = project.name,
                        color = Color(0xFF1E293B),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "$frameCount frames · ${fps}fps",
                        color = Color(0xFF64748B),
                        fontSize = 10.sp
                    )
                }

                // Delete button for custom projects
                if (project.id != "fox_run" && project.id != "wave_loop" && project.id != "leaf_sway") {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete project",
                            tint = Color.Red.copy(alpha = 0.7f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TemplateCard(
    title: String,
    subtitle: String,
    emoji: String,
    bgColor: Color,
    textColor: Color,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = bgColor),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .width(220.dp)
            .height(150.dp)
            .border(1.dp, DreamsPalette.PanelBorder.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 50.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 42.sp)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Color.White)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Column {
                    Text(
                        text = title,
                        color = Color(0xFF1E293B),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = subtitle,
                        color = Color(0xFF64748B),
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}
