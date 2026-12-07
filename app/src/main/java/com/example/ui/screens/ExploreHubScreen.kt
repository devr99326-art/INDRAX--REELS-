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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.CosmicBackground
import com.example.ui.components.IndraxLogoMark
import com.example.ui.components.IndraxWordmark
import com.example.ui.components.MadeInIndiaBadge
import com.example.ui.theme.AiViolet
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicCard
import com.example.ui.theme.CosmicElevated
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.IndraGold
import com.example.ui.theme.IndraGoldLight
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.SaffronIndia
import com.example.ui.theme.ShopCoral
import com.example.ui.theme.SilverMuted

private data class EcosystemModule(
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val accent: Color,
    val tag: String,
    val onClick: () -> Unit,
)

@Composable
fun ExploreHubScreen(
    onOpenReels: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenBrowser: () -> Unit,
    onOpenAi: () -> Unit,
    onOpenCloud: () -> Unit,
) {
    val modules = listOf(
        EcosystemModule(
            title = "INDRAX Reels",
            subtitle = "Watch & Create",
            badge = "Live Feed",
            icon = Icons.Rounded.PlayCircle,
            accent = AiViolet,
            tag = "pillar_reels",
            onClick = onOpenReels,
        ),
        EcosystemModule(
            title = "INDRAX Shop",
            subtitle = "Buy Better",
            badge = "Tech & Gear",
            icon = Icons.Rounded.ShoppingBag,
            accent = ShopCoral,
            tag = "pillar_shop",
            onClick = onOpenShop,
        ),
        EcosystemModule(
            title = "INDRAX Search",
            subtitle = "Explore More",
            badge = "Instant",
            icon = Icons.Rounded.Search,
            accent = CyberCyan,
            tag = "pillar_search",
            onClick = onOpenSearch,
        ),
        EcosystemModule(
            title = "INDRAX Browser",
            subtitle = "Browse Freely",
            badge = "Fast Web",
            icon = Icons.Rounded.Language,
            accent = CyberBlue,
            tag = "pillar_browser",
            onClick = onOpenBrowser,
        ),
        EcosystemModule(
            title = "INDRAX AI",
            subtitle = "Smarter Together",
            badge = "Gemini AI",
            icon = Icons.Rounded.AutoAwesome,
            accent = IndraGold,
            tag = "pillar_ai",
            onClick = onOpenAi,
        ),
        EcosystemModule(
            title = "INDRAX Cloud",
            subtitle = "Store Smarter",
            badge = "Synced Vault",
            icon = Icons.Rounded.CloudQueue,
            accent = SaffronIndia,
            tag = "pillar_cloud",
            onClick = onOpenCloud,
        ),
    )

    CosmicBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            IndraxLogoMark(size = 38.dp)
                            Column {
                                IndraxWordmark(fontSize = 22.sp)
                                Text(
                                    text = stringResource(R.string.brand_tagline),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IndraGoldLight,
                                )
                            }
                        }
                        MadeInIndiaBadge()
                    }

                    Spacer(Modifier.height(16.dp))

                    // Search Bar Trigger
                    Surface(
                        color = CosmicCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, CosmicBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenSearch)
                            .testTag("explore_search_bar"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = stringResource(R.string.cd_search),
                                tint = IndraGold,
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "Search Reels, Shop, Vault, or ask IndraX AI...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SilverMuted,
                            )
                        }
                    }
                }
            }

            // 6 Core Ecosystem Cards (2-column grid)
            item {
                Column(
                    modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "INDRAX ECOSYSTEM",
                        style = MaterialTheme.typography.labelSmall,
                        color = IndraGold,
                    )
                    modules.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            pair.forEach { module ->
                                EcosystemPillarCard(
                                    module = module,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            // Spotlight AI Banner
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, IndraGold.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(onClick = onOpenAi)
                        .testTag("explore_ai_banner"),
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(CosmicElevated, Color(0xFF1E1B4B), CosmicCard)
                                )
                            )
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(IndraGold.copy(alpha = 0.18f)),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "IndraX AI",
                                tint = IndraGold,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ask INDRAX AI",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PearlWhite,
                            )
                            Text(
                                text = "Write viral Reel scripts, compare gadgets, or ask anything in English & Hindi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SilverMuted,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open AI",
                            tint = IndraGold,
                        )
                    }
                }
            }

            // Vision, Mission & Values Card (from Image 2)
            item {
                Surface(
                    color = CosmicCard.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, CosmicBorder),
                    modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = "A GLOBAL TECH BRAND FROM INDIA",
                            style = MaterialTheme.typography.labelSmall,
                            color = IndraGoldLight,
                        )
                        BrandPrincipleRow(
                            icon = Icons.Rounded.Visibility,
                            title = "Our Vision",
                            body = "To build a smarter, more connected and creative digital world.",
                        )
                        BrandPrincipleRow(
                            icon = Icons.Rounded.RocketLaunch,
                            title = "Our Mission",
                            body = "To empower every individual with innovative and accessible technology.",
                        )
                        BrandPrincipleRow(
                            icon = Icons.Rounded.Handshake,
                            title = "Our Values",
                            body = "Innovation, Trust, Inclusion & Growth.",
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Innovate • Connect • Grow",
                                style = MaterialTheme.typography.labelMedium,
                                color = IndraGold,
                            )
                            Text(
                                text = "www.indrax.com",
                                style = MaterialTheme.typography.labelSmall,
                                color = SilverMuted,
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun EcosystemPillarCard(
    module: EcosystemModule,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = CosmicCard.copy(alpha = 0.9f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, module.accent.copy(alpha = 0.35f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = module.onClick)
            .testTag(module.tag),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(module.accent.copy(alpha = 0.18f)),
                ) {
                    Icon(
                        imageVector = module.icon,
                        contentDescription = module.title,
                        tint = module.accent,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Surface(
                    color = CosmicVoid.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = module.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = module.accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            Column {
                Text(
                    text = module.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PearlWhite,
                )
                Text(
                    text = module.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SilverMuted,
                )
            }
        }
    }
}

@Composable
private fun BrandPrincipleRow(
    icon: ImageVector,
    title: String,
    body: String,
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(IndraGold.copy(alpha = 0.15f)),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = IndraGold,
                modifier = Modifier.size(18.dp),
            )
        }
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = IndraGoldLight,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = PearlWhite.copy(alpha = 0.9f),
            )
        }
    }
}
