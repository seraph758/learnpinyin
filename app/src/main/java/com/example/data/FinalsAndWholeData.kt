package com.example.data

import com.example.model.PinyinCategory
import com.example.model.PinyinItem
import com.example.model.PinyinTone
import com.example.model.ToneExample

internal object FinalsAndWholeData {

    private fun finalItem(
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
        t4: Triple<String, String, String>
    ): PinyinItem {
        val tones = PinyinBlender.applyToneToSyllable("", symbol)
        return PinyinItem(
            id = "fin_$symbol",
            symbol = symbol,
            category = PinyinCategory.FINALS,
            subGroup = subGroup,
            mnemonic = mnemonic,
            pronunciationTip = tip,
            spokenSyllable = spokenSyllable,
            emoji = emoji,
            sampleWord = sampleWord,
            samplePinyin = samplePinyin,
            toneExamples = listOf(
                ToneExample(PinyinTone.FIRST, tones[0], t1.first, t1.second, t1.third),
                ToneExample(PinyinTone.SECOND, tones[1], t2.first, t2.second, t2.third),
                ToneExample(PinyinTone.THIRD, tones[2], t3.first, t3.second, t3.third),
                ToneExample(PinyinTone.FOURTH, tones[3], t4.first, t4.second, t4.third)
            )
        )
    }

    private fun wholeItem(
        symbol: String,
        mnemonic: String,
        tip: String,
        spokenSyllable: String,
        emoji: String,
        sampleWord: String,
        samplePinyin: String,
        t1: Triple<String, String, String>,
        t2: Triple<String, String, String>,
        t3: Triple<String, String, String>,
        t4: Triple<String, String, String>
    ): PinyinItem {
        val tones = PinyinBlender.applyToneToWhole(symbol)
        return PinyinItem(
            id = "whole_$symbol",
            symbol = symbol,
            category = PinyinCategory.WHOLE_SYLLABLES,
            subGroup = "整体认读音节",
            mnemonic = mnemonic,
            pronunciationTip = tip,
            spokenSyllable = spokenSyllable,
            emoji = emoji,
            sampleWord = sampleWord,
            samplePinyin = samplePinyin,
            toneExamples = listOf(
                ToneExample(PinyinTone.FIRST, tones[0], t1.first, t1.second, t1.third),
                ToneExample(PinyinTone.SECOND, tones[1], t2.first, t2.second, t2.third),
                ToneExample(PinyinTone.THIRD, tones[2], t3.first, t3.second, t3.third),
                ToneExample(PinyinTone.FOURTH, tones[3], t4.first, t4.second, t4.third)
            )
        )
    }

