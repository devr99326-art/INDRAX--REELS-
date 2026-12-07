package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.IndraxCatalog
import com.example.ui.components.CosmicBackground
import com.example.ui.components.parseColorSafe
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicCard
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.IndraGold
import com.example.ui.theme.IndraOnGold
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.SilverMuted

@Composable
fun CreateReelScreen(
    aiCaptionLoading: Boolean,
    onGenerateAiCaption: (topic: String, category: String, onResult: (String, String) -> Unit) -> Unit,
    onPublish: (
        caption: String,
        hashtags: String,
        soundTitle: String,
        category: String,
        accentHex: String,
        mediaUri: String,
    ) -> Unit,
    onBack: () -> Unit,
) {
    var caption by remember { mutableStateOf("") }
    var hashtags by remember { mutableStateOf("#INDRAX #MadeInIndia") }
    var soundTitle by remember { mutableStateOf("Original Sound") }
    var category by remember { mutableStateOf("For You") }
    var selectedPaletteIndex by remember { mutableStateOf(0) }
    var pickedMediaUri by remember { mutableStateOf("") }
    var aiTopicPrompt by remember { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedMediaUri = uri.toString()
        }
    }

    val palette = IndraxCatalog.accentPalettes[selectedPaletteIndex]

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "Create Reel",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PearlWhite,
                        )
                        Text(
                            text = "Share your story with the IndraX Family",
                            style = MaterialTheme.typography.bodySmall,
                            color = SilverMuted,
                        )
                    }
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PearlWhite)
                    }
                }

                // Visual Preview / Photo Picker Card (zero-permission Photo Picker)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, CosmicBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("pick_reel_media"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        parseColorSafe(palette.second),
                                        parseColorSafe(palette.first).copy(alpha = 0.7f),
                                        CosmicVoid,
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (pickedMediaUri.isNotBlank()) {
                            AsyncImage(
                                model = pickedMediaUri,
                                contentDescription = "Selected Reel Cover",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Surface(
                                color = CosmicVoid.copy(alpha = 0.75f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
                            ) {
                                Text(
                                    text = "Tap to change photo",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IndraGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = "Pick photo",
                                    tint = IndraGold,
                                    modifier = Modifier.size(38.dp),
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Pick Cover Photo (Optional)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PearlWhite,
                                )
                                Text(
                                    text = "Or use Cosmic Studio Backdrop below",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SilverMuted,
                                )
                            }
                        }
                    }
                }

                // Backdrop color swatches
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Backdrop:", style = MaterialTheme.typography.labelMedium, color = SilverMuted)
                    IndraxCatalog.accentPalettes.forEachIndexed { index, pair ->
                        val color = parseColorSafe(pair.first)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (index == selectedPaletteIndex) 2.5.dp else 1.dp,
                                    color = if (index == selectedPaletteIndex) PearlWhite else Color.Transparent,
                                    shape = CircleShape,
                                )
                                .clickable { selectedPaletteIndex = index },
                        ) {
                            if (index == selectedPaletteIndex) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = CosmicVoid,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }

                // IndraX AI Magic Caption Assistant
                Surface(
                    color = CosmicCard,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, IndraGold.copy(alpha = 0.35f)),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = IndraGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "IndraX AI Caption Studio",
                                style = MaterialTheme.typography.titleSmall,
                                color = PearlWhite,
                            )
                        }
                        OutlinedTextField(
                            value = aiTopicPrompt,
                            onValueChange = { aiTopicPrompt = it },
                            placeholder = { Text("Describe your reel idea (e.g., Sunset coding in Bengaluru)", color = SilverMuted) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = IndraGold,
                                unfocusedBorderColor = CosmicBorder,
                                focusedTextColor = PearlWhite,
                                unfocusedTextColor = PearlWhite,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedButton(
                            onClick = {
                                onGenerateAiCaption(aiTopicPrompt.ifBlank { caption }, category) { genCap, genTags ->
                                    caption = genCap
                                    hashtags = genTags
                                }
                            },
                            enabled = !aiCaptionLoading,
                            border = BorderStroke(1.dp, IndraGold),
                            modifier = Modifier.fillMaxWidth().testTag("ai_generate_caption_button"),
                        ) {
                            if (aiCaptionLoading) {
                                CircularProgressIndicator(color = IndraGold, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Writing with Gemini AI...", color = IndraGold)
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = IndraGold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Generate Caption & Hashtags", color = IndraGold)
                            }
                        }
                    }
                }

                // Caption, Hashtags, Sound
                OutlinedTextField(
                    value = caption,
                    onValueChange = { if (it.length <= 300) caption = it },
                    label = { Text("Caption") },
                    minLines = 2,
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IndraGold,
                        unfocusedBorderColor = CosmicBorder,
                        focusedLabelColor = IndraGold,
                        unfocusedLabelColor = SilverMuted,
                        focusedTextColor = PearlWhite,
                        unfocusedTextColor = PearlWhite,
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("create_reel_caption_input"),
                )

                OutlinedTextField(
                    value = hashtags,
                    onValueChange = { if (it.length <= 150) hashtags = it },
                    label = { Text("Hashtags") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IndraGold,
                        unfocusedBorderColor = CosmicBorder,
                        focusedLabelColor = IndraGold,
                        unfocusedLabelColor = SilverMuted,
                        focusedTextColor = PearlWhite,
                        unfocusedTextColor = PearlWhite,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = soundTitle,
                    onValueChange = { if (it.length <= 80) soundTitle = it },
                    label = { Text("Audio Track") },
                    leadingIcon = { Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = IndraGold) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IndraGold,
                        unfocusedBorderColor = CosmicBorder,
                        focusedLabelColor = IndraGold,
                        unfocusedLabelColor = SilverMuted,
                        focusedTextColor = PearlWhite,
                        unfocusedTextColor = PearlWhite,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                // Category Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("For You", "Trending", "Tech", "Creative").forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = IndraGold,
                                selectedLabelColor = IndraOnGold,
                                containerColor = CosmicCard,
                                labelColor = SilverMuted,
                            ),
                        )
                    }
                }

                Button(
                    onClick = {
                        onPublish(
                            caption,
                            hashtags,
                            soundTitle,
                            category,
                            palette.first,
                            pickedMediaUri,
                        )
                    },
                    enabled = caption.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = IndraGold,
                        contentColor = IndraOnGold,
                    ),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("publish_reel_button"),
                ) {
                    Icon(Icons.Rounded.Publish, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Publish to INDRAX", fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
