package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.RecordVoiceOver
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import com.example.model.PinyinItem
import com.example.model.PinyinTone
import com.example.model.VoiceCoachMode
import com.example.ui.PinyinUiState
import com.example.ui.components.AutoFitSingleLineText
import com.example.ui.components.FourLineGridPinyinDisplay
import com.example.ui.components.SoundButton
import com.example.ui.components.ToneContourCanvas
import com.example.ui.components.TracingPadCanvas
import com.example.ui.components.XiaoxueVoiceCoachCard
import com.example.ui.components.adaptiveCardTint
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryContainerColor
import com.example.ui.components.isDarkPalette
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.SecondaryMint

@Composable
fun PinyinDetailScreen(
    item: PinyinItem,
    uiState: PinyinUiState,
    onBack: () -> Unit,
    onSpeakItem: () -> Unit,
    onSpeakTone: (PinyinTone) -> Unit,
    onToggleMastered: () -> Unit,
    onCompleteTracing: () -> Unit,
    onNavigateItem: (PinyinItem) -> Unit,
    modifier: Modifier = Modifier,
    onStartVoiceCoach: (VoiceCoachMode) -> Unit = {},
    onStopVoiceCoach: () -> Unit = {},
    onTracingRejected: () -> Unit = {}
) {
    val currentIndex = uiState.allItems.indexOfFirst { it.id == item.id }
    val prevItem = if (currentIndex > 0) uiState.allItems[currentIndex - 1] else null
    val nextItem = if (currentIndex in 0 until uiState.allItems.lastIndex) uiState.allItems[currentIndex + 1] else null
    val accent = categoryAccentColor(item.category)

    LaunchedEffect(item.id) {
        if (uiState.preferences.autoPronounce) {
            onSpeakItem()
        }
    }

    DisposableEffect(item.id) {
        onDispose { onStopVoiceCoach() }
    }

    Column(modifier = modifier.fillMaxSize()) {
        PinyinDetailHeader(
            item = item,
            isMastered = uiState.progressMap[item.id]?.isMastered == true,
            showBackButton = true,
            onBack = onBack,
            onToggleMastered = onToggleMastered
        )

        Box(modifier = Modifier.weight(1f)) {
            PinyinDetailBody(
                item = item,
                uiState = uiState,
                onSpeakItem = onSpeakItem,
                onSpeakTone = onSpeakTone,
                onCompleteTracing = onCompleteTracing,
                onStartVoiceCoach = onStartVoiceCoach,
                onStopVoiceCoach = onStopVoiceCoach,
                onTracingRejected = onTracingRejected
            )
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
                        .height(48.dp)
                        .testTag("prev_pinyin_button"),
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    AutoFitSingleLineText(
                        text = prevItem?.let { "上一个 ${it.symbol}" } ?: "第一个啦",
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
                        .height(48.dp)
                        .testTag("next_pinyin_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = accent)
                ) {
                    AutoFitSingleLineText(
                        text = nextItem?.let { "下一个 ${it.symbol}" } ?: "全部学完啦",
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PinyinDetailHeader(
    item: PinyinItem,
    isMastered: Boolean,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onToggleMastered: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = categoryAccentColor(item.category)
    Row(
        modifier = modifier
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
            if (showBackButton) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "返回",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                AutoFitSingleLineText(
                    text = "${item.category.badge} · ${item.subGroup}",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                    modifier = Modifier.fillMaxWidth()
                )
                AutoFitSingleLineText(
                    text = "${item.emoji} ${item.sampleWord}",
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
                .testTag("detail_mastered_toggle"),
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
                    contentDescription = if (isMastered) "已掌握" else "标记为已掌握",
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
}

@Composable
fun PinyinDetailBody(
    item: PinyinItem,
    uiState: PinyinUiState,
    onSpeakItem: () -> Unit,
    onSpeakTone: (PinyinTone) -> Unit,
    onCompleteTracing: () -> Unit,
    modifier: Modifier = Modifier,
    onStartVoiceCoach: (VoiceCoachMode) -> Unit = {},
    onStopVoiceCoach: () -> Unit = {},
    onTracingRejected: () -> Unit = {}
) {
    val accent = categoryAccentColor(item.category)
    val softBg = categoryContainerColor(item.category)
    val tracingCount = uiState.progressMap[item.id]?.tracingCount ?: 0

    var selectedTone by remember(item.id) { mutableStateOf(PinyinTone.FIRST) }
    val activeToneExample = item.toneExamples.firstOrNull { it.tone == selectedTone }
        ?: item.toneExamples.first()

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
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
                    PinyinDisplayAndSoundSection(item, accent, onSpeakItem)
                    MnemonicGuideSection(item, accent, softBg)
                    XiaoxueVoiceCoachCard(
                        targetKey = "pinyin_${item.id}",
                        coachState = uiState.voiceCoachState,
                        accentColor = accent,
                        subtitleTip = "口型示范 · 节拍三步跟读 · 听写挑战",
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
                    FourToneMagicCard(
                        item = item,
                        accent = accent,
                        softBg = softBg,
                        selectedTone = selectedTone,
                        activeToneExample = activeToneExample,
                        onSelectTone = { tone ->
                            selectedTone = tone
                            onSpeakTone(tone)
                        },
                        onSpeakActive = { onSpeakTone(selectedTone) }
                    )
                    TracingSectionCard(
                        symbol = item.symbol,
                        accent = accent,
                        tracingCount = tracingCount,
                        onCompleteTracing = onCompleteTracing,
                        onValidationFailed = onTracingRejected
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
                    PinyinDisplayAndSoundSection(item, accent, onSpeakItem)
                }
                item {
                    MnemonicGuideSection(item, accent, softBg)
                }
                item {
                    XiaoxueVoiceCoachCard(
                        targetKey = "pinyin_${item.id}",
                        coachState = uiState.voiceCoachState,
                        accentColor = accent,
                        subtitleTip = "口型示范 · 节拍三步跟读 · 听写挑战",
                        onStartCoach = onStartVoiceCoach,
                        onStopCoach = onStopVoiceCoach
                    )
                }
                item {
                    FourToneMagicCard(
                        item = item,
                        accent = accent,
                        softBg = softBg,
                        selectedTone = selectedTone,
                        activeToneExample = activeToneExample,
                        onSelectTone = { tone ->
                            selectedTone = tone
                            onSpeakTone(tone)
                        },
                        onSpeakActive = { onSpeakTone(selectedTone) }
                    )
                }
                item {
                    TracingSectionCard(
                        symbol = item.symbol,
                        accent = accent,
                        tracingCount = tracingCount,
                        onCompleteTracing = onCompleteTracing,
                        onValidationFailed = onTracingRejected
                    )
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun PinyinDisplayAndSoundSection(
    item: PinyinItem,
    accent: Color,
    onSpeakItem: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FourLineGridPinyinDisplay(
            pinyinText = item.symbol,
            accentColor = accent,
            fontSize = if (item.symbol.length >= 3) 62.sp else 78.sp
        )
        SoundButton(
            text = "听一听 “${item.symbol}”",
            onClick = onSpeakItem,
            accentColor = accent,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("detail_speak_button")
        )
    }
}

@Composable
private fun MnemonicGuideSection(
    item: PinyinItem,
    accent: Color,
    softBg: Color
) {
    val dark = isDarkPalette()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = adaptiveCardTint(softBg, accent, 0.22f)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(text = item.emoji, fontSize = 30.sp)
                Column(modifier = Modifier.weight(1f)) {
                    AutoFitSingleLineText(
                        text = "🐱 趣味记忆口诀",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = item.mnemonic,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (dark) MaterialTheme.colorScheme.surface else Color.White.copy(alpha = 0.85f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "发音口型：${item.pronunciationTip}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun FourToneMagicCard(
    item: PinyinItem,
    accent: Color,
    softBg: Color,
    selectedTone: PinyinTone,
    activeToneExample: com.example.model.ToneExample,
    onSelectTone: (PinyinTone) -> Unit,
    onSpeakActive: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.8.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AutoFitSingleLineText(
                text = "✨ 四声调魔法屋",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item.toneExamples.forEach { toneEx ->
                    val isSel = toneEx.tone == selectedTone
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectTone(toneEx.tone) }
                            .testTag("tone_tab_${toneEx.tone.number}"),
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSel) accent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = toneEx.syllableWithTone,
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            AutoFitSingleLineText(
                                text = toneEx.tone.shortTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSel) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            ToneContourCanvas(
                selectedTone = selectedTone,
                accentColor = accent
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onSpeakActive),
                shape = RoundedCornerShape(16.dp),
                color = adaptiveCardTint(softBg.copy(alpha = 0.7f), accent, 0.20f)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = activeToneExample.emoji, fontSize = 28.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            AutoFitSingleLineText(
                                text = "${activeToneExample.syllableWithTone} · ${activeToneExample.sampleWord}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth()
                            )
                            AutoFitSingleLineText(
                                text = "${selectedTone.title}：${selectedTone.pitchRule}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "播放声调词",
                        tint = accent
                    )
                }
            }
        }
    }
}

@Composable
private fun TracingSectionCard(
    symbol: String,
    accent: Color,
    tracingCount: Int,
    onCompleteTracing: () -> Unit,
    onValidationFailed: () -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline)
    ) {
        TracingPadCanvas(
            symbol = symbol,
            accentColor = accent,
            tracingCount = tracingCount,
            onCompleteTracing = onCompleteTracing,
            onValidationFailed = onValidationFailed,
            modifier = Modifier.padding(18.dp)
        )
    }
}
