package com.example.data

import com.example.model.BlendResult
import com.example.model.PinyinTone

object PinyinBlender {

    val blendableInitials = listOf(
        "b", "p", "m", "f", "d", "t", "n", "l",
        "g", "k", "h", "j", "q", "x",
        "zh", "ch", "sh", "r", "z", "c", "s"
    )

    val blendableFinals = listOf(
        "a", "o", "e", "i", "u", "ü",
        "ai", "ei", "ui", "ao", "ou", "iu", "ie", "üe",
        "an", "en", "in", "un", "ün",
        "ang", "eng", "ing", "ong"
    )

    private val toneMarks = mapOf(
        'a' to listOf("ā", "á", "ǎ", "à"),
        'o' to listOf("ō", "ó", "ǒ", "ò"),
        'e' to listOf("ē", "é", "ě", "è"),
        'i' to listOf("ī", "í", "ǐ", "ì"),
        'u' to listOf("ū", "ú", "ǔ", "ù"),
        'ü' to listOf("ǖ", "ǘ", "ǚ", "ǜ")
    )

    private data class WordEntry(
        val char1: String, val word1: String, val e1: String,
        val char2: String, val word2: String, val e2: String,
        val char3: String, val word3: String, val e3: String,
        val char4: String, val word4: String, val e4: String
    )

