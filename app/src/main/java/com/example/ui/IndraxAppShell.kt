package com.example.ui

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.auth.signOutUser
import com.example.data.IndraxAiService
import com.example.data.IndraxRepository
import com.example.data.UiState
import com.example.ui.components.IndraxLogoMark
import com.example.ui.screens.AiStudioScreen
import com.example.ui.screens.BrowserScreen
import com.example.ui.screens.CloudVaultScreen
import com.example.ui.screens.CreateReelScreen
import com.example.ui.screens.ExploreHubScreen
import com.example.ui.screens.InboxScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReelsHomeScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicCard
import com.example.ui.theme.CosmicNavy
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.IndraGold
import com.example.ui.theme.IndraGoldLight
import com.example.ui.theme.IndraOnGold
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.SilverMuted
import com.google.firebase.firestore.FirebaseFirestore

object IndraxRoutes {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val CREATE = "create"
    const val INBOX = "inbox"
    const val PROFILE = "profile"
    const val SHOP = "shop"
    const val SEARCH = "search"
    const val CLOUD = "cloud"
    const val AI = "ai?prompt={prompt}"
    const val BROWSER = "browser?url={url}"

    fun aiRoute(prompt: String = ""): String =
        "ai?prompt=${Uri.encode(prompt)}"

    fun browserRoute(url: String = "https://en.m.wikipedia.org"): String =
        "browser?url=${Uri.encode(url)}"
}

