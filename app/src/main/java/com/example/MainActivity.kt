package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.data.*
import com.example.ui.*
import com.example.ui.components.VideoPlayer
import com.example.ui.theme.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainScreen()
            }
        }
    }
}

enum class NavigationTab(val route: String) {
    HOME("home"),
    SATELLITES("satellites"),
    FAVORITES("favorites"),
    ASSISTANT("assistant")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val viewModel: ChannelViewModel = viewModel()
    
    // UI reactive states
    val categories by viewModel.categories.collectAsState()
    val satellites by viewModel.satellites.collectAsState()
    val favoriteChannels by viewModel.favoriteChannels.collectAsState()
    val channelsList by viewModel.channelsList.collectAsState()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsState()
    val activeStreamUrl by viewModel.activeStreamUrl.collectAsState()
    val selectedChannel by viewModel.selectedChannel.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    
    var currentTab by remember { mutableStateOf(NavigationTab.HOME) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            CustomBottomBar(
                currentTab = currentTab,
                onTabSelected = { 
                    currentTab = it 
                    // Reset selected channel or steam when changing general tabs to prevent layout overlaps
                    if (it != NavigationTab.HOME && it != NavigationTab.SATELLITES) {
                        viewModel.selectChannel(null)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ElegantDarkBackground)
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            // App Core Header Layout
            AppHeader(
                onSearchChanged = { viewModel.setSearchQuery(it) },
                searchQuery = searchQuery,
                showSearch = currentTab == NavigationTab.HOME || currentTab == NavigationTab.SATELLITES,
                currentTabAr = when(currentTab) {
                    NavigationTab.HOME -> "الرئيسية"
                    NavigationTab.SATELLITES -> "ترددات الأقمار"
                    NavigationTab.FAVORITES -> "المفضلة"
                    NavigationTab.ASSISTANT -> "مساعد الترددات الذكي"
                }
            )

            // Live player container at top of stack (if active/playing)
            AnimatedVisibility(
                visible = activeStreamUrl != null && selectedChannel != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                selectedChannel?.let { channel ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ElegantDarkSurface)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                        ) {
                            VideoPlayer(
                                streamUrl = channel.streamUrl,
                                channelName = channel.nameAr,
                                modifier = Modifier.fillMaxSize()
                            )
                            
                            // Absolute Position Close Button
                            IconButton(
                                onClick = { viewModel.selectChannel(null) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                    .size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "إغلاق البث",
                                    tint = Color.White
                                )
                            }
                        }
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = channel.nameAr,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Right
                                )
                                Text(
                                    text = "بث مباشر • ${channel.countryAr}",
                                    color = ElegantDarkTextSecondary,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Right
                                )
                            }
                            
                            IconButton(
                                onClick = { viewModel.toggleFavorite(channel) },
                                modifier = Modifier.testTag("action_stream_favorite")
                            ) {
                                Icon(
                                    imageVector = if (channel.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "أضف للمفضلة",
                                    tint = if (channel.isFavorite) Color.Red else Color.White
                                )
                            }
                        }
                        HorizontalDivider(color = ElegantDarkBorder.copy(alpha = 0.5f))
                    }
                }
            }

            // Central Page Content Loader
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (currentTab) {
                    NavigationTab.HOME -> HomeScreen(
                        viewModel = viewModel,
                        categories = categories,
                        channels = channelsList,
                        selectedCategoryId = selectedCategoryId,
                        onChannelPlayed = { viewModel.selectChannel(it) }
                    )
                    NavigationTab.SATELLITES -> SatellitesScreen(
                        viewModel = viewModel,
                        satellites = satellites,
                        channels = channelsList,
                        onChannelSelected = { viewModel.selectChannel(it) }
                    )
                    NavigationTab.FAVORITES -> FavoritesScreen(
                        viewModel = viewModel,
                        favoriteChannels = favoriteChannels,
                        onChannelPlayed = { viewModel.selectChannel(it) }
                    )
                    NavigationTab.ASSISTANT -> AssistantScreen(
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
fun AppHeader(
    onSearchChanged: (String) -> Unit,
    searchQuery: String,
    showSearch: Boolean,
    currentTabAr: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ElegantDarkBackground)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(ElegantDarkPrimary, Color(0xFF8B5CF6))
                            ),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "الرمز الرئيسي",
                        tint = ElegantDarkSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "سات لايف مباشر",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right
                    )
                    Text(
                        text = currentTabAr,
                        color = ElegantDarkPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Light,
                        textAlign = TextAlign.Right
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ElegantDarkCard)
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "القنوات العالمية",
                    tint = ElegantDarkPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Expanded searchable bar inside header 
        if (showSearch) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChanged,
                placeholder = {
                    Text(
                        text = "ابحث عن قناة، تردد، دولة...",
                        color = ElegantDarkTextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("search_input_field"),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ElegantDarkCard,
                    unfocusedContainerColor = ElegantDarkCard,
                    focusedBorderColor = ElegantDarkPrimary.copy(alpha = 0.8f),
                    unfocusedBorderColor = ElegantDarkBorder.copy(alpha = 0.3f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    textAlign = TextAlign.Right,
                    fontSize = 13.sp
                ),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "بحث",
                        tint = ElegantDarkPrimary
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
            )
        }
    }
}

