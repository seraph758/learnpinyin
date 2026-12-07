package com.example.data

import com.example.data.local.WrongPinyinEntity
import com.example.model.DailyTaskCatalog
import com.example.model.PinyinCategory
import com.example.model.PinyinItem
import com.example.model.PinyinTone
import com.example.model.QuizMode
import com.example.model.QuizQuestion

object QuizQuestionFactory {

    private val confusableSymbols = mapOf(
        "b" to listOf("p", "d", "q"),
        "p" to listOf("b", "q", "d"),
        "d" to listOf("b", "p", "t"),
        "q" to listOf("p", "b", "d"),
        "m" to listOf("n", "w", "h"),
        "n" to listOf("m", "l", "h"),
        "f" to listOf("t", "l", "j"),
        "t" to listOf("f", "d", "l"),
        "z" to listOf("zh", "c", "s"),
        "zh" to listOf("z", "ch", "sh"),
        "c" to listOf("ch", "z", "s"),
        "ch" to listOf("c", "zh", "sh"),
        "s" to listOf("sh", "c", "z"),
        "sh" to listOf("s", "ch", "zh"),
        "ei" to listOf("ie", "ai", "ui"),
        "ie" to listOf("ei", "üe", "er"),
        "ui" to listOf("iu", "ei", "ai"),
        "iu" to listOf("ui", "ou", "ao"),
        "un" to listOf("ün", "en", "in"),
        "ün" to listOf("un", "in", "an"),
        "an" to listOf("ang", "en", "in"),
        "ang" to listOf("an", "eng", "ong"),
        "en" to listOf("eng", "an", "in"),
        "eng" to listOf("en", "ang", "ing"),
        "in" to listOf("ing", "en", "un"),
        "ing" to listOf("in", "eng", "ong")
    )

