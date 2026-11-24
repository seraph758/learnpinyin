package com.example.model

import androidx.compose.runtime.Immutable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Immutable
data class DailyTaskStatus(
    val dateKey: String = "",
    val answeredCount: Int = 0,
    val correctCount: Int = 0,
    val rewardClaimed: Boolean = false,
    val totalRedFlowers: Int = 0,
    val streakDays: Int = 0
) {
    val isCompletedToday: Boolean
        get() = rewardClaimed || answeredCount >= DAILY_QUESTION_COUNT

    val remainingCount: Int
        get() = (DAILY_QUESTION_COUNT - answeredCount).coerceIn(0, DAILY_QUESTION_COUNT)

    companion object {
        const val DAILY_QUESTION_COUNT = 5
    }
}

@Immutable
sealed interface DailyTaskSessionState {
    @Immutable
    data object Idle : DailyTaskSessionState

    @Immutable
    data class Active(
        val questions: List<QuizQuestion>,
        val currentIndex: Int,
        val selectedOptionIndex: Int?,
        val correctCount: Int,
        val isPracticeReplay: Boolean
    ) : DailyTaskSessionState

    @Immutable
    data class Completed(
        val correctCount: Int,
        val totalQuestions: Int,
        val earnedFlowers: Int,
        val earnedStars: Int,
        val totalRedFlowers: Int,
        val streakDays: Int,
        val alreadyClaimedBefore: Boolean
    ) : DailyTaskSessionState
}

object DailyTaskCatalog {
    const val QUESTIONS_PER_DAY = DailyTaskStatus.DAILY_QUESTION_COUNT

    fun currentDateKey(nowMillis: Long = System.currentTimeMillis()): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Date(nowMillis))
    }

    fun normalizeForDate(
        storedDateKey: String,
        storedAnsweredCount: Int,
        storedCorrectCount: Int,
        storedRewardClaimed: Boolean,
        totalRedFlowers: Int,
        streakDays: Int,
        todayKey: String = currentDateKey()
    ): DailyTaskStatus {
        return if (storedDateKey == todayKey) {
            DailyTaskStatus(
                dateKey = todayKey,
                answeredCount = storedAnsweredCount.coerceIn(0, QUESTIONS_PER_DAY),
                correctCount = storedCorrectCount.coerceIn(0, QUESTIONS_PER_DAY),
                rewardClaimed = storedRewardClaimed,
                totalRedFlowers = totalRedFlowers.coerceAtLeast(0),
                streakDays = streakDays.coerceAtLeast(0)
            )
        } else {
            DailyTaskStatus(
                dateKey = todayKey,
                answeredCount = 0,
                correctCount = 0,
                rewardClaimed = false,
                totalRedFlowers = totalRedFlowers.coerceAtLeast(0),
                streakDays = streakDays.coerceAtLeast(0)
            )
        }
    }

    fun flowerRewardForScore(correctCount: Int, totalQuestions: Int = QUESTIONS_PER_DAY): Int {
        return if (totalQuestions > 0 && correctCount >= totalQuestions) 3 else 2
    }

    fun starRewardForScore(correctCount: Int, totalQuestions: Int = QUESTIONS_PER_DAY): Int {
        val base = (correctCount.coerceAtLeast(1) + 1) / 2
        val bonus = if (totalQuestions > 0 && correctCount >= totalQuestions) 1 else 0
        return (base + bonus).coerceAtLeast(1)
    }
}
