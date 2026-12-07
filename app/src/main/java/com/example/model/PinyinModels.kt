package com.example.model

import androidx.compose.runtime.Immutable

enum class PinyinCategory(
    val title: String,
    val badge: String,
    val subtitle: String,
    val totalCount: Int
) {
    INITIALS(
        title = "声母城堡",
        badge = "声母",
        subtitle = "23个好伙伴，发音轻又短",
        totalCount = 23
    ),
    FINALS(
        title = "韵母森林",
        badge = "韵母",
        subtitle = "24个小精灵，发音响又长",
        totalCount = 24
    ),
    WHOLE_SYLLABLES(
        title = "整体认读岛",
        badge = "整体认读",
        subtitle = "16个小音节，直接读出来",
        totalCount = 16
    )
}

enum class PinyinTone(
    val number: Int,
    val title: String,
    val shortTitle: String,
    val pitchRule: String,
    val markExample: String
) {
    FIRST(1, "一声平", "1声", "起音高高一路平", "ˉ"),
    SECOND(2, "二声扬", "2声", "由低到高往上扬", "ˊ"),
    THIRD(3, "三声拐弯", "3声", "先降后升拐个弯", "ˇ"),
    FOURTH(4, "四声降", "4声", "从高到低用力降", "ˋ")
}

@Immutable
data class ToneExample(
    val tone: PinyinTone,
    val syllableWithTone: String,
    val sampleChar: String,
    val sampleWord: String,
    val emoji: String
)

@Immutable
data class PinyinItem(
    val id: String,
    val symbol: String,
    val category: PinyinCategory,
    val subGroup: String,
    val mnemonic: String,
    val pronunciationTip: String,
    val spokenSyllable: String,
    val emoji: String,
    val sampleWord: String,
    val samplePinyin: String,
    val toneExamples: List<ToneExample>
)

@Immutable
data class BlendResult(
    val initial: String,
    val final: String,
    val tone: PinyinTone,
    val syllableWithTone: String,
    val sampleChar: String,
    val sampleWord: String,
    val emoji: String,
    val isValid: Boolean,
    val hintMessage: String
)

enum class QuizMode(
    val title: String,
    val subtitle: String,
    val badge: String
) {
    LISTEN_PICK(
        title = "听音找拼音",
        subtitle = "听一听声音，找出对应拼音卡片",
        badge = "听力挑战"
    ),
    TONE_HILLS(
        title = "声调小山坡",
        subtitle = "辨别四声调，选对小山坡路线",
        badge = "声调辨别"
    ),
    WORD_MATCH(
        title = "看图选拼音",
        subtitle = "看可爱词语图画，选出正确音节",
        badge = "认读进阶"
    ),
    MNEMONIC_GUESS(
        title = "口诀猜猜看",
        subtitle = "读趣味口诀，分辨形近拼音",
        badge = "口诀记忆"
    ),
    BLEND_MATCH(
        title = "拼读搭积木",
        subtitle = "看图补全缺少的声母或韵母",
        badge = "拼读组合"
    ),
    ODD_ONE_OUT(
        title = "火眼金睛找不同",
        subtitle = "找出不属于同一家族的拼音",
        badge = "分类达人"
    )
}

@Immutable
data class QuizQuestion(
    val mode: QuizMode,
    val promptText: String,
    val spokenText: String,
    val toneForChime: PinyinTone?,
    val emojiHint: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val targetPinyinId: String = "",
    val targetPinyinSymbol: String = ""
)

@Immutable
data class SessionMistake(
    val pinyinId: String,
    val pinyinSymbol: String,
    val modeTitle: String,
    val selectedOption: String,
    val correctOption: String,
    val explanation: String
)
