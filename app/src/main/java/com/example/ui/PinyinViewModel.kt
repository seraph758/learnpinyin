package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.PinyinAudioEngine
import com.example.audio.TtsEngineState
import com.example.data.FinalsAndWholeData
import com.example.data.InitialsData
import com.example.data.PinyinBlender
import com.example.data.PinyinCurriculum
import com.example.data.PinyinRepository
import com.example.data.QuizQuestionFactory
import com.example.data.local.CustomRewardStorage
import com.example.data.local.LearningStatsEntity
import com.example.data.local.PinyinProgressEntity
import com.example.data.local.UserPreferences
import com.example.data.local.WrongPinyinEntity
import com.example.model.BlendResult
import com.example.model.CatRewardCard
import com.example.model.CatRewardsCatalog
import com.example.model.CustomRewardMeta
import com.example.model.DailyTaskCatalog
import com.example.model.DailyTaskSessionState
import com.example.model.DailyTaskStatus
import com.example.model.EncouragementCatalog
import com.example.model.EncouragementNote
import com.example.model.PinyinAchievementsCatalog
import com.example.model.PinyinCategory
import com.example.model.PinyinItem
import com.example.model.PinyinTone
import com.example.model.QuizMode
import com.example.model.QuizQuestion
import com.example.model.SessionMistake
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

enum class ExploreFilter(val label: String) {
    ALL("全部"),
    INITIALS("声母"),
    FINALS("韵母"),
    WHOLE("整体认读"),
    MASTERED("已掌握")
}

@Immutable
sealed interface QuizScreenState {
    @Immutable
    data object ModeSelection : QuizScreenState
    @Immutable
    data class Active(
        val mode: QuizMode,
        val questions: List<QuizQuestion>,
        val currentIndex: Int,
        val selectedOptionIndex: Int?,
        val score: Int,
        val streak: Int,
        val maxStreak: Int,
        val isWrongReview: Boolean = false,
        val sessionMistakes: List<SessionMistake> = emptyList(),
        val clearedMistakesCount: Int = 0
    ) : QuizScreenState
    @Immutable
    data class Completed(
        val mode: QuizMode,
        val score: Int,
        val totalQuestions: Int,
        val earnedStars: Int,
        val maxStreak: Int,
        val rewardCardId: String = "",
        val newlyUnlockedPieces: Int = 0,
        val unlockedInCard: Int = 0,
        val cardTotalPieces: Int = CatRewardsCatalog.PIECES_PER_CARD,
        val newlyUnlockedBadgeIds: List<String> = emptyList(),
        val isWrongReview: Boolean = false,
        val sessionMistakes: List<SessionMistake> = emptyList(),
        val clearedMistakesCount: Int = 0
    ) : QuizScreenState
}

@Immutable
data class BlendingState(
    val selectedInitial: String = "b",
    val selectedFinal: String = "a",
    val selectedTone: PinyinTone = PinyinTone.FIRST,
    val result: BlendResult = PinyinBlender.blend("b", "a", PinyinTone.FIRST),
    val randomBatch: List<BlendResult> = emptyList()
)

@Immutable
data class PinyinUiState(
    val allItems: List<PinyinItem> = PinyinCurriculum.allItems,
    val progressMap: Map<String, PinyinProgressEntity> = emptyMap(),
    val stats: LearningStatsEntity = LearningStatsEntity(),
    val preferences: UserPreferences = UserPreferences(),
    val exploreFilter: ExploreFilter = ExploreFilter.ALL,
    val quickListenMode: Boolean = false,
    val blendingState: BlendingState = BlendingState(),
    val quizState: QuizScreenState = QuizScreenState.ModeSelection,
    val dailyFeaturedItem: PinyinItem = PinyinCurriculum.allItems.first(),
    val ttsState: TtsEngineState = TtsEngineState.Checking,
    val currentEncouragement: EncouragementNote = EncouragementCatalog.notes.first(),
    val allRewardCards: List<CatRewardCard> = CatRewardsCatalog.builtInCards,
    val rewardProgressMap: Map<String, Int> = emptyMap(),
    val masteredCount: Int = 0,
    val masteredByCategory: Map<PinyinCategory, Int> = emptyMap(),
    val filteredItems: List<PinyinItem> = PinyinCurriculum.allItems,
    val dailyTaskStatus: DailyTaskStatus = DailyTaskStatus(),
    val dailyTaskSession: DailyTaskSessionState = DailyTaskSessionState.Idle,
    val wrongPinyinRecords: List<WrongPinyinEntity> = emptyList()
) {
    fun masteredCountFor(category: PinyinCategory): Int =
        masteredByCategory[category] ?: 0
}

