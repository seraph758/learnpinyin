package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PinyinBlender
import com.example.model.BlendResult
import com.example.model.PinyinTone
import com.example.ui.BlendingState
import com.example.ui.components.AsyncDrawableImage
import com.example.ui.components.AutoFitSingleLineText
import com.example.ui.components.adaptiveCardTint
import com.example.ui.components.isDarkPalette
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldContainer
import com.example.ui.theme.PrimaryCoral
import com.example.ui.theme.PrimaryPeachContainer
import com.example.ui.theme.SecondaryMint
import com.example.ui.theme.SecondaryMintContainer
import com.example.ui.theme.TertiarySky
import com.example.ui.theme.TertiarySkyContainer

private val BlendCardShape28 = RoundedCornerShape(28.dp)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlendingLabScreen(
    state: BlendingState,
    onSelectInitial: (String) -> Unit,
    onSelectFinal: (String) -> Unit,
    onSelectTone: (PinyinTone) -> Unit,
    onSpeakInitial: () -> Unit,
    onSpeakFinal: () -> Unit,
    onSpeakResult: () -> Unit,
    onRandomize: () -> Unit,
    onSelectBatchItem: (BlendResult) -> Unit,
    onSpeakBatch: () -> Unit,
    modifier: Modifier = Modifier,
    availableWidth: Dp = 400.dp
) {
    val validFinals = remember(state.selectedInitial) {
        PinyinBlender.blendableFinals.filterTo(hashSetOf()) { fin ->
            PinyinBlender.checkValidity(state.selectedInitial, fin).first
        }
    }
    val isTablet = availableWidth >= 740.dp

    Box(modifier = modifier.fillMaxSize()) {

        if (isTablet) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                BlendingHeader(onRandomize = onRandomize)

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Left Pane: Train Illustration + Formula Card + Random Batch + Tone Selector
                    Column(
                        modifier = Modifier
                            .weight(0.45f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        TrainArtworkCard()
                        BlendResultCard(
                            state = state,
                            onSpeakInitial = onSpeakInitial,
                            onSpeakFinal = onSpeakFinal,
                            onSpeakResult = onSpeakResult
                        )
                        if (state.randomBatch.isNotEmpty()) {
                            RandomBlendBatchTray(
                                batch = state.randomBatch,
                                activeSyllable = state.result.syllableWithTone,
                                onSelectItem = onSelectBatchItem,
                                onSpeakBatch = onSpeakBatch
                            )
                        }
                        ToneSelectorSection(
                            selectedTone = state.selectedTone,
                            onSelectTone = onSelectTone
                        )
                    }

                    // Right Pane: Full Wrap-Grid Boards for Initials & Finals
                    Column(
                        modifier = Modifier
                            .weight(0.55f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "2. 选择声母车厢",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PinyinBlender.blendableInitials.forEach { init ->
                                        InitialTile(
                                            init = init,
                                            isSelected = state.selectedInitial == init,
                                            onClick = { onSelectInitial(init) }
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "3. 选择韵母车厢（高亮为可拼组合）",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PinyinBlender.blendableFinals.forEach { fin ->
                                        FinalTile(
                                            fin = fin,
                                            isSelected = state.selectedFinal == fin,
                                            isValidPair = fin in validFinals,
                                            onClick = { onSelectFinal(fin) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                state = rememberLazyListState(),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "header") { BlendingHeader(onRandomize = onRandomize) }
                item(key = "artwork") { TrainArtworkCard() }
                item(key = "result") {
                    BlendResultCard(
                        state = state,
                        onSpeakInitial = onSpeakInitial,
                        onSpeakFinal = onSpeakFinal,
                        onSpeakResult = onSpeakResult
                    )
                }
                if (state.randomBatch.isNotEmpty()) {
                    item(key = "batch") {
                        RandomBlendBatchTray(
                            batch = state.randomBatch,
                            activeSyllable = state.result.syllableWithTone,
                            onSelectItem = onSelectBatchItem,
                            onSpeakBatch = onSpeakBatch
                        )
                    }
                }
                item(key = "tones") {
                    ToneSelectorSection(
                        selectedTone = state.selectedTone,
                        onSelectTone = onSelectTone
                    )
                }
                item(key = "initials") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "2. 选择声母车厢",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(PinyinBlender.blendableInitials, key = { it }) { init ->
                                InitialTile(
                                    init = init,
                                    isSelected = state.selectedInitial == init,
                                    onClick = { onSelectInitial(init) }
                                )
                            }
                        }
                    }
                }
                item(key = "finals") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "3. 选择韵母车厢（高亮为可拼组合）",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(PinyinBlender.blendableFinals, key = { it }) { fin ->
                                FinalTile(
                                    fin = fin,
                                    isSelected = state.selectedFinal == fin,
                                    isValidPair = fin in validFinals,
                                    onClick = { onSelectFinal(fin) }
                                )
                            }
                        }
                    }
                }
                item(key = "spacer") { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun BlendingHeader(onRandomize: () -> Unit) {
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
                text = "🐱 小雪拼读小火车",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.fillMaxWidth()
            )
            AutoFitSingleLineText(
                text = "🚂 声母 + 韵母 + 声调，拼出汉字好朋友",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
        }
        OutlinedButton(
            onClick = onRandomize,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .height(48.dp)
                .testTag("blend_random_button"),
            shape = CircleShape,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
        ) {
            Icon(
                imageVector = Icons.Rounded.Casino,
                contentDescription = "随机生成多组拼读",
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            AutoFitSingleLineText("随机4音")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RandomBlendBatchTray(
    batch: List<BlendResult>,
    activeSyllable: String,
    onSelectItem: (BlendResult) -> Unit,
    onSpeakBatch: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("blend_random_batch_tray"),
        shape = RoundedCornerShape(24.dp),
        color = adaptiveCardTint(TertiarySkyContainer.copy(alpha = 0.55f), TertiarySky, 0.18f),
        border = BorderStroke(1.5.dp, TertiarySky.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AutoFitSingleLineText(
                    text = "🚂 随机车厢（${batch.size}个读音）",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )
                Button(
                    onClick = onSpeakBatch,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("blend_speak_batch_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = TertiarySky),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "连读随机车厢读音",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    AutoFitSingleLineText("连读一遍", style = MaterialTheme.typography.labelMedium)
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                batch.forEachIndexed { index, item ->
                    val isSelected = item.syllableWithTone == activeSyllable
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectItem(item) }
                            .testTag("blend_batch_chip_$index"),
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) PrimaryCoral else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.5.dp,
                            if (isSelected) PrimaryCoral else TertiarySky.copy(alpha = 0.55f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = item.emoji, fontSize = 18.sp)
                            Text(
                                text = "${item.syllableWithTone} · ${item.sampleChar}",
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrainArtworkCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(BlendCardShape28)
            .border(2.dp, MaterialTheme.colorScheme.outline, BlendCardShape28)
    ) {
        AsyncDrawableImage(
            resId = R.drawable.img_blend_train,
            contentDescription = "小雪列车长拼读小火车插画",
            contentScale = ContentScale.Crop,
            maxDimPx = 640,
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp)
        )
    }
}

@Composable
private fun BlendResultCard(
    state: BlendingState,
    onSpeakInitial: () -> Unit,
    onSpeakFinal: () -> Unit,
    onSpeakResult: () -> Unit
) {
    val res = state.result
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("blend_result_card"),
        shape = BlendCardShape28,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 2.dp,
            color = if (res.isValid) SecondaryMint else PrimaryCoral.copy(alpha = 0.5f)
        ),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TrainCarPill(
                    label = "声母",
                    value = state.selectedInitial,
                    color = PrimaryCoral,
                    bg = PrimaryPeachContainer,
                    onClick = onSpeakInitial,
                    tag = "blend_car_initial"
                )
                Text("+", fontFamily = FredokaFontFamily, fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                TrainCarPill(
                    label = "韵母",
                    value = state.selectedFinal,
                    color = SecondaryMint,
                    bg = SecondaryMintContainer,
                    onClick = onSpeakFinal,
                    tag = "blend_car_final"
                )
                Text("=", fontFamily = FredokaFontFamily, fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                TrainCarPill(
                    label = state.selectedTone.shortTitle,
                    value = if (res.isValid) res.syllableWithTone else "?",
                    color = TertiarySky,
                    bg = TertiarySkyContainer,
                    onClick = if (res.isValid) onSpeakResult else null,
                    tag = "blend_car_result"
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onSpeakInitial,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .testTag("blend_speak_initial_button"),
                    shape = CircleShape,
                    border = BorderStroke(1.4.dp, PrimaryCoral.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryCoral)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "单独读声母 ${state.selectedInitial}",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    AutoFitSingleLineText("读声母 ${state.selectedInitial}")
                }
                OutlinedButton(
                    onClick = onSpeakFinal,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .testTag("blend_speak_final_button"),
                    shape = CircleShape,
                    border = BorderStroke(1.4.dp, SecondaryMint.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SecondaryMint)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "单独读韵母 ${state.selectedFinal}",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    AutoFitSingleLineText("读韵母 ${state.selectedFinal}")
                }
            }

            if (res.isValid) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(text = res.emoji, fontSize = 44.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        AutoFitSingleLineText(
                            text = "${res.sampleChar} · ${res.sampleWord}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                        AutoFitSingleLineText(
                            text = res.hintMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Button(
                    onClick = onSpeakResult,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .testTag("blend_speak_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryMint)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "朗读拼读结果",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    AutoFitSingleLineText("读出拼读：${res.syllableWithTone} (${res.sampleWord})")
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = adaptiveCardTint(HoneyGoldContainer, HoneyGold, 0.20f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${res.emoji} ${res.hintMessage}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isDarkPalette()) HoneyGold else Color(0xFF78350F),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ToneSelectorSection(
    selectedTone: PinyinTone,
    onSelectTone: (PinyinTone) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "1. 选择声调小帽子",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PinyinTone.entries.forEach { tone ->
                val selected = selectedTone == tone
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectTone(tone) }
                        .testTag("blend_tone_${tone.number}"),
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) TertiarySky else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, if (selected) TertiarySky else MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = tone.markExample,
                            fontFamily = FredokaFontFamily,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else TertiarySky
                        )
                        AutoFitSingleLineText(
                            text = tone.shortTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InitialTile(
    init: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(width = 58.dp, height = 54.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("blend_init_$init"),
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) PrimaryCoral else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, if (isSelected) PrimaryCoral else MaterialTheme.colorScheme.outline)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = init,
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = if (isSelected) Color.White else PrimaryCoral
            )
        }
    }
}

@Composable
private fun FinalTile(
    fin: String,
    isSelected: Boolean,
    isValidPair: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(width = 66.dp, height = 54.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("blend_final_$fin"),
        shape = RoundedCornerShape(16.dp),
        color = when {
            isSelected -> SecondaryMint
            isValidPair -> adaptiveCardTint(SecondaryMintContainer.copy(alpha = 0.7f), SecondaryMint, 0.22f)
            else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
        },
        border = BorderStroke(
            width = 1.2.dp,
            color = when {
                isSelected -> SecondaryMint
                isValidPair -> SecondaryMint.copy(alpha = 0.45f)
                else -> MaterialTheme.colorScheme.outline
            }
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = fin,
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = when {
                    isSelected -> Color.White
                    isValidPair -> SecondaryMint
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Composable
private fun TrainCarPill(
    label: String,
    value: String,
    color: Color,
    bg: Color,
    onClick: (() -> Unit)? = null,
    tag: String? = null
) {
    val pillModifier = Modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(18.dp))
        .let { m -> if (onClick != null) m.clickable(onClick = onClick) else m }
        .let { m -> if (tag != null) m.testTag(tag) else m }

    Surface(
        modifier = pillModifier,
        shape = RoundedCornerShape(18.dp),
        color = adaptiveCardTint(bg, color, 0.22f),
        border = if (onClick != null) BorderStroke(1.2.dp, color.copy(alpha = 0.4f)) else null
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = color
                )
                if (onClick != null) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "朗读$label",
                        tint = color,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            Text(
                text = value,
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = color
            )
        }
    }
}
