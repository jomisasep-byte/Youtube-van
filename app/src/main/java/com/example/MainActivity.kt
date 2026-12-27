package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Whatsapp
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.model.ShinobiScreen
import com.example.model.SoundCategory
import com.example.model.UiStatus
import com.example.ui.ShinobiViewModel
import com.example.ui.components.ShinobiDynamicBackground
import com.example.ui.components.ShinobiTopHeader
import com.example.ui.components.accentColorFor
import com.example.ui.screens.ChannelResearchScreen
import com.example.ui.screens.CompetitorAnalysisScreen
import com.example.ui.screens.ContentIdeasScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.KeywordExplorerScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SeoAnalyzerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ThumbnailResearchScreen
import com.example.ui.screens.TrendingScreen
import com.example.ui.screens.VideoAnalyzerScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.screens.YouTubeResearchScreen
import com.example.ui.theme.ChakraAmber
import com.example.ui.theme.ChakraOrange
import com.example.ui.theme.ChidoriBlue
import com.example.ui.theme.ChidoriCyan
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RinneganViolet
import com.example.ui.theme.SharinganRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.YouTubeRivankhandTheme
import com.example.util.WhatsAppHelper
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            YouTubeRivankhandTheme {
                ShinobiAppRoot()
            }
        }
    }
}

