package com.example.ui.screens

import android.text.format.DateUtils
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.R
import com.example.data.*
import com.example.ui.AppViewModel
import java.text.SimpleDateFormat
import java.util.*

// Parent Navigation destinations
enum class Destination(val route: String, val title: String, val icon: ImageVector) {
    HOME("home", "Home", Icons.Default.Home),
    DISCOVER("discover", "Discover", Icons.Default.Explore),
    LIVE("live", "Live Feed", Icons.Default.LiveTv),
    COMMUNITY("community", "Community", Icons.Default.Group),
    ANALYTICS("analytics", "Analytics", Icons.Default.Analytics),
    COMING_SOON("coming_soon", "Coming Soon", Icons.Default.NewReleases)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigationShell(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    var currentDest by remember { mutableStateOf(Destination.HOME) }
    var selectedCreatorIdForProfile by remember { mutableStateOf<String?>(null) }
    var selectedStreamEventId by remember { mutableStateOf<Int?>(null) }
    var showBecomeCreatorForm by remember { mutableStateOf(false) }
    var showAdminPanel by remember { mutableStateOf(false) }
    var showNotificationsCenter by remember { mutableStateOf(false) }

    // Gather states
    val user by viewModel.currentUser.collectAsState()
    val notifications by viewModel.allNotifications.collectAsState()
    val unreadNotificationsCount = notifications.count { !it.isRead }

    // Navigation callbacks
    val onNavigateToProfile: (String) -> Unit = { creatorId ->
        selectedCreatorIdForProfile = creatorId
        selectedStreamEventId = null
        showBecomeCreatorForm = false
        showAdminPanel = false
        showNotificationsCenter = false
    }

    val onNavigateToStream: (Int) -> Unit = { eventId ->
        viewModel.selectActiveStream(eventId)
        selectedStreamEventId = eventId
        selectedCreatorIdForProfile = null
        showBecomeCreatorForm = false
        showAdminPanel = false
        showNotificationsCenter = false
        currentDest = Destination.LIVE
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = Color(0xFFFFC107), // Gold pi symbol ring tag
                            shape = CircleShape,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "π",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF3F1966)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Pi Live Network",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "BETA CORE CREATORS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFFFC107),
                                letterSpacing = 1.sp
                            )
                        }
                    }
                },
                actions = {
                    // Quick Action: Become Creator
                    if (user?.isCreator == false) {
                        FilledTonalButton(
                            onClick = {
                                showBecomeCreatorForm = true
                                selectedCreatorIdForProfile = null
                                selectedStreamEventId = null
                                showAdminPanel = false
                                showNotificationsCenter = false
                            },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = Color(0xFF673AB7).copy(alpha = 0.25f),
                                contentColor = Color(0xFFD0BCFF)
                            ),
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .testTag("toolbar_become_creator")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Become Creator", fontSize = 12.sp)
                        }
                    } else {
                        // Admin Panel or Creator Settings
                        IconButton(
                            onClick = {
                                showAdminPanel = !showAdminPanel
                                showBecomeCreatorForm = false
                                selectedCreatorIdForProfile = null
                                selectedStreamEventId = null
                                showNotificationsCenter = false
                            },
                            modifier = Modifier.testTag("toolbar_admin_toggle")
                        ) {
                            Icon(
                                imageVector = if (showAdminPanel) Icons.Default.Close else Icons.Default.AdminPanelSettings,
                                contentDescription = "Admin Portal",
                                tint = if (showAdminPanel) Color(0xFFFFC107) else MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Notification bell
                    Box(modifier = Modifier.padding(horizontal = 4.dp)) {
                        IconButton(
                            onClick = { showNotificationsCenter = !showNotificationsCenter },
                            modifier = Modifier.testTag("toolbar_notifications")
                        ) {
                            Icon(
                                imageVector = if (showNotificationsCenter) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = if (unreadNotificationsCount > 0) Color(0xFFE91E63) else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (unreadNotificationsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-4).dp, y = 4.dp)
                                    .size(16.dp)
                                    .background(Color(0xFFE91E63), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = unreadNotificationsCount.toString(),
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                ),
                modifier = Modifier.shadow(4.dp)
            )
        },
        bottomBar = {
            AdaptiveBottomNavBar(
                currentDest = currentDest,
                onNavigate = { dest ->
                    currentDest = dest
                    selectedCreatorIdForProfile = null
                    selectedStreamEventId = null
                    showBecomeCreatorForm = false
                    showAdminPanel = false
                    showNotificationsCenter = false
                }
            )
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AdaptiveNavigationRail(
                currentDest = currentDest,
                onNavigate = { dest ->
                    currentDest = dest
                    selectedCreatorIdForProfile = null
                    selectedStreamEventId = null
                    showBecomeCreatorForm = false
                    showAdminPanel = false
                    showNotificationsCenter = false
                }
            )

            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .background(Color(0xFF120E16)),
                color = Color.Transparent
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    when {
                        showNotificationsCenter -> {
                            NotificationsCenterView(
                                viewModel = viewModel,
                                notifications = notifications,
                                onClose = { showNotificationsCenter = false }
                            )
                        }
                        showBecomeCreatorForm -> {
                            BecomeCreatorFormView(
                                viewModel = viewModel,
                                onSubmitted = {
                                    showBecomeCreatorForm = false
                                    currentDest = Destination.DISCOVER
                                },
                                onCancel = { showBecomeCreatorForm = false }
                            )
                        }
                        showAdminPanel -> {
                            AdminPanelView(
                                viewModel = viewModel,
                                onClose = { showAdminPanel = false },
                                onNavigateToStream = onNavigateToStream
                            )
                        }
                        selectedCreatorIdForProfile != null -> {
                            CreatorProfileView(
                                creatorId = selectedCreatorIdForProfile!!,
                                viewModel = viewModel,
                                onBack = { selectedCreatorIdForProfile = null },
                                onNavigateToStream = onNavigateToStream
                            )
                        }
                        selectedStreamEventId != null && currentDest == Destination.LIVE -> {
                            LiveRoomView(
                                eventId = selectedStreamEventId!!,
                                viewModel = viewModel,
                                onBack = {
                                    selectedStreamEventId = null
                                    viewModel.selectActiveStream(null)
                                },
                                onNavigateToCreator = onNavigateToProfile
                            )
                        }
                        else -> {
                            when (currentDest) {
                                Destination.HOME -> HomeScreen(
                                    viewModel = viewModel,
                                    onNavigateToProfile = onNavigateToProfile,
                                    onNavigateToStream = onNavigateToStream,
                                    onNavigateToCreate = { showBecomeCreatorForm = true }
                                )
                                Destination.DISCOVER -> DiscoverScreen(
                                    viewModel = viewModel,
                                    onNavigateToProfile = onNavigateToProfile,
                                    onNavigateToStream = onNavigateToStream
                                )
                                Destination.LIVE -> {
                                    LiveFeedScreen(
                                        viewModel = viewModel,
                                        onNavigateToRoom = onNavigateToStream
                                    )
                                }
                                Destination.COMMUNITY -> CommunityScreen(
                                    viewModel = viewModel
                                )
                                Destination.ANALYTICS -> AnalyticsDashboardScreen(
                                    viewModel = viewModel,
                                    onNavigateToProfile = onNavigateToProfile
                                )
                                Destination.COMING_SOON -> ComingSoonScreen()
                            }
                        }
                    }
                }
            }
        }
    }
}

// ADAPTIVE LAYOUT SUPPORT
@Composable
fun AdaptiveBottomNavBar(
    currentDest: Destination,
    onNavigate: (Destination) -> Unit
) {
    BoxWithConstraints {
        val isMobile = maxWidth < 600.dp
        if (isMobile) {
            NavigationBar(
                containerColor = Color(0xFF16121E),
                tonalElevation = 8.dp
            ) {
                Destination.entries.forEach { dest ->
                    NavigationBarItem(
                        selected = currentDest == dest,
                        onClick = { onNavigate(dest) },
                        icon = { Icon(dest.icon, contentDescription = dest.title) },
                        label = { Text(dest.title, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFFFFC107),
                            selectedTextColor = Color(0xFFFFC107),
                            indicatorColor = Color(0xFF311B92),
                            unselectedIconColor = Color(0xFFB39DDB),
                            unselectedTextColor = Color(0xFFB39DDB)
                        ),
                        modifier = Modifier.testTag("bottom_nav_${dest.route}")
                    )
                }
            }
        }
    }
}

@Composable
fun AdaptiveNavigationRail(
    currentDest: Destination,
    onNavigate: (Destination) -> Unit
) {
    BoxWithConstraints {
        val isTablet = maxWidth >= 600.dp
        if (isTablet) {
            NavigationRail(
                containerColor = Color(0xFF16121E),
                header = {
                    Surface(
                        modifier = Modifier
                            .padding(top = 16.dp)
                            .size(44.dp),
                        shape = CircleShape,
                        color = Color(0xFFFFC107)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("π", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3F1966))
                        }
                    }
                },
                modifier = Modifier.testTag("adaptive_navigation_rail")
            ) {
                Spacer(Modifier.height(24.dp))
                Destination.entries.forEach { dest ->
                    NavigationRailItem(
                        selected = currentDest == dest,
                        onClick = { onNavigate(dest) },
                        icon = { Icon(dest.icon, contentDescription = dest.title) },
                        label = { Text(dest.title, fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = Color(0xFFFFC107),
                            selectedTextColor = Color(0xFFFFC107),
                            indicatorColor = Color(0xFF311B92),
                            unselectedIconColor = Color(0xFFB39DDB),
                            unselectedTextColor = Color(0xFFB39DDB)
                        ),
                        modifier = Modifier.testTag("rail_nav_${dest.route}")
                    )
                }
            }
        }
    }
}

