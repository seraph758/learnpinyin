package com.example.model

import androidx.compose.runtime.Immutable

@Immutable
data class StrokePoint(
    val x: Float,
    val y: Float
)

@Immutable
data class HanziStrokeGuide(
    val name: String,
    val tip: String,
    val points: List<StrokePoint>
)

@Immutable
data class BasicStrokeItem(
    val id: String,
    val glyph: String,
    val name: String,
    val directionTip: String,
    val mnemonic: String,
    val exampleChars: List<String>,
    val guide: HanziStrokeGuide
)

@Immutable
data class RadicalItem(
    val id: String,
    val symbol: String,
    val name: String,
    val pinyin: String,
    val meaning: String,
    val positionTip: String,
    val emoji: String,
    val story: String,
    val sampleChars: List<String>,
    val sampleWords: List<String>
)

enum class HanziUnit(
    val title: String,
    val subtitle: String,
    val badge: String
) {
    UNIT_HEAVEN_EARTH(
        title = "第一单元 · 天地万物",
        subtitle = "一年级起步象形字与数字",
        badge = "象形起步"
    ),
    UNIT_BODY_SENSES(
        title = "第二单元 · 认识自己",
        subtitle = "身体部位与常用方位动作",
        badge = "身体方位"
    ),
    UNIT_NATURE_SEASONS(
        title = "第三单元 · 自然四季",
        subtitle = "花鸟鱼虫与春夏秋冬",
        badge = "自然万物"
    ),
    UNIT_FAMILY_LIFE(
        title = "第四单元 · 合体好朋友",
        subtitle = "学会偏旁组合认更多好字",
        badge = "偏旁合体"
    )
}

@Immutable
data class HanziItem(
    val id: String,
    val character: String,
    val pinyin: String,
    val tone: PinyinTone,
    val unit: HanziUnit,
    val radicalSymbol: String,
    val radicalName: String,
    val structure: String,
    val strokeCount: Int,
    val emoji: String,
    val meaningTip: String,
    val words: List<String>,
    val sampleSentence: String,
    val voiceCoachScript: String,
    val strokes: List<HanziStrokeGuide>
)

@Immutable
data class RadicalCombineRecipe(
    val id: String,
    val leftPart: String,
    val leftName: String,
    val rightPart: String,
    val rightHint: String,
    val resultChar: String,
    val resultPinyin: String,
    val tone: PinyinTone,
    val resultWord: String,
    val emoji: String,
    val funExplanation: String
)

enum class VoiceCoachMode(
    val title: String,
    val badge: String,
    val description: String
) {
    SLOW_DEMO(
        title = "慢速口令领读",
        badge = "稳稳打底",
        description = "小雪放慢语速，拆解字音、声调和组词"
    ),
    RHYTHM_FOLLOW(
        title = "三步跟读打卡",
        badge = "开口大声读",
        description = "听一遍示范，跟着节奏拍大声跟读"
    ),
    DICTATION_QUIZ(
        title = "小小听写考官",
        badge = "语音小考场",
        description = "小雪报音和口诀提示，嘉阳动脑记一记"
    )
}

enum class HanziGardenTab(val label: String) {
    BASICS("笔画部首"),
    CHARACTERS("小学识字"),
    FUN_GAMES("趣味练习")
}

enum class HanziGameType(
    val title: String,
    val subtitle: String,
    val badge: String
) {
    RADICAL_BUILDER(
        title = "偏旁合合乐",
        subtitle = "把偏旁和熟字拼在一起，变出新汉字！",
        badge = "拼字工坊"
    ),
    BUBBLE_CATCH(
        title = "听音抓汉字",
        subtitle = "听小雪语音教练读字，抓出正确泡泡",
        badge = "听力反应"
    ),
    STROKE_ORDER_PUZZLE(
        title = "笔顺排排坐",
        subtitle = "按正确笔顺依次点击笔画，点亮米字格",
        badge = "笔顺挑战"
    ),
    VOICE_DICTATION_PAD(
        title = "语音听写画板",
        subtitle = "听小雪报字写一写，再揭晓标准笔顺对照",
        badge = "听写教练"
    )
}
