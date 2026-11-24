package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.example.R

@Immutable
sealed interface RewardImageSource {
    @Immutable
    data class Drawable(@DrawableRes val resId: Int) : RewardImageSource
    @Immutable
    data class LocalFile(val filePath: String) : RewardImageSource
}

@Immutable
data class CatRewardCard(
    val id: String,
    val title: String,
    val caption: String,
    val imageSource: RewardImageSource,
    val meowPhrase: String,
    val pieceCount: Int = CatRewardsCatalog.PIECES_PER_CARD,
    val isCustom: Boolean = false
) {
    val gridRows: Int
        get() = when (pieceCount) {
            6 -> 2
            9 -> 3
            else -> 2
        }

    val gridCols: Int
        get() = when (pieceCount) {
            6 -> 3
            9 -> 3
            else -> 2
        }
}

@Immutable
data class CustomRewardMeta(
    val id: String,
    val title: String,
    val caption: String,
    val filePath: String,
    val pieceCount: Int,
    val createdAt: Long
)

object CatRewardsCatalog {
    const val PIECES_PER_CARD = 4
    val allowedCustomPieceCounts = listOf(4, 6, 9)

    val builtInCards: List<CatRewardCard> = listOf(
        CatRewardCard(
            id = "fish_cookie",
            title = "鱼干抱抱·小雪",
            caption = "小雪抱到了香喷喷的金鱼小饼干！",
            imageSource = RewardImageSource.Drawable(R.drawable.img_cat_reward_1),
            meowPhrase = "喵呜~ 小鱼饼干真香呀！"
        ),
        CatRewardCard(
            id = "butterfly_garden",
            title = "花园扑蝶·小雪",
            caption = "小雪在雏菊草地上和蝴蝶做游戏！",
            imageSource = RewardImageSource.Drawable(R.drawable.img_cat_reward_2),
            meowPhrase = "喵呜！蝴蝶姐姐等等我！"
        ),
        CatRewardCard(
            id = "piano_concert",
            title = "小钢琴家·小雪",
            caption = "叮叮咚咚，小雪弹出彩虹音符啦！",
            imageSource = RewardImageSource.Drawable(R.drawable.img_cat_reward_3),
            meowPhrase = "喵呜♪ 拼音歌真好听！"
        ),
        CatRewardCard(
            id = "moon_stargaze",
            title = "月亮晚安·小雪",
            caption = "戴上小睡帽，小雪在月亮上数星星！",
            imageSource = RewardImageSource.Drawable(R.drawable.img_cat_reward_4),
            meowPhrase = "喵呜~ 摘一颗小星星送给你！"
        )
    )

    // Backward-compatible alias for tests/callers expecting built-in defaults
    val cards: List<CatRewardCard> get() = builtInCards

    val totalPieces: Int
        get() = builtInCards.sumOf { it.pieceCount }

    fun mergeCards(customMetas: List<CustomRewardMeta>): List<CatRewardCard> {
        val customCards = customMetas.map { meta ->
            CatRewardCard(
                id = meta.id,
                title = meta.title,
                caption = meta.caption,
                imageSource = RewardImageSource.LocalFile(meta.filePath),
                meowPhrase = "喵呜！解锁了专属画片：${meta.title}！",
                pieceCount = if (meta.pieceCount in allowedCustomPieceCounts) meta.pieceCount else PIECES_PER_CARD,
                isCustom = true
            )
        }
        // Custom cards placed first so children collect parent-added rewards right away
        return customCards + builtInCards
    }

    fun normalizeProgressMap(
        cards: List<CatRewardCard>,
        rawMap: Map<String, Int>,
        legacyTotalPieces: Int
    ): Map<String, Int> {
        if (rawMap.isNotEmpty()) {
            return cards.associate { card ->
                card.id to (rawMap[card.id] ?: 0).coerceIn(0, card.pieceCount)
            }
        }
        // Seamless upgrade migration from earlier single integer counter
        var remaining = legacyTotalPieces.coerceAtLeast(0)
        val migrated = mutableMapOf<String, Int>()
        for (card in builtInCards) {
            val take = remaining.coerceIn(0, card.pieceCount)
            migrated[card.id] = take
            remaining -= take
        }
        return cards.associate { it.id to (migrated[it.id] ?: 0) }
    }

    data class AllocationOutcome(
        val updatedMap: Map<String, Int>,
        val targetCardId: String,
        val actualAddedPieces: Int
    )

    fun allocateNewPieces(
        cards: List<CatRewardCard>,
        currentMap: Map<String, Int>,
        newPieces: Int
    ): AllocationOutcome {
        if (cards.isEmpty() || newPieces <= 0) {
            return AllocationOutcome(currentMap, cards.firstOrNull()?.id ?: "", 0)
        }
        val mutable = currentMap.toMutableMap()
        var remaining = newPieces
        var added = 0
        var primaryCardId: String? = null

        // Prioritize unfinished custom cards first, then built-in cards
        val ordered = cards.filter { it.isCustom } + cards.filter { !it.isCustom }
        for (card in ordered) {
            if (remaining <= 0) break
            val cur = (mutable[card.id] ?: 0).coerceIn(0, card.pieceCount)
            val space = card.pieceCount - cur
            if (space > 0) {
                val give = minOf(remaining, space)
                mutable[card.id] = cur + give
                remaining -= give
                added += give
                if (primaryCardId == null) {
                    primaryCardId = card.id
                }
            }
        }
        val fallbackId = primaryCardId ?: ordered.first().id
        return AllocationOutcome(mutable, fallbackId, added)
    }

    fun completedCardsCount(cards: List<CatRewardCard>, progressMap: Map<String, Int>): Int {
        return cards.count { card -> (progressMap[card.id] ?: 0) >= card.pieceCount }
    }

    fun totalUnlockedPieces(cards: List<CatRewardCard>, progressMap: Map<String, Int>): Int {
        return cards.sumOf { card -> (progressMap[card.id] ?: 0).coerceIn(0, card.pieceCount) }
    }

    fun totalPossiblePieces(cards: List<CatRewardCard>): Int {
        return cards.sumOf { it.pieceCount }
    }

    fun unlockedPiecesForCard(totalUnlockedPieces: Int, cardIndex: Int): Int {
        return (totalUnlockedPieces - cardIndex * PIECES_PER_CARD).coerceIn(0, PIECES_PER_CARD)
    }

    fun isCardCompleted(totalUnlockedPieces: Int, cardIndex: Int): Boolean {
        return unlockedPiecesForCard(totalUnlockedPieces, cardIndex) >= PIECES_PER_CARD
    }

    fun completedCardsCount(totalUnlockedPieces: Int): Int {
        return builtInCards.indices.count { isCardCompleted(totalUnlockedPieces, it) }
    }

    fun rewardPiecesForQuizScore(score: Int, totalQuestions: Int): Int {
        return if (totalQuestions > 0 && score >= (totalQuestions * 0.8f).toInt()) 2 else 1
    }

    fun activeCardIndex(totalUnlockedPieces: Int): Int {
        if (totalUnlockedPieces <= 0) return 0
        val idx = (totalUnlockedPieces - 1) / PIECES_PER_CARD
        return idx.coerceIn(0, builtInCards.lastIndex)
    }
}
