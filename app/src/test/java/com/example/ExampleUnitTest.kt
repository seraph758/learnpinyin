package com.example

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.example.data.BasicStrokesAndRadicalsData
import com.example.data.HanziCurriculumData
import com.example.data.PinyinBlender
import com.example.data.PinyinCurriculum
import com.example.data.QuizQuestionFactory
import com.example.data.local.WrongPinyinEntity
import com.example.model.CatRewardsCatalog
import com.example.model.CustomRewardMeta
import com.example.model.DailyTaskCatalog
import com.example.model.EncouragementCatalog
import com.example.model.HanziStrokeGuide
import com.example.model.PinyinAchievementsCatalog
import com.example.model.PinyinCategory
import com.example.model.PinyinTone
import com.example.model.QuizMode
import com.example.model.StrokePoint
import com.example.ui.components.AppBitmapCache
import com.example.ui.components.checkUserStrokeMatchesGuide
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

    @Test
    fun dailyTaskCatalogNormalizesDateAndComputesRedFlowers() {
        val sameDay = DailyTaskCatalog.normalizeForDate(
            storedDateKey = "2026-11-24",
            storedAnsweredCount = 3,
            storedCorrectCount = 2,
            storedRewardClaimed = false,
            totalRedFlowers = 7,
            streakDays = 4,
            todayKey = "2026-11-24"
        )
        assertEquals(3, sameDay.answeredCount)
        assertEquals(2, sameDay.remainingCount)
        assertFalse(sameDay.isCompletedToday)
        assertEquals(7, sameDay.totalRedFlowers)
        assertEquals(4, sameDay.streakDays)

        val nextDay = DailyTaskCatalog.normalizeForDate(
            storedDateKey = "2026-11-24",
            storedAnsweredCount = 5,
            storedCorrectCount = 5,
            storedRewardClaimed = true,
            totalRedFlowers = 10,
            streakDays = 5,
            todayKey = "2026-11-25"
        )
        assertEquals(0, nextDay.answeredCount)
        assertEquals(0, nextDay.correctCount)
        assertEquals(5, nextDay.remainingCount)
        assertFalse(nextDay.isCompletedToday)
        assertEquals(10, nextDay.totalRedFlowers)
        assertEquals(5, nextDay.streakDays)

        assertEquals(2, DailyTaskCatalog.flowerRewardForScore(3, 5))
        assertEquals(3, DailyTaskCatalog.flowerRewardForScore(5, 5))
        assertEquals(4, DailyTaskCatalog.starRewardForScore(5, 5))
    }

    @Test
    fun dailyMixedQuestionsGenerateFiveValidQuestions() {
        val questions = QuizQuestionFactory.generateDailyMixedQuestions(
            allItems = PinyinCurriculum.allItems,
            count = DailyTaskCatalog.QUESTIONS_PER_DAY
        )
        assertEquals(5, questions.size)
        questions.forEach { q ->
            assertEquals(4, q.options.size)
            assertTrue(q.correctIndex in 0 until 4)
            assertTrue(q.promptText.isNotBlank())
            assertTrue(q.targetPinyinId.isNotBlank())
        }
    }

    @Test
    fun allQuizModesTagValidTargetPinyinIds() {
        val allItems = PinyinCurriculum.allItems
        val validIds = allItems.mapTo(hashSetOf()) { it.id }
        QuizMode.entries.forEach { mode ->
            val questions = QuizQuestionFactory.generateQuestions(allItems, mode, count = 10)
            assertEquals(10, questions.size)
            questions.forEach { q ->
                assertTrue("Mode $mode missing valid targetPinyinId: ${q.targetPinyinId}", q.targetPinyinId in validIds)
                assertTrue("Mode $mode missing targetPinyinSymbol", q.targetPinyinSymbol.isNotBlank())
                assertEquals(4, q.options.size)
                assertTrue(q.correctIndex in 0 until 4)
            }
        }
    }

    @Test
    fun wrongReviewQuestionsTargetRecordedMistakesInPriorityOrder() {
        val allItems = PinyinCurriculum.allItems
        val first = allItems[0]
        val second = allItems[5]
        val third = allItems[25]
        val records = listOf(
            WrongPinyinEntity(
                pinyinId = first.id,
                pinyinSymbol = first.symbol,
                wrongCount = 1,
                lastModeName = QuizMode.LISTEN_PICK.name,
                lastWrongAt = 100L
            ),
            WrongPinyinEntity(
                pinyinId = second.id,
                pinyinSymbol = second.symbol,
                wrongCount = 4,
                lastModeName = QuizMode.MNEMONIC_GUESS.name,
                lastWrongAt = 50L
            ),
            WrongPinyinEntity(
                pinyinId = third.id,
                pinyinSymbol = third.symbol,
                wrongCount = 1,
                lastModeName = QuizMode.WORD_MATCH.name,
                lastWrongAt = 300L
            )
        )

        val reviewQuestions = QuizQuestionFactory.generateWrongReviewQuestions(allItems, records, maxCount = 10)
        assertEquals(listOf(second.id, third.id, first.id), reviewQuestions.map { it.targetPinyinId })
        reviewQuestions.forEach { q ->
            assertEquals(4, q.options.size)
            assertTrue(q.correctIndex in 0 until 4)
        }
        assertEquals(emptyList<String>(), QuizQuestionFactory.generateWrongReviewQuestions(allItems, emptyList()).map { it.targetPinyinId })
    }

    @Test
    fun hanziCurriculumAndBasicStrokesHaveValidStrokeGuides() {
        assertEquals(12, BasicStrokesAndRadicalsData.basicStrokes.size)
        assertEquals(12, BasicStrokesAndRadicalsData.radicals.size)
        assertEquals(10, BasicStrokesAndRadicalsData.combineRecipes.size)

        BasicStrokesAndRadicalsData.basicStrokes.forEach { stroke ->
            assertTrue("${stroke.id} needs >=2 stroke points", stroke.guide.points.size >= 2)
            stroke.guide.points.forEach { pt ->
                assertTrue(pt.x in 0f..1f && pt.y in 0f..1f)
            }
        }

        val items = HanziCurriculumData.allItems
        assertTrue("Expected at least 30 Grade-1 Hanzi items", items.size >= 30)
        items.forEach { item ->
            assertEquals("${item.character} stroke count mismatch", item.strokeCount, item.strokes.size)
            assertTrue(item.pinyin.isNotBlank())
            assertTrue(item.words.isNotEmpty())
            assertTrue(item.voiceCoachScript.isNotBlank())
            item.strokes.forEach { guide ->
                assertTrue("${item.character} stroke ${guide.name} needs >=2 points", guide.points.size >= 2)
                guide.points.forEach { pt ->
                    assertTrue(pt.x in 0f..1f && pt.y in 0f..1f)
                }
            }
        }
    }

    @Test
    fun strokeMatcherValidatesDirectionAndPosition() {
        val horizontalGuide = HanziStrokeGuide(
            name = "横",
            points = listOf(StrokePoint(0.15f, 0.50f), StrokePoint(0.85f, 0.50f)),
            tip = "从左到右写横"
        )
        val size = IntSize(300, 300)

        val validLeftToRight = listOf(
            Offset(48f, 150f),
            Offset(120f, 152f),
            Offset(200f, 148f),
            Offset(252f, 150f)
        )
        assertTrue(checkUserStrokeMatchesGuide(validLeftToRight, horizontalGuide, size))

        // Reverse direction (right-to-left) should be rejected
        val reversedRightToLeft = validLeftToRight.reversed()
        assertFalse(checkUserStrokeMatchesGuide(reversedRightToLeft, horizontalGuide, size))

        // Off-track stroke far away should be rejected
        val offTrack = listOf(
            Offset(45f, 40f),
            Offset(150f, 40f),
            Offset(255f, 40f)
        )
        assertFalse(checkUserStrokeMatchesGuide(offTrack, horizontalGuide, size))
    }
}
