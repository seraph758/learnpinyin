package com.example.data

import com.example.model.HanziItem
import com.example.model.HanziStrokeGuide
import com.example.model.HanziUnit
import com.example.model.PinyinTone
import com.example.model.StrokePoint

object HanziCurriculumData {

    private fun s(name: String, tip: String, vararg coords: Float): HanziStrokeGuide {
        val pts = ArrayList<StrokePoint>(coords.size / 2)
        var i = 0
        while (i + 1 < coords.size) {
            pts.add(StrokePoint(coords[i], coords[i + 1]))
            i += 2
        }
        return HanziStrokeGuide(name = name, tip = tip, points = pts)
    }

    val allItems: List<HanziItem> = listOf(
        // ================= 第一单元 · 天地万物 =================
        HanziItem(
            id = "hz_yi",
            character = "一",
            pinyin = "yī",
            tone = PinyinTone.FIRST,
            unit = HanziUnit.UNIT_HEAVEN_EARTH,
            radicalSymbol = "一",
            radicalName = "一字部",
            structure = "独体字",
            strokeCount = 1,
            emoji = "1️⃣",
            meaningTip = "一条长长的横线，代表数字 1，也是天地合一的起点。",
            words = listOf("一个", "一天", "第一"),
            sampleSentence = "天上一朵白云飘呀飘。",
            voiceCoachScript = "yī，一声平，一个的一。一笔写成：横。",
            strokes = listOf(
                s("横", "从左到右平稳写出，稍微向右上扬一点点", 0.16f, 0.51f, 0.50f, 0.50f, 0.84f, 0.48f)
            )
        ),
        HanziItem(
            id = "hz_er",
            character = "二",
            pinyin = "èr",
            tone = PinyinTone.FOURTH,
            unit = HanziUnit.UNIT_HEAVEN_EARTH,
            radicalSymbol = "二",
            radicalName = "二字部",
            structure = "独体字",
            strokeCount = 2,
            emoji = "2️⃣",
            meaningTip = "上面一短横，下面一长横，代表数字 2。",
            words = listOf("二月", "第二", "二十"),
            sampleSentence = "二月春风吹绿了小草。",
            voiceCoachScript = "èr，四声降，二月的二。先上短横，再下长横。",
            strokes = listOf(
                s("横", "上面先写一根稍微短一点的横", 0.28f, 0.34f, 0.72f, 0.32f),
                s("横", "下面写一根更长更稳的横托住", 0.16f, 0.68f, 0.84f, 0.66f)
            )
        ),
        HanziItem(
            id = "hz_san",
            character = "三",
            pinyin = "sān",
            tone = PinyinTone.FIRST,
            unit = HanziUnit.UNIT_HEAVEN_EARTH,
            radicalSymbol = "一",
            radicalName = "一字部",
            structure = "独体字",
            strokeCount = 3,
            emoji = "3️⃣",
            meaningTip = "三根横线从上往下排排队，代表天、地、人，也是数字 3。",
            words = listOf("三个", "三月", "星期三"),
            sampleSentence = "公园里开出三朵小红花。",
            voiceCoachScript = "sān，一声平，三个的三。三根横，中横最短，下横最长。",
            strokes = listOf(
                s("横", "第一横写在上半格，中等长度", 0.24f, 0.26f, 0.76f, 0.24f),
                s("横", "第二横在中间，比第一横短一点", 0.30f, 0.50f, 0.70f, 0.49f),
                s("横", "第三横写在下方，最长最稳", 0.16f, 0.75f, 0.84f, 0.73f)
            )
        ),
        HanziItem(
            id = "hz_shi",
            character = "十",
            pinyin = "shí",
            tone = PinyinTone.SECOND,
            unit = HanziUnit.UNIT_HEAVEN_EARTH,
            radicalSymbol = "十",
            radicalName = "十字部",
            structure = "独体字",
            strokeCount = 2,
            emoji = "🔟",
            meaningTip = "一横一竖正正相交，记住口诀：先横后竖！",
            words = listOf("十个", "十月", "十分"),
            sampleSentence = "我们有十根灵巧的小手指。",
            voiceCoachScript = "shí，二声扬，十个的十。笔顺规则记住：先横后竖！",
            strokes = listOf(
                s("横", "先沿着横中线写出长横", 0.16f, 0.46f, 0.84f, 0.44f),
                s("竖", "再沿竖中线从上往下穿过横", 0.50f, 0.16f, 0.50f, 0.86f)
            )
        ),
        HanziItem(
            id = "hz_ren",
            character = "人",
            pinyin = "rén",
            tone = PinyinTone.SECOND,
            unit = HanziUnit.UNIT_HEAVEN_EARTH,
            radicalSymbol = "人",
            radicalName = "人字部",
            structure = "独体字",
            strokeCount = 2,
            emoji = "🧑",
            meaningTip = "像一个人迈开双腿稳稳站立，一撇一捺相互支撑。",
            words = listOf("大人", "好人", "天地人"),
            sampleSentence = "天地人，你我他，大家一起爱护家。",
            voiceCoachScript = "rén，二声扬，大人的人。先撇后捺，稳稳站立。",
            strokes = listOf(
                s("撇", "从正上方起笔，向左下方舒展撇出", 0.51f, 0.18f, 0.40f, 0.52f, 0.20f, 0.82f),
                s("捺", "从撇的腰间出发，向右下方滑出捺脚", 0.47f, 0.44f, 0.64f, 0.68f, 0.82f, 0.82f)
            )
        ),
        HanziItem(
            id = "hz_da",
            character = "大",
            pinyin = "dà",
            tone = PinyinTone.FOURTH,
            unit = HanziUnit.UNIT_HEAVEN_EARTH,
            radicalSymbol = "大",
            radicalName = "大字部",
            structure = "独体字",
            strokeCount = 3,
            emoji = "🐘",
            meaningTip = "像一个张开双臂的小朋友在说：我有这么大！",
            words = listOf("大人", "大山", "大家"),
            sampleSentence = "大象的耳朵大大的。",
            voiceCoachScript = "dà，四声降，大人的大。先横、再撇、最后捺。",
            strokes = listOf(
                s("横", "先写上面展开双臂的横", 0.20f, 0.38f, 0.80f, 0.36f),
                s("撇", "从正中穿过横，向左下角长长撇出", 0.50f, 0.16f, 0.44f, 0.56f, 0.20f, 0.84f),
                s("捺", "从中心交点往右下稳稳拉出捺脚", 0.50f, 0.44f, 0.68f, 0.70f, 0.84f, 0.84f)
            )
        ),
        HanziItem(
            id = "hz_tian",
            character = "天",
            pinyin = "tiān",
            tone = PinyinTone.FIRST,
            unit = HanziUnit.UNIT_HEAVEN_EARTH,
            radicalSymbol = "大",
            radicalName = "大字部",
            structure = "独体字",
            strokeCount = 4,
            emoji = "🌤️",
            meaningTip = "“大”字头顶再加上一横，就是高高在上的蓝天！",
            words = listOf("天空", "白天", "今天"),
            sampleSentence = "今天的天空蓝蓝的真好看。",
            voiceCoachScript = "tiān，一声平，天空的天。两横要分清，上短下长再写撇捺。",
            strokes = listOf(
                s("横", "第一笔先写上面较短的横", 0.26f, 0.24f, 0.74f, 0.23f),
                s("横", "第二笔写中间略长的横", 0.20f, 0.44f, 0.80f, 0.42f),
                s("撇", "从顶横中间直落再向左下撇出", 0.50f, 0.24f, 0.44f, 0.58f, 0.20f, 0.84f),
                s("捺", "从中心向右下角舒展写出捺脚", 0.50f, 0.48f, 0.68f, 0.72f, 0.84f, 0.84f)
            )
        ),
        HanziItem(
            id = "hz_ri",
            character = "日",
            pinyin = "rì",
            tone = PinyinTone.FOURTH,
            unit = HanziUnit.UNIT_HEAVEN_EARTH,
            radicalSymbol = "日",
            radicalName = "日字部",
            structure = "独体字",
            strokeCount = 4,
            emoji = "☀️",
            meaningTip = "古时候像圆圆的太阳中间有一道光芒，记住：先里头后封口！",
            words = listOf("日出", "日月", "生日"),
            sampleSentence = "早晨，一轮红日从东方升起。",
            voiceCoachScript = "rì，四声降，日出的日。先写竖和横折，写完里面一横再封口。",
            strokes = listOf(
                s("竖", "左边一竖直直写下来", 0.30f, 0.20f, 0.30f, 0.82f),
                s("横折", "顶上横着向右再折向下拉竖", 0.30f, 0.20f, 0.70f, 0.20f, 0.70f, 0.82f),
                s("横", "写里面中间的横（不碰右竖也没关系）", 0.30f, 0.50f, 0.70f, 0.50f),
                s("横", "最后写底下的横把口封起来", 0.30f, 0.80f, 0.70f, 0.80f)
            )
        ),
        HanziItem(
            id = "hz_yue",
            character = "月",
            pinyin = "yuè",
            tone = PinyinTone.FOURTH,
            unit = HanziUnit.UNIT_HEAVEN_EARTH,
            radicalSymbol = "月",
            radicalName = "月字部",
            structure = "独体字",
            strokeCount = 4,
            emoji = "🌙",
            meaningTip = "像一弯亮晶晶的月牙儿挂在夜空。",
            words = listOf("月亮", "三月", "月饼"),
            sampleSentence = "弯弯的月亮像一条小船。",
            voiceCoachScript = "yuè，四声降，月亮的月。先写竖撇，再横折钩，最后里面两短横。",
            strokes = listOf(
                s("撇", "左边先竖下来，快到底部向左撇出", 0.32f, 0.18f, 0.32f, 0.58f, 0.22f, 0.84f),
                s("横折钩", "向右写横再直直下来，底部向左上勾起", 0.32f, 0.18f, 0.70f, 0.18f, 0.70f, 0.84f, 0.58f, 0.74f),
                s("横", "里面第一小横在中间靠上", 0.32f, 0.42f, 0.70f, 0.42f),
                s("横", "里面第二小横在中间偏下", 0.32f, 0.60f, 0.70f, 0.60f)
            )
        ),
        HanziItem(
            id = "hz_shui",
            character = "水",
            pinyin = "shuǐ",
            tone = PinyinTone.THIRD,
            unit = HanziUnit.UNIT_HEAVEN_EARTH,
            radicalSymbol = "水",
            radicalName = "水字部",
            structure = "独体字",
            strokeCount = 4,
            emoji = "💧",
            meaningTip = "像流动的小河水波浪，记住口诀：先中间，后两边！",
            words = listOf("喝水", "河水", "水果"),
            sampleSentence = "小溪里的水清清凉凉的。",
            voiceCoachScript = "shuǐ，三声拐弯，河水的水。记住先写中间的竖钩，再写左边横撇，最后右边撇和捺。",
            strokes = listOf(
                s("竖钩", "先写正中间的竖钩，站在竖中线上", 0.50f, 0.14f, 0.50f, 0.84f, 0.39f, 0.74f),
                s("横撇", "左边写横再向左下撇，不要碰到竖钩", 0.18f, 0.44f, 0.38f, 0.44f, 0.18f, 0.76f),
                s("撇", "右边先从上方往竖钩腰间写短撇", 0.80f, 0.28f, 0.54f, 0.48f),
                s("捺", "再从腰间向右下角写舒展的长捺", 0.52f, 0.46f, 0.70f, 0.68f, 0.86f, 0.78f)
            )
        ),
        HanziItem(
            id = "hz_huo",
            character = "火",
            pinyin = "huǒ",
            tone = PinyinTone.THIRD,
            unit = HanziUnit.UNIT_HEAVEN_EARTH,
            radicalSymbol = "火",
            radicalName = "火字部",
            structure = "独体字",
            strokeCount = 4,
            emoji = "🔥",
            meaningTip = "像跳动的火苗！特别注意笔顺：先点，再短撇，再长竖撇，最后捺。",
            words = listOf("大火", "火车", "火苗"),
            sampleSentence = "小雪开着红色的小火车出发啦！",
            voiceCoachScript = "huǒ，三声拐弯，火车的小火。笔顺是：点、撇、撇、捺！",
            strokes = listOf(
                s("点", "先在左上方点一个小小火星", 0.24f, 0.36f, 0.32f, 0.52f),
                s("撇", "再在右上方写一根向中心靠的小短撇", 0.76f, 0.32f, 0.58f, 0.48f),
                s("撇", "正中间顶上起笔，直下再向左下长撇", 0.50f, 0.16f, 0.46f, 0.56f, 0.20f, 0.84f),
                s("捺", "从中间往右下写出稳稳的大火苗捺", 0.48f, 0.50f, 0.66f, 0.72f, 0.84f, 0.84f)
            )
        ),
        HanziItem(
            id = "hz_shan",
            character = "山",
            pinyin = "shān",
            tone = PinyinTone.FIRST,
            unit = HanziUnit.UNIT_HEAVEN_EARTH,
            radicalSymbol = "山",
            radicalName = "山字部",
            structure = "独体字",
            strokeCount = 3,
            emoji = "⛰️",
            meaningTip = "三座连在一起的山峰！记住口诀：先中间高竖，再竖折，最后右短竖。",
            words = listOf("大山", "高山", "山水"),
            sampleSentence = "远处有一座青青的大山。",
            voiceCoachScript = "shān，一声平，大山的小山。先写中间长竖，再写左竖折，最后右竖。",
            strokes = listOf(
                s("竖", "先写正中间最高的山峰长竖", 0.50f, 0.16f, 0.50f, 0.76f),
                s("竖折", "左边写竖下来，到山脚向右拉平", 0.22f, 0.40f, 0.22f, 0.78f, 0.78f, 0.74f),
                s("竖", "最后封住右边的短竖", 0.78f, 0.38f, 0.78f, 0.82f)
            )
        ),
        HanziItem(
            id = "hz_tian_field",
            character = "田",
            pinyin = "tián",
            tone = PinyinTone.SECOND,
            unit = HanziUnit.UNIT_HEAVEN_EARTH,
            radicalSymbol = "田",
            radicalName = "田字部",
            structure = "独体字",
            strokeCount = 5,
            emoji = "🌾",
            meaningTip = "方块格子像一块整整齐齐的农田！注意：里面先横后竖，最后封口。",
            words = listOf("田野", "水田", "田字格"),
            sampleSentence = "春天到了，田野里绿油油的。",
            voiceCoachScript = "tián，二声扬，田野的田。竖、横折、先横、再竖、最后封底横！",
            strokes = listOf(
                s("竖", "左边一竖稳稳写下", 0.22f, 0.22f, 0.22f, 0.80f),
                s("横折", "顶部向右拉横，再到右下角拉竖", 0.22f, 0.22f, 0.78f, 0.22f, 0.78f, 0.80f),
                s("横", "田字格里先写中间的横", 0.22f, 0.50f, 0.78f, 0.50f),
                s("竖", "再写中间的竖穿过横", 0.50f, 0.22f, 0.50f, 0.78f),
                s("横", "最后把底部横封起来", 0.22f, 0.78f, 0.78f, 0.78f)
            )
        ),
        HanziItem(
            id = "hz_mu",
            character = "木",
            pinyin = "mù",
            tone = PinyinTone.FOURTH,
            unit = HanziUnit.UNIT_HEAVEN_EARTH,
            radicalSymbol = "木",
            radicalName = "木字部",
            structure = "独体字",
            strokeCount = 4,
            emoji = "🌳",
            meaningTip = "上面是树枝（横），中间是树干（竖），下面是展开的树根（撇捺）。",
            words = listOf("树木", "木头", "积木"),
            sampleSentence = "嘉阳用五彩积木搭出一座城堡。",
            voiceCoachScript = "mù，四声降，积木的木。横、竖、撇、捺四笔写成。",
            strokes = listOf(
                s("横", "先写树枝横，平稳稍短", 0.20f, 0.36f, 0.80f, 0.34f),
                s("竖", "从上到下写出笔直的树干", 0.50f, 0.14f, 0.50f, 0.88f),
                s("撇", "从交点向左下角舒展撇出树根", 0.50f, 0.36f, 0.36f, 0.62f, 0.16f, 0.80f),
                s("捺", "再向右下角拉出长长的大树根", 0.50f, 0.36f, 0.66f, 0.64f, 0.84f, 0.80f)
            )
        ),

        // ================= 第二单元 · 认识自己 =================
        HanziItem(
            id = "hz_kou",
            character = "口",
            pinyin = "kǒu",
            tone = PinyinTone.THIRD,
            unit = HanziUnit.UNIT_BODY_SENSES,
            radicalSymbol = "口",
            radicalName = "口字部",
            structure = "独体字",
            strokeCount = 3,
            emoji = "👄",
            meaningTip = "像一张张开说话的小嘴巴，记住：上宽下略窄，最后封口。",
            words = listOf("口水", "出口", "大口"),
            sampleSentence = "我们要用小口讲礼貌的话。",
            voiceCoachScript = "kǒu，三声拐弯，张口的口。竖、横折、横，三笔封口！",
            strokes = listOf(
                s("竖", "左边一竖稍微往里收一点", 0.24f, 0.28f, 0.28f, 0.76f),
                s("横折", "顶部横向右，到右上角折下稍微内收", 0.24f, 0.28f, 0.76f, 0.28f, 0.72f, 0.76f),
                s("横", "底下一横连接两边封口", 0.28f, 0.74f, 0.72f, 0.74f)
            )
        ),
        HanziItem(
            id = "hz_mu_eye",
            character = "目",
            pinyin = "mù",
            tone = PinyinTone.FOURTH,
            unit = HanziUnit.UNIT_BODY_SENSES,
            radicalSymbol = "目",
            radicalName = "目字部",
            structure = "独体字",
            strokeCount = 5,
            emoji = "👀",
            meaningTip = "比“日”多一横！古时候横着画是一只眼睛，里面两横像眼珠。",
            words = listOf("目光", "题目", "耳目"),
            sampleSentence = "写字时双目要看清米字格。",
            voiceCoachScript = "mù，四声降，目光的目。竖、横折、写完里面两横再封口。",
            strokes = listOf(
                s("竖", "左边一竖长长写下来", 0.30f, 0.16f, 0.30f, 0.84f),
                s("横折", "向右写横再折下写右竖", 0.30f, 0.16f, 0.70f, 0.16f, 0.70f, 0.84f),
                s("横", "里面第一条小横", 0.30f, 0.38f, 0.70f, 0.38f),
                s("横", "里面第二条小横", 0.30f, 0.59f, 0.70f, 0.59f),
                s("横", "最后封底部的横", 0.30f, 0.82f, 0.70f, 0.82f)
            )
        ),
        HanziItem(
            id = "hz_er_ear",
            character = "耳",
            pinyin = "ěr",
            tone = PinyinTone.THIRD,
            unit = HanziUnit.UNIT_BODY_SENSES,
            radicalSymbol = "耳",
            radicalName = "耳字部",
            structure = "独体字",
            strokeCount = 6,
            emoji = "👂",
            meaningTip = "像一只小耳朵的轮廓，里面两短横，最后一长横托底。",
            words = listOf("耳朵", "木耳", "耳机"),
            sampleSentence = "小雪竖起两只小耳朵认真听读音。",
            voiceCoachScript = "ěr，三声拐弯，耳朵的耳。先顶横、左竖、右竖、两短横、最后长横！",
            strokes = listOf(
                s("横", "顶部先写一条短横", 0.22f, 0.20f, 0.78f, 0.18f),
                s("竖", "左边一竖向下写到四分之三处", 0.34f, 0.20f, 0.34f, 0.74f),
                s("竖", "右边一竖写得最长最直", 0.68f, 0.19f, 0.68f, 0.86f),
                s("横", "里面第一短横", 0.34f, 0.38f, 0.68f, 0.38f),
                s("横", "里面第二短横", 0.34f, 0.56f, 0.68f, 0.56f),
                s("横", "最下面一横向左下伸出穿过右竖", 0.16f, 0.76f, 0.84f, 0.70f)
            )
        ),
        HanziItem(
            id = "hz_shou",
            character = "手",
            pinyin = "shǒu",
            tone = PinyinTone.THIRD,
            unit = HanziUnit.UNIT_BODY_SENSES,
            radicalSymbol = "手",
            radicalName = "手字部",
            structure = "独体字",
            strokeCount = 4,
            emoji = "✋",
            meaningTip = "一双勤劳灵巧的小手！第一笔是平撇，最后是弯弯的竖钩。",
            words = listOf("小手", "拍手", "拉手"),
            sampleSentence = "天天洗手讲卫生，健康快乐成长！",
            voiceCoachScript = "shǒu，三声拐弯，小手的手。先平撇，再两横，最后弯竖钩。",
            strokes = listOf(
                s("撇", "头顶先写一小段平平的撇", 0.68f, 0.18f, 0.30f, 0.26f),
                s("横", "中间一横比头顶长一点", 0.24f, 0.42f, 0.74f, 0.40f),
                s("横", "下面这一横要写得最舒展", 0.14f, 0.60f, 0.86f, 0.58f),
                s("竖钩", "从上往下弯行一点，底端向左挑钩", 0.50f, 0.24f, 0.52f, 0.66f, 0.50f, 0.86f, 0.38f, 0.76f)
            )
        ),
        HanziItem(
            id = "hz_shang",
            character = "上",
            pinyin = "shàng",
            tone = PinyinTone.FOURTH,
            unit = HanziUnit.UNIT_BODY_SENSES,
            radicalSymbol = "一",
            radicalName = "一字部",
            structure = "独体字",
            strokeCount = 3,
            emoji = "⬆️",
            meaningTip = "小学笔顺重点！第一笔先写竖，再写短横，最后写底下一长横！",
            words = listOf("上学", "上面", "向上"),
            sampleSentence = "嘉阳背着小书包高高兴兴去上学！",
            voiceCoachScript = "shàng，四声降，向上的上。千万记住笔顺：先竖、再短横、最后长横！",
            strokes = listOf(
                s("竖", "第一笔沿竖中线写竖", 0.50f, 0.18f, 0.50f, 0.78f),
                s("横", "第二笔从竖中间向右写小短横", 0.50f, 0.46f, 0.76f, 0.45f),
                s("横", "第三笔写出下面托底的大长横", 0.16f, 0.78f, 0.84f, 0.76f)
            )
        ),
        HanziItem(
            id = "hz_xia",
            character = "下",
            pinyin = "xià",
            tone = PinyinTone.FOURTH,
            unit = HanziUnit.UNIT_BODY_SENSES,
            radicalSymbol = "一",
            radicalName = "一字部",
            structure = "独体字",
            strokeCount = 3,
            emoji = "⬇️",
            meaningTip = "一长横在顶上，竖和点指着下方：先横、再竖、最后点。",
            words = listOf("下去", "下雨", "楼下"),
            sampleSentence = "小猫从彩虹滑梯上滑了下来。",
            voiceCoachScript = "xià，四声降，下面的下。先长横，再竖，最后右下一点。",
            strokes = listOf(
                s("横", "先在上面写一条长长的横", 0.16f, 0.24f, 0.84f, 0.22f),
                s("竖", "从横的中间直直写竖下来", 0.50f, 0.24f, 0.50f, 0.84f),
                s("点", "在竖的右边轻轻点一个点", 0.54f, 0.44f, 0.72f, 0.58f)
            )
        ),
        HanziItem(
            id = "hz_xiao",
            character = "小",
            pinyin = "xiǎo",
            tone = PinyinTone.THIRD,
            unit = HanziUnit.UNIT_BODY_SENSES,
            radicalSymbol = "小",
            radicalName = "小字部",
            structure = "独体字",
            strokeCount = 3,
            emoji = "🐣",
            meaningTip = "像三颗小沙粒，记住口诀：先中间后两边！",
            words = listOf("小雪", "小猫", "小学"),
            sampleSentence = "小雪是一只爱拼音的白色小猫咪。",
            voiceCoachScript = "xiǎo，三声拐弯，小雪的小。先写中间竖钩，再左点，后右点！",
            strokes = listOf(
                s("竖钩", "先写正中间的竖钩", 0.50f, 0.18f, 0.50f, 0.82f, 0.38f, 0.70f),
                s("点", "再在左边写一个向左下倾斜的点", 0.30f, 0.44f, 0.20f, 0.66f),
                s("点", "最后在右边写一个向右下倾斜的点", 0.68f, 0.44f, 0.80f, 0.66f)
            )
        ),
        HanziItem(
            id = "hz_zhong",
            character = "中",
            pinyin = "zhōng",
            tone = PinyinTone.FIRST,
            unit = HanziUnit.UNIT_BODY_SENSES,
            radicalSymbol = "丨",
            radicalName = "竖部",
            structure = "独体字",
            strokeCount = 4,
            emoji = "🎯",
            meaningTip = "旗杆稳稳立在广场正中间！先写扁扁的“口”，最后一把悬针竖穿过中间。",
            words = listOf("中国", "中间", "中文"),
            sampleSentence = "我们都是热爱学习中文的好孩子。",
            voiceCoachScript = "zhōng，一声平，中国的忠。先写扁口：竖、横折、横，最后中间长竖！",
            strokes = listOf(
                s("竖", "左边写短竖稍向内收", 0.22f, 0.34f, 0.26f, 0.62f),
                s("横折", "顶部横向右再向下收", 0.22f, 0.34f, 0.78f, 0.34f, 0.74f, 0.62f),
                s("横", "封住扁口的底部横", 0.26f, 0.60f, 0.74f, 0.60f),
                s("竖", "最后一竖从正上方直直穿过扁口向下", 0.50f, 0.14f, 0.50f, 0.88f)
            )
        ),

        // ================= 第三单元 · 自然四季 =================
        HanziItem(
            id = "hz_yun",
            character = "云",
            pinyin = "yún",
            tone = PinyinTone.SECOND,
            unit = HanziUnit.UNIT_NATURE_SEASONS,
            radicalSymbol = "二",
            radicalName = "二字部",
            structure = "独体字",
            strokeCount = 4,
            emoji = "☁️",
            meaningTip = "天空中软绵绵、卷卷的白云朵！",
            words = listOf("白云", "云朵", "乌云"),
            sampleSentence = "软软的白云像棉花糖一样。",
            voiceCoachScript = "yún，二声扬，白云的云。上短横、下长横、撇折、最后点。",
            strokes = listOf(
                s("横", "上面先写一条短横", 0.28f, 0.26f, 0.72f, 0.24f),
                s("横", "中间写一条舒展的长横", 0.16f, 0.46f, 0.84f, 0.44f),
                s("撇折", "从中间左下斜撇，停笔再向右拉出一横", 0.48f, 0.46f, 0.28f, 0.76f, 0.74f, 0.68f),
                s("点", "右下角点一个圆润的点托稳云朵", 0.68f, 0.58f, 0.78f, 0.78f)
            )
        ),
        HanziItem(
            id = "hz_feng",
            character = "风",
            pinyin = "fēng",
            tone = PinyinTone.FIRST,
            unit = HanziUnit.UNIT_NATURE_SEASONS,
            radicalSymbol = "风",
            radicalName = "风字部",
            structure = "半包围",
            strokeCount = 4,
            emoji = "🍃",
            meaningTip = "风把小柳枝吹得斜斜的，里面像叉子又藏着一只风筝！",
            words = listOf("春风", "大风", "风车"),
            sampleSentence = "春风吹过，风车呼呼转起来！",
            voiceCoachScript = "fēng，一声平，春风的风。先写外框：撇、横斜钩，再写里面的撇和点。",
            strokes = listOf(
                s("撇", "左边竖下来再向左下优雅撇出", 0.26f, 0.22f, 0.26f, 0.58f, 0.18f, 0.82f),
                s("横斜钩", "横向右，斜着滑向右下底端再向上勾起", 0.26f, 0.22f, 0.74f, 0.22f, 0.78f, 0.66f, 0.86f, 0.82f, 0.88f, 0.68f),
                s("撇", "里面从右上往左下扫一撇", 0.64f, 0.36f, 0.38f, 0.72f),
                s("点", "从左上往右下交叉点出长点", 0.40f, 0.42f, 0.66f, 0.70f)
            )
        ),
        HanziItem(
            id = "hz_chong",
            character = "虫",
            pinyin = "chóng",
            tone = PinyinTone.SECOND,
            unit = HanziUnit.UNIT_NATURE_SEASONS,
            radicalSymbol = "虫",
            radicalName = "虫字部",
            structure = "独体字",
            strokeCount = 6,
            emoji = "🐛",
            meaningTip = "大大的脑袋、长长的身子和小尾巴，就是草丛里的小虫子！",
            words = listOf("小虫", "益虫", "虫子"),
            sampleSentence = "小青蛙捉害虫，保护青青的禾苗。",
            voiceCoachScript = "chóng，二声扬，小虫的虫。先写扁口，再穿中竖，然后一提一点。",
            strokes = listOf(
                s("竖", "左竖稍短", 0.24f, 0.34f, 0.28f, 0.58f),
                s("横折", "顶横向右再下折", 0.24f, 0.34f, 0.76f, 0.34f, 0.72f, 0.58f),
                s("横", "封口横连接左右", 0.28f, 0.56f, 0.72f, 0.56f),
                s("竖", "从最上面直直穿过扁口向下", 0.50f, 0.14f, 0.50f, 0.76f),
                s("提", "从左下往右上挑出长提", 0.20f, 0.80f, 0.78f, 0.68f),
                s("点", "右下角点一个圆润的点", 0.70f, 0.62f, 0.82f, 0.80f)
            )
        ),
        HanziItem(
            id = "hz_he_grain",
            character = "禾",
            pinyin = "hé",
            tone = PinyinTone.SECOND,
            unit = HanziUnit.UNIT_NATURE_SEASONS,
            radicalSymbol = "禾",
            radicalName = "禾木旁",
            structure = "独体字",
            strokeCount = 5,
            emoji = "🌾",
            meaningTip = "“木”字头顶加上一笔沉甸甸低头的平撇，就像秋天结满稻穗的禾苗！",
            words = listOf("禾苗", "青禾", "秋禾"),
            sampleSentence = "阳光照在金黄的禾苗上。",
            voiceCoachScript = "hé，二声扬，禾苗的禾。先平撇，再横、竖、撇、捺！",
            strokes = listOf(
                s("撇", "头顶先写微微倾斜的平撇，像弯弯的稻穗", 0.68f, 0.18f, 0.28f, 0.26f),
                s("横", "下面写一条平稳长横", 0.18f, 0.42f, 0.82f, 0.40f),
                s("竖", "沿着竖中线直直写竖干", 0.50f, 0.23f, 0.50f, 0.86f),
                s("撇", "向左下角写出禾叶撇", 0.50f, 0.42f, 0.34f, 0.64f, 0.18f, 0.78f),
                s("捺", "向右下角舒展写出长捺", 0.50f, 0.42f, 0.66f, 0.64f, 0.84f, 0.78f)
            )
        ),
        HanziItem(
            id = "hz_men",
            character = "门",
            pinyin = "mén",
            tone = PinyinTone.SECOND,
            unit = HanziUnit.UNIT_NATURE_SEASONS,
            radicalSymbol = "门",
            radicalName = "门字框",
            structure = "半包围",
            strokeCount = 3,
            emoji = "🚪",
            meaningTip = "小学一年级常考笔顺！第一笔是左上角的点，再左竖，最后横折钩。",
            words = listOf("开门", "大门", "门口"),
            sampleSentence = "开门见喜，小雪在门口欢迎你。",
            voiceCoachScript = "mén，二声扬，开门的门。笔顺千万记住：先点，再竖，最后横折钩！",
            strokes = listOf(
                s("点", "先在左上角点一个门把手小点", 0.28f, 0.18f, 0.38f, 0.30f),
                s("竖", "再写左边长长直直的门柱", 0.22f, 0.30f, 0.22f, 0.84f),
                s("横折钩", "顶横向右到右上角，直直下来勾住左边", 0.42f, 0.22f, 0.78f, 0.22f, 0.78f, 0.84f, 0.66f, 0.74f)
            )
        ),
        HanziItem(
            id = "hz_xin",
            character = "心",
            pinyin = "xīn",
            tone = PinyinTone.FIRST,
            unit = HanziUnit.UNIT_NATURE_SEASONS,
            radicalSymbol = "心",
            radicalName = "心字底",
            structure = "独体字",
            strokeCount = 4,
            emoji = "💖",
            meaningTip = "弯弯的卧钩托着三颗小星星，祝嘉阳每天开开心心！",
            words = listOf("开心", "爱心", "专心"),
            sampleSentence = "嘉阳每天专心学习，心里美滋滋的！",
            voiceCoachScript = "xīn，一声平，开心的心。笔顺：左点、卧钩、中点、右点！",
            strokes = listOf(
                s("点", "先在左下写个左点", 0.22f, 0.46f, 0.16f, 0.64f),
                s("卧钩", "接着写长弯月的卧钩再向上挑钩", 0.32f, 0.38f, 0.40f, 0.70f, 0.66f, 0.74f, 0.72f, 0.56f),
                s("点", "中间偏上点第二点", 0.48f, 0.28f, 0.54f, 0.42f),
                s("点", "右边高处点第三点", 0.74f, 0.36f, 0.84f, 0.52f)
            )
        ),

        // ================= 第四单元 · 合体好朋友 =================
        HanziItem(
            id = "hz_lin",
            character = "林",
            pinyin = "lín",
            tone = PinyinTone.SECOND,
            unit = HanziUnit.UNIT_FAMILY_LIFE,
            radicalSymbol = "木",
            radicalName = "木字旁",
            structure = "左右结构",
            strokeCount = 8,
            emoji = "🌲",
            meaningTip = "左木把脚缩成小点让给右木，两个“木”并排变成茂密的树林！",
            words = listOf("树林", "森林", "林子"),
            sampleSentence = "小鸟在茂密的树林里快乐唱歌。",
            voiceCoachScript = "lín，二声扬，树林的林。左木变小点，右木写舒展！",
            strokes = listOf(
                s("横", "左边木字旁写短横", 0.14f, 0.38f, 0.44f, 0.36f),
                s("竖", "左边木字旁写竖", 0.32f, 0.18f, 0.32f, 0.84f),
                s("撇", "左边木字旁向左下撇", 0.32f, 0.38f, 0.14f, 0.68f),
                s("点", "左边木字旁把捺谦让成小点", 0.34f, 0.48f, 0.44f, 0.60f),
                s("横", "右边木字写横", 0.52f, 0.36f, 0.86f, 0.34f),
                s("竖", "右边木字写直竖", 0.68f, 0.16f, 0.68f, 0.86f),
                s("撇", "右边木字向左下撇", 0.68f, 0.38f, 0.48f, 0.72f),
                s("捺", "右边木字舒展拉出捺脚", 0.68f, 0.38f, 0.88f, 0.78f)
            )
        ),
        HanziItem(
            id = "hz_ming",
            character = "明",
            pinyin = "míng",
            tone = PinyinTone.SECOND,
            unit = HanziUnit.UNIT_FAMILY_LIFE,
            radicalSymbol = "日",
            radicalName = "日字旁",
            structure = "左右结构",
            strokeCount = 8,
            emoji = "🌞",
            meaningTip = "左边太阳“日”加上右边月亮“月”，日夜接力照亮大地，就是“明”！",
            words = listOf("明天", "光明", "聪明"),
            sampleSentence = "太阳和月亮一起让世界变得更加光明。",
            voiceCoachScript = "míng，二声扬，明天的明。先写左边的日，再写右边的月。",
            strokes = listOf(
                s("竖", "左边日字旁写左竖", 0.18f, 0.28f, 0.18f, 0.72f),
                s("横折", "左边日字旁横折向下", 0.18f, 0.28f, 0.40f, 0.28f, 0.40f, 0.72f),
                s("横", "日字旁中间小横", 0.18f, 0.50f, 0.40f, 0.50f),
                s("横", "日字旁底横封口", 0.18f, 0.70f, 0.40f, 0.70f),
                s("撇", "右边月字写竖撇", 0.54f, 0.20f, 0.54f, 0.56f, 0.44f, 0.84f),
                s("横折钩", "月字横折向下到底勾起", 0.54f, 0.20f, 0.80f, 0.20f, 0.80f, 0.84f, 0.70f, 0.74f),
                s("横", "月字内部第一短横", 0.54f, 0.42f, 0.80f, 0.42f),
                s("横", "月字内部第二短横", 0.54f, 0.58f, 0.80f, 0.58f)
            )
        ),
        HanziItem(
            id = "hz_hao",
            character = "好",
            pinyin = "hǎo",
            tone = PinyinTone.THIRD,
            unit = HanziUnit.UNIT_FAMILY_LIFE,
            radicalSymbol = "女",
            radicalName = "女字旁",
            structure = "左右结构",
            strokeCount = 6,
            emoji = "👍",
            meaningTip = "左边“女”字旁最后一横变成提，右边“子”像开心招手的小宝宝！",
            words = listOf("你好", "好看", "好孩子"),
            sampleSentence = "嘉阳是一个勤奋好学的好孩子！",
            voiceCoachScript = "hǎo，三声拐弯，好孩子的好。先女字旁：撇点、撇、提，再写子。",
            strokes = listOf(
                s("撇点", "左女字旁先写弯弯撇再折右下点", 0.30f, 0.20f, 0.20f, 0.52f, 0.38f, 0.70f),
                s("撇", "右边穿出撇向下扫", 0.42f, 0.36f, 0.16f, 0.80f),
                s("提", "女字旁变提，向左起右上挑", 0.14f, 0.48f, 0.46f, 0.38f),
                s("横撇", "右边子先写横再左下短撇", 0.54f, 0.22f, 0.80f, 0.22f, 0.66f, 0.42f),
                s("竖钩", "写弯竖向下并勾起", 0.66f, 0.42f, 0.68f, 0.84f, 0.56f, 0.74f),
                s("横", "最后写一长横托稳子字", 0.48f, 0.54f, 0.88f, 0.52f)
            )
        ),
        HanziItem(
            id = "hz_ben",
            character = "本",
            pinyin = "běn",
            tone = PinyinTone.THIRD,
            unit = HanziUnit.UNIT_FAMILY_LIFE,
            radicalSymbol = "木",
            radicalName = "木字部",
            structure = "独体字",
            strokeCount = 5,
            emoji = "📕",
            meaningTip = "在“木”字的树根位置加上一短横，指代树木的根本，也是书本的本！",
            words = listOf("书本", "本子", "课本"),
            sampleSentence = "打开语文课本，一起学汉字！",
            voiceCoachScript = "běn，三声拐弯，书本的本。先写木字，最后底部加一短横。",
            strokes = listOf(
                s("横", "先写上部平横", 0.20f, 0.32f, 0.80f, 0.30f),
                s("竖", "沿竖中线写竖", 0.50f, 0.14f, 0.50f, 0.88f),
                s("撇", "向左下角撇出", 0.50f, 0.32f, 0.16f, 0.74f),
                s("捺", "向右下角舒展捺出", 0.50f, 0.32f, 0.84f, 0.74f),
                s("横", "最后在树根中间加上一短横", 0.34f, 0.70f, 0.66f, 0.70f)
            )
        )
    )

    fun findById(id: String): HanziItem? = allItems.firstOrNull { it.id == id }

    fun getByUnit(unit: HanziUnit?): List<HanziItem> {
        return if (unit == null) allItems else allItems.filter { it.unit == unit }
    }
}
