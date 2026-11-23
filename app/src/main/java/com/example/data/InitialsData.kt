package com.example.data

import com.example.model.PinyinCategory
import com.example.model.PinyinItem
import com.example.model.PinyinTone
import com.example.model.ToneExample

internal object InitialsData {
    private fun item(
        symbol: String,
        subGroup: String,
        mnemonic: String,
        tip: String,
        spokenSyllable: String,
        emoji: String,
        sampleWord: String,
        samplePinyin: String,
        t1: Triple<String, String, String>,
        t2: Triple<String, String, String>,
        t3: Triple<String, String, String>,
        t4: Triple<String, String, String>,
        baseFinal: String = "a"
    ): PinyinItem {
        val toneSyllables = PinyinBlender.applyToneToSyllable(symbol, baseFinal)
        return PinyinItem(
            id = "init_$symbol",
            symbol = symbol,
            category = PinyinCategory.INITIALS,
            subGroup = subGroup,
            mnemonic = mnemonic,
            pronunciationTip = tip,
            spokenSyllable = spokenSyllable,
            emoji = emoji,
            sampleWord = sampleWord,
            samplePinyin = samplePinyin,
            toneExamples = listOf(
                ToneExample(PinyinTone.FIRST, toneSyllables[0], t1.first, t1.second, t1.third),
                ToneExample(PinyinTone.SECOND, toneSyllables[1], t2.first, t2.second, t2.third),
                ToneExample(PinyinTone.THIRD, toneSyllables[2], t3.first, t3.second, t3.third),
                ToneExample(PinyinTone.FOURTH, toneSyllables[3], t4.first, t4.second, t4.third)
            )
        )
    }