    // Standard valid base combinations (initial + final) -> common words
    private val validCombos: Map<String, WordEntry> = mapOf(
        "b+a" to WordEntry("八", "八个", "8️⃣", "拔", "拔萝卜", "🥕", "把", "把手", "🚪", "爸", "爸爸", "👨"),
        "b+o" to WordEntry("菠", "菠萝", "🍍", "伯", "伯伯", "👨", "跛", "跛脚", "🦶", "薄", "薄荷", "🌿"),
        "b+i" to WordEntry("逼", "逼真", "✨", "鼻", "鼻子", "👃", "笔", "画笔", "🖌️", "币", "硬币", "🪙"),
        "b+u" to WordEntry("逋", "不急", "🐢", "不", "不对", "🙅", "补", "补丁", "🧵", "布", "花布", "🧣"),
        "b+ai" to WordEntry("掰", "掰开", "👐", "白", "白云", "☁️", "百", "一百", "💯", "拜", "拜年", "🧧"),
        "b+ei" to WordEntry("杯", "水杯", "🥤", "北", "北方", "🧭", "北", "北京", "🏯", "被", "被子", "🛏️"),
        "b+ao" to WordEntry("包", "书包", "🎒", "雹", "冰雹", "🧊", "宝", "宝宝", "👶", "抱", "拥抱", "🤗"),
        "b+an" to WordEntry("斑", "斑马", "🦓", "班", "班级", "🏫", "板", "黑板", "⬛", "半", "一半", "🌗"),
        "b+en" to WordEntry("奔", "奔跑", "🏃", "奔", "奔波", "🌊", "本", "书本", "📘", "笨", "不笨", "💡"),
        "b+in" to WordEntry("宾", "宾客", "🤝", "滨", "海滨", "🏖️", "宾", "宾馆", "🏨", "鬓", "两鬓", "🧑"),
        "b+ang" to WordEntry("帮", "帮忙", "🙌", "帮", "帮助", "❤️", "绑", "绑带", "🎀", "棒", "真棒", "👍"),
        "b+eng" to WordEntry("崩", "雪崩", "🏔️", "甭", "甭急", "😌", "绷", "绷带", "🩹", "蹦", "蹦跳", "🐇"),
        "b+ing" to WordEntry("冰", "冰块", "🧊", "兵", "小兵", "🪖", "饼", "饼干", "🍪", "并", "并且", "🔗"),
        "p+a" to WordEntry("趴", "趴着", "🐾", "爬", "爬山", "🧗", "啪", "啪啪", "👏", "怕", "害怕", "😲"),
        "p+o" to WordEntry("坡", "山坡", "⛰️", "婆", "外婆", "👵", "叵", "测", "🔍", "破", "打破", "💥"),
        "p+i" to WordEntry("披", "披风", "🦸", "皮", "皮球", "⚽", "匹", "一匹马", "🐴", "屁", "小屁孩", "😜"),
        "p+u" to WordEntry("扑", "扑蝶", "🦋", "葡", "葡萄", "🍇", "谱", "乐谱", "🎼", "瀑", "瀑布", "🏞️"),
        "p+ao" to WordEntry("抛", "抛球", "🏀", "袍", "长袍", "👘", "跑", "跑步", "🏃", "泡", "泡泡", "🫧"),
        "p+ing" to WordEntry("平", "平安", "🕊️", "苹", "苹果", "🍎", "评", "评价", "⭐", "拼", "拼图", "🧩"),
        "m+a" to WordEntry("妈", "妈妈", "👩", "麻", "芝麻", "🌱", "马", "小马", "🐴", "骂", "不骂人", "💬"),
        "m+o" to WordEntry("摸", "摸摸", "🤗", "蘑", "蘑菇", "🍄", "抹", "抹布", "🧽", "墨", "墨水", "🖋️"),
        "m+i" to WordEntry("咪", "猫咪", "🐱", "迷", "迷宫", "🌀", "米", "大米", "🍚", "蜜", "蜂蜜", "🍯"),
        "m+u" to WordEntry("母", "母亲", "👩", "模", "模样", "🪞", "母", "字母", "🔤", "木", "积木", "🪵"),
        "m+ei" to WordEntry("没", "没有", "👐", "梅", "梅花", "🌺", "美", "美丽", "🌸", "妹", "妹妹", "👧"),
        "m+ao" to WordEntry("猫", "小猫", "🐱", "毛", "毛衣", "🧶", "卯", "卯兔", "🐰", "帽", "帽子", "🧢"),
        "m+an" to WordEntry("馒", "馒头", "🥟", "蛮", "蛮好", "😊", "满", "满满", "🧺", "慢", "慢慢", "🐢"),
        "m+eng" to WordEntry("蒙", "蒙蒙雨", "🌧️", "萌", "萌萌", "🥰", "猛", "勇猛", "🦁", "梦", "美梦", "🌠"),
        "f+a" to WordEntry("发", "出发", "🚀", "乏", "乏味", "😴", "法", "魔法", "🪄", "发", "头发", "💇"),
        "f+o" to WordEntry("佛", "大佛", "🪷", "佛", "佛像", "🏛️", "佛", "学佛", "📖", "佛", "神佛", "✨"),
        "f+u" to WordEntry("夫", "农夫", "👨‍🌾", "扶", "扶着", "🤝", "斧", "斧头", "🪓", "父", "父亲", "👨"),
        "f+ei" to WordEntry("飞", "飞机", "✈️", "肥", "肥皂", "🧼", "匪", "土匪", "🎭", "肺", "护肺", "🫁"),
        "f+eng" to WordEntry("风", "微风", "🍃", "逢", "重逢", "🎉", "讽", "讽刺", "💬", "凤", "凤凰", "🐦"),
        "d+a" to WordEntry("搭", "搭桥", "🌉", "答", "回答", "🙋", "打", "打鼓", "🥁", "大", "大象", "🐘"),
        "d+e" to WordEntry("得", "得到", "🎁", "德", "品德", "🌟", "得", "得行", "👍", "的", "好的", "👌"),
        "d+i" to WordEntry("低", "低头", "🙇", "笛", "笛子", "🪈", "底", "海底", "🐠", "弟", "弟弟", "👦"),
        "d+u" to WordEntry("都", "都是", "💯", "读", "读书", "📖", "肚", "小肚", "🧸", "度", "温度", "🌡️"),
        "d+ao" to WordEntry("刀", "小刀", "🔪", "导", "导航", "🧭", "岛", "海岛", "🏝️", "道", "道路", "🛣️"),
        "d+ou" to WordEntry("兜", "兜风", "🚗", "斗", "斗笠", "👒", "抖", "抖动", "❄️", "豆", "土豆", "🥔"),
        "d+an" to WordEntry("丹", "牡丹", "🌺", "胆", "大胆", "🦁", "蛋", "鸡蛋", "🥚", "淡", "清淡", "🥗"),
        "d+ong" to WordEntry("冬", "冬天", "⛄", "懂", "懂事", "🌟", "董", "古董", "🏺", "动", "运动", "⚽"),
        "t+a" to WordEntry("他", "他们", "👦", "塔", "宝塔", "🗼", "踏", "踏步", "👣", "大", "踏实", "🪨"),
        "t+e" to WordEntry("特", "特别", "⭐", "特", "特色", "🎨", "特", "特长", "🏆", "特", "特意", "💝"),
        "t+i" to WordEntry("踢", "踢球", "⚽", "提", "提灯", "🏮", "体", "体育", "🏅", "替", "代替", "🔄"),
        "t+u" to WordEntry("突", "突然", "⚡", "图", "图画", "🖼️", "土", "泥土", "🌱", "兔", "小兔", "🐰"),
        "t+ao" to WordEntry("桃", "桃子", "🍑", "逃", "逃跑", "💨", "讨", "讨喜", "😊", "套", "手套", "🧤"),
        "t+ang" to WordEntry("汤", "喝汤", "🥣", "糖", "糖果", "🍬", "躺", "躺下", "🛏️", "烫", "好烫", "🔥"),
        "n+a" to WordEntry("那", "哪吒", "🔥", "拿", "拿着", "✋", "哪", "哪里", "🧭", "呐", "呐喊", "📣"),
        "n+i" to WordEntry("妮", "小妮", "👧", "泥", "泥巴", "🟤", "你", "你好", "👋", "逆", "逆风", "🍃"),
        "n+u" to WordEntry("努", "努力", "💪", "奴", "花奴", "🌸", "努", "努力学", "📚", "怒", "不生气", "😌"),
        "n+ü" to WordEntry("女", "小女孩", "👧", "女", "女生", "🎀", "女", "女儿", "👧", "女", "女侠", "🦸‍♀️"),
        "l+a" to WordEntry("拉", "拉手", "🤝", "啦", "来啦", "🎉", "喇", "喇叭", "🎺", "蜡", "蜡烛", "🕯️"),
        "l+e" to WordEntry("乐", "快乐", "😄", "乐", "乐了", "🎈", "乐", "乐意", "👍", "乐", "乐呵", "🎶"),
        "l+i" to WordEntry("梨", "鸭梨", "🍐", "梨", "香梨", "🍐", "礼", "礼物", "🎁", "栗", "板栗", "🌰"),
        "l+u" to WordEntry("噜", "呼噜", "😴", "炉", "火炉", "🔥", "鲁", "粗鲁", "🐻", "鹿", "小鹿", "🦌"),
        "l+ü" to WordEntry("驴", "小毛驴", "🫏", "驴", "骑驴", "🫏", "旅", "旅行", "🧳", "绿", "绿色", "💚"),
        "l+ong" to WordEntry("龙", "小恐龙", "🦕", "龙", "长龙", "🐉", "笼", "灯笼", "🏮", "弄", "弄懂", "💡"),
        "g+e" to WordEntry("歌", "唱歌", "🎤", "格", "格子", "🏁", "葛", "葛花", "🌼", "个", "一个", "1️⃣"),
        "g+u" to WordEntry("菇", "蘑菇", "🍄", "古", "古代", "🏺", "鼓", "打鼓", "🥁", "故", "故事", "📖"),
        "g+ao" to WordEntry("高", "高楼", "🏢", "糕", "蛋糕", "🎂", "搞", "搞定", "👌", "告", "告诉", "💬"),
        "g+ou" to WordEntry("沟", "小水沟", "💧", "狗", "小狗", "🐶", "狗", "小黄狗", "🐕", "够", "足够", "✅"),
        "k+e" to WordEntry("科", "科学", "🔬", "咳", "咳嗽", "😷", "可", "可爱", "🥰", "课", "上课", "🏫"),
        "k+u" to WordEntry("哭", "不哭", "😊", "苦", "苦瓜", "🥒", "苦", "辛苦", "💦", "裤", "裤子", "👖"),
        "k+ai" to WordEntry("开", "开心", "😄", "开", "开花", "🌸", "凯", "凯旋", "🏆", "慨", "慷慨", "🤝"),
        "k+ou" to WordEntry("抠", "抠图", "✂️", "口", "口红", "💄", "口", "小口", "👄", "扣", "纽扣", "🔘"),
        "h+e" to WordEntry("喝", "喝水", "💧", "河", "小河", "🏞️", "和", "和平", "🕊️", "贺", "祝贺", "🎉"),
        "h+u" to WordEntry("呼", "呼呼", "🌬️", "胡", "胡萝卜", "🥕", "虎", "小老虎", "🐯", "户", "窗户", "🪟"),
        "h+ai" to WordEntry("嗨", "嗨你好", "👋", "孩", "小孩子", "🧒", "海", "大海", "🌊", "害", "厉害", "🌟"),
        "h+ao" to WordEntry("蒿", "青蒿", "🌿", "豪", "自豪", "🏅", "好", "好朋友", "🤝", "号", "号角", "📯"),
        "h+ong" to WordEntry("轰", "轰隆", "⚡", "红", "红花", "🌹", "哄", "哄睡", "🌙", "虹", "彩虹", "🌈"),
        "j+i" to WordEntry("鸡", "小鸡", "🐤", "吉", "吉祥", "🏮", "几", "几个", "🔢", "记", "日记", "📓"),
        "j+ü" to WordEntry("居", "邻居", "🏡", "菊", "菊花", "🌼", "举", "举手", "🙋", "巨", "巨人", "🗿"),
        "j+ie" to WordEntry("街", "街道", "🛣️", "节", "节日", "🎊", "姐", "姐姐", "👧", "借", "借书", "📚"),
        "j+üe" to WordEntry("撅", "撅嘴", "😗", "绝", "绝妙", "✨", "觉", "感觉", "💭", "倔", "倔强", "🐂"),
        "j+in" to WordEntry("金", "金鱼", "🐠", "紧", "紧张", "😬", "锦", "锦鲤", "🎏", "进", "进步", "📈"),
        "j+ün" to WordEntry("军", "小海军", "⚓", "均", "均匀", "⚖️", "菌", "蘑菇菌", "🍄", "俊", "英俊", "🌟"),
        "j+ing" to WordEntry("鲸", "蓝鲸", "🐳", "景", "风景", "🏞️", "井", "水井", "🪣", "镜", "镜子", "🪞"),
        "q+i" to WordEntry("七", "七彩", "🌈", "骑", "骑马", "🏇", "起", "起立", "🧍", "气", "气球", "🎈"),
        "q+ü" to WordEntry("区", "小区", "🏘️", "渠", "水渠", "💧", "取", "拿取", "🤲", "去", "去玩", "🎡"),
        "q+iu" to WordEntry("秋", "秋天", "🍁", "球", "皮球", "⚽", "求", "请求", "🙏", "球", "地球", "🌍"),
        "q+ie" to WordEntry("切", "切瓜", "🍉", "茄", "茄子", "🍆", "且", "而且", "➕", "切", "亲切", "😊"),
        "q+üe" to WordEntry("缺", "缺一", "🧩", "瘸", "不瘸", "🚶", "却", "忘却", "💭", "雀", "孔雀", "🦚"),
        "q+ing" to WordEntry("青", "青蛙", "🐸", "晴", "晴天", "☀️", "请", "请坐", "🪑", "庆", "庆祝", "🎉"),
        "x+i" to WordEntry("西", "西瓜", "🍉", "习", "学习", "✏️", "喜", "欢喜", "😄", "戏", "游戏", "🎮"),
        "x+ü" to WordEntry("需", "需要", "💡", "徐", "徐徐风", "🍃", "许", "许多", "✨", "续", "继续", "▶️"),
        "x+ie" to WordEntry("些", "一些", "🧺", "鞋", "小鞋", "👟", "写", "写字", "✍️", "谢", "谢谢", "🙏"),
        "x+üe" to WordEntry("靴", "雨靴", "🥾", "学", "小学", "🏫", "雪", "雪人", "⛄", "血", "热血", "❤️"),
        "x+in" to WordEntry("心", "爱心", "❤️", "寻", "寻找", "🔍", "新", "新年", "🧧", "信", "写信", "✉️"),
        "x+ing" to WordEntry("星", "星星", "⭐", "行", "行走", "🚶", "醒", "醒来", "⏰", "杏", "银杏", "🍂"),
        "zh+a" to WordEntry("扎", "扎辫子", "👧", "闸", "水闸", "🌊", "眨", "眨眼", "😉", "炸", "炸鸡", "🍗"),
        "zh+e" to WordEntry("遮", "遮阳", "⛱️", "折", "折纸", "📄", "者", "作者", "✍️", "这", "这里", "📍"),
        "zh+u" to WordEntry("猪", "小猪", "🐷", "竹", "竹子", "🎋", "煮", "煮饭", "🍲", "住", "居住", "🏠"),
        "zh+ao" to WordEntry("招", "招手", "👋", "着", "着急", "⏰", "找", "找找看", "🔎", "照", "拍照", "📷"),
        "zh+ong" to WordEntry("中", "中国", "🏮", "重", "重复", "🔁", "种", "种子", "🌱", "重", "重要", "⭐"),
        "ch+a" to WordEntry("插", "插花", "💐", "茶", "喝茶", "🍵", "查", "检查", "🔍", "岔", "岔路", "🔀"),
        "ch+e" to WordEntry("车", "小汽车", "🚗", "扯", "拉扯", "🧶", "撤", "撤退", "🚩", "彻", "清澈", "💧"),
        "ch+u" to WordEntry("出", "出门", "🚪", "除", "扫除", "🧹", "楚", "清楚", "👀", "处", "到处", "🗺️"),
        "ch+ang" to WordEntry("唱", "唱歌", "🎵", "长", "长颈鹿", "🦒", "场", "操场", "🏟️", "畅", "畅快", "🌬️"),
        "ch+ong" to WordEntry("冲", "冲浪", "🏄", "虫", "小虫", "🐛", "宠", "宠物", "🐶", "充", "充满", "🔋"),
        "sh+a" to WordEntry("沙", "沙子", "🏖️", "啥", "啥呀", "❓", "傻", "傻笑", "🤭", "厦", "大厦", "🏙️"),
        "sh+e" to WordEntry("奢", "不奢", "✨", "蛇", "小蛇", "🐍", "舍", "舍不得", "🥺", "射", "发射", "🚀"),
        "sh+u" to WordEntry("书", "读书", "📚", "熟", "成熟", "🍎", "鼠", "小松鼠", "🐿️", "树", "大树", "🌳"),
        "sh+ou" to WordEntry("收", "收获", "🌾", "熟", "熟睡", "😴", "手", "小手", "✋", "兽", "小怪兽", "👾"),
        "sh+ui" to WordEntry("谁", "是谁", "❓", "谁", "有谁", "🙋", "水", "喝水", "💧", "睡", "睡觉", "🛌"),
        "sh+an" to WordEntry("山", "高山", "⛰️", "衫", "衬衫", "👔", "闪", "闪电", "⚡", "扇", "扇子", "🪭"),
        "r+e" to WordEntry("热", "热气", "♨️", "热", "热闹", "🎊", "惹", "惹人爱", "🥰", "热", "热水", "☕"),
        "r+u" to WordEntry("如", "如果", "🌈", "如", "如意", "🏮", "乳", "牛乳", "🥛", "入", "入口", "🚪"),
        "r+en" to WordEntry("人", "人们", "🧑‍🤝‍🧑", "人", "好人", "😊", "忍", "忍住", "🤐", "认", "认识", "👀"),
        "z+a" to WordEntry("扎", "包扎", "🩹", "杂", "杂技", "🎪", "咋", "咋啦", "🤔", "咂", "咂嘴", "😋"),
        "z+u" to WordEntry("租", "租车", "🚲", "足", "足球", "⚽", "祖", "祖国", "🏮", "组", "小组", "👥"),
        "z+ao" to WordEntry("糟", "糟糕", "😅", "凿", "开凿", "⛏️", "早", "早上好", "🌅", "造", "建造", "🏗️"),
        "c+a" to WordEntry("擦", "擦手", "🧻", "擦", "擦黑板", "🧽", "擦", "擦干净", "✨", "擦", "涂擦", "🎨"),
        "c+u" to WordEntry("粗", "粗细", "📏", "卒", "小卒", "♟️", "促", "促进", "🚀", "醋", "香醋", "🍶"),
        "c+ao" to WordEntry("操", "做操", "🤸", "曹", "姓曹", "📛", "草", "青草", "🌿", "糙", "不糙", "✨"),
        "s+a" to WordEntry("撒", "撒花", "🌸", "洒", "洒水", "🚿", "洒", "飘洒", "🍃", "萨", "比萨", "🍕"),
        "s+u" to WordEntry("苏", "苏醒", "🌱", "俗", "风俗", "🏮", "素", "素描", "✏️", "速", "快速", "⚡"),
        "s+an" to WordEntry("三", "三个", "3️⃣", "三", "星期三", "📅", "伞", "小花伞", "☂️", "散", "散步", "🚶"),
        "s+ong" to WordEntry("松", "松鼠", "🐿️", "怂", "不怂", "💪", "耸", "高耸", "🏔️", "送", "送礼物", "🎁")
    )

