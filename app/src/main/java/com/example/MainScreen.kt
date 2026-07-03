package com.example

import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.PhonelinkSetup
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.CheckCircle
import coil.compose.AsyncImage
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HadraBlack
import com.example.ui.theme.HadraCharcoal
import com.example.ui.theme.HadraDarkGreen
import com.example.ui.theme.HadraEmerald
import com.example.ui.theme.HadraGold
import com.example.ui.theme.HadraGoldLight
import com.example.ui.theme.HadraGray
import com.example.ui.theme.HadraIvory
import com.example.ui.theme.HadraMint
import com.example.ui.theme.HadraSilver
import com.example.ui.theme.HadraSufiOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: ArchiveViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val selectedWork by viewModel.selectedWork.collectAsState()
    val activeVerseIndex by viewModel.activeVerseIndex.collectAsState()
    val isMeditationMode by viewModel.isMeditationMode.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val loopLimit by viewModel.memorizationLoopLimit.collectAsState()
    val currentLoop by viewModel.currentLoopCount.collectAsState()
    val playbackProgress by viewModel.playbackProgress.collectAsState()
    val aiState by viewModel.aiState.collectAsState()
    val bookmarks by viewModel.bookmarks.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val customApiKey by viewModel.customApiKey.collectAsState()

    var activeTab by remember { mutableStateOf(0) }
    val tabs = listOf("17 Canonical Works", "Interactive Reader", "EHMS AI Engine", "My Daara")

    if (currentUser == null) {
        AuthScreen(viewModel = viewModel)
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                Column {
                    SufiHeroBanner(currentUser = currentUser, onLogout = viewModel::logout)
                    TabRow(
                        selectedTabIndex = activeTab,
                        containerColor = HadraDarkGreen,
                        contentColor = HadraGold,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                                color = HadraGold
                            )
                        }
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = activeTab == index,
                                onClick = { activeTab = index },
                                text = {
                                    Text(
                                        text = title,
                                        fontSize = 12.sp,
                                        fontWeight = if (activeTab == index) FontWeight.Bold else FontWeight.Normal,
                                        color = if (activeTab == index) HadraGold else HadraSilver
                                    )
                                },
                                modifier = Modifier.testTag("tab_$index")
                            )
                        }
                    }
                }
            },
            containerColor = HadraBlack
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(HadraBlack)
            ) {
                when (activeTab) {
                    0 -> WorksTab(
                        searchQuery = searchQuery,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onWorkSelected = { work ->
                            viewModel.selectWork(work)
                            activeTab = 1 // Navigate to reader
                        }
                    )
                    1 -> ReaderTab(
                        work = selectedWork,
                        activeVerseIndex = activeVerseIndex,
                        isMeditationMode = isMeditationMode,
                        isPlaying = isPlaying,
                        loopLimit = loopLimit,
                        currentLoop = currentLoop,
                        playbackProgress = playbackProgress,
                        onVerseSelected = viewModel::selectVerse,
                        onToggleMeditation = viewModel::toggleMeditationMode,
                        onTogglePlayback = viewModel::togglePlayback,
                        onUpdateLoopLimit = viewModel::updateLoopLimit,
                        isBookmarked = { verseIndex -> viewModel.isVerseBookmarked(selectedWork.index, verseIndex) },
                        onToggleBookmark = { verseIndex -> 
                            viewModel.toggleBookmark(
                                selectedWork.index,
                                verseIndex,
                                "Studying stanza ${verseIndex} of ${selectedWork.titleTransliteration}"
                            )
                        },
                        getBookmarkNotes = { verseIndex -> viewModel.getBookmarkNotes(selectedWork.index, verseIndex) },
                        onSaveNotes = { verseIndex, notes -> viewModel.saveBookmarkNotes(selectedWork.index, verseIndex, notes) },
                        onPreviousVerse = viewModel::selectPreviousVerse,
                        onNextVerse = viewModel::selectNextVerse
                    )
                    2 -> AiEngineTab(
                        aiState = aiState,
                        customApiKey = customApiKey,
                        onApiKeyChange = viewModel::updateCustomApiKey,
                        onQuery = viewModel::queryAiEngine,
                        onClear = viewModel::clearAiState,
                        onInjectWork = { work ->
                            viewModel.selectWork(work)
                            activeTab = 1 // Switch to reader to view injected work
                        }
                    )
                    3 -> DaaraTab(
                        currentUser = currentUser,
                        bookmarks = bookmarks,
                        sessions = sessions,
                        onNavigateToBookmark = { workIndex, verseIndex ->
                            val work = CorpusData.getWorkByIndex(workIndex)
                            if (work != null) {
                                viewModel.selectWork(work)
                                viewModel.selectVerse(verseIndex)
                                activeTab = 1 // Switch to Reader
                            }
                        },
                        onLogout = viewModel::logout
                    )
                }
            }
        }
    }
}