@Composable
fun ShinobiAppRoot(vm: ShinobiViewModel = viewModel()) {
    val context = LocalContext.current
    val state by vm.state.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val history by vm.history.collectAsStateWithLifecycle()
    val reports by vm.reports.collectAsStateWithLifecycle()
    val quota by vm.todayQuota.collectAsStateWithLifecycle()
    val cacheCount by vm.cacheCount.collectAsStateWithLifecycle()

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val openWhatsApp: () -> Unit = {
        vm.playSound(SoundCategory.CLICK)
        WhatsAppHelper.openWhatsApp(context)
    }

    // Handle Android Back button cleanly across drawer & screen stack
    BackHandler(enabled = drawerState.isOpen || (state.hasEnteredApp && state.currentScreen != ShinobiScreen.DASHBOARD)) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            vm.navigateBack()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Dynamic Dual-State Naruto & Sasuke Inspired Background
        ShinobiDynamicBackground(
            mode = settings.backgroundMode,
            isWelcome = !state.hasEnteredApp,
            innerOpacity = settings.backgroundOpacity,
            blurEnabled = settings.blurEnabled,
            lowAnimation = settings.lowAnimationMode
        )

        if (!state.hasEnteredApp) {
            WelcomeScreen(
                lowAnimation = settings.lowAnimationMode,
                onEnter = vm::enterApp,
                onWhatsAppClick = openWhatsApp
            )
        } else {
            val bottomTabs = listOf(
                ShinobiScreen.DASHBOARD,
                ShinobiScreen.YOUTUBE_RESEARCH,
                ShinobiScreen.CHANNEL_RESEARCH,
                ShinobiScreen.TRENDING,
                ShinobiScreen.FAVORITES
            )

            ModalNavigationDrawer(
                drawerState = drawerState,
                scrimColor = ObsidianVoid.copy(alpha = 0.72f),
                drawerContent = {
                    ShinobiDrawerSheet(
                        currentScreen = state.currentScreen,
                        onSelectScreen = { target ->
                            scope.launch { drawerState.close() }
                            vm.navigateTo(target)
                        },
                        onWhatsAppClick = {
                            scope.launch { drawerState.close() }
                            openWhatsApp()
                        }
                    )
                }
            ) {
                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    topBar = {
                        ShinobiTopHeader(
                            onOpenMenu = {
                                vm.playSound(SoundCategory.MENU)
                                scope.launch { drawerState.open() }
                            },
                            onWhatsAppClick = openWhatsApp,
                            soundEnabled = settings.sound.enabled && !settings.sound.silentMode,
                            onToggleSound = { vm.setSoundEnabled(!(settings.sound.enabled && !settings.sound.silentMode)) },
                            screenLabel = if (state.currentScreen == ShinobiScreen.DASHBOARD) null else state.currentScreen.title.uppercase()
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = ObsidianVoid.copy(alpha = 0.94f),
                            windowInsets = WindowInsets.navigationBars,
                            tonalElevation = 0.dp
                        ) {
                            bottomTabs.forEach { tab ->
                                val selected = state.currentScreen == tab
                                val accent = accentColorFor(tab.accentRole)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { vm.navigateTo(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.title
                                        )
                                    },
                                    label = {
                                        Text(
                                            tab.shortTitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = accent,
                                        selectedTextColor = accent,
                                        indicatorColor = accent.copy(alpha = 0.16f),
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AnimatedContent(
                            targetState = state.currentScreen,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "screen_switch"
                        ) { screen ->
                            when (screen) {
                                ShinobiScreen.DASHBOARD -> DashboardScreen(
                                    state = state,
                                    favorites = favorites,
                                    history = history,
                                    quota = quota,
                                    onNavigate = { vm.navigateTo(it) },
                                    onQuickSearch = { q ->
                                        vm.navigateTo(ShinobiScreen.YOUTUBE_RESEARCH)
                                        vm.runSearch(q)
                                    },
                                    onAnalyzeVideo = { vm.inspectVideoAndNavigate(it) },
                                    onTestConnection = vm::testApiConnection,
                                    onLoadTrending = { vm.loadTrending(bypassCache = true) }
                                )

                                ShinobiScreen.YOUTUBE_RESEARCH -> YouTubeResearchScreen(
                                    state = state,
                                    favorites = favorites,
                                    defaultExportFormat = settings.defaultExportFormat,
                                    onQueryChange = vm::updateSearchQuery,
                                    onFiltersChange = vm::updateSearchFilters,
                                    onSearch = { vm.runSearch() },
                                    onLoadMore = vm::loadMoreSearch,
                                    onSortChange = vm::updateSearchSort,
                                    onToggleSaveVideo = vm::toggleVideoFavorite,
                                    onSaveKeyword = { vm.saveKeywordFavorite(it, "YouTube Research") },
                                    onAnalyzeVideo = vm::inspectVideoAndNavigate,
                                    onSeoAudit = vm::loadVideoIntoSeo,
                                    onOpenUrl = { WhatsAppHelper.openUrl(context, it) },
                                    onExport = { vids ->
                                        vm.exportVideosReport("Research_${state.searchQuery}", state.searchQuery, vids, settings.defaultExportFormat)
                                    },
                                    onOpenSettings = { vm.navigateTo(ShinobiScreen.SETTINGS) }
                                )

                                ShinobiScreen.CHANNEL_RESEARCH -> ChannelResearchScreen(
                                    state = state,
                                    favorites = favorites,
                                    onQueryChange = vm::updateChannelQuery,
                                    onSearch = { vm.searchChannel() },
                                    onSaveChannel = vm::toggleChannelFavorite,
                                    onCompareChannel = { ch ->
                                        vm.addCompetitorChannel(ch.id)
                                        vm.navigateTo(ShinobiScreen.COMPETITOR_ANALYSIS)
                                    },
                                    onGenerateIdeas = { seed ->
                                        vm.generateContentIdeas(seed)
                                        vm.navigateTo(ShinobiScreen.CONTENT_IDEAS)
                                    },
                                    onExportChannel = { ch -> vm.exportChannelReport(ch, settings.defaultExportFormat) },
                                    onToggleSaveVideo = vm::toggleVideoFavorite,
                                    onAnalyzeVideo = vm::inspectVideoAndNavigate,
                                    onSeoAudit = vm::loadVideoIntoSeo,
                                    onOpenUrl = { WhatsAppHelper.openUrl(context, it) },
                                    onOpenSettings = { vm.navigateTo(ShinobiScreen.SETTINGS) }
                                )

                                ShinobiScreen.TRENDING -> TrendingScreen(
                                    state = state,
                                    favorites = favorites,
                                    onFilterChange = vm::updateTrendingFilter,
                                    onRefresh = { vm.loadTrending(bypassCache = true) },
                                    onToggleSaveVideo = vm::toggleVideoFavorite,
                                    onAnalyzeVideo = vm::inspectVideoAndNavigate,
                                    onSeoAudit = vm::loadVideoIntoSeo,
                                    onOpenUrl = { WhatsAppHelper.openUrl(context, it) },
                                    onExport = { vids ->
                                        vm.exportVideosReport("Trending_${state.trendingRegion}", "Trending ${state.trendingRegion}", vids, settings.defaultExportFormat)
                                    },
                                    onOpenSettings = { vm.navigateTo(ShinobiScreen.SETTINGS) }
                                )

                                ShinobiScreen.COMPETITOR_ANALYSIS -> CompetitorAnalysisScreen(
                                    state = state,
                                    onQueryChange = vm::updateCompetitorQuery,
                                    onAddChannel = { vm.addCompetitorChannel() },
                                    onRemoveChannel = vm::removeCompetitor
                                )

                                ShinobiScreen.KEYWORD_EXPLORER -> KeywordExplorerScreen(
                                    state = state,
                                    onQueryChange = vm::updateKeywordQuery,
                                    onExplore = vm::exploreKeyword,
                                    onSaveKeyword = vm::saveKeywordFavorite,
                                    onGenerateIdeas = { seed ->
                                        vm.generateContentIdeas(seed)
                                        vm.navigateTo(ShinobiScreen.CONTENT_IDEAS)
                                    },
                                    onOpenSettings = { vm.navigateTo(ShinobiScreen.SETTINGS) }
                                )

                                ShinobiScreen.VIDEO_ANALYZER -> VideoAnalyzerScreen(
                                    state = state,
                                    onInputChange = vm::updateVideoInput,
                                    onAnalyze = { vm.analyzeVideoByInput() },
                                    onSaveVideo = vm::toggleVideoFavorite,
                                    onLoadIntoSeo = vm::loadVideoIntoSeo,
                                    onOpenUrl = { WhatsAppHelper.openUrl(context, it) },
                                    onOpenSettings = { vm.navigateTo(ShinobiScreen.SETTINGS) }
                                )

                                ShinobiScreen.SEO_ANALYZER -> SeoAnalyzerScreen(
                                    state = state,
                                    onUpdateFields = vm::updateSeoFields,
                                    onCalculate = vm::runSeoAudit
                                )

                                ShinobiScreen.THUMBNAIL_RESEARCH -> ThumbnailResearchScreen(
                                    state = state,
                                    allVideos = vm.getAllAvailableVideos(),
                                    onFilterChange = vm::setThumbnailNicheFilter,
                                    onSaveReference = vm::toggleVideoFavorite,
                                    onOpenUrl = { WhatsAppHelper.openUrl(context, it) },
                                    onGoResearch = { vm.navigateTo(ShinobiScreen.YOUTUBE_RESEARCH) }
                                )

                                ShinobiScreen.CONTENT_IDEAS -> ContentIdeasScreen(
                                    state = state,
                                    onSeedChange = vm::updateIdeasSeed,
                                    onGenerate = { vm.generateContentIdeas() }
                                )

                                ShinobiScreen.FAVORITES -> FavoritesScreen(
                                    favorites = favorites,
                                    onDelete = vm::deleteFavorite,
                                    onOpenUrl = { WhatsAppHelper.openUrl(context, it) },
                                    onOpenKeyword = { kw ->
                                        vm.navigateTo(ShinobiScreen.KEYWORD_EXPLORER)
                                        vm.exploreKeyword(kw)
                                    },
                                    onExport = { vm.exportFavoritesReport(settings.defaultExportFormat) }
                                )

                                ShinobiScreen.SEARCH_HISTORY -> HistoryScreen(
                                    history = history,
                                    onRerun = { item ->
                                        when (item.type) {
                                            "CHANNEL" -> {
                                                vm.navigateTo(ShinobiScreen.CHANNEL_RESEARCH)
                                                vm.searchChannel(item.query)
                                            }
                                            "KEYWORD" -> {
                                                vm.navigateTo(ShinobiScreen.KEYWORD_EXPLORER)
                                                vm.exploreKeyword(item.query)
                                            }
                                            "VIDEO" -> {
                                                vm.navigateTo(ShinobiScreen.VIDEO_ANALYZER)
                                                vm.analyzeVideoByInput(item.query)
                                            }
                                            else -> {
                                                vm.navigateTo(ShinobiScreen.YOUTUBE_RESEARCH)
                                                vm.runSearch(item.query)
                                            }
                                        }
                                    },
                                    onDelete = vm::deleteHistoryItem,
                                    onClearAll = vm::clearAllHistory,
                                    onExport = { vm.exportHistoryReport(settings.defaultExportFormat) }
                                )

                                ShinobiScreen.REPORTS -> ReportsScreen(
                                    state = state,
                                    favorites = favorites,
                                    history = history,
                                    reportLogs = reports,
                                    defaultFormat = settings.defaultExportFormat,
                                    onExportSearch = { fmt ->
                                        val vids = (state.searchResults as? UiStatus.Success)?.data.orEmpty()
                                        vm.exportVideosReport("Research_${state.searchQuery}", state.searchQuery, vids, fmt)
                                    },
                                    onExportTrending = { fmt ->
                                        val vids = (state.trendingResults as? UiStatus.Success)?.data.orEmpty()
                                        vm.exportVideosReport("Trending_${state.trendingRegion}", "Trending ${state.trendingRegion}", vids, fmt)
                                    },
                                    onExportChannel = { fmt ->
                                        val ch = (state.channelResult as? UiStatus.Success)?.data
                                        if (ch != null) vm.exportChannelReport(ch, fmt)
                                    },
                                    onExportFavorites = vm::exportFavoritesReport,
                                    onExportHistory = vm::exportHistoryReport
                                )

                                ShinobiScreen.SETTINGS -> SettingsScreen(
                                    state = state,
                                    settings = settings,
                                    cacheCount = cacheCount,
                                    onSaveApiKey = vm::saveApiKeyOverride,
                                    onTestConnection = vm::testApiConnection,
                                    onBackgroundMode = vm::setBackgroundMode,
                                    onOpacityChange = vm::setBackgroundOpacity,
                                    onBlurToggle = vm::setBlurEnabled,
                                    onLowAnimationToggle = vm::setLowAnimationMode,
                                    onSoundEnabled = vm::setSoundEnabled,
                                    onSilentMode = vm::setSilentMode,
                                    onSoundVolume = vm::setSoundVolume,
                                    onToggleSoundCategory = vm::toggleSoundCategory,
                                    onPreviewSound = vm::playSound,
                                    onDefaultRegion = vm::setDefaultRegion,
                                    onDefaultExport = vm::setDefaultExportFormat,
                                    onClearCache = vm::clearCache,
                                    onClearHistory = vm::clearAllHistory,
                                    onClearFavorites = vm::clearAllFavorites,
                                    onWhatsAppClick = openWhatsApp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShinobiDrawerSheet(
    currentScreen: ShinobiScreen,
    onSelectScreen: (ShinobiScreen) -> Unit,
    onWhatsAppClick: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = ObsidianSurface.copy(alpha = 0.97f),
        drawerContentColor = TextPrimary,
        modifier = Modifier.width(292.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 14.dp)
        ) {
            // Drawer Brand Banner
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                AsyncImage(
                    model = R.drawable.img_emblem_ninja,
                    contentDescription = stringResource(R.string.cd_app_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(44.dp).clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(stringResource(R.string.brand_title), style = MaterialTheme.typography.displayMedium.copy(fontSize = 14.sp), color = TextPrimary)
                    Text(stringResource(R.string.brand_subtitle), style = MaterialTheme.typography.labelSmall, color = ChakraAmber)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Brush.horizontalGradient(listOf(ChakraOrange, SharinganRed, RinneganViolet, ChidoriBlue)))
            )
            Spacer(modifier = Modifier.height(10.dp))

            // All 14 Menus
            ShinobiScreen.entries.forEach { screen ->
                val selected = currentScreen == screen
                val accent = accentColorFor(screen.accentRole)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) accent.copy(alpha = 0.18f) else Color.Transparent,
                    border = if (selected) BorderStroke(1.dp, accent.copy(alpha = 0.6f)) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectScreen(screen) }
                        .testTag("drawer_${screen.route}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (selected) screen.selectedIcon else screen.unselectedIcon,
                            contentDescription = null,
                            tint = if (selected) accent else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(screen.title, style = MaterialTheme.typography.titleSmall, color = if (selected) TextPrimary else TextSecondary)
                            Text(screen.subtitle, style = MaterialTheme.typography.labelSmall, color = if (selected) accent else TextSecondary.copy(alpha = 0.65f), maxLines = 1)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ObsidianElevated,
                border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onWhatsAppClick)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.Whatsapp, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("WA: ${stringResource(R.string.whatsapp_display)}", style = MaterialTheme.typography.labelLarge, color = ChidoriCyan)
                }
            }
        }
    }
}