    // Invalid phonotactic rules with friendly kid/parent hints
    fun checkValidity(initial: String, final: String): Pair<Boolean, String> {
        val key = "$initial+$final"
        if (validCombos.containsKey(key)) return true to ""

        // Specific Mandarin phonotactics rules
        if (initial in listOf("j", "q", "x")) {
            if (final in listOf("a", "o", "e", "u", "ai", "ei", "ui", "ao", "ou", "an", "en", "un", "ang", "eng", "ong")) {
                return false to "$initial 只能和 i、ü 开头的韵母相拼哦，比如 i、ü、ie、üe、in、ün！"
            }
        }
        if (final in listOf("ü", "üe", "ün")) {
            if (initial !in listOf("j", "q", "x", "n", "l")) {
                return false to "韵母 $final 一般只和 j、q、x 或 n、l 相拼哦！"
            }
        }
        if (initial in listOf("b", "p", "m", "f") && final in listOf("ui", "un", "ong", "üe")) {
            return false to "双唇音 $initial 和 $final 在普通话里不能直接相拼哦！"
        }
        if (initial == "f" && final in listOf("i", "e", "ai", "ao", "ie", "iu", "in", "ing", "ü")) {
            return false to "声母 f 喜欢和 a、o、u、ei、ou、an、en 相拼，试试换个韵母吧！"
        }
        if (initial in listOf("zh", "ch", "sh", "r", "z", "c", "s") && final in listOf("i", "ie", "in", "ing", "ü", "üe", "ün")) {
            if (final == "i") {
                return false to "$initial 和 i 在一起是整体认读音节 ${initial}i，不用再拆开拼读啦！"
            }
            return false to "平/翘舌音 $initial 不能直接和 $final 相拼哦！"
        }
        if (final == "o" && initial !in listOf("b", "p", "m", "f")) {
            return false to "单韵母 o 通常只和 b、p、m、f 相拼，其他声母试试用 ou 或 uo 哦！"
        }
        if (initial in listOf("g", "k", "h") && final in listOf("i", "ie", "in", "ing", "ü", "üe", "ün")) {
            return false to "舌根音 $initial 不和 i、ü 类韵母相拼，试试 a、e、u、ao、ou、ang！"
        }
        // Fallback: allow general valid pairs even if not in featured dictionary
        val validGeneral = validPairsHeuristic(initial, final)
        return if (validGeneral) {
            true to ""
        } else {
            false to "这个组合在普通话里没有对应的汉字音节，换一个试试吧！"
        }
    }

