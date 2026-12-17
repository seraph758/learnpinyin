package com.example.data

import com.example.model.BasicStrokeItem
import com.example.model.HanziStrokeGuide
import com.example.model.PinyinTone
import com.example.model.RadicalCombineRecipe
import com.example.model.RadicalItem
import com.example.model.StrokePoint

object BasicStrokesAndRadicalsData {

    private fun pts(vararg coords: Float): List<StrokePoint> {
        val list = ArrayList<StrokePoint>(coords.size / 2)
        var i = 0
        while (i + 1 < coords.size) {
            list.add(StrokePoint(coords[i], coords[i + 1]))
            i += 2
        }
        return list
    }

    val basicStrokes: List<BasicStrokeItem> = listOf(
        BasicStrokeItem(
            id = "stroke_heng",
            glyph = "一",
            name = "横 (héng)",
            directionTip = "从左向右写，稍微往右上翘一点点",
            mnemonic = "一横像小扁担，左低右高稳稳平",
            exampleChars = listOf("一", "二", "三", "十"),
            guide = HanziStrokeGuide(
                name = "横",
                tip = "从左往右平稳写出，收笔轻轻按一下",
                points = pts(0.18f, 0.52f, 0.50f, 0.50f, 0.82f, 0.48f)
            )
        ),
        BasicStrokeItem(
            id = "stroke_shu",
            glyph = "丨",
            name = "竖 (shù)",
            directionTip = "从上往下直直地落笔，不要写歪",
            mnemonic = "一竖像小树干，笔直站立真精神",
            exampleChars = listOf("十", "上", "中", "山"),
            guide = HanziStrokeGuide(
                name = "竖",
                tip = "从上往下直直落笔，站在竖中线上",
                points = pts(0.50f, 0.16f, 0.50f, 0.50f, 0.50f, 0.84f)
            )
        ),
        BasicStrokeItem(
            id = "stroke_pie",
            glyph = "丿",
            name = "撇 (piě)",
            directionTip = "从右上方往左下方弯弯地扫出去，末端尖尖的",
            mnemonic = "一撇像滑梯，从高向左下慢慢滑",
            exampleChars = listOf("人", "大", "木", "月"),
            guide = HanziStrokeGuide(
                name = "撇",
                tip = "起笔重，向左下方滑出，收笔轻快有尖",
                points = pts(0.68f, 0.18f, 0.55f, 0.50f, 0.30f, 0.82f)
            )
        ),
        BasicStrokeItem(
            id = "stroke_na",
            glyph = "㇏",
            name = "捺 (nà)",
            directionTip = "从左上方往右下方斜着拉，到脚下轻轻顿一下再向右平拖出去",
            mnemonic = "一捺像大滑板，下滑到底翘个脚",
            exampleChars = listOf("人", "大", "天", "木"),
            guide = HanziStrokeGuide(
                name = "捺",
                tip = "由轻到重往右下方压下来，收笔向右平出捺脚",
                points = pts(0.28f, 0.24f, 0.52f, 0.56f, 0.72f, 0.76f, 0.84f, 0.80f)
            )
        ),
        BasicStrokeItem(
            id = "stroke_dian",
            glyph = "丶",
            name = "点 (diǎn)",
            directionTip = "由轻到重向右下轻轻一点，像一颗小雨滴",
            mnemonic = "一点像小雨滴，轻轻一落就停笔",
            exampleChars = listOf("火", "小", "下", "门"),
            guide = HanziStrokeGuide(
                name = "点",
                tip = "从左上向右下由轻到重，写得饱满像水滴",
                points = pts(0.42f, 0.34f, 0.50f, 0.48f, 0.58f, 0.64f)
            )
        ),
        BasicStrokeItem(
            id = "stroke_ti",
            glyph = "㇀",
            name = "提 (tí)",
            directionTip = "左下角起笔用力顿一下，迅速往右上方挑出去",
            mnemonic = "一提像小火箭，左下起笔右上飞",
            exampleChars = listOf("地", "虫", "打", "河"),
            guide = HanziStrokeGuide(
                name = "提",
                tip = "起笔重，快速向右上方斜着挑出锋",
                points = pts(0.24f, 0.68f, 0.50f, 0.52f, 0.78f, 0.34f)
            )
        ),
        BasicStrokeItem(
            id = "stroke_hengzhe",
            glyph = "ㄱ",
            name = "横折 (héng zhé)",
            directionTip = "先横着往右写，到角落顿一下笔再直直往下",
            mnemonic = "横折一笔写到底，拐角停一下再向下",
            exampleChars = listOf("口", "日", "田", "目"),
            guide = HanziStrokeGuide(
                name = "横折",
                tip = "先写横，到折角处顿笔向下拉竖，一笔完成不松手",
                points = pts(0.24f, 0.28f, 0.74f, 0.28f, 0.74f, 0.78f)
            )
        ),
        BasicStrokeItem(
            id = "stroke_shugou",
            glyph = "亅",
            name = "竖钩 (shù gōu)",
            directionTip = "直直往下写竖，快到底部停一下，往左上角挑个小钩",
            mnemonic = "竖钩像钓鱼竿，落到底端向左上方勾起",
            exampleChars = listOf("水", "小", "手", "子"),
            guide = HanziStrokeGuide(
                name = "竖钩",
                tip = "先直直向下写竖，底端向左上方利落勾出小钩",
                points = pts(0.54f, 0.16f, 0.54f, 0.80f, 0.38f, 0.68f)
            )
        ),
        BasicStrokeItem(
            id = "stroke_shuzhe",
            glyph = "∟",
            name = "竖折 (shù zhé)",
            directionTip = "先从上往下写竖，转角顿笔再往右平着写横",
            mnemonic = "竖折像小椅背，先竖下来再向右转",
            exampleChars = listOf("山", "出", "画", "区"),
            guide = HanziStrokeGuide(
                name = "竖折",
                tip = "竖笔下来不松手，折角向右拉平",
                points = pts(0.28f, 0.24f, 0.28f, 0.74f, 0.78f, 0.74f)
            )
        ),
        BasicStrokeItem(
            id = "stroke_piezhe",
            glyph = "ㄥ",
            name = "撇折 (piě zhé)",
            directionTip = "先向左下方写短撇，停顿一下再往右上方斜挑",
            mnemonic = "撇折像小拐尺，先左下再向右上折",
            exampleChars = listOf("云", "去", "么", "红"),
            guide = HanziStrokeGuide(
                name = "撇折",
                tip = "向左下撇后立刻顿笔向右上拉出",
                points = pts(0.58f, 0.22f, 0.26f, 0.72f, 0.76f, 0.60f)
            )
        ),
        BasicStrokeItem(
            id = "stroke_shuwangou",
            glyph = "乚",
            name = "竖弯钩 (shù wān gōu)",
            directionTip = "先竖下来，圆圆地弯向右边拉平，最后朝正上方勾出",
            mnemonic = "像一只小鹅浮在水面，拐弯平游再仰头钩",
            exampleChars = listOf("巴", "四", "儿", "花"),
            guide = HanziStrokeGuide(
                name = "竖弯钩",
                tip = "竖下圆转向右拉平，末尾朝正上方利落勾起",
                points = pts(0.26f, 0.20f, 0.26f, 0.66f, 0.36f, 0.76f, 0.78f, 0.76f, 0.78f, 0.56f)
            )
        ),
        BasicStrokeItem(
            id = "stroke_wogou",
            glyph = "㇃",
            name = "卧钩 (wò gōu)",
            directionTip = "像香蕉或弯弯的小月牙横卧着，末端向左上勾出",
            mnemonic = "卧钩像弯月亮，躺着滑向右下再向内勾",
            exampleChars = listOf("心", "思", "想", "您"),
            guide = HanziStrokeGuide(
                name = "卧钩",
                tip = "起笔轻轻向右下弯行，平躺后再向左上角挑钩",
                points = pts(0.26f, 0.42f, 0.40f, 0.68f, 0.68f, 0.74f, 0.76f, 0.56f)
            )
        )
    )

