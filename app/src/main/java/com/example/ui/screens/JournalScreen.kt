package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.GridView
import com.example.R
import com.example.ui.components.CreateOrEditDossierDialog
import com.example.ui.components.CreatorApprovalQueueDialog
import com.example.ui.components.DictionaryIndexSheet
import com.example.ui.components.DinosaurCardGrid
import com.example.ui.components.DossierLoreCard
import com.example.ui.components.DossierPageHeader
import com.example.ui.components.DossierServerCommandCard
import com.example.ui.components.DossierStatsCard
import com.example.ui.components.DossierTamedHerdCard
import com.example.ui.components.DossierTamingCalculator
import com.example.ui.components.InteractiveSpawnMapSection
import com.example.ui.components.SpawnMapModalOverlay
import com.example.ui.components.ServerModImportDialog
import com.example.ui.components.CommunitySupportDialog
import com.example.ui.components.CashAppDonationDialog
import com.example.ui.components.DiscordManagerDialog
import com.example.ui.components.AppSharingAndBetaDialog
import com.example.ui.components.FuseyServerClusterExplorerDialog
import androidx.compose.material.icons.filled.Radar
import com.example.ui.components.CashAppGreen
import com.example.ui.components.DiscordBlurple
import com.example.ui.components.QrCodeCanvas
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkFaded
import com.example.ui.theme.JournalLeatherCard
import com.example.ui.theme.JournalLeatherDark
import com.example.ui.theme.JournalLeatherSurface
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentTan
import com.example.ui.theme.StampModded
import com.example.ui.theme.TekCyan
import com.example.ui.viewmodel.JournalViewModel

