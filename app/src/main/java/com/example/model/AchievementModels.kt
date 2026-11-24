package com.example.model

import androidx.compose.runtime.Immutable

enum class BadgeTier {
    SPROUT,
    EXPLORER,
    EXPERT,
    MASTER,
    CHAMPION,
    GRANDMASTER
}

@Immutable
data class PinyinMasterBadge(
    val id: String,
    val rankLabel: String,
    val title: String,
    val requiredQuizzes: Int,
    val description: String,
    val cheerPhrase: String,
    val tier: BadgeTier
)

object PinyinAchievementsCatalog {
    val badges: List<PinyinMasterBadge> = listOf(
        PinyinMasterBadge(
            id = "badge_sprout_1",
            rankLabel = "Lv.1",
            title = "拼音启蒙小星",
            requiredQuizzes = 1,
            description = "完成第 1 次拼音闯关，迈出闪亮第一步",
            cheerPhrase = "太棒啦！你点亮了第一枚拼音启蒙小星勋章！",
            tier = BadgeTier.SPROUT
        ),
        PinyinMasterBadge(
            id = "badge_explorer_3",
            rankLabel = "Lv.2",
            title = "拼音探索家",
            requiredQuizzes = 3,
            description = "累计完成 3 次拼音闯关，声母韵母越来越熟",
            cheerPhrase = "厉害哦！恭喜成为小小拼音探索家！",
            tier = BadgeTier.EXPLORER
        ),
        PinyinMasterBadge(
            id = "badge_expert_5",
            rankLabel = "Lv.3",
            title = "拼读小能手",
            requiredQuizzes = 5,
            description = "累计完成 5 次拼音闯关，四声调难不倒你",
            cheerPhrase = "真了不起！你已经是拼读小能手啦！",
            tier = BadgeTier.EXPERT
        ),
        PinyinMasterBadge(
            id = "badge_master_10",
            rankLabel = "Lv.4",
            title = "拼音小达人",
            requiredQuizzes = 10,
            description = "累计完成 10 次拼音闯关，荣获小达人勋章",
            cheerPhrase = "哇塞！恭喜你正式解锁拼音小达人勋章！",
            tier = BadgeTier.MASTER
        ),
        PinyinMasterBadge(
            id = "badge_champion_20",
            rankLabel = "Lv.5",
            title = "黄金拼音之星",
            requiredQuizzes = 20,
            description = "累计完成 20 次拼音闯关，拼音基础稳稳的",
            cheerPhrase = "闪闪发光！黄金拼音之星非你莫属！",
            tier = BadgeTier.CHAMPION
        ),
        PinyinMasterBadge(
            id = "badge_grandmaster_35",
            rankLabel = "Lv.6",
            title = "小雪拼音大满贯",
            requiredQuizzes = 35,
            description = "累计完成 35 次拼音闯关，解锁最高荣耀徽章",
            cheerPhrase = "太厉害了！你拿下了小雪拼音大满贯终极勋章！",
            tier = BadgeTier.GRANDMASTER
        )
    )

    fun isUnlocked(badge: PinyinMasterBadge, completedQuizzes: Int): Boolean =
        completedQuizzes >= badge.requiredQuizzes

    fun unlockedBadges(completedQuizzes: Int): List<PinyinMasterBadge> =
        badges.filter { isUnlocked(it, completedQuizzes) }

    fun currentHighestBadge(completedQuizzes: Int): PinyinMasterBadge? =
        badges.lastOrNull { isUnlocked(it, completedQuizzes) }

    fun nextLockedBadge(completedQuizzes: Int): PinyinMasterBadge? =
        badges.firstOrNull { !isUnlocked(it, completedQuizzes) }

    fun newlyUnlockedBetween(beforeQuizzes: Int, afterQuizzes: Int): List<PinyinMasterBadge> =
        badges.filter { badge ->
            beforeQuizzes < badge.requiredQuizzes && afterQuizzes >= badge.requiredQuizzes
        }

    fun findById(id: String): PinyinMasterBadge? = badges.firstOrNull { it.id == id }

    fun progressFractionToNext(completedQuizzes: Int): Float {
        val next = nextLockedBadge(completedQuizzes) ?: return 1f
        val prevRequired = currentHighestBadge(completedQuizzes)?.requiredQuizzes ?: 0
        val span = (next.requiredQuizzes - prevRequired).coerceAtLeast(1)
        val currentInSpan = (completedQuizzes - prevRequired).coerceIn(0, span)
        return currentInSpan.toFloat() / span.toFloat()
    }
}