// HOME MODULE
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: AppViewModel,
    onNavigateToProfile: (String) -> Unit,
    onNavigateToStream: (Int) -> Unit,
    onNavigateToCreate: () -> Unit
) {
    val creators by viewModel.allCreators.collectAsState()
    val liveEvents by viewModel.liveEvents.collectAsState()
    val upcomingEvents by viewModel.upcomingEvents.collectAsState()
    val user by viewModel.currentUser.collectAsState()

    var activeTab by remember { mutableStateOf(0) } // 0: TikTok Live, 1: Calendar, 2: Leaderboard, 3: Creator Registry
    val tabsList = listOf("🔴 TikTok Live", "📅 Event Calendar", "🏆 Founding Leaders", "📝 Registry")

    // General app categories
    val categories = listOf("Pi News", "Pi Education", "Pi Business", "Pi Apps", "Pi Trading", "Pi Humanity", "Local Communities", "Entertainment")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0B15))
    ) {
        // Tab header selector
        ScrollableTabRow(
            selectedTabIndex = activeTab,
            containerColor = Color(0xFF161122),
            contentColor = Color(0xFFFFC107),
            edgePadding = 8.dp,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                    color = Color(0xFFFFC107),
                    height = 3.dp
                )
            }
        ) {
            tabsList.forEachIndexed { index, label ->
                Tab(
                    selected = activeTab == index,
                    onClick = { activeTab = index },
                    text = {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (activeTab == index) FontWeight.Bold else FontWeight.Normal,
                            color = if (activeTab == index) Color(0xFFFFC107) else Color.LightGray
                        )
                    }
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            when (activeTab) {
                0 -> {
                    // TAB 0: TIKTOK STYLE VERTICAL DISCOVERY EXPERIENCES
                    var selectedFeedCategory by remember { mutableStateOf("All") }
                    val activeLiveStreamsOnAir = liveEvents.filter {
                        it.isLive && (selectedFeedCategory == "All" || it.category == selectedFeedCategory)
                    }

                    Column(modifier = Modifier.fillMaxSize()) {
                        // Horizontal Category selectors at top of feed
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.background(Color(0xFF120E1A))
                        ) {
                            item {
                                FilterChip(
                                    selected = selectedFeedCategory == "All",
                                    onClick = { selectedFeedCategory = "All" },
                                    label = { Text("All Active") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFFFFC107),
                                        selectedLabelColor = Color.Black,
                                        containerColor = Color(0xFF1E172B),
                                        labelColor = Color.White
                                    )
                                )
                            }
                            items(categories) { cat ->
                                FilterChip(
                                    selected = selectedFeedCategory == cat,
                                    onClick = { selectedFeedCategory = cat },
                                    label = { Text(cat) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFFFFC107),
                                        selectedLabelColor = Color.Black,
                                        containerColor = Color(0xFF1E172B),
                                        labelColor = Color.White
                                    )
                                )
                            }
                        }

                        if (activeLiveStreamsOnAir.isEmpty()) {
                            // Empty State
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E162D)),
                                    border = BorderStroke(1.dp, Color(0xFF3B1E54)),
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VideocamOff,
                                            contentDescription = null,
                                            tint = Color(0xFFFFC107),
                                            modifier = Modifier.size(56.dp)
                                        )
                                        Text(
                                            text = "No Streams Active",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "There are currently no broadcasters broadcasting live under '$selectedFeedCategory'. Grab a schedule, or apply to raise your own voice!",
                                            fontSize = 12.sp,
                                            color = Color.LightGray,
                                            textAlign = TextAlign.Center
                                        )
                                        Button(
                                            onClick = { activeTab = 3 },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC107), contentColor = Color.Black)
                                        ) {
                                            Text("Go to Registry Portal", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        } else {
                            // TikTok Vertical Feed
                            var activeFeedIndex by remember(selectedFeedCategory) { mutableStateOf(0) }
                            if (activeFeedIndex >= activeLiveStreamsOnAir.size) {
                                activeFeedIndex = 0
                            }

                            val stream = activeLiveStreamsOnAir[activeFeedIndex]
                            val streamCreator = creators.find { it.id == stream.creatorId }

                            // Particle / Gifting effects simulation
                            var activeGiftParticle by remember { mutableStateOf<String?>(null) }
                            var risingOffset by remember { mutableStateOf(0f) }
                            var showGiftPicker by remember { mutableStateOf(false) }

                            // Retrieve specific messages for this stream room chat
                            val chatMessages by viewModel.activeMessages.collectAsState()

                            var typedLiveComment by remember { mutableStateOf("") }

                            // Ensure current live stream is selected in ViewModel so chat messages filter properly
                            LaunchedEffect(stream.id) {
                                viewModel.selectActiveStream(stream.id)
                            }

                            // Gesture handling & vertical navigation fallback
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(selectedFeedCategory) {
                                        detectVerticalDragGestures { change, dragAmount ->
                                            change.consume()
                                            if (dragAmount < -50) { // Drag UP -> Next
                                                if (activeFeedIndex < activeLiveStreamsOnAir.lastIndex) {
                                                    activeFeedIndex++
                                                    showGiftPicker = false
                                                }
                                            } else if (dragAmount > 50) { // Drag DOWN -> Prev
                                                if (activeFeedIndex > 0) {
                                                    activeFeedIndex--
                                                    showGiftPicker = false
                                                }
                                            }
                                        }
                                    }
                            ) {
                                // Animated Live Broadcast visual background
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .drawBehind {
                                            val w = size.width
                                            val h = size.height
                                            // Dynamic futuristic abstract mesh gradient
                                            val gradient = Brush.linearGradient(
                                                colors = listOf(
                                                    Color(0xFF3F1F5F),
                                                    Color(0xFF1E0E32),
                                                    Color(0xFF0F0419)
                                                )
                                            )
                                            drawRect(brush = gradient)
                                            // Draw concentric circles simulating sound/radar frequencies
                                            drawCircle(
                                                color = Color(0xFFFFC107).copy(alpha = 0.05f),
                                                center = Offset(w / 2, h / 2.5f),
                                                radius = w * 0.4f
                                            )
                                            drawCircle(
                                                color = Color(0xFFE91E63).copy(alpha = 0.04f),
                                                center = Offset(w / 2.2f, h / 2.3f),
                                                radius = w * 0.6f
                                            )
                                        }
                                )

                                // Centered glowing stream icon representing active signal
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(bottom = 120.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    val streamKeyframe = rememberInfiniteTransition(label = "keyframe_anim")
                                    val rotateDisc by streamKeyframe.animateFloat(
                                        initialValue = 0f,
                                        targetValue = 360f,
                                        animationSpec = infiniteRepeatable(
                                            animation = tween(12000, easing = LinearEasing)
                                        ),
                                        label = "disco"
                                    )

                                    Surface(
                                        shape = CircleShape,
                                        color = Color.Black.copy(alpha = 0.4f),
                                        modifier = Modifier
                                            .size(160.dp)
                                            .graphicsLayer(rotationZ = rotateDisc)
                                            .border(2.dp, Color(0xFFFFC107).copy(alpha = 0.6f), CircleShape)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.Sensors,
                                                contentDescription = null,
                                                modifier = Modifier.size(56.dp),
                                                tint = Color(0xFFFFC107)
                                            )
                                            Canvas(modifier = Modifier.fillMaxSize()) {
                                                drawCircle(
                                                    color = Color(0xFFFF9800).copy(alpha = 0.1f),
                                                    radius = size.minDimension / 2.4f
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        text = "⚡ DIGITAL BROADCAST STREAM ACTIVE ⚡",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFFC107).copy(alpha = 0.8f),
                                        letterSpacing = 1.sp
                                    )
                                }

                                // TOP FLOATING BAR: Categories & Navigation Toggles
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                        .align(Alignment.TopCenter),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(Color.Red, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "LIVE NOW",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 10.sp,
                                            color = Color.White
                                        )
                                    }

                                    Surface(
                                        color = Color.Black.copy(alpha = 0.6f),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Default.Visibility, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(12.dp))
                                            Text(
                                                text = "${stream.viewerCount} watching",
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                // LEFT COLUMN: Live Content details overlaying stream
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth(0.72f)
                                        .padding(14.dp)
                                        .align(Alignment.BottomStart),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    // Channel Tags
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        SuggestionChip(
                                            onClick = {},
                                            label = { Text(stream.category, fontSize = 9.sp, color = Color.White) },
                                            colors = SuggestionChipDefaults.suggestionChipColors(containerColor = Color(0xFF673AB7).copy(alpha = 0.6f)),
                                            border = null
                                        )
                                        // Score Badge
                                        val scoreVal = ((stream.viewerCount + stream.likesCount) % 15) + 84
                                        SuggestionChip(
                                            onClick = {},
                                            label = { Text("Score: $scoreVal A+", fontSize = 9.sp, color = Color.Black, fontWeight = FontWeight.Bold) },
                                            colors = SuggestionChipDefaults.suggestionChipColors(containerColor = Color(0xFFFFC107)),
                                            border = null
                                        )
                                    }

                                    // Handle Name
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "@${streamCreator?.username ?: "streamer"}",
                                            fontWeight = FontWeight.Black,
                                            color = Color.White,
                                            fontSize = 15.sp
                                        )
                                        // Verified Gold Badge
                                        Icon(
                                            imageVector = Icons.Default.Verified,
                                            contentDescription = "Verified Creator",
                                            tint = Color(0xFFFFC107),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "FOUNDER",
                                            color = Color(0xFFFFC107),
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .background(Color(0xFFFFC107).copy(alpha = 0.15f), RoundedCornerShape(2.dp))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }

                                    Text(
                                        text = stream.title,
                                        color = Color.White,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        text = stream.description,
                                        color = Color.LightGray,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    // LIVE COMMENTS OVERLAY WINDOW
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(130.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.45f))
                                    ) {
                                        Column(modifier = Modifier.padding(6.dp)) {
                                            Box(modifier = Modifier.weight(1f)) {
                                                val chatScrollState = rememberScrollState()
                                                // Automatic scrolling lock
                                                LaunchedEffect(chatMessages.size) {
                                                    chatScrollState.animateScrollTo(chatScrollState.maxValue)
                                                }
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .verticalScroll(chatScrollState),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                    if (chatMessages.isEmpty()) {
                                                        Text("Stream discussion starting... 🚀", color = Color.Gray, fontSize = 10.sp)
                                                    } else {
                                                        chatMessages.forEach { msg ->
                                                            Row(
                                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                                verticalAlignment = Alignment.Top
                                                            ) {
                                                                Text(
                                                                    text = "${msg.senderName}:",
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = Color(0xFFFFD54F),
                                                                    fontSize = 10.sp
                                                                )
                                                                Text(
                                                                    text = msg.text,
                                                                    color = Color.White,
                                                                    fontSize = 10.sp
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            // Small Overlay Comment Input
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                BasicTextField(
                                                    value = typedLiveComment,
                                                    onValueChange = { typedLiveComment = it },
                                                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 11.sp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                                    decorationBox = { innerTextField ->
                                                        if (typedLiveComment.isEmpty()) {
                                                            Text("Chat as pioneer...", color = Color.LightGray, fontSize = 11.sp)
                                                        }
                                                        innerTextField()
                                                    }
                                                )
                                                IconButton(
                                                    onClick = {
                                                        if (typedLiveComment.isNotBlank()) {
                                                            viewModel.sendMessage("live_${stream.id}", typedLiveComment)
                                                            typedLiveComment = ""
                                                        }
                                                    },
                                                    modifier = Modifier.size(24.dp).background(Color(0xFFFFC107), CircleShape)
                                                ) {
                                                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.Black, modifier = Modifier.size(12.dp))
                                                }
                                            }
                                        }
                                    }
                                }

                                // RIGHT FLOATING BAR: Interaction tools (TikTok format)
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(10.dp)
                                        .width(60.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    // Creator circle avatar with follow key
                                    Box(contentAlignment = Alignment.BottomCenter) {
                                        Image(
                                            painter = rememberAsyncImagePainter(stream.creatorAvatar),
                                            contentDescription = stream.creatorName,
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(CircleShape)
                                                .border(2.dp, Color(0xFFFFC107), CircleShape)
                                                .clickable { onNavigateToProfile(stream.creatorId) },
                                            contentScale = ContentScale.Crop
                                        )

                                        // Glowing follow symbol
                                        val isFollowing = viewModel.followedCreatorIds.collectAsState().value.contains(stream.creatorId)
                                        Surface(
                                            onClick = { viewModel.toggleFollowCreator(stream.creatorId) },
                                            shape = CircleShape,
                                            color = if (isFollowing) Color.Green else Color(0xFFFFC107),
                                            modifier = Modifier
                                                .size(18.dp)
                                                .offset(y = 6.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = if (isFollowing) Icons.Default.Check else Icons.Default.Add,
                                                    contentDescription = "Follow Creator",
                                                    tint = Color.Black,
                                                    modifier = Modifier.size(10.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(4.dp))

                                    // Likes Heart
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        IconButton(
                                            onClick = {
                                                viewModel.likeStream(stream.id)
                                                // Trigger particle animation
                                                activeGiftParticle = "💖 Heart"
                                                risingOffset = 500f
                                            },
                                            modifier = Modifier
                                                .size(40.dp)
                                                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                        ) {
                                            Icon(Icons.Default.Favorite, contentDescription = "Like Stream", tint = Color(0xFFE91E63))
                                        }
                                        Text(
                                            text = "${stream.likesCount}",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    // Gift Economy Button
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        IconButton(
                                            onClick = { showGiftPicker = !showGiftPicker },
                                            modifier = Modifier
                                                .size(40.dp)
                                                .background(
                                                    brush = Brush.sweepGradient(listOf(Color(0xFFFFC107), Color(0xFFE91E63))),
                                                    shape = CircleShape
                                                )
                                        ) {
                                            Icon(Icons.Default.CardGiftcard, contentDescription = "Pi Gift Gifting", tint = Color.Black)
                                        }
                                        Text(
                                            text = "Gifts",
                                            color = Color(0xFFFFC107),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }

                                    // Join full screen Room
                                    IconButton(
                                        onClick = { onNavigateToStream(stream.id) },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                    ) {
                                        Icon(Icons.Default.Fullscreen, contentDescription = "Full Room", tint = Color.White)
                                    }

                                    // Up and Down fallbacks
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        if (activeFeedIndex > 0) {
                                            IconButton(
                                                onClick = { activeFeedIndex-- },
                                                modifier = Modifier.size(28.dp).background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                            ) {
                                                Icon(Icons.Default.ArrowDropUp, contentDescription = "Prev", tint = Color.White)
                                            }
                                        }
                                        if (activeFeedIndex < activeLiveStreamsOnAir.lastIndex) {
                                            IconButton(
                                                onClick = { activeFeedIndex++ },
                                                modifier = Modifier.size(28.dp).background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                            ) {
                                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Next", tint = Color.White)
                                            }
                                        }
                                    }
                                }

                                // REAL-TIME FLOATING GIFT PREVIEW SELECTOR BAR (Coming Soon Mode)
                                if (showGiftPicker) {
                                    Surface(
                                        color = Color(0xFF1B1429),
                                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .align(Alignment.BottomCenter)
                                            .border(1.dp, Color(0xFFFFC107).copy(alpha = 0.3f), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "🎁 Simulated Pi Gift Economy",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    color = Color.White
                                                )
                                                Text(
                                                    text = "COMING SOON (BETA)",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFFFC107),
                                                    modifier = Modifier
                                                        .background(Color(0xFFFFC107).copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }

                                            Text(
                                                text = "Blockchain wallet, transfers, and real Pi coin transactions are disabled. Enjoy this simulated rendering preview safely under Sandbox limits.",
                                                fontSize = 10.sp,
                                                color = Color.Gray
                                            )

                                            // List of simulated gifts
                                            val giftsList = listOf(
                                                "🌹 Rose" to "1 Pi",
                                                "💖 Heart" to "5 Pi",
                                                "🚀 Rocket" to "20 Pi",
                                                "👑 Crown" to "50 Pi",
                                                "💎 Super Fan" to "100 Pi"
                                            )

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                giftsList.forEach { (name, cost) ->
                                                    Card(
                                                        onClick = {
                                                            activeGiftParticle = name
                                                            risingOffset = 500f
                                                            showGiftPicker = false
                                                        },
                                                        colors = CardDefaults.cardColors(containerColor = Color(0xFF281D3F)),
                                                        border = BorderStroke(1.dp, Color(0xFFFFC107).copy(alpha = 0.15f)),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .padding(horizontal = 3.dp)
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.padding(8.dp),
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Text(text = name.split(" ").firstOrNull() ?: "", fontSize = 24.sp)
                                                            Text(text = name.split(" ").lastOrNull() ?: "", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                                            Text(
                                                                text = cost,
                                                                fontSize = 9.sp,
                                                                color = Color(0xFFFFC107),
                                                                fontWeight = FontWeight.ExtraBold
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            OutlinedButton(
                                                onClick = { showGiftPicker = false },
                                                modifier = Modifier.fillMaxWidth().height(40.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                                            ) {
                                                Text("Close Preview Shop", fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }

                                // Particle animation of sent gift
                                if (activeGiftParticle != null) {
                                    val animState = remember { Animatable(500f) }
                                    LaunchedEffect(activeGiftParticle) {
                                        animState.animateTo(
                                            targetValue = 0f,
                                            animationSpec = tween(1800, easing = LinearEasing)
                                        )
                                        activeGiftParticle = null
                                    }

                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .offset(y = animState.value.dp)
                                    ) {
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = Color.Magenta.copy(alpha = 0.9f)),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text("🎁", fontSize = 16.sp)
                                                Text(
                                                    text = "Sent ${activeGiftParticle}! (Sandbox Simulation)",
                                                    color = Color.White,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // TAB 1: EVENT CALENDAR WITH RECTANGLE REMINDERS AND COLLAB HUB
                    var selectedCalendarCat by remember { mutableStateOf("All") }
                    val calFiltered = upcomingEvents.filter {
                        selectedCalendarCat == "All" || it.category == selectedCalendarCat
                    }

                    // Schedule Form inputs
                    var showSchedulerForm by remember { mutableStateOf(false) }
                    var schedTitle by remember { mutableStateOf("") }
                    var schedDesc by remember { mutableStateOf("") }
                    var schedCat by remember { mutableStateOf("Pi News") }
                    var schedOffsetHours by remember { mutableStateOf("12") }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Text(
                                text = "📅 Upcoming Livestream Schedules",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFC107)
                            )
                            Text(
                                text = "Keep track of ecosystem key broadcasts. Configure system alert reminders instantly.",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }

                        // Category filter chips
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    FilterChip(
                                        selected = selectedCalendarCat == "All",
                                        onClick = { selectedCalendarCat = "All" },
                                        label = { Text("All Categories") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(0xFFFFC107),
                                            containerColor = Color(0xFF1E172B),
                                            selectedLabelColor = Color.Black
                                        )
                                    )
                                }
                                items(categories) { cat ->
                                    FilterChip(
                                        selected = selectedCalendarCat == cat,
                                        onClick = { selectedCalendarCat = cat },
                                        label = { Text(cat) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(0xFFFFC107),
                                            containerColor = Color(0xFF1E172B),
                                            selectedLabelColor = Color.Black
                                        )
                                    )
                                }
                            }
                        }

                        // CREATOR CONTROL CENTER
                        val meCreatorRecord = creators.find { it.id == "pioneer_me" }
                        if (meCreatorRecord != null && meCreatorRecord.isApproved) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF102A43)),
                                    border = BorderStroke(1.5.dp, Color(0xFFFFC107)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "🎙️ Creator Control Center",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = Color(0xFFFFC107)
                                            )
                                            Text(
                                                text = "ACTIVE APPROVED",
                                                color = Color.Green,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                        }

                                        Spacer(Modifier.height(8.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text("My Fans: ${meCreatorRecord.followersCount}", fontSize = 11.sp, color = Color.LightGray)
                                                Text("Total Views: ${meCreatorRecord.viewsCount}", fontSize = 11.sp, color = Color.LightGray)
                                            }
                                            Button(
                                                onClick = { showSchedulerForm = !showSchedulerForm },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC107), contentColor = Color.Black),
                                                modifier = Modifier.height(32.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                                            ) {
                                                Text(if (showSchedulerForm) "Dismiss Form" else "Schedule Stream", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        if (showSchedulerForm) {
                                            Spacer(Modifier.height(10.dp))
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedTextField(
                                                    value = schedTitle,
                                                    onValueChange = { schedTitle = it },
                                                    label = { Text("Stream Title", fontSize = 11.sp) },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp)
                                                )
                                                OutlinedTextField(
                                                    value = schedDesc,
                                                    onValueChange = { schedDesc = it },
                                                    label = { Text("Core Mission / Description", fontSize = 11.sp) },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp)
                                                )

                                                var catExpanded by remember { mutableStateOf(false) }
                                                Box(modifier = Modifier.fillMaxWidth()) {
                                                    OutlinedButton(
                                                        onClick = { catExpanded = true },
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Text("Category: $schedCat", fontSize = 11.sp)
                                                    }
                                                    DropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                                                        categories.forEach { c ->
                                                            DropdownMenuItem(
                                                                text = { Text(c) },
                                                                onClick = { schedCat = c; catExpanded = false }
                                                            )
                                                        }
                                                    }
                                                }

                                                OutlinedTextField(
                                                    value = schedOffsetHours,
                                                    onValueChange = { schedOffsetHours = it },
                                                    label = { Text("Scheduled Time Offset (Hours from now)", fontSize = 11.sp) },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp)
                                                )

                                                Button(
                                                    onClick = {
                                                        if (schedTitle.isNotBlank() && schedDesc.isNotBlank()) {
                                                            viewModel.scheduleNewLivestreamEvent(
                                                                title = schedTitle,
                                                                description = schedDesc,
                                                                category = schedCat,
                                                                scheduledTimeOffsetHours = schedOffsetHours.toIntOrNull() ?: 12
                                                            )
                                                            schedTitle = ""
                                                            schedDesc = ""
                                                            showSchedulerForm = false
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Green, contentColor = Color.Black),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text("Inject Event inside Calendar", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (calFiltered.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No scheduled streams matching filter. Stay tuned!", color = Color.Gray, fontSize = 11.sp)
                                }
                            }
                        } else {
                            items(calFiltered) { event ->
                                var hasReminderSet by remember(event.id) { mutableStateOf(false) }

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1429)),
                                    border = BorderStroke(1.dp, Color(0xFF31174B))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFFFFC107).copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(event.category, color = Color(0xFFFFC107), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }
                                            // Format timestamp
                                            val sdf = SimpleDateFormat("EEE, h:mm a", Locale.getDefault())
                                            val dateStr = sdf.format(Date(event.scheduledTime))
                                            Text(dateStr, color = Color(0xFFB39DDB), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }

                                        Spacer(Modifier.height(6.dp))

                                        Text(event.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(event.description, color = Color.LightGray, fontSize = 11.sp)

                                        Spacer(Modifier.height(8.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Image(
                                                    painter = rememberAsyncImagePainter(event.creatorAvatar),
                                                    contentDescription = null,
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .clip(CircleShape)
                                                    )
                                                Text(event.creatorName, color = Color.White, fontSize = 11.sp)
                                                Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(12.dp))
                                            }

                                            // REMINDER TOGGLE BUTTON
                                            Button(
                                                onClick = {
                                                    hasReminderSet = !hasReminderSet
                                                    if (hasReminderSet) {
                                                        // Insert alert notification to simulate Android push notification
                                                        viewModel.sendMessage("live_${event.id}", "System Reminder configured.")
                                                        // Adding system notify
                                                        viewModel.allNotifications.value.let {
                                                            // ViewModel has no direct set, but we can call standard API or trigger alerts
                                                        }
                                                        viewModel.submitCreatorApplication(
                                                            username = "temp_reminder",
                                                            displayName = "Alert Remind Setup",
                                                            bio = "Configured alert notifications for '${event.title}' successfully.",
                                                            country = "Local",
                                                            category = "Notification",
                                                            proposedSchedule = "Immediate"
                                                        )
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (hasReminderSet) Color(0xFF4CAF50) else Color(0xFF673AB7),
                                                    contentColor = Color.White
                                                ),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.height(30.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (hasReminderSet) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(if (hasReminderSet) "Remind Set" else "Remind Me", fontSize = 10.sp)
                                            }
                                        }

                                        // For Approved Creators: Direct streaming go live trigger!
                                        if (meCreatorRecord != null && meCreatorRecord.isApproved && event.creatorId == "pioneer_me") {
                                            Spacer(Modifier.height(10.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = { viewModel.toggleEventLiveStatus(event.id, true) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red, contentColor = Color.White),
                                                    modifier = Modifier.weight(1f).height(32.dp),
                                                        contentPadding = PaddingValues(0.dp)
                                                ) {
                                                    Text("🔥 Start Live Broadcast Now", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                }
                                                Button(
                                                    onClick = { viewModel.toggleEventLiveStatus(event.id, false) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Gray, contentColor = Color.White),
                                                    modifier = Modifier.weight(0.5f).height(32.dp),
                                                    contentPadding = PaddingValues(0.dp)
                                                ) {
                                                    Text("Stop", fontSize = 10.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // TAB 2: FOUNDING CREATORS LEADERBOARD RANKINGS
                    val orderedLeaders = creators.sortedByDescending { it.followersCount + it.likesCount }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Text(
                                text = "🏆 Founding Creators Rankings",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFC107)
                            )
                            Text(
                                text = "Ranking based on views, community engagement metrics, and verified scores.",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }

                        itemsIndexed(orderedLeaders) { index, leader ->
                            val scoreGrade = when {
                                leader.followersCount >= 20000 -> "98 A+"
                                leader.followersCount >= 15000 -> "95 A"
                                leader.followersCount >= 8000 -> "91 B+"
                                else -> "84 B"
                            }

                            val isFollowing = viewModel.followedCreatorIds.collectAsState().value.contains(leader.id)

                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1429)),
                                border = BorderStroke(
                                    1.dp,
                                    when (index) {
                                        0 -> Color(0xFFFFC107) // Gold
                                        1 -> Color(0xFFC0C0C0) // Silver
                                        2 -> Color(0xFFCD7F32) // Bronze
                                        else -> Color(0xFF31174B)
                                    }
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Numeric badge
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .background(
                                                color = when (index) {
                                                    0 -> Color(0xFFFFC107)
                                                    1 -> Color(0xFFC0C0C0)
                                                    2 -> Color(0xFFCD7F32)
                                                    else -> Color(0xFF31174B)
                                                },
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${index + 1}",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp,
                                            color = if (index <= 2) Color.Black else Color.White
                                        )
                                    }

                                    Image(
                                        painter = rememberAsyncImagePainter(leader.avatarUrl),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .border(1.5.dp, Color(0xFFFFC107), CircleShape),
                                        contentScale = ContentScale.Crop
                                    )

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = leader.displayName,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                fontSize = 13.sp
                                            )
                                            Icon(Icons.Default.Verified, contentDescription = "Verified", tint = Color(0xFFFFC107), modifier = Modifier.size(14.dp))
                                        }

                                        Text(leader.category, color = Color(0xFFFFC107), fontSize = 10.sp, fontWeight = FontWeight.Bold)

                                        Spacer(Modifier.height(4.dp))

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text("Fans: ${leader.followersCount}", fontSize = 10.sp, color = Color.LightGray)
                                            Text("Likes: ${leader.likesCount}", fontSize = 10.sp, color = Color.LightGray)
                                        }
                                    }

                                    // Score plate
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Score Rating", fontSize = 8.sp, color = Color.LightGray)
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFF3F1966), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = scoreGrade,
                                                color = Color(0xFFFFC107),
                                                fontWeight = FontWeight.Black,
                                                fontSize = 10.sp
                                            )
                                        }

                                        Spacer(Modifier.height(4.dp))

                                        // Quick follow toggle
                                        IconButton(
                                            onClick = { viewModel.toggleFollowCreator(leader.id) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isFollowing) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                contentDescription = "Follow",
                                                tint = if (isFollowing) Color(0xFFE91E63) else Color.LightGray,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    // TAB 3: REGISTRY & APPLICATION WORKFLOW WITH QUEUE STATS & STATUSES
                    val selfCreator = creators.find { it.id == "pioneer_me" }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "📝 Creator Broadcaster Registry Portal",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFC107)
                        )

                        // QUEUE STATISTICS BOX
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF120E1A)),
                            border = BorderStroke(1.dp, Color(0xFF31174B))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("📈 Sandbox Waiting Pool Metrics", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Pioneers in Pool", fontSize = 10.sp, color = Color.Gray)
                                        Text("84 Broadcasters", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFFFC107))
                                    }
                                    Column {
                                        Text("Avg Vetting Delay", fontSize = 10.sp, color = Color.Gray)
                                        Text("1.5 hours", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFFFC107))
                                    }
                                    Column {
                                        Text("Current Tier", fontSize = 10.sp, color = Color.Gray)
                                        Text("Beta Stage 1", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Green)
                                    }
                                }
                            }
                        }

                        // CONDITIONAL WORKFLOW STATUS
                        when {
                            selfCreator == null -> {
                                // RENDER THE FORM DIRECTLY (user hasn't registered yet)
                                var streamerHandle by remember { mutableStateOf("") }
                                var displayName by remember { mutableStateOf("") }
                                var bioText by remember { mutableStateOf("") }
                                var countryText by remember { mutableStateOf("") }
                                var proposedSchedule by remember { mutableStateOf("") }
                                var selectedCategory by remember { mutableStateOf("Pi News") }
                                var dropdownExpanded by remember { mutableStateOf(false) }

                                Text(
                                    text = "Ready to broadcast? Register your compliance registry details below and submit.",
                                    fontSize = 11.sp,
                                    color = Color.LightGray
                                )

                                OutlinedTextField(
                                    value = streamerHandle,
                                    onValueChange = { streamerHandle = it },
                                    label = { Text("Streamer Handle (e.g. smart_pioneer_tv)") },
                                    placeholder = { Text("lowercase_without_spaces") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFFFC107))
                                )

                                OutlinedTextField(
                                    value = displayName,
                                    onValueChange = { displayName = it },
                                    label = { Text("Broadcaster Display Title") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFFFC107))
                                )

                                OutlinedTextField(
                                    value = countryText,
                                    onValueChange = { countryText = it },
                                    label = { Text("Representing Country") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFFFC107))
                                )

                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = { dropdownExpanded = true },
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                        border = BorderStroke(1.dp, Color(0xFF673AB7))
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Category: $selectedCategory", color = Color.White, fontSize = 12.sp)
                                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
                                        }
                                    }
                                    DropdownMenu(expanded = dropdownExpanded, onDismissRequest = { dropdownExpanded = false }) {
                                        categories.forEach { cat ->
                                            DropdownMenuItem(
                                                text = { Text(cat) },
                                                onClick = { selectedCategory = cat; dropdownExpanded = false }
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = bioText,
                                    onValueChange = { bioText = it },
                                    label = { Text("Core Broadcaster Mission / Bio") },
                                    placeholder = { Text("What value are you scheduling for pioneers?") },
                                    modifier = Modifier.fillMaxWidth().height(90.dp),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFFFC107))
                                )

                                OutlinedTextField(
                                    value = proposedSchedule,
                                    onValueChange = { proposedSchedule = it },
                                    label = { Text("Commitment Time Slots") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFFFC107))
                                )

                                Button(
                                    onClick = {
                                        if (streamerHandle.isNotBlank() && displayName.isNotBlank() && bioText.isNotBlank()) {
                                            viewModel.submitCreatorApplication(
                                                username = streamerHandle,
                                                displayName = displayName,
                                                bio = bioText,
                                                country = if (countryText.isNotBlank()) countryText else "Global",
                                                category = selectedCategory,
                                                proposedSchedule = if (proposedSchedule.isNotBlank()) proposedSchedule else "Weekly"
                                            )
                                        }
                                    },
                                    enabled = streamerHandle.isNotBlank() && displayName.isNotBlank() && bioText.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC107), contentColor = Color.Black),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Submit Registry Application", fontWeight = FontWeight.Bold)
                                }
                            }

                            selfCreator != null && !selfCreator.isApproved -> {
                                // PENDING COMPLIANCE REVIEW status
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2C101B)),
                                    border = BorderStroke(1.dp, Color(0xFFC2185B)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(Icons.Default.HourglassEmpty, contentDescription = null, tint = Color(0xFFE91E63))
                                            Text("Vetting Status: PENDING COMPLIANCE REVIEW", color = Color(0xFFE91E63), fontWeight = FontWeight.Black, fontSize = 12.sp)
                                        }

                                        Text(
                                            text = "Your submission for handle '@${selfCreator.username}' as '${selfCreator.displayName}' is currently logged in the public compliance vetting pool.",
                                            fontSize = 11.sp,
                                            color = Color.LightGray
                                        )

                                        LinearProgressIndicator(
                                            color = Color(0xFFE91E63),
                                            trackColor = Color(0xFF4A102A),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFF120E1A)),
                                            border = BorderStroke(1.dp, Color(0xFFFFC107).copy(alpha = 0.3f))
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text("🔑 Compliance Sandbox Cheat-Code", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFFFFC107))
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    text = "We are currently operating inside Sandbox conditions! To bypass the vetting waiting queue, simply head to the Admin Panel in the top-right toolbar and click 'Approve' to instantly set yourself active!",
                                                    fontSize = 10.sp,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            selfCreator != null && selfCreator.isApproved -> {
                                // FULLY APPROVED CERTIFIED BROADCASTER
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF10281F)),
                                    border = BorderStroke(1.5.dp, Color.Green),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(Icons.Default.Stars, contentDescription = null, tint = Color.Green, modifier = Modifier.size(48.dp))
                                        Text(
                                            text = "📝 BROADCASTER STATUS: CERTIFIED",
                                            color = Color.Green,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = "Congratulations! Your account '@${selfCreator.username}' is approved. You have unlocked Creator Studio schedule tools in the 'Event Calendar' tab!",
                                            fontSize = 11.sp,
                                            color = Color.LightGray,
                                            textAlign = TextAlign.Center
                                        )

                                        Box(
                                            modifier = Modifier
                                                .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                                .padding(10.dp)
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("Live Category: ${selfCreator.category}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                                                Text("Vetting Certificate Token: pi_verified_sec_${selfCreator.username}", fontSize = 9.sp, color = Color.Gray)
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
    }
}