    fun generateQuestions(
        allItems: List<PinyinItem>,
        mode: QuizMode,
        count: Int
    ): List<QuizQuestion> {
        return when (mode) {
            QuizMode.LISTEN_PICK -> {
                allItems.shuffled().take(count).map { target ->
                    buildListenPickQuestion(allItems, target)
                }
            }
            QuizMode.TONE_HILLS -> {
                allItems.filter { it.toneExamples.size == 4 }.shuffled().take(count).map { item ->
                    buildToneHillsQuestion(item)
                }
            }
            QuizMode.WORD_MATCH -> {
                val candidates = allItems.flatMap { item ->
                    item.toneExamples.map { ex -> item to ex }
                }.shuffled().take(count)
                candidates.map { (targetItem, targetEx) ->
                    val otherExs = allItems.filter { it.id != targetItem.id }
                        .shuffled()
                        .take(3)
                        .map { it.toneExamples.random().syllableWithTone }
                    val combined = (otherExs + targetEx.syllableWithTone).distinct().toMutableList()
                    while (combined.size < 4) {
                        val extra = allItems.random().toneExamples.random().syllableWithTone
                        if (extra !in combined) combined.add(extra)
                    }
                    combined.shuffle()
                    QuizQuestion(
                        mode = mode,
                        promptText = "“${targetEx.sampleWord}”里的“${targetEx.sampleChar}”怎么拼？",
                        spokenText = targetEx.sampleWord,
                        toneForChime = targetEx.tone,
                        emojiHint = targetEx.emoji,
                        options = combined,
                        correctIndex = combined.indexOf(targetEx.syllableWithTone),
                        explanation = "${targetEx.sampleChar}（${targetEx.sampleWord}）的拼音是 ${targetEx.syllableWithTone}",
                        targetPinyinId = targetItem.id,
                        targetPinyinSymbol = targetItem.symbol
                    )
                }
            }
            QuizMode.MNEMONIC_GUESS -> {
                allItems.shuffled().take(count).map { target ->
                    buildMnemonicGuessQuestion(allItems, target)
                }
            }
            QuizMode.BLEND_MATCH -> {
                val initialBySymbol = allItems
                    .filter { it.category == PinyinCategory.INITIALS }
                    .associateBy { it.symbol }
                val finalBySymbol = allItems
                    .filter { it.category == PinyinCategory.FINALS }
                    .associateBy { it.symbol }

                val blendPool = mutableListOf<Triple<String, String, PinyinTone>>()
                for (init in PinyinBlender.blendableInitials) {
                    for (fin in PinyinBlender.blendableFinals) {
                        val res = PinyinBlender.blend(init, fin, PinyinTone.FIRST)
                        if (res.isValid && res.sampleWord != "标准拼读音节") {
                            blendPool.add(Triple(init, fin, PinyinTone.entries.random()))
                        }
                    }
                }
                val chosen = blendPool.shuffled().take(count)
                chosen.map { (init, fin, tone) ->
                    val res = PinyinBlender.blend(init, fin, tone)
                    val askInitial = (0..1).random() == 0
                    if (askInitial) {
                        val targetItem = initialBySymbol[init] ?: allItems.firstOrNull { it.symbol == init }
                        val distractors = PinyinBlender.blendableInitials
                            .filter { it != init }
                            .shuffled()
                            .take(3)
                        val optionsList = (distractors + init).shuffled()
                        QuizQuestion(
                            mode = mode,
                            promptText = "拼读积木：___ + $fin → ${res.sampleChar}（${res.sampleWord} · ${tone.shortTitle}）",
                            spokenText = res.sampleWord,
                            toneForChime = tone,
                            emojiHint = res.emoji,
                            options = optionsList,
                            correctIndex = optionsList.indexOf(init),
                            explanation = "$init + $fin → ${res.syllableWithTone}（${res.sampleWord}）",
                            targetPinyinId = targetItem?.id ?: "",
                            targetPinyinSymbol = targetItem?.symbol ?: init
                        )
                    } else {
                        val targetItem = finalBySymbol[fin] ?: allItems.firstOrNull { it.symbol == fin }
                        val distractors = PinyinBlender.blendableFinals
                            .filter { it != fin }
                            .shuffled()
                            .take(3)
                        val optionsList = (distractors + fin).shuffled()
                        QuizQuestion(
                            mode = mode,
                            promptText = "拼读积木：$init + ___ → ${res.sampleChar}（${res.sampleWord} · ${tone.shortTitle}）",
                            spokenText = res.sampleWord,
                            toneForChime = tone,
                            emojiHint = res.emoji,
                            options = optionsList,
                            correctIndex = optionsList.indexOf(fin),
                            explanation = "$init + $fin → ${res.syllableWithTone}（${res.sampleWord}）",
                            targetPinyinId = targetItem?.id ?: "",
                            targetPinyinSymbol = targetItem?.symbol ?: fin
                        )
                    }
                }
            }
            QuizMode.ODD_ONE_OUT -> {
                val categories = PinyinCategory.entries
                (0 until count).map { idx ->
                    val majorityCat = categories[idx % categories.size]
                    val minorityCat = categories.filter { it != majorityCat }.random()
                    val majorityItems = allItems.filter { it.category == majorityCat }.shuffled().take(3)
                    val oddItem = allItems.filter { it.category == minorityCat }.random()
                    val combined = (majorityItems + oddItem).shuffled()
                    QuizQuestion(
                        mode = mode,
                        promptText = "下面 4 个拼音里，哪一个不是【${majorityCat.badge}】家族的？",
                        spokenText = "找出不是${majorityCat.badge}的拼音",
                        toneForChime = null,
                        emojiHint = "🔍",
                        options = combined.map { it.symbol },
                        correctIndex = combined.indexOf(oddItem),
                        explanation = "${oddItem.symbol} 属于【${minorityCat.badge}】（${minorityCat.title}），另外三个都是【${majorityCat.badge}】！",
                        targetPinyinId = oddItem.id,
                        targetPinyinSymbol = oddItem.symbol
                    )
                }
            }
        }
    }

