package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.coerceAtMost
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import com.example.R
import com.example.audio.TtsEngineState
import com.example.data.HanziCurriculumData
import com.example.data.PinyinCurriculum
import com.example.model.DailyTaskSessionState
import com.example.ui.components.AppBitmapCache
import com.example.ui.components.AsyncDrawableImage
import com.example.ui.components.CustomGalleryManagerDialog
import com.example.ui.components.DailyTaskDialog
import com.example.ui.components.ParentMathGateDialog
import com.example.ui.components.StarBadgePill
import com.example.ui.screens.BlendingLabScreen
import com.example.ui.screens.ExploreCardsScreen
import com.example.ui.screens.HanziDetailScreen
import com.example.ui.screens.HanziGardenScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ParentGuideSheet
import com.example.ui.screens.PinyinDetailScreen
import com.example.ui.screens.QuizGameScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

const val ROUTE_HOME = "home"
const val ROUTE_CARDS = "cards"
const val ROUTE_BLEND = "blend"
const val ROUTE_HANZI = "hanzi"
const val ROUTE_QUIZ = "quiz"
const val ROUTE_DETAIL = "detail/{pinyinId}"
const val ROUTE_HANZI_DETAIL = "hanzi_detail/{hanziId}"

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelDestinations = listOf(
    NavDestinationItem(ROUTE_HOME, "乐园", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavDestinationItem(ROUTE_CARDS, "字母卡", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories, "nav_cards"),
    NavDestinationItem(ROUTE_BLEND, "拼读", Icons.Rounded.Extension, Icons.Outlined.Extension, "nav_blend"),
    NavDestinationItem(ROUTE_HANZI, "识字", Icons.Rounded.Brush, Icons.Outlined.Brush, "nav_hanzi"),
    NavDestinationItem(ROUTE_QUIZ, "闯关", Icons.Rounded.SportsEsports, Icons.Outlined.SportsEsports, "nav_quiz")
)

private val topLevelRouteSet: Set<String> = topLevelDestinations.mapTo(hashSetOf()) { it.route }

@Composable
fun PinyinApp(
    viewModel: PinyinViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelNav = currentRoute in topLevelRouteSet

    val context = LocalContext.current
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val res = context.resources
            AppBitmapCache.decodeSampledResource(res, R.drawable.img_launcher_mascot, 160)
            AppBitmapCache.decodeSampledResource(res, R.drawable.img_hero_garden, 640)
            AppBitmapCache.decodeSampledResource(res, R.drawable.img_mascot_cheer, 360)
            AppBitmapCache.decodeSampledResource(res, R.drawable.img_blend_train, 640)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, uiState.ttsState) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && uiState.ttsState !is TtsEngineState.Ready) {
                viewModel.retryAudioInit()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var showParentGuide by remember { mutableStateOf(false) }
    var showParentMathGate by remember { mutableStateOf(false) }
    var showCustomGalleryManager by remember { mutableStateOf(false) }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val contentMaxWidth = (if (showTopLevelNav && useRail) (maxWidth - 80.dp).coerceAtLeast(0.dp) else maxWidth)
            .coerceAtMost(1200.dp)

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showTopLevelNav && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNav && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        header = {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
                            ) {
                                AsyncDrawableImage(
                                    resId = R.drawable.img_launcher_mascot,
                                    contentDescription = "小雪学拼音头像",
                                    contentScale = ContentScale.Crop,
                                    maxDimPx = 160,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .border(
                                            BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
                                            CircleShape
                                        )
                                )
                                StarBadgePill(stars = uiState.stats.totalStars)
                            }
                        },
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.height(8.dp))
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            topLevelDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOME,
                        enterTransition = { fadeIn(animationSpec = tween(140)) },
                        exitTransition = { fadeOut(animationSpec = tween(140)) },
                        popEnterTransition = { fadeIn(animationSpec = tween(140)) },
                        popExitTransition = { fadeOut(animationSpec = tween(140)) },
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 1200.dp)
                    ) {
                        composable(ROUTE_HOME) {
                            HomeScreen(
                                uiState = uiState,
                                availableWidth = contentMaxWidth,
                                onOpenCategory = { category ->
                                    viewModel.setExploreCategoryFilter(category)
                                    navigateTopLevel(ROUTE_CARDS)
                                },
                                onOpenDetail = { item ->
                                    navController.navigate("detail/${item.id}")
                                },
                                onSpeakFeatured = { item ->
                                    viewModel.speakPinyinItem(item)
                                },
                                onStartDailyTask = viewModel::startDailyTask,
                                onNavigateToBlend = { navigateTopLevel(ROUTE_BLEND) },
                                onNavigateToQuiz = { navigateTopLevel(ROUTE_QUIZ) },
                                onNavigateToHanzi = { navigateTopLevel(ROUTE_HANZI) },
                                onOpenParentGuide = { showParentGuide = true },
                                onPlayCatMeow = { phrase -> viewModel.playCatMeow(phrase) },
                                onNextEncouragement = { viewModel.nextEncouragement(speakAloud = false) },
                                onSpeakEncouragement = viewModel::speakCurrentEncouragement,
                                onOpenTtsInstall = { openInstallTtsData(context, uiState.ttsState) },
                                onOpenTtsSettings = { openTtsSettings(context) },
                                onRetryAudio = viewModel::retryAudioInit
                            )
                        }

                        composable(ROUTE_CARDS) {
                            ExploreCardsScreen(
                                uiState = uiState,
                                availableWidth = contentMaxWidth,
                                onSelectFilter = viewModel::setExploreFilter,
                                onToggleQuickListen = viewModel::toggleQuickListenMode,
                                onCardTap = { item ->
                                    if (uiState.quickListenMode) {
                                        viewModel.speakPinyinItem(item)
                                    } else {
                                        navController.navigate("detail/${item.id}")
                                    }
                                },
                                onSpeakItem = viewModel::speakPinyinItem,
                                onSpeakTone = viewModel::speakToneExample,
                                onToggleMastered = viewModel::toggleMastered,
                                onCompleteTracing = viewModel::completeTracing,
                                onTracingRejected = viewModel::playTracingRetrySound
                            )
                        }

                        composable(
                            route = ROUTE_DETAIL,
                            arguments = listOf(navArgument("pinyinId") { type = NavType.StringType })
                        ) { entry ->
                            val pinyinId = entry.arguments?.getString("pinyinId")
                            val item = PinyinCurriculum.findById(pinyinId ?: "") ?: PinyinCurriculum.allItems.first()
                            PinyinDetailScreen(
                                item = item,
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onSpeakItem = { viewModel.speakPinyinItem(item) },
                                onSpeakTone = { tone -> viewModel.speakToneExample(item, tone) },
                                onToggleMastered = { viewModel.toggleMastered(item.id) },
                                onCompleteTracing = { viewModel.completeTracing(item.id) },
                                onNavigateItem = { target ->
                                    navController.navigate("detail/${target.id}") {
                                        popUpTo(ROUTE_DETAIL) { inclusive = true }
                                    }
                                },
                                onStartVoiceCoach = { mode -> viewModel.startPinyinVoiceCoach(item, mode) },
                                onStopVoiceCoach = viewModel::stopVoiceCoach,
                                onTracingRejected = viewModel::playTracingRetrySound
                            )
                        }

                        composable(ROUTE_HANZI) {
                            HanziGardenScreen(
                                uiState = uiState,
                                availableWidth = contentMaxWidth,
                                onSelectUnit = viewModel::setSelectedHanziUnit,
                                onOpenHanziDetail = { item ->
                                    navController.navigate("hanzi_detail/${item.id}")
                                },
                                onSpeakHanzi = viewModel::speakHanziItem,
                                onSpeakBasicStroke = viewModel::speakBasicStroke,
                                onSpeakRadical = viewModel::speakRadical,
                                onSpeakCoachPhrase = viewModel::speakCoachPhrase,
                                onCompleteBasicStrokeTracing = viewModel::completeBasicStrokeTracing,
                                onTracingRejected = viewModel::playTracingRetrySound,
                                onRewardGameStars = viewModel::rewardHanziGameStars
                            )
                        }

                        composable(
                            route = ROUTE_HANZI_DETAIL,
                            arguments = listOf(navArgument("hanziId") { type = NavType.StringType })
                        ) { entry ->
                            val hanziId = entry.arguments?.getString("hanziId").orEmpty()
                            val hanzi = HanziCurriculumData.findById(hanziId) ?: HanziCurriculumData.allItems.first()
                            HanziDetailScreen(
                                item = hanzi,
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onSpeakItem = { viewModel.speakHanziItem(hanzi) },
                                onSpeakPhrase = viewModel::speakCoachPhrase,
                                onSpeakStrokeStep = viewModel::speakStrokeStepCue,
                                onToggleMastered = { viewModel.toggleHanziMastered(hanzi.id) },
                                onCompleteTracing = { viewModel.completeHanziTracing(hanzi) },
                                onStartVoiceCoach = { mode -> viewModel.startHanziVoiceCoach(hanzi, mode) },
                                onStopVoiceCoach = viewModel::stopVoiceCoach,
                                onNavigateItem = { target ->
                                    navController.navigate("hanzi_detail/${target.id}") {
                                        popUpTo(ROUTE_HANZI_DETAIL) { inclusive = true }
                                    }
                                },
                                onTracingRejected = viewModel::playTracingRetrySound
                            )
                        }

                        composable(ROUTE_BLEND) {
                            BlendingLabScreen(
                                state = uiState.blendingState,
                                availableWidth = contentMaxWidth,
                                onSelectInitial = viewModel::selectBlendInitial,
                                onSelectFinal = viewModel::selectBlendFinal,
                                onSelectTone = viewModel::selectBlendTone,
                                onSpeakInitial = viewModel::speakBlendInitial,
                                onSpeakFinal = viewModel::speakBlendFinal,
                                onSpeakResult = viewModel::speakCurrentBlend,
                                onRandomize = viewModel::randomizeBlend,
                                onSelectBatchItem = viewModel::selectBlendFromBatch,
                                onSpeakBatch = viewModel::speakBlendBatch
                            )
                        }

                        composable(ROUTE_QUIZ) {
                            QuizGameScreen(
                                quizState = uiState.quizState,
                                stats = uiState.stats,
                                availableWidth = contentMaxWidth,
                                rewardCards = uiState.allRewardCards,
                                rewardProgressMap = uiState.rewardProgressMap,
                                wrongPinyinRecords = uiState.wrongPinyinRecords,
                                onStartQuiz = viewModel::startQuiz,
                                onStartWrongReview = viewModel::startWrongPinyinReview,
                                onSpeakPinyinById = viewModel::speakPinyinById,
                                onOpenPinyinDetail = { pinyinId ->
                                    navController.navigate("detail/$pinyinId")
                                },
                                onMarkWrongMastered = viewModel::markWrongPinyinMastered,
                                onClearAllWrong = viewModel::clearAllWrongPinyin,
                                onReplayAudio = viewModel::replayQuizAudio,
                                onSubmitAnswer = viewModel::submitQuizAnswer,
                                onNextQuestion = viewModel::nextQuizQuestion,
                                onExitToModes = viewModel::exitQuizToModes,
                                onPlayCatMeow = { phrase -> viewModel.playCatMeow(phrase) },
                                onPlayCelebration = viewModel::playCatCelebrationSound,
                                onSpeakBadgeCheer = viewModel::speakAchievementCheer
                            )
                        }
                    }
                }
            }
        }
    }

    if (showParentGuide) {
        ParentGuideSheet(
            preferences = uiState.preferences,
            ttsState = uiState.ttsState,
            onSetSlowSpeech = viewModel::setSlowSpeech,
            onSetAutoPronounce = viewModel::setAutoPronounce,
            onSetToneChime = viewModel::setToneChimeEnabled,
            onTestVoice = viewModel::testTtsVoice,
            onOpenTtsInstall = { openInstallTtsData(context, uiState.ttsState) },
            onOpenTtsSettings = { openTtsSettings(context) },
            onRetryAudio = viewModel::retryAudioInit,
            onRequestHiddenGallery = {
                showParentGuide = false
                showParentMathGate = true
            },
            onResetProgress = viewModel::resetAllProgress,
            onDismiss = { showParentGuide = false }
        )
    }

    if (showParentMathGate) {
        ParentMathGateDialog(
            onVerified = {
                showParentMathGate = false
                showCustomGalleryManager = true
            },
            onDismiss = { showParentMathGate = false }
        )
    }

    if (showCustomGalleryManager) {
        CustomGalleryManagerDialog(
            customCards = uiState.allRewardCards.filter { it.isCustom },
            progressMap = uiState.rewardProgressMap,
            onAddCustomRewards = { items, pieceCount, onFinished ->
                viewModel.addCustomRewards(context, items, pieceCount, onFinished)
            },
            onDeleteCustomReward = viewModel::deleteCustomReward,
            onDismiss = { showCustomGalleryManager = false }
        )
    }

    if (uiState.dailyTaskSession !is DailyTaskSessionState.Idle) {
        DailyTaskDialog(
            session = uiState.dailyTaskSession,
            onReplayAudio = viewModel::replayDailyTaskAudio,
            onSubmitAnswer = viewModel::submitDailyTaskAnswer,
            onNextQuestion = viewModel::nextDailyTaskQuestion,
            onPlayCelebration = viewModel::playCatCelebrationSound,
            onDismiss = viewModel::dismissDailyTask
        )
    }
}

private fun openInstallTtsData(context: Context, ttsState: TtsEngineState) {
    val installIntent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (ttsState is TtsEngineState.MissingChineseData && !ttsState.enginePackage.isNullOrBlank()) {
            setPackage(ttsState.enginePackage)
        }
    }
    try {
        context.startActivity(installIntent)
    } catch (_: Exception) {
        openTtsSettings(context)
    }
}

private fun openTtsSettings(context: Context) {
    val candidates = listOf(
        Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
    for (intent in candidates) {
        try {
            context.startActivity(intent)
            return
        } catch (_: Exception) {
        }
    }
}
