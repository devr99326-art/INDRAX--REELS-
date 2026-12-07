package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UiState
import com.example.data.VaultItem
import com.example.ui.components.CosmicBackground
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicCard
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.IndraGold
import com.example.ui.theme.IndraOnGold
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.SilverMuted

@Composable
fun CloudVaultScreen(
    vaultState: UiState<List<VaultItem>>,
    onAddItem: (title: String, category: String, content: String, onDone: () -> Unit) -> Unit,
    onTogglePin: (VaultItem) -> Unit,
    onDeleteItem: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var selectedCategory by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }

    CosmicBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PearlWhite)
                        }
                        Column {
                            Text("INDRAX Cloud", style = MaterialTheme.typography.titleLarge, color = PearlWhite)
                            Text("Store Smarter • Synced Creator Vault", style = MaterialTheme.typography.bodySmall, color = CyberCyan)
                        }
                    }

                    val itemCount = (vaultState as? UiState.Success)?.data?.size ?: 0
                    Surface(
                        color = CosmicCard,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = CyberCyan)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Cloud Sync Active", style = MaterialTheme.typography.titleSmall, color = PearlWhite)
                                }
                                Text("$itemCount items synced", style = MaterialTheme.typography.labelSmall, color = IndraGold)
                            }
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { (itemCount.coerceAtMost(20) / 20f).coerceAtLeast(0.08f) },
                                color = CyberCyan,
                                trackColor = CosmicSurface,
                                modifier = Modifier.fillMaxWidth().height(6.dp),
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("All", "Notes", "Scripts", "Links", "Media")) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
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

                when (vaultState) {
                    is UiState.Loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = IndraGold)
                        }
                    }
                    is UiState.Error -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(vaultState.message, color = HeartCrimson)
                        }
                    }
                    is UiState.Success -> {
                        val filtered = remember(vaultState.data, selectedCategory) {
                            if (selectedCategory == "All") vaultState.data
                            else vaultState.data.filter { it.category == selectedCategory }
                        }
                        if (filtered.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("Tap + to store a note, script, or link in IndraX Cloud.", color = SilverMuted)
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                                contentPadding = PaddingValues(top = 12.dp, bottom = 88.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                items(filtered, key = { it.id }) { item ->
                                    Surface(
                                        color = CosmicCard,
                                        shape = RoundedCornerShape(18.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            if (item.pinned) IndraGold.copy(alpha = 0.5f) else CosmicBorder,
                                        ),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Column(Modifier.padding(14.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = PearlWhite)
                                                    Text("${item.category} • ${item.sizeLabel}", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                                                }
                                                Row {
                                                    IconButton(onClick = { onTogglePin(item) }) {
                                                        Icon(
                                                            imageVector = if (item.pinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                                                            contentDescription = "Pin",
                                                            tint = if (item.pinned) IndraGold else SilverMuted,
                                                        )
                                                    }
                                                    IconButton(onClick = { onDeleteItem(item.id) }) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.DeleteOutline,
                                                            contentDescription = "Delete",
                                                            tint = SilverMuted,
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(Modifier.height(6.dp))
                                            Text(item.content, style = MaterialTheme.typography.bodySmall, color = PearlWhite.copy(alpha = 0.9f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = IndraGold,
                contentColor = IndraOnGold,
                modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add to Cloud Vault")
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Notes") }
        var content by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = CosmicSurface,
            title = { Text("Save to INDRAX Cloud", color = PearlWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 100) title = it },
                        label = { Text("Title") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IndraGold,
                            unfocusedBorderColor = CosmicBorder,
                            focusedTextColor = PearlWhite,
                            unfocusedTextColor = PearlWhite,
                        ),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Notes", "Scripts", "Links").forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat) },
                            )
                        }
                    }
                    OutlinedTextField(
                        value = content,
                        onValueChange = { if (it.length <= 2000) content = it },
                        label = { Text("Content or URL") },
                        minLines = 3,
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
                        if (title.isNotBlank() && content.isNotBlank()) {
                            onAddItem(title, category, content) { showAddDialog = false }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IndraGold, contentColor = IndraOnGold),
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = SilverMuted)
                }
            },
        )
    }
}
