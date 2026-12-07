package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AiChatMessage
import com.example.data.UiState
import com.example.ui.AiStreamState
import com.example.ui.components.CosmicBackground
import com.example.ui.theme.AiViolet
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicCard
import com.example.ui.theme.CosmicElevated
import com.example.ui.theme.CosmicNavy
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.IndraGold
import com.example.ui.theme.IndraOnGold
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.SilverMuted

@Composable
fun AiStudioScreen(
    messagesState: UiState<List<AiChatMessage>>,
    streamState: AiStreamState,
    initialPrompt: String = "",
    onSendPrompt: (prompt: String, mode: String) -> Unit,
    onClearError: () -> Unit,
    onClearChat: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var selectedMode by remember { mutableStateOf("Chat") }
    var promptInput by remember(initialPrompt) { mutableStateOf(initialPrompt) }
    val listState = rememberLazyListState()

    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    val isBusy = streamState is AiStreamState.Loading || streamState is AiStreamState.Streaming

    LaunchedEffect(messages.size, streamState) {
        if (messages.isNotEmpty() || streamState is AiStreamState.Streaming) {
            listState.animateScrollToItem((messages.size).coerceAtLeast(0))
        }
    }

    val starterPrompts = listOf(
        "Write a 30s Reel script about Made in India tech",
        "Suggest top creator studio gear under ₹5000",
        "Explain AI & Cloud in simple Hindi + English",
        "Give me 5 viral hooks for my next IndraX Reel",
    )

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top Bar
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .background(CosmicNavy.copy(alpha = 0.85f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PearlWhite)
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(AiViolet.copy(alpha = 0.22f)),
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = IndraGold, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("INDRAX AI", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = PearlWhite)
                            Text("Smarter Together • Powered by Gemini", style = MaterialTheme.typography.bodySmall, color = IndraGold)
                        }
                    }
                    if (messages.isNotEmpty()) {
                        IconButton(onClick = onClearChat) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear chat", tint = SilverMuted)
                        }
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 6.dp),
                ) {
                    items(listOf("Chat", "Reel Script", "Shop Guide", "Tech")) { mode ->
                        FilterChip(
                            selected = selectedMode == mode,
                            onClick = { selectedMode = mode },
                            label = { Text(mode) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = IndraGold,
                                selectedLabelColor = IndraOnGold,
                                containerColor = CosmicCard,
                                labelColor = SilverMuted,
                            ),
                        )
                    }
                }
            }

            // Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 720.dp)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (messages.isEmpty() && streamState is AiStreamState.Idle) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                color = CosmicCard,
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, AiViolet.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(Modifier.padding(16.dp)) {
                                    Text("Namaste! I'm INDRAX AI.", style = MaterialTheme.typography.titleMedium, color = IndraGold)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Ask me to draft viral Reel scripts, recommend IndraX Shop gear, summarize ideas, or help with tech in English or Hinglish.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PearlWhite,
                                    )
                                }
                            }
                            Text("TRY ASKING:", style = MaterialTheme.typography.labelSmall, color = SilverMuted)
                            starterPrompts.forEach { suggestion ->
                                Surface(
                                    color = CosmicElevated.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, CosmicBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            onClearError()
                                            onSendPrompt(suggestion, selectedMode)
                                        },
                                ) {
                                    Text(
                                        text = suggestion,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PearlWhite,
                                        modifier = Modifier.padding(14.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                items(messages, key = { it.id }) { msg ->
                    val isUser = msg.role == "user"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
                    ) {
                        Surface(
                            color = if (isUser) IndraGold else CosmicCard,
                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = if (isUser) 18.dp else 4.dp,
                                bottomEnd = if (isUser) 4.dp else 18.dp,
                            ),
                            border = if (isUser) null else BorderStroke(1.dp, CosmicBorder),
                            modifier = Modifier.widthIn(max = 320.dp),
                        ) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isUser) IndraOnGold else PearlWhite,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            )
                        }
                    }
                }

                when (streamState) {
                    is AiStreamState.Loading -> {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                CircularProgressIndicator(color = IndraGold, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                Text("IndraX AI is thinking...", style = MaterialTheme.typography.bodySmall, color = IndraGold)
                            }
                        }
                    }
                    is AiStreamState.Streaming -> {
                        item {
                            Surface(
                                color = CosmicCard,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, AiViolet.copy(alpha = 0.5f)),
                                modifier = Modifier.widthIn(max = 320.dp),
                            ) {
                                Text(
                                    text = streamState.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PearlWhite,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }
                    is AiStreamState.Error -> {
                        item {
                            Surface(
                                color = HeartCrimson.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, HeartCrimson.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = streamState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PearlWhite,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }
                    }
                    AiStreamState.Idle -> Unit
                }
            }

            // Input Bar
            Row(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .background(CosmicNavy)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = promptInput,
                    onValueChange = { promptInput = it },
                    placeholder = { Text("Ask IndraX AI anything...", color = SilverMuted) },
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IndraGold,
                        unfocusedBorderColor = CosmicBorder,
                        focusedTextColor = PearlWhite,
                        unfocusedTextColor = PearlWhite,
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f).testTag("ai_prompt_input"),
                )
                IconButton(
                    onClick = {
                        if (promptInput.isNotBlank() && !isBusy) {
                            onClearError()
                            val toSend = promptInput
                            promptInput = ""
                            onSendPrompt(toSend, selectedMode)
                        }
                    },
                    enabled = promptInput.isNotBlank() && !isBusy,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(if (promptInput.isNotBlank() && !isBusy) IndraGold else CosmicCard)
                        .testTag("ai_send_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Send,
                        contentDescription = "Send prompt",
                        tint = if (promptInput.isNotBlank() && !isBusy) CosmicVoid else SilverMuted,
                    )
                }
            }
        }
    }
}