    fun generateDailyMixedQuestions(
        allItems: List<PinyinItem>,
        count: Int = DailyTaskCatalog.QUESTIONS_PER_DAY
    ): List<QuizQuestion> {
        val modes = listOf(
            QuizMode.LISTEN_PICK,
            QuizMode.TONE_HILLS,
            QuizMode.WORD_MATCH,
            QuizMode.MNEMONIC_GUESS,
            QuizMode.BLEND_MATCH,
            QuizMode.ODD_ONE_OUT
        ).shuffled()

        return (0 until count).map { idx ->
            val mode = modes[idx % modes.size]
            generateQuestions(allItems, mode, count = 1).first()
        }
    }

    /**
     * Generates targeted review questions focused specifically on the user's recorded
     * wrong pinyin items, prioritizing higher mistake count and most recent errors.
     */
    fun generateWrongReviewQuestions(
        allItems: List<PinyinItem>,
        wrongRecords: List<WrongPinyinEntity>,
        maxCount: Int = 10
    ): List<QuizQuestion> {
        if (allItems.isEmpty() || wrongRecords.isEmpty() || maxCount <= 0) return emptyList()

        val itemById = allItems.associateBy { it.id }
        val sortedTargets = wrongRecords
            .sortedWith(
                compareByDescending<WrongPinyinEntity> { it.wrongCount }
                    .thenByDescending { it.lastWrongAt }
            )
            .mapNotNull { record ->
                val item = itemById[record.pinyinId] ?: return@mapNotNull null
                record to item
            }
            .take(maxCount)

        return sortedTargets.mapIndexed { idx, (record, item) ->
            val preferredMode = runCatching { QuizMode.valueOf(record.lastModeName) }.getOrNull()
            val candidateModes = buildList {
                add(QuizMode.LISTEN_PICK)
                add(QuizMode.MNEMONIC_GUESS)
                if (item.toneExamples.isNotEmpty()) add(QuizMode.WORD_MATCH)
                if (item.toneExamples.size == 4) add(QuizMode.TONE_HILLS)
            }
            val chosenMode = if (preferredMode in candidateModes) {
                preferredMode!!
            } else {
                candidateModes[idx % candidateModes.size]
            }
            buildTargetedQuestion(allItems, item, chosenMode)
        }
    }

    private fun buildTargetedQuestion(
        allItems: List<PinyinItem>,
        target: PinyinItem,
        mode: QuizMode
    ): QuizQuestion = when (mode) {
        QuizMode.LISTEN_PICK -> buildListenPickQuestion(allItems, target)
        QuizMode.TONE_HILLS -> if (target.toneExamples.size == 4) {
            buildToneHillsQuestion(target)
        } else {
            buildListenPickQuestion(allItems, target)
        }
        QuizMode.WORD_MATCH -> if (target.toneExamples.isNotEmpty()) {
            buildWordMatchQuestion(allItems, target)
        } else {
            buildListenPickQuestion(allItems, target)
        }
        QuizMode.MNEMONIC_GUESS -> buildMnemonicGuessQuestion(allItems, target)
        QuizMode.BLEND_MATCH, QuizMode.ODD_ONE_OUT -> buildListenPickQuestion(allItems, target)
    }

    private fun buildListenPickQuestion(
        allItems: List<PinyinItem>,
        target: PinyinItem
    ): QuizQuestion {
        val preferred = confusableSymbols[target.symbol].orEmpty()
            .mapNotNull { sym -> allItems.firstOrNull { it.symbol == sym && it.id != target.id } }
            .take(2)
        val extra = allItems
            .filter { it.id != target.id && it.id !in preferred.map { p -> p.id } }
            .shuffled()
            .take(3 - preferred.size)
        val optionsList = (preferred + extra + target).distinctBy { it.id }.shuffled()
        return QuizQuestion(
            mode = QuizMode.LISTEN_PICK,
            promptText = "仔细听一听，下面哪一个是它的拼音？",
            spokenText = target.spokenSyllable,
            toneForChime = null,
            emojiHint = target.emoji,
            options = optionsList.map { it.symbol },
            correctIndex = optionsList.indexOf(target),
            explanation = "${target.symbol} — ${target.mnemonic}",
            targetPinyinId = target.id,
            targetPinyinSymbol = target.symbol
        )
    }