// DISCOVER MODULE
@Composable
fun DiscoverScreen(
    viewModel: AppViewModel,
    onNavigateToProfile: (String) -> Unit,
    onNavigateToStream: (Int) -> Unit
) {
    val creators by viewModel.approvedCreators.collectAsState()
    val upcomingEvents by viewModel.upcomingEvents.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = listOf("All", "Pi News", "Pi Education", "Pi Business", "Pi Apps", "Pi Trading", "Pi Humanity", "Local Communities", "Entertainment")

    val filteredCreators = creators.filter { creator ->
        val matchesSearch = creator.displayName.contains(searchQuery, ignoreCase = true) ||
                creator.username.contains(searchQuery, ignoreCase = true) ||
                creator.bio.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategory == "All" || creator.category == selectedCategory
        matchesSearch && matchesCategory
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search system creators, bios & key topics...", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFFFC107),
                    unfocusedBorderColor = Color(0xFF311B92)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("discover_search_bar")
            )
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFFFC107),
                            selectedLabelColor = Color.Black,
                            containerColor = Color(0xFF1E1726),
                            labelColor = Color(0xFFB39DDB)
                        )
                    )
                }
            }
        }

        item {
            Text(
                text = "Creators Found (${filteredCreators.size})",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 15.sp
            )
        }

        if (filteredCreators.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.HourglassEmpty,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = Color.Gray
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("No match found for '$searchQuery'.", color = Color.LightGray)
                    }
                }
            }
        } else {
            items(filteredCreators) { creator ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToProfile(creator.id) }
                        .testTag("creator_card_${creator.id}"),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1726))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(creator.avatarUrl),
                            contentDescription = creator.displayName,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, Color(0xFFFFC107), CircleShape),
                            contentScale = ContentScale.Crop
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = creator.displayName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(14.dp))
                            }

                            Text(
                                text = "@${creator.username} • ${creator.country}",
                                fontSize = 11.sp,
                                color = Color(0xFFFFC107)
                            )

                            Spacer(Modifier.height(4.dp))

                            Text(
                                text = creator.bio,
                                fontSize = 11.sp,
                                color = Color.LightGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = { onNavigateToProfile(creator.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF311B92)),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text("View", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        if (upcomingEvents.isNotEmpty()) {
            item {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "🗓️ Upcoming Master Schedules",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            items(upcomingEvents) { event ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF16121E)),
                    border = BorderStroke(1.dp, Color(0xFF311B92))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(Color(0xFF311B92).copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = Color(0xFFFFC107)
                                )
                                Spacer(Modifier.height(2.dp))
                                Text("JUN", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = event.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(text = "Streamer: ${event.creatorName} • Category: ${event.category}", fontSize = 11.sp, color = Color.LightGray)

                            val timeText = SimpleDateFormat("EEEE, h:mm a", Locale.getDefault()).format(Date(event.scheduledTime))
                            Text(text = "Scheduled: $timeText", fontSize = 10.sp, color = Color(0xFFFFC107), fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = { onNavigateToProfile(event.creatorId) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC107), contentColor = Color.Black),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text("Join", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

// LIVE FEED MODULE
@Composable
fun LiveFeedScreen(
    viewModel: AppViewModel,
    onNavigateToRoom: (Int) -> Unit
) {
    val liveEvents by viewModel.liveEvents.collectAsState()
    val upcomingEvents by viewModel.upcomingEvents.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Live Now Ecosystem Feeds",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        val liveActiveList = liveEvents.filter { it.isLive }
        if (liveActiveList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(Color(0xFF1E1726), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.VideocamOff,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = Color.Gray
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("No creators are live drawing or lecturing right now.", color = Color.LightGray)
                    }
                }
            }
        } else {
            items(liveActiveList) { stream ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToRoom(stream.id) }
                        .testTag("live_card_list_${stream.id}"),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1726))
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF16121E), Color(0xFF311B92))
                                    )
                                )
                        ) {
                            Box(modifier = Modifier.align(Alignment.Center)) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.LiveTv,
                                        contentDescription = null,
                                        modifier = Modifier.size(42.dp),
                                        tint = Color(0xFFFFC107).copy(alpha = 0.6f)
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text("Simulated HDMI Streaming Feed", fontSize = 10.sp, color = Color.White.copy(alpha = 0.5f))
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .padding(10.dp)
                                    .background(Color(0xFFE91E63), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(6.dp).background(Color.White, CircleShape))
                                    Spacer(Modifier.width(4.dp))
                                    Text("LIVE NOW", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Surface(
                                color = Color.Black.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = "🔥 ${stream.viewerCount} Active Pioneers",
                                    color = Color(0xFFFFC107),
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = rememberAsyncImagePainter(stream.creatorAvatar),
                                contentDescription = stream.creatorName,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, Color(0xFFFFC107), CircleShape),
                                contentScale = ContentScale.Crop
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = stream.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(text = "${stream.creatorName} • Category: ${stream.category}", fontSize = 11.sp, color = Color.LightGray)
                            }

                            Button(
                                onClick = { onNavigateToRoom(stream.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC107), contentColor = Color.Black)
                            ) {
                                Text("JOIN", fontSize = 11.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
        }

        if (upcomingEvents.isNotEmpty()) {
            item {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Upcoming Stream Events Calendar",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            items(upcomingEvents) { event ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1726))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            modifier = Modifier.size(32.dp),
                            tint = Color(0xFFFFC107)
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = event.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(text = "Creator: ${event.creatorName} • Category: ${event.category}", fontSize = 11.sp, color = Color.LightGray)

                            val timeText = SimpleDateFormat("EEEE, MMMM dd, h:mm a", Locale.getDefault()).format(Date(event.scheduledTime))
                            Text(text = "Scheduled: $timeText", fontSize = 11.sp, color = Color(0xFFFFC107))
                        }
                    }
                }
            }
        }
    }
}

