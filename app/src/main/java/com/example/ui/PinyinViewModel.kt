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
import com.example.data.local.CustomRewardStorage
import com.example.data.local.LearningStatsEntity
import com.example.data.local.PinyinProgressEntity
import com.example.data.local.UserPreferences
import com.example.model.BlendResult
import com.example.model.CatRewardCard
import com.example.model.CatRewardsCatalog
import com.example.model.CustomRewardMeta
import com.example.model.EncouragementCatalog
import com.example.model.EncouragementNote
import com.example.model.PinyinAchievementsCatalog
import com.example.model.PinyinCategory
import com.example.model.PinyinItem
import com.example.model.PinyinTone
import com.example.model.QuizMode
import com.example.model.QuizQuestion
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
        val maxStreak: Int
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
        val newlyUnlockedBadgeIds: List<String> = emptyList()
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
    val filteredItems: List<PinyinItem> = PinyinCurriculum.allItems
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

    private val dailyFeaturedItem: PinyinItem =
        PinyinCurriculum.allItems[dayOfYear % PinyinCurriculum.allItems.size]

    private data class InteractionState(
        val filter: ExploreFilter,
        val quickListen: Boolean,
        val blend: BlendingState,
        val quiz: QuizScreenState,
        val encIndex: Int
    )

    private val interactionFlow = combine(
        exploreFilter,
        quickListenMode,
        blendingState,
        quizState,
        encouragementIndex
    ) { filter, quickListen, blend, quiz, encIdx ->
        InteractionState(filter, quickListen, blend, quiz, encIdx)
    }

    val uiState: StateFlow<PinyinUiState> = combine(
        repository.progressMapFlow,
        repository.statsFlow,
        repository.preferencesFlow,
        interactionFlow,
        audioEngine.ttsState
    ) { progressMap, stats, prefs, interaction, ttsState ->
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
            filteredItems = filtered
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
            maxStreak = 0
        )
        questions.firstOrNull()?.let { q ->
            speakQuizPrompt(q)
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

    fun submitQuizAnswer(optionIndex: Int) {
        val active = quizState.value as? QuizScreenState.Active ?: return
        if (active.selectedOptionIndex != null) return

        val question = active.questions[active.currentIndex]
        val isCorrect = optionIndex == question.correctIndex
        if (isCorrect) {
            audioEngine.playSuccessChime()
        } else {
            audioEngine.playGentleTryAgain()
        }

        val newStreak = if (isCorrect) active.streak + 1 else 0
        val newScore = if (isCorrect) active.score + 1 else active.score
        quizState.value = active.copy(
            selectedOptionIndex = optionIndex,
            score = newScore,
            streak = newStreak,
            maxStreak = maxOf(active.maxStreak, newStreak)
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
                newlyUnlockedBadgeIds = newlyUnlockedBadgeIds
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

    fun generateQuizQuestions(mode: QuizMode, count: Int = QUESTIONS_PER_ROUND): List<QuizQuestion> {
        val all = repository.allItems
        return when (mode) {
            QuizMode.LISTEN_PICK -> {
                val pool = all.shuffled().take(count)
                pool.map { target ->
                    val distractors = all.filter { it.id != target.id }.shuffled().take(3)
                    val optionsList = (distractors + target).shuffled()
                    val correctIdx = optionsList.indexOf(target)
                    QuizQuestion(
                        mode = mode,
                        promptText = "仔细听一听，下面哪一个是它的拼音？",
                        spokenText = target.spokenSyllable,
                        toneForChime = null,
                        emojiHint = target.emoji,
                        options = optionsList.map { it.symbol },
                        correctIndex = correctIdx,
                        explanation = "${target.symbol} — ${target.mnemonic}"
                    )
                }
            }
            QuizMode.TONE_HILLS -> {
                val pool = all.filter { it.toneExamples.size == 4 }.shuffled().take(count)
                pool.map { item ->
                    val targetTone = PinyinTone.entries.random()
                    val example = item.toneExamples.first { it.tone == targetTone }
                    val optionsList = item.toneExamples.map { "${it.syllableWithTone} (${it.tone.shortTitle})" }
                    val correctIdx = item.toneExamples.indexOfFirst { it.tone == targetTone }
                    QuizQuestion(
                        mode = mode,
                        promptText = "听听“${example.sampleWord}”的声调，选对小山坡！",
                        spokenText = example.sampleChar,
                        toneForChime = targetTone,
                        emojiHint = example.emoji,
                        options = optionsList,
                        correctIndex = correctIdx,
                        explanation = "${example.syllableWithTone} 是${targetTone.title}（${targetTone.pitchRule}）：${example.sampleWord}"
                    )
                }
            }
            QuizMode.WORD_MATCH -> {
                val candidates = all.flatMap { item ->
                    item.toneExamples.map { ex -> item to ex }
                }.shuffled().take(count)
                candidates.map { (targetItem, targetEx) ->
                    val otherExs = all.filter { it.id != targetItem.id }
                        .shuffled()
                        .take(3)
                        .map { it.toneExamples.random().syllableWithTone }
                    val combined = (otherExs + targetEx.syllableWithTone).shuffled()
                    val correctIdx = combined.indexOf(targetEx.syllableWithTone)
                    QuizQuestion(
                        mode = mode,
                        promptText = "“${targetEx.sampleWord}”里的“${targetEx.sampleChar}”怎么拼？",
                        spokenText = targetEx.sampleWord,
                        toneForChime = targetEx.tone,
                        emojiHint = targetEx.emoji,
                        options = combined,
                        correctIndex = correctIdx,
                        explanation = "${targetEx.sampleChar}（${targetEx.sampleWord}）的拼音是 ${targetEx.syllableWithTone}"
                    )
                }
            }
            QuizMode.MNEMONIC_GUESS -> {
                val confusables = mapOf(
                    "b" to listOf("p", "d", "q"),
                    "p" to listOf("b", "q", "d"),
                    "d" to listOf("b", "p", "t"),
                    "q" to listOf("p", "b", "d"),
                    "m" to listOf("n", "w", "h"),
                    "n" to listOf("m", "l", "h"),
                    "f" to listOf("t", "l", "j"),
                    "t" to listOf("f", "d", "l"),
                    "z" to listOf("zh", "c", "s"),
                    "zh" to listOf("z", "ch", "sh"),
                    "c" to listOf("ch", "z", "s"),
                    "ch" to listOf("c", "zh", "sh"),
                    "s" to listOf("sh", "c", "z"),
                    "sh" to listOf("s", "ch", "zh"),
                    "ei" to listOf("ie", "ai", "ui"),
                    "ie" to listOf("ei", "üe", "er"),
                    "ui" to listOf("iu", "ei", "ai"),
                    "iu" to listOf("ui", "ou", "ao"),
                    "un" to listOf("ün", "en", "in"),
                    "ün" to listOf("un", "in", "an"),
                    "an" to listOf("ang", "en", "in"),
                    "ang" to listOf("an", "eng", "ong"),
                    "en" to listOf("eng", "an", "in"),
                    "eng" to listOf("en", "ang", "ing"),
                    "in" to listOf("ing", "en", "un"),
                    "ing" to listOf("in", "eng", "ong")
                )
                val pool = all.shuffled().take(count)
                pool.map { target ->
                    val maskedMnemonic = target.mnemonic.replace(target.symbol, "___")
                    val preferred = confusables[target.symbol].orEmpty()
                        .filter { it != target.symbol }
                        .take(3)
                    val remainingNeeded = 3 - preferred.size
                    val extra = all.filter { it.symbol != target.symbol && it.symbol !in preferred }
                        .shuffled()
                        .take(remainingNeeded)
                        .map { it.symbol }
                    val optionsList = (preferred + extra + target.symbol).distinct().take(4).let { list ->
                        if (target.symbol in list) list.shuffled() else (list.take(3) + target.symbol).shuffled()
                    }
                    QuizQuestion(
                        mode = mode,
                        promptText = "口诀猜一猜：“$maskedMnemonic”",
                        spokenText = target.sampleWord,
                        toneForChime = null,
                        emojiHint = target.emoji,
                        options = optionsList,
                        correctIndex = optionsList.indexOf(target.symbol),
                        explanation = "${target.symbol}：${target.mnemonic}（${target.sampleWord}）"
                    )
                }
            }
            QuizMode.BLEND_MATCH -> {
                val blendPool = mutableListOf<Triple<String, String, PinyinTone>>()
                for (init in PinyinBlender.blendableInitials) {
                    for (fin in PinyinBlender.blendableFinals) {
                        val res = PinyinBlender.blend(init, fin, PinyinTone.FIRST)
                        if (res.isValid && res.sampleWord != "标准拼读音节") {
                            blendPool.add(Triple(init, fin, PinyinTone.entries.random()))
                        }
                    }
                }
                val chosen = blendPool.shuffled().take(count)
                chosen.map { (init, fin, tone) ->
                    val res = PinyinBlender.blend(init, fin, tone)
                    val askInitial = (0..1).random() == 0
                    if (askInitial) {
                        val distractors = PinyinBlender.blendableInitials
                            .filter { it != init }
                            .shuffled()
                            .take(3)
                        val optionsList = (distractors + init).shuffled()
                        QuizQuestion(
                            mode = mode,
                            promptText = "拼读积木：___ + $fin → ${res.sampleChar}（${res.sampleWord} · ${tone.shortTitle}）",
                            spokenText = res.sampleWord,
                            toneForChime = tone,
                            emojiHint = res.emoji,
                            options = optionsList,
                            correctIndex = optionsList.indexOf(init),
                            explanation = "$init + $fin → ${res.syllableWithTone}（${res.sampleWord}）"
                        )
                    } else {
                        val distractors = PinyinBlender.blendableFinals
                            .filter { it != fin }
                            .shuffled()
                            .take(3)
                        val optionsList = (distractors + fin).shuffled()
                        QuizQuestion(
                            mode = mode,
                            promptText = "拼读积木：$init + ___ → ${res.sampleChar}（${res.sampleWord} · ${tone.shortTitle}）",
                            spokenText = res.sampleWord,
                            toneForChime = tone,
                            emojiHint = res.emoji,
                            options = optionsList,
                            correctIndex = optionsList.indexOf(fin),
                            explanation = "$init + $fin → ${res.syllableWithTone}（${res.sampleWord}）"
                        )
                    }
                }
            }
            QuizMode.ODD_ONE_OUT -> {
                val categories = PinyinCategory.entries
                (0 until count).map { idx ->
                    val majorityCat = categories[idx % categories.size]
                    val minorityCat = categories.filter { it != majorityCat }.random()
                    val majorityItems = all.filter { it.category == majorityCat }.shuffled().take(3)
                    val oddItem = all.filter { it.category == minorityCat }.random()
                    val combined = (majorityItems + oddItem).shuffled()
                    QuizQuestion(
                        mode = mode,
                        promptText = "下面 4 个拼音里，哪一个不是【${majorityCat.badge}】家族的？",
                        spokenText = "找出不是${majorityCat.badge}的拼音",
                        toneForChime = null,
                        emojiHint = "🔍",
                        options = combined.map { it.symbol },
                        correctIndex = combined.indexOf(oddItem),
                        explanation = "${oddItem.symbol} 属于【${minorityCat.badge}】（${minorityCat.title}），另外三个都是【${majorityCat.badge}】！"
                    )
                }
            }
        }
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
