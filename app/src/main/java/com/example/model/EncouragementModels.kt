package com.example.model

import androidx.compose.runtime.Immutable

@Immutable
data class EncouragementNote(
    val id: String,
    val badge: String,
    val title: String,
    val message: String,
    val voiceLine: String
)

object EncouragementCatalog {
    val notes: List<EncouragementNote> = listOf(
        EncouragementNote(
            id = "enc_grow_together",
            badge = "陪伴小语",
            title = "小雪一直陪着嘉阳哦",
            message = "嘉阳别着急，慢慢听、轻轻读，小雪会一直在旁边给你加油打气！",
            voiceLine = "喵呜！孙嘉阳小朋友加油，小雪会一直陪着你一起学习、一起长大！"
        ),
        EncouragementNote(
            id = "enc_aim_high",
            badge = "向上力量",
            title = "每天进步一点点，力争上游！",
            message = "今天多认识一个声母，明天多拼会两个音节，坚持下去就能越来越厉害！",
            voiceLine = "每天进步一点点，嘉阳一定能在学习中力争上游，越来越棒！"
        ),
        EncouragementNote(
            id = "enc_brave_voice",
            badge = "大胆开口",
            title = "张大嘴巴，读出自信的声音",
            message = "韵母就像唱歌一样响亮，嘉阳大声读出来的时候最好听啦！",
            voiceLine = "嘉阳大声读一读，你的声音真好听，小雪为你鼓掌！"
        ),
        EncouragementNote(
            id = "enc_patient_tracing",
            badge = "工整小手",
            title = "一笔一画认真描，写字更漂亮",
            message = "就算一开始描偏了也没关系，多练一次小手就会更稳更灵巧哦！",
            voiceLine = "一笔一画慢慢描，嘉阳的小手写字越来越工整啦！"
        ),
        EncouragementNote(
            id = "enc_tone_hills",
            badge = "声调魔法",
            title = "小汽车爬坡，四声调难不倒你",
            message = "一声平、二声扬、三声拐弯、四声降，多听几遍耳朵就变成小雷达啦！",
            voiceLine = "小耳朵仔细听，四声调小山坡完全难不倒聪明的嘉阳！"
        ),
        EncouragementNote(
            id = "enc_curiosity",
            badge = "小小探索家",
            title = "好奇心是最棒的小魔法",
            message = "点开每一张拼音卡、试一试小火车拼读，你会发现汉字世界真奇妙！",
            voiceLine = "保持好奇心去探索吧，嘉阳会发现拼音王国里藏着好多有趣的秘密！"
        ),
        EncouragementNote(
            id = "enc_mistake_ok",
            badge = "勇敢尝试",
            title = "答错了没关系，再听一遍就好",
            message = "每一次改正错误都在帮大脑升级，小雪最喜欢勇敢再试一次的嘉阳！",
            voiceLine = "没关系没关系，再听一遍试一试，勇敢的嘉阳最棒啦！"
        ),
        EncouragementNote(
            id = "enc_medal_dream",
            badge = "勋章梦想",
            title = "向着拼音小达人勋章冲刺！",
            message = "每一次认真闯关，都在点亮属于嘉阳自己的荣誉勋章和神秘拼图哦！",
            voiceLine = "继续加油闯关吧，闪闪发光的拼音小达人勋章正在向嘉阳招手呢！"
        )
    )

    val tracingPraises: List<String> = listOf(
        "太棒了 +1★ · 嘉阳写得真工整！",
        "小手真稳 +1★ · 小雪为你鼓掌！",
        "漂亮一笔 +1★ · 继续保持好习惯！",
        "太认真啦 +1★ · 又进步了一大步！"
    )

    fun noteForDay(dayOfYear: Int): EncouragementNote {
        val idx = ((dayOfYear % notes.size) + notes.size) % notes.size
        return notes[idx]
    }

    fun noteAt(index: Int): EncouragementNote {
        val idx = ((index % notes.size) + notes.size) % notes.size
        return notes[idx]
    }

    fun tracingPraiseFor(count: Int): String {
        val idx = ((count % tracingPraises.size) + tracingPraises.size) % tracingPraises.size
        return tracingPraises[idx]
    }
}
