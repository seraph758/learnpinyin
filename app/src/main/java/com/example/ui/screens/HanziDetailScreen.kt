package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HanziItem
import com.example.model.HanziUnit
import com.example.model.PinyinTone
import com.example.model.VoiceCoachMode
import com.example.ui.PinyinUiState
import com.example.ui.components.AnimatedHanziStrokeCard
import com.example.ui.components.AutoFitSingleLineText
import com.example.ui.components.GuidedHanziTracingPad
import com.example.ui.components.SoundButton
import com.example.ui.components.XiaoxueVoiceCoachCard
import com.example.ui.components.adaptiveCardTint
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.BerryPlumContainer
import com.example.ui.theme.PrimaryCoral
import com.example.ui.theme.PrimaryPeachContainer
import com.example.ui.theme.SecondaryMint
import com.example.ui.theme.SecondaryMintContainer
import com.example.ui.theme.TertiarySky
import com.example.ui.theme.TertiarySkyContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HanziDetailScreen(
    item: HanziItem,
    uiState: PinyinUiState,
    onBack: () -> Unit,
    onSpeakItem: () -> Unit,
    onSpeakPhrase: (String, PinyinTone?) -> Unit,
    onSpeakStrokeStep: (Int, Int, String, String) -> Unit,
    onToggleMastered: () -> Unit,
    onCompleteTracing: () -> Unit,
    onStartVoiceCoach: (VoiceCoachMode) -> Unit,
    onStopVoiceCoach: () -> Unit,
    onNavigateItem: (HanziItem) -> Unit,
    onTracingRejected: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allHanzi = uiState.allHanziItems
    val curIdx = allHanzi.indexOfFirst { it.id == item.id }
    val prevItem = if (curIdx > 0) allHanzi[curIdx - 1] else null
    val nextItem = if (curIdx in 0 until allHanzi.lastIndex) allHanzi[curIdx + 1] else null

    val accent = when (item.unit) {
        HanziUnit.UNIT_HEAVEN_EARTH -> PrimaryCoral
        HanziUnit.UNIT_BODY_SENSES -> SecondaryMint
        HanziUnit.UNIT_NATURE_SEASONS -> TertiarySky
        HanziUnit.UNIT_FAMILY_LIFE -> BerryPlum
    }
    val softBg = when (item.unit) {
        HanziUnit.UNIT_HEAVEN_EARTH -> PrimaryPeachContainer
        HanziUnit.UNIT_BODY_SENSES -> SecondaryMintContainer
        HanziUnit.UNIT_NATURE_SEASONS -> TertiarySkyContainer
        HanziUnit.UNIT_FAMILY_LIFE -> BerryPlumContainer
    }
    val progress = uiState.hanziProgressMap[item.id]
    val isMastered = progress?.isMastered == true
    val tracingCount = progress?.tracingCount ?: 0

    LaunchedEffect(item.id) {
        if (uiState.preferences.autoPronounce) {
            onSpeakItem()
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hanzi_detail_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "返回",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    AutoFitSingleLineText(
                        text = "${item.unit.badge} · ${item.structure} · ${item.strokeCount}画",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        modifier = Modifier.fillMaxWidth()
                    )
                    AutoFitSingleLineText(
                        text = "${item.emoji} ${item.character}（${item.pinyin}）",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onToggleMastered)
                    .testTag("hanzi_mastered_toggle"),
                shape = CircleShape,
                color = if (isMastered) SecondaryMint else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, if (isMastered) SecondaryMint else MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isMastered) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (isMastered) "已掌握" else "打卡掌握",
                        tint = if (isMastered) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isMastered) "已掌握" else "打卡掌握",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isMastered) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Body
        Box(modifier = Modifier.weight(1f)) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWide = maxWidth >= 680.dp
                if (isWide) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.46f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            HanziPreviewAndStoryCard(
                                item = item,
                                accent = accent,
                                softBg = softBg,
                                onSpeakItem = onSpeakItem,
                                onSpeakPhrase = onSpeakPhrase,
                                onSpeakStroke = { idx, guide ->
                                    onSpeakStrokeStep(idx, item.strokeCount, guide.name, guide.tip)
                                }
                            )
                            XiaoxueVoiceCoachCard(
                                targetKey = "hanzi_${item.id}",
                                coachState = uiState.voiceCoachState,
                                accentColor = accent,
                                subtitleTip = "慢速领读 · 节奏跟读 · 听写小考官",
                                onStartCoach = onStartVoiceCoach,
                                onStopCoach = onStopVoiceCoach
                            )
                            Spacer(Modifier.height(12.dp))
                        }
                        Column(
                            modifier = Modifier
                                .weight(0.54f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            HanziTracingSection(
                                item = item,
                                accent = accent,
                                tracingCount = tracingCount,
                                onSpeakStrokeStep = onSpeakStrokeStep,
                                onCompleteTracing = onCompleteTracing,
                                onTracingRejected = onTracingRejected
                            )
                            Spacer(Modifier.height(12.dp))
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            HanziPreviewAndStoryCard(
                                item = item,
                                accent = accent,
                                softBg = softBg,
                                onSpeakItem = onSpeakItem,
                                onSpeakPhrase = onSpeakPhrase,
                                onSpeakStroke = { idx, guide ->
                                    onSpeakStrokeStep(idx, item.strokeCount, guide.name, guide.tip)
                                }
                            )
                        }
                        item {
                            XiaoxueVoiceCoachCard(
                                targetKey = "hanzi_${item.id}",
                                coachState = uiState.voiceCoachState,
                                accentColor = accent,
                                subtitleTip = "慢速领读 · 节奏跟读 · 听写小考官",
                                onStartCoach = onStartVoiceCoach,
                                onStopCoach = onStopVoiceCoach
                            )
                        }
                        item {
                            HanziTracingSection(
                                item = item,
                                accent = accent,
                                tracingCount = tracingCount,
                                onSpeakStrokeStep = onSpeakStrokeStep,
                                onCompleteTracing = onCompleteTracing,
                                onTracingRejected = onTracingRejected
                            )
                        }
                        item { Spacer(Modifier.height(12.dp)) }
                    }
                }
            }
        }

        // Bottom Prev / Next Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { prevItem?.let(onNavigateItem) },
                    enabled = prevItem != null,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(48.dp),
                    shape = CircleShape
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    AutoFitSingleLineText(
                        text = prevItem?.let { "上一个 ${it.character}" } ?: "第一个啦",
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = { nextItem?.let(onNavigateItem) },
                    enabled = nextItem != null,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(48.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = accent)
                ) {
                    AutoFitSingleLineText(
                        text = nextItem?.let { "下一个 ${it.character}" } ?: "本册学完啦",
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HanziPreviewAndStoryCard(
    item: HanziItem,
    accent: Color,
    softBg: Color,
    onSpeakItem: () -> Unit,
    onSpeakPhrase: (String, PinyinTone?) -> Unit,
    onSpeakStroke: (Int, com.example.model.HanziStrokeGuide) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.35f))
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
                Surface(
                    shape = CircleShape,
                    color = adaptiveCardTint(softBg, accent, 0.2f)
                ) {
                    Text(
                        text = "部首：${item.radicalSymbol}（${item.radicalName}）",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "${item.pinyin} · ${item.tone.shortTitle}",
                    style = MaterialTheme.typography.titleMedium,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
            }

            AnimatedHanziStrokeCard(
                character = item.character,
                strokes = item.strokes,
                accentColor = accent,
                onSpeakStroke = onSpeakStroke
            )

            SoundButton(
                text = "听读音 “${item.character}”",
                onClick = onSpeakItem,
                accentColor = accent,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hanzi_detail_speak_button")
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = adaptiveCardTint(softBg, accent, 0.18f)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "📖 字理小故事",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                    Text(
                        text = item.meaningTip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item.words.forEach { word ->
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onSpeakPhrase(word, item.tone) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = "读词语 $word",
                                        tint = accent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = word,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSpeakPhrase(item.sampleSentence, null) }
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "朗读例句",
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = item.sampleSentence,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HanziTracingSection(
    item: HanziItem,
    accent: Color,
    tracingCount: Int,
    onSpeakStrokeStep: (Int, Int, String, String) -> Unit,
    onCompleteTracing: () -> Unit,
    onTracingRejected: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline)
    ) {
        GuidedHanziTracingPad(
            padKey = item.id,
            strokes = item.strokes,
            accentColor = accent,
            tracingCount = tracingCount,
            onStrokeMatched = { _, totalStrokes, nextGuide ->
                if (nextGuide != null) {
                    val nextIdx = item.strokes.indexOf(nextGuide).coerceAtLeast(0)
                    onSpeakStrokeStep(nextIdx, totalStrokes, nextGuide.name, nextGuide.tip)
                }
            },
            onCompleteAll = onCompleteTracing,
            onValidationFailed = onTracingRejected,
            modifier = Modifier.padding(18.dp)
        )
    }
}