    private fun buildToneHillsQuestion(item: PinyinItem): QuizQuestion {
        val targetTone = PinyinTone.entries.random()
        val example = item.toneExamples.first { it.tone == targetTone }
        val optionsList = item.toneExamples.map { "${it.syllableWithTone} (${it.tone.shortTitle})" }
        val correctIdx = item.toneExamples.indexOfFirst { it.tone == targetTone }
        return QuizQuestion(
            mode = QuizMode.TONE_HILLS,
            promptText = "听听“${example.sampleWord}”的声调，选对小山坡！",
            spokenText = example.sampleChar,
            toneForChime = targetTone,
            emojiHint = example.emoji,
            options = optionsList,
            correctIndex = correctIdx,
            explanation = "${example.syllableWithTone} 是${targetTone.title}（${targetTone.pitchRule}）：${example.sampleWord}",
            targetPinyinId = item.id,
            targetPinyinSymbol = item.symbol
        )
    }

    private fun buildWordMatchQuestion(
        allItems: List<PinyinItem>,
        targetItem: PinyinItem
    ): QuizQuestion {
        val targetEx = targetItem.toneExamples.random()
        val combined = mutableListOf(targetEx.syllableWithTone)
        val others = allItems.filter { it.id != targetItem.id }.shuffled()
        for (other in others) {
            if (combined.size >= 4) break
            val candidate = other.toneExamples.randomOrNull()?.syllableWithTone ?: continue
            if (candidate !in combined) combined.add(candidate)
        }
        combined.shuffle()
        return QuizQuestion(
            mode = QuizMode.WORD_MATCH,
            promptText = "“${targetEx.sampleWord}”里的“${targetEx.sampleChar}”怎么拼？",
            spokenText = targetEx.sampleWord,
            toneForChime = targetEx.tone,
            emojiHint = targetEx.emoji,
            options = combined,
            correctIndex = combined.indexOf(targetEx.syllableWithTone),
            explanation = "${targetEx.sampleChar}（${targetEx.sampleWord}）的拼音是 ${targetEx.syllableWithTone}",
            targetPinyinId = targetItem.id,
            targetPinyinSymbol = targetItem.symbol
        )
    }

    private fun buildMnemonicGuessQuestion(
        allItems: List<PinyinItem>,
        target: PinyinItem
    ): QuizQuestion {
        val maskedMnemonic = target.mnemonic.replace(target.symbol, "___")
        val preferred = confusableSymbols[target.symbol].orEmpty()
            .filter { it != target.symbol }
            .take(3)
        val remainingNeeded = 3 - preferred.size
        val extra = allItems.filter { it.symbol != target.symbol && it.symbol !in preferred }
            .shuffled()
            .take(remainingNeeded)
            .map { it.symbol }
        val optionsList = (preferred + extra + target.symbol).distinct().take(4).let { list ->
            if (target.symbol in list) list.shuffled() else (list.take(3) + target.symbol).shuffled()
        }
        return QuizQuestion(
            mode = QuizMode.MNEMONIC_GUESS,
            promptText = "口诀猜一猜：“$maskedMnemonic”",
            spokenText = target.sampleWord,
            toneForChime = null,
            emojiHint = target.emoji,
            options = optionsList,
            correctIndex = optionsList.indexOf(target.symbol),
            explanation = "${target.symbol}：${target.mnemonic}（${target.sampleWord}）",
            targetPinyinId = target.id,
            targetPinyinSymbol = target.symbol
        )
    }
}
