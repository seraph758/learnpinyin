package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BasicStrokesAndRadicalsData
import com.example.model.HanziGameType
import com.example.model.HanziItem
import com.example.model.PinyinTone
import com.example.model.RadicalCombineRecipe
import com.example.ui.components.AutoFitSingleLineText
import com.example.ui.components.DictationBlankPad
import com.example.ui.components.StrokeRevealGridCanvas
import com.example.ui.components.adaptiveCardTint
import com.example.ui.components.isDarkPalette
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.BerryPlumContainer
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.ErrorRoseContainer
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldContainer
import com.example.ui.theme.PrimaryCoral
import com.example.ui.theme.PrimaryPeachContainer
import com.example.ui.theme.SecondaryMint
import com.example.ui.theme.SecondaryMintContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.theme.TertiarySky
import com.example.ui.theme.TertiarySkyContainer

private val GameCardShape = RoundedCornerShape(26.dp)
private val TileShape18 = RoundedCornerShape(18.dp)

@Composable
fun HanziFunGamesSection(
    hanziItems: List<HanziItem>,
    onSpeakPhrase: (String, PinyinTone?) -> Unit,
    onRewardStars: (Int) -> Unit,
    onPlayTryAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeGame by remember { mutableStateOf<HanziGameType?>(null) }

    if (activeGame != null) {
        BackHandler { activeGame = null }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (activeGame == null) {
            GameSelectionGrid(
                onSelectGame = { activeGame = it }
            )
        } else {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { activeGame = null }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "返回练习列表",
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "换其他趣味练习",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            when (activeGame!!) {
                HanziGameType.RADICAL_BUILDER -> RadicalBuilderGame(
                    onSpeakPhrase = onSpeakPhrase,
                    onRewardStars = onRewardStars,
                    onPlayTryAgain = onPlayTryAgain
                )
                HanziGameType.BUBBLE_CATCH -> BubbleCatchHanziGame(
                    hanziItems = hanziItems,
                    onSpeakPhrase = onSpeakPhrase,
                    onRewardStars = onRewardStars,
                    onPlayTryAgain = onPlayTryAgain
                )
                HanziGameType.STROKE_ORDER_PUZZLE -> StrokeOrderPuzzleGame(
                    hanziItems = hanziItems,
                    onSpeakPhrase = onSpeakPhrase,
                    onRewardStars = onRewardStars,
                    onPlayTryAgain = onPlayTryAgain
                )
                HanziGameType.VOICE_DICTATION_PAD -> VoiceDictationGame(
                    hanziItems = hanziItems,
                    onSpeakPhrase = onSpeakPhrase,
                    onRewardStars = onRewardStars
                )
            }
        }
    }
}