    val radicals: List<RadicalItem> = listOf(
        RadicalItem(
            id = "rad_water",
            symbol = "氵",
            name = "三点水",
            pinyin = "sān diǎn shuǐ",
            meaning = "和水、液体或洗漱有关",
            positionTip = "总在汉字的左边",
            emoji = "💧",
            story = "三颗晶莹的小水滴排队站在一起，看见它就想到清凉的水！",
            sampleChars = listOf("河", "江", "洗"),
            sampleWords = listOf("小河", "江水", "洗手")
        ),
        RadicalItem(
            id = "rad_wood",
            symbol = "木",
            name = "木字旁",
            pinyin = "mù zì páng",
            meaning = "和树木、森林或木头制品有关",
            positionTip = "常在左边（捺变点）或下边",
            emoji = "🌳",
            story = "像一棵挺拔的大树，做偏旁时要把右边的大长脚缩成小点点让给右边朋友！",
            sampleChars = listOf("林", "树", "桃"),
            sampleWords = listOf("树林", "大树", "桃子")
        ),
        RadicalItem(
            id = "rad_mouth",
            symbol = "口",
            name = "口字旁",
            pinyin = "kǒu zì páng",
            meaning = "和嘴巴、吃喝、说话或声音有关",
            positionTip = "常在左边或里边",
            emoji = "👄",
            story = "像一张张开的小嘴巴，唱呀、吹呀、叫呀、吃呀都离不开它！",
            sampleChars = listOf("吃", "唱", "叶"),
            sampleWords = listOf("吃饭", "唱歌", "树叶")
        ),
        RadicalItem(
            id = "rad_person",
            symbol = "亻",
            name = "单人旁",
            pinyin = "dān rén páng",
            meaning = "和人、称呼或人的动作有关",
            positionTip = "站在汉字的左边",
            emoji = "🧍",
            story = "是一个侧着身子站立的人，你、我、他、伙伴们都有单人旁！",
            sampleChars = listOf("你", "他", "住"),
            sampleWords = listOf("你好", "他们", "居住")
        ),
        RadicalItem(
            id = "rad_grass",
            symbol = "艹",
            name = "草字头",
            pinyin = "cǎo zì tóu",
            meaning = "和花草、蔬菜或植物有关",
            positionTip = "戴在汉字的头顶上",
            emoji = "🌿",
            story = "像两株并排长出的嫩绿小草芽，戴着草字头的字多半香香绿绿的！",
            sampleChars = listOf("花", "草", "芽"),
            sampleWords = listOf("开花", "青草", "发芽")
        ),
        RadicalItem(
            id = "rad_hand",
            symbol = "扌",
            name = "提手旁",
            pinyin = "tí shǒu páng",
            meaning = "和用手做的动作有关",
            positionTip = "站在汉字的左边",
            emoji = "✋",
            story = "是灵巧小手的变形，拍拍手、打球、拉手都需要伸出提手旁！",
            sampleChars = listOf("拍", "打", "把"),
            sampleWords = listOf("拍手", "打球", "一把伞")
        ),
        RadicalItem(
            id = "rad_speech",
            symbol = "讠",
            name = "言字旁",
            pinyin = "yán zì páng",
            meaning = "和说话、语言、讲故事有关",
            positionTip = "站在汉字的左边",
            emoji = "💬",
            story = "小点像嘴巴吐出的声音，写话、说话、读书、认字都用到它！",
            sampleChars = listOf("说", "话", "读"),
            sampleWords = listOf("说话", "讲故事", "读书")
        ),
        RadicalItem(
            id = "rad_sun",
            symbol = "日",
            name = "日字旁",
            pinyin = "rì zì páng",
            meaning = "和太阳、光明或时间有关",
            positionTip = "常在左边或上边",
            emoji = "☀️",
            story = "圆圆方方的太阳公公来值班啦，白天、晴天、明天都会发光！",
            sampleChars = listOf("明", "晚", "春"),
            sampleWords = listOf("明天", "晚上", "春天")
        ),
        RadicalItem(
            id = "rad_foot",
            symbol = "⻊",
            name = "足字旁",
            pinyin = "zú zì páng",
            meaning = "和双脚、跑步、跳跃有关",
            positionTip = "站在汉字的左边",
            emoji = "👟",
            story = "脚丫踩在地面上准备起跑啦！跑步、跳高、踩雪都是足字旁！",
            sampleChars = listOf("跑", "跳", "路"),
            sampleWords = listOf("跑步", "跳绳", "马路")
        ),
        RadicalItem(
            id = "rad_heart",
            symbol = "心",
            name = "心字底",
            pinyin = "xīn zì dǐ",
            meaning = "和心情、思考、喜欢有关",
            positionTip = "托在汉字的最下边",
            emoji = "💖",
            story = "像一颗温暖跳动的小爱心，想念、开心、思念都藏在心底！",
            sampleChars = listOf("想", "思", "念"),
            sampleWords = listOf("想一想", "思念", "想念")
        ),
        RadicalItem(
            id = "rad_roof",
            symbol = "宀",
            name = "宝盖头",
            pinyin = "bǎo gài tóu",
            meaning = "和房子、屋顶、安全的家有关",
            positionTip = "像小屋顶一样盖在最上面",
            emoji = "🏠",
            story = "像一座遮风挡雨的小房子屋顶，屋子里面住着平安和宝贝！",
            sampleChars = listOf("家", "安", "宝"),
            sampleWords = listOf("回家", "平安", "宝宝")
        ),
        RadicalItem(
            id = "rad_walk",
            symbol = "辶",
            name = "走之底",
            pinyin = "zǒu zhī dǐ",
            meaning = "和走路、道路或远近移动有关",
            positionTip = "托在左下方，像一条小路",
            emoji = "🛤️",
            story = "弯弯曲曲像一条小路，先写里面的字，最后再走这条小路！",
            sampleChars = listOf("远", "近", "进"),
            sampleWords = listOf("远方", "很近", "前进")
        )
    )

