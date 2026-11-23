package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.PinyinItem
import com.example.model.PinyinTone
import com.example.ui.ExploreFilter
import com.example.ui.PinyinUiState
import com.example.ui.components.AutoFitSingleLineText
import com.example.ui.components.adaptiveCardTint
import com.example.ui.components.bouncyPressScale
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryContainerColor
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.PrimaryCoral
import com.example.ui.theme.SecondaryMint

@Composable
fun ExploreCardsScreen(
    uiState: PinyinUiState,
    onSelectFilter: (ExploreFilter) -> Unit,
    onToggleQuickListen: () -> Unit,
    onCardTap: (PinyinItem) -> Unit,
    onSpeakItem: (PinyinItem) -> Unit,
    onSpeakTone: (PinyinItem, PinyinTone) -> Unit,
    onToggleMastered: (String) -> Unit,
    onCompleteTracing: (String) -> Unit,
    modifier: Modifier = Modifier,
    onTracingRejected: () -> Unit = {}
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useSplitPane = maxWidth >= 800.dp
        val items = uiState.filteredItems
        var selectedDetailId by remember {
            mutableStateOf(uiState.allItems.firstOrNull()?.id)
        }
        val activeDetailItem = items.firstOrNull { it.id == selectedDetailId }
            ?: items.firstOrNull()
            ?: uiState.allItems.first()

        if (useSplitPane) {
            Row(modifier = Modifier.fillMaxSize()) {
                // Left Master List Pane
                Column(
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight()
                ) {
                    ExploreHeaderAndFilters(
                        uiState = uiState,
                        onSelectFilter = onSelectFilter,
                        onToggleQuickListen = onToggleQuickListen
                    )
                    ExploreGridContent(
                        items = items,
                        selectedId = activeDetailItem.id,
                        showSelectedHighlight = true,
                        uiState = uiState,
                        onItemClick = { item ->
                            selectedDetailId = item.id
                            if (uiState.quickListenMode || uiState.preferences.autoPronounce) {
                                onSpeakItem(item)
                            }
                        }
                    )
                }

                VerticalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outline
                )

                // Right Detail Pane
                Column(
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxHeight()
                ) {
                    PinyinDetailHeader(
                        item = activeDetailItem,
                        isMastered = uiState.progressMap[activeDetailItem.id]?.isMastered == true,
                        showBackButton = false,
                        onBack = {},
                        onToggleMastered = { onToggleMastered(activeDetailItem.id) }
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        PinyinDetailBody(
                            item = activeDetailItem,
                            uiState = uiState,
                            onSpeakItem = { onSpeakItem(activeDetailItem) },
                            onSpeakTone = { tone -> onSpeakTone(activeDetailItem, tone) },
                            onCompleteTracing = { onCompleteTracing(activeDetailItem.id) },
                            onTracingRejected = onTracingRejected
                        )
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                ExploreHeaderAndFilters(
                    uiState = uiState,
                    onSelectFilter = onSelectFilter,
                    onToggleQuickListen = onToggleQuickListen
                )
                ExploreGridContent(
                    items = items,
                    selectedId = null,
                    showSelectedHighlight = false,
                    uiState = uiState,
                    onItemClick = onCardTap
                )
            }
        }
    }
}

@Composable
private fun ExploreHeaderAndFilters(
    uiState: PinyinUiState,
    onSelectFilter: (ExploreFilter) -> Unit,
    onToggleQuickListen: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp)
        ) {
            AutoFitSingleLineText(
                text = "🐾 拼音字母卡册",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.fillMaxWidth()
            )
            AutoFitSingleLineText(
                text = if (uiState.quickListenMode) "点读模式：点卡片直接听发音"
                else "学习模式：点卡片查看描红与声调",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = "点读模式开关",
                tint = if (uiState.quickListenMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Switch(
                checked = uiState.quickListenMode,
                onCheckedChange = { onToggleQuickListen() },
                modifier = Modifier.testTag("quick_listen_switch")
            )
        }
    }

    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(ExploreFilter.entries) { filter ->
            val selected = uiState.exploreFilter == filter
            FilterChip(
                selected = selected,
                onClick = { onSelectFilter(filter) },
                label = {
                    Text(
                        text = filter.label,
                        style = MaterialTheme.typography.labelLarge
                    )
                },
                shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}")
            )
        }
    }

    Spacer(Modifier.height(10.dp))
}

@Composable
private fun ExploreGridContent(
    items: List<PinyinItem>,
    selectedId: String?,
    showSelectedHighlight: Boolean,
    uiState: PinyinUiState,
    onItemClick: (PinyinItem) -> Unit
) {
    if (items.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_mascot_cheer),
                    contentDescription = "小雪陪伴卡片",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(124.dp)
                        .clip(CircleShape)
                        .border(2.5.dp, PrimaryCoral.copy(alpha = 0.55f), CircleShape)
                )
                Text(
                    text = "喵~ 还没有标记已掌握的拼音哦",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "去学习卡片并点击“打卡掌握”，和小雪一起点亮小星星！",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 104.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(items, key = { it.id }) { item ->
                val isMastered = uiState.progressMap[item.id]?.isMastered == true
                val isSelected = showSelectedHighlight && item.id == selectedId
                PinyinGridCard(
                    item = item,
                    isMastered = isMastered,
                    isSelected = isSelected,
                    onClick = { onItemClick(item) }
                )
            }
        }
    }
}

@Composable
private fun PinyinGridCard(
    item: PinyinItem,
    isMastered: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val accent = categoryAccentColor(item.category)
    val softBg = adaptiveCardTint(categoryContainerColor(item.category), accent, 0.22f)
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .bouncyPressScale(interactionSource)
            .clip(RoundedCornerShape(26.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .testTag("pinyin_card_${item.id}"),
        shape = RoundedCornerShape(26.dp),
        color = if (isSelected) softBg else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = when {
                isSelected -> 2.5.dp
                isMastered -> 2.dp
                else -> 1.6.dp
            },
            color = when {
                isSelected -> accent
                isMastered -> SecondaryMint
                else -> accent.copy(alpha = 0.28f)
            }
        ),
        shadowElevation = if (isSelected) 3.dp else 1.5.dp
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            if (isMastered) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "已掌握",
                    tint = SecondaryMint,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(18.dp)
                )
            }
            Text(
                text = item.emoji,
                fontSize = 16.sp,
                modifier = Modifier.align(Alignment.TopStart)
            )
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(softBg)
                        .padding(horizontal = 12.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.symbol,
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (item.symbol.length >= 3) 26.sp else 32.sp,
                        color = accent,
                        maxLines = 1
                    )
                }
                Spacer(Modifier.height(4.dp))
                AutoFitSingleLineText(
                    text = item.sampleWord,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