    val all: List<PinyinItem> = listOf(
        item("b", "双唇音", "右下半圆 b b b，拉开天线听广播", "双唇紧闭后突然放开，气流不强，发音轻短。", "玻", "📻", "广播", "guǎng bō",
            Triple("八", "八个", "8️⃣"), Triple("拔", "拔萝卜", "🥕"), Triple("把", "把手", "🚪"), Triple("爸", "爸爸", "👨")),
        item("p", "双唇音", "右上半圆 p p p，气喘吁吁爬山坡", "双唇紧闭后突然放开，送出一股较强的气流。", "坡", "⛰️", "山坡", "shān pō",
            Triple("趴", "趴下", "🐾"), Triple("爬", "爬山", "🧗"), Triple("啪", "啪啪响", "👏"), Triple("怕", "不怕", "💪")),
        item("m", "双唇音", "两个门洞 m m m，蒙上眼睛摸一摸", "双唇闭拢，声音从鼻子里轻轻出来。", "摸", "🙈", "摸一摸", "mō yi mō",
            Triple("妈", "妈妈", "👩"), Triple("麻", "芝麻", "🌱"), Triple("马", "小马", "🐴"), Triple("骂", "不骂人", "💬")),
        item("f", "唇齿音", "一根拐杖 f f f，爷爷微笑看大佛", "上牙齿轻轻碰下嘴唇，让气流从缝里吹出。", "佛", "🪄", "大佛", "dà fó",
            Triple("发", "出发", "🚀"), Triple("罚", "小惩罚", "📝"), Triple("法", "办法", "💡"), Triple("发", "头发", "💇")),
        item("d", "舌尖中音", "左下半圆 d d d，小马奔跑得得得", "舌尖顶住上牙龈，突然放开，不送强气。", "得", "🐎", "小马得得", "dé dé",
            Triple("搭", "搭积木", "🧱"), Triple("答", "回答", "🙋"), Triple("打", "打鼓", "🥁"), Triple("大", "大象", "🐘")),
        item("t", "舌尖中音", "一把伞柄 t t t，雨天撑伞去郊游", "舌尖顶住上牙龈再弹开，吐出一股明显的气流。", "特", "☂️", "雨伞", "yǔ sǎn",
            Triple("他", "他们", "👦"), Triple("塔", "小塔", "🗼"), Triple("踏", "踏步", "👣"), Triple("太", "太阳", "☀️")),
        item("n", "舌尖中音", "一个门洞 n n n，小小哪吒真聪明", "舌尖顶住上牙龈，声音从鼻腔里响亮出来。", "讷", "🚪", "小门", "xiǎo mén",
            Triple("那", "哪吒", "🔥"), Triple("拿", "拿苹果", "🍎"), Triple("哪", "哪里", "🧭"), Triple("那", "那里", "📍")),
        item("l", "舌尖中音", "一根小棍 l l l，快乐敲响小铜锣", "舌尖顶住上牙龈，气流从舌头两边流出来。", "勒", "🥢", "快乐", "kuài lè",
            Triple("拉", "拉手", "🤝"), Triple("辣", "一点辣", "🌶️"), Triple("啦", "好啦", "🎉"), Triple("蜡", "蜡笔", "🖍️")),
        item("g", "舌根音", "9字带钩 g g g，和平白鸽飞蓝天", "舌根抬起抵住软腭，放开后轻短发音。", "哥", "🕊️", "鸽子", "gē zi",
            Triple("哥", "哥哥", "🧑"), Triple("格", "格子", "🏁"), Triple("葛", "小花", "🌼"), Triple("个", "一个", "1️⃣"), baseFinal = "e"),
        item("k", "舌根音", "一挺机枪 k k k，池塘游来小蝌蚪", "舌根抵住软腭后送出较强的气流。", "科", "🐸", "蝌蚪", "kē dǒu",
            Triple("科", "科学", "🔬"), Triple("咳", "咳嗽", "😷"), Triple("可", "可爱", "🥰"), Triple("课", "上课", "📖"), baseFinal = "e"),
        item("h", "舌根音", "一把椅子 h h h，坐在椅上喝口水", "舌根靠近软腭，让气流轻轻摩擦出来。", "喝", "🪑", "喝水", "hē shuǐ",
            Triple("喝", "喝茶", "🍵"), Triple("河", "小河", "🏞️"), Triple("和", "和平", "🕊️"), Triple("贺", "祝贺", "🎊"), baseFinal = "e"),
        item("j", "舌面音", "竖弯加点 j j j，草地来了小母鸡", "舌面前部贴近硬腭，轻短不送气。", "基", "🐔", "母鸡", "mǔ jī",
            Triple("鸡", "小鸡", "🐤"), Triple("吉", "吉祥", "🏮"), Triple("几", "几个", "🔢"), Triple("记", "记住", "🧠"), baseFinal = "i"),
        item("q", "舌面音", "左上半圆 q q q，彩色气球飘上天", "舌面前部贴近硬腭，送出一股清晰的气流。", "欺", "🎈", "气球", "qì qiú",
            Triple("七", "七只", "7️⃣"), Triple("骑", "骑车", "🚲"), Triple("起", "起床", "⏰"), Triple("气", "气球", "🎈"), baseFinal = "i"),
        item("x", "舌面音", "一个大叉 x x x，切开红瓤大西瓜", "舌面靠近硬腭留出细缝，轻轻呼气。", "希", "🍉", "西瓜", "xī guā",
            Triple("西", "西瓜", "🍉"), Triple("习", "学习", "✏️"), Triple("喜", "喜欢", "❤️"), Triple("戏", "游戏", "🎮"), baseFinal = "i"),
        item("zh", "翘舌音", "z 加椅子 zh zh zh，树枝上面织毛衣", "舌尖翘起抵住硬腭前部，发音清晰不送强气。", "知", "🧶", "织毛衣", "zhī máo yī",
            Triple("知", "知识", "📚"), Triple("直", "笔直", "📏"), Triple("纸", "折纸", "📄"), Triple("志", "志向", "🌟"), baseFinal = "i"),
        item("ch", "翘舌音", "c 加椅子 ch ch ch，大口吃着甜果子", "舌尖翘起抵住硬腭前部，送出一股较强的气流。", "吃", "🍊", "吃水果", "chī shuǐ guǒ",
            Triple("吃", "吃饭", "🍚"), Triple("池", "池塘", "🪷"), Triple("尺", "尺子", "📐"), Triple("翅", "翅膀", "🦋"), baseFinal = "i"),
        item("sh", "翘舌音", "s 加椅子 sh sh sh，草原来了小狮子", "舌尖翘起靠近硬腭前部，气流从窄缝摩擦而出。", "诗", "🦁", "狮子", "shī zi",
            Triple("狮", "狮子", "🦁"), Triple("十", "十朵花", "🔟"), Triple("石", "石头", "🪨"), Triple("是", "是的", "✅"), baseFinal = "i"),
        item("r", "翘舌音", "小苗发芽 r r r，红日东升照大地", "舌尖翘起靠近硬腭，声带微微振动。", "日", "☀️", "太阳", "rì chū",
            Triple("热", "热茶", "☕"), Triple("人", "好人", "😊"), Triple("日", "日出", "🌅"), Triple("肉", "烤肉", "🍖"), baseFinal = "i"),
        item("z", "平舌音", "像个2字 z z z，认认真真写字儿", "舌尖平伸抵住上齿背，不要翘舌哦。", "资", "✍️", "写字", "xiě zì",
            Triple("滋", "滋味", "🍯"), Triple("紫", "紫色", "🍇"), Triple("子", "松子", "🌰"), Triple("字", "汉字", "🀄"), baseFinal = "i"),
        item("c", "平舌音", "半个圆圈 c c c，一只小小刺猬球", "舌尖平伸抵住上齿背，送出一股较强的气流。", "雌", "🦔", "刺猬", "cì wei",
            Triple("擦", "擦桌子", "🧽"), Triple("才", "天才", "✨"), Triple("彩", "彩虹", "🌈"), Triple("菜", "青菜", "🥬"), baseFinal = "i"),
        item("s", "平舌音", "半个8字 s s s，春蚕吐丝亮晶晶", "舌尖平伸靠近上齿背，让气流从缝隙平缓呼出。", "思", "🐛", "吐丝", "tǔ sī",
            Triple("丝", "丝带", "🎀"), Triple("思", "思考", "💭"), Triple("伞", "小伞", "☂️"), Triple("四", "四季", "🌸"), baseFinal = "i"),
        item("y", "声母", "像个树杈 y y y，一件漂亮的衣服", "发音轻短，和单韵母 i 的口型很像。", "衣", "👕", "衣服", "yī fu",
            Triple("衣", "衣服", "👕"), Triple("姨", "阿姨", "👩"), Triple("椅", "椅子", "🪑"), Triple("意", "意思", "💡"), baseFinal = "i"),
        item("w", "声母", "屋顶连连 w w w，小小乌鸦爱回家", "双唇拢圆向前突出，发音轻短。", "乌", "🏠", "房屋", "fáng wū",
            Triple("屋", "小屋", "🏡"), Triple("无", "无云", "🌤️"), Triple("五", "五个", "5️⃣"), Triple("物", "礼物", "🎁"), baseFinal = "u")
    )
}