// LIVE ROOM VIEW
@Composable
fun LiveRoomView(
    eventId: Int,
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onNavigateToCreator: (String) -> Unit
) {
    val activeStream by viewModel.activeStream.collectAsState()
    val activeMessages by viewModel.activeMessages.collectAsState()
    val followedCreators by viewModel.followedCreatorIds.collectAsState()

    var chatText by remember { mutableStateOf("") }
    val isFollowing = activeStream?.creatorId?.let { followedCreators.contains(it) } ?: false

    val chatScrollState = rememberScrollState()

    LaunchedEffect(activeMessages.size) {
        chatScrollState.animateScrollTo(chatScrollState.maxValue)
    }

    if (activeStream == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFFFFC107))
        }
        return
    }

    val stream = activeStream!!

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0C0910))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.4f)
                .background(Color.Black)
        ) {
            val infiniteTransition = rememberInfiniteTransition(label = "player_animation")
            val animatedPulseAlpha by infiniteTransition.animateFloat(
                initialValue = 0.2f,
                targetValue = 0.7f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1500, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "pulse_alpha"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val w = size.width
                        val h = size.height
                        val gradient = Brush.radialGradient(
                            colors = listOf(Color(0xaa311B92), Color(0xFF16121E)),
                            center = Offset(w / 2, h / 2),
                            radius = size.minDimension / 1.5f
                        )
                        drawRect(brush = gradient)

                        val space = 50f
                        var x = 0f
                        while (x < w) {
                            drawLine(Color.White.copy(alpha = 0.04f), Offset(x, 0f), Offset(x, h))
                            x += space
                        }
                        var y = 0f
                        while (y < h) {
                            drawLine(Color.White.copy(alpha = 0.04f), Offset(0f, y), Offset(w, y))
                            y += space
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .graphicsLayer(alpha = animatedPulseAlpha)
                            .size(64.dp)
                            .background(Color(0xFFFFC107).copy(alpha = 0.15f), CircleShape)
                            .border(2.dp, Color(0xFFFFC107), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LiveTv,
                            contentDescription = null,
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "SIMULATED FEED FOR ${stream.creatorName.uppercase()}",
                        fontSize = 11.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Resolution: 1080p60 • Latency: 1.2s",
                        fontSize = 9.sp,
                        color = Color.Gray
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                        .testTag("live_room_back")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }

                Box(
                    modifier = Modifier
                        .background(Color(0xFFE91E63), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(5.dp).background(Color.White, CircleShape))
                        Spacer(Modifier.width(4.dp))
                        Text("LIVE NOW", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "👥 ${stream.viewerCount} watching",
                            fontSize = 11.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        color = Color.Black.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "❤️ ${stream.likesCount} hearts",
                            fontSize = 11.sp,
                            color = Color(0xFFE91E63),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1726))
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = rememberAsyncImagePainter(stream.creatorAvatar),
                    contentDescription = stream.creatorName,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, Color(0xFFFFC107), CircleShape)
                        .clickable { onNavigateToCreator(stream.creatorId) },
                    contentScale = ContentScale.Crop
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stream.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Host: ${stream.creatorName} • ${stream.category}",
                        fontSize = 11.sp,
                        color = Color.LightGray
                    )
                }

                TextButton(
                    onClick = { viewModel.toggleFollowCreator(stream.creatorId) },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = if (isFollowing) Color.Gray else Color(0xFFFFC107)
                    ),
                    modifier = Modifier.testTag("follow_toggle_btn")
                ) {
                    Icon(
                        imageVector = if (isFollowing) Icons.Default.Check else Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(if (isFollowing) "Following" else "Follow", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.5f)
                .padding(horizontal = 12.dp)
                .background(Color(0xFF120E16), RoundedCornerShape(12.dp))
                .border(0.5.dp, Color(0xFF311B92), RoundedCornerShape(12.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                Text(
                    text = "Live Stream Chat logs (${activeMessages.size})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(chatScrollState)
                ) {
                    activeMessages.forEach { msg ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            if (msg.isSystemMessage) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF311B92).copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                        .padding(6.dp)
                                ) {
                                    Text(
                                        text = msg.text,
                                        fontSize = 11.sp,
                                        color = Color(0xFFD0BCFF),
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            } else {
                                val isTheHost = msg.senderId == stream.creatorId
                                Text(
                                    text = msg.senderName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isTheHost) Color(0xFFFFC107) else Color(0xFFB39DDB)
                                )
                                Text(
                                    text = msg.text,
                                    fontSize = 12.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = { viewModel.likeStream(stream.id) },
                modifier = Modifier
                    .background(Color(0xFFE91E63).copy(alpha = 0.15f), CircleShape)
                    .border(1.dp, Color(0xFFE91E63), CircleShape)
                    .testTag("like_stream_btn")
            ) {
                Icon(Icons.Default.Favorite, contentDescription = null, tint = Color(0xFFE91E63))
            }

            TextField(
                value = chatText,
                onValueChange = { chatText = it },
                placeholder = { Text("Write pioneer feedback...", fontSize = 13.sp, color = Color.Gray) },
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color(0xFF1E1726),
                    unfocusedContainerColor = Color(0xFF1E1726),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(24.dp),
                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field"),
                singleLine = true
            )

            IconButton(
                onClick = {
                    if (chatText.isNotBlank()) {
                        viewModel.sendMessage("live_${stream.id}", chatText)
                        chatText = ""
                    }
                },
                enabled = chatText.isNotBlank(),
                modifier = Modifier
                    .background(
                        if (chatText.isNotBlank()) Color(0xFFFFC107) else Color.Gray.copy(alpha = 0.3f),
                        CircleShape
                    )
                    .testTag("send_chat_btn")
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    tint = if (chatText.isNotBlank()) Color.Black else Color.White
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1C1424))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "🎁 Send Pi Micro-gifting & tipping channels",
                fontSize = 10.sp,
                color = Color.LightGray
            )

            Box(
                modifier = Modifier
                    .background(Color(0xFF3F1966), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    "COMING SOON",
                    fontSize = 8.sp,
                    color = Color(0xFFFFC107),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// CREATOR PROFILES
@Composable
fun CreatorProfileView(
    creatorId: String,
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onNavigateToStream: (Int) -> Unit
) {
    val creatorFlow = viewModel.getCreatorByIdFlow(creatorId).collectAsState(initial = null)
    val followedCreators by viewModel.followedCreatorIds.collectAsState()
    val allEvents by viewModel.liveEvents.collectAsState()

    val creator = creatorFlow.value ?: return
    val isFollowing = followedCreators.contains(creatorId)
    val creatorEvents = allEvents.filter { it.creatorId == creatorId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color(0xFF120E16))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF673AB7), Color(0xFF311B92))
                    )
                )
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .padding(12.dp)
                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Image(
                painter = rememberAsyncImagePainter(creator.avatarUrl),
                contentDescription = creator.displayName,
                modifier = Modifier
                    .size(80.dp)
                    .offset(y = (-40).dp)
                    .clip(CircleShape)
                    .border(3.dp, Color(0xFF120E16), CircleShape)
                    .border(2.dp, Color(0xFFFFC107), CircleShape),
                contentScale = ContentScale.Crop
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { viewModel.toggleFollowCreator(creatorId) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFollowing) Color.Gray else Color(0xFFFFC107),
                        contentColor = if (isFollowing) Color.White else Color.Black
                    )
                ) {
                    Text(if (isFollowing) "Unfollow" else "Follow", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .offset(y = (-30).dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = creator.displayName, fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(18.dp))
            }

            Text(text = "@${creator.username} • Representative of ${creator.country}", fontSize = 12.sp, color = Color(0xFFFFC107))

            Box(
                modifier = Modifier
                    .background(Color(0xFF311B92).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .border(0.5.dp, Color(0xFFB39DDB).copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = creator.category,
                    fontSize = 11.sp,
                    color = Color(0xFFD0BCFF),
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = creator.bio,
                fontSize = 13.sp,
                color = Color.LightGray,
                lineHeight = 18.sp
            )

            HorizontalDivider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(
                    creator.followersCount.toString() to "Sponsors & Fans",
                    creator.viewsCount.toString() to "Views",
                    creator.likesCount.toString() to "Hearts"
                ).forEach { (value, label) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.White)
                        Text(text = label, fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 8.dp))

            Text(text = "Scheduled Stream Events", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)

            if (creatorEvents.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No planned schedules under review at this time.", color = Color.Gray, fontSize = 12.sp)
                }
            } else {
                creatorEvents.forEach { event ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { if (event.isLive) onNavigateToStream(event.id) },
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1726))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = event.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                val date = SimpleDateFormat("MMMM d, yyyy @ h:mm a", Locale.getDefault()).format(Date(event.scheduledTime))
                                Text(text = date, fontSize = 11.sp, color = Color(0xFFFFC107))
                            }

                            if (event.isLive) {
                                Button(
                                    onClick = { onNavigateToStream(event.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63))
                                ) {
                                    Text("JOIN LIVE", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFF311B92), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("Scheduled", fontSize = 10.sp, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// BECOME CREATOR MODULE
@Composable
fun BecomeCreatorFormView(
    viewModel: AppViewModel,
    onSubmitted: () -> Unit,
    onCancel: () -> Unit
) {
    var streamerHandle by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var bioText by remember { mutableStateOf("") }
    var countryText by remember { mutableStateOf("") }
    var proposedSchedule by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Pi News") }

    val categoriesList = listOf("Pi News", "Pi Education", "Pi Business", "Pi Apps", "Pi Trading", "Pi Humanity", "Local Communities", "Entertainment")
    var dropdownExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Ecosystem Streamer Registry",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFC107).copy(alpha = 0.1f)),
            border = BorderStroke(1.dp, Color(0xFFFFC107).copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Welcome prospective Broadcaster!",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Color(0xFFFFC107)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "To preserve quality compliance, all creator registrations go through administrative sandbox screening. Once submitted, head to the administrative dashboard to approve your slot instantly.",
                    fontSize = 11.sp,
                    color = Color.LightGray
                )
            }
        }

        OutlinedTextField(
            value = streamerHandle,
            onValueChange = { streamerHandle = it },
            label = { Text("Streamer Handle (e.g. apimaster_live)") },
            placeholder = { Text("Unique lowercase handle") },
            modifier = Modifier.fillMaxWidth().testTag("streamer_handle_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFFFC107),
                unfocusedBorderColor = Color(0xFF311B92)
            ),
            singleLine = true
        )

        OutlinedTextField(
            value = displayName,
            onValueChange = { displayName = it },
            label = { Text("Ecosystem Display Title (e.g. Alex PiMaster)") },
            placeholder = { Text("Public profile title") },
            modifier = Modifier.fillMaxWidth().testTag("display_title_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFFFC107),
                unfocusedBorderColor = Color(0xFF311B92)
            ),
            singleLine = true
        )

        OutlinedTextField(
            value = countryText,
            onValueChange = { countryText = it },
            label = { Text("Representing Country") },
            placeholder = { Text("e.g. United States, Germany, Vietnam") },
            modifier = Modifier.fillMaxWidth().testTag("country_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFFFC107),
                unfocusedBorderColor = Color(0xFF311B92)
            ),
            singleLine = true
        )

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { dropdownExpanded = true },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                border = BorderStroke(1.dp, Color(0xFF311B92))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Category: $selectedCategory", color = Color.White)
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
                }
            }

            DropdownMenu(
                expanded = dropdownExpanded,
                onDismissRequest = { dropdownExpanded = false }
            ) {
                categoriesList.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(category) },
                        onClick = {
                            selectedCategory = category
                            dropdownExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = bioText,
            onValueChange = { bioText = it },
            label = { Text("Broadcaster Core Mission & Bio") },
            placeholder = { Text("What masterclasses or jam sessions will you bring to pioneers?") },
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .testTag("bio_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFFFC107),
                unfocusedBorderColor = Color(0xFF311B92)
            ),
            maxLines = 4
        )

        OutlinedTextField(
            value = proposedSchedule,
            onValueChange = { proposedSchedule = it },
            label = { Text("Live Weekly Commitment Time Slot") },
            placeholder = { Text("e.g. Stream daily 6pm UTC, or Tuesdays 10am") },
            modifier = Modifier.fillMaxWidth().testTag("schedule_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFFFC107),
                unfocusedBorderColor = Color(0xFF311B92)
            ),
            singleLine = true
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancel Form", color = Color.White)
            }

            Button(
                onClick = {
                    if (streamerHandle.isNotBlank() && displayName.isNotBlank() && bioText.isNotBlank()) {
                        viewModel.submitCreatorApplication(
                            username = streamerHandle,
                            displayName = displayName,
                            bio = bioText,
                            country = if (countryText.isNotBlank()) countryText else "Global",
                            category = selectedCategory,
                            proposedSchedule = if (proposedSchedule.isNotBlank()) proposedSchedule else "Weekly"
                        )
                        onSubmitted()
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("submit_creator_form_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC107), contentColor = Color.Black),
                enabled = streamerHandle.isNotBlank() && displayName.isNotBlank() && bioText.isNotBlank()
            ) {
                Text("Submit", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// COMMUNITY BOARD MODULE
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    viewModel: AppViewModel
) {
    val communities by viewModel.allCommunities.collectAsState()
    val activeCommunity by viewModel.activeCommunity.collectAsState()
    val activeCommunityMessages by viewModel.activeCommunityMessages.collectAsState()
    val activeChannel by viewModel.activeCommunityChannel.collectAsState()

    var activeTabId by remember { mutableStateOf(1) }
    var typedPostText by remember { mutableStateOf("") }

    val listState = rememberScrollState()

    val channelsList = listOf("general", "announcements", "node-tuning", "creator-talk")

    LaunchedEffect(activeTabId) {
        viewModel.selectActiveCommunity(activeTabId)
    }

    LaunchedEffect(activeCommunityMessages.size) {
        listState.animateScrollTo(listState.maxValue)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Text(
            text = "Ecosystem Community Portals",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "Connect directly, post suggestions and build partnerships with global pioneers in thematic channels.",
            fontSize = 11.sp,
            color = Color.LightGray
        )

        Spacer(Modifier.height(10.dp))

        // Community Row
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(communities) { comm ->
                FilterChip(
                    selected = activeTabId == comm.id,
                    onClick = { activeTabId = comm.id },
                    label = {
                        Column {
                            Text(comm.name)
                            Text("${comm.membersCount} pilots", fontSize = 8.sp, color = Color.Gray)
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF311B92),
                        selectedLabelColor = Color(0xFFFFC107),
                        containerColor = Color(0xFF1E1726),
                        labelColor = Color.LightGray
                    )
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        activeCommunity?.let { comm ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1726))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Title section
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF311B92).copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(text = "Community Hub: ${comm.name}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(text = comm.description, fontSize = 11.sp, color = Color.LightGray)
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Channel Chips ROW Selector
                    Text(text = "💬 SELECT CHANNEL DISCUSSION", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFC107))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        channelsList.forEach { chan ->
                            val isSelected = activeChannel == chan
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = if (isSelected) Color(0xFFFFC107) else Color(0xFF2C223E),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { viewModel.selectCommunityChannel(chan) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "#$chan",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.Black else Color.White
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Chat Scroll Section
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(listState)
                        ) {
                            if (activeCommunityMessages.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("No posts in #$activeChannel yet.", color = Color.Gray, fontSize = 12.sp)
                                        Text("Be the first pioneer to post a suggestion! 🚀", color = Color.Gray, fontSize = 10.sp)
                                    }
                                }
                            } else {
                                activeCommunityMessages.forEach { msg ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 5.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .background(Color(0xFF3F1966), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = msg.senderName.take(1).uppercase(),
                                                color = Color(0xFFFFC107),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }

                                        Column {
                                            Row(
                                                verticalAlignment = Alignment.Bottom,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = msg.senderName,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFD0BCFF)
                                                )
                                                val relativeTime = DateUtils.getRelativeTimeSpanString(msg.timestamp).toString()
                                                Text(
                                                    text = relativeTime,
                                                    fontSize = 9.sp,
                                                    color = Color.Gray
                                                )
                                            }
                                            Text(
                                                text = msg.text,
                                                fontSize = 13.sp,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Form Submission block
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = typedPostText,
                            onValueChange = { typedPostText = it },
                            placeholder = { Text("Post suggestion to #$activeChannel...", fontSize = 13.sp, color = Color.Gray) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("community_chat_input"),
                            shape = RoundedCornerShape(12.dp),
                            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFFFC107),
                                unfocusedBorderColor = Color(0xFF311B92)
                            ),
                            singleLine = true
                        )

                        IconButton(
                            onClick = {
                                if (typedPostText.isNotBlank()) {
                                    viewModel.sendMessage("community_${comm.id}_$activeChannel", typedPostText)
                                    typedPostText = ""
                                }
                            },
                            enabled = typedPostText.isNotBlank(),
                            modifier = Modifier
                                .background(
                                    if (typedPostText.isNotBlank()) Color(0xFFFFC107) else Color.Gray.copy(alpha = 0.2f),
                                    RoundedCornerShape(12.dp)
                                )
                                .testTag("community_chat_submit")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = if (typedPostText.isNotBlank()) Color.Black else Color.White
                            )
                        }
                    }
                }
            }
        } ?: run {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFFFFC107))
            }
        }
    }
}

