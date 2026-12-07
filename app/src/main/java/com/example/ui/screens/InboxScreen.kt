package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.InboxItem
import com.example.data.UiState
import com.example.ui.components.CosmicBackground
import com.example.ui.theme.AiViolet
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicCard
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.IndraGold
import com.example.ui.theme.IndraOnGold
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.ShopCoral
import com.example.ui.theme.SilverMuted

@Composable
fun InboxScreen(
    inboxState: UiState<List<InboxItem>>,
    onMarkRead: (InboxItem) -> Unit,
    onAddNote: (title: String, note: String, onDone: () -> Unit) -> Unit,
) {
    var selectedFilter by remember { mutableStateOf("All") }
    var showComposer by remember { mutableStateOf(false) }

    CosmicBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "INDRAX Inbox",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PearlWhite,
                    )
                    Text(
                        text = "Creator alerts, orders & activity",
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverMuted,
                    )
                    Spacer(Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("All", "System", "Creator", "Order").forEach { cat ->
                            FilterChip(
                                selected = selectedFilter == cat,
                                onClick = { selectedFilter = cat },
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
                }

                when (inboxState) {
                    is UiState.Loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = IndraGold)
                        }
                    }
                    is UiState.Error -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(inboxState.message, color = HeartCrimson)
                        }
                    }
                    is UiState.Success -> {
                        val filtered = remember(inboxState.data, selectedFilter) {
                            if (selectedFilter == "All") inboxState.data
                            else inboxState.data.filter { it.category == selectedFilter }
                        }
                        if (filtered.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Rounded.MailOutline, contentDescription = null, tint = IndraGold, modifier = Modifier.size(44.dp))
                                    Spacer(Modifier.height(8.dp))
                                    Text("Your Inbox is all caught up!", color = PearlWhite, style = MaterialTheme.typography.titleSmall)
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth(),
                                contentPadding = PaddingValues(top = 12.dp, bottom = 88.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                items(filtered, key = { it.id }) { item ->
                                    val accent = when (item.category) {
                                        "Order" -> ShopCoral
                                        "AI" -> AiViolet
                                        "Creator" -> CyberBlue
                                        else -> IndraGold
                                    }
                                    val icon = when (item.category) {
                                        "Order" -> Icons.Rounded.ShoppingBag
                                        "AI" -> Icons.Rounded.AutoAwesome
                                        else -> Icons.Rounded.NotificationsActive
                                    }
                                    Surface(
                                        color = if (item.read) CosmicCard.copy(alpha = 0.7f) else CosmicCard,
                                        shape = RoundedCornerShape(18.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            if (!item.read) IndraGold.copy(alpha = 0.45f) else CosmicBorder,
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable { onMarkRead(item) },
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                                    .background(accent.copy(alpha = 0.16f)),
                                            ) {
                                                Icon(icon, contentDescription = item.category, tint = accent)
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Text(
                                                        text = item.senderName,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = PearlWhite,
                                                    )
                                                    if (!item.read) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(9.dp)
                                                                .clip(CircleShape)
                                                                .background(IndraGold)
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = item.senderHandle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = accent,
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    text = item.preview,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = PearlWhite.copy(alpha = 0.9f),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            FloatingActionButton(
                onClick = { showComposer = true },
                containerColor = IndraGold,
                contentColor = IndraOnGold,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(18.dp),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add creator reminder")
            }
        }
    }

    if (showComposer) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showComposer = false },
            containerColor = CosmicSurface,
            title = { Text("New Creator Reminder", color = PearlWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 60) title = it },
                        label = { Text("Label") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IndraGold,
                            unfocusedBorderColor = CosmicBorder,
                            focusedTextColor = PearlWhite,
                            unfocusedTextColor = PearlWhite,
                        ),
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { if (it.length <= 300) body = it },
                        label = { Text("Message") },
                        minLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IndraGold,
                            unfocusedBorderColor = CosmicBorder,
                            focusedTextColor = PearlWhite,
                            unfocusedTextColor = PearlWhite,
                        ),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (body.isNotBlank()) {
                            onAddNote(title, body) { showComposer = false }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IndraGold, contentColor = IndraOnGold),
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showComposer = false }) {
                    Text("Cancel", color = SilverMuted)
                }
            },
        )
    }
}