@Composable
fun IndraxAppShell(currentUserId: String) {
    val viewModel: IndraxViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                IndraxViewModel(
                    repository = IndraxRepository(db),
                    aiService = IndraxAiService(),
                    currentUserId = currentUserId,
                )
            }
        }
    )

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val feedState by viewModel.feedReelsState.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val userReelsState by viewModel.userReelsState.collectAsStateWithLifecycle()
    val interactionsState by viewModel.interactionsState.collectAsStateWithLifecycle()
    val vaultState by viewModel.vaultState.collectAsStateWithLifecycle()
    val ordersState by viewModel.ordersState.collectAsStateWithLifecycle()
    val inboxState by viewModel.inboxState.collectAsStateWithLifecycle()
    val aiMessagesState by viewModel.aiMessagesState.collectAsStateWithLifecycle()
    val aiStreamState by viewModel.aiStreamState.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val aiCaptionLoading by viewModel.aiCaptionLoading.collectAsStateWithLifecycle()

    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    val unreadInboxCount = remember(inboxState) {
        (inboxState as? UiState.Success)?.data?.count { !it.read } ?: 0
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showPrimaryNav = currentRoute in setOf(
        IndraxRoutes.HOME,
        IndraxRoutes.EXPLORE,
        IndraxRoutes.INBOX,
        IndraxRoutes.PROFILE,
    )

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(CosmicVoid)) {
        val useRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail && showPrimaryNav) {
                NavigationRail(
                    containerColor = CosmicNavy,
                    contentColor = PearlWhite,
                    header = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(top = 12.dp, bottom = 8.dp),
                        ) {
                            IndraxLogoMark(size = 34.dp)
                            Spacer(Modifier.height(14.dp))
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(IndraGoldLight, IndraGold)))
                                    .clickable { navController.navigate(IndraxRoutes.CREATE) }
                                    .testTag("nav_create_rail"),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.nav_create), tint = IndraOnGold)
                            }
                        }
                    },
                ) {
                    RailNavItem(
                        label = stringResource(R.string.nav_home),
                        selected = currentRoute == IndraxRoutes.HOME,
                        selectedIcon = Icons.Rounded.Home,
                        unselectedIcon = Icons.Outlined.Home,
                        onClick = { navigateTopLevel(IndraxRoutes.HOME) },
                    )
                    RailNavItem(
                        label = stringResource(R.string.nav_explore),
                        selected = currentRoute == IndraxRoutes.EXPLORE,
                        selectedIcon = Icons.Rounded.Explore,
                        unselectedIcon = Icons.Outlined.Explore,
                        onClick = { navigateTopLevel(IndraxRoutes.EXPLORE) },
                    )
                    RailNavItem(
                        label = stringResource(R.string.nav_inbox),
                        selected = currentRoute == IndraxRoutes.INBOX,
                        selectedIcon = Icons.Rounded.Mail,
                        unselectedIcon = Icons.Outlined.MailOutline,
                        badgeCount = unreadInboxCount,
                        onClick = { navigateTopLevel(IndraxRoutes.INBOX) },
                    )
                    RailNavItem(
                        label = stringResource(R.string.nav_profile),
                        selected = currentRoute == IndraxRoutes.PROFILE,
                        selectedIcon = Icons.Rounded.Person,
                        unselectedIcon = Icons.Outlined.PersonOutline,
                        onClick = { navigateTopLevel(IndraxRoutes.PROFILE) },
                    )
                }
            }

            Scaffold(
                containerColor = CosmicVoid,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail && showPrimaryNav) {
                        IndraxBottomBar(
                            currentRoute = currentRoute,
                            unreadInboxCount = unreadInboxCount,
                            onNavigateHome = { navigateTopLevel(IndraxRoutes.HOME) },
                            onNavigateExplore = { navigateTopLevel(IndraxRoutes.EXPLORE) },
                            onNavigateCreate = { navController.navigate(IndraxRoutes.CREATE) },
                            onNavigateInbox = { navigateTopLevel(IndraxRoutes.INBOX) },
                            onNavigateProfile = { navigateTopLevel(IndraxRoutes.PROFILE) },
                        )
                    }
                },
                modifier = Modifier.weight(1f).fillMaxHeight(),
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = IndraxRoutes.HOME,
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                ) {
                    composable(IndraxRoutes.HOME) {
                        ReelsHomeScreen(
                            feedState = feedState,
                            unreadInboxCount = unreadInboxCount,
                            onToggleLike = viewModel::toggleLike,
                            onToggleSave = viewModel::toggleSave,
                            onAddComment = viewModel::addComment,
                            onOpenSearch = { navController.navigate(IndraxRoutes.SEARCH) },
                            onOpenInbox = { navigateTopLevel(IndraxRoutes.INBOX) },
                            onOpenCreate = { navController.navigate(IndraxRoutes.CREATE) },
                        )
                    }
                    composable(IndraxRoutes.EXPLORE) {
                        ExploreHubScreen(
                            onOpenReels = { navigateTopLevel(IndraxRoutes.HOME) },
                            onOpenShop = { navController.navigate(IndraxRoutes.SHOP) },
                            onOpenSearch = { navController.navigate(IndraxRoutes.SEARCH) },
                            onOpenBrowser = { navController.navigate(IndraxRoutes.browserRoute()) },
                            onOpenAi = { navController.navigate(IndraxRoutes.aiRoute()) },
                            onOpenCloud = { navController.navigate(IndraxRoutes.CLOUD) },
                        )
                    }
                    composable(IndraxRoutes.CREATE) {
                        CreateReelScreen(
                            aiCaptionLoading = aiCaptionLoading,
                            onGenerateAiCaption = viewModel::generateCaptionWithAi,
                            onPublish = { cap, tags, sound, cat, hex, uri ->
                                viewModel.publishReel(cap, tags, sound, cat, hex, uri) {
                                    navController.popBackStack()
                                }
                            },
                            onBack = { navController.popBackStack() },
                        )
                    }
                    composable(IndraxRoutes.INBOX) {
                        InboxScreen(
                            inboxState = inboxState,
                            onMarkRead = viewModel::markInboxRead,
                            onAddNote = viewModel::addInboxNote,
                        )
                    }
                    composable(IndraxRoutes.PROFILE) {
                        ProfileScreen(
                            profileState = profileState,
                            userReelsState = userReelsState,
                            interactionsState = interactionsState,
                            onUpdateProfile = viewModel::updateProfile,
                            onOpenCreate = { navController.navigate(IndraxRoutes.CREATE) },
                            onSignOut = {
                                signOutUser(credentialManager = credentialManager, scope = scope)
                            },
                        )
                    }
                    composable(IndraxRoutes.SHOP) {
                        ShopScreen(
                            cartItems = cartItems,
                            ordersState = ordersState,
                            onAddToCart = viewModel::addToCart,
                            onRemoveFromCart = viewModel::removeFromCart,
                            onCheckout = viewModel::checkoutCart,
                            onBack = { navController.popBackStack() },
                        )
                    }
                    composable(IndraxRoutes.SEARCH) {
                        SearchScreen(
                            feedState = feedState,
                            vaultState = vaultState,
                            onAskAi = { q -> navController.navigate(IndraxRoutes.aiRoute(q)) },
                            onSearchWeb = { url -> navController.navigate(IndraxRoutes.browserRoute(url)) },
                            onOpenReels = { navigateTopLevel(IndraxRoutes.HOME) },
                            onOpenShop = { navController.navigate(IndraxRoutes.SHOP) },
                            onBack = { navController.popBackStack() },
                        )
                    }
                    composable(IndraxRoutes.CLOUD) {
                        CloudVaultScreen(
                            vaultState = vaultState,
                            onAddItem = viewModel::addVaultItem,
                            onTogglePin = viewModel::toggleVaultPin,
                            onDeleteItem = viewModel::deleteVaultItem,
                            onBack = { navController.popBackStack() },
                        )
                    }
                    composable(
                        route = IndraxRoutes.AI,
                        arguments = listOf(navArgument("prompt") { type = NavType.StringType; defaultValue = "" }),
                    ) { backStackEntry ->
                        val initialPrompt = backStackEntry.arguments?.getString("prompt").orEmpty()
                        AiStudioScreen(
                            messagesState = aiMessagesState,
                            streamState = aiStreamState,
                            initialPrompt = initialPrompt,
                            onSendPrompt = viewModel::sendAiPrompt,
                            onClearError = viewModel::clearAiError,
                            onClearChat = viewModel::clearAiChat,
                            onBack = { navController.popBackStack() },
                        )
                    }
                    composable(
                        route = IndraxRoutes.BROWSER,
                        arguments = listOf(navArgument("url") { type = NavType.StringType; defaultValue = "https://en.m.wikipedia.org" }),
                    ) { backStackEntry ->
                        val url = backStackEntry.arguments?.getString("url").orEmpty()
                            .ifBlank { "https://en.m.wikipedia.org" }
                        BrowserScreen(
                            initialUrl = url,
                            onBack = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IndraxBottomBar(
    currentRoute: String?,
    unreadInboxCount: Int,
    onNavigateHome: () -> Unit,
    onNavigateExplore: () -> Unit,
    onNavigateCreate: () -> Unit,
    onNavigateInbox: () -> Unit,
    onNavigateProfile: () -> Unit,
) {
    Surface(
        color = CosmicVoid.copy(alpha = 0.96f),
        contentColor = PearlWhite,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = CosmicBorder.copy(alpha = 0.65f), thickness = 0.8.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround,
            ) {
                BottomNavSlot(
                    label = stringResource(R.string.nav_home),
                    selected = currentRoute == IndraxRoutes.HOME,
                    selectedIcon = Icons.Rounded.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    testTag = "nav_home",
                    onClick = onNavigateHome,
                )
                BottomNavSlot(
                    label = stringResource(R.string.nav_explore),
                    selected = currentRoute == IndraxRoutes.EXPLORE,
                    selectedIcon = Icons.Rounded.Explore,
                    unselectedIcon = Icons.Outlined.Explore,
                    testTag = "nav_explore",
                    onClick = onNavigateExplore,
                )

                // Golden Center "+" Create Button matching Image 1 & Image 2
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(IndraGoldLight, IndraGold)
                            )
                        )
                        .clickable(onClick = onNavigateCreate)
                        .testTag("nav_create"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.nav_create),
                        tint = IndraOnGold,
                        modifier = Modifier.size(28.dp),
                    )
                }

                BottomNavSlot(
                    label = stringResource(R.string.nav_inbox),
                    selected = currentRoute == IndraxRoutes.INBOX,
                    selectedIcon = Icons.Rounded.Mail,
                    unselectedIcon = Icons.Outlined.MailOutline,
                    badgeCount = unreadInboxCount,
                    testTag = "nav_inbox",
                    onClick = onNavigateInbox,
                )
                BottomNavSlot(
                    label = stringResource(R.string.nav_profile),
                    selected = currentRoute == IndraxRoutes.PROFILE,
                    selectedIcon = Icons.Rounded.Person,
                    unselectedIcon = Icons.Outlined.PersonOutline,
                    testTag = "nav_profile",
                    onClick = onNavigateProfile,
                )
            }
        }
    }
}

