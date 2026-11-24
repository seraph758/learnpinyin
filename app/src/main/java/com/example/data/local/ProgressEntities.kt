package com.example.data.local

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey

@Immutable
@Entity(tableName = "pinyin_progress")
data class PinyinProgressEntity(
    @PrimaryKey val pinyinId: String,
    val isMastered: Boolean = false,
    val tracingCount: Int = 0,
    val practiceCount: Int = 0,
    val lastPracticedAt: Long = 0L
)

@Immutable
@Entity(tableName = "learning_stats")
data class LearningStatsEntity(
    @PrimaryKey val id: Int = 1,
    val totalStars: Int = 0,
    val quizzesCompleted: Int = 0,
    val bestStreak: Int = 0
)