    private fun validPairsHeuristic(initial: String, final: String): Boolean {
        val allowed = setOf(
            "b+ei", "b+ao", "b+an", "b+en", "b+ang", "b+eng", "b+ie", "b+in", "b+ing",
            "p+o", "p+ai", "p+ei", "p+ao", "p+ou", "p+an", "p+en", "p+ang", "p+eng", "p+ie", "p+in", "p+ing",
            "m+ai", "m+ei", "m+ao", "m+ou", "m+iu", "m+ie", "m+an", "m+en", "m+in", "m+ang", "m+eng", "m+ing",
            "f+ei", "f+ou", "f+an", "f+en", "f+ang", "f+eng",
            "d+ai", "d+ei", "d+ui", "d+ao", "d+ou", "d+iu", "d+ie", "d+an", "d+en", "d+ang", "d+eng", "d+ing", "d+ong",
            "t+ai", "t+ui", "t+ao", "t+ou", "t+ie", "t+an", "t+ang", "t+eng", "t+ing", "t+ong",
            "n+ai", "n+ei", "n+ao", "n+ou", "n+iu", "n+ie", "n+üe", "n+an", "n+en", "n+in", "n+ang", "n+eng", "n+ing", "n+ong",
            "l+ai", "l+ei", "l+ao", "l+ou", "l+iu", "l+ie", "l+üe", "l+an", "l+in", "l+ang", "l+eng", "l+ing", "l+ong",
            "g+ai", "g+ei", "g+ui", "g+ao", "g+ou", "g+an", "g+en", "g+un", "g+ang", "g+eng", "g+ong",
            "k+ai", "k+ei", "k+ui", "k+ao", "k+ou", "k+an", "k+en", "k+un", "k+ang", "k+eng", "k+ong",
            "h+ai", "h+ei", "h+ui", "h+ao", "h+ou", "h+an", "h+en", "h+un", "h+ang", "h+eng", "h+ong",
            "j+iu", "q+in", "x+iu",
            "zh+ai", "zh+ei", "zh+ui", "zh+ao", "zh+ou", "zh+an", "zh+en", "zh+un", "zh+ang", "zh+eng", "zh+ong",
            "ch+ai", "ch+ui", "ch+ao", "ch+ou", "ch+an", "ch+en", "ch+un", "ch+ang", "ch+eng", "ch+ong",
            "sh+ai", "sh+ei", "sh+ui", "sh+ao", "sh+ou", "sh+an", "sh+en", "sh+un", "sh+ang", "sh+eng",
            "r+ao", "r+ou", "r+un", "r+an", "r+en", "r+ang", "r+eng", "r+ong",
            "z+ai", "z+ei", "z+ui", "z+ao", "z+ou", "z+an", "z+en", "z+un", "z+ang", "z+eng", "z+ong",
            "c+ai", "c+ui", "c+ao", "c+ou", "c+an", "c+en", "c+un", "c+ang", "c+eng", "c+ong",
            "s+ai", "s+ui", "s+ao", "s+ou", "s+an", "s+en", "s+un", "s+ang", "s+eng", "s+ong"
        )
        return "$initial+$final" in allowed
    }