// Custom Navigation Bar following the design layout
@Composable
fun CustomBottomBar(
    currentTab: NavigationTab,
    onTabSelected: (NavigationTab) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars),
        color = ElegantDarkSurface,
        tonalElevation = 8.dp,
        border = androidx.compose.foundation.BorderStroke(0.5.dp, ElegantDarkBorder.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                tab = NavigationTab.HOME,
                selected = currentTab == NavigationTab.HOME,
                icon = Icons.Default.Home,
                label = "الرئيسية",
                onSelected = onTabSelected
            )
            BottomNavItem(
                tab = NavigationTab.SATELLITES,
                selected = currentTab == NavigationTab.SATELLITES,
                icon = Icons.Default.List,
                label = "الأقمار",
                onSelected = onTabSelected
            )
            BottomNavItem(
                tab = NavigationTab.FAVORITES,
                selected = currentTab == NavigationTab.FAVORITES,
                icon = Icons.Default.Favorite,
                label = "المفضلة",
                onSelected = onTabSelected
            )
            BottomNavItem(
                tab = NavigationTab.ASSISTANT,
                selected = currentTab == NavigationTab.ASSISTANT,
                icon = Icons.Default.Send,
                label = "مساعد الترددات",
                onSelected = onTabSelected
            )
        }
    }
}

@Composable
fun RowScope.BottomNavItem(
    tab: NavigationTab,
    selected: Boolean,
    icon: ImageVector,
    label: String,
    onSelected: (NavigationTab) -> Unit
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onSelected(tab) }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (selected) ElegantDarkPrimary.copy(alpha = 0.15f) else Color.Transparent)
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) ElegantDarkPrimary else ElegantDarkTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                color = if (selected) Color.White else ElegantDarkTextSecondary,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