class PinyinViewModel(
    private val repository: PinyinRepository,
    private val audioEngine: PinyinAudioEngine
) : ViewModel() {

    private val dayOfYear: Int = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    private val exploreFilter = MutableStateFlow(ExploreFilter.ALL)
    private val quickListenMode = MutableStateFlow(false)
    private val blendingState = MutableStateFlow(BlendingState())
    private val quizState = MutableStateFlow<QuizScreenState>(QuizScreenState.ModeSelection)
    private val encouragementIndex = MutableStateFlow(dayOfYear % EncouragementCatalog.notes.size)
    private val dailyTaskSession = MutableStateFlow<DailyTaskSessionState>(DailyTaskSessionState.Idle)

    private val dailyFeaturedItem: PinyinItem =
        PinyinCurriculum.allItems[dayOfYear % PinyinCurriculum.allItems.size]

    private data class InteractionState(
        val filter: ExploreFilter,
        val quickListen: Boolean,
        val blend: BlendingState,
        val quiz: QuizScreenState,
        val encIndex: Int,
        val dailySession: DailyTaskSessionState
    )

    private val interactionFlow = combine(
        exploreFilter,
        quickListenMode,
        blendingState,
        quizState,
        encouragementIndex
    ) { filter, quickListen, blend, quiz, encIdx ->
        InteractionState(filter, quickListen, blend, quiz, encIdx, DailyTaskSessionState.Idle)
    }.combine(dailyTaskSession) { base, session ->
        base.copy(dailySession = session)
    }

    private data class RepoSnapshot(
        val progressMap: Map<String, PinyinProgressEntity>,
        val stats: LearningStatsEntity,
        val wrongRecords: List<WrongPinyinEntity>
    )

    private val repoSnapshotFlow = combine(
        repository.progressMapFlow,
        repository.statsFlow,
        repository.wrongPinyinFlow
    ) { progressMap, stats, wrongRecords ->
        RepoSnapshot(progressMap, stats, wrongRecords)
    }

    val uiState: StateFlow<PinyinUiState> = combine(
        repoSnapshotFlow,
        repository.preferencesFlow,
        interactionFlow,
        audioEngine.ttsState
    ) { repoSnap, prefs, interaction, ttsState ->
        val progressMap = repoSnap.progressMap
        val stats = repoSnap.stats
        val items = repository.allItems
        val mergedCards = if (prefs.customRewards.isEmpty()) {
            CatRewardsCatalog.builtInCards
        } else {
            CatRewardsCatalog.mergeCards(prefs.customRewards)
        }
        val normalizedRewards = CatRewardsCatalog.normalizeProgressMap(
            mergedCards,
            prefs.rewardProgressMap,
            prefs.catPuzzlePieces
        )
        var masteredTotal = 0
        var masteredInit = 0
        var masteredFin = 0
        var masteredWhole = 0
        for (item in items) {
            if (progressMap[item.id]?.isMastered == true) {
                masteredTotal++
                when (item.category) {
                    PinyinCategory.INITIALS -> masteredInit++
                    PinyinCategory.FINALS -> masteredFin++
                    PinyinCategory.WHOLE_SYLLABLES -> masteredWhole++
                }
            }
        }
        val filtered = when (interaction.filter) {
            ExploreFilter.ALL -> items
            ExploreFilter.INITIALS -> InitialsData.all
            ExploreFilter.FINALS -> FinalsAndWholeData.finals
            ExploreFilter.WHOLE -> FinalsAndWholeData.wholeSyllables
            ExploreFilter.MASTERED -> items.filter { progressMap[it.id]?.isMastered == true }
        }
        val dailyTaskStatus = DailyTaskCatalog.normalizeForDate(
            storedDateKey = prefs.dailyTaskDateKey,
            storedAnsweredCount = prefs.dailyTaskAnsweredCount,
            storedCorrectCount = prefs.dailyTaskCorrectCount,
            storedRewardClaimed = prefs.dailyTaskRewardClaimed,
            totalRedFlowers = prefs.totalRedFlowers,
            streakDays = prefs.dailyTaskStreakDays
        )
        PinyinUiState(
            allItems = items,
            progressMap = progressMap,
            stats = stats,
            preferences = prefs,
            exploreFilter = interaction.filter,
            quickListenMode = interaction.quickListen,
            blendingState = interaction.blend,
            quizState = interaction.quiz,
            dailyFeaturedItem = dailyFeaturedItem,
            ttsState = ttsState,
            currentEncouragement = EncouragementCatalog.noteAt(interaction.encIndex),
            allRewardCards = mergedCards,
            rewardProgressMap = normalizedRewards,
            masteredCount = masteredTotal,
            masteredByCategory = mapOf(
                PinyinCategory.INITIALS to masteredInit,
                PinyinCategory.FINALS to masteredFin,
                PinyinCategory.WHOLE_SYLLABLES to masteredWhole
            ),
            filteredItems = filtered,
            dailyTaskStatus = dailyTaskStatus,
            dailyTaskSession = interaction.dailySession,
            wrongPinyinRecords = repoSnap.wrongRecords
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PinyinUiState(
            dailyFeaturedItem = dailyFeaturedItem,
            currentEncouragement = EncouragementCatalog.noteForDay(dayOfYear)
        )
    )

    fun retryAudioInit() {
        audioEngine.retryInit()
    }

    fun testTtsVoice() {
        audioEngine.speakMandarin(
            text = "你好，我是小雪，一起来学拼音吧",
            slowSpeech = uiState.value.preferences.slowSpeech,
            playChime = false
        )
    }

    fun nextEncouragement(speakAloud: Boolean = false) {
        val nextIdx = (encouragementIndex.value + 1) % EncouragementCatalog.notes.size
        encouragementIndex.value = nextIdx
        if (speakAloud) {
            val note = EncouragementCatalog.noteAt(nextIdx)
            audioEngine.playMeowSound(voicePhrase = note.voiceLine)
        }
    }

    fun speakCurrentEncouragement() {
        val note = uiState.value.currentEncouragement
        audioEngine.playMeowSound(voicePhrase = note.voiceLine)
    }

    fun setExploreFilter(filter: ExploreFilter) {
        exploreFilter.value = filter
    }

    fun setExploreCategoryFilter(category: PinyinCategory?) {
        exploreFilter.value = when (category) {
            PinyinCategory.INITIALS -> ExploreFilter.INITIALS
            PinyinCategory.FINALS -> ExploreFilter.FINALS
            PinyinCategory.WHOLE_SYLLABLES -> ExploreFilter.WHOLE
            null -> ExploreFilter.ALL
        }
    }

    fun toggleQuickListenMode() {
        quickListenMode.update { !it }
    }

    fun speakPinyinItem(item: PinyinItem) {
        val prefs = uiState.value.preferences
        audioEngine.speakMandarin(
            text = item.spokenSyllable,
            slowSpeech = prefs.slowSpeech,
            toneChime = if (item.category == PinyinCategory.FINALS) PinyinTone.FIRST else null,
            playChime = prefs.toneChimeEnabled
        )
        viewModelScope.launch {
            repository.recordPractice(item.id)
        }
    }

    fun speakPinyinById(pinyinId: String) {
        val item = PinyinCurriculum.findById(pinyinId) ?: return
        speakPinyinItem(item)
    }

    fun speakToneExample(item: PinyinItem, tone: PinyinTone) {
        val example = item.toneExamples.firstOrNull { it.tone == tone } ?: return
        val prefs = uiState.value.preferences
        audioEngine.speakMandarin(
            text = example.sampleChar,
            slowSpeech = prefs.slowSpeech,
            toneChime = tone,
            playChime = prefs.toneChimeEnabled
        )
    }

    fun speakWord(word: String, tone: PinyinTone? = null) {
        val prefs = uiState.value.preferences
        audioEngine.speakMandarin(
            text = word,
            slowSpeech = prefs.slowSpeech,
            toneChime = tone,
            playChime = prefs.toneChimeEnabled
        )
    }

    fun toggleMastered(pinyinId: String) {
        viewModelScope.launch {
            repository.toggleMastered(pinyinId)
        }
    }

    fun completeTracing(pinyinId: String) {
        audioEngine.playSuccessChime()
        viewModelScope.launch {
            repository.recordTracingCompleted(pinyinId)
        }
    }

    fun playTracingRetrySound() {
        audioEngine.playGentleTryAgain()
    }

    fun selectBlendInitial(initial: String) {
        val current = blendingState.value
        val result = PinyinBlender.blend(initial, current.selectedFinal, current.selectedTone)
        blendingState.value = current.copy(selectedInitial = initial, result = result)
        if (result.isValid && uiState.value.preferences.autoPronounce) {
            speakWord(result.sampleChar, result.tone)
        }
    }

    fun selectBlendFinal(final: String) {
        val current = blendingState.value
        val result = PinyinBlender.blend(current.selectedInitial, final, current.selectedTone)
        blendingState.value = current.copy(selectedFinal = final, result = result)
        if (result.isValid && uiState.value.preferences.autoPronounce) {
            speakWord(result.sampleChar, result.tone)
        }
    }

    fun selectBlendTone(tone: PinyinTone) {
        val current = blendingState.value
        val result = PinyinBlender.blend(current.selectedInitial, current.selectedFinal, tone)
        blendingState.value = current.copy(selectedTone = tone, result = result)
        if (result.isValid) {
            speakWord(result.sampleChar, tone)
        }
    }

    fun speakBlendInitial() {
        val symbol = blendingState.value.selectedInitial
        val item = PinyinCurriculum.allItems.firstOrNull {
            it.category == PinyinCategory.INITIALS && it.symbol == symbol
        } ?: return
        val prefs = uiState.value.preferences
        audioEngine.speakMandarin(
            text = item.spokenSyllable,
            slowSpeech = prefs.slowSpeech,
            toneChime = null,
            playChime = false
        )
    }

    fun speakBlendFinal() {
        val symbol = blendingState.value.selectedFinal
        val item = PinyinCurriculum.allItems.firstOrNull {
            it.category == PinyinCategory.FINALS && it.symbol == symbol
        } ?: return
        val prefs = uiState.value.preferences
        audioEngine.speakMandarin(
            text = item.spokenSyllable,
            slowSpeech = prefs.slowSpeech,
            toneChime = PinyinTone.FIRST,
            playChime = prefs.toneChimeEnabled
        )
    }

    fun randomizeBlend() {
        val initials = PinyinBlender.blendableInitials
        val finals = PinyinBlender.blendableFinals
        val tones = PinyinTone.entries
        val picked = mutableListOf<BlendResult>()
        val seenSyllables = mutableSetOf<String>()

        repeat(120) {
            if (picked.size >= 4) return@repeat
            val init = initials.random()
            val fin = finals.random()
            val tone = tones.random()
            val res = PinyinBlender.blend(init, fin, tone)
            if (res.isValid && res.sampleWord != "标准拼读音节" && seenSyllables.add(res.syllableWithTone)) {
                picked.add(res)
            }
        }
        if (picked.isNotEmpty()) {
            val first = picked.first()
            blendingState.value = BlendingState(
                selectedInitial = first.initial,
                selectedFinal = first.final,
                selectedTone = first.tone,
                result = first,
                randomBatch = picked
            )
            val prefs = uiState.value.preferences
            audioEngine.speakSequence(
                items = picked.map { it.sampleChar to it.tone },
                slowSpeech = prefs.slowSpeech,
                playChime = prefs.toneChimeEnabled
            )
        }
    }

    fun selectBlendFromBatch(item: BlendResult) {
        val current = blendingState.value
        blendingState.value = current.copy(
            selectedInitial = item.initial,
            selectedFinal = item.final,
            selectedTone = item.tone,
            result = item
        )
        speakWord(item.sampleWord, item.tone)
    }

    fun speakBlendBatch() {
        val batch = blendingState.value.randomBatch
        if (batch.isEmpty()) {
            speakCurrentBlend()
            return
        }
        val prefs = uiState.value.preferences
        audioEngine.speakSequence(
            items = batch.map { it.sampleChar to it.tone },
            slowSpeech = prefs.slowSpeech,
            playChime = prefs.toneChimeEnabled
        )
    }

    fun speakCurrentBlend() {
        val res = blendingState.value.result
        if (res.isValid) {
            speakWord(res.sampleWord, res.tone)
        }
    }

    companion object {
        const val QUESTIONS_PER_ROUND = 10
    }

    fun startQuiz(mode: QuizMode) {
        val questions = generateQuizQuestions(mode, count = QUESTIONS_PER_ROUND)
        quizState.value = QuizScreenState.Active(
            mode = mode,
            questions = questions,
            currentIndex = 0,
            selectedOptionIndex = null,
            score = 0,
            streak = 0,
            maxStreak = 0,
            isWrongReview = false,
            sessionMistakes = emptyList(),
            clearedMistakesCount = 0
        )
        questions.firstOrNull()?.let { q ->
            speakQuizPrompt(q)
        }
    }

    fun startWrongPinyinReview(onlyPinyinIds: List<String>? = null) {
        val allWrong = uiState.value.wrongPinyinRecords
        val targetRecords = if (onlyPinyinIds.isNullOrEmpty()) {
            allWrong
        } else {
            val idSet = onlyPinyinIds.toHashSet()
            val matched = allWrong.filter { it.pinyinId in idSet }
            matched.ifEmpty {
                onlyPinyinIds.distinct().mapNotNull { id ->
                    val item = PinyinCurriculum.findById(id) ?: return@mapNotNull null
                    WrongPinyinEntity(
                        pinyinId = item.id,
                        pinyinSymbol = item.symbol,
                        wrongCount = 1,
                        lastWrongAt = System.currentTimeMillis()
                    )
                }
            }
        }
        val questions = QuizQuestionFactory.generateWrongReviewQuestions(
            allItems = repository.allItems,
            wrongRecords = targetRecords,
            maxCount = QUESTIONS_PER_ROUND
        )
        if (questions.isEmpty()) return

        quizState.value = QuizScreenState.Active(
            mode = questions.first().mode,
            questions = questions,
            currentIndex = 0,
            selectedOptionIndex = null,
            score = 0,
            streak = 0,
            maxStreak = 0,
            isWrongReview = true,
            sessionMistakes = emptyList(),
            clearedMistakesCount = 0
        )
        speakQuizPrompt(questions.first())
    }

    fun markWrongPinyinMastered(pinyinId: String) {
        audioEngine.playSuccessChime()
        viewModelScope.launch {
            repository.removeWrongPinyin(pinyinId)
        }
    }

    fun clearAllWrongPinyin() {
        viewModelScope.launch {
            repository.clearAllWrongPinyin()
        }
    }

    fun replayQuizAudio() {
        val active = quizState.value as? QuizScreenState.Active ?: return
        val q = active.questions.getOrNull(active.currentIndex) ?: return
        speakQuizPrompt(q)
    }

    private fun speakQuizPrompt(q: QuizQuestion) {
        val prefs = uiState.value.preferences
        audioEngine.speakMandarin(
            text = q.spokenText,
            slowSpeech = prefs.slowSpeech,
            toneChime = q.toneForChime,
            playChime = prefs.toneChimeEnabled
        )
    }

    private fun persistQuestionMistake(question: QuizQuestion, selectedOptionIndex: Int) {
        if (question.targetPinyinId.isBlank()) return
        val selectedText = question.options.getOrNull(selectedOptionIndex).orEmpty()
        val correctText = question.options.getOrNull(question.correctIndex).orEmpty()
        viewModelScope.launch {
            repository.recordWrongPinyin(
                pinyinId = question.targetPinyinId,
                pinyinSymbol = question.targetPinyinSymbol,
                modeName = question.mode.name,
                prompt = question.promptText,
                selectedOption = selectedText,
                correctOption = correctText,
                explanation = question.explanation
            )
        }
    }

    fun submitQuizAnswer(optionIndex: Int) {
        val active = quizState.value as? QuizScreenState.Active ?: return
        if (active.selectedOptionIndex != null) return

        val question = active.questions[active.currentIndex]
        val isCorrect = optionIndex == question.correctIndex
        val updatedMistakes: List<SessionMistake>
        val updatedCleared: Int

        if (isCorrect) {
            audioEngine.playSuccessChime()
            updatedMistakes = active.sessionMistakes
            if (active.isWrongReview && question.targetPinyinId.isNotBlank()) {
                updatedCleared = active.clearedMistakesCount + 1
                viewModelScope.launch {
                    repository.removeWrongPinyin(question.targetPinyinId)
                }
            } else {
                updatedCleared = active.clearedMistakesCount
            }
        } else {
            audioEngine.playGentleTryAgain()
            persistQuestionMistake(question, optionIndex)
            updatedCleared = active.clearedMistakesCount
            updatedMistakes = if (question.targetPinyinId.isNotBlank()) {
                val entry = SessionMistake(
                    pinyinId = question.targetPinyinId,
                    pinyinSymbol = question.targetPinyinSymbol.ifBlank { question.targetPinyinId },
                    modeTitle = question.mode.title,
                    selectedOption = question.options.getOrNull(optionIndex).orEmpty(),
                    correctOption = question.options.getOrNull(question.correctIndex).orEmpty(),
                    explanation = question.explanation
                )
                active.sessionMistakes.filterNot { it.pinyinId == entry.pinyinId } + entry
            } else {
                active.sessionMistakes
            }
        }

        val newStreak = if (isCorrect) active.streak + 1 else 0
        val newScore = if (isCorrect) active.score + 1 else active.score
        quizState.value = active.copy(
            selectedOptionIndex = optionIndex,
            score = newScore,
            streak = newStreak,
            maxStreak = maxOf(active.maxStreak, newStreak),
            sessionMistakes = updatedMistakes,
            clearedMistakesCount = updatedCleared
        )
    }

    fun nextQuizQuestion() {
        val active = quizState.value as? QuizScreenState.Active ?: return
        val nextIdx = active.currentIndex + 1
        if (nextIdx >= active.questions.size) {
            val earnedStars = active.score + if (active.score == active.questions.size) 2 else 0
            val snapshot = uiState.value
            val cards = snapshot.allRewardCards
            val currentMap = snapshot.rewardProgressMap
            val rewardDelta = CatRewardsCatalog.rewardPiecesForQuizScore(active.score, active.questions.size)
            val outcome = CatRewardsCatalog.allocateNewPieces(cards, currentMap, rewardDelta)
            val targetCard = cards.firstOrNull { it.id == outcome.targetCardId } ?: cards.first()
            val unlockedInTarget = (outcome.updatedMap[targetCard.id] ?: 0).coerceIn(0, targetCard.pieceCount)
            val totalAfter = CatRewardsCatalog.totalUnlockedPieces(cards, outcome.updatedMap)
            val beforeQuizzes = snapshot.stats.quizzesCompleted
            val newlyUnlockedBadgeIds = PinyinAchievementsCatalog
                .newlyUnlockedBetween(beforeQuizzes, beforeQuizzes + 1)
                .map { it.id }

            quizState.value = QuizScreenState.Completed(
                mode = active.mode,
                score = active.score,
                totalQuestions = active.questions.size,
                earnedStars = earnedStars,
                maxStreak = active.maxStreak,
                rewardCardId = targetCard.id,
                newlyUnlockedPieces = outcome.actualAddedPieces,
                unlockedInCard = unlockedInTarget,
                cardTotalPieces = targetCard.pieceCount,
                newlyUnlockedBadgeIds = newlyUnlockedBadgeIds,
                isWrongReview = active.isWrongReview,
                sessionMistakes = active.sessionMistakes,
                clearedMistakesCount = active.clearedMistakesCount
            )
            audioEngine.playHappyCatCelebration(playVoice = true)
            viewModelScope.launch {
                repository.recordQuizFinished(earnedStars, active.maxStreak)
                if (outcome.actualAddedPieces > 0) {
                    repository.saveRewardProgressMap(outcome.updatedMap, totalAfter)
                }
            }
        } else {
            val updated = active.copy(
                currentIndex = nextIdx,
                selectedOptionIndex = null
            )
            quizState.value = updated
            speakQuizPrompt(active.questions[nextIdx])
        }
    }

    fun addCustomReward(context: Context, uri: Uri, title: String, pieceCount: Int) {
        addCustomRewards(
            context = context,
            items = listOf(uri to title),
            pieceCount = pieceCount
        )
    }

    fun addCustomRewards(
        context: Context,
        items: List<Pair<Uri, String>>,
        pieceCount: Int,
        onFinished: (savedCount: Int) -> Unit = {}
    ) {
        if (items.isEmpty()) {
            onFinished(0)
            return
        }
        viewModelScope.launch {
            val cleanPieces = if (pieceCount in CatRewardsCatalog.allowedCustomPieceCounts) {
                pieceCount
            } else {
                CatRewardsCatalog.PIECES_PER_CARD
            }
            val now = System.currentTimeMillis()
            val metas = items.mapIndexedNotNull { index, (uri, title) ->
                val savedPath = CustomRewardStorage.copyImageToInternalStorage(context, uri)
                    ?: return@mapIndexedNotNull null
                com.example.model.CustomRewardMeta(
                    id = "custom_${UUID.randomUUID()}",
                    title = title.ifBlank { "专属奖励画片" },
                    caption = "爸爸妈妈为你准备的惊喜画片！",
                    filePath = savedPath,
                    pieceCount = cleanPieces,
                    createdAt = now + index
                )
            }
            if (metas.isNotEmpty()) {
                repository.addCustomRewards(metas)
            }
            onFinished(metas.size)
        }
    }

    fun deleteCustomReward(id: String) {
        viewModelScope.launch {
            repository.deleteCustomReward(id)
        }
    }

    fun playCatMeow(phrase: String? = null) {
        audioEngine.playMeowSound(voicePhrase = phrase)
    }

    fun playCatCelebrationSound() {
        audioEngine.playHappyCatCelebration(playVoice = true)
    }

    fun speakAchievementCheer(phrase: String) {
        audioEngine.speakMandarin(
            text = phrase,
            slowSpeech = uiState.value.preferences.slowSpeech,
            playChime = false
        )
    }

    fun exitQuizToModes() {
        quizState.value = QuizScreenState.ModeSelection
    }

    fun setSlowSpeech(enabled: Boolean) {
        viewModelScope.launch { repository.setSlowSpeech(enabled) }
    }

    fun setAutoPronounce(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoPronounce(enabled) }
    }

    fun setToneChimeEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setToneChimeEnabled(enabled) }
    }

    fun resetAllProgress() {
        viewModelScope.launch { repository.resetAllProgress() }
    }

    fun startDailyTask() {
        val status = uiState.value.dailyTaskStatus
        val isReplay = status.isCompletedToday
        val remaining = if (isReplay) DailyTaskCatalog.QUESTIONS_PER_DAY else status.remainingCount.coerceAtLeast(1)
        val questions = QuizQuestionFactory.generateDailyMixedQuestions(
            allItems = repository.allItems,
            count = remaining
        )
        val startCorrect = if (isReplay) 0 else status.correctCount
        dailyTaskSession.value = DailyTaskSessionState.Active(
            questions = questions,
            currentIndex = 0,
            selectedOptionIndex = null,
            correctCount = startCorrect,
            isPracticeReplay = isReplay
        )
        questions.firstOrNull()?.let { speakQuizPrompt(it) }
    }

    fun replayDailyTaskAudio() {
        val active = dailyTaskSession.value as? DailyTaskSessionState.Active ?: return
        val q = active.questions.getOrNull(active.currentIndex) ?: return
        speakQuizPrompt(q)
    }

    fun submitDailyTaskAnswer(optionIndex: Int) {
        val active = dailyTaskSession.value as? DailyTaskSessionState.Active ?: return
        if (active.selectedOptionIndex != null) return
        val question = active.questions[active.currentIndex]
        val isCorrect = optionIndex == question.correctIndex
        if (isCorrect) {
            audioEngine.playSuccessChime()
        } else {
            audioEngine.playGentleTryAgain()
            persistQuestionMistake(question, optionIndex)
        }
        val newCorrect = if (isCorrect) active.correctCount + 1 else active.correctCount
        dailyTaskSession.value = active.copy(
            selectedOptionIndex = optionIndex,
            correctCount = newCorrect
        )
        if (!active.isPracticeReplay) {
            val todayKey = DailyTaskCatalog.currentDateKey()
            viewModelScope.launch {
                repository.recordDailyTaskAnswer(todayKey, isCorrect)
            }
        }
    }

    fun nextDailyTaskQuestion() {
        val active = dailyTaskSession.value as? DailyTaskSessionState.Active ?: return
        val nextIdx = active.currentIndex + 1
        if (nextIdx >= active.questions.size) {
            val status = uiState.value.dailyTaskStatus
            val totalDayQuestions = DailyTaskCatalog.QUESTIONS_PER_DAY
            val alreadyClaimed = active.isPracticeReplay || status.rewardClaimed
            val finalCorrect = active.correctCount.coerceIn(0, totalDayQuestions)
            val earnedFlowers = if (alreadyClaimed) {
                0
            } else {
                DailyTaskCatalog.flowerRewardForScore(finalCorrect, totalDayQuestions)
            }
            val earnedStars = if (alreadyClaimed) {
                0
            } else {
                DailyTaskCatalog.starRewardForScore(finalCorrect, totalDayQuestions)
            }
            val projectedTotalFlowers = status.totalRedFlowers + earnedFlowers
            val projectedStreak = if (alreadyClaimed) status.streakDays else status.streakDays + 1

            dailyTaskSession.value = DailyTaskSessionState.Completed(
                correctCount = finalCorrect,
                totalQuestions = totalDayQuestions,
                earnedFlowers = earnedFlowers,
                earnedStars = earnedStars,
                totalRedFlowers = projectedTotalFlowers,
                streakDays = projectedStreak,
                alreadyClaimedBefore = alreadyClaimed
            )
            audioEngine.playHappyCatCelebration(playVoice = true)
            if (!alreadyClaimed) {
                val todayKey = DailyTaskCatalog.currentDateKey()
                viewModelScope.launch {
                    repository.completeDailyTaskAndClaimFlowers(
                        dateKey = todayKey,
                        correctCount = finalCorrect,
                        earnedFlowers = earnedFlowers,
                        earnedStars = earnedStars
                    )
                }
            }
        } else {
            dailyTaskSession.value = active.copy(
                currentIndex = nextIdx,
                selectedOptionIndex = null
            )
            speakQuizPrompt(active.questions[nextIdx])
        }
    }

    fun dismissDailyTask() {
        dailyTaskSession.value = DailyTaskSessionState.Idle
    }

    fun generateQuizQuestions(mode: QuizMode, count: Int = QUESTIONS_PER_ROUND): List<QuizQuestion> {
        return QuizQuestionFactory.generateQuestions(
            allItems = repository.allItems,
            mode = mode,
            count = count
        )
    }

    class Factory(
        private val repository: PinyinRepository,
        private val audioEngine: PinyinAudioEngine
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PinyinViewModel(repository, audioEngine) as T
        }
    }
}
