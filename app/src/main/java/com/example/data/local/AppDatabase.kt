package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        PinyinProgressEntity::class,
        LearningStatsEntity::class,
        WrongPinyinEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun pinyinDao(): PinyinDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `wrong_pinyin_records` (
                        `pinyinId` TEXT NOT NULL,
                        `pinyinSymbol` TEXT NOT NULL,
                        `wrongCount` INTEGER NOT NULL,
                        `lastModeName` TEXT NOT NULL,
                        `lastPrompt` TEXT NOT NULL,
                        `lastSelectedOption` TEXT NOT NULL,
                        `lastCorrectOption` TEXT NOT NULL,
                        `lastExplanation` TEXT NOT NULL,
                        `lastWrongAt` INTEGER NOT NULL,
                        PRIMARY KEY(`pinyinId`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pinyin_garden.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
