package com.example

import com.example.data.PinyinBlender
import com.example.data.PinyinCurriculum
import com.example.model.CatRewardsCatalog
import com.example.model.CustomRewardMeta
import com.example.model.PinyinCategory
import com.example.model.PinyinTone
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
}