    val finals: List<PinyinItem> = listOf(
        // 6 单韵母
        finalItem("a", "单韵母", "张大嘴巴 a a a，医生检查小嗓子", "嘴巴张到最大，舌头自然放平，声音响亮。", "啊", "😮", "啊一声", "ā",
            Triple("啊", "啊真棒", "😄"), Triple("啊", "啊什么", "❓"), Triple("啊", "啊原来", "💡"), Triple("啊", "啊好美", "🌈")),
        finalItem("o", "单韵母", "圆圆嘴巴 o o o，公鸡喔喔叫起床", "嘴唇拢成圆圆的小圈，舌头稍微向后缩。", "喔", "🐓", "公鸡喔喔", "wō wō",
            Triple("喔", "喔喔叫", "🐓"), Triple("哦", "哦是吗", "🤔"), Triple("噢", "噢知道", "👌"), Triple("哦", "哦太好了", "🎉")),
        finalItem("e", "单韵母", "扁扁嘴巴 e e e，白鹅照镜水中游", "嘴巴半开向两边咧开，像微笑的形状。", "鹅", "🦢", "大白鹅", "dà bái é",
            Triple("阿", "阿胶", "🍯"), Triple("鹅", "大白鹅", "🦢"), Triple("恶", "恶心", "😖"), Triple("饿", "肚子饿", "🍙")),
        finalItem("i", "单韵母", "牙齿对齐 i i i，小小蚂蚁排整齐", "嘴角向两边拉平，上下牙齿轻轻对齐。", "衣", "🐜", "小蚂蚁", "xiǎo mǎ yǐ",
            Triple("衣", "新衣服", "👕"), Triple("移", "移动", "📦"), Triple("椅", "小椅子", "🪑"), Triple("亿", "一亿", "🌟")),
        finalItem("u", "单韵母", "突出小嘴 u u u，小火车头鸣鸣叫", "双唇向前突出，收成小小的圆孔。", "乌", "🚂", "小火车", "huǒ chē",
            Triple("乌", "乌云", "☁️"), Triple("无", "无忧", "😊"), Triple("五", "五个", "5️⃣"), Triple("雾", "晨雾", "🌫️")),
        finalItem("ü", "单韵母", "像个吹笛 ü ü ü，小鱼吐泡乐呵呵", "嘴唇收拢像吹笛子，舌尖抵住下齿背。", "迂", "🐟", "小金鱼", "xiǎo jīn yú",
            Triple("迂", "迂回", "🌀"), Triple("鱼", "小金鱼", "🐠"), Triple("雨", "小雨点", "🌧️"), Triple("玉", "玉米", "🌽")),

        // 9 复韵母
        finalItem("ai", "复韵母", "挨在一起 ai ai ai，大家互相多关爱", "先张口读 a，然后快速滑向 i，前重后轻。", "哀", "🤝", "爱护", "ài hù",
            Triple("哀", "悲哀", "🎭"), Triple("挨", "挨着坐", "🪑"), Triple("矮", "高矮", "📏"), Triple("爱", "爱心", "❤️")),
        finalItem("ei", "复韵母", "用力劈柴 ei ei ei，小小茶杯装满水", "先读 e 再滑向 i，声音连贯流畅。", "欸", "🥤", "茶杯", "chá bēi",
            Triple("飞", "飞翔", "🕊️"), Triple("肥", "肥皂", "🧼"), Triple("美", "美丽", "🌸"), Triple("妹", "妹妹", "👧")),
        finalItem("ui", "复韵母", "围上围巾 ui ui ui，冬天暖和不怕风", "先读 u 再快速滑向 ei，嘴型由圆变扁。", "威", "🧣", "围巾", "wéi jīn",
            Triple("灰", "小灰兔", "🐰"), Triple("回", "回家", "🏡"), Triple("水", "喝水", "💧"), Triple("睡", "睡觉", "😴")),
        finalItem("ao", "复韵母", "穿好棉袄 ao ao ao，海鸥海上飞得高", "先大口读 a，再把嘴收圆滑向 o。", "熬", "🧥", "棉袄", "mián ǎo",
            Triple("猫", "小花猫", "🐱"), Triple("毛", "羽毛", "🪶"), Triple("宝", "宝贝", "💎"), Triple("抱", "抱抱", "🤗")),
        finalItem("ou", "复韵母", "海鸥展翅 ou ou ou，香甜莲藕池塘游", "先读圆唇 o，再向 u 轻轻收拢。", "欧", "🌊", "海鸥", "hǎi ōu",
            Triple("欧", "海鸥", "🕊️"), Triple("猴", "小猴子", "🐒"), Triple("口", "口算", "🗣️"), Triple("豆", "小豆子", "🫛")),
        finalItem("iu", "复韵母", "水上游泳 iu iu iu，小小皮球拍着走", "先读 i 再滑向 ou，声调标在 u 上面哦。", "优", "⚽", "皮球", "pí qiú",
            Triple("优", "优秀", "🏆"), Triple("牛", "小奶牛", "🐮"), Triple("九", "九颗星", "9️⃣"), Triple("六", "六朵花", "6️⃣")),
        finalItem("ie", "复韵母", "一棵椰树 ie ie ie，秋天落叶飘满地", "先读 i 再张口滑向 ê，轻快干脆。", "耶", "🌴", "椰子树", "yē zi shù",
            Triple("椰", "椰子", "🥥"), Triple("爷", "爷爷", "👴"), Triple("姐", "姐姐", "👧"), Triple("叶", "树叶", "🍃")),
        finalItem("üe", "复韵母", "月亮弯弯 üe üe üe，喜鹊枝头唱欢歌", "先撮圆嘴读 ü，再向 ê 滑动。", "约", "🌙", "月亮", "yuè liang",
            Triple("约", "约定", "🤙"), Triple("学", "学习", "🎒"), Triple("雪", "雪花", "❄️"), Triple("月", "月亮", "🌙")),
        finalItem("er", "复韵母", "一只耳朵 er er er，特殊韵母不找声母", "发 e 的同时舌尖轻轻向上卷起，它不和声母相拼。", "儿", "👂", "耳朵", "ěr duo",
            Triple("儿", "儿童", "🧒"), Triple("而", "而且", "✨"), Triple("耳", "耳朵", "👂"), Triple("二", "二月", "2️⃣")),

        // 5 前鼻韵母
        finalItem("an", "前鼻韵母", "天安门前 an an an，爬山比赛真好玩", "先读 a，然后舌尖抵住上牙龈发前鼻音。", "安", "🏮", "天安门", "tiān ān mén",
            Triple("安", "平安", "🕊️"), Triple("蓝", "蓝天", "🌤️"), Triple("伞", "小花伞", "☂️"), Triple("饭", "米饭", "🍚")),
        finalItem("en", "前鼻韵母", "轻轻摁门铃 en en en，大树扎稳深树根", "先读 e，再把舌尖轻轻抬到上牙龈。", "恩", "🔔", "门铃", "mén líng",
            Triple("恩", "感恩", "🙏"), Triple("门", "大门", "🚪"), Triple("粉", "粉色", "🩷"), Triple("问", "提问", "❓")),
        finalItem("in", "前鼻韵母", "树木成荫 in in in，钢琴弹出好声音", "先读 i，再接前鼻音 n。", "因", "🎹", "声音", "shēng yīn",
            Triple("音", "音乐", "🎵"), Triple("银", "银河", "🌌"), Triple("饮", "饮料", "🧃"), Triple("印", "脚印", "🐾")),
        finalItem("un", "前鼻韵母", "一只蚊子 un un un，太阳温暖照新春", "先读 u，过渡到微小的 e 再抵上牙龈。", "温", "🌸", "春天", "chūn tiān",
            Triple("温", "温暖", "☀️"), Triple("云", "白云", "☁️"), Triple("滚", "打滚", "🐱"), Triple("问", "学问", "📖")),
        finalItem("ün", "前鼻韵母", "朵朵白云 ün ün ün，小鸟天空自由巡", "先发 ü，舌尖抵住上牙龈收尾。", "晕", "☁️", "白云", "bái yún",
            Triple("晕", "红晕", "☺️"), Triple("云", "云朵", "☁️"), Triple("允", "允许", "👍"), Triple("运", "运动", "⚽")),

        // 4 后鼻韵母
        finalItem("ang", "后鼻韵母", "山羊吃草 ang ang ang，小床香甜好梦长", "先大口读 a，舌根后缩让声音从鼻腔响起。", "昂", "🐑", "小山羊", "xiǎo shān yáng",
            Triple("汤", "喝汤", "🥣"), Triple("羊", "小羊", "🐑"), Triple("糖", "棒棒糖", "🍭"), Triple("棒", "真棒", "👍")),
        finalItem("eng", "后鼻韵母", "台灯明亮 eng eng eng，小小蜜蜂采花忙", "先读 e，舌根向后抬起发出后鼻音。", "鞥", "🐝", "蜜蜂", "mì fēng",
            Triple("风", "春风", "🍃"), Triple("朋", "朋友", "🧑‍🤝‍🧑"), Triple("冷", "冬天冷", "🧣"), Triple("梦", "美梦", "🌠")),
        finalItem("ing", "后鼻韵母", "雄鹰展翅 ing ing ing，满天星星亮晶晶", "先读 i，然后舌根后缩发后鼻音。", "英", "⭐", "星星", "xīng xing",
            Triple("星", "小星星", "⭐"), Triple("瓶", "花瓶", "🏺"), Triple("影", "影子", "👤"), Triple("听", "听故事", "🎧")),
        finalItem("ong", "后鼻韵母", "闹钟滴答 ong ong ong，彩虹弯弯挂天空", "先圆唇读 o，舌根抬起发出洪亮后鼻音。", "轰", "🌈", "彩虹", "cǎi hóng",
            Triple("冬", "冬天", "⛄"), Triple("红", "红花", "🌺"), Triple("恐", "小恐龙", "🦕"), Triple("梦", "好梦", "🌙"))
    )