@Composable
private fun BottomNavSlot(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    testTag: String,
    badgeCount: Int = 0,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .testTag(testTag),
    ) {
        BadgedBox(
            badge = {
                if (badgeCount > 0) {
                    Badge(containerColor = HeartCrimson, contentColor = PearlWhite) {
                        Text(badgeCount.toString())
                    }
                }
            }
        ) {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = if (selected) IndraGold else SilverMuted,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) IndraGold else SilverMuted,
        )
    }
}

@Composable
private fun RailNavItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    badgeCount: Int = 0,
    onClick: () -> Unit,
) {
    NavigationRailItem(
        selected = selected,
        onClick = onClick,
        icon = {
            BadgedBox(
                badge = {
                    if (badgeCount > 0) {
                        Badge(containerColor = HeartCrimson, contentColor = PearlWhite) {
                            Text(badgeCount.toString())
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = if (selected) selectedIcon else unselectedIcon,
                    contentDescription = label,
                )
            }
        },
        label = { Text(label) },
        colors = NavigationRailItemDefaults.colors(
            selectedIconColor = IndraGold,
            selectedTextColor = IndraGold,
            indicatorColor = CosmicCard,
            unselectedIconColor = SilverMuted,
            unselectedTextColor = SilverMuted,
        ),
    )
}
