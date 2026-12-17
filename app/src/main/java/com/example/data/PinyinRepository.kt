package com.example.data

import com.example.data.local.CustomRewardStorage
import com.example.data.local.HanziProgressEntity
import com.example.data.local.LearningStatsEntity
import com.example.data.local.PinyinDao
import com.example.data.local.PinyinProgressEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.WrongPinyinEntity
import com.example.model.CustomRewardMeta
import com.example.model.HanziItem
import com.example.model.PinyinItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PinyinRepository(
    private val dao: PinyinDao,
    private val preferencesRepository: UserPreferencesRepository
) {
    val allItems: List<PinyinItem> = PinyinCurriculum.allItems
    val allHanziItems: List<HanziItem> = HanziCurriculumData.allItems

    val progressMapFlow: Flow<Map<String, PinyinProgressEntity>> =
        dao.observeAllProgress().map { list -> list.associateBy { it.pinyinId } }

    val hanziProgressMapFlow: Flow<Map<String, HanziProgressEntity>> =
        dao.observeAllHanziProgress().map { list -> list.associateBy { it.hanziId } }

    val statsFlow: Flow<LearningStatsEntity> =
        dao.observeStats().map { it ?: LearningStatsEntity() }

    val preferencesFlow: Flow<UserPreferences> = preferencesRepository.preferencesFlow

    val wrongPinyinFlow: Flow<List<WrongPinyinEntity>> = dao.observeAllWrongPinyin()

    suspend fun toggleMastered(pinyinId: String) {
        val current = dao.getProgressById(pinyinId) ?: PinyinProgressEntity(pinyinId = pinyinId)
        val newMastered = !current.isMastered
        dao.upsertProgress(
            current.copy(
                isMastered = newMastered,
                lastPracticedAt = System.currentTimeMillis()
            )
        )
        if (newMastered && !current.isMastered) {
            addStars(2)
        }
    }

    suspend fun recordPractice(pinyinId: String) {
        val current = dao.getProgressById(pinyinId) ?: PinyinProgressEntity(pinyinId = pinyinId)
        dao.upsertProgress(
            current.copy(
                practiceCount = current.practiceCount + 1,
                lastPracticedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordTracingCompleted(pinyinId: String) {
        val current = dao.getProgressById(pinyinId) ?: PinyinProgressEntity(pinyinId = pinyinId)
        dao.upsertProgress(
            current.copy(
                tracingCount = current.tracingCount + 1,
                lastPracticedAt = System.currentTimeMillis()
            )
        )
        addStars(1)
    }

    suspend fun recordQuizFinished(earnedStars: Int, streak: Int) {
        val stats = dao.getStatsOnce() ?: LearningStatsEntity()
        dao.upsertStats(
            stats.copy(
                totalStars = stats.totalStars + earnedStars,
                quizzesCompleted = stats.quizzesCompleted + 1,
                bestStreak = maxOf(stats.bestStreak, streak)
            )
        )
    }

    suspend fun addStars(delta: Int) {
        if (delta <= 0) return
        val stats = dao.getStatsOnce() ?: LearningStatsEntity()
        dao.upsertStats(stats.copy(totalStars = stats.totalStars + delta))
    }

    suspend fun setSlowSpeech(enabled: Boolean) = preferencesRepository.setSlowSpeech(enabled)
    suspend fun setAutoPronounce(enabled: Boolean) = preferencesRepository.setAutoPronounce(enabled)
    suspend fun setToneChimeEnabled(enabled: Boolean) = preferencesRepository.setToneChimeEnabled(enabled)
    suspend fun addCatPuzzlePieces(delta: Int) = preferencesRepository.addCatPuzzlePieces(delta)
    suspend fun saveRewardProgressMap(map: Map<String, Int>, totalPieces: Int) =
        preferencesRepository.saveRewardProgressMap(map, totalPieces)

    suspend fun addCustomReward(meta: CustomRewardMeta) = preferencesRepository.addCustomReward(meta)

    suspend fun addCustomRewards(metas: List<CustomRewardMeta>) = preferencesRepository.addCustomRewards(metas)

    suspend fun deleteCustomReward(id: String) {
        val removed = preferencesRepository.removeCustomReward(id)
        if (removed != null) {
            CustomRewardStorage.deleteImageFile(removed.filePath)
        }
    }

    suspend fun recordDailyTaskAnswer(dateKey: String, isCorrect: Boolean) {
        preferencesRepository.recordDailyTaskAnswer(dateKey, isCorrect)
    }

    suspend fun completeDailyTaskAndClaimFlowers(
        dateKey: String,
        correctCount: Int,
        earnedFlowers: Int,
        earnedStars: Int
    ): Boolean {
        val claimed = preferencesRepository.claimDailyTaskReward(
            dateKey = dateKey,
            correctCount = correctCount,
            earnedFlowers = earnedFlowers
        )
        if (claimed && earnedStars > 0) {
            addStars(earnedStars)
        }
        return claimed
    }

    suspend fun recordWrongPinyin(
        pinyinId: String,
        pinyinSymbol: String,
        modeName: String,
        prompt: String,
        selectedOption: String,
        correctOption: String,
        explanation: String
    ) {
        if (pinyinId.isBlank()) return
        val existing = dao.getWrongPinyinById(pinyinId)
        val updated = WrongPinyinEntity(
            pinyinId = pinyinId,
            pinyinSymbol = pinyinSymbol.ifBlank { existing?.pinyinSymbol ?: pinyinId },
            wrongCount = (existing?.wrongCount ?: 0) + 1,
            lastModeName = modeName,
            lastPrompt = prompt,
            lastSelectedOption = selectedOption,
            lastCorrectOption = correctOption,
            lastExplanation = explanation,
            lastWrongAt = System.currentTimeMillis()
        )
        dao.upsertWrongPinyin(updated)
    }

    suspend fun removeWrongPinyin(pinyinId: String) {
        if (pinyinId.isBlank()) return
        dao.deleteWrongPinyinById(pinyinId)
    }

    suspend fun clearAllWrongPinyin() {
        dao.clearAllWrongPinyin()
    }

    suspend fun toggleHanziMastered(hanziId: String) {
        val current = dao.getHanziProgressById(hanziId) ?: HanziProgressEntity(hanziId = hanziId)
        val newMastered = !current.isMastered
        dao.upsertHanziProgress(
            current.copy(
                isMastered = newMastered,
                lastPracticedAt = System.currentTimeMillis()
            )
        )
        if (newMastered && !current.isMastered) {
            addStars(2)
        }
    }

    suspend fun recordHanziTracingCompleted(hanziId: String, earnedStars: Int = 1) {
        val current = dao.getHanziProgressById(hanziId) ?: HanziProgressEntity(hanziId = hanziId)
        dao.upsertHanziProgress(
            current.copy(
                tracingCount = current.tracingCount + 1,
                lastPracticedAt = System.currentTimeMillis()
            )
        )
        if (earnedStars > 0) {
            addStars(earnedStars)
        }
    }

    suspend fun recordHanziCoachCompleted(hanziId: String, earnedStars: Int = 1) {
        val current = dao.getHanziProgressById(hanziId) ?: HanziProgressEntity(hanziId = hanziId)
        dao.upsertHanziProgress(
            current.copy(
                coachCount = current.coachCount + 1,
                lastPracticedAt = System.currentTimeMillis()
            )
        )
        if (earnedStars > 0) {
            addStars(earnedStars)
        }
    }

    suspend fun resetAllProgress() {
        dao.clearAllProgress()
        dao.clearAllHanziProgress()
        dao.clearStats()
        dao.clearAllWrongPinyin()
        preferencesRepository.resetCatRewards()
    }
}