    val wholeSyllables: List<PinyinItem> = listOf(
        wholeItem("zhi", "zh 加小 i 成一队，直接读出不用拼", "舌尖翘起直接读“知”，不拆开拼读。", "知", "🕷️", "织网", "zhī wǎng",
            Triple("知", "知识", "📘"), Triple("值", "值日", "🧹"), Triple("纸", "画纸", "🎨"), Triple("制", "制作", "✂️")),
        wholeItem("chi", "ch 加小 i 成一队，大口吃饭笑嘻嘻", "舌尖翘起送气直接读“吃”。", "吃", "🍉", "吃瓜", "chī guā",
            Triple("吃", "吃果", "🍓"), Triple("池", "泳池", "🏊"), Triple("尺", "直尺", "📏"), Triple("赤", "赤道", "🌍")),
        wholeItem("shi", "sh 加小 i 成一队，草原威风小狮子", "舌尖翘起直接读“狮”。", "狮", "🦁", "狮子", "shī zi",
            Triple("狮", "狮子", "🦁"), Triple("十", "十只", "🔟"), Triple("石", "宝石", "💎"), Triple("事", "故事", "📖")),
        wholeItem("ri", "r 加小 i 成一队，太阳升起照四方", "舌尖翘起轻振直接读“日”。", "日", "☀️", "日出", "rì chū",
            Triple("日", "日光", "☀️"), Triple("日", "日子", "📅"), Triple("日", "明日", "🌅"), Triple("日", "节日", "🎉")),
        wholeItem("zi", "z 加小 i 成一队，端端正正写大字", "舌尖平伸直接读“资”，不翘舌。", "资", "✏️", "写字", "xiě zì",
            Triple("资", "资料", "📂"), Triple("紫", "紫葡萄", "🍇"), Triple("子", "杯子", "🥛"), Triple("字", "写字", "✍️")),
        wholeItem("ci", "c 加小 i 成一队，小刺猬背满果子", "舌尖平伸送气直接读“雌”。", "雌", "🦔", "刺猬", "cì wei",
            Triple("次", "次数", "🔢"), Triple("词", "词语", "💬"), Triple("此", "彼此", "🤝"), Triple("刺", "刺猬", "🦔")),
        wholeItem("si", "s 加小 i 成一队，吐出长长白蚕丝", "舌尖平伸直接读“思”。", "思", "🎀", "丝带", "sī dài",
            Triple("丝", "丝瓜", "🥒"), Triple("思", "思考", "💡"), Triple("死", "死记", "📝"), Triple("四", "四季", "🍃")),
        wholeItem("yi", "大 y 带小 i，穿上漂亮新衣服", "直接读“衣”，口型扁平。", "衣", "👕", "衣服", "yī fu",
            Triple("衣", "花衣", "👗"), Triple("移", "移开", "👐"), Triple("椅", "摇椅", "🪑"), Triple("艺", "艺术", "🎨")),
        wholeItem("wu", "大 w 带小 u，小乌龟爬进小屋", "直接读“乌”，双唇拢圆。", "乌", "🐢", "乌龟", "wū guī",
            Triple("乌", "乌鸦", "🐦‍⬛"), Triple("无", "无比", "✨"), Triple("五", "五角星", "⭐"), Triple("物", "动物", "🐾")),
        wholeItem("yu", "大 y 牵小 ü，小鱼快乐吐泡泡", "y 后面去掉两点，读音仍是“迂”。", "迂", "🐟", "小鱼", "xiǎo yú",
            Triple("迂", "迂曲", "➰"), Triple("鱼", "小鱼", "🐟"), Triple("雨", "下雨", "🌧️"), Triple("玉", "玉米", "🌽")),
        wholeItem("ye", "大 y 加 ie，月光洒在椰树叶", "直接读“耶”，声调标在 e 上。", "耶", "🌴", "树叶", "shù yè",
            Triple("耶", "耶真棒", "✌️"), Triple("爷", "老爷爷", "👴"), Triple("野", "野花", "🌼"), Triple("夜", "夜晚", "🌃")),
        wholeItem("yue", "大 y 带 üe，天边升起弯月亮", "y 后 ü 去掉两点，直接读“约”。", "约", "🌙", "月亮", "yuè liang",
            Triple("约", "约会", "🗓️"), Triple("跃", "跳跃", "🐇"), Triple("月", "月亮", "🌙"), Triple("乐", "音乐", "🎵")),
        wholeItem("yuan", "大 y 带 üan，小小皮球圆又圆", "整体直接读“冤”，声调标在 a 上。", "冤", "⚽", "圆圆的", "yuán yuán",
            Triple("冤", "冤枉", "😅"), Triple("圆", "圆形", "⭕"), Triple("远", "远方", "🏔️"), Triple("愿", "心愿", "🌟")),
        wholeItem("yin", "大 y 带 in，唱出动听好声音", "整体直接读“因”，前鼻音收尾。", "因", "🎶", "音乐", "yīn yuè",
            Triple("音", "拼音", "🔊"), Triple("银", "银色", "🥈"), Triple("饮", "饮水", "🥤"), Triple("印", "打印", "🖨️")),
        wholeItem("yun", "大 y 带 ün，蓝天飘过小白云", "y 后 ü 去掉两点，整体直接读“晕”。", "晕", "☁️", "白云", "bái yún",
            Triple("晕", "光晕", "🔆"), Triple("云", "云彩", "☁️"), Triple("允", "允许", "✅"), Triple("运", "好运", "🍀")),
        wholeItem("ying", "大 y 带 ing，老鹰飞过樱花林", "整体直接读“英”，后鼻音收尾。", "英", "🦅", "老鹰", "lǎo yīng",
            Triple("鹰", "老鹰", "🦅"), Triple("迎", "欢迎", "🙌"), Triple("影", "电影", "🎬"), Triple("硬", "坚硬", "🪨"))
    )
}
