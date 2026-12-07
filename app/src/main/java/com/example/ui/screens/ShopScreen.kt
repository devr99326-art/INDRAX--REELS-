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
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.IndraxCatalog
import com.example.data.ShopOrder
import com.example.data.ShopProduct
import com.example.data.UiState
import com.example.ui.CartEntry
import com.example.ui.components.CosmicBackground
import com.example.ui.components.parseColorSafe
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicCard
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndraGold
import com.example.ui.theme.IndraOnGold
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.SilverMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopScreen(
    cartItems: List<CartEntry>,
    ordersState: UiState<List<ShopOrder>>,
    onAddToCart: (ShopProduct) -> Unit,
    onRemoveFromCart: (String) -> Unit,
    onCheckout: (onDone: () -> Unit) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var selectedCategory by remember { mutableStateOf("All") }
    var showOrders by remember { mutableStateOf(false) }
    var showCartSheet by remember { mutableStateOf(false) }

    val totalCartCount = cartItems.sumOf { it.quantity }
    val totalCartInr = cartItems.sumOf { it.product.priceInr * it.quantity }

    CosmicBackground {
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PearlWhite)
                        }
                        Column {
                            Text("INDRAX Shop", style = MaterialTheme.typography.titleLarge, color = PearlWhite)
                            Text("Buy Better • Tech & Creator Gear", style = MaterialTheme.typography.bodySmall, color = IndraGold)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilterChip(
                            selected = showOrders,
                            onClick = { showOrders = !showOrders },
                            label = { Text(if (showOrders) "Catalog" else "Orders") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = IndraGold,
                                selectedLabelColor = IndraOnGold,
                                containerColor = CosmicCard,
                                labelColor = PearlWhite,
                            ),
                        )
                        Spacer(Modifier.width(8.dp))
                        IconButton(
                            onClick = { showCartSheet = true },
                            modifier = Modifier.testTag("shop_cart_button"),
                        ) {
                            BadgedBox(
                                badge = {
                                    if (totalCartCount > 0) {
                                        Badge(containerColor = IndraGold, contentColor = IndraOnGold) {
                                            Text(totalCartCount.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.ShoppingCart, contentDescription = "Cart", tint = PearlWhite)
                            }
                        }
                    }
                }

                if (!showOrders) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 12.dp),
                    ) {
                        items(listOf("All", "Audio", "Wearables", "Creator", "Accessories", "Apparel")) { cat ->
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
            }

            if (showOrders) {
                val orders = (ordersState as? UiState.Success)?.data.orEmpty()
                if (orders.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No orders placed yet.", color = SilverMuted)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(orders, key = { it.id }) { order ->
                            Surface(
                                color = CosmicCard,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, CosmicBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(order.productName, style = MaterialTheme.typography.titleSmall, color = PearlWhite)
                                        Text(
                                            text = "Qty ${order.quantity} • ₹${order.priceInr * order.quantity}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = IndraGold,
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(order.status, style = MaterialTheme.typography.labelMedium, color = EmeraldSuccess)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                val products = remember(selectedCategory) {
                    if (selectedCategory == "All") IndraxCatalog.shopProducts
                    else IndraxCatalog.shopProducts.filter { it.category == selectedCategory }
                }
                LazyColumn(
                    modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(products, key = { it.id }) { product ->
                        val accent = parseColorSafe(product.accentHex)
                        Surface(
                            color = CosmicCard,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(66.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(accent.copy(alpha = 0.18f)),
                                ) {
                                    Icon(Icons.Rounded.ShoppingBag, contentDescription = product.name, tint = accent, modifier = Modifier.size(30.dp))
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = accent.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(6.dp),
                                        ) {
                                            Text(
                                                text = product.badge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accent,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Icon(Icons.Rounded.Star, contentDescription = null, tint = IndraGold, modifier = Modifier.size(14.dp))
                                        Text(" ${product.rating}", style = MaterialTheme.typography.labelSmall, color = PearlWhite)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(product.name, style = MaterialTheme.typography.titleMedium, color = PearlWhite)
                                    Text(product.subtitle, style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "₹${product.priceInr}",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = IndraGold,
                                        )
                                        Button(
                                            onClick = { onAddToCart(product) },
                                            colors = ButtonDefaults.buttonColors(containerColor = IndraGold, contentColor = IndraOnGold),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                            shape = RoundedCornerShape(12.dp),
                                        ) {
                                            Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Add", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCartSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCartSheet = false },
            containerColor = CosmicSurface,
            contentColor = PearlWhite,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Your IndraX Cart", style = MaterialTheme.typography.titleLarge, color = PearlWhite)
                if (cartItems.isEmpty()) {
                    Text("Your cart is empty. Add gear from IndraX Shop!", color = SilverMuted, modifier = Modifier.padding(bottom = 24.dp))
                } else {
                    cartItems.forEach { entry ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.product.name, style = MaterialTheme.typography.titleSmall, color = PearlWhite)
                                Text(
                                    text = "${entry.quantity} × ₹${entry.product.priceInr}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IndraGold,
                                )
                            }
                            IconButton(onClick = { onRemoveFromCart(entry.product.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = SilverMuted)
                            }
                        }
                    }
                    Button(
                        onClick = {
                            onCheckout {
                                showCartSheet = false
                                showOrders = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = IndraGold, contentColor = IndraOnGold),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                    ) {
                        Text("Place Order • ₹$totalCartInr", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