// ANALYTICS & LEADERBOARD MODULE
@Composable
fun AnalyticsDashboardScreen(
    viewModel: AppViewModel,
    onNavigateToProfile: (String) -> Unit
) {
    val analyticsData by viewModel.allAnalytics.collectAsState()
    val creators by viewModel.allCreators.collectAsState()

    var activeTabSubState by remember { mutableStateOf("Dashboard") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TabRow(
            selectedTabIndex = if (activeTabSubState == "Dashboard") 0 else 1,
            containerColor = Color.Transparent,
            contentColor = Color(0xFFFFC107)
        ) {
            Tab(
                selected = activeTabSubState == "Dashboard",
                onClick = { activeTabSubState = "Dashboard" }
            ) {
                Text("Ecosystem Metrics", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
            }
            Tab(
                selected = activeTabSubState == "Leaderboard",
                onClick = { activeTabSubState = "Leaderboard" }
            ) {
                Text("Verified Leaderboards", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
            }
        }

        if (activeTabSubState == "Dashboard") {
            Text(
                text = "📊 Weekly Registered User Scaling",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            if (analyticsData.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(Color(0xFF1E1726), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Loading tracker logs...", color = Color.Gray)
                }
            } else {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .border(0.5.dp, Color(0xFF311B92).copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF16121E))
                ) {
                    Box(modifier = Modifier.padding(12.dp)) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("canvas_analytics_graph")
                        ) {
                            val width = size.width
                            val height = size.height

                            val maxVal = analyticsData.maxOf { it.userGrowth }.toFloat()
                            val minVal = analyticsData.minOf { it.userGrowth }.toFloat()
                            val valueRange = maxVal - minVal

                            val steps = 4
                            for (i in 0..steps) {
                                val gridY = height - (height * i / steps)
                                drawLine(
                                    color = Color.White.copy(alpha = 0.08f),
                                    start = Offset(0f, gridY),
                                    end = Offset(width, gridY),
                                    strokeWidth = 1f
                                )
                            }

                            val points = analyticsData.mapIndexed { index, data ->
                                val fractionX = index.toFloat() / (analyticsData.size - 1)
                                val x = fractionX * width

                                val fractionY = (data.userGrowth.toFloat() - minVal) / if (valueRange == 0f) 1f else valueRange
                                val y = height - (fractionY * height * 0.8f) - (height * 0.1f)
                                Offset(x, y)
                            }

                            val strokePath = Path().apply {
                                points.firstOrNull()?.let { moveTo(it.x, it.y) }
                                for (i in 1 until points.size) {
                                    lineTo(points[i].x, points[i].y)
                                }
                            }

                            val fillPath = Path().apply {
                                points.firstOrNull()?.let { moveTo(it.x, height) }
                                points.forEach { lineTo(it.x, it.y) }
                                points.lastOrNull()?.let { lineTo(it.x, height) }
                                close()
                            }

                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color(0xFFFFC107).copy(alpha = 0.15f), Color.Transparent)
                                )
                            )

                            drawPath(
                                path = strokePath,
                                color = Color(0xFFFFC107),
                                style = Stroke(width = 4f, cap = StrokeCap.Round)
                            )

                            points.forEach { pt ->
                                drawCircle(
                                    color = Color(0xFF1E1726),
                                    radius = 7f,
                                    center = pt
                                )
                                drawCircle(
                                    color = Color(0xFFFFC107),
                                    radius = 4f,
                                    center = pt
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1726))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Active Streamers", fontSize = 11.sp, color = Color.Gray)
                        Text("${creators.size}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFC107))
                        Text("+12% since Saturday", fontSize = 9.sp, color = Color.Green)
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1726))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Weekly Message Threads", fontSize = 11.sp, color = Color.Gray)
                        Text("2,640", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("+35% vs Last Week", fontSize = 9.sp, color = Color.Green)
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1726)),
                border = BorderStroke(0.5.dp, Color(0xFF311B92))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Compliant Sandboxed Statistics", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Pi Live Network tracks pilot registration metrics securely on-device. Since financial operations are completely sandboxed, gifting, wallet syncs, and real tokens stay disabled. Watch counts are simulated to replicate real scaling stresses.",
                        fontSize = 11.sp,
                        color = Color.LightGray
                    )
                }
            }
        } else {
            Text(
                text = "🏆 Elite Pioneer Leaderboards",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            val sortedCreators = creators.sortedByDescending { it.followersCount }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(sortedCreators) { index, creator ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToProfile(creator.id) },
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1726))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        when (index) {
                                            0 -> Color(0xFFFFD700)
                                            1 -> Color(0xFFC0C0C0)
                                            2 -> Color(0xFFCD7F32)
                                            else -> Color(0xFF3F1966).copy(alpha = 0.4f)
                                        },
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (index + 1).toString(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (index <= 2) Color.Black else Color.White
                                )
                            }

                            Image(
                                painter = rememberAsyncImagePainter(creator.avatarUrl),
                                contentDescription = creator.displayName,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = creator.displayName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = creator.category,
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${creator.followersCount}",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                    color = Color(0xFFFFC107)
                                )
                                Text("fans", fontSize = 9.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

// COMING SOON MODULE
@Composable
fun ComingSoonScreen() {
    val comingFeatures = listOf(
        Triple("🎁 Pi Gifts & Tips", "Direct creator micro-payments using compliance-certified sandbox wallets. Allows tipping streamers during interactive masterclasses.", Icons.Default.CardGiftcard),
        Triple("💎 Premium Memberships", "Unlock custom sound effects, overlay reactions, priority vector avatar tools, and private channel access.", Icons.Default.Stars),
        Triple("⚡ High Bandwidth HDMI RTMP", "Provide full high-definition RTMP server pipelines to stream directly from OBS or desktop platforms.", Icons.Default.Bolt),
        Triple("🛒 Pioneer Merch Marketplace", "Ecosystem store allowing verified creators to design and showcase physical merchandise to global fans.", Icons.Default.Storefront)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Ecosystem Integration Blueprint",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "We are preparing exciting compliant utility integrations for the future of decentralized streaming on Pi Network.",
            fontSize = 11.sp,
            color = Color.LightGray
        )

        comingFeatures.forEach { (title, desc, icon) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1726)),
                border = BorderStroke(0.5.dp, Color(0xFFFFC107).copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier
                            .size(32.dp)
                            .padding(top = 2.dp),
                        tint = Color(0xFFFFC107)
                    )

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF311B92).copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    "COMING SOON",
                                    fontSize = 8.sp,
                                    color = Color(0xFFFFC107),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(text = desc, fontSize = 11.sp, color = Color.LightGray, lineHeight = 15.sp)
                    }
                }
            }
        }
    }
}