// --- Visual Header (Sufi Canvas Drawing) ---

@Composable
fun SufiHeroBanner(currentUser: User?, onLogout: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(115.dp)
            .background(
                Brush.verticalGradient(
                    colors = listOf(HadraDarkGreen, HadraBlack)
                )
            )
    ) {
        // Draw elegant Islamic dome outlines on a beautiful Canvas background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Left dome arch
            val pathLeft = Path().apply {
                moveTo(0f, height)
                quadraticTo(width * 0.15f, height * 0.8f, width * 0.25f, height * 0.3f)
                quadraticTo(width * 0.35f, height * 0.1f, width * 0.5f, 0f)
                quadraticTo(width * 0.65f, height * 0.1f, width * 0.75f, height * 0.3f)
                quadraticTo(width * 0.85f, height * 0.8f, width, height)
                close()
            }
            drawPath(
                path = pathLeft,
                color = HadraEmerald.copy(alpha = 0.25f)
            )

            // Golden ornamental arch line
            val pathLine = Path().apply {
                moveTo(0f, height * 0.9f)
                quadraticTo(width * 0.25f, height * 0.7f, width * 0.5f, height * 0.15f)
                quadraticTo(width * 0.75f, height * 0.7f, width, height * 0.9f)
            }
            drawPath(
                path = pathLine,
                color = HadraGold.copy(alpha = 0.2f),
                style = Stroke(width = 3.dp.toPx())
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                AsyncImage(
                    model = R.drawable.img_app_icon_1782969080341,
                    contentDescription = "Spiritual Logo",
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.5.dp, HadraGold, RoundedCornerShape(8.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "EL HAJJ MALICK SY",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        color = HadraGoldLight
                    )
                    Text(
                        text = "Digital Archive AI Engine (EHMS)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.5.sp,
                        color = HadraSilver
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Tivaouane University Academic Edition",
                        fontSize = 10.sp,
                        fontStyle = FontStyle.Italic,
                        color = HadraGray
                    )
                }
            }

            if (currentUser != null) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(HadraEmerald.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = HadraGold,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = currentUser.email.split("@").firstOrNull() ?: currentUser.email,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = HadraIvory,
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("logout_header_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Log Out",
                            tint = Color(0xFFEF5350),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

// --- TAB 1: 17 Works List ---

@Composable
fun WorksTab(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onWorkSelected: (Work) -> Unit
) {
    val filteredWorks = remember(searchQuery) {
        CorpusData.works.filter {
            it.titleTransliteration.contains(searchQuery, ignoreCase = true) ||
                    it.titleArabic.contains(searchQuery) ||
                    it.theologicalCategory.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search the 17 Canonical Works...", color = HadraGray, fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = HadraGold) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_field"),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = HadraIvory,
                unfocusedTextColor = HadraIvory,
                focusedBorderColor = HadraGold,
                unfocusedBorderColor = HadraEmerald,
                focusedContainerColor = HadraCharcoal,
                unfocusedContainerColor = HadraCharcoal
            ),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "The 17 Canonical Manuscripts",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = HadraGoldLight,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            items(filteredWorks) { work ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onWorkSelected(work) }
                        .testTag("work_item_${work.index}"),
                    colors = CardDefaults.cardColors(containerColor = HadraCharcoal),
                    border = BorderStroke(1.dp, HadraEmerald.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Index Circle
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(HadraEmerald),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = work.index.toString(),
                                color = HadraGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = work.titleTransliteration,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HadraIvory
                                )
                                Text(
                                    text = work.titleArabic,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HadraGold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = work.theologicalCategory,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = HadraMint
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = work.description,
                                fontSize = 12.sp,
                                color = HadraSilver,
                                maxLines = 2,
                                lineHeight = 16.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Icon(
                            imageVector = Icons.Default.KeyboardArrowRight,
                            contentDescription = "Read",
                            tint = HadraGoldLight
                        )
                    }
                }
            }
        }
    }
}

// --- TAB 2: Interactive Reader Tab ---