@Composable
private fun GameSelectionGrid(
    onSelectGame: (HanziGameType) -> Unit
) {
    val entries = remember {
        listOf(
            Triple(HanziGameType.RADICAL_BUILDER, Icons.Rounded.Extension, PrimaryCoral to PrimaryPeachContainer),
            Triple(HanziGameType.BUBBLE_CATCH, Icons.Rounded.Hearing, TertiarySky to TertiarySkyContainer),
            Triple(HanziGameType.STROKE_ORDER_PUZZLE, Icons.Rounded.Sort, SecondaryMint to SecondaryMintContainer),
            Triple(HanziGameType.VOICE_DICTATION_PAD, Icons.Rounded.TouchApp, BerryPlum to BerryPlumContainer)
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        entries.forEach { (type, icon, colors) ->
            val (accent, container) = colors
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(GameCardShape)
                    .background(MaterialTheme.colorScheme.surface, GameCardShape)
                    .border(1.6.dp, accent.copy(alpha = 0.38f), GameCardShape)
                    .clickable { onSelectGame(type) }
                    .padding(16.dp)
                    .testTag("hanzi_game_${type.name.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(adaptiveCardTint(container, accent, 0.24f), TileShape18),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = type.title,
                        tint = accent,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = CircleShape,
                        color = adaptiveCardTint(container, accent, 0.22f)
                    ) {
                        Text(
                            text = type.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    AutoFitSingleLineText(
                        text = type.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                    AutoFitSingleLineText(
                        text = type.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RadicalBuilderGame(
    onSpeakPhrase: (String, PinyinTone?) -> Unit,
    onRewardStars: (Int) -> Unit,
    onPlayTryAgain: () -> Unit
) {
    val recipes = remember { BasicStrokesAndRadicalsData.combineRecipes }
    val leftParts = remember { recipes.map { it.leftPart }.distinct() }
    val rightParts = remember { recipes.map { it.rightPart }.distinct() }

    var selectedLeft by remember { mutableStateOf(recipes.first().leftPart) }
    var selectedRight by remember { mutableStateOf(recipes.first().rightPart) }
    val discoveredIds = remember { mutableStateListOf<String>() }
    var lastMatched by remember { mutableStateOf<RadicalCombineRecipe?>(recipes.first()) }
    var mismatchMessage by remember { mutableStateOf<String?>(null) }

    fun tryCombine(left: String, right: String) {
        val match = recipes.firstOrNull { it.leftPart == left && it.rightPart == right }
        if (match != null) {
            lastMatched = match
            mismatchMessage = null
            if (match.id !in discoveredIds) {
                discoveredIds.add(match.id)
                onRewardStars(1)
            }
            onSpeakPhrase("${match.resultChar}，${match.resultWord}。${match.funExplanation}", match.tone)
        } else {
            lastMatched = null
            val targetHint = recipes.firstOrNull { it.leftPart == left }
            mismatchMessage = if (targetHint != null) {
                "【$left】和【$right】暂不搭档，试试【$left】搭配【${targetHint.rightPart}】变成“${targetHint.resultChar}”吧！"
            } else {
                "换一个好朋友搭配看看，说不定能变出神奇汉字！"
            }
            onPlayTryAgain()
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = GameCardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.6.dp, PrimaryCoral.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AutoFitSingleLineText(
                    text = "🧩 偏旁合合乐",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = CircleShape,
                    color = adaptiveCardTint(HoneyGoldContainer, HoneyGold, 0.22f)
                ) {
                    Text(
                        text = "已合成 ${discoveredIds.size}/${recipes.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isDarkPalette()) HoneyGold else Color(0xFF92400E),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Formula stage
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = adaptiveCardTint(PrimaryPeachContainer, PrimaryCoral, 0.18f),
                border = BorderStroke(1.5.dp, PrimaryCoral.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PartBoxTile(text = selectedLeft, accent = PrimaryCoral)
                        Text("+", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = PrimaryCoral)
                        PartBoxTile(text = selectedRight, accent = TertiarySky)
                        Text("=", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = PrimaryCoral)
                        PartBoxTile(
                            text = lastMatched?.resultChar ?: "?",
                            accent = if (lastMatched != null) SuccessGreen else HoneyGold,
                            filled = lastMatched != null
                        )
                    }

                    val matched = lastMatched
                    if (matched != null) {
                        Text(
                            text = "${matched.emoji} ${matched.resultChar} (${matched.resultPinyin}) · ${matched.resultWord}",
                            style = MaterialTheme.typography.titleMedium,
                            color = SuccessGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = matched.funExplanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    } else if (mismatchMessage != null) {
                        Text(
                            text = mismatchMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorRose,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Text(
                text = "1. 先点一个左偏旁",
                style = MaterialTheme.typography.labelLarge,
                color = PrimaryCoral
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                leftParts.forEach { part ->
                    val isSel = selectedLeft == part
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSel) PrimaryCoral else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable {
                                selectedLeft = part
                                tryCombine(part, selectedRight)
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = part,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Text(
                text = "2. 再点一个右伙伴",
                style = MaterialTheme.typography.labelLarge,
                color = TertiarySky
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rightParts.forEach { part ->
                    val isSel = selectedRight == part
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSel) TertiarySky else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable {
                                selectedRight = part
                                tryCombine(selectedLeft, part)
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = part,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PartBoxTile(text: String, accent: Color, filled: Boolean = false) {
    Box(
        modifier = Modifier
            .size(58.dp)
            .clip(TileShape18)
            .background(if (filled) accent else MaterialTheme.colorScheme.surface, TileShape18)
            .border(2.dp, accent, TileShape18),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = if (filled) Color.White else accent
        )
    }
}

@Composable
private fun BubbleCatchHanziGame(
    hanziItems: List<HanziItem>,
    onSpeakPhrase: (String, PinyinTone?) -> Unit,
    onRewardStars: (Int) -> Unit,
    onPlayTryAgain: () -> Unit
) {
    var roundSeed by remember { mutableIntStateOf(0) }
    var caughtCount by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var roundResolved by remember { mutableStateOf(false) }
    var pickedWrongId by remember { mutableStateOf<String?>(null) }

    val roundPool = remember(roundSeed, hanziItems) {
        val chosen = hanziItems.shuffled().take(6)
        chosen
    }
    val target = remember(roundPool) { roundPool.first() }
    val displayBubbles = remember(roundPool) { roundPool.shuffled() }

    LaunchedEffect(roundSeed) {
        onSpeakPhrase("请抓出汉字：${target.character}，${target.words.firstOrNull().orEmpty()}的${target.character}！", target.tone)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = GameCardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.6.dp, TertiarySky.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AutoFitSingleLineText(
                    text = "🫧 听音抓汉字",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Surface(shape = CircleShape, color = adaptiveCardTint(TertiarySkyContainer, TertiarySky, 0.22f)) {
                    Text(
                        text = "连对 $streak · 已抓 $caughtCount",
                        style = MaterialTheme.typography.labelMedium,
                        color = TertiarySky,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = adaptiveCardTint(TertiarySkyContainer, TertiarySky, 0.18f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "听声音提示，找出“${target.pinyin}”对应的汉字：",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${target.emoji} 提示词语：${target.words.firstOrNull()?.replace(target.character, "（  ）") ?: ""}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = {
                            onSpeakPhrase("${target.character}，${target.words.firstOrNull().orEmpty()}", target.tone)
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "再听一遍",
                            tint = TertiarySky
                        )
                    }
                }
            }

            val rows = displayBubbles.chunked(3)
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { item ->
                        val isTarget = item.id == target.id
                        val isWrong = pickedWrongId == item.id
                        val bg = when {
                            roundResolved && isTarget -> SuccessGreenContainer
                            isWrong -> ErrorRoseContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        }
                        val borderCol = when {
                            roundResolved && isTarget -> SuccessGreen
                            isWrong -> ErrorRose
                            else -> TertiarySky.copy(alpha = 0.45f)
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(86.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable(enabled = !roundResolved) {
                                    if (isTarget) {
                                        roundResolved = true
                                        caughtCount++
                                        streak++
                                        onRewardStars(1)
                                        onSpeakPhrase("抓对啦！${target.character}，${target.words.firstOrNull().orEmpty()}", target.tone)
                                    } else {
                                        pickedWrongId = item.id
                                        streak = 0
                                        onPlayTryAgain()
                                    }
                                },
                            shape = RoundedCornerShape(22.dp),
                            color = bg,
                            border = BorderStroke(2.dp, borderCol)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = item.character,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = roundResolved) {
                Button(
                    onClick = {
                        roundResolved = false
                        pickedWrongId = null
                        roundSeed++
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .height(48.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                ) {
                    AutoFitSingleLineText("太棒了 +1★！抓下一个汉字")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StrokeOrderPuzzleGame(
    hanziItems: List<HanziItem>,
    onSpeakPhrase: (String, PinyinTone?) -> Unit,
    onRewardStars: (Int) -> Unit,
    onPlayTryAgain: () -> Unit
) {
    val puzzlePool = remember(hanziItems) {
        hanziItems.filter { it.strokeCount in 3..6 }.ifEmpty { hanziItems }
    }
    var puzzleIdx by remember { mutableIntStateOf(0) }
    val target = puzzlePool[puzzleIdx % puzzlePool.size]
    val shuffledOrder = remember(target.id, puzzleIdx) {
        target.strokes.mapIndexed { idx, guide -> idx to guide }.shuffled()
    }
    var revealedCount by remember(target.id, puzzleIdx) { mutableIntStateOf(0) }
    var mistakeHint by remember(target.id, puzzleIdx) { mutableStateOf<String?>(null) }

    val completed = revealedCount >= target.strokes.size

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = GameCardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.6.dp, SecondaryMint.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AutoFitSingleLineText(
                    text = "🪜 笔顺排排坐：${target.character} (${target.pinyin})",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { onSpeakPhrase(target.voiceCoachScript, target.tone) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "听笔顺提示", tint = SecondaryMint)
                }
            }

            StrokeRevealGridCanvas(
                strokes = target.strokes,
                revealedCount = revealedCount,
                accentColor = SecondaryMint,
                showFaintFullTemplate = true,
                modifier = Modifier
                    .widthIn(max = 200.dp)
                    .fillMaxWidth(0.56f)
            )

            Text(
                text = if (completed) {
                    "🎉 全对啦！${target.character} 的 ${target.strokeCount} 笔全都排整齐了！"
                } else {
                    "请按正确笔顺依次点击第 ${revealedCount + 1} 笔（共 ${target.strokeCount} 笔）"
                },
                style = MaterialTheme.typography.titleSmall,
                color = if (completed) SuccessGreen else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            if (mistakeHint != null) {
                Text(
                    text = mistakeHint.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = ErrorRose,
                    textAlign = TextAlign.Center
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                shuffledOrder.forEach { (origIdx, guide) ->
                    val alreadyPlaced = origIdx < revealedCount
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !alreadyPlaced && !completed) {
                                // Accept exact index OR any stroke matching same stroke name at current step
                                val expectedName = target.strokes[revealedCount].name
                                if (origIdx == revealedCount || guide.name == expectedName) {
                                    revealedCount++
                                    mistakeHint = null
                                    if (revealedCount >= target.strokes.size) {
                                        onRewardStars(1)
                                        onSpeakPhrase("太厉害啦！${target.character} 笔顺全部答对！", target.tone)
                                    } else {
                                        onSpeakPhrase("第${revealedCount}笔，${expectedName}！", null)
                                    }
                                } else {
                                    mistakeHint = "先想想：第 ${revealedCount + 1} 笔应该写“$expectedName”哦！"
                                    onPlayTryAgain()
                                }
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = if (alreadyPlaced) {
                            SuccessGreenContainer
                        } else {
                            adaptiveCardTint(SecondaryMintContainer, SecondaryMint, 0.2f)
                        },
                        border = BorderStroke(
                            1.4.dp,
                            if (alreadyPlaced) SuccessGreen else SecondaryMint.copy(alpha = 0.55f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (alreadyPlaced) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = guide.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (alreadyPlaced) SuccessGreen else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (completed) {
                Button(
                    onClick = { puzzleIdx++ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .height(48.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryMint)
                ) {
                    Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    AutoFitSingleLineText("挑战下一个汉字 +1★")
                }
            }
        }
    }
}

@Composable
private fun VoiceDictationGame(
    hanziItems: List<HanziItem>,
    onSpeakPhrase: (String, PinyinTone?) -> Unit,
    onRewardStars: (Int) -> Unit
) {
    var index by remember { mutableIntStateOf(0) }
    val pool = remember(hanziItems) { hanziItems.shuffled() }
    val target = pool[index % pool.size]
    var showAnswer by remember(target.id, index) { mutableStateOf(false) }
    var checkedIn by remember(target.id, index) { mutableStateOf(false) }

    LaunchedEffect(target.id, index) {
        onSpeakPhrase(
            "语音小听写！请写出：${target.words.firstOrNull().orEmpty()} 的 ${target.character}，一共有${target.strokeCount}画。",
            target.tone
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = GameCardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.6.dp, BerryPlum.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AutoFitSingleLineText(
                    text = "🎙️ 语音听写画板",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = {
                        onSpeakPhrase(
                            "${target.words.firstOrNull().orEmpty()}的${target.character}，${target.strokeCount}画",
                            target.tone
                        )
                    },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                    shape = CircleShape
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("重报一遍")
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = adaptiveCardTint(BerryPlumContainer, BerryPlum, 0.18f)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${target.emoji} 听写词：${target.words.firstOrNull()?.replace(target.character, "（  ）") ?: ""} · 拼音 ${target.pinyin} · 共 ${target.strokeCount} 画",
                        style = MaterialTheme.typography.titleSmall,
                        color = BerryPlum,
                        textAlign = TextAlign.Center
                    )
                    if (showAnswer) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "正确答案：${target.character}（${target.words.joinToString(" / ")}）",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryCoral,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            DictationBlankPad(
                targetKey = "${target.id}_$index",
                strokes = target.strokes,
                accentColor = BerryPlum,
                showAnswerOverlay = showAnswer,
                onToggleAnswerOverlay = { showAnswer = !showAnswer }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { index++ },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(48.dp),
                    shape = CircleShape
                ) {
                    AutoFitSingleLineText("换一个字")
                }
                Button(
                    onClick = {
                        if (!checkedIn) {
                            checkedIn = true
                            showAnswer = true
                            onRewardStars(1)
                            onSpeakPhrase("写得真认真！这是${target.character}，${target.words.firstOrNull().orEmpty()}", target.tone)
                        } else {
                            index++
                        }
                    },
                    modifier = Modifier
                        .weight(1.3f)
                        .minimumInteractiveComponentSize()
                        .height(48.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (checkedIn) SecondaryMint else PrimaryCoral
                    )
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    AutoFitSingleLineText(if (checkedIn) "下一题听写" else "对照自检 +1★")
                }
            }
        }
    }
}
