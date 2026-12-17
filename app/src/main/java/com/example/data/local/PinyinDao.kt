package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PinyinDao {
    @Query("SELECT * FROM pinyin_progress")
    fun observeAllProgress(): Flow<List<PinyinProgressEntity>>

    @Query("SELECT * FROM pinyin_progress WHERE pinyinId = :pinyinId LIMIT 1")
    suspend fun getProgressById(pinyinId: String): PinyinProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: PinyinProgressEntity)

    @Query("DELETE FROM pinyin_progress")
    suspend fun clearAllProgress()

    @Query("SELECT * FROM learning_stats WHERE id = 1 LIMIT 1")
    fun observeStats(): Flow<LearningStatsEntity?>

    @Query("SELECT * FROM learning_stats WHERE id = 1 LIMIT 1")
    suspend fun getStatsOnce(): LearningStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStats(stats: LearningStatsEntity)

    @Query("DELETE FROM learning_stats")
    suspend fun clearStats()

    @Query("SELECT * FROM wrong_pinyin_records ORDER BY wrongCount DESC, lastWrongAt DESC")
    fun observeAllWrongPinyin(): Flow<List<WrongPinyinEntity>>

    @Query("SELECT * FROM wrong_pinyin_records WHERE pinyinId = :pinyinId LIMIT 1")
    suspend fun getWrongPinyinById(pinyinId: String): WrongPinyinEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWrongPinyin(entity: WrongPinyinEntity)

    @Query("DELETE FROM wrong_pinyin_records WHERE pinyinId = :pinyinId")
    suspend fun deleteWrongPinyinById(pinyinId: String)

    @Query("DELETE FROM wrong_pinyin_records")
    suspend fun clearAllWrongPinyin()

    @Query("SELECT * FROM hanzi_progress")
    fun observeAllHanziProgress(): Flow<List<HanziProgressEntity>>

    @Query("SELECT * FROM hanzi_progress WHERE hanziId = :hanziId LIMIT 1")
    suspend fun getHanziProgressById(hanziId: String): HanziProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHanziProgress(entity: HanziProgressEntity)

    @Query("DELETE FROM hanzi_progress")
    suspend fun clearAllHanziProgress()
}
