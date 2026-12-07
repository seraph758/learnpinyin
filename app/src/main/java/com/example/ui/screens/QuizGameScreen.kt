package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.LearningStatsEntity
import com.example.data.local.WrongPinyinEntity
import com.example.model.CatRewardCard
import com.example.model.PinyinAchievementsCatalog
import com.example.model.QuizMode
import com.example.ui.QuizScreenState
import com.example.ui.components.AsyncDrawableImage
import com.example.ui.components.AutoFitSingleLineText
import com.example.ui.components.CatPuzzleThumbnail
import com.example.ui.components.CatRewardAlbumDialog
import com.example.ui.components.NewlyUnlockedBadgesCard
import com.example.ui.components.PinyinAchievementWallDialog
import com.example.ui.components.QuizAchievementBannerCard
import com.example.ui.components.SessionMistakesSummaryCard
import com.example.ui.components.SoundButton
import com.example.ui.components.StarBadgePill
import com.example.ui.components.WrongPinyinBannerCard
import com.example.ui.components.WrongPinyinNotebookDialog
import com.example.ui.components.adaptiveCardTint
import com.example.ui.components.bouncyPressScale
import com.example.ui.components.isDarkPalette
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.BerryPlumContainer
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.ErrorRoseContainer
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldContainer
import com.example.ui.theme.PrimaryCoral
import com.example.ui.theme.PrimaryPeachContainer
import com.example.ui.theme.SecondaryMint
import com.example.ui.theme.SecondaryMintContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.theme.TertiarySky
import com.example.ui.theme.TertiarySkyContainer

private val QuizModeShape28 = RoundedCornerShape(28.dp)
private val QuizChipShape20 = RoundedCornerShape(20.dp)
private val QuizIconShape18 = RoundedCornerShape(18.dp)

@Composable
fun QuizGameScreen(
    quizState: QuizScreenState,
    stats: LearningStatsEntity,
    rewardCards: List<CatRewardCard>,
    rewardProgressMap: Map<String, Int>,
    wrongPinyinRecords: List<WrongPinyinEntity> = emptyList(),
    onStartQuiz: (QuizMode) -> Unit,
    onStartWrongReview: (List<String>?) -> Unit = {},
    onSpeakPinyinById: (String) -> Unit = {},
    onOpenPinyinDetail: (String) -> Unit = {},
    onMarkWrongMastered: (String) -> Unit = {},
    onClearAllWrong: () -> Unit = {},
    onReplayAudio: () -> Unit,
    onSubmitAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onExitToModes: () -> Unit,
    onPlayCatMeow: (String) -> Unit,
    onPlayCelebration: () -> Unit,
    onSpeakBadgeCheer: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    availableWidth: Dp = 400.dp
) {
    var showCatAlbum by remember { mutableStateOf(false) }
    var showAchievementWall by remember { mutableStateOf(false) }
    var showWrongNotebook by remember { mutableStateOf(false) }

    when (quizState) {
        is QuizScreenState.ModeSelection -> {
            QuizModeSelectionView(
                stats = stats,
                wrongPinyinRecords = wrongPinyinRecords,
                availableWidth = availableWidth,
                onStartQuiz = onStartQuiz,
                onOpenAchievements = { showAchievementWall = true },
                onOpenWrongNotebook = { showWrongNotebook = true },
                onStartWrongReview = { onStartWrongReview(null) },
                modifier = modifier
            )
        }
        is QuizScreenState.Active -> {
            BackHandler(onBack = onExitToModes)
            ActiveQuizView(
                state = quizState,
                availableWidth = availableWidth,
                onReplayAudio = onReplayAudio,
                onSubmitAnswer = onSubmitAnswer,
                onNextQuestion = onNextQuestion,
                onExit = onExitToModes,
                modifier = modifier
            )
        }
        is QuizScreenState.Completed -> {
            BackHandler(onBack = onExitToModes)
            CompletedQuizView(
                state = quizState,
                completedQuizzes = stats.quizzesCompleted,
                remainingWrongCount = wrongPinyinRecords.size,
                rewardCards = rewardCards,
                onPlayCelebration = onPlayCelebration,
                onOpenCatAlbum = { showCatAlbum = true },
                onOpenAchievements = { showAchievementWall = true },
                onOpenWrongNotebook = { showWrongNotebook = true },
                onSpeakPinyinById = onSpeakPinyinById,
                onOpenPinyinDetail = onOpenPinyinDetail,
                onReviewMistakes = { ids -> onStartWrongReview(ids) },
                onSpeakBadgeCheer = onSpeakBadgeCheer,
                onPlayAgain = {
                    if (quizState.isWrongReview) {
                        if (wrongPinyinRecords.isNotEmpty()) {
                            onStartWrongReview(null)
                        } else {
                            onExitToModes()
                        }
                    } else {
                        onStartQuiz(quizState.mode)
                    }
                },
                onBackToModes = onExitToModes,
                modifier = modifier
            )
        }
    }

    if (showCatAlbum) {
        CatRewardAlbumDialog(
            cards = rewardCards,
            progressMap = rewardProgressMap,
            onPlayMeow = onPlayCatMeow,
            onDismiss = { showCatAlbum = false }
        )
    }

    if (showAchievementWall) {
        PinyinAchievementWallDialog(
            completedQuizzes = stats.quizzesCompleted,
            onSpeakCheer = onSpeakBadgeCheer,
            onDismiss = { showAchievementWall = false }
        )
    }

    if (showWrongNotebook) {
        WrongPinyinNotebookDialog(
            wrongRecords = wrongPinyinRecords,
            onSpeakPinyin = onSpeakPinyinById,
            onOpenDetail = onOpenPinyinDetail,
            onMarkMastered = onMarkWrongMastered,
            onStartReview = onStartWrongReview,
            onClearAll = onClearAllWrong,
            onDismiss = { showWrongNotebook = false }
        )
    }
}

