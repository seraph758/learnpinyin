package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.PinyinCurriculum
import com.example.data.local.WrongPinyinEntity
import com.example.model.PinyinCategory
import com.example.model.QuizMode
import com.example.model.SessionMistake
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.ErrorRoseContainer
import com.example.ui.theme.FredokaFontFamily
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

private val NotebookDialogShape = RoundedCornerShape(30.dp)
private val NotebookCardShape = RoundedCornerShape(24.dp)
private val NotebookInnerShape = RoundedCornerShape(16.dp)
private val SymbolTileShape = RoundedCornerShape(18.dp)

@Composable
fun WrongPinyinBannerCard(
    wrongRecords: List<WrongPinyinEntity>,
    onOpenNotebook: () -> Unit,
    onStartReview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasMistakes = wrongRecords.isNotEmpty()
    val accent = if (hasMistakes) ErrorRose else SecondaryMint
    val container = if (hasMistakes) ErrorRoseContainer else SecondaryMintContainer
    val cardBg = adaptiveCardTint(container, accent, 0.18f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(NotebookCardShape)
            .background(cardBg, NotebookCardShape)
            .border(1.6.dp, accent.copy(alpha = 0.42f), NotebookCardShape)
            .clickable(onClick = onOpenNotebook)
            .padding(16.dp)
            .testTag("wrong_pinyin_banner_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.surface, NotebookInnerShape)
                    .border(1.2.dp, accent.copy(alpha = 0.35f), NotebookInnerShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (hasMistakes) Icons.Rounded.EditNote else Icons.Rounded.BookmarkAdded,
                    contentDescription = stringResource(R.string.wrong_notebook_title),
                    tint = accent,
                    modifier = Modifier.size(26.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AutoFitSingleLineText(
                        text = "📒 ${stringResource(R.string.wrong_notebook_title)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Box(
                        modifier = Modifier.background(
                            color = accent.copy(alpha = 0.16f),
                            shape = CircleShape
                        )
                    ) {
                        Text(
                            text = if (hasMistakes) "${wrongRecords.size} 个待复习" else "0 错题",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                AutoFitSingleLineText(
                    text = if (hasMistakes) {
                        "自动记录闯关答错的拼音，和小雪一起消灭它们吧"
                    } else {
                        "太棒啦！目前没有错题，闯关答错时会自动记录"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (hasMistakes) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val preview = wrongRecords.take(7)
                preview.forEach { rec ->
                    Row(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surface, CircleShape)
                            .border(1.dp, ErrorRose.copy(alpha = 0.35f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = rec.pinyinSymbol,
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "×${rec.wrongCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ErrorRose
                        )
                    }
                }
                if (wrongRecords.size > preview.size) {
                    Text(
                        text = "+${wrongRecords.size - preview.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ErrorRose,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenNotebook,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .testTag("wrong_notebook_open_button"),
                    shape = CircleShape,
                    border = BorderStroke(1.2.dp, ErrorRose.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRose)
                ) {
                    AutoFitSingleLineText(stringResource(R.string.wrong_notebook_open))
                }
                Button(
                    onClick = onStartReview,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .testTag("wrong_notebook_quick_review_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRose)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    AutoFitSingleLineText("去复习")
                }
            }
        }
    }
}

@Composable
fun SessionMistakesSummaryCard(
    mistakes: List<SessionMistake>,
    onSpeakPinyin: (String) -> Unit,
    onOpenDetail: (String) -> Unit,
    onReviewTheseMistakes: () -> Unit,
    onOpenNotebook: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (mistakes.isEmpty()) return

    val cardBg = adaptiveCardTint(ErrorRoseContainer, ErrorRose, 0.16f)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("session_mistakes_summary_card"),
        shape = NotebookCardShape,
        color = cardBg,
        border = BorderStroke(1.5.dp, ErrorRose.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = null,
                        tint = ErrorRose,
                        modifier = Modifier.size(20.dp)
                    )
                    AutoFitSingleLineText(
                        text = "本次错题已记入小本本（${mistakes.size} 个）",
                        style = MaterialTheme.typography.titleSmall,
                        color = ErrorRose
                    )
                }
                TextButton(
                    onClick = onOpenNotebook,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("session_mistakes_open_notebook")
                ) {
                    Text(
                        text = "全部错题",
                        style = MaterialTheme.typography.labelMedium,
                        color = ErrorRose
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                mistakes.forEach { mistake ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(NotebookInnerShape)
                            .background(MaterialTheme.colorScheme.surface, NotebookInnerShape)
                            .border(1.dp, ErrorRose.copy(alpha = 0.25f), NotebookInnerShape)
                            .clickable { onSpeakPinyin(mistake.pinyinId) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(
                                    adaptiveCardTint(PrimaryPeachContainer, PrimaryCoral, 0.2f),
                                    RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mistake.pinyinSymbol,
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (mistake.pinyinSymbol.length > 3) 14.sp else 19.sp,
                                color = ErrorRose
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            if (mistake.selectedOption.isNotBlank() && mistake.correctOption.isNotBlank()) {
                                Text(
                                    text = "选了 ${mistake.selectedOption} → 正确 ${mistake.correctOption}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = mistake.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { onSpeakPinyin(mistake.pinyinId) },
                            modifier = Modifier
                                .size(40.dp)
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "听 ${mistake.pinyinSymbol} 发音",
                                tint = TertiarySky,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = { onOpenDetail(mistake.pinyinId) },
                            modifier = Modifier
                                .size(40.dp)
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = "学习 ${mistake.pinyinSymbol}",
                                tint = PrimaryCoral,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onReviewTheseMistakes,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("session_mistakes_review_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = ErrorRose)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                AutoFitSingleLineText("立即复习这 ${mistakes.size} 个错题")
            }
        }
    }
}

@Composable
fun WrongPinyinNotebookDialog(
    wrongRecords: List<WrongPinyinEntity>,
    onSpeakPinyin: (String) -> Unit,
    onOpenDetail: (String) -> Unit,
    onMarkMastered: (String) -> Unit,
    onStartReview: (List<String>?) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<PinyinCategory?>(null) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val itemById = remember { PinyinCurriculum.allItems.associateBy { it.id } }
    val filteredRecords = remember(wrongRecords, selectedCategory) {
        if (selectedCategory == null) {
            wrongRecords
        } else {
            wrongRecords.filter { itemById[it.pinyinId]?.category == selectedCategory }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 680.dp)
                .heightIn(max = 760.dp)
                .testTag("wrong_pinyin_notebook_dialog"),
            shape = NotebookDialogShape,
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(2.dp, ErrorRose.copy(alpha = 0.42f)),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AutoFitSingleLineText(
                                text = "📒 ${stringResource(R.string.wrong_notebook_title)}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (wrongRecords.isNotEmpty()) {
                                Box(
                                    modifier = Modifier.background(
                                        adaptiveCardTint(ErrorRoseContainer, ErrorRose, 0.24f),
                                        CircleShape
                                    )
                                ) {
                                    Text(
                                        text = "${wrongRecords.size} 个",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ErrorRose,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        AutoFitSingleLineText(
                            text = "复习答对后会自动从小本本里消灭哦！",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("wrong_notebook_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "关闭错题小本本"
                        )
                    }
                }

                if (wrongRecords.isEmpty()) {
                    // Friendly empty state
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        shape = NotebookCardShape,
                        color = adaptiveCardTint(SecondaryMintContainer, SecondaryMint, 0.2f),
                        border = BorderStroke(1.5.dp, SecondaryMint.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 34.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = "🌟🐱🎉", fontSize = 44.sp)
                            Text(
                                text = stringResource(R.string.wrong_notebook_empty_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = stringResource(R.string.wrong_notebook_empty_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Button(
                                onClick = onDismiss,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = SecondaryMint),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .height(48.dp)
                            ) {
                                Text("继续去闯关")
                            }
                        }
                    }
                } else {
                    // Action row: start review + clear all
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                val ids = if (selectedCategory == null) {
                                    null
                                } else {
                                    filteredRecords.map { it.pinyinId }
                                }
                                onDismiss()
                                onStartReview(ids)
                            },
                            enabled = filteredRecords.isNotEmpty(),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                                .testTag("wrong_notebook_start_review_button"),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = ErrorRose)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            AutoFitSingleLineText(
                                if (selectedCategory == null) {
                                    "开始错题复习闯关（${wrongRecords.size.coerceAtMost(10)} 题）"
                                } else {
                                    "复习本类错题（${filteredRecords.size.coerceAtMost(10)} 题）"
                                }
                            )
                        }
                        OutlinedButton(
                            onClick = { showClearConfirm = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                                .testTag("wrong_notebook_clear_button"),
                            shape = CircleShape,
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.wrong_notebook_clear_all),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("清空")
                        }
                    }

                    // Category filter pills
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChipPill(
                            label = "全部 (${wrongRecords.size})",
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null }
                        )
                        PinyinCategory.entries.forEach { cat ->
                            val count = wrongRecords.count { itemById[it.pinyinId]?.category == cat }
                            if (count > 0) {
                                FilterChipPill(
                                    label = "${cat.badge} ($count)",
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat }
                                )
                            }
                        }
                    }

                    // Scrollable list of wrong pinyin cards
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 6.dp)
                    ) {
                        items(
                            items = filteredRecords,
                            key = { it.pinyinId }
                        ) { record ->
                            val item = itemById[record.pinyinId]
                            val cat = item?.category
                            val accent = if (cat != null) categoryAccentColor(cat) else PrimaryCoral
                            val container = if (cat != null) categoryContainerColor(cat) else PrimaryPeachContainer
                            val modeTitle = remember(record.lastModeName) {
                                runCatching { QuizMode.valueOf(record.lastModeName).title }.getOrDefault("闯关")
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(NotebookCardShape)
                                    .background(MaterialTheme.colorScheme.surface, NotebookCardShape)
                                    .border(1.4.dp, accent.copy(alpha = 0.34f), NotebookCardShape)
                                    .padding(14.dp)
                                    .testTag("wrong_pinyin_item_${record.pinyinId}"),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(58.dp)
                                            .clip(SymbolTileShape)
                                            .background(adaptiveCardTint(container, accent, 0.24f), SymbolTileShape)
                                            .clickable { onSpeakPinyin(record.pinyinId) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = record.pinyinSymbol,
                                            fontFamily = FredokaFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = if (record.pinyinSymbol.length > 3) 18.sp else 26.sp,
                                            color = accent
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier.background(
                                                    adaptiveCardTint(ErrorRoseContainer, ErrorRose, 0.22f),
                                                    CircleShape
                                                )
                                            ) {
                                                Text(
                                                    text = "错 ${record.wrongCount} 次",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ErrorRose,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                            if (cat != null) {
                                                Box(
                                                    modifier = Modifier.background(
                                                        adaptiveCardTint(container, accent, 0.22f),
                                                        CircleShape
                                                    )
                                                ) {
                                                    Text(
                                                        text = cat.badge,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = accent,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = modeTitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (item != null) {
                                            Text(
                                                text = "${item.emoji} ${item.sampleWord}（${item.samplePinyin}）",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        val noteText = record.lastExplanation.ifBlank { item?.mnemonic.orEmpty() }
                                        if (noteText.isNotBlank()) {
                                            Text(
                                                text = noteText,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                if (record.lastSelectedOption.isNotBlank() && record.lastCorrectOption.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                adaptiveCardTint(HoneyGoldContainer, HoneyGold, 0.16f),
                                                RoundedCornerShape(12.dp)
                                            )
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "上次误选：${record.lastSelectedOption}   ·   正确答案：${record.lastCorrectOption}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onSpeakPinyin(record.pinyinId) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .height(48.dp),
                                        shape = CircleShape,
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                        border = BorderStroke(1.dp, TertiarySky.copy(alpha = 0.5f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TertiarySky)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        AutoFitSingleLineText(stringResource(R.string.wrong_notebook_listen))
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            onDismiss()
                                            onOpenDetail(record.pinyinId)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .height(48.dp),
                                        shape = CircleShape,
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                        border = BorderStroke(1.dp, PrimaryCoral.copy(alpha = 0.5f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryCoral)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        AutoFitSingleLineText(stringResource(R.string.wrong_notebook_learn_card))
                                    }
                                    Button(
                                        onClick = { onMarkMastered(record.pinyinId) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .height(48.dp)
                                            .testTag("wrong_pinyin_done_${record.pinyinId}"),
                                        shape = CircleShape,
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = adaptiveCardTint(SuccessGreenContainer, SuccessGreen, 0.25f),
                                            contentColor = SuccessGreen
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        AutoFitSingleLineText(stringResource(R.string.wrong_notebook_mark_done))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("清空错题小本本？") },
            text = { Text("确定要清空全部 ${wrongRecords.size} 个错题记录吗？之后闯关答错还会继续自动记录。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearConfirm = false
                        onClearAll()
                    }
                ) {
                    Text("确定清空", color = ErrorRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("先留着")
                }
            }
        )
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) {
        PrimaryCoral
    } else {
        MaterialTheme.colorScheme.surface
    }
    val fg = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg, CircleShape)
            .border(
                1.dp,
                if (selected) PrimaryCoral else MaterialTheme.colorScheme.outline,
                CircleShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            maxLines = 1
        )
    }
}