// HOME TAB SCREEN
@Composable
fun HomeScreen(
    viewModel: ChannelViewModel,
    categories: List<Category>,
    channels: List<Channel>,
    selectedCategoryId: Int?,
    onChannelPlayed: (Channel) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Categories Row
        item {
            Text(
                text = "الفئات والمجالات",
                color = ElegantDarkPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                textAlign = TextAlign.Right
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { category ->
                    val isSelected = selectedCategoryId == category.id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) ElegantDarkPrimary else ElegantDarkCard)
                            .clickable {
                                if (isSelected) viewModel.selectCategory(null)
                                else viewModel.selectCategory(category.id)
                            }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = category.nameAr,
                                color = if (isSelected) ElegantDarkSecondary else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Live now Hero container
        item {
            Text(
                text = "البث المباشر المتاح الآن",
                color = ElegantDarkPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, bottom = 10.dp),
                textAlign = TextAlign.Right
            )
        }

        val liveChannels = channels.filter { it.streamUrl.isNotEmpty() }
        if (liveChannels.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ElegantDarkCard)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📺", fontSize = 32.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "لا توجد قنوات بث مباشر مطابقة في هذه الفئة حالياً.",
                            color = ElegantDarkTextSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(liveChannels) { channel ->
                LiveChannelCard(
                    channel = channel,
                    onPlay = { onChannelPlayed(channel) }
                )
            }
        }

        // Frequencies Highlights
        item {
            Text(
                text = "أبرز باقات القنوات وتردداتها",
                color = ElegantDarkPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, bottom = 10.dp),
                textAlign = TextAlign.Right
            )
        }

        val displayFrequencies = channels.filter { it.streamUrl.isEmpty() }
        if (displayFrequencies.isEmpty() && liveChannels.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("جاري تحميل الترددات...", color = ElegantDarkTextSecondary)
                }
            }
        } else {
            gridItems(displayFrequencies, 2) { channel ->
                HighlightFrequencyCard(
                    channel = channel,
                    onSelect = { onChannelPlayed(channel) }
                )
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun LiveChannelCard(
    channel: Channel,
    onPlay: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .testTag("live_channel_card_${channel.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ElegantDarkCard),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, ElegantDarkBorder.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onPlay() }
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(ElegantDarkPrimary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "تشغيل البث",
                    tint = ElegantDarkSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 16.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = channel.nameAr,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Right
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = "بث مباشر • ${channel.countryAr}",
                        color = ElegantDarkTextSecondary,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(Color.Red, CircleShape)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ElegantDarkSurface),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = channel.logoUrl,
                    contentDescription = channel.nameAr,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun HighlightFrequencyCard(
    channel: Channel,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp)
            .clickable { onSelect() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ElegantDarkSurface),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, ElegantDarkBorder.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.End
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ElegantDarkCard)
                    .align(Alignment.Start),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = channel.logoUrl,
                    contentDescription = channel.nameAr,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = channel.nameAr,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Right
            )
            Text(
                text = channel.countryAr,
                color = ElegantDarkTextSecondary,
                fontSize = 10.sp,
                modifier = Modifier.padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "عرض التردد",
                    color = ElegantDarkPrimary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "قمر صناعي",
                    tint = ElegantDarkPrimary.copy(alpha = 0.5f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

// SATELLITE TABS SCREEN
@Composable
fun SatellitesScreen(
    viewModel: ChannelViewModel,
    satellites: List<Satellite>,
    channels: List<Channel>,
    onChannelSelected: (Channel) -> Unit
) {
    var selectedSatelliteId by remember { mutableStateOf(1) } // Default to Nilesat
    val frequencies by viewModel.currentChannelFrequencies.collectAsState()
    val selectedChannel by viewModel.selectedChannel.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        // Satellite Switcher Row
        ScrollableTabRow(
            selectedTabIndex = selectedSatelliteId - 1,
            containerColor = ElegantDarkBackground,
            contentColor = ElegantDarkPrimary,
            edgePadding = 16.dp,
            divider = { HorizontalDivider(color = ElegantDarkBorder.copy(alpha = 0.1f)) }
        ) {
            satellites.forEach { sat ->
                Tab(
                    selected = selectedSatelliteId == sat.id,
                    onClick = { selectedSatelliteId = sat.id },
                    text = {
                        Text(
                            text = sat.name.substringBefore(" "),
                            fontSize = 13.sp,
                            fontWeight = if (selectedSatelliteId == sat.id) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        // Channels & Frequencies List
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            item {
                Text(
                    text = "جميع قنوات مدار القمر الصناعي",
                    color = ElegantDarkPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    textAlign = TextAlign.Right
                )
            }

            items(channels) { channel ->
                var isExpanded by remember { mutableStateOf(false) }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ElegantDarkCard),
                    border = androidx.compose.foundation.BorderStroke(
                        0.5.dp, 
                        if (isExpanded) ElegantDarkPrimary.copy(alpha = 0.5f) else ElegantDarkBorder.copy(alpha = 0.2f)
                    )
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    isExpanded = !isExpanded
                                    viewModel.selectChannel(if (isExpanded) channel else null)
                                }
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = "قائمة",
                                tint = ElegantDarkTextSecondary
                            )

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = channel.nameAr,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Right
                                )
                                Text(
                                    text = "الدولة: ${channel.countryAr}",
                                    color = ElegantDarkTextSecondary,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ElegantDarkSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = channel.logoUrl,
                                    contentDescription = channel.nameAr,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        // Expanded frequency visual statistics
                        AnimatedVisibility(
                            visible = isExpanded && selectedChannel?.id == channel.id,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            val activeFreqs = frequencies.filter { it.satelliteId == selectedSatelliteId }
                            
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(ElegantDarkSurface)
                                    .padding(14.dp)
                            ) {
                                if (activeFreqs.isEmpty()) {
                                    Text(
                                        text = "لا تتوفر تفاصيل ترددات لهذا القمر حالياً.",
                                        color = ElegantDarkTextSecondary,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                } else {
                                    activeFreqs.forEach { freq ->
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(ElegantDarkCard.copy(alpha = 0.4f))
                                                .padding(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                IconButton(
                                                    onClick = { viewModel.toggleFrequencyFavorite(freq.id) },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (freq.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                                        contentDescription = "تفضيل التردد",
                                                        tint = if (freq.isFavorite) Color(0xFFFFD700) else ElegantDarkTextSecondary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                
                                                Row(
                                                    modifier = Modifier.weight(1f),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = freq.quality,
                                                        color = ElegantDarkPrimary,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp
                                                    )
                                                    Text(
                                                        text = "الترميز: ${freq.symbolRate}",
                                                        color = Color.White,
                                                        fontSize = 12.sp
                                                    )
                                                    Text(
                                                        text = "${freq.frequencyValue} ${freq.polarization}",
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 4.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "التشفير: ${freq.encryption}",
                                                    color = ElegantDarkTextSecondary,
                                                    fontSize = 11.sp
                                                )
                                                Text(
                                                    text = "تصحيح الخطأ: ${freq.fec}",
                                                    color = ElegantDarkTextSecondary,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    if (channel.streamUrl.isNotEmpty()) {
                                        Button(
                                            onClick = { onChannelSelected(channel) },
                                            colors = ButtonDefaults.buttonColors(containerColor = ElegantDarkPrimary),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.padding(end = 8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = "تشغيل",
                                                tint = ElegantDarkSecondary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("تشغيل مباشر", color = ElegantDarkSecondary, fontSize = 11.sp)
                                        }
                                    }
                                    
                                    OutlinedButton(
                                        onClick = { viewModel.toggleFavorite(channel) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, ElegantDarkBorder)
                                    ) {
                                        Icon(
                                            imageVector = if (channel.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "حفظ",
                                            tint = if (channel.isFavorite) Color.Red else Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (channel.isFavorite) "المفضلة" else "أضف للمفضلة", fontSize = 11.sp)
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

// FAVORITES TAB SCREEN
@Composable
fun FavoritesScreen(
    viewModel: ChannelViewModel,
    favoriteChannels: List<Channel>,
    onChannelPlayed: (Channel) -> Unit
) {
    val favoriteFrequencies by viewModel.favoriteFrequencies.collectAsState()
    var selectedSubTab by remember { mutableStateOf(0) } // 0 = Channels, 1 = Frequencies

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Sub Tabs Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ElegantDarkCard)
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selectedSubTab == 1) ElegantDarkPrimary else Color.Transparent)
                    .clickable { selectedSubTab = 1 }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "الترددات المفضلة",
                    color = if (selectedSubTab == 1) ElegantDarkSecondary else Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selectedSubTab == 0) ElegantDarkPrimary else Color.Transparent)
                    .clickable { selectedSubTab = 0 }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "القنوات المفضلة",
                    color = if (selectedSubTab == 0) ElegantDarkSecondary else Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (selectedSubTab == 0) {
            // Favorite Channels list
            if (favoriteChannels.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "⭐",
                            fontSize = 36.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "لم تقم بإضافة قنوات إلى المفضلة حتى الآن.",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "اضغط على علامة القلب في بطاقة القناة لحفظها هنا لمشاهدتها في أي وقت.",
                            color = ElegantDarkTextSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .padding(top = 4.dp)
                        )
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(favoriteChannels) { channel ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ElegantDarkCard),
                            border = androidx.compose.foundation.BorderStroke(0.5.dp, ElegantDarkBorder.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { viewModel.toggleFavorite(channel) },
                                        modifier = Modifier.testTag("favorite_toggle_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "حذف من المفضلة",
                                            tint = Color(0xFFFFB4AB)
                                        )
                                    }
                                    if (channel.streamUrl.isNotEmpty()) {
                                        IconButton(onClick = { onChannelPlayed(channel) }) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = "تشغيل",
                                                tint = ElegantDarkPrimary,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 12.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        text = channel.nameAr,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Right
                                    )
                                    Text(
                                        text = "باقة: ${channel.countryAr}",
                                        color = ElegantDarkTextSecondary,
                                        fontSize = 11.sp,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ElegantDarkSurface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AsyncImage(
                                        model = channel.logoUrl,
                                        contentDescription = channel.nameAr,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Favorite Frequencies List panel
            if (favoriteFrequencies.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "📡",
                            fontSize = 36.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "لم تقم بحفظ أي ترددات مفضلة حتى الآن.",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "اضغط على أيقونة النجمة بجانب الترددات في علامة تبويب الأقمار الصناعية لحفظها والوصول إليها بسرعة هنا.",
                            color = ElegantDarkTextSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .padding(top = 4.dp)
                        )
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(favoriteFrequencies) { freq ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .testTag("favorite_frequency_card_${freq.id}"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ElegantDarkCard),
                            border = androidx.compose.foundation.BorderStroke(0.5.dp, ElegantDarkBorder.copy(alpha = 0.3f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { viewModel.toggleFrequencyFavorite(freq.id) },
                                        modifier = Modifier.testTag("delete_freq_btn_${freq.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "حذف من الترددات المفضلة",
                                            tint = Color(0xFFFFB4AB)
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f).padding(end = 12.dp),
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Text(
                                            text = freq.channelNameAr,
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Right
                                        )
                                        Text(
                                            text = freq.satelliteValue,
                                            color = ElegantDarkPrimary,
                                            fontSize = 11.sp,
                                            textAlign = TextAlign.Right,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(ElegantDarkSurface),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AsyncImage(
                                            model = freq.channelLogoUrl,
                                            contentDescription = freq.channelNameAr,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(color = ElegantDarkBorder.copy(alpha = 0.2f))
                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = freq.quality,
                                        color = ElegantDarkPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = "الترميز: ${freq.symbolRate}",
                                        color = Color.White,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = "${freq.frequencyValue} ${freq.polarization}",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "التشفير: ${freq.encryption}",
                                        color = ElegantDarkTextSecondary,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = "تصحيح الخطأ: ${freq.fec}",
                                        color = ElegantDarkTextSecondary,
                                        fontSize = 11.sp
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

// SAT-AI ASSISTANT TAB SCREEN (Powered by Gemini API)
@Composable
fun AssistantScreen(
    viewModel: ChannelViewModel
) {
    val chatMessages by viewModel.chatMessages.collectAsState()
    val chatLoading by viewModel.chatLoading.collectAsState()
    var rawText by remember { mutableStateOf("") }
    
    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    // Auto-scroll on new message
    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            lazyListState.animateScrollToItem(chatMessages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // AI Advice Header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = ElegantDarkSurface),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, ElegantDarkPrimary.copy(alpha = 0.3f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "مساعد الترددات بالذكاء الاصطناعي",
                        color = ElegantDarkPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "اسأل عن ترددات أي قنوات جديدة أو تعديل ضبط طبق الرسيفر.",
                        color = ElegantDarkTextSecondary,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Right
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text("✨", fontSize = 24.sp)
            }
        }

        // Suggestions Pills row
        val suggestions = listOf(
            "تردد قناة سبيستون",
            "تردد قنوات الجزيرة الجديدة",
            "كيفية استقبال نايل سات",
            "تردد قنوات الأطفال 2024"
        )
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(suggestions) { keyword ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(ElegantDarkCard)
                        .border(0.5.dp, ElegantDarkBorder.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .clickable {
                            rawText = keyword
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = keyword,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
            }
        }

        // Chat messages log
        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(chatMessages) { message ->
                ChatBubble(message)
            }
            if (chatLoading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ElegantDarkSurface),
                            modifier = Modifier.padding(end = 40.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    color = ElegantDarkPrimary,
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "جاري تجميع الترددات...",
                                    color = ElegantDarkTextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Input chat field bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(ElegantDarkPrimary)
                    .clickable {
                        if (rawText.trim().isNotEmpty()) {
                            viewModel.sendMessageToAI(rawText)
                            rawText = ""
                            keyboardController?.hide()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "إرسال",
                    tint = ElegantDarkSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            OutlinedTextField(
                value = rawText,
                onValueChange = { rawText = it },
                placeholder = {
                    Text(
                        text = "اسأل الذكاء الاصطناعي...",
                        color = ElegantDarkTextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ElegantDarkCard,
                    unfocusedContainerColor = ElegantDarkCard,
                    focusedBorderColor = ElegantDarkPrimary.copy(alpha = 0.8f),
                    unfocusedBorderColor = ElegantDarkBorder.copy(alpha = 0.3f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    textAlign = TextAlign.Right,
                    fontSize = 13.sp
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (rawText.trim().isNotEmpty()) {
                        viewModel.sendMessageToAI(rawText)
                        rawText = ""
                        keyboardController?.hide()
                    }
                })
            )
        }

        // Security warning required for Option B (REST AI prototype) by the gemini-api skill
        Text(
            text = "تنبيه أمان نموذج أولى: يتم تشغيل المساعد عبر خوادم تجريبية. لا تشارك أي بيانات حساسة.",
            color = ElegantDarkTextSecondary.copy(alpha = 0.6f),
            fontSize = 9.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp)
        )
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val isUser = message.isUser
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Card(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) ElegantDarkPrimary else ElegantDarkCard
            ),
            modifier = Modifier.padding(
                start = if (isUser) 40.dp else 0.dp,
                end = if (isUser) 0.dp else 40.dp
            )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = message.text,
                    color = if (isUser) ElegantDarkSecondary else Color.White,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// Helper to allow custom grid items inside lazy lists
fun <T> LazyListScope.gridItems(
    data: List<T>,
    columnCount: Int,
    itemContent: @Composable (T) -> Unit
) {
    val rows = data.chunked(columnCount)
    items(rows) { rowItems ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (item in rowItems) {
                Box(modifier = Modifier.weight(1f)) {
                    itemContent(item)
                }
            }
            if (rowItems.size < columnCount) {
                for (i in 0 until (columnCount - rowItems.size)) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
