package com.example

import com.example.data.PinyinBlender
import com.example.data.PinyinCurriculum
import com.example.model.CatRewardsCatalog
import com.example.model.CustomRewardMeta
import com.example.model.EncouragementCatalog
import com.example.model.PinyinAchievementsCatalog
import com.example.model.PinyinCategory
import com.example.model.PinyinTone
import com.example.ui.components.AppBitmapCache
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun curriculumContainsAll63StandardPinyinItems() {
        assertEquals(63, PinyinCurriculum.allItems.size)
        assertEquals(23, PinyinCurriculum.getByCategory(PinyinCategory.INITIALS).size)
        assertEquals(24, PinyinCurriculum.getByCategory(PinyinCategory.FINALS).size)
        assertEquals(16, PinyinCurriculum.getByCategory(PinyinCategory.WHOLE_SYLLABLES).size)
    }

    @Test
    fun toneMarkPlacementFollowsMandarinRules() {
        // 'a' takes priority
        assertEquals(listOf("bā", "bá", "bǎ", "bà"), PinyinBlender.applyToneToSyllable("b", "a"))
        // 'iu' marks 'u', 'ui' marks 'i'
        assertEquals(listOf("qiū", "qiú", "qiǔ", "qiù"), PinyinBlender.applyToneToSyllable("q", "iu"))
        assertEquals(listOf("shuī", "shuí", "shuǐ", "shuì"), PinyinBlender.applyToneToSyllable("sh", "ui"))
        // j/q/x + ü drops umlaut visually
        assertEquals(listOf("jū", "jú", "jǔ", "jù"), PinyinBlender.applyToneToSyllable("j", "ü"))
    }

    @Test
    fun blenderValidatesPhonotactics() {
        val valid = PinyinBlender.blend("m", "a", PinyinTone.FIRST)
        assertTrue(valid.isValid)
        assertEquals("mā", valid.syllableWithTone)
        assertEquals("妈", valid.sampleChar)

        val invalid = PinyinBlender.blend("b", "ü", PinyinTone.FIRST)
        assertFalse(invalid.isValid)
    }

    @Test
    fun catRewardsCatalogCalculatesPuzzleProgress() {
        assertEquals(4, CatRewardsCatalog.cards.size)
        assertEquals(16, CatRewardsCatalog.totalPieces)
        assertEquals(1, CatRewardsCatalog.rewardPiecesForQuizScore(6, 10))
        assertEquals(2, CatRewardsCatalog.rewardPiecesForQuizScore(8, 10))
        assertEquals(4, CatRewardsCatalog.unlockedPiecesForCard(6, 0))
        assertEquals(2, CatRewardsCatalog.unlockedPiecesForCard(6, 1))
        assertEquals(0, CatRewardsCatalog.unlockedPiecesForCard(6, 2))
        assertEquals(1, CatRewardsCatalog.completedCardsCount(6))
        assertEquals(1, CatRewardsCatalog.activeCardIndex(6))
    }

    @Test
    fun customRewardsSplitIntoGridAndPrioritizeUnlocking() {
        val custom = CustomRewardMeta(
            id = "custom_1",
            title = "小雪的乐高",
            caption = "自定义奖励",
            filePath = "/tmp/fake.jpg",
            pieceCount = 6,
            createdAt = 100L
        )
        val merged = CatRewardsCatalog.mergeCards(listOf(custom))
        assertEquals(5, merged.size)
        assertTrue(merged.first().isCustom)
        assertEquals(2, merged.first().gridRows)
        assertEquals(3, merged.first().gridCols)

        val initialMap = CatRewardsCatalog.normalizeProgressMap(merged, emptyMap(), legacyTotalPieces = 2)
        val outcome = CatRewardsCatalog.allocateNewPieces(merged, initialMap, newPieces = 2)
        assertEquals("custom_1", outcome.targetCardId)
        assertEquals(2, outcome.actualAddedPieces)
        assertEquals(2, outcome.updatedMap["custom_1"])
        assertEquals(2, outcome.updatedMap["fish_cookie"])
    }

    @Test
    fun achievementsUnlockProgressivelyByCompletedQuizzes() {
        assertEquals(6, PinyinAchievementsCatalog.badges.size)
        assertEquals(0, PinyinAchievementsCatalog.unlockedBadges(0).size)
        assertEquals(null, PinyinAchievementsCatalog.currentHighestBadge(0))
        assertEquals("badge_sprout_1", PinyinAchievementsCatalog.nextLockedBadge(0)?.id)

        val unlockedAtOne = PinyinAchievementsCatalog.newlyUnlockedBetween(0, 1)
        assertEquals(listOf("badge_sprout_1"), unlockedAtOne.map { it.id })
        assertEquals("拼音启蒙小星", PinyinAchievementsCatalog.currentHighestBadge(1)?.title)

        val unlockedAtTen = PinyinAchievementsCatalog.newlyUnlockedBetween(9, 10)
        assertEquals(listOf("badge_master_10"), unlockedAtTen.map { it.id })
        assertEquals("拼音小达人", PinyinAchievementsCatalog.currentHighestBadge(10)?.title)

        assertEquals(6, PinyinAchievementsCatalog.unlockedBadges(35).size)
        assertEquals(null, PinyinAchievementsCatalog.nextLockedBadge(35))
        assertEquals(1f, PinyinAchievementsCatalog.progressFractionToNext(35))
    }

    @Test
    fun encouragementCatalogProvidesNotesAndPraises() {
        assertEquals(8, EncouragementCatalog.notes.size)
        assertEquals(EncouragementCatalog.notes.first(), EncouragementCatalog.noteAt(0))
        assertEquals(EncouragementCatalog.notes.first(), EncouragementCatalog.noteAt(8))
        assertEquals(EncouragementCatalog.notes.last(), EncouragementCatalog.noteAt(-1))
        assertTrue(EncouragementCatalog.noteForDay(10).voiceLine.isNotBlank())
        assertTrue(EncouragementCatalog.tracingPraiseFor(3).contains("+1★"))
    }

    @Test
    fun bitmapSampleSizeScalesLargeImages() {
        assertEquals(1, AppBitmapCache.calculateSampleSize(400, 400, 512))
        assertEquals(2, AppBitmapCache.calculateSampleSize(1200, 896, 400))
        assertEquals(4, AppBitmapCache.calculateSampleSize(2048, 2048, 400))
    }
}