    val combineRecipes: List<RadicalCombineRecipe> = listOf(
        RadicalCombineRecipe(
            id = "rec_he",
            leftPart = "氵",
            leftName = "三点水",
            rightPart = "可",
            rightHint = "kě",
            resultChar = "河",
            resultPinyin = "hé",
            tone = PinyinTone.SECOND,
            resultWord = "小河",
            emoji = "🏞️",
            funExplanation = "水流淌的地方，就是弯弯的小河（hé）！"
        ),
        RadicalCombineRecipe(
            id = "rec_lin",
            leftPart = "木",
            leftName = "木字旁",
            rightPart = "木",
            rightHint = "mù",
            resultChar = "林",
            resultPinyin = "lín",
            tone = PinyinTone.SECOND,
            resultWord = "树林",
            emoji = "🌲",
            funExplanation = "两棵木好朋友站在一起，就变成了一片树林（lín）！"
        ),
        RadicalCombineRecipe(
            id = "rec_ming",
            leftPart = "日",
            leftName = "日字旁",
            rightPart = "月",
            rightHint = "yuè",
            resultChar = "明",
            resultPinyin = "míng",
            tone = PinyinTone.SECOND,
            resultWord = "明天",
            emoji = "🌟",
            funExplanation = "白天有太阳（日），夜晚有月亮（月），合起来就是明亮（míng）！"
        ),
        RadicalCombineRecipe(
            id = "rec_hao",
            leftPart = "女",
            leftName = "女字旁",
            rightPart = "子",
            rightHint = "zǐ",
            resultChar = "好",
            resultPinyin = "hǎo",
            tone = PinyinTone.THIRD,
            resultWord = "好朋友",
            emoji = "👧",
            funExplanation = "妈妈抱起小宝宝（女 + 子），画面温暖又美好（hǎo）！"
        ),
        RadicalCombineRecipe(
            id = "rec_ye",
            leftPart = "口",
            leftName = "口字旁",
            rightPart = "十",
            rightHint = "shí",
            resultChar = "叶",
            resultPinyin = "yè",
            tone = PinyinTone.FOURTH,
            resultWord = "树叶",
            emoji = "🍃",
            funExplanation = "口字旁和十合在一起，就是秋天飘落的树叶（yè）！"
        ),
        RadicalCombineRecipe(
            id = "rec_ni",
            leftPart = "亻",
            leftName = "单人旁",
            rightPart = "尔",
            rightHint = "ěr",
            resultChar = "你",
            resultPinyin = "nǐ",
            tone = PinyinTone.THIRD,
            resultWord = "你好",
            emoji = "👋",
            funExplanation = "单人旁加上尔，就是礼貌打招呼的你（nǐ）好！"
        ),
        RadicalCombineRecipe(
            id = "rec_hua",
            leftPart = "艹",
            leftName = "草字头",
            rightPart = "化",
            rightHint = "huà",
            resultChar = "花",
            resultPinyin = "huā",
            tone = PinyinTone.FIRST,
            resultWord = "花朵",
            emoji = "🌸",
            funExplanation = "小草头上变化出美丽颜色，就是香喷喷的花（huā）朵！"
        ),
        RadicalCombineRecipe(
            id = "rec_pai",
            leftPart = "扌",
            leftName = "提手旁",
            rightPart = "白",
            rightHint = "bái",
            resultChar = "拍",
            resultPinyin = "pāi",
            tone = PinyinTone.FIRST,
            resultWord = "拍手",
            emoji = "👏",
            funExplanation = "用手（扌）轻轻敲打，就是鼓掌拍（pāi）手！"
        ),
        RadicalCombineRecipe(
            id = "rec_hua_speech",
            leftPart = "讠",
            leftName = "言字旁",
            rightPart = "舌",
            rightHint = "shé",
            resultChar = "话",
            resultPinyin = "huà",
            tone = PinyinTone.FOURTH,
            resultWord = "说话",
            emoji = "🗣️",
            funExplanation = "用语言（讠）和舌头配合表达出来，就是说话（huà）！"
        ),
        RadicalCombineRecipe(
            id = "rec_pao",
            leftPart = "⻊",
            leftName = "足字旁",
            rightPart = "包",
            rightHint = "bāo",
            resultChar = "跑",
            resultPinyin = "pǎo",
            tone = PinyinTone.THIRD,
            resultWord = "跑步",
            emoji = "🏃",
            funExplanation = "迈开双脚（⻊）往前冲，就是快乐地跑（pǎo）步！"
        )
    )
}