@Composable
fun ReaderTab(
    work: Work,
    activeVerseIndex: Int?,
    isMeditationMode: Boolean,
    isPlaying: Boolean,
    loopLimit: Int,
    currentLoop: Int,
    playbackProgress: Float,
    onVerseSelected: (Int) -> Unit,
    onToggleMeditation: () -> Unit,
    onTogglePlayback: () -> Unit,
    onUpdateLoopLimit: (Int) -> Unit,
    isBookmarked: (Int) -> Boolean,
    onToggleBookmark: (Int) -> Unit,
    getBookmarkNotes: (Int) -> String,
    onSaveNotes: (Int, String) -> Unit,
    onPreviousVerse: () -> Unit,
    onNextVerse: () -> Unit
) {
    val listState = rememberLazyListState()

    // Scroll active verse into view dynamically
    LaunchedEffect(activeVerseIndex) {
        if (activeVerseIndex != null) {
            val index = work.verses.indexOfFirst { it.verseIndex == activeVerseIndex }
            if (index >= 0) {
                listState.animateScrollToItem(index)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Work Header details
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = HadraCharcoal),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "WORK #${work.index}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = HadraMint,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = work.titleTransliteration,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = HadraGold
                        )
                    }
                    Text(
                        text = work.titleArabic,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = HadraIvory
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = work.theologicalCategory,
                    fontSize = 12.sp,
                    color = HadraSilver,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = work.oralTradition.chantedStyleReference + " • " + work.oralTradition.singingMelodyAirDescription,
                    fontSize = 10.sp,
                    fontStyle = FontStyle.Italic,
                    color = HadraGray
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Reader Controls Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Meditation Mode Toggle
            Button(
                onClick = onToggleMeditation,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isMeditationMode) HadraSufiOrange else HadraEmerald
                ),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.testTag("meditation_toggle")
            ) {
                Icon(
                    imageVector = if (isMeditationMode) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = "Meditation",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isMeditationMode) "Meditation Active" else "Meditation Mode",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = HadraIvory
                )
            }

            // Playback Actions (Memorization Loop Controls)
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Loop counter selector
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(HadraCharcoal, RoundedCornerShape(20.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Loop,
                        contentDescription = "Loops",
                        tint = HadraGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Repeat: ${loopLimit}x",
                        fontSize = 11.sp,
                        color = HadraIvory,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                        onClick = { onUpdateLoopLimit(if (loopLimit >= 5) 1 else loopLimit + 1) },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Cycle loops",
                            tint = HadraGold,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Play / Pause FAB
                IconButton(
                    onClick = onTogglePlayback,
                    modifier = Modifier
                        .size(38.dp)
                        .background(HadraGold, CircleShape)
                        .testTag("play_pause_button")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play Control",
                        tint = HadraBlack,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Play progress indicator
        if (isPlaying) {
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = HadraEmerald.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Loop,
                            contentDescription = "Loop countdown",
                            tint = HadraGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Chanting Loop $currentLoop of $loopLimit",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = HadraGoldLight
                        )
                    }
                    // Simple simulated wave lines
                    Row {
                        repeat(5) { wave ->
                            val heightFactor = if (wave % 2 == 0) playbackProgress else (1f - playbackProgress)
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 1.5.dp)
                                    .width(3.dp)
                                    .height((8.dp.value * heightFactor).dp.coerceIn(3.dp, 12.dp))
                                    .background(HadraGold, RoundedCornerShape(1.dp))
                            )
                        }
                    }
                }
            }
        }

        if (work.verses.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = HadraCharcoal),
                border = BorderStroke(1.dp, HadraGold.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val currentPos = work.verses.indexOfFirst { it.verseIndex == activeVerseIndex }
                    val hasPrevious = currentPos > 0
                    val hasNext = currentPos >= 0 && currentPos < work.verses.size - 1

                    IconButton(
                        onClick = onPreviousVerse,
                        enabled = hasPrevious,
                        modifier = Modifier.testTag("prev_verse_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowLeft,
                            contentDescription = "Previous Verse",
                            tint = if (hasPrevious) HadraGold else HadraGray
                        )
                    }

                    Text(
                        text = "Verse ${if (currentPos >= 0) currentPos + 1 else 1} of ${work.verses.size}",
                        color = HadraIvory,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    IconButton(
                        onClick = onNextVerse,
                        enabled = hasNext,
                        modifier = Modifier.testTag("next_verse_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowRight,
                            contentDescription = "Next Verse",
                            tint = if (hasNext) HadraGold else HadraGray
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Empty Stanzas Notice
        if (work.verses.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = "Empty",
                        tint = HadraGray,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Manuscript Text Unloaded",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = HadraIvory
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "To generate or retrieve synchronized multi-layered verses, use the EHMS AI Engine tab to query our Tivaouane scholarly dataset.",
                        fontSize = 12.sp,
                        color = HadraSilver,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // Verses list
            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(work.verses) { verse ->
                    val isActive = activeVerseIndex == verse.verseIndex
                    VerseCard(
                        verse = verse,
                        isActive = isActive,
                        isMeditationMode = isMeditationMode,
                        isBookmarked = isBookmarked(verse.verseIndex),
                        onSelect = { onVerseSelected(verse.verseIndex) },
                        onToggleBookmark = { onToggleBookmark(verse.verseIndex) },
                        bookmarkNotes = getBookmarkNotes(verse.verseIndex),
                        onSaveNotes = { notes -> onSaveNotes(verse.verseIndex, notes) }
                    )
                }
            }
        }
    }
}

// --- Card representing an individual Verse ---

@Composable
fun VerseCard(
    verse: Verse,
    isActive: Boolean,
    isMeditationMode: Boolean,
    isBookmarked: Boolean,
    onSelect: () -> Unit,
    onToggleBookmark: () -> Unit,
    bookmarkNotes: String,
    onSaveNotes: (String) -> Unit
) {
    var showNotesEditor by remember { mutableStateOf(false) }
    var notesText by remember { mutableStateOf(bookmarkNotes) }

    val activeBorderColor = if (isActive) HadraGold else HadraEmerald.copy(alpha = 0.3f)
    val activeBgColor = if (isActive) HadraEmerald.copy(alpha = 0.25f) else HadraCharcoal

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
            .testTag("verse_item_${verse.verseIndex}"),
        colors = CardDefaults.cardColors(containerColor = activeBgColor),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(if (isActive) 2.dp else 1.dp, activeBorderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Top Index and Action row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(if (isActive) HadraGold else HadraEmerald, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = verse.verseIndex.toString(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = HadraBlack
                        )
                    }
                    if (isActive) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ACTIVE VIEWPORT S(t)",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = HadraGoldLight,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isBookmarked) {
                        IconButton(
                            onClick = { showNotesEditor = !showNotesEditor },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit notes",
                                tint = HadraMint,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) HadraGold else HadraGray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 1. Classical Arabic Layer (Beautiful font and size, styled prominently)
            Text(
                text = verse.arabicText,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = HadraIvory,
                textAlign = TextAlign.Right,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                lineHeight = 36.sp
            )

            // Dynamic visibility of translations based on Meditation Mode!
            AnimatedVisibility(
                visible = !isMeditationMode,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))

                    // 2. Latin Transliteration Layer
                    Text(
                        text = verse.latinTransliteration,
                        fontSize = 13.sp,
                        fontStyle = FontStyle.Italic,
                        color = HadraGoldLight,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // 3. English Translation Layer
                    Text(
                        text = verse.englishTranslation,
                        fontSize = 12.sp,
                        color = HadraSilver,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // 4. Wolof Standard Translation & Wolofal Ajami
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(HadraBlack.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "Wolof: " + verse.wolofTranslationStandard,
                            fontSize = 12.sp,
                            color = HadraIvory,
                            lineHeight = 16.sp
                        )
                        if (verse.wolofalAjamiScript.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Wolofal (Ajami): " + verse.wolofalAjamiScript,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = HadraMint,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Notes Editor expanding block
            if (isBookmarked && (showNotesEditor || bookmarkNotes.isNotEmpty())) {
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(HadraEmerald.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "My Scholarly Reflections / Notes:",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = HadraMint
                    )
                    if (showNotesEditor) {
                        OutlinedTextField(
                            value = notesText,
                            onValueChange = { notesText = it },
                            placeholder = { Text("Enter reflections...", color = HadraGray, fontSize = 12.sp) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            textStyle = TextStyle(color = HadraIvory, fontSize = 12.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = HadraGold,
                                unfocusedBorderColor = HadraEmerald
                            )
                        )
                        Button(
                            onClick = {
                                onSaveNotes(notesText)
                                showNotesEditor = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = HadraGold),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Text("Save Reflections", color = HadraBlack, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text(
                            text = bookmarkNotes.ifEmpty { "Click edit icon to write reflections." },
                            fontSize = 12.sp,
                            color = HadraIvory,
                            fontStyle = FontStyle.Italic,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

// --- TAB 3: AI Engine Scholar Query ---

@Composable
fun AiEngineTab(
    aiState: AiState,
    customApiKey: String,
    onApiKeyChange: (String) -> Unit,
    onQuery: (String) -> Unit,
    onClear: () -> Unit,
    onInjectWork: (Work) -> Unit
) {
    var queryInput by remember { mutableStateOf("") }
    var showKeyConfig by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = HadraCharcoal),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, HadraGold.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI Engine",
                                tint = HadraGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "EHMS AI Core Engine Config",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = HadraIvory
                            )
                        }
                        IconButton(onClick = { showKeyConfig = !showKeyConfig }) {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = "API Keys",
                                tint = if (customApiKey.isNotEmpty()) HadraGold else HadraGray
                            )
                        }
                    }

                    Text(
                        text = "This parser connects to Google AI Studio's Gemini 3.5 Pro model running at 0.1 Temperature for orthographic accuracy and structured JSON generation of Senegalese Ajami and Classical Arabic, with precise metaphysical translations.",
                        fontSize = 11.sp,
                        color = HadraSilver,
                        lineHeight = 15.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )

                    AnimatedVisibility(visible = showKeyConfig) {
                        Column(modifier = Modifier.padding(top = 10.dp)) {
                            OutlinedTextField(
                                value = customApiKey,
                                onValueChange = onApiKeyChange,
                                placeholder = { Text("Override default GEMINI_API_KEY", color = HadraGray, fontSize = 12.sp) },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = TextStyle(color = HadraIvory, fontSize = 12.sp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = HadraGold,
                                    unfocusedBorderColor = HadraEmerald
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                            Text(
                                text = "By default, the app uses the secure system-level API key injected from AI Studio Secrets.",
                                fontSize = 10.sp,
                                color = HadraMint,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = queryInput,
                onValueChange = { queryInput = it },
                placeholder = { Text("Ask EHMS-Engine (e.g. 'Generate a synchronized dataset for Verse 1 of Taysir, Wassilatul muna' or 'Analyze a passage from Faakihatul Tullab')", color = HadraGray, fontSize = 13.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .testTag("ai_query_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = HadraIvory,
                    unfocusedTextColor = HadraIvory,
                    focusedBorderColor = HadraGold,
                    unfocusedBorderColor = HadraEmerald,
                    focusedContainerColor = HadraCharcoal,
                    unfocusedContainerColor = HadraCharcoal
                ),
                shape = RoundedCornerShape(12.dp)
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        queryInput = ""
                        onClear()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HadraCharcoal),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Clear Query", color = HadraSilver, fontSize = 12.sp)
                }

                Button(
                    onClick = { onQuery(queryInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = HadraGold),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("ai_submit_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = "Query", tint = HadraBlack, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Query EHMS Engine", color = HadraBlack, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "SCHOLARLY SCHEMATIC RESPONSE:",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = HadraMint
            )
        }

        // Response section
        item {
            when (aiState) {
                is AiState.Idle -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .background(HadraCharcoal, RoundedCornerShape(12.dp))
                            .border(1.dp, HadraEmerald.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Awaiting scholarly prompt...",
                            fontSize = 13.sp,
                            color = HadraGray,
                            fontStyle = FontStyle.Italic
                        )
                    }
                }
                is AiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .background(HadraCharcoal, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Loop,
                                contentDescription = "Loading",
                                tint = HadraGold,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Querying Tivaouane Hadra Archives...",
                                fontSize = 12.sp,
                                color = HadraGoldLight
                            )
                        }
                    }
                }
                is AiState.Success -> {
                    val response = aiState.response
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(HadraCharcoal, RoundedCornerShape(12.dp))
                            .border(1.dp, HadraGold.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = response.workMetadata.titleTransliteration,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = HadraGold
                            )
                            Text(
                                text = response.workMetadata.titleArabic,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = HadraIvory
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Theological Category: ${response.workMetadata.theologicalCategory}",
                            fontSize = 12.sp,
                            color = HadraMint
                        )
                        if (response.oralTraditionMetadata != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Oral Context: ${response.oralTraditionMetadata.historicalContextNotes}",
                                fontSize = 11.sp,
                                color = HadraSilver,
                                lineHeight = 15.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Inject Button
                        Button(
                            onClick = {
                                val work = Work(
                                    index = response.workMetadata.canonicalIndexNumber,
                                    titleArabic = response.workMetadata.titleArabic,
                                    titleTransliteration = response.workMetadata.titleTransliteration,
                                    theologicalCategory = response.workMetadata.theologicalCategory,
                                    description = "Scholarly parsed stanzas generated by the EHMS-Engine.",
                                    verses = response.segmentedText.map { v ->
                                        Verse(
                                            verseIndex = v.verseIndex,
                                            arabicText = v.arabicText,
                                            latinTransliteration = v.latinTransliteration,
                                            englishTranslation = v.englishTranslation,
                                            wolofTranslationStandard = v.wolofTranslationStandard,
                                            wolofalAjamiScript = v.wolofalAjamiScript ?: "",
                                            memorizationLoopCount = v.memorizationLoopCount ?: 1,
                                            suggestedTasbihTarget = v.suggestedTasbihTarget ?: 11
                                        )
                                    },
                                    oralTradition = OralTraditionMetadata(
                                        chantedStyleReference = response.oralTraditionMetadata?.chantedStyleReference ?: "Custom Recitation",
                                        singingMelodyAirDescription = response.oralTraditionMetadata?.singingMelodyAirDescription ?: "Spoken scholarly analysis",
                                        historicalContextNotes = response.oralTraditionMetadata?.historicalContextNotes ?: "Context provided by AI Engine"
                                    )
                                )
                                onInjectWork(work)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = HadraEmerald),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Load", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open & Read in Interactive Viewer", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
                is AiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(HadraCharcoal, RoundedCornerShape(12.dp))
                            .border(1.dp, Color.Red.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "API Query Unsuccessful",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Red
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = aiState.message,
                            fontSize = 12.sp,
                            color = HadraSilver,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}

// --- TAB 4: My Daara (Bookmarks & Practice Sessions) ---

@Composable
fun DaaraTab(
    currentUser: User?,
    bookmarks: List<BookmarkedVerse>,
    sessions: List<PracticeSession>,
    onNavigateToBookmark: (Int, Int) -> Unit,
    onLogout: () -> Unit
) {
    var activeSubTab by remember { mutableStateOf(0) }
    var customQrUrl by remember { mutableStateOf("https://ais-pre-dueqcmfxkdaz6hjnl6yctp-413217148227.us-west1.run.app") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // User Profile Card at top of Daara Tab
        if (currentUser != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = HadraCharcoal),
                border = BorderStroke(1.dp, HadraGold.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(HadraEmerald),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Avatar",
                                tint = HadraGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Scholarly Account",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = HadraMint,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = currentUser.email,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = HadraIvory
                            )
                        }
                    }

                    Button(
                        onClick = onLogout,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350)),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(32.dp)
                            .testTag("daara_logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Log out",
                            tint = HadraIvory,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Log Out", color = HadraIvory, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Mini sub tab
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HadraCharcoal, RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (activeSubTab == 0) HadraEmerald else Color.Transparent)
                    .clickable { activeSubTab = 0 }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Bookmark,
                        contentDescription = "Bookmarks",
                        tint = if (activeSubTab == 0) HadraGold else HadraSilver,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Reflections (${bookmarks.size})",
                        color = if (activeSubTab == 0) HadraIvory else HadraSilver,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (activeSubTab == 1) HadraEmerald else Color.Transparent)
                    .clickable { activeSubTab = 1 }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "Practice History",
                        tint = if (activeSubTab == 1) HadraGold else HadraSilver,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Practice (${sessions.size})",
                        color = if (activeSubTab == 1) HadraIvory else HadraSilver,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (activeSubTab == 2) HadraEmerald else Color.Transparent)
                    .clickable { activeSubTab = 2 }
                    .padding(vertical = 8.dp)
                    .testTag("install_tab"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.QrCode,
                        contentDescription = "QR Installation",
                        tint = if (activeSubTab == 2) HadraGold else HadraSilver,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Install App",
                        color = if (activeSubTab == 2) HadraIvory else HadraSilver,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (activeSubTab == 0) {
            // Bookmarks / Reflections List
            if (bookmarks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.BookmarkBorder,
                            contentDescription = "Empty Bookmarks",
                            tint = HadraGray,
                            modifier = Modifier.size(42.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No reflections saved yet.",
                            fontSize = 13.sp,
                            color = HadraSilver
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(bookmarks) { bookmark ->
                        val work = CorpusData.getWorkByIndex(bookmark.workIndex)
                        val verse = work?.verses?.find { it.verseIndex == bookmark.verseIndex }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToBookmark(bookmark.workIndex, bookmark.verseIndex) }
                                .testTag("bookmark_item_${bookmark.workIndex}_${bookmark.verseIndex}"),
                            colors = CardDefaults.cardColors(containerColor = HadraCharcoal),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, HadraEmerald.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = work?.titleTransliteration ?: "Unknown Manuscript",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = HadraGold
                                    )
                                    Text(
                                        text = "Stanza ${bookmark.verseIndex}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = HadraMint
                                    )
                                }
                                if (verse != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = verse.arabicText,
                                        fontSize = 16.sp,
                                        color = HadraIvory,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(HadraBlack.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = bookmark.userNotes.ifEmpty { "Saved study reference." },
                                        fontSize = 12.sp,
                                        color = HadraSilver,
                                        fontStyle = FontStyle.Italic
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else if (activeSubTab == 1) {
            // Practice Sessions List
            if (sessions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.History,
                            contentDescription = "Empty History",
                            tint = HadraGray,
                            modifier = Modifier.size(42.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Start practicing chanting with our loop controller!",
                            fontSize = 13.sp,
                            color = HadraSilver
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(sessions) { session ->
                        val work = CorpusData.getWorkByIndex(session.workIndex)
                        val dateString = java.text.SimpleDateFormat("MMM dd, yyyy HH:mm", java.util.Locale.getDefault())
                            .format(java.util.Date(session.timestamp))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = HadraCharcoal),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = work?.titleTransliteration ?: "Manuscript #${session.workIndex}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = HadraIvory
                                    )
                                    Text(
                                        text = "Stanza ${session.verseIndex} • Loops Completed: ${session.completedLoops}",
                                        fontSize = 11.sp,
                                        color = HadraSilver
                                    )
                                }
                                Text(
                                    text = dateString,
                                    fontSize = 10.sp,
                                    color = HadraGray
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // QR Installation / Device Pairing View
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = HadraCharcoal),
                    border = BorderStroke(1.dp, HadraGold.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "QR Code Scanner",
                                tint = HadraGold,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Scan & Install Applet",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = HadraGold,
                                letterSpacing = 0.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "To run this application on your mobile device without a USB connection, scan the QR code below. You can customize the URL below if the default link displays a 'page not found' error.",
                            fontSize = 11.sp,
                            color = HadraSilver,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp),
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // QR Code input field for custom URL configuration
                        OutlinedTextField(
                            value = customQrUrl,
                            onValueChange = { customQrUrl = it },
                            label = { Text("Applet Preview / Install URL", color = HadraSilver, fontSize = 11.sp) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp)
                                .testTag("qr_url_input"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = HadraIvory,
                                unfocusedTextColor = HadraIvory,
                                focusedBorderColor = HadraGold,
                                unfocusedBorderColor = HadraEmerald,
                                focusedContainerColor = HadraBlack,
                                unfocusedContainerColor = HadraBlack
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Presets
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { customQrUrl = "https://ais-pre-dueqcmfxkdaz6hjnl6yctp-413217148227.us-west1.run.app" },
                                colors = ButtonDefaults.buttonColors(containerColor = HadraEmerald.copy(alpha = 0.2f)),
                                border = BorderStroke(1.dp, HadraEmerald.copy(alpha = 0.4f)),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.weight(1f).height(28.dp)
                            ) {
                                Text("Preset: Shared App", color = HadraMint, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { customQrUrl = "https://ais-dev-dueqcmfxkdaz6hjnl6yctp-413217148227.us-west1.run.app" },
                                colors = ButtonDefaults.buttonColors(containerColor = HadraEmerald.copy(alpha = 0.2f)),
                                border = BorderStroke(1.dp, HadraEmerald.copy(alpha = 0.4f)),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.weight(1f).height(28.dp)
                            ) {
                                Text("Preset: Dev App", color = HadraMint, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // QR Code image
                        Box(
                            modifier = Modifier
                                .size(210.dp)
                                .background(HadraBlack, RoundedCornerShape(12.dp))
                                .border(2.dp, HadraGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val encodedUrl = try {
                                java.net.URLEncoder.encode(customQrUrl, "UTF-8")
                            } catch (e: Exception) {
                                ""
                            }
                            AsyncImage(
                                model = "https://api.qrserver.com/v1/create-qr-code/?size=300x300&color=d4af37&bgcolor=141414&data=$encodedUrl",
                                contentDescription = "Installation QR Code",
                                modifier = Modifier.size(190.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = customQrUrl,
                            fontSize = 10.sp,
                            color = HadraMint,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .background(HadraBlack, RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Step instructions
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(HadraBlack.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Top) {
                                Text("1. ", color = HadraGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("Scan the QR code with your phone camera.", color = HadraIvory, fontSize = 12.sp)
                            }
                            Row(verticalAlignment = Alignment.Top) {
                                Text("2. ", color = HadraGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("Tap the browser share/menu icon on your phone and select \"Add to Home Screen\" to install it.", color = HadraIvory, fontSize = 12.sp)
                            }
                            Row(verticalAlignment = Alignment.Top) {
                                Text("3. ", color = HadraGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("This installs the applet as a native-feeling Web App with secure offline capabilities.", color = HadraIvory, fontSize = 12.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Developer Wireless Debugging Pairing QR Code Tutorial
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = HadraCharcoal),
                    border = BorderStroke(1.dp, HadraEmerald.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhonelinkSetup,
                                contentDescription = "Wireless Debugging",
                                tint = HadraMint,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Developer Wireless Debugging",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = HadraMint
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "To run and test the compiled APK natively via Wi-Fi without using a physical USB cable, use Android 11+ Wireless Debugging:",
                            fontSize = 11.sp,
                            color = HadraSilver,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Step", tint = HadraGold, modifier = Modifier.size(14.dp).offset(y = 2.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("On your physical phone, go to Settings > About phone. Tap \"Build number\" 7 times to enable Developer options.", color = HadraIvory, fontSize = 11.sp)
                            }
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Step", tint = HadraGold, modifier = Modifier.size(14.dp).offset(y = 2.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Go to Settings > System > Developer options. Scroll down and enable \"Wireless debugging\".", color = HadraIvory, fontSize = 11.sp)
                            }
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Step", tint = HadraGold, modifier = Modifier.size(14.dp).offset(y = 2.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tap on the \"Wireless debugging\" text and select \"Pair device with QR code\".", color = HadraIvory, fontSize = 11.sp)
                            }
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Step", tint = HadraGold, modifier = Modifier.size(14.dp).offset(y = 2.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("On your PC running Android Studio or terminal, tap \"Pair Devices Using Wi-Fi\" or run 'adb pair <ip>:<port>' to pair and install instantly!", color = HadraIvory, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- TAB 5: User Authentication Screen ---

@Composable
fun AuthScreen(viewModel: ArchiveViewModel) {
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HadraBlack)
    ) {
        // Aesthetic Background Arch
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val path = Path().apply {
                moveTo(0f, height * 0.7f)
                quadraticTo(width * 0.5f, height * 0.85f, width, height * 0.7f)
                lineTo(width, height)
                lineTo(0f, height)
                close()
            }
            drawPath(path = path, color = HadraDarkGreen.copy(alpha = 0.2f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Icon / Header
            Icon(
                imageVector = Icons.Default.Spa,
                contentDescription = "Sufi Logo",
                tint = HadraGold,
                modifier = Modifier
                    .size(64.dp)
                    .padding(bottom = 8.dp)
            )

            Text(
                text = "MALICK SY ARCHIVE",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 3.sp,
                color = HadraGold
            )
            Text(
                text = "Daara Scholar & Spiritual Workspace",
                fontSize = 12.sp,
                color = HadraSilver,
                fontWeight = FontWeight.Light,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 450.dp),
                colors = CardDefaults.cardColors(containerColor = HadraCharcoal),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, HadraEmerald.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Auth Mode Selector
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(HadraBlack, RoundedCornerShape(8.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (!isSignUp) HadraEmerald else Color.Transparent)
                                .clickable { 
                                    isSignUp = false 
                                    errorMessage = null
                                    successMessage = null
                                }
                                .padding(vertical = 10.dp)
                                .testTag("toggle_login_tab"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "LOG IN",
                                color = if (!isSignUp) HadraIvory else HadraSilver,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSignUp) HadraEmerald else Color.Transparent)
                                .clickable { 
                                    isSignUp = true 
                                    errorMessage = null
                                    successMessage = null
                                }
                                .padding(vertical = 10.dp)
                                .testTag("toggle_signup_tab"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "SIGN UP",
                                color = if (isSignUp) HadraIvory else HadraSilver,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Google Play Testing Account Information
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = HadraBlack.copy(alpha = 0.5f)),
                        border = BorderStroke(1.dp, HadraGold.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .clickable {
                                    email = "playtest@example.com"
                                    password = "password123"
                                    isSignUp = false
                                }
                                .padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Play Tester",
                                        tint = HadraGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Google Play Test Credentials",
                                        color = HadraGold,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "Auto-Fill",
                                    color = HadraMint,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Email: playtest@example.com\nPassword: password123",
                                color = HadraSilver,
                                fontSize = 10.sp,
                                lineHeight = 14.sp
                            )
                        }
                    }

                    // Email Field
                    OutlinedTextField(
                        value = email,
                        onValueChange = { 
                            email = it
                            errorMessage = null
                        },
                        label = { Text("Email Address", color = HadraSilver, fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = HadraGold) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("email_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = HadraIvory,
                            unfocusedTextColor = HadraIvory,
                            focusedBorderColor = HadraGold,
                            unfocusedBorderColor = HadraEmerald,
                            focusedContainerColor = HadraBlack,
                            unfocusedContainerColor = HadraBlack
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Password Field
                    OutlinedTextField(
                        value = password,
                        onValueChange = { 
                            password = it
                            errorMessage = null
                        },
                        label = { Text("Password", color = HadraSilver, fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = HadraGold) },
                        trailingIcon = {
                            val icon = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(icon, contentDescription = "Toggle password visibility", tint = HadraSilver)
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("password_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = HadraIvory,
                            unfocusedTextColor = HadraIvory,
                            focusedBorderColor = HadraGold,
                            unfocusedBorderColor = HadraEmerald,
                            focusedContainerColor = HadraBlack,
                            unfocusedContainerColor = HadraBlack
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Error & Success Messages
                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            color = Color(0xFFEF5350), // soft red
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(bottom = 12.dp)
                                .testTag("auth_error_message")
                        )
                    }

                    if (successMessage != null) {
                        Text(
                            text = successMessage!!,
                            color = HadraGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    // Action Button
                    Button(
                        onClick = {
                            errorMessage = null
                            successMessage = null
                            isLoading = true
                            if (isSignUp) {
                                viewModel.register(email, password) { result ->
                                    isLoading = false
                                    when (result) {
                                        is AuthResult.Success -> {
                                            successMessage = "Account created successfully! Logging in..."
                                        }
                                        is AuthResult.Error -> {
                                            errorMessage = result.message
                                        }
                                    }
                                }
                            } else {
                                viewModel.login(email, password) { result ->
                                    isLoading = false
                                    when (result) {
                                        is AuthResult.Success -> {
                                            successMessage = "Login successful!"
                                        }
                                        is AuthResult.Error -> {
                                            errorMessage = result.message
                                        }
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag(if (isSignUp) "signup_button" else "login_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = HadraGold),
                        shape = RoundedCornerShape(10.dp),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            androidx.compose.material3.CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = HadraBlack,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (isSignUp) "CREATE ACCOUNT" else "SECURE LOG IN",
                                color = HadraBlack,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }
            }
        }
    }
}