@Composable
fun JournalScreen(
    viewModel: JournalViewModel,
    onOpenDinodexCover: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val allCreatures by viewModel.allCreatures.collectAsState()
    val filteredList by viewModel.filteredCreatures.collectAsState()
    val currentIndex by viewModel.currentFilteredIndex.collectAsState()
    val currentCreature by viewModel.currentCreature.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val dietFilter by viewModel.filterDiet.collectAsState()
    val tamingFilter by viewModel.filterTaming.collectAsState()
    val modOriginFilter by viewModel.filterModOrigin.collectAsState()
    val mapFilter by viewModel.filterMap.collectAsState()
    val favoritesOnly by viewModel.filterOnlyFavorites.collectAsState()
    val tamingLevel by viewModel.tamingLevel.collectAsState()
    val tamingRate by viewModel.tamingRate.collectAsState()
    val eggHatchRate by viewModel.eggHatchRate.collectAsState()
    val babyMatureRate by viewModel.babyMatureRate.collectAsState()
    val tamedSpecimens by viewModel.currentTamedSpecimens.collectAsState()
    val context = LocalContext.current
    val communityPrefs by viewModel.communityPreferences.collectAsState()
    val activeServerName by viewModel.activeServerName.collectAsState()
    val allSubmissions by viewModel.allDossierSubmissions.collectAsState()
    val pendingSubmissions by viewModel.pendingDossierSubmissions.collectAsState()
    val isCreatorUnlocked by viewModel.isCreatorUnlocked.collectAsState()

    val favoriteCount = remember(allCreatures) {
        allCreatures.count { it.isFavorite }
    }

    var showIndexSheet by remember { mutableStateOf(false) }
    var showModImportDialog by remember { mutableStateOf(false) }
    var showFuseyDialog by remember { mutableStateOf(false) }
    var showSpawnMapModal by remember { mutableStateOf(false) }
    var showDataMapsScreen by remember { mutableStateOf(false) }
    var showDiscordDialog by remember { mutableStateOf(false) }
    var showCashAppDialog by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }
    var showCreateDossierDialog by remember { mutableStateOf(false) }
    var showCreatorApprovalsDialog by remember { mutableStateOf(false) }
    var createDossierInitialTab by remember { mutableIntStateOf(0) }
    var isSearchExpanded by remember { mutableStateOf(false) }
    var isGridView by remember { mutableStateOf(true) } // Default to the Grid View so user immediately sees the grid and search bar!
    var selectedSectionTab by remember { mutableIntStateOf(0) } // 0: Lore, 1: Taming Calc, 2: Stats & Saddle, 3: Spawn Map, 4: Server/Spawn, 5: Herd Log, 6: Community (Discord), 7: Donations (Cash App)

    val syncStatus by viewModel.syncStatus.collectAsState()
    val parserStatus by viewModel.parserStatus.collectAsState()
    val autoRefreshStatus by viewModel.autoRefreshStatus.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(JournalLeatherDark)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top App Bar with Collapsible Left Menu and Live ASA Creature Sync
            JournalTopAppBar(
                isSearchExpanded = isSearchExpanded,
                searchQuery = searchQuery,
                isGridView = isGridView,
                syncStatus = syncStatus,
                parserStatus = parserStatus,
                autoRefreshStatus = autoRefreshStatus,
                pendingApprovalCount = pendingSubmissions.size,
                onSearchToggle = { isSearchExpanded = !isSearchExpanded },
                onSearchQueryChange = { viewModel.setSearchQuery(it) },
                onToggleGridView = { isGridView = !isGridView },
                onOpenIndex = { showIndexSheet = true },
                onOpenModImport = { showModImportDialog = true },
                onOpenFusey = { showFuseyDialog = true },
                activeServerName = activeServerName,
                onOpenCreatorApprovals = { showCreatorApprovalsDialog = true },
                onOpenShare = { showShareDialog = true },
                onTriggerSync = { viewModel.triggerFullWikiAndSteamOverride() },
                onOpenDiscord = { showDiscordDialog = true },
                onOpenCashApp = { showCashAppDialog = true },
                onOpenDinodexCover = onOpenDinodexCover,
                onOpenDataMaps = { showDataMapsScreen = true }
            )

            // Filter Chips Carousel (Shown in Single Page mode)
            if (!isGridView) {
                JournalFilterRow(
                    modOrigin = modOriginFilter,
                    diet = dietFilter,
                    taming = tamingFilter,
                    map = mapFilter,
                    favoritesOnly = favoritesOnly,
                    onSelectModOrigin = { viewModel.setModOriginFilter(it) },
                    onSelectDiet = { viewModel.setDietFilter(it) },
                    onSelectTaming = { viewModel.setTamingFilter(it) },
                    onSelectMap = { viewModel.setMapFilter(it) },
                    onToggleFavorites = { viewModel.toggleOnlyFavorites() }
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            // Main Content Area: LazyVerticalGrid or Single-Page Dossier
            if (isGridView) {
                // LazyVerticalGrid Collection of Dinosaur Cards with top search bar and Favorite filter
                DinosaurCardGrid(
                    creatures = filteredList,
                    totalCreaturesCount = allCreatures.size,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { viewModel.setSearchQuery(it) },
                    selectedDiet = dietFilter,
                    onSelectDiet = { viewModel.setDietFilter(it) },
                    selectedModOrigin = modOriginFilter,
                    onSelectModOrigin = { viewModel.setModOriginFilter(it) },
                    selectedMap = mapFilter,
                    onSelectMap = { viewModel.setMapFilter(it) },
                    favoritesOnly = favoritesOnly,
                    onToggleFavoritesOnly = { viewModel.toggleOnlyFavorites() },
                    favoriteCount = favoriteCount,
                    onCreatureClick = { index ->
                        viewModel.goToIndex(index)
                        isGridView = false
                    },
                    onToggleFavorite = { targetCreature ->
                        viewModel.toggleFavorite(targetCreature)
                    },
                    modifier = Modifier.weight(1f)
                )
            } else if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                ) {
                    EmptyDossierState(
                        searchQuery = searchQuery,
                        onClearFilters = {
                            viewModel.setSearchQuery("")
                            viewModel.setDietFilter("All")
                            viewModel.setTamingFilter("All")
                            viewModel.setModOriginFilter("All")
                        }
                    )
                }
            } else {
                // Single Dinosaur Page (Weathered Parchment Container)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .pointerInput(filteredList.size) {
                            var totalDrag = 0f
                            detectHorizontalDragGestures(
                                onDragEnd = {
                                    if (totalDrag > 80f) {
                                        viewModel.prevPage()
                                    } else if (totalDrag < -80f) {
                                        viewModel.nextPage()
                                    }
                                    totalDrag = 0f
                                },
                                onHorizontalDrag = { _, dragAmount ->
                                    totalDrag += dragAmount
                                }
                            )
                        }
                ) {
                    currentCreature?.let { creature ->
                        AnimatedContent(
                            targetState = creature,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "dino_page_transition"
                        ) { targetCreature ->
                            DossierDictionaryPage(
                                creature = targetCreature,
                                currentPage = currentIndex + 1,
                                totalPages = filteredList.size,
                                selectedTab = selectedSectionTab,
                                onTabSelected = { selectedSectionTab = it },
                                tamingLevel = tamingLevel,
                                tamingRate = tamingRate,
                                eggHatchRate = eggHatchRate,
                                babyMatureRate = babyMatureRate,
                                tamedSpecimens = tamedSpecimens,
                                communityPreferences = communityPrefs,
                                onLevelChange = { viewModel.setTamingLevel(it) },
                                onRateChange = { viewModel.setTamingRate(it) },
                                onEggHatchRateChange = { viewModel.setEggHatchRate(it) },
                                onBabyMatureRateChange = { viewModel.setBabyMatureRate(it) },
                                onToggleFavorite = { viewModel.toggleFavorite(targetCreature) },
                                onOpenSpawnMap = { showSpawnMapModal = true },
                                onOpenDiscordDialog = { showDiscordDialog = true },
                                onOpenCashAppDialog = { showCashAppDialog = true },
                                onDeleteCreature = if (targetCreature.isModded) {
                                    { viewModel.deleteCreature(targetCreature) }
                                } else null,
                                onOpenCreateDossier = {
                                    createDossierInitialTab = 0
                                    showCreateDossierDialog = true
                                },
                                onOpenCreatorSubmission = {
                                    createDossierInitialTab = 1
                                    showCreateDossierDialog = true
                                },
                                pendingSubmissionCount = pendingSubmissions.count { it.creatureId == targetCreature.id },
                                onOpenCreatorApprovals = { showCreatorApprovalsDialog = true },
                                onUpdateLocalImageUri = { uri ->
                                    viewModel.updateLocalImageUri(targetCreature.id, uri)
                                },
                                onAddTamedSpecimen = { nickname, level, gender, stats, notes ->
                                    viewModel.logTamedSpecimen(targetCreature.id, nickname, level, gender, stats, notes)
                                },
                                onDeleteTamedSpecimen = { viewModel.deleteTamedSpecimen(it) }
                            )
                        }
                    }
                }
            }

            // Bottom Navigation Bar
            if (filteredList.isNotEmpty()) {
                if (isGridView) {
                    GridCollectionBottomBar(
                        totalCount = filteredList.size,
                        onRandomPage = {
                            viewModel.goToRandom()
                            isGridView = false
                        },
                        onOpenCurrentPage = { isGridView = false }
                    )
                } else {
                    DictionaryBottomNavigation(
                        currentPage = currentIndex + 1,
                        totalPages = filteredList.size,
                        onPrevPage = { viewModel.prevPage() },
                        onNextPage = { viewModel.nextPage() },
                        onPageSliderChange = { viewModel.goToIndex(it - 1) },
                        onRandomPage = { viewModel.goToRandom() }
                    )
                }
            }
        }
    }

    // Modal A-Z Index Sheet
    if (showIndexSheet) {
        DictionaryIndexSheet(
            creatures = filteredList,
            currentIndex = currentIndex,
            onSelectCreatureIndex = { viewModel.goToIndex(it) },
            onSelectLetter = { viewModel.goToLetter(it) },
            onDismiss = { showIndexSheet = false }
        )
    }

    // Modal Server Mod Config Reader / Preset Dialog
    if (showModImportDialog) {
        ServerModImportDialog(
            onScanImport = { raw, modName -> viewModel.scanAndImportServerText(raw, modName) },
            onLoadPresetPack = { preset -> viewModel.loadPresetPack(preset) },
            onImportCreaturesList = { list -> viewModel.importCreatures(list) },
            onAddCustomCreature = { customCreature -> viewModel.addCustomCreature(customCreature) },
            onDualScanImport = { gameIni, gusIni, modName -> viewModel.scanAndImportDualIni(gameIni, gusIni, modName) },
            onDismiss = { showModImportDialog = false }
        )
    }

    // Modal Fusey Ark Server & Cluster Radar (Game.ini / GameUserSettings.ini Stats)
    if (showFuseyDialog) {
        FuseyServerClusterExplorerDialog(
            activeServerName = activeServerName,
            onApplyServerRates = { stats, title ->
                viewModel.applyServerRates(stats, title)
            },
            onDismiss = { showFuseyDialog = false }
        )
    }

    // Modal Interactive Spawn Map Overlay
    if (showSpawnMapModal && currentCreature != null) {
        SpawnMapModalOverlay(
            creature = currentCreature!!,
            onDismiss = { showSpawnMapModal = false }
        )
    }

    // Modal Discord Tribe Hub (Multi-Channel Webhooks & Login)
    if (showDiscordDialog) {
        DiscordManagerDialog(
            currentCreature = currentCreature,
            communityPreferences = communityPrefs,
            onDismissRequest = { showDiscordDialog = false }
        )
    }

    // Modal Cash App Donate & QR Code
    if (showCashAppDialog) {
        CashAppDonationDialog(
            communityPreferences = communityPrefs,
            onDismissRequest = { showCashAppDialog = false }
        )
    }

    // Modal Player Beta Share & Direct APK Auto-Update Guide
    if (showShareDialog) {
        AppSharingAndBetaDialog(
            onDismissRequest = { showShareDialog = false },
            onSaveCustomDownloadUrl = { viewModel.updateCustomApkDownloadUrl(it) }
        )
    }

    // Modal Create / Edit Dossier Editor
    if (showCreateDossierDialog && currentCreature != null) {
        CreateOrEditDossierDialog(
            creature = currentCreature!!,
            initialTab = createDossierInitialTab,
            onSave = { updatedCreature ->
                viewModel.saveEditedDossier(updatedCreature)
                showCreateDossierDialog = false
            },
            onSubmitForApproval = { submission ->
                viewModel.submitDossierForCreatorApproval(submission)
                Toast.makeText(
                    context,
                    "Submitted for App Creator (${communityPrefs.creatorDisplayName}) acceptance!",
                    Toast.LENGTH_LONG
                ).show()
                showCreateDossierDialog = false
            },
            onDismiss = { showCreateDossierDialog = false }
        )
    }

    // Modal App Creator Dossier Approval Queue
    if (showCreatorApprovalsDialog) {
        CreatorApprovalQueueDialog(
            submissions = allSubmissions,
            communityPreferences = communityPrefs,
            isCreatorUnlocked = isCreatorUnlocked,
            onSetupCreatorPin = { pin, name -> viewModel.setupCreatorPin(pin, name) },
            onUnlockCreator = { pin -> viewModel.unlockCreatorMode(pin) },
            onLockCreator = { viewModel.lockCreatorMode() },
            onApproveSubmission = { sub -> viewModel.approveDossierSubmission(sub) },
            onRejectSubmission = { sub -> viewModel.rejectDossierSubmission(sub) },
            onDismiss = { showCreatorApprovalsDialog = false }
        )
    }

    // Dedicated Full-Screen Data Maps Section (Official Wiki Data Maps & Custom Maps)
    if (showDataMapsScreen) {
        DataMapsScreen(
            allCreatures = allCreatures,
            onBack = { showDataMapsScreen = false }
        )
    }
}

