package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ReelInteraction
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.UserReel
import com.example.ui.components.CosmicBackground
import com.example.ui.components.IndraxLogoMark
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
import com.example.ui.theme.IndraOnGold
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.SilverMuted

private data class ProfileGridCell(
    val id: String,
    val title: String,
    val accentHex: String,
    val mediaUri: String = "",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profileState: UiState<UserProfile?>,
    userReelsState: UiState<List<UserReel>>,
    interactionsState: UiState<List<ReelInteraction>>,
    onUpdateProfile: (displayName: String, handle: String, bio: String, onDone: () -> Unit) -> Unit,
    onOpenCreate: () -> Unit,
    onSignOut: () -> Unit,
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) } // 0 = Posts, 1 = Liked, 2 = Saved
    var showEditSheet by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val profile = (profileState as? UiState.Success)?.data
    val userReels = (userReelsState as? UiState.Success)?.data.orEmpty()
    val interactions = (interactionsState as? UiState.Success)?.data.orEmpty()

    val gridCells: List<ProfileGridCell> = remember(selectedTab, userReels, interactions) {
        when (selectedTab) {
            0 -> userReels.map {
                ProfileGridCell(it.id, it.caption, it.accentHex, it.mediaUri)
            }
            1 -> interactions.filter { it.liked }.map {
                ProfileGridCell(it.reelId, it.title, it.accentHex)
            }
            else -> interactions.filter { it.saved }.map {
                ProfileGridCell(it.reelId, it.title, it.accentHex)
            }
        }
    }

    CosmicBackground {
        when (profileState) {
            is UiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = IndraGold)
                }
            }
            is UiState.Error -> {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(profileState.message, color = HeartCrimson)
                }
            }
            is UiState.Success -> {
                val displayName = profile?.displayName ?: "IndraX Creator"
                val handle = profile?.handle ?: "@indraxuser"
                val bio = profile?.bio ?: "Dream Big | Create More • INDRAX Family"
                val email = profile?.email.orEmpty()
                val postsCount = maxOf(profile?.postsCount ?: 0L, userReels.size.toLong())
                val followersCount = profile?.followersCount ?: 128L
                val followingCount = profile?.followingCount ?: 42L

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Top Bar (Settings + Menu)
                    item {
                        Row(
                            modifier = Modifier
                                .widthIn(max = 680.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = { showSettingsDialog = true },
                                modifier = Modifier.testTag("profile_settings_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Settings,
                                    contentDescription = stringResource(R.string.cd_settings),
                                    tint = PearlWhite,
                                )
                            }
                            Text(
                                text = handle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PearlWhite,
                            )
                            IconButton(
                                onClick = { showSettingsDialog = true },
                                modifier = Modifier.testTag("profile_menu_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Menu,
                                    contentDescription = "Account Menu",
                                    tint = PearlWhite,
                                )
                            }
                        }
                    }

                    // Avatar + Gold Verified Badge + Name + Stats
                    item {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 680.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(98.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(IndraGold, CyberBlue)
                                            )
                                        )
                                        .padding(3.dp)
                                        .clip(CircleShape)
                                        .background(CosmicCard),
                                ) {
                                    if (!profile?.avatarUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = profile?.avatarUrl,
                                            contentDescription = displayName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize().clip(CircleShape),
                                        )
                                    } else {
                                        Text(
                                            text = displayName.take(1).uppercase(),
                                            style = MaterialTheme.typography.displaySmall,
                                            color = IndraGold,
                                        )
                                    }
                                }
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(CosmicVoid)
                                        .padding(2.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Verified Creator",
                                        tint = IndraGold,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }

                            Spacer(Modifier.height(12.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = PearlWhite,
                                )
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = "Creator Crown",
                                    tint = IndraGold,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showEditSheet = true }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = handle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SilverMuted,
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit handle",
                                    tint = IndraGold,
                                    modifier = Modifier.size(14.dp),
                                )
                            }

                            Spacer(Modifier.height(16.dp))

                            // 3-Column Stats (Posts | Followers | Following)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                ProfileStat(formatCompactCount(postsCount), "Posts")
                                ProfileStat(formatCompactCount(followersCount), "Followers")
                                ProfileStat(formatCompactCount(followingCount), "Following")
                            }

                            Spacer(Modifier.height(16.dp))

                            // Bio & Family Details
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.RocketLaunch, contentDescription = null, tint = IndraGold, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(bio, style = MaterialTheme.typography.bodyMedium, color = PearlWhite)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Public, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("INDRAX Family • Beyond Digital", style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                                }
                                if (email.isNotBlank()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Email, contentDescription = null, tint = IndraGoldLight, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(email, style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                                    }
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            // Edit Profile + Share Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedButton(
                                    onClick = { showEditSheet = true },
                                    border = BorderStroke(1.dp, CosmicBorder),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).height(46.dp).testTag("edit_profile_button"),
                                ) {
                                    Text("Edit Profile", color = PearlWhite, fontWeight = FontWeight.SemiBold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(
                                                Intent.EXTRA_TEXT,
                                                "Connect with $displayName ($handle) on INDRAX — www.indrax.com"
                                            )
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Share IndraX Profile"))
                                    },
                                    border = BorderStroke(1.dp, CosmicBorder),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    modifier = Modifier.height(46.dp).testTag("share_profile_button"),
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = "Share profile", tint = IndraGold)
                                }
                            }
                        }
                    }

                    // Posts / Liked / Saved Tabs
                    item {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 680.dp)
                                .fillMaxWidth()
                                .padding(top = 20.dp),
                        ) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                ProfileTabItem(
                                    label = "Posts",
                                    icon = Icons.Outlined.GridOn,
                                    selected = selectedTab == 0,
                                    onClick = { selectedTab = 0 },
                                    modifier = Modifier.weight(1f),
                                )
                                ProfileTabItem(
                                    label = "Liked",
                                    icon = Icons.Outlined.FavoriteBorder,
                                    selected = selectedTab == 1,
                                    onClick = { selectedTab = 1 },
                                    modifier = Modifier.weight(1f),
                                )
                                ProfileTabItem(
                                    label = "Saved",
                                    icon = Icons.Outlined.BookmarkBorder,
                                    selected = selectedTab == 2,
                                    onClick = { selectedTab = 2 },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            HorizontalDivider(color = CosmicBorder)
                        }
                    }

                    // 3-Column Grid Content
                    item {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 680.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 8.dp),
                        ) {
                            if (gridCells.isEmpty()) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 36.dp, horizontal = 24.dp),
                                ) {
                                    IndraxLogoMark(size = 44.dp)
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = when (selectedTab) {
                                            0 -> "No Reels created yet"
                                            1 -> "No liked Reels yet"
                                            else -> "No saved Reels yet"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = PearlWhite,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = when (selectedTab) {
                                            0 -> "Tap + Create to publish your first IndraX Reel."
                                            1 -> "Double-tap or tap the heart on any Reel to see it here."
                                            else -> "Bookmark Reels to keep them in your collection."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SilverMuted,
                                        textAlign = TextAlign.Center,
                                    )
                                    if (selectedTab == 0) {
                                        Spacer(Modifier.height(12.dp))
                                        Button(
                                            onClick = onOpenCreate,
                                            colors = ButtonDefaults.buttonColors(containerColor = IndraGold, contentColor = IndraOnGold),
                                        ) {
                                            Text("Create Reel", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            } else {
                                gridCells.chunked(3).forEach { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        rowItems.forEach { cell ->
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(0.82f)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(
                                                        Brush.verticalGradient(
                                                            colors = listOf(
                                                                parseColorSafe(cell.accentHex).copy(alpha = 0.75f),
                                                                CosmicCard,
                                                            )
                                                        )
                                                    )
                                                    .border(0.5.dp, CosmicBorder, RoundedCornerShape(10.dp)),
                                                contentAlignment = Alignment.BottomStart,
                                            ) {
                                                if (cell.mediaUri.isNotBlank()) {
                                                    AsyncImage(
                                                        model = cell.mediaUri,
                                                        contentDescription = cell.title,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize(),
                                                    )
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(CosmicVoid.copy(alpha = 0.6f))
                                                        .padding(6.dp),
                                                ) {
                                                    Text(
                                                        text = cell.title,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = PearlWhite,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                }
                                            }
                                        }
                                        repeat(3 - rowItems.size) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (showEditSheet) {
                    var draftName by remember(displayName) { mutableStateOf(displayName) }
                    var draftHandle by remember(handle) { mutableStateOf(handle) }
                    var draftBio by remember(bio) { mutableStateOf(bio) }

                    ModalBottomSheet(
                        onDismissRequest = { showEditSheet = false },
                        containerColor = CosmicSurface,
                        contentColor = PearlWhite,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text("Edit IndraX Profile", style = MaterialTheme.typography.titleLarge, color = PearlWhite)
                            OutlinedTextField(
                                value = draftName,
                                onValueChange = { if (it.length <= 60) draftName = it },
                                label = { Text("Display Name") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = IndraGold,
                                    unfocusedBorderColor = CosmicBorder,
                                    focusedTextColor = PearlWhite,
                                    unfocusedTextColor = PearlWhite,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = draftHandle,
                                onValueChange = { if (it.length <= 32) draftHandle = it },
                                label = { Text("Creator Handle") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = IndraGold,
                                    unfocusedBorderColor = CosmicBorder,
                                    focusedTextColor = PearlWhite,
                                    unfocusedTextColor = PearlWhite,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = draftBio,
                                onValueChange = { if (it.length <= 220) draftBio = it },
                                label = { Text("Bio") },
                                minLines = 2,
                                maxLines = 4,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = IndraGold,
                                    unfocusedBorderColor = CosmicBorder,
                                    focusedTextColor = PearlWhite,
                                    unfocusedTextColor = PearlWhite,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Button(
                                onClick = {
                                    onUpdateProfile(draftName, draftHandle, draftBio) {
                                        showEditSheet = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = IndraGold, contentColor = IndraOnGold),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                            ) {
                                Text("Save Changes", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (showSettingsDialog) {
                    AlertDialog(
                        onDismissRequest = { showSettingsDialog = false },
                        containerColor = CosmicSurface,
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IndraxLogoMark(size = 28.dp)
                                Spacer(Modifier.width(10.dp))
                                Text("INDRAX Account", color = PearlWhite)
                            }
                        },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Signed in as $displayName", style = MaterialTheme.typography.bodyMedium, color = PearlWhite)
                                if (email.isNotBlank()) {
                                    Text(email, style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                                }
                                Surface(
                                    color = CosmicCard,
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Text(
                                        text = "Beyond Limits. Beyond Digital.\nMade in India • Built for the World",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = IndraGoldLight,
                                        modifier = Modifier.padding(12.dp),
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    showSettingsDialog = false
                                    onSignOut()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = HeartCrimson, contentColor = PearlWhite),
                                modifier = Modifier.testTag("sign_out_button"),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Sign Out")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showSettingsDialog = false }) {
                                Text("Close", color = SilverMuted)
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = PearlWhite,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = SilverMuted,
        )
    }
}

@Composable
private fun ProfileTabItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) IndraGold else SilverMuted,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) PearlWhite else SilverMuted,
            )
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .height(2.5.dp)
                .background(if (selected) IndraGold else androidx.compose.ui.graphics.Color.Transparent)
        )
    }
}
