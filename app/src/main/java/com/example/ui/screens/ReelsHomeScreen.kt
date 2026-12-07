package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.FeedReel
import com.example.data.UiState
import com.example.ui.components.IndraxLogoMark
import com.example.ui.components.IndraxWordmark
import com.example.ui.components.formatCompactCount
import com.example.ui.components.parseColorSafe
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicCard
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.IndraGold
import com.example.ui.theme.IndraGoldLight
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.SilverMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReelsHomeScreen(
    feedState: UiState<List<FeedReel>>,
    unreadInboxCount: Int,
    onToggleLike: (FeedReel) -> Unit,
    onToggleSave: (FeedReel) -> Unit,
    onAddComment: (FeedReel, String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenInbox: () -> Unit,
    onOpenCreate: () -> Unit,
) {
    val context = LocalContext.current
    var selectedFeedTab by remember { mutableStateOf("For You") }
    var activeCommentReel by remember { mutableStateOf<FeedReel?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicVoid)
    ) {
        when (feedState) {
            is UiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = IndraGold)
                }
            }
            is UiState.Error -> {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = feedState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = HeartCrimson,
                    )
                }
            }
            is UiState.Success -> {
                val filteredReels = remember(feedState.data, selectedFeedTab) {
                    when (selectedFeedTab) {
                        "Following" -> feedState.data.filter { it.category == "Following" || it.isUserOwned }
                            .ifEmpty { feedState.data }
                        "Trending" -> feedState.data.sortedByDescending { it.baseLikes }
                        else -> feedState.data
                    }
                }
                val pagerState = rememberPagerState(pageCount = { filteredReels.size })

                VerticalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                ) { page ->
                    val reel = filteredReels[page]
                    ReelFullScreenCard(
                        reel = reel,
                        onLike = { onToggleLike(reel) },
                        onSave = { onToggleSave(reel) },
                        onComment = { activeCommentReel = reel },
                        onShare = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "${reel.creatorHandle} on INDRAX: ${reel.caption} ${reel.hashtags}"
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share via INDRAX"))
                        },
                    )
                }
            }
        }

        // Floating Top Header Overlay (matching Image 1 Screen 3)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(CosmicVoid.copy(alpha = 0.85f), Color.Transparent)
                    )
                )
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IndraxLogoMark(size = 28.dp)
                    IndraxWordmark(fontSize = 20.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier.testTag("home_search_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = PearlWhite,
                        )
                    }
                    IconButton(
                        onClick = onOpenInbox,
                        modifier = Modifier.testTag("home_inbox_button"),
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadInboxCount > 0) {
                                    Badge(containerColor = HeartCrimson, contentColor = PearlWhite) {
                                        Text(unreadInboxCount.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = stringResource(R.string.cd_notifications),
                                tint = PearlWhite,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf("For You", "Following", "Trending").forEach { tab ->
                    val selected = tab == selectedFeedTab
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { selectedFeedTab = tab }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .testTag("feed_tab_${tab.lowercase().replace(" ", "_")}"),
                    ) {
                        Text(
                            text = tab,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) PearlWhite else SilverMuted,
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(if (selected) 28.dp else 0.dp)
                                .height(2.5.dp)
                                .clip(CircleShape)
                                .background(IndraGold)
                        )
                    }
                }
            }
        }
    }

    activeCommentReel?.let { reel ->
        var draftComment by remember { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = { activeCommentReel = null },
            containerColor = CosmicSurface,
            contentColor = PearlWhite,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "Comments on ${reel.creatorHandle}",
                    style = MaterialTheme.typography.titleMedium,
                    color = PearlWhite,
                )
                Spacer(Modifier.height(12.dp))
                if (reel.userComment.isNotBlank()) {
                    Surface(
                        color = CosmicCard,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(
                                text = "Your recent comment",
                                style = MaterialTheme.typography.labelSmall,
                                color = IndraGold,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = reel.userComment,
                                style = MaterialTheme.typography.bodyMedium,
                                color = PearlWhite,
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Join the conversation! Leave the first note on this Reel.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverMuted,
                        modifier = Modifier.padding(bottom = 12.dp),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                ) {
                    OutlinedTextField(
                        value = draftComment,
                        onValueChange = { draftComment = it },
                        placeholder = { Text("Add a comment...", color = SilverMuted) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IndraGold,
                            unfocusedBorderColor = CosmicBorder,
                            focusedTextColor = PearlWhite,
                            unfocusedTextColor = PearlWhite,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = {
                            if (draftComment.isNotBlank()) {
                                onAddComment(reel, draftComment)
                                draftComment = ""
                                activeCommentReel = null
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(IndraGold),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Send,
                            contentDescription = "Send comment",
                            tint = CosmicVoid,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReelFullScreenCard(
    reel: FeedReel,
    onLike: () -> Unit,
    onSave: () -> Unit,
    onComment: () -> Unit,
    onShare: () -> Unit,
) {
    val primaryColor = remember(reel.accentHex) { parseColorSafe(reel.accentHex, IndraGold) }
    val secondaryColor = remember(reel.secondaryHex) { parseColorSafe(reel.secondaryHex, CyberBlue) }

    val spinTransition = rememberInfiniteTransition(label = "disc_spin")
    val discAngle by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4800, easing = LinearEasing), RepeatMode.Restart),
        label = "angle",
    )

    val likeScale by animateFloatAsState(
        targetValue = if (reel.isLiked) 1.18f else 1f,
        animationSpec = spring(dampingRatio = 0.45f),
        label = "like_scale",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Rich Reel Canvas or User-Picked Image
        if (reel.mediaUri.isNotBlank()) {
            AsyncImage(
                model = reel.mediaUri,
                contentDescription = reel.caption,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                secondaryColor,
                                primaryColor.copy(alpha = 0.55f),
                                CosmicVoid,
                            )
                        )
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(primaryColor.copy(alpha = 0.5f), Color.Transparent),
                            center = Offset(size.width * 0.5f, size.height * 0.42f),
                            radius = size.width * 0.72f,
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.42f),
                        radius = size.width * 0.72f,
                    )
                    drawCircle(
                        color = PearlWhite.copy(alpha = 0.08f),
                        radius = size.width * 0.34f,
                        center = Offset(size.width * 0.5f, size.height * 0.42f),
                    )
                }
                // Center visual watermark badge for non-photo reels
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 32.dp),
                ) {
                    IndraxLogoMark(size = 78.dp)
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        color = CosmicVoid.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(1.dp, primaryColor.copy(alpha = 0.6f)),
                    ) {
                        Text(
                            text = reel.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = IndraGoldLight,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        // Bottom readability scrim
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, CosmicVoid.copy(alpha = 0.92f))
                    )
                )
        )

        // Bottom-left Creator Caption & Audio Info
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, end = 88.dp, bottom = 20.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = reel.creatorHandle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PearlWhite,
                )
                if (reel.isVerified) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Verified",
                        tint = CyberBlue,
                        modifier = Modifier.size(16.dp),
                    )
                }
                if (reel.isUserOwned) {
                    Surface(
                        color = IndraGold.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "YOUR REEL",
                            style = MaterialTheme.typography.labelSmall,
                            color = IndraGold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = reel.caption,
                style = MaterialTheme.typography.bodyLarge,
                color = PearlWhite,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            if (reel.hashtags.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = reel.hashtags,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = IndraGoldLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.45f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = IndraGold,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = reel.soundTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = PearlWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Right-side Action Rail (Avatar, Like, Comment, Save, Share, Spinning Disc)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 20.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(primaryColor)
                    .border(2.dp, PearlWhite, CircleShape),
            ) {
                Text(
                    text = reel.creatorName.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = CosmicVoid,
                )
            }

            ReelActionButton(
                icon = if (reel.isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                tint = if (reel.isLiked) HeartCrimson else PearlWhite,
                label = formatCompactCount(reel.baseLikes),
                contentDescription = stringResource(R.string.cd_like),
                iconModifier = Modifier.scale(likeScale),
                testTag = "reel_like_${reel.id}",
                onClick = onLike,
            )

            ReelActionButton(
                icon = Icons.Outlined.ChatBubbleOutline,
                tint = PearlWhite,
                label = formatCompactCount(reel.baseComments),
                contentDescription = stringResource(R.string.cd_comment),
                testTag = "reel_comment_${reel.id}",
                onClick = onComment,
            )

            ReelActionButton(
                icon = if (reel.isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                tint = if (reel.isSaved) IndraGold else PearlWhite,
                label = if (reel.isSaved) "Saved" else "Save",
                contentDescription = stringResource(R.string.cd_save),
                testTag = "reel_save_${reel.id}",
                onClick = onSave,
            )

            ReelActionButton(
                icon = Icons.Rounded.Share,
                tint = PearlWhite,
                label = formatCompactCount(reel.baseShares),
                contentDescription = stringResource(R.string.cd_share),
                testTag = "reel_share_${reel.id}",
                onClick = onShare,
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .rotate(discAngle)
                    .clip(CircleShape)
                    .background(
                        Brush.sweepGradient(listOf(CosmicCard, IndraGold, CosmicCard, CyberBlue))
                    )
                    .border(2.dp, PearlWhite.copy(alpha = 0.6f), CircleShape),
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(CosmicVoid)
                )
            }
        }
    }
}

@Composable
private fun ReelActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    label: String,
    contentDescription: String,
    testTag: String,
    iconModifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = iconModifier.size(30.dp),
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = PearlWhite,
        )
    }
}
