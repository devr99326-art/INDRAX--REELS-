package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.example.data.FeedReel
import com.example.data.IndraxCatalog
import com.example.data.UiState
import com.example.data.VaultItem
import com.example.ui.components.CosmicBackground
import com.example.ui.theme.AiViolet
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicCard
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.IndraGold
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.ShopCoral
import com.example.ui.theme.SilverMuted

@Composable
fun SearchScreen(
    feedState: UiState<List<FeedReel>>,
    vaultState: UiState<List<VaultItem>>,
    onAskAi: (String) -> Unit,
    onSearchWeb: (String) -> Unit,
    onOpenReels: () -> Unit,
    onOpenShop: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    var query by remember { mutableStateOf("") }

    val reels = (feedState as? UiState.Success)?.data.orEmpty()
    val vaultItems = (vaultState as? UiState.Success)?.data.orEmpty()

    val matchedReels = remember(query, reels) {
        if (query.isBlank()) reels.take(3)
        else reels.filter {
            it.caption.contains(query, ignoreCase = true) ||
                it.creatorHandle.contains(query, ignoreCase = true) ||
                it.hashtags.contains(query, ignoreCase = true)
        }
    }
    val matchedProducts = remember(query) {
        if (query.isBlank()) IndraxCatalog.shopProducts.take(3)
        else IndraxCatalog.shopProducts.filter {
            it.name.contains(query, ignoreCase = true) || it.subtitle.contains(query, ignoreCase = true)
        }
    }
    val matchedVault = remember(query, vaultItems) {
        if (query.isBlank()) emptyList()
        else vaultItems.filter {
            it.title.contains(query, ignoreCase = true) || it.content.contains(query, ignoreCase = true)
        }
    }

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth().padding(vertical = 8.dp),
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PearlWhite)
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search INDRAX Reels, Shop, Web & AI...", color = SilverMuted) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = IndraGold) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IndraGold,
                        unfocusedBorderColor = CosmicBorder,
                        focusedTextColor = PearlWhite,
                        unfocusedTextColor = PearlWhite,
                    ),
                    modifier = Modifier.weight(1f),
                )
            }

            LazyColumn(
                modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (query.isNotBlank()) {
                    item {
                        Surface(
                            color = CosmicCard,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, AiViolet.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onAskAi(query) },
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = IndraGold)
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text("Ask INDRAX AI about \"$query\"", style = MaterialTheme.typography.titleSmall, color = PearlWhite)
                                    Text("Get an instant Gemini AI answer", style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                                }
                            }
                        }
                    }
                    item {
                        Surface(
                            color = CosmicCard,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, CyberBlue.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    val encoded = java.net.URLEncoder.encode(query, "UTF-8")
                                    onSearchWeb("https://www.google.com/search?q=$encoded")
                                },
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Language, contentDescription = null, tint = CyberBlue)
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text("Search \"$query\" in INDRAX Browser", style = MaterialTheme.typography.titleSmall, color = PearlWhite)
                                    Text("Browse the open web safely", style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                                }
                            }
                        }
                    }
                }

                if (matchedReels.isNotEmpty()) {
                    item {
                        Text("REELS", style = MaterialTheme.typography.labelSmall, color = IndraGold)
                    }
                    items(matchedReels, key = { "sr_${it.id}" }) { reel ->
                        Surface(
                            color = CosmicCard,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onOpenReels),
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = AiViolet)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(reel.creatorHandle, style = MaterialTheme.typography.titleSmall, color = PearlWhite)
                                    Text(reel.caption, style = MaterialTheme.typography.bodySmall, color = SilverMuted, maxLines = 1)
                                }
                            }
                        }
                    }
                }

                if (matchedProducts.isNotEmpty()) {
                    item {
                        Text("INDRAX SHOP", style = MaterialTheme.typography.labelSmall, color = ShopCoral)
                    }
                    items(matchedProducts, key = { "sp_${it.id}" }) { product ->
                        Surface(
                            color = CosmicCard,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onOpenShop),
                        ) {
                            Row(
                                Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Rounded.ShoppingBag, contentDescription = null, tint = ShopCoral)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(product.name, style = MaterialTheme.typography.titleSmall, color = PearlWhite)
                                        Text(product.subtitle, style = MaterialTheme.typography.bodySmall, color = SilverMuted, maxLines = 1)
                                    }
                                }
                                Text("₹${product.priceInr}", style = MaterialTheme.typography.titleSmall, color = IndraGold)
                            }
                        }
                    }
                }

                if (matchedVault.isNotEmpty()) {
                    item {
                        Text("CLOUD VAULT", style = MaterialTheme.typography.labelSmall, color = CyberBlue)
                    }
                    items(matchedVault, key = { "sv_${it.id}" }) { item ->
                        Surface(color = CosmicCard, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text(item.title, style = MaterialTheme.typography.titleSmall, color = PearlWhite)
                                Text(item.content, style = MaterialTheme.typography.bodySmall, color = SilverMuted, maxLines = 2)
                            }
                        }
                    }
                }
            }
        }
    }
}
