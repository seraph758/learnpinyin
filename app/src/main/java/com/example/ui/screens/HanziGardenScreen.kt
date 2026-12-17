package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BasicStrokesAndRadicalsData
import com.example.model.BasicStrokeItem
import com.example.model.HanziGardenTab
import com.example.model.HanziItem
import com.example.model.HanziUnit
import com.example.model.PinyinTone
import com.example.model.RadicalItem
import com.example.ui.PinyinUiState
import com.example.ui.components.AnimatedHanziStrokeCard
import com.example.ui.components.AutoFitSingleLineText
import com.example.ui.components.GuidedHanziTracingPad
import com.example.ui.components.StarBadgePill
import com.example.ui.components.adaptiveCardTint
import com.example.ui.components.isDarkPalette
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.BerryPlumContainer
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldContainer
import com.example.ui.theme.PrimaryCoral
import com.example.ui.theme.PrimaryPeachContainer
import com.example.ui.theme.SecondaryMint
import com.example.ui.theme.SecondaryMintContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TertiarySky
import com.example.ui.theme.TertiarySkyContainer

private val HanziCardShape24 = RoundedCornerShape(24.dp)
private val HanziInnerShape16 = RoundedCornerShape(16.dp)

@Composable
fun HanziGardenScreen(
    uiState: PinyinUiState,
    availableWidth: Dp,
    onSelectUnit: (HanziUnit?) -> Unit,
    onOpenHanziDetail: (HanziItem) -> Unit,
    onSpeakHanzi: (HanziItem) -> Unit,
    onSpeakBasicStroke: (BasicStrokeItem) -> Unit,
    onSpeakRadical: (RadicalItem) -> Unit,
    onSpeakCoachPhrase: (String, PinyinTone?) -> Unit,
    onCompleteBasicStrokeTracing: (String) -> Unit,
    onTracingRejected: () -> Unit,
    onRewardGameStars: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(HanziGardenTab.BASICS) }
    val isTablet = availableWidth >= 680.dp
    val listState = rememberLazyListState()
    val basicStrokes = remember { BasicStrokesAndRadicalsData.basicStrokes }
    val radicals = remember { BasicStrokesAndRadicalsData.radicals }

    var selectedStrokeId by remember { mutableStateOf(basicStrokes.first().id) }
    val activeStroke = remember(selectedStrokeId) {
        basicStrokes.firstOrNull { it.id == selectedStrokeId } ?: basicStrokes.first()
    }

    val filteredHanzi = remember(uiState.allHanziItems, uiState.selectedHanziUnit) {
        val unit = uiState.selectedHanziUnit
        if (unit == null) uiState.allHanziItems else uiState.allHanziItems.filter { it.unit == unit }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = if (isTablet) 28.dp else 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "hanzi_header", contentType = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp)
                ) {
                    AutoFitSingleLineText(
                        text = "✍️ 小学识字启蒙",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.fillMaxWidth()
                    )
                    AutoFitSingleLineText(
                        text = "已掌握 ${uiState.hanziMasteredCount}/${uiState.allHanziItems.size} 个汉字 · 先练笔画部首再写字",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                StarBadgePill(stars = uiState.stats.totalStars)
            }
        }

        item(key = "hanzi_tabs", contentType = "tabs") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f), CircleShape)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HanziGardenTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable { activeTab = tab }
                            .testTag("hanzi_tab_${tab.name.lowercase()}"),
                        shape = CircleShape,
                        color = if (selected) PrimaryCoral else Color.Transparent
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                        ) {
                            AutoFitSingleLineText(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        when (activeTab) {
            HanziGardenTab.BASICS -> {
                item(key = "basics_strokes_card", contentType = "stroke_trainer") {
                    BasicStrokesTrainerCard(
                        basicStrokes = basicStrokes,
                        activeStroke = activeStroke,
                        tracingCount = uiState.hanziProgressMap[activeStroke.id]?.tracingCount ?: 0,
                        onSelectStroke = { stroke ->
                            selectedStrokeId = stroke.id
                            onSpeakBasicStroke(stroke)
                        },
                        onSpeakStroke = { onSpeakBasicStroke(activeStroke) },
                        onCompleteTracing = { onCompleteBasicStrokeTracing(activeStroke.id) },
                        onValidationFailed = onTracingRejected
                    )
                }

                item(key = "radicals_header", contentType = "section_title") {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "🪄 常见偏旁部首魔法馆",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "认识偏旁就像拿到识字钥匙，点一点听小雪讲故事！",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (isTablet) {
                    val rows = radicals.chunked(2)
                    items(
                        count = rows.size,
                        key = { idx -> "radical_row_${rows[idx].first().id}" },
                        contentType = { "radical_row" }
                    ) { idx ->
                        val pair = rows[idx]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { radical ->
                                RadicalMuseumCard(
                                    radical = radical,
                                    onClick = { onSpeakRadical(radical) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                } else {
                    items(
                        items = radicals,
                        key = { it.id },
                        contentType = { "radical_card" }
                    ) { radical ->
                        RadicalMuseumCard(
                            radical = radical,
                            onClick = { onSpeakRadical(radical) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            HanziGardenTab.CHARACTERS -> {
                item(key = "hanzi_unit_filters", contentType = "filters") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UnitFilterPill(
                            label = "全部 (${uiState.allHanziItems.size})",
                            selected = uiState.selectedHanziUnit == null,
                            onClick = { onSelectUnit(null) }
                        )
                        HanziUnit.entries.forEach { unit ->
                            UnitFilterPill(
                                label = unit.badge,
                                selected = uiState.selectedHanziUnit == unit,
                                onClick = { onSelectUnit(unit) }
                            )
                        }
                    }
                }

                val cols = if (availableWidth >= 880.dp) 3 else 2
                val rows = filteredHanzi.chunked(cols)
                items(
                    count = rows.size,
                    key = { idx -> "hz_row_${rows[idx].first().id}" },
                    contentType = { "hanzi_grid_row" }
                ) { rowIdx ->
                    val rowItems = rows[rowIdx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { item ->
                            val prog = uiState.hanziProgressMap[item.id]
                            HanziGridCard(
                                item = item,
                                isMastered = prog?.isMastered == true,
                                tracingCount = prog?.tracingCount ?: 0,
                                onSpeak = { onSpeakHanzi(item) },
                                onOpenDetail = { onOpenHanziDetail(item) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(cols - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            HanziGardenTab.FUN_GAMES -> {
                item(key = "hanzi_fun_games", contentType = "fun_games") {
                    HanziFunGamesSection(
                        hanziItems = uiState.allHanziItems,
                        onSpeakPhrase = onSpeakCoachPhrase,
                        onRewardStars = onRewardGameStars,
                        onPlayTryAgain = onTracingRejected
                    )
                }
            }
        }

        item(key = "hanzi_bottom_spacer", contentType = "spacer") {
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun BasicStrokesTrainerCard(
    basicStrokes: List<BasicStrokeItem>,
    activeStroke: BasicStrokeItem,
    tracingCount: Int,
    onSelectStroke: (BasicStrokeItem) -> Unit,
    onSpeakStroke: () -> Unit,
    onCompleteTracing: () -> Unit,
    onValidationFailed: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = HanziCardShape24,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.6.dp, SecondaryMint.copy(alpha = 0.42f))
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Brush, contentDescription = null, tint = SecondaryMint)
                    AutoFitSingleLineText(
                        text = "✏️ 起步基本笔画训练营",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onSpeakStroke,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "听笔画教练讲解",
                        tint = SecondaryMint
                    )
                }
            }

            // Selector strip of 12 basic strokes
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                basicStrokes.forEach { stroke ->
                    val isSel = stroke.id == activeStroke.id
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(HanziInnerShape16)
                            .clickable { onSelectStroke(stroke) }
                            .testTag("basic_stroke_pill_${stroke.id}"),
                        shape = HanziInnerShape16,
                        color = if (isSel) SecondaryMint else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(
                            1.2.dp,
                            if (isSel) SecondaryMint else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stroke.glyph,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stroke.guide.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = adaptiveCardTint(SecondaryMintContainer, SecondaryMint, 0.2f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${activeStroke.name} · 例字：${activeStroke.exampleChars.joinToString("、")}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "口诀：${activeStroke.mnemonic}。${activeStroke.directionTip}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedHanziStrokeCard(
                character = activeStroke.id,
                strokes = listOf(activeStroke.guide),
                accentColor = SecondaryMint,
                onSpeakStroke = { _, _ -> onSpeakStroke() }
            )

            GuidedHanziTracingPad(
                padKey = "basic_${activeStroke.id}",
                strokes = listOf(activeStroke.guide),
                accentColor = SecondaryMint,
                tracingCount = tracingCount,
                onCompleteAll = onCompleteTracing,
                onValidationFailed = onValidationFailed
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RadicalMuseumCard(
    radical: RadicalItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = adaptiveCardTint(HoneyGoldContainer.copy(alpha = 0.65f), HoneyGold, 0.18f)
    Surface(
        modifier = modifier
            .clip(HanziCardShape24)
            .clickable(onClick = onClick)
            .testTag("radical_card_${radical.id}"),
        shape = HanziCardShape24,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, HoneyGold.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .background(bg, HanziInnerShape16)
                    .border(1.2.dp, HoneyGold.copy(alpha = 0.5f), HanziInnerShape16),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = radical.symbol,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkPalette()) HoneyGold else Color(0xFFB45309)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${radical.emoji} ${radical.name}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = CircleShape,
                        color = adaptiveCardTint(TertiarySkyContainer, TertiarySky, 0.2f)
                    ) {
                        Text(
                            text = radical.positionTip,
                            style = MaterialTheme.typography.labelSmall,
                            color = TertiarySky,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = radical.meaning,
                    style = MaterialTheme.typography.bodySmall,
                    color = PrimaryCoral,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = radical.story,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    radical.sampleWords.forEach { word ->
                        Box(
                            modifier = Modifier
                                .background(bg, CircleShape)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = word,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = "听${radical.name}讲解",
                tint = HoneyGold,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun HanziGridCard(
    item: HanziItem,
    isMastered: Boolean,
    tracingCount: Int,
    onSpeak: () -> Unit,
    onOpenDetail: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = when (item.unit) {
        HanziUnit.UNIT_HEAVEN_EARTH -> PrimaryCoral
        HanziUnit.UNIT_BODY_SENSES -> SecondaryMint
        HanziUnit.UNIT_NATURE_SEASONS -> TertiarySky
        HanziUnit.UNIT_FAMILY_LIFE -> BerryPlum
    }
    val container = when (item.unit) {
        HanziUnit.UNIT_HEAVEN_EARTH -> PrimaryPeachContainer
        HanziUnit.UNIT_BODY_SENSES -> SecondaryMintContainer
        HanziUnit.UNIT_NATURE_SEASONS -> TertiarySkyContainer
        HanziUnit.UNIT_FAMILY_LIFE -> BerryPlumContainer
    }

    Surface(
        modifier = modifier
            .clip(HanziCardShape24)
            .clickable(onClick = onOpenDetail)
            .testTag("hanzi_card_${item.id}"),
        shape = HanziCardShape24,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isMastered) 2.dp else 1.4.dp,
            color = if (isMastered) SuccessGreen else accent.copy(alpha = 0.35f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(adaptiveCardTint(container, accent, 0.22f), CircleShape)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${item.radicalName} · ${item.strokeCount}画",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                }
                if (isMastered) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "已掌握",
                        tint = SuccessGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = item.pinyin,
                        style = MaterialTheme.typography.labelLarge,
                        color = accent
                    )
                    Text(
                        text = item.character,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = item.emoji, fontSize = 26.sp)
                    IconButton(
                        onClick = onSpeak,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "读 ${item.character}",
                            tint = accent
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.words.firstOrNull().orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (tracingCount > 0) {
                    Text(
                        text = "练 $tracingCount 次",
                        style = MaterialTheme.typography.labelSmall,
                        color = SecondaryMint
                    )
                }
            }
        }
    }
}

@Composable
private fun UnitFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = if (selected) PrimaryCoral else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, if (selected) PrimaryCoral else MaterialTheme.colorScheme.outline)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