private data class QuizModeStyle(
    val mode: QuizMode,
    val icon: ImageVector,
    val accent: Color,
    val container: Color
)

@Composable
private fun QuizModeSelectionView(
    stats: LearningStatsEntity,
    wrongPinyinRecords: List<WrongPinyinEntity>,
    availableWidth: Dp,
    onStartQuiz: (QuizMode) -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenWrongNotebook: () -> Unit,
    onStartWrongReview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val modeCards = remember {
        listOf(
            QuizModeStyle(QuizMode.LISTEN_PICK, Icons.Rounded.RecordVoiceOver, PrimaryCoral, PrimaryPeachContainer),
            QuizModeStyle(QuizMode.TONE_HILLS, Icons.Rounded.GraphicEq, SecondaryMint, SecondaryMintContainer),
            QuizModeStyle(QuizMode.WORD_MATCH, Icons.AutoMirrored.Rounded.MenuBook, BerryPlum, BerryPlumContainer),
            QuizModeStyle(QuizMode.MNEMONIC_GUESS, Icons.Rounded.AutoAwesome, Color(0xFFD97706), HoneyGoldContainer),
            QuizModeStyle(QuizMode.BLEND_MATCH, Icons.Rounded.Extension, TertiarySky, TertiarySkyContainer),
            QuizModeStyle(QuizMode.ODD_ONE_OUT, Icons.Rounded.Category, ErrorRose, ErrorRoseContainer)
        )
    }
    val isTablet = availableWidth >= 640.dp
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = if (isTablet) 28.dp else 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "quiz_header", contentType = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp)
                ) {
                    AutoFitSingleLineText(
                        text = "🎮 趣味闯关",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.fillMaxWidth()
                    )
                    AutoFitSingleLineText(
                        text = "🐾 每次 10 题，赢星星与神秘拼图",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                StarBadgePill(stars = stats.totalStars)
            }
        }

        item(key = "quiz_stats_row", contentType = "stats") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatChipCard(
                    title = "已完成闯关",
                    value = "${stats.quizzesCompleted} 次",
                    bg = TertiarySkyContainer,
                    accent = TertiarySky,
                    modifier = Modifier.weight(1f)
                )
                StatChipCard(
                    title = "最高连胜",
                    value = "${stats.bestStreak} 连对",
                    bg = HoneyGoldContainer,
                    accent = HoneyGold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item(key = "quiz_achievement_banner", contentType = "achievement_banner") {
            QuizAchievementBannerCard(
                completedQuizzes = stats.quizzesCompleted,
                onOpenAchievements = onOpenAchievements
            )
        }

        item(key = "quiz_wrong_pinyin_banner", contentType = "wrong_pinyin_banner") {
            WrongPinyinBannerCard(
                wrongRecords = wrongPinyinRecords,
                onOpenNotebook = onOpenWrongNotebook,
                onStartReview = onStartWrongReview
            )
        }

        if (isTablet) {
            val rows = modeCards.chunked(2)
            items(
                count = rows.size,
                key = { idx -> "quiz_row_${rows[idx].first().mode.name}" },
                contentType = { "quiz_mode_row" }
            ) { idx ->
                val pair = rows[idx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    pair.forEach { style ->
                        QuizModeCard(
                            mode = style.mode,
                            icon = style.icon,
                            accent = style.accent,
                            container = style.container,
                            onClick = { onStartQuiz(style.mode) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        } else {
            items(
                count = modeCards.size,
                key = { idx -> modeCards[idx].mode.name },
                contentType = { "quiz_mode_card" }
            ) { idx ->
                val style = modeCards[idx]
                QuizModeCard(
                    mode = style.mode,
                    icon = style.icon,
                    accent = style.accent,
                    container = style.container,
                    onClick = { onStartQuiz(style.mode) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun StatChipCard(
    title: String,
    value: String,
    bg: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(adaptiveCardTint(bg, accent, 0.22f), QuizChipShape20)
            .border(1.2.dp, accent.copy(alpha = 0.28f), QuizChipShape20)
            .padding(14.dp)
    ) {
        AutoFitSingleLineText(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = accent,
            modifier = Modifier.fillMaxWidth()
        )
        AutoFitSingleLineText(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun QuizModeCard(
    mode: QuizMode,
    icon: ImageVector,
    accent: Color,
    container: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tintedContainer = adaptiveCardTint(container, accent, 0.22f)
    Row(
        modifier = modifier
            .clip(QuizModeShape28)
            .background(MaterialTheme.colorScheme.surface, QuizModeShape28)
            .border(1.8.dp, accent.copy(alpha = 0.35f), QuizModeShape28)
            .clickable(onClick = onClick)
            .padding(18.dp)
            .testTag("quiz_mode_${mode.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .background(tintedContainer, QuizIconShape18),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = mode.title,
                tint = accent,
                modifier = Modifier.size(30.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Box(modifier = Modifier.background(tintedContainer, CircleShape)) {
                Text(
                    text = mode.badge,
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            AutoFitSingleLineText(
                text = mode.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )
            AutoFitSingleLineText(
                text = mode.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ActiveQuizView(
    state: QuizScreenState.Active,
    availableWidth: Dp,
    onReplayAudio: () -> Unit,
    onSubmitAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val question = state.questions[state.currentIndex]
    val answered = state.selectedOptionIndex != null
    val isCorrect = state.selectedOptionIndex == question.correctIndex
    val isWideTablet = availableWidth >= 760.dp

    Box(modifier = modifier.fillMaxSize()) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isWideTablet) 28.dp else 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Progress Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("quiz_exit_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "退出闯关"
                    )
                }
                LinearProgressIndicator(
                    progress = { (state.currentIndex + 1).toFloat() / state.questions.size },
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(CircleShape),
                    color = PrimaryCoral,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round
                )
                Text(
                    text = "${state.currentIndex + 1}/${state.questions.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (state.streak >= 2) {
                    Surface(shape = CircleShape, color = adaptiveCardTint(HoneyGoldContainer, HoneyGold, 0.24f)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = "连对",
                                tint = PrimaryCoral,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${state.streak}",
                                style = MaterialTheme.typography.labelMedium,
                                color = PrimaryCoral
                            )
                        }
                    }
                }
            }

            if (state.isWrongReview) {
                Surface(
                    shape = CircleShape,
                    color = adaptiveCardTint(ErrorRoseContainer, ErrorRose, 0.22f),
                    border = BorderStroke(1.dp, ErrorRose.copy(alpha = 0.42f))
                ) {
                    Text(
                        text = "📒 错题复习闯关 · 答对即可消灭错题！",
                        style = MaterialTheme.typography.labelMedium,
                        color = ErrorRose,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            if (isWideTablet) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    QuizPromptCard(
                        emojiHint = question.emojiHint,
                        promptText = question.promptText,
                        onReplayAudio = onReplayAudio,
                        modifier = Modifier.weight(0.44f)
                    )
                    QuizOptionsAndFeedback(
                        options = question.options,
                        correctIndex = question.correctIndex,
                        selectedOptionIndex = state.selectedOptionIndex,
                        answered = answered,
                        isCorrect = isCorrect,
                        isWrongReview = state.isWrongReview,
                        hasTargetPinyin = question.targetPinyinId.isNotBlank(),
                        explanation = question.explanation,
                        isLastQuestion = state.currentIndex == state.questions.lastIndex,
                        onSubmitAnswer = onSubmitAnswer,
                        onNextQuestion = onNextQuestion,
                        modifier = Modifier.weight(0.56f)
                    )
                }
            } else {
                QuizPromptCard(
                    emojiHint = question.emojiHint,
                    promptText = question.promptText,
                    onReplayAudio = onReplayAudio,
                    modifier = Modifier.fillMaxWidth()
                )
                QuizOptionsAndFeedback(
                    options = question.options,
                    correctIndex = question.correctIndex,
                    selectedOptionIndex = state.selectedOptionIndex,
                    answered = answered,
                    isCorrect = isCorrect,
                    isWrongReview = state.isWrongReview,
                    hasTargetPinyin = question.targetPinyinId.isNotBlank(),
                    explanation = question.explanation,
                    isLastQuestion = state.currentIndex == state.questions.lastIndex,
                    onSubmitAnswer = onSubmitAnswer,
                    onNextQuestion = onNextQuestion,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun QuizPromptCard(
    emojiHint: String,
    promptText: String,
    onReplayAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = emojiHint, fontSize = 52.sp)
            Text(
                text = promptText,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            SoundButton(
                text = "再听一遍",
                onClick = onReplayAudio,
                accentColor = TertiarySky,
                modifier = Modifier.testTag("quiz_replay_audio")
            )
        }
    }
}

@Composable
private fun QuizOptionsAndFeedback(
    options: List<String>,
    correctIndex: Int,
    selectedOptionIndex: Int?,
    answered: Boolean,
    isCorrect: Boolean,
    isWrongReview: Boolean,
    hasTargetPinyin: Boolean,
    explanation: String,
    isLastQuestion: Boolean,
    onSubmitAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val rows = options.chunked(2)
        rows.forEachIndexed { rowIdx, pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEachIndexed { colIdx, opt ->
                    val optIndex = rowIdx * 2 + colIdx
                    val isSelected = selectedOptionIndex == optIndex
                    val isRightOpt = optIndex == correctIndex

                    val bg = when {
                        !answered -> MaterialTheme.colorScheme.surface
                        isRightOpt -> SuccessGreenContainer
                        isSelected -> ErrorRoseContainer
                        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                    }
                    val border = when {
                        !answered -> MaterialTheme.colorScheme.outline
                        isRightOpt -> SuccessGreen
                        isSelected -> ErrorRose
                        else -> MaterialTheme.colorScheme.outline
                    }
                    val textColor = when {
                        !answered -> MaterialTheme.colorScheme.onSurface
                        isRightOpt -> SuccessGreen
                        isSelected -> ErrorRose
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    val optionInteraction = remember(optIndex) { MutableInteractionSource() }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(94.dp)
                            .bouncyPressScale(optionInteraction)
                            .clip(RoundedCornerShape(26.dp))
                            .clickable(
                                enabled = !answered,
                                interactionSource = optionInteraction,
                                indication = androidx.compose.material3.ripple()
                            ) { onSubmitAnswer(optIndex) }
                            .testTag("quiz_option_$optIndex"),
                        shape = RoundedCornerShape(26.dp),
                        color = bg,
                        border = BorderStroke(2.2.dp, border),
                        shadowElevation = if (!answered) 1.5.dp else 0.dp
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(8.dp)
                        ) {
                            Text(
                                text = opt,
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (opt.length > 6) 18.sp else 28.sp,
                                color = textColor,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = answered) {
            val dark = isDarkPalette()
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = if (isCorrect) {
                    adaptiveCardTint(SuccessGreenContainer, SuccessGreen, 0.22f)
                } else {
                    adaptiveCardTint(HoneyGoldContainer, HoneyGold, 0.22f)
                }
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = if (isCorrect) SuccessGreen else HoneyGold
                        )
                        AutoFitSingleLineText(
                            text = when {
                                isCorrect && isWrongReview && hasTargetPinyin -> "答对啦！已从错题本消灭！"
                                isCorrect -> "答对啦！真棒！"
                                else -> "差一点点，记住小口诀："
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isCorrect) SuccessGreen else if (dark) HoneyGold else Color(0xFF78350F),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        text = explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!isCorrect && hasTargetPinyin) {
                        Text(
                            text = "📒 已自动记入错题小本本，稍后可以和小雪一起复习哦！",
                            style = MaterialTheme.typography.labelMedium,
                            color = ErrorRose
                        )
                    }
                    Button(
                        onClick = onNextQuestion,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .height(48.dp)
                            .testTag("quiz_next_button"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCorrect) SuccessGreen else PrimaryCoral
                        )
                    ) {
                        AutoFitSingleLineText(if (isLastQuestion) "查看闯关成绩" else "下一题")
                    }
                }
            }
        }
    }
}

@Composable
private fun CompletedQuizView(
    state: QuizScreenState.Completed,
    completedQuizzes: Int,
    remainingWrongCount: Int,
    rewardCards: List<CatRewardCard>,
    onPlayCelebration: () -> Unit,
    onOpenCatAlbum: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenWrongNotebook: () -> Unit,
    onSpeakPinyinById: (String) -> Unit,
    onOpenPinyinDetail: (String) -> Unit,
    onReviewMistakes: (List<String>) -> Unit,
    onSpeakBadgeCheer: (String) -> Unit,
    onPlayAgain: () -> Unit,
    onBackToModes: () -> Unit,
    modifier: Modifier = Modifier
) {
    val newlyUnlockedBadges = remember(state.newlyUnlockedBadgeIds) {
        state.newlyUnlockedBadgeIds.mapNotNull { PinyinAchievementsCatalog.findById(it) }
    }
    val activeCard = rewardCards.firstOrNull { it.id == state.rewardCardId } ?: rewardCards.first()
    val unlockedInCard = state.unlockedInCard.coerceIn(0, activeCard.pieceCount)
    val catInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .bouncyPressScale(catInteraction)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = catInteraction,
                        indication = androidx.compose.material3.ripple(),
                        onClick = onPlayCelebration
                    )
                    .testTag("quiz_cheer_cat_button"),
                contentAlignment = Alignment.BottomCenter
            ) {
                AsyncDrawableImage(
                    resId = R.drawable.img_mascot_cheer,
                    contentDescription = "点击听小雪欢呼庆祝声",
                    contentScale = ContentScale.Crop,
                    maxDimPx = 360,
                    modifier = Modifier
                        .size(160.dp)
                        .clip(CircleShape)
                        .border(3.5.dp, HoneyGold.copy(alpha = 0.75f), CircleShape)
                )
            }
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = CircleShape,
                color = adaptiveCardTint(PrimaryPeachContainer, PrimaryCoral, 0.22f),
                border = BorderStroke(1.dp, PrimaryCoral.copy(alpha = 0.4f)),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onPlayCelebration)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = PrimaryCoral,
                        modifier = Modifier.size(16.dp)
                    )
                    AutoFitSingleLineText(
                        text = "点小雪再听一次欢呼喵喵声",
                        style = MaterialTheme.typography.labelMedium,
                        color = PrimaryCoral
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            AutoFitSingleLineText(
                text = when {
                    state.isWrongReview && state.clearedMistakesCount == state.totalQuestions ->
                        "🎉 错题全消灭！嘉阳太棒啦！"
                    state.isWrongReview ->
                        "📒 复习完成！消灭 ${state.clearedMistakesCount} 个错题！"
                    state.score >= (state.totalQuestions * 0.9f).toInt() -> "🐱 喵呜！嘉阳太厉害啦！"
                    state.score >= (state.totalQuestions * 0.6f).toInt() -> "🐱 很棒哦，小雪为你鼓掌！"
                    else -> "🐱 喵~ 勇敢完成挑战，继续加油！"
                },
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            AutoFitSingleLineText(
                text = "本次答对 ${state.score} / ${state.totalQuestions} 题 · 最高连对 ${state.maxStreak} 题",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (state.score >= 8) {
                    "小雪会一直陪着嘉阳继续冲刺，力争上游！"
                } else {
                    "每一次坚持练习都是了不起的进步，小雪陪你再闯一关！"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = CircleShape,
                color = adaptiveCardTint(HoneyGoldContainer, HoneyGold, 0.24f),
                border = BorderStroke(1.5.dp, HoneyGold)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = HoneyGold)
                    AutoFitSingleLineText(
                        text = "获得 +${state.earnedStars} 颗小星星",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isDarkPalette()) HoneyGold else Color(0xFF78350F)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))

            // Mystery cat puzzle piece reward card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quiz_cat_reward_card"),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(2.dp, PrimaryCoral.copy(alpha = 0.45f)),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CatPuzzleThumbnail(
                        card = activeCard,
                        unlockedPieces = unlockedInCard,
                        modifier = Modifier.size(104.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = adaptiveCardTint(PrimaryPeachContainer, PrimaryCoral, 0.22f)
                        ) {
                            AutoFitSingleLineText(
                                text = if (state.newlyUnlockedPieces > 0)
                                    "🧩 获得 +${state.newlyUnlockedPieces} 块神秘拼图！"
                                else
                                    "✨ 小雪画册全部集齐啦！",
                                style = MaterialTheme.typography.labelMedium,
                                color = PrimaryCoral,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        AutoFitSingleLineText(
                            text = if (unlockedInCard >= activeCard.pieceCount) {
                                "${activeCard.title} ($unlockedInCard/${activeCard.pieceCount} 块)"
                            } else {
                                "神秘画片进度 ($unlockedInCard/${activeCard.pieceCount} 块)"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                        AutoFitSingleLineText(
                            text = if (unlockedInCard >= activeCard.pieceCount)
                                "太棒了！这张神秘画片已完整解锁！"
                            else
                                "再集 ${activeCard.pieceCount - unlockedInCard} 块就能拼出完整画片！",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedButton(
                            onClick = onOpenCatAlbum,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("quiz_open_album_button"),
                            shape = CircleShape,
                            border = BorderStroke(1.2.dp, PrimaryCoral.copy(alpha = 0.5f))
                        ) {
                            Icon(Icons.Rounded.Collections, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            AutoFitSingleLineText("🎁 打开神秘画册")
                        }
                    }
                }
            }

            if (newlyUnlockedBadges.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                NewlyUnlockedBadgesCard(
                    badges = newlyUnlockedBadges,
                    onOpenAchievements = onOpenAchievements,
                    onSpeakCheer = onSpeakBadgeCheer
                )
            } else {
                val nextBadge = PinyinAchievementsCatalog.nextLockedBadge(completedQuizzes)
                val unlockedBadgeCount = PinyinAchievementsCatalog.unlockedBadges(completedQuizzes).size
                val totalBadgeCount = PinyinAchievementsCatalog.badges.size
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = adaptiveCardTint(HoneyGoldContainer, HoneyGold, 0.18f),
                    border = BorderStroke(1.2.dp, HoneyGold.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenAchievements)
                        .testTag("quiz_completed_badge_progress")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = "拼音小达人勋章进度",
                            tint = HoneyGold,
                            modifier = Modifier.size(22.dp)
                        )
                        AutoFitSingleLineText(
                            text = if (nextBadge != null) {
                                val remain = (nextBadge.requiredQuizzes - completedQuizzes).coerceAtLeast(1)
                                "🏅 已获 $unlockedBadgeCount/$totalBadgeCount 枚勋章 · 再闯 $remain 关解锁【${nextBadge.title}】"
                            } else {
                                "🏅 全部 $totalBadgeCount 枚拼音小达人勋章已点亮！"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (state.sessionMistakes.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                SessionMistakesSummaryCard(
                    mistakes = state.sessionMistakes,
                    onSpeakPinyin = onSpeakPinyinById,
                    onOpenDetail = onOpenPinyinDetail,
                    onReviewTheseMistakes = {
                        onReviewMistakes(state.sessionMistakes.map { it.pinyinId })
                    },
                    onOpenNotebook = onOpenWrongNotebook
                )
            }

            Spacer(Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onBackToModes,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .testTag("quiz_back_modes_button"),
                    shape = CircleShape
                ) {
                    AutoFitSingleLineText("换个玩法")
                }
                Button(
                    onClick = onPlayAgain,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .testTag("quiz_play_again_button"),
                    shape = CircleShape
                ) {
                    Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    AutoFitSingleLineText(
                        when {
                            state.isWrongReview && remainingWrongCount > 0 -> "继续复习"
                            state.isWrongReview -> "回闯关大厅"
                            else -> "再玩一次"
                        }
                    )
                }
            }
        }
    }
}