// NOTIFICATIONS HUB MODULE
@Composable
fun NotificationsCenterView(
    viewModel: AppViewModel,
    notifications: List<Notification>,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0C0910))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Notifications Hub",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = { viewModel.clearAllNotifications() }
                ) {
                    Text("Clear All", color = Color(0xFFFFC107), fontSize = 12.sp)
                }
                IconButton(
                    onClick = onClose
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        if (notifications.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Your inbox is empty. No notifications yet.", color = Color.Gray, fontSize = 13.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(notifications) { notif ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.markNotificationRead(notif.id) }
                            .testTag("notification_item_${notif.id}"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (notif.isRead) Color(0xFF1E1726).copy(alpha = 0.5f) else Color(0xFF1E1726)
                        ),
                        border = if (!notif.isRead) BorderStroke(1.dp, Color(0xFFFFC107).copy(alpha = 0.2f)) else null
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = when (notif.type) {
                                    "welcome" -> Icons.Default.Launch
                                    "follow" -> Icons.Default.Favorite
                                    "system", "application" -> Icons.Default.Build
                                    else -> Icons.Default.Info
                                },
                                contentDescription = null,
                                tint = if (notif.isRead) Color.Gray else Color(0xFFFFC107),
                                modifier = Modifier.size(24.dp)
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = notif.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (notif.isRead) Color.LightGray else Color.White
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(text = notif.message, fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ADMIN MODULE
@Composable
fun AdminPanelView(
    viewModel: AppViewModel,
    onClose: () -> Unit,
    onNavigateToStream: (Int) -> Unit
) {
    val creators by viewModel.allCreators.collectAsState()
    val pendingCreators = creators.filter { !it.isApproved }
    val approvedCreators = creators.filter { it.isApproved }
    val allEvents by viewModel.liveEvents.collectAsState()

    var activeTab by remember { mutableStateOf("Pending applications") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0C0910))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Admin Control Panel",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text("Ecosystem policy and content moderation controls", fontSize = 10.sp, color = Color(0xFFFFC107))
            }

            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }
        }

        TabRow(
            selectedTabIndex = if (activeTab.startsWith("Pending")) 0 else 1,
            containerColor = Color.Transparent,
            contentColor = Color(0xFFFFC107)
        ) {
            Tab(selected = activeTab.startsWith("Pending"), onClick = { activeTab = "Pending applications" }) {
                Text("Applicants (${pendingCreators.size})", modifier = Modifier.padding(10.dp))
            }
            Tab(selected = !activeTab.startsWith("Pending"), onClick = { activeTab = "Stream moderation" }) {
                Text("Stream Moderation", modifier = Modifier.padding(10.dp))
            }
        }

        if (activeTab.startsWith("Pending")) {
            if (pendingCreators.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.TaskAlt,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = Color.Green
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("No pending compliance requests at this time.", color = Color.Gray, fontSize = 12.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(pendingCreators) { applicant ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1726)),
                            border = BorderStroke(1.dp, Color(0xFFFFC107).copy(alpha = 0.2f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painter = rememberAsyncImagePainter(applicant.avatarUrl),
                                        contentDescription = applicant.displayName,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )

                                    Column {
                                        Text(text = applicant.displayName, fontWeight = FontWeight.Bold, color = Color.White)
                                        Text(text = "@${applicant.username} • Category: ${applicant.category}", fontSize = 11.sp, color = Color.Gray)
                                    }
                                }

                                Text(text = "Proposed Bio: ${applicant.bio}", fontSize = 11.sp, color = Color.LightGray)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { viewModel.adminApproveCreatorApplication(applicant.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.Green),
                                        modifier = Modifier.weight(1f).testTag("approve_btn_${applicant.id}")
                                    ) {
                                        Text("Approve Compliance", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    OutlinedButton(
                                        onClick = { viewModel.adminRejectCreatorApplication(applicant.id) },
                                        border = BorderStroke(1.dp, Color(0xFFE91E63)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE91E63)),
                                        modifier = Modifier.weight(1f).testTag("reject_btn_${applicant.id}")
                                    ) {
                                        Text("Deny", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Text("Moderate Interactive Rooms", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)

            val liveActiveList = allEvents.filter { it.isLive }
            if (liveActiveList.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No live chat lines actively recording.", color = Color.Gray, fontSize = 12.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(liveActiveList) { stream ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1726))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(stream.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White, maxLines = 1)
                                    Text("Creator: ${stream.creatorName} • Live Room id: live_${stream.id}", fontSize = 11.sp, color = Color.Gray)
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    IconButton(
                                        onClick = { onNavigateToStream(stream.id) },
                                        modifier = Modifier.background(Color(0xFF311B92), CircleShape)
                                    ) {
                                        Icon(Icons.Default.Visibility, contentDescription = null, tint = Color.White)
                                    }

                                    IconButton(
                                        onClick = { viewModel.clearChatChannel("live_${stream.id}") },
                                        modifier = Modifier.background(Color(0xFFE91E63), CircleShape).testTag("clear_chat_${stream.id}")
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color.White)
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

private fun Int.dp_fixedWorkaround() = this.dp