    fun blend(initial: String, final: String, tone: PinyinTone): BlendResult {
        val (isValid, reason) = checkValidity(initial, final)
        val toned = applyToneToSyllable(initial, final)[tone.number - 1]
        if (!isValid) {
            return BlendResult(
                initial = initial,
                final = final,
                tone = tone,
                syllableWithTone = "$initial+$final",
                sampleChar = "？",
                sampleWord = "换个韵母试试",
                emoji = "🤔",
                isValid = false,
                hintMessage = reason
            )
        }

        val entry = validCombos["$initial+$final"]
        val specialRuleHint = if (initial in listOf("j", "q", "x") && final.startsWith("ü")) {
            "小 ü 见到 $initial，摘掉墨镜行个礼！($initial + $final → $toned)"
        } else {
            "声母轻短，韵母响亮，一口气连读：$initial · $final → $toned"
        }

        if (entry != null) {
            val (ch, word, em) = when (tone) {
                PinyinTone.FIRST -> Triple(entry.char1, entry.word1, entry.e1)
                PinyinTone.SECOND -> Triple(entry.char2, entry.word2, entry.e2)
                PinyinTone.THIRD -> Triple(entry.char3, entry.word3, entry.e3)
                PinyinTone.FOURTH -> Triple(entry.char4, entry.word4, entry.e4)
            }
            return BlendResult(
                initial = initial,
                final = final,
                tone = tone,
                syllableWithTone = toned,
                sampleChar = ch,
                sampleWord = word,
                emoji = em,
                isValid = true,
                hintMessage = specialRuleHint
            )
        }

        return BlendResult(
            initial = initial,
            final = final,
            tone = tone,
            syllableWithTone = toned,
            sampleChar = toned,
            sampleWord = "标准拼读音节",
            emoji = "✨",
            isValid = true,
            hintMessage = specialRuleHint
        )
    }