@Composable
fun JournalTopAppBar(
    isSearchExpanded: Boolean,
    searchQuery: String,
    isGridView: Boolean,
    syncStatus: com.example.data.DexSyncStatus,
    parserStatus: com.example.data.ParserServiceStatus,
    autoRefreshStatus: com.example.data.AutoRefreshStatus,
    pendingApprovalCount: Int = 0,
    onSearchToggle: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleGridView: () -> Unit,
    onOpenIndex: () -> Unit,
    onOpenModImport: () -> Unit,
    onOpenFusey: () -> Unit,
    activeServerName: String? = null,
    onOpenCreatorApprovals: () -> Unit = {},
    onOpenShare: () -> Unit,
    onTriggerSync: () -> Unit,
    onOpenDiscord: () -> Unit,
    onOpenCashApp: () -> Unit,
    onOpenDinodexCover: () -> Unit = {},
    onOpenDataMaps: () -> Unit = {}
) {
    var isMenuExpanded by remember { mutableStateOf(false) }
    var showCompletedRefreshBanner by remember { mutableStateOf(false) }

    val hasCompletedRefreshInfo = !autoRefreshStatus.isRefreshing &&
        !parserStatus.isRunning &&
        !syncStatus.isSyncing &&
        (autoRefreshStatus.totalDossiersUpdated > 0 || syncStatus.newlyAddedCount > 0)

    LaunchedEffect(
        hasCompletedRefreshInfo,
        autoRefreshStatus.lastRefreshedTimestampMillis,
        autoRefreshStatus.statusMessage,
        syncStatus.newlyAddedCount
    ) {
        if (hasCompletedRefreshInfo) {
            val completedAt = autoRefreshStatus.lastRefreshedTimestampMillis
            if (completedAt > 0L) {
                val remaining = 30_000L - (System.currentTimeMillis() - completedAt)
                if (remaining > 0L) {
                    showCompletedRefreshBanner = true
                    delay(remaining)
                    showCompletedRefreshBanner = false
                } else {
                    showCompletedRefreshBanner = false
                }
            } else {
                showCompletedRefreshBanner = true
                delay(30_000L)
                showCompletedRefreshBanner = false
            }
        } else {
            showCompletedRefreshBanner = false
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(JournalLeatherDark)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        // 1. App Title Grand Banner Spread Across the Top of the Screen
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp, bottom = 6.dp)
                .testTag("app_title_banner"),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                // Left decorative implant gradient line
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, ArkAmber.copy(alpha = 0.6f))
                            )
                        )
                )

                Spacer(modifier = Modifier.width(8.dp))

                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = TekCyan,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))

                // Spread App Name
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "ARK: SURVIVAL ASCENDED",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = ArkAmber,
                        letterSpacing = 2.5.sp
                    )
                    Text(
                        text = "HELENA DEX",
                        fontSize = 16.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        color = ParchmentLight,
                        letterSpacing = 3.sp
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = TekCyan,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Right decorative implant gradient line
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(ArkAmber.copy(alpha = 0.6f), Color.Transparent)
                            )
                        )
                )
            }
        }

        // 2. Single Collapsible 3-Line Menu Button on the Left Side
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                OutlinedButton(
                    onClick = { isMenuExpanded = true },
                    shape = RoundedCornerShape(6.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        ArkAmber.copy(alpha = 0.65f)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = JournalLeatherCard,
                        contentColor = ParchmentLight
                    ),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 12.dp,
                        vertical = 8.dp
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("top_bar_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Open Helena Dex Menu",
                        tint = ArkAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "MENU",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        color = ParchmentLight
                    )
                    if (pendingApprovalCount > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .background(ArkAmber, RoundedCornerShape(10.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "$pendingApprovalCount",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp,
                                color = JournalLeatherDark
                            )
                        }
                    }
                }

                DropdownMenu(
                    expanded = isMenuExpanded,
                    onDismissRequest = { isMenuExpanded = false },
                    modifier = Modifier
                        .background(JournalLeatherCard)
                        .border(1.dp, ArkAmber.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                        .testTag("top_bar_dropdown_menu")
                ) {
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(
                                    text = "Sync New Ark Creatures",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = ParchmentLight
                                )
                                Text(
                                    text = if (syncStatus.isSyncing) "Syncing Ark Wiki & Steam..." else "Check latest official & mod data",
                                    fontSize = 10.sp,
                                    color = ParchmentTan
                                )
                            }
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = "Sync New Ark Ascended Creatures",
                                tint = if (syncStatus.isSyncing) ArkAmber else ParchmentTan
                            )
                        },
                        onClick = {
                            isMenuExpanded = false
                            onTriggerSync()
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("sync_creatures_button")
                    )

                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(
                                    text = "Maps",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = ParchmentLight
                                )
                                Text(
                                    text = "Official & Custom Data Maps (WP, Resources, Caves)",
                                    fontSize = 10.sp,
                                    color = ParchmentTan
                                )
                            }
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Explore,
                                contentDescription = "Ark Data Maps",
                                tint = ArkAmber
                            )
                        },
                        onClick = {
                            isMenuExpanded = false
                            onOpenDataMaps()
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("open_data_maps_button")
                    )

                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (isGridView) "Single Page Dossier View" else "Journal Card Grid View",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = ParchmentLight
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (isGridView) Icons.Default.MenuBook else Icons.Default.GridView,
                                contentDescription = if (isGridView) "Switch to Single Page Dossier" else "Switch to Journal Card Grid",
                                tint = ArkAmber
                            )
                        },
                        onClick = {
                            isMenuExpanded = false
                            onToggleGridView()
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("toggle_view_mode_button")
                    )

                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "A-Z Dictionary Index",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = ParchmentLight
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = "A-Z Dictionary Index",
                                tint = ParchmentTan
                            )
                        },
                        onClick = {
                            isMenuExpanded = false
                            onOpenIndex()
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("open_index_button")
                    )

                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Read Server Mods Scanner",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = ParchmentLight
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Extension,
                                contentDescription = "Read Server Mods",
                                tint = StampModded
                            )
                        },
                        onClick = {
                            isMenuExpanded = false
                            onOpenModImport()
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("open_mod_scanner_button")
                    )

                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(
                                    text = "Server & Cluster Radar",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = ParchmentLight
                                )
                                if (activeServerName != null) {
                                    Text(
                                        text = "Active: $activeServerName",
                                        fontSize = 10.sp,
                                        color = TekCyan
                                    )
                                }
                            }
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Radar,
                                contentDescription = "ARK: Survival Ascended Server & Cluster Radar",
                                tint = if (activeServerName != null) TekCyan else ParchmentTan
                            )
                        },
                        onClick = {
                            isMenuExpanded = false
                            onOpenFusey()
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("open_fusey_radar_button")
                    )

                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Personalize Dinodex Cover",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = ParchmentLight
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = "Personalize Dinodex Cover Color",
                                tint = ArkAmber
                            )
                        },
                        onClick = {
                            isMenuExpanded = false
                            onOpenDinodexCover()
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("open_dinodex_cover_button")
                    )

                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (isSearchExpanded) "Close Search Bar" else "Search Dinosaurs",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = ParchmentLight
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (isSearchExpanded) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = "Search Dinosaurs",
                                tint = if (isSearchExpanded) ArkAmber else ParchmentTan
                            )
                        },
                        onClick = {
                            isMenuExpanded = false
                            onSearchToggle()
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("search_toggle_button")
                    )

                    HorizontalDivider(color = ArkAmber.copy(alpha = 0.25f))

                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Creator Dossier Approvals",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = ArkAmber
                                )
                                if (pendingApprovalCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .background(ArkAmber, RoundedCornerShape(8.dp))
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "$pendingApprovalCount",
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 10.sp,
                                            color = JournalLeatherDark
                                        )
                                    }
                                }
                            }
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Creator Dossier Approval Queue",
                                tint = ArkAmber
                            )
                        },
                        onClick = {
                            isMenuExpanded = false
                            onOpenCreatorApprovals()
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("open_creator_approvals_button")
                    )

                    HorizontalDivider(color = ArkAmber.copy(alpha = 0.25f))

                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Share App & Beta Updates",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = ParchmentLight
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share App & APK Updates",
                                tint = TekCyan
                            )
                        },
                        onClick = {
                            isMenuExpanded = false
                            onOpenShare()
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("share_app_top_bar_button")
                    )

                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Discord Tribe Hub",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = ParchmentLight
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Forum,
                                contentDescription = "Discord Tribe Hub",
                                tint = DiscordBlurple
                            )
                        },
                        onClick = {
                            isMenuExpanded = false
                            onOpenDiscord()
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("open_discord_button")
                    )

                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Donate via Cash App",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = CashAppGreen
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.AttachMoney,
                                contentDescription = "Donate via Cash App",
                                tint = CashAppGreen
                            )
                        },
                        onClick = {
                            isMenuExpanded = false
                            onOpenCashApp()
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("open_cashapp_donate_button")
                    )
                }
            }

            if (activeServerName != null) {
                Text(
                    text = activeServerName,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = TekCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 10.dp)
                )
            }
        }

        // Live Auto-Refresh (Ark, Wiki, Beaconapp) Status Bar — auto-hides 30s after refresh completes
        if (autoRefreshStatus.isRefreshing || parserStatus.isRunning || syncStatus.isSyncing) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .background(ArkAmber.copy(alpha = 0.15f), RoundedCornerShape(3.dp))
                    .border(0.8.dp, ArkAmber.copy(alpha = 0.5f), RoundedCornerShape(3.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "🔄 Auto-Refreshing Dossiers: ${autoRefreshStatus.statusMessage}",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = ArkAmber
                )
            }
        } else if (showCompletedRefreshBanner) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .background(TekCyan.copy(alpha = 0.15f), RoundedCornerShape(3.dp))
                    .border(0.8.dp, TekCyan.copy(alpha = 0.5f), RoundedCornerShape(3.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
                    .testTag("auto_refreshed_banner")
            ) {
                Text(
                    text = "✨ Dossiers Auto-Refreshed: ${autoRefreshStatus.statusMessage}",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = TekCyan
                )
            }
        }

        // Expandable Search Bar
        AnimatedVisibility(visible = isSearchExpanded) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = "Search by dino name, species, diet, mod...",
                        color = InkFaded,
                        fontSize = 12.sp
                    )
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .testTag("dossier_search_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = ParchmentLight,
                    unfocusedTextColor = ParchmentLight,
                    focusedBorderColor = ArkAmber,
                    unfocusedBorderColor = InkBrown,
                    focusedContainerColor = JournalLeatherCard,
                    unfocusedContainerColor = JournalLeatherCard
                ),
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = ParchmentDark,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun JournalFilterRow(
    modOrigin: String,
    diet: String,
    taming: String,
    map: String = "All",
    favoritesOnly: Boolean,
    onSelectModOrigin: (String) -> Unit,
    onSelectDiet: (String) -> Unit,
    onSelectTaming: (String) -> Unit,
    onSelectMap: (String) -> Unit = {},
    onToggleFavorites: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Favorites Chip
        FilterChip(
            selected = favoritesOnly,
            onClick = onToggleFavorites,
            label = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Bookmark,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "Favorites",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = ArkAmber,
                selectedLabelColor = JournalLeatherDark,
                containerColor = JournalLeatherCard,
                labelColor = ParchmentTan
            ),
            modifier = Modifier.height(28.dp)
        )

        // Map Filter Chips (Key Maps)
        listOf("The Island", "Scorched Earth", "The Center", "Aberration", "Extinction", "Genesis Part 1", "Genesis Part 2", "Lost Colony", "Ragnarok", "Valguero", "Astraeos", "Crystal Isles", "Lost Island", "Fjordor", "Thaloria", "The Volcano", "Aquatica").forEach { m ->
            val isSelected = map.equals(m, ignoreCase = true) ||
                    (m == "Fjordor" && (map.equals("fjordur", ignoreCase = true) || map.equals("fjordor", ignoreCase = true))) ||
                    (m == "Aquatica" && (map.equals("aquaria", ignoreCase = true) || map.equals("aquatica", ignoreCase = true)))
            FilterChip(
                selected = isSelected,
                onClick = { onSelectMap(if (isSelected) "All" else m) },
                label = {
                    Text(
                        text = m,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ArkAmber,
                    selectedLabelColor = Color.White,
                    containerColor = JournalLeatherCard,
                    labelColor = ParchmentTan
                ),
                modifier = Modifier.height(28.dp)
            )
        }

        // Mod Filter Chips
        listOf("All", "Official Only", "Modded Only").forEach { origin ->
            FilterChip(
                selected = modOrigin == origin,
                onClick = { onSelectModOrigin(origin) },
                label = {
                    Text(
                        text = origin,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = if (origin.contains("Modded")) StampModded else ArkAmber,
                    selectedLabelColor = JournalLeatherDark,
                    containerColor = JournalLeatherCard,
                    labelColor = ParchmentTan
                ),
                modifier = Modifier.height(28.dp)
            )
        }

        // Diet Filter Chips (All Ark Diet Types)
        com.example.ui.viewmodel.JournalViewModel.ALL_DIET_FILTERS.filter { it != "All" }.forEach { d ->
            val safeTag = d.lowercase().replace(" / ", "_").replace(" ", "_")
            FilterChip(
                selected = diet == d,
                onClick = { onSelectDiet(if (diet == d) "All" else d) },
                label = {
                    Text(
                        text = d,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ArkAmber,
                    selectedLabelColor = JournalLeatherDark,
                    containerColor = JournalLeatherCard,
                    labelColor = ParchmentTan
                ),
                modifier = Modifier
                    .height(28.dp)
                    .testTag("journal_filter_diet_$safeTag")
            )
        }

        // Taming Filter Chips
        listOf("Knockout", "Passive").forEach { t ->
            FilterChip(
                selected = taming == t,
                onClick = { onSelectTaming(if (taming == t) "All" else t) },
                label = {
                    Text(
                        text = t,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ArkAmber,
                    selectedLabelColor = JournalLeatherDark,
                    containerColor = JournalLeatherCard,
                    labelColor = ParchmentTan
                ),
                modifier = Modifier.height(28.dp)
            )
        }
    }
}

@Composable
fun DossierDictionaryPage(
    creature: com.example.data.CreatureEntity,
    currentPage: Int,
    totalPages: Int,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    tamingLevel: Int,
    tamingRate: Float,
    eggHatchRate: Float = 1.0f,
    babyMatureRate: Float = 1.0f,
    tamedSpecimens: List<com.example.data.TamedSpecimenEntity>,
    communityPreferences: com.example.data.CommunityPreferences,
    onLevelChange: (Int) -> Unit,
    onRateChange: (Float) -> Unit,
    onEggHatchRateChange: (Float) -> Unit = {},
    onBabyMatureRateChange: (Float) -> Unit = {},
    onToggleFavorite: () -> Unit,
    onOpenSpawnMap: () -> Unit = {},
    onOpenDiscordDialog: () -> Unit = {},
    onOpenCashAppDialog: () -> Unit = {},
    onDeleteCreature: (() -> Unit)?,
    onOpenCreateDossier: () -> Unit = {},
    onOpenCreatorSubmission: () -> Unit = {},
    pendingSubmissionCount: Int = 0,
    onOpenCreatorApprovals: () -> Unit = {},
    onUpdateLocalImageUri: ((String?) -> Unit)? = null,
    onAddTamedSpecimen: (String, Int, String, String, String) -> Unit,
    onDeleteTamedSpecimen: (com.example.data.TamedSpecimenEntity) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dossier_dictionary_page"),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = ParchmentLight),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(InkBrown.copy(alpha = 0.5f)))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Weathered Parchment Background Texture
            Image(
                painter = painterResource(id = R.drawable.bg_dossier_parchment),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                alpha = 0.45f
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Page Header (Common Name, Scientific Name, Ink Stamps)
                DossierPageHeader(
                    creature = creature,
                    currentPage = currentPage,
                    totalPages = totalPages,
                    onToggleFavorite = onToggleFavorite,
                    onOpenSpawnMap = onOpenSpawnMap,
                    onCreateOrEditDossier = onOpenCreateDossier,
                    onCreateCreatorSubmission = onOpenCreatorSubmission,
                    pendingSubmissionCount = pendingSubmissionCount,
                    onOpenCreatorApprovals = onOpenCreatorApprovals,
                    onDeleteCreature = onDeleteCreature
                )

                // Page Section Tabs
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = ParchmentTan.copy(alpha = 0.75f),
                    contentColor = InkBlack,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = if (selectedTab == 6) CashAppGreen else ArkAmber
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { onTabSelected(0) },
                        text = {
                            Text(
                                text = "LORE",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { onTabSelected(1) },
                        text = {
                            Text(
                                text = "TAMING",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { onTabSelected(2) },
                        text = {
                            Text(
                                text = "STATS",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 3,
                        onClick = { onTabSelected(3) },
                        text = {
                            Text(
                                text = "MAP",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 4,
                        onClick = { onTabSelected(4) },
                        text = {
                            Text(
                                text = "SERVER",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 5,
                        onClick = { onTabSelected(5) },
                        text = {
                            Text(
                                text = "HERD (${tamedSpecimens.size})",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 6,
                        onClick = { onTabSelected(6) },
                        text = {
                            Text(
                                text = "COMMUNITY",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == 6) DiscordBlurple else InkBlack
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 7,
                        onClick = { onTabSelected(7) },
                        text = {
                            Text(
                                text = "DONATIONS",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == 7) CashAppGreen else InkBlack
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Tab Content Body
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    when (selectedTab) {
                        0 -> DossierLoreCard(
                            creature = creature,
                            onUpdateLocalImageUri = onUpdateLocalImageUri,
                            onOpenCreateDossier = onOpenCreateDossier,
                            tamingLevel = tamingLevel,
                            tamingRate = tamingRate,
                            onLevelChange = onLevelChange,
                            onRateChange = onRateChange,
                            eggHatchRate = eggHatchRate,
                            babyMatureRate = babyMatureRate,
                            onEggHatchRateChange = onEggHatchRateChange,
                            onBabyMatureRateChange = onBabyMatureRateChange,
                            onOpenFullCalculator = { onTabSelected(1) }
                        )
                        1 -> DossierTamingCalculator(
                            creature = creature,
                            currentLevel = tamingLevel,
                            tamingRate = tamingRate,
                            onLevelChange = onLevelChange,
                            onRateChange = onRateChange,
                            onOpenCreateDossier = onOpenCreateDossier
                        )
                        2 -> DossierStatsCard(
                            creature = creature,
                            onOpenCreateDossier = onOpenCreateDossier
                        )
                        3 -> InteractiveSpawnMapSection(creature = creature)
                        4 -> DossierServerCommandCard(
                            creature = creature,
                            onOpenCreateDossier = onOpenCreateDossier
                        )
                        5 -> DossierTamedHerdCard(
                            creatureName = creature.name,
                            creatureId = creature.id,
                            specimens = tamedSpecimens,
                            onAddSpecimen = onAddTamedSpecimen,
                            onDeleteSpecimen = onDeleteTamedSpecimen
                        )
                        6 -> DossierCommunityDiscordTabContent(
                            creature = creature,
                            communityPreferences = communityPreferences,
                            onOpenDiscordDialog = onOpenDiscordDialog
                        )
                        7 -> DossierDonationsCashAppTabContent(
                            communityPreferences = communityPreferences,
                            onOpenCashAppDialog = onOpenCashAppDialog
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

/**
 * Community Tab Content (Tab 6): Dedicated EXCLUSIVELY to Discord tribe integration,
 * server clusters, multi-channel webhooks, and broadcasting creature dossiers.
 * Contains ZERO Cash App or payment elements.
 */
@Composable
fun DossierCommunityDiscordTabContent(
    creature: com.example.data.CreatureEntity,
    communityPreferences: com.example.data.CommunityPreferences,
    onOpenDiscordDialog: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var discordStatusMsg by remember { mutableStateOf<String?>(null) }
    var isBroadcasting by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Discord Interaction Card (Pure Discord options only)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("discord_tribe_dossier_card"),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = ParchmentTan.copy(alpha = 0.5f)),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = androidx.compose.ui.graphics.SolidColor(DiscordBlurple.copy(alpha = 0.8f))
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(DiscordBlurple),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Forum,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "DISCORD TRIBE HUB",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = InkBlack
                            )
                            Text(
                                text = "Tribe: ${communityPreferences.discordTribeName}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = InkBrown
                            )
                        }
                    }

                    // Connected Status Tag
                    Box(
                        modifier = Modifier
                            .background(
                                if (communityPreferences.discordWebhookUrl.isNotBlank()) DiscordBlurple.copy(alpha = 0.15f) else InkBrown.copy(alpha = 0.1f),
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (communityPreferences.discordWebhookUrl.isNotBlank()) "ACTIVE WEBHOOK" else "SETUP NEEDED",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = if (communityPreferences.discordWebhookUrl.isNotBlank()) DiscordBlurple else InkBrown
                        )
                    }
                }

                Text(
                    text = "Broadcast this ${creature.name} dossier, spawn locations, and taming stats directly into your Discord tribe channel, server webhook, or connected cluster.",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = InkFaded
                )

                // Transmit Dossier Button
                Button(
                    onClick = {
                        if (communityPreferences.discordWebhookUrl.isBlank()) {
                            onOpenDiscordDialog()
                        } else {
                            coroutineScope.launch {
                                isBroadcasting = true
                                discordStatusMsg = "Broadcasting ${creature.name} to Discord..."
                                val result = com.example.data.DiscordIntegrationManager.transmitDossierToDiscord(
                                    webhookUrl = communityPreferences.discordWebhookUrl,
                                    creature = creature
                                )
                                isBroadcasting = false
                                discordStatusMsg = if (result.isSuccess) {
                                    "✓ Transmitted ${creature.name} dossier to Discord!"
                                } else {
                                    result.exceptionOrNull()?.message ?: "Discord webhook error. Tap settings to verify URL."
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DiscordBlurple,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(6.dp),
                    enabled = !isBroadcasting,
                    modifier = Modifier.fillMaxWidth().testTag("post_dossier_to_discord_button")
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBroadcasting) "TRANSMITTING..." else "POST DOSSIER TO DISCORD",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (discordStatusMsg != null) {
                    Text(
                        text = discordStatusMsg!!,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (discordStatusMsg!!.contains("✓")) DiscordBlurple else InkBrown
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenDiscordDialog,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = JournalLeatherDark,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.weight(1f).testTag("open_discord_hub_button")
                    ) {
                        Text("Config Webhooks & Cluster", fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(communityPreferences.discordInviteUrl)).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            try {
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Could not open Discord", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Join Server", fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = InkBlack)
                    }
                }
            }
        }
    }
}

/**
 * Donations Tab Content (Tab 7): Dedicated EXCLUSIVELY to Cash App donations and QR code.
 * Contains ZERO Discord elements.
 */
@Composable
fun DossierDonationsCashAppTabContent(
    communityPreferences: com.example.data.CommunityPreferences,
    onOpenCashAppDialog: () -> Unit
) {
    val context = LocalContext.current
    val cashAppUrl = "https://cash.app/$${communityPreferences.cashtag.removePrefix("$")}"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Cash App Donation Card (Pure Cash App options only)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cashapp_donation_dossier_card"),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = ParchmentTan.copy(alpha = 0.5f)),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = androidx.compose.ui.graphics.SolidColor(CashAppGreen.copy(alpha = 0.8f))
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(CashAppGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CASH APP DONATIONS",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = InkBlack
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(CashAppGreen.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "$${communityPreferences.cashtag}",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            color = CashAppGreen
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // High Contrast QR Code Canvas
                Box(
                    modifier = Modifier
                        .background(Color.White, RoundedCornerShape(8.dp))
                        .border(1.5.dp, CashAppGreen.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    QrCodeCanvas(
                        payload = cashAppUrl,
                        modifier = Modifier.size(165.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Scan with Cash App or Phone Camera",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = InkBrown,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = communityPreferences.donationNote,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = InkFaded,
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(cashAppUrl)).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            try {
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Could not open browser: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CashAppGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.weight(1f).testTag("open_cashapp_url_button")
                    ) {
                        Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Open Cash App", fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Cash App Tag", "$${communityPreferences.cashtag}"))
                            Toast.makeText(context, "Copied $${communityPreferences.cashtag} to clipboard", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.weight(1f).testTag("copy_cashtag_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp), tint = InkBlack)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy \$Cashtag", fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = InkBlack)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedButton(
                    onClick = onOpenCashAppDialog,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Donation Details & Settings", fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = InkBlack)
                }
            }
        }
    }
}

@Composable
fun DictionaryBottomNavigation(
    currentPage: Int,
    totalPages: Int,
    onPrevPage: () -> Unit,
    onNextPage: () -> Unit,
    onPageSliderChange: (Int) -> Unit,
    onRandomPage: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(JournalLeatherDark)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Previous Page Button
            IconButton(
                onClick = onPrevPage,
                enabled = currentPage > 1,
                modifier = Modifier
                    .size(38.dp)
                    .testTag("prev_page_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Previous Page",
                    tint = if (currentPage > 1) ArkAmber else InkFaded.copy(alpha = 0.4f)
                )
            }

            // Page scrubber slider
            Column(
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PAGE $currentPage OF $totalPages",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = ParchmentTan
                    )
                }

                if (totalPages > 1) {
                    Slider(
                        value = currentPage.toFloat(),
                        onValueChange = { onPageSliderChange(it.toInt()) },
                        valueRange = 1f..totalPages.toFloat(),
                        steps = if (totalPages > 2) totalPages - 2 else 0,
                        colors = SliderDefaults.colors(
                            thumbColor = ArkAmber,
                            activeTrackColor = ArkAmber,
                            inactiveTrackColor = JournalLeatherCard
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .testTag("page_scrubber_slider")
                    )
                }
            }

            // Next Page Button
            IconButton(
                onClick = onNextPage,
                enabled = currentPage < totalPages,
                modifier = Modifier
                    .size(38.dp)
                    .testTag("next_page_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Next Page",
                    tint = if (currentPage < totalPages) ArkAmber else InkFaded.copy(alpha = 0.4f)
                )
            }

            // Flip to Random Button
            IconButton(
                onClick = onRandomPage,
                modifier = Modifier
                    .size(38.dp)
                    .testTag("random_page_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Casino,
                    contentDescription = "Flip to Random Specimen",
                    tint = TekCyan,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyDossierState(
    searchQuery: String,
    onClearFilters: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(JournalLeatherCard, RoundedCornerShape(8.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = ArkAmber,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "NO CREATURE PAGES FOUND",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = ParchmentLight
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (searchQuery.isNotBlank()) "No records match '$searchQuery'." else "No creatures match the active filters.",
                fontSize = 12.sp,
                color = InkFaded
            )
            Spacer(modifier = Modifier.height(14.dp))
            androidx.compose.material3.Button(
                onClick = onClearFilters,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = ArkAmber,
                    contentColor = JournalLeatherDark
                ),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = "RESET ALL FILTERS",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun GridCollectionBottomBar(
    totalCount: Int,
    onRandomPage: () -> Unit,
    onOpenCurrentPage: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(JournalLeatherDark)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(ArkAmber)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "CATALOG: $totalCount SPECIMENS",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ParchmentTan
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = onRandomPage,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("grid_random_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Casino,
                        contentDescription = "Random Specimen",
                        tint = TekCyan,
                        modifier = Modifier.size(20.dp)
                    )
                }

                androidx.compose.material3.Button(
                    onClick = onOpenCurrentPage,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = ArkAmber,
                        contentColor = JournalLeatherDark
                    ),
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("grid_read_dossier_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "READ DOSSIER",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

