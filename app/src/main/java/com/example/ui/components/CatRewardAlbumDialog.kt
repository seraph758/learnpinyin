package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.CatRewardCard
import com.example.model.CatRewardsCatalog
import com.example.model.RewardImageSource
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.BerryPlumContainer
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldContainer
import com.example.ui.theme.PrimaryCoral
import com.example.ui.theme.PrimaryPeachContainer
import com.example.ui.theme.SecondaryMint
import com.example.ui.theme.SecondaryMintContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun RewardCardImage(
    source: RewardImageSource,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    when (source) {
        is RewardImageSource.Drawable -> {
            AsyncDrawableImage(
                resId = source.resId,
                contentDescription = contentDescription,
                contentScale = contentScale,
                maxDimPx = 480,
                modifier = modifier
            )
        }
        is RewardImageSource.LocalFile -> {
            val cachedImmediately = remember(source.filePath) {
                AppBitmapCache.get("file_${source.filePath}_480")
            }
            val bitmap by produceState<ImageBitmap?>(initialValue = cachedImmediately, source.filePath) {
                if (value == null) {
                    value = withContext(Dispatchers.IO) {
                        AppBitmapCache.decodeSampledFile(source.filePath, maxDimPx = 480)
                    }
                }
            }
            val loaded = bitmap
            if (loaded != null) {
                Image(
                    bitmap = loaded,
                    contentDescription = contentDescription,
                    contentScale = contentScale,
                    modifier = modifier
                )
            } else {
                Box(
                    modifier = modifier.background(adaptiveCardTint(PrimaryPeachContainer, PrimaryCoral)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Image,
                        contentDescription = contentDescription,
                        tint = PrimaryCoral,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CatPuzzleThumbnail(
    card: CatRewardCard,
    unlockedPieces: Int,
    modifier: Modifier = Modifier
) {
    val totalInCard = card.pieceCount.coerceAtLeast(1)
    val clamped = unlockedPieces.coerceIn(0, totalInCard)
    val isComplete = clamped >= totalInCard
    val rows = card.gridRows
    val cols = card.gridCols
    val dark = isDarkPalette()
    val tileBackdrop = if (dark) Color(0xFF3A2B32) else Color(0xFFFCE8F0)
    val tileCardSurface = if (dark) Color(0xFF4B3740) else Color(0xFFFFFFFF)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(22.dp))
            .background(tileBackdrop)
    ) {
        if (clamped == 0) {
            // Completely hidden mystery cover before first piece is unlocked
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = if (dark) {
                                listOf(Color(0xFF422A36), Color(0xFF332638))
                            } else {
                                listOf(Color(0xFFFFE5EE), Color(0xFFF3E8FF))
                            }
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (dark) Color(0xFF563746) else Color.White,
                        border = BorderStroke(1.5.dp, PrimaryCoral.copy(alpha = 0.45f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = "神秘盲盒画片",
                            tint = PrimaryCoral,
                            modifier = Modifier
                                .padding(12.dp)
                                .size(30.dp)
                        )
                    }
                    AutoFitSingleLineText(
                        text = "神秘盲盒 · ${totalInCard}块碎片",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (dark) Color(0xFFFFC1D1) else PrimaryCoral,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            RewardCardImage(
                source = card.imageSource,
                contentDescription = card.title,
                modifier = Modifier.fillMaxSize()
            )

            if (!isComplete) {
                Column(modifier = Modifier.fillMaxSize()) {
                    for (row in 0 until rows) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            for (col in 0 until cols) {
                                val pieceIdx = row * cols + col
                                val isPieceUnlocked = pieceIdx < clamped
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(if (isPieceUnlocked) Color.Transparent else tileBackdrop)
                                        .padding(2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (!isPieceUnlocked) {
                                        Surface(
                                            shape = RoundedCornerShape(if (cols >= 3) 10.dp else 14.dp),
                                            color = tileCardSurface,
                                            border = BorderStroke(1.2.dp, PrimaryCoral.copy(alpha = 0.4f)),
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            Column(
                                                modifier = Modifier.fillMaxSize(),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = "🧩",
                                                    fontSize = if (cols >= 3) 14.sp else 18.sp
                                                )
                                                Text(
                                                    text = if (rows <= 2 && cols <= 2) "碎片 ${pieceIdx + 1}" else "${pieceIdx + 1}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = PrimaryCoral,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Surface(
                    shape = CircleShape,
                    color = HoneyGoldContainer,
                    border = BorderStroke(1.2.dp, HoneyGold),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "✨ 已集齐",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF78350F),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CatRewardAlbumDialog(
    cards: List<CatRewardCard>,
    progressMap: Map<String, Int>,
    onPlayMeow: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val completedCount = CatRewardsCatalog.completedCardsCount(cards, progressMap)
    val totalUnlockedPieces = CatRewardsCatalog.totalUnlockedPieces(cards, progressMap)
    val totalPossiblePieces = CatRewardsCatalog.totalPossiblePieces(cards)
    val dark = isDarkPalette()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 720.dp)
                .heightIn(max = 700.dp)
                .testTag("cat_reward_album_dialog"),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(2.dp, PrimaryCoral.copy(alpha = 0.45f)),
            shadowElevation = 6.dp
        ) {
            BoxWithConstraints {
                val useTwoColumns = maxWidth >= 560.dp

                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(adaptiveCardTint(PrimaryPeachContainer.copy(alpha = 0.72f), PrimaryCoral, 0.22f))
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
                                text = "🎁 小雪神秘拼图画册",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.fillMaxWidth()
                            )
                            AutoFitSingleLineText(
                                text = "已集齐 $completedCount / ${cards.size} 张 · 碎片 $totalUnlockedPieces / $totalPossiblePieces",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("cat_album_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "关闭小雪画册",
                                    tint = PrimaryCoral
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = {
                            if (totalPossiblePieces == 0) 0f
                            else totalUnlockedPieces.toFloat() / totalPossiblePieces
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = PrimaryCoral,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round
                    )

                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (useTwoColumns) {
                            val pairs = cards.chunked(2)
                            items(pairs.size, key = { idx -> "row_${pairs[idx].first().id}" }) { rowIdx ->
                                val rowCards = pairs[rowIdx]
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    rowCards.forEachIndexed { colIdx, card ->
                                        val globalIndex = rowIdx * 2 + colIdx
                                        val pieces = (progressMap[card.id] ?: 0).coerceIn(0, card.pieceCount)
                                        CatAlbumCardItem(
                                            card = card,
                                            cardIndex = globalIndex,
                                            unlockedPieces = pieces,
                                            onClick = {
                                                if (pieces > 0) {
                                                    onPlayMeow(card.meowPhrase)
                                                }
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (rowCards.size == 1) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        } else {
                            items(cards.size, key = { idx -> cards[idx].id }) { idx ->
                                val card = cards[idx]
                                val pieces = (progressMap[card.id] ?: 0).coerceIn(0, card.pieceCount)
                                CatAlbumCardItem(
                                    card = card,
                                    cardIndex = idx,
                                    unlockedPieces = pieces,
                                    onClick = {
                                        if (pieces > 0) {
                                            onPlayMeow(card.meowPhrase)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = adaptiveCardTint(SecondaryMintContainer, SecondaryMint, 0.2f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "💡 每次完成 10 道闯关即可获得 1 块神秘碎片，答对 8 题及以上直接奖励 2 块碎片哦！",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (dark) Color(0xFFB5F0E3) else Color(0xFF1F4E46),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CatAlbumCardItem(
    card: CatRewardCard,
    cardIndex: Int,
    unlockedPieces: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isUnlockedAny = unlockedPieces > 0
    val isComplete = unlockedPieces >= card.pieceCount
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        modifier = modifier
            .bouncyPressScale(interactionSource)
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                enabled = isUnlockedAny,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .testTag("cat_album_item_${card.id}"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.8.dp,
            color = if (isComplete) HoneyGold else if (isUnlockedAny) PrimaryCoral.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline
        ),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CatPuzzleThumbnail(
                card = card,
                unlockedPieces = unlockedPieces,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    AutoFitSingleLineText(
                        text = if (isUnlockedAny) card.title else "神秘盲盒画片 #${cardIndex + 1}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                    AutoFitSingleLineText(
                        text = when {
                            isComplete -> card.caption
                            isUnlockedAny -> "已解锁 $unlockedPieces/${card.pieceCount} 块，点我听小雪欢呼"
                            else -> "闯关赢碎片，揭开神秘惊喜！"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = if (isUnlockedAny) adaptiveCardTint(BerryPlumContainer, BerryPlum, 0.24f) else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Icon(
                        imageVector = if (isUnlockedAny) Icons.AutoMirrored.Rounded.VolumeUp else Icons.Rounded.Lock,
                        contentDescription = if (isUnlockedAny) "听小雪欢呼声" else "未解锁",
                        tint = if (isUnlockedAny) BerryPlum else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(18.dp)
                    )
                }
            }
        }
    }
}