    /**
     * Standard Mandarin tone-mark placement rule:
     * a > o > e > i/u/ü (with iu -> mark u, ui -> mark i).
     * Also drops umlaut on ü when preceded by j/q/x/y.
     */
    fun applyToneToSyllable(initial: String, rawFinal: String): List<String> {
        val displayFinal = if (initial in listOf("j", "q", "x", "y") && rawFinal.startsWith("ü")) {
            "u" + rawFinal.drop(1)
        } else {
            rawFinal
        }
        val targetIndex = findToneTargetIndex(displayFinal)
        if (targetIndex < 0) return List(4) { "$initial$displayFinal" }

        val targetChar = displayFinal[targetIndex]
        val marks = toneMarks[targetChar] ?: return List(4) { "$initial$displayFinal" }
        return marks.map { markedVowel ->
            initial + displayFinal.substring(0, targetIndex) + markedVowel + displayFinal.substring(targetIndex + 1)
        }
    }

    fun applyToneToWhole(syllable: String): List<String> {
        val targetIndex = when {
            syllable == "yuan" -> syllable.indexOf('a')
            syllable.startsWith("yu") -> syllable.indexOf('u').takeIf { syllable == "yu" || syllable == "yun" }
                ?: findToneTargetIndex(syllable)
            else -> findToneTargetIndex(syllable)
        }
        if (targetIndex < 0) return List(4) { syllable }
        val ch = syllable[targetIndex]
        val marks = toneMarks[ch] ?: return List(4) { syllable }
        return marks.map { m ->
            syllable.substring(0, targetIndex) + m + syllable.substring(targetIndex + 1)
        }
    }

    private fun findToneTargetIndex(s: String): Int {
        // Priority: a, o, e
        for (v in listOf('a', 'o', 'e')) {
            val idx = s.indexOf(v)
            if (idx >= 0) return idx
        }
        // Special rule: iu or ui -> mark the second vowel
        val iuIdx = s.indexOf("iu")
        if (iuIdx >= 0) return iuIdx + 1
        val uiIdx = s.indexOf("ui")
        if (uiIdx >= 0) return uiIdx + 1

        // Otherwise first i, u, or ü
        for (i in s.indices) {
            if (s[i] in listOf('i', 'u', 'ü')) return i
        }
        return -1
    }
}
