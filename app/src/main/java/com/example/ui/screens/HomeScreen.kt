package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsVoice
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.TtsEngineState
import com.example.model.CatRewardsCatalog
import com.example.model.DailyTaskCatalog
import com.example.model.DailyTaskStatus
import com.example.model.EncouragementNote
import com.example.model.PinyinCategory
import com.example.model.PinyinItem
import com.example.ui.PinyinUiState
import com.example.ui.components.AsyncDrawableImage
import com.example.ui.components.AutoFitSingleLineText
import com.example.ui.components.CatRewardAlbumDialog
import com.example.ui.components.RewardCardImage
import com.example.ui.components.StarBadgePill
import com.example.ui.components.adaptiveCardTint
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryContainerColor
import com.example.ui.components.isDarkPalette
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.BerryPlumContainer
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldContainer
import com.example.ui.theme.PrimaryCoral
import com.example.ui.theme.PrimaryPeachContainer
import com.example.ui.theme.SecondaryMint
import com.example.ui.theme.SecondaryMintContainer
import com.example.ui.theme.TertiarySky
import com.example.ui.theme.TertiarySkyContainer

private val HomeCardShape30 = RoundedCornerShape(30.dp)
private val HomeCardShape28 = RoundedCornerShape(28.dp)
private val HomeCardShape26 = RoundedCornerShape(26.dp)
private val HomeCardShape22 = RoundedCornerShape(22.dp)
private val HomeIconShape20 = RoundedCornerShape(20.dp)
private val HomeIconShape18 = RoundedCornerShape(18.dp)
private val HomeIconShape16 = RoundedCornerShape(16.dp)
private val HeroScrimBrush = Brush.horizontalGradient(
    colors = listOf(
        Color(0xEBFFF4F8),
        Color(0xA6FFF4F8),
        Color.Transparent
    )
)

@Composable
fun HomeScreen(
    uiState: PinyinUiState,
    onOpenCategory: (PinyinCategory) -> Unit,
    onOpenDetail: (PinyinItem) -> Unit,
    onSpeakFeatured: (PinyinItem) -> Unit,
    onStartDailyTask: () -> Unit,
    onNavigateToBlend: () -> Unit,
    onNavigateToQuiz: () -> Unit,
    onNavigateToHanzi: () -> Unit = {},
    onOpenParentGuide: () -> Unit,
    onPlayCatMeow: (String) -> Unit,
    onNextEncouragement: () -> Unit,
    onSpeakEncouragement: () -> Unit,
    onOpenTtsInstall: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    onRetryAudio: () -> Unit,
    modifier: Modifier = Modifier,
    availableWidth: Dp = 400.dp
) {
    var showCatAlbum by remember { mutableStateOf(false) }
    val isTablet = availableWidth >= 680.dp
    val isWideTablet = availableWidth >= 860.dp
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = if (isTablet) 28.dp else 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Welcome Bar with Cute Cartoon Avatar
        item(key = "home_welcome_header", contentType = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AsyncDrawableImage(
                        resId = R.drawable.img_launcher_mascot,
                        contentDescription = "小雪卡通头像",
                        contentScale = ContentScale.Crop,
                        maxDimPx = 160,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .border(2.dp, PrimaryCoral.copy(alpha = 0.7f), CircleShape)
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 4.dp)
                    ) {
                        AutoFitSingleLineText(
                            text = "小雪学拼音",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            minFontSize = 14.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_app_title")
                        )
                        AutoFitSingleLineText(
                            text = "🐾 和小雪一起快乐学拼音",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            minFontSize = 8.5.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StarBadgePill(stars = uiState.stats.totalStars)
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface, CircleShape)
                            .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    ) {
                        IconButton(
                            onClick = onOpenParentGuide,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("parent_guide_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "伴学设置与指导",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        if (uiState.ttsState is TtsEngineState.MissingChineseData || uiState.ttsState is TtsEngineState.Unavailable) {
            item(key = "home_tts_notice", contentType = "banner") {
                TtsMissingNoticeBanner(
                    ttsState = uiState.ttsState,
                    onOpenTtsInstall = onOpenTtsInstall,
                    onOpenTtsSettings = onOpenTtsSettings,
                    onRetryAudio = onRetryAudio
                )
            }
        }

        // Hero Banner + Daily Featured Spotlight (side-by-side on tablets)
        if (isTablet) {
            item(key = "home_hero_and_featured_tablet", contentType = "hero_tablet") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HeroGardenBanner(
                        masteredCount = uiState.masteredCount,
                        totalCount = uiState.allItems.size,
                        modifier = Modifier
                            .weight(1.3f)
                            .fillMaxHeight()
                    )
                    DailyFeaturedCard(
                        featured = uiState.dailyFeaturedItem,
                        onOpenDetail = onOpenDetail,
                        onSpeakFeatured = onSpeakFeatured,
                        verticalLayout = true,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        } else {
            item(key = "home_hero_banner", contentType = "hero") {
                HeroGardenBanner(
                    masteredCount = uiState.masteredCount,
                    totalCount = uiState.allItems.size,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item(key = "home_daily_featured", contentType = "featured") {
                DailyFeaturedCard(
                    featured = uiState.dailyFeaturedItem,
                    onOpenDetail = onOpenDetail,
                    onSpeakFeatured = onSpeakFeatured,
                    verticalLayout = false,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Daily Task Card (5 random Pinyin questions -> extra Red Flowers)
        item(key = "home_daily_task", contentType = "daily_task") {
            DailyTaskHomeCard(
                status = uiState.dailyTaskStatus,
                onStartDailyTask = onStartDailyTask
            )
        }

        // Encouragement Station dedicated for Sun Jiayang & Xiaoxue
        item(key = "home_encouragement_station", contentType = "encouragement") {
            EncouragementStationCard(
                note = uiState.currentEncouragement,
                onSpeakEncouragement = onSpeakEncouragement,
                onNextEncouragement = onNextEncouragement
            )
        }

        // Section: Three Pinyin Kingdoms
        item(key = "home_kingdoms_header", contentType = "section_title") {
            Text(
                text = "🌈 拼音三座小岛",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (isWideTablet) {
            item(key = "home_kingdoms_row", contentType = "kingdom_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    PinyinCategory.entries.forEach { category ->
                        KingdomCard(
                            category = category,
                            mastered = uiState.masteredCountFor(category),
                            previewLetters = previewForCategory(category),
                            compactVertical = true,
                            onClick = { onOpenCategory(category) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        } else {
            items(
                items = PinyinCategory.entries,
                key = { "kingdom_${it.name}" },
                contentType = { "kingdom_card" }
            ) { category ->
                KingdomCard(
                    category = category,
                    mastered = uiState.masteredCountFor(category),
                    previewLetters = previewForCategory(category),
                    compactVertical = false,
                    onClick = { onOpenCategory(category) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Section: Interactive Play & Practice Modes
        item(key = "home_practice_header", contentType = "section_title") {
            Text(
                text = "🎈 趣味练习营",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item(key = "home_quick_actions", contentType = "quick_actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                QuickActionTile(
                    title = "小雪小火车",
                    subtitle = "声母+韵母连读",
                    icon = Icons.Rounded.Extension,
                    accent = SecondaryMint,
                    container = SecondaryMintContainer,
                    tag = "home_blend_card",
                    onClick = onNavigateToBlend,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    title = "闯关赢星星",
                    subtitle = "6种玩法 · 10题挑战",
                    icon = Icons.Rounded.SportsEsports,
                    accent = BerryPlum,
                    container = BerryPlumContainer,
                    tag = "home_quiz_card",
                    onClick = onNavigateToQuiz,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item(key = "home_hanzi_entry", contentType = "hanzi_entry") {
            val hanziMastered = uiState.hanziMasteredCount
            val hanziTotal = uiState.allHanziItems.size
            val cardBg = adaptiveCardTint(TertiarySkyContainer.copy(alpha = 0.72f), TertiarySky, 0.18f)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(HomeCardShape26)
                    .background(cardBg, HomeCardShape26)
                    .border(1.8.dp, TertiarySky.copy(alpha = 0.45f), HomeCardShape26)
                    .clickable(onClick = onNavigateToHanzi)
                    .padding(16.dp)
                    .testTag("home_hanzi_card"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(HomeIconShape16)
                        .background(
                            if (isDarkPalette()) MaterialTheme.colorScheme.surface else Color.White,
                            HomeIconShape16
                        )
                        .border(1.5.dp, TertiarySky.copy(alpha = 0.45f), HomeIconShape16),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Brush,
                        contentDescription = "小学识字与笔画部首课堂",
                        tint = TertiarySky,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AutoFitSingleLineText(
                            text = "✍️ 小学识字 · 笔画部首",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Box(
                            modifier = Modifier.background(
                                TertiarySky.copy(alpha = 0.15f),
                                CircleShape
                            )
                        ) {
                            Text(
                                text = "已学会 $hanziMastered/$hanziTotal",
                                style = MaterialTheme.typography.labelSmall,
                                color = TertiarySky,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    AutoFitSingleLineText(
                        text = "一年级笔画笔顺 · 偏旁合合乐 · 小雪语音教练",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "进入小学识字课堂",
                    tint = TertiarySky
                )
            }
        }

        item(key = "home_cat_album", contentType = "cat_album") {
            val cards = uiState.allRewardCards
            val progressMap = uiState.rewardProgressMap
            val unlockedTotal = CatRewardsCatalog.totalUnlockedPieces(cards, progressMap)
            val totalPossible = CatRewardsCatalog.totalPossiblePieces(cards)
            val completedCards = CatRewardsCatalog.completedCardsCount(cards, progressMap)
            val firstCompletedCard = cards.firstOrNull { card ->
                (progressMap[card.id] ?: 0) >= card.pieceCount
            }
            val cardBg = adaptiveCardTint(PrimaryPeachContainer.copy(alpha = 0.72f), PrimaryCoral, 0.20f)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(HomeCardShape26)
                    .background(cardBg, HomeCardShape26)
                    .border(1.8.dp, PrimaryCoral.copy(alpha = 0.42f), HomeCardShape26)
                    .clickable { showCatAlbum = true }
                    .padding(16.dp)
                    .testTag("home_cat_album_card"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (firstCompletedCard != null) {
                    RewardCardImage(
                        source = firstCompletedCard.imageSource,
                        contentDescription = "小雪拼图画册封面",
                        modifier = Modifier
                            .size(56.dp)
                            .clip(HomeIconShape16)
                            .border(1.5.dp, Color.White, HomeIconShape16)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(HomeIconShape16)
                            .background(
                                if (isDarkPalette()) MaterialTheme.colorScheme.surface else Color.White,
                                HomeIconShape16
                            )
                            .border(1.5.dp, PrimaryCoral.copy(alpha = 0.4f), HomeIconShape16),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = "小雪神秘拼图画册",
                            tint = PrimaryCoral,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    AutoFitSingleLineText(
                        text = "🎁 小雪神秘拼图画册",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                    AutoFitSingleLineText(
                        text = "已集齐 $completedCards/${cards.size} 张 · 碎片 $unlockedTotal/$totalPossible",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "打开小雪拼图画册",
                    tint = PrimaryCoral
                )
            }
        }

        item(key = "home_bottom_spacer", contentType = "spacer") { Spacer(Modifier.height(10.dp)) }
    }

    if (showCatAlbum) {
        CatRewardAlbumDialog(
            cards = uiState.allRewardCards,
            progressMap = uiState.rewardProgressMap,
            onPlayMeow = onPlayCatMeow,
            onDismiss = { showCatAlbum = false }
        )
    }
}

@Composable
private fun TtsMissingNoticeBanner(
    ttsState: TtsEngineState,
    onOpenTtsInstall: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    onRetryAudio: () -> Unit
) {
    val isMissingData = ttsState is TtsEngineState.MissingChineseData
    val dark = isDarkPalette()
    val bannerInk = if (dark) HoneyGold else Color(0xFF78350F)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(adaptiveCardTint(HoneyGoldContainer, HoneyGold, 0.20f), HomeCardShape22)
            .border(1.5.dp, HoneyGold, HomeCardShape22)
            .padding(14.dp)
            .testTag("tts_missing_banner"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.SettingsVoice,
                contentDescription = null,
                tint = bannerInk
            )
            AutoFitSingleLineText(
                text = if (isMissingData) {
                    "未检测到中文语音包，拼音朗读暂时无声"
                } else {
                    "未检测到系统文字转语音（TTS）引擎"
                },
                style = MaterialTheme.typography.titleMedium,
                color = bannerInk,
                modifier = Modifier.weight(1f)
            )
        }
        Text(
            text = "请在系统“文字转语音（TTS）”中下载或启用中文（普通话）语音包，然后点击重新检测即可正常发音。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = if (isMissingData) onOpenTtsInstall else onOpenTtsSettings,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("tts_install_data_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryCoral)
            ) {
                AutoFitSingleLineText(if (isMissingData) "安装中文语音包" else "打开语音设置")
            }
            OutlinedButton(
                onClick = onOpenTtsSettings,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("tts_open_settings_button"),
                shape = CircleShape
            ) {
                AutoFitSingleLineText("语音设置")
            }
            OutlinedButton(
                onClick = onRetryAudio,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("tts_retry_button"),
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "重新检测语音",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun previewForCategory(category: PinyinCategory): String = when (category) {
    PinyinCategory.INITIALS -> "b p m f · d t n l"
    PinyinCategory.FINALS -> "a o e i u ü · ai ei"
    PinyinCategory.WHOLE_SYLLABLES -> "zhi chi shi · yi wu yu"
}

@Composable
private fun HeroGardenBanner(
    masteredCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    val progressFraction = if (totalCount == 0) 0f else (masteredCount.toFloat() / totalCount).coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(194.dp)
            .clip(HomeCardShape30)
            .border(2.dp, MaterialTheme.colorScheme.outline, HomeCardShape30)
    ) {
        AsyncDrawableImage(
            resId = R.drawable.img_hero_garden,
            contentDescription = "小雪学拼音彩虹草地插画",
            contentScale = ContentScale.Crop,
            maxDimPx = 640,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HeroScrimBrush)
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .background(HoneyGoldContainer, CircleShape)
                    .border(1.2.dp, HoneyGold.copy(alpha = 0.5f), CircleShape)
            ) {
                Text(
                    text = "🐾 已掌握 $masteredCount / $totalCount 个拼音",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF78350F),
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }

            Column(modifier = Modifier.fillMaxWidth(0.66f)) {
                AutoFitSingleLineText(
                    text = "和小雪一起",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFF33262A),
                    modifier = Modifier.fillMaxWidth()
                )
                AutoFitSingleLineText(
                    text = "开启拼音大冒险",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFF33262A),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(11.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.9f))
                ) {
                    if (progressFraction > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFraction)
                                .fillMaxHeight()
                                .background(PrimaryCoral, CircleShape)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyFeaturedCard(
    featured: PinyinItem,
    onOpenDetail: (PinyinItem) -> Unit,
    onSpeakFeatured: (PinyinItem) -> Unit,
    verticalLayout: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = categoryAccentColor(featured.category)
    val softBg = adaptiveCardTint(categoryContainerColor(featured.category), accent, 0.22f)
    Box(
        modifier = modifier
            .clip(HomeCardShape30)
            .background(MaterialTheme.colorScheme.surface, HomeCardShape30)
            .border(2.dp, accent.copy(alpha = 0.4f), HomeCardShape30)
            .clickable { onOpenDetail(featured) }
            .testTag("daily_featured_card")
    ) {
        if (verticalLayout) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = HoneyGold,
                            modifier = Modifier.size(18.dp)
                        )
                        AutoFitSingleLineText(
                            text = "今日小明星 · ${featured.category.badge}",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(accent, CircleShape)
                    ) {
                        IconButton(
                            onClick = { onSpeakFeatured(featured) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("daily_speak_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "听今日拼音发音",
                                tint = Color.White
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(softBg, HomeIconShape20),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = featured.symbol,
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 36.sp,
                            color = accent
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        AutoFitSingleLineText(
                            text = "${featured.emoji} ${featured.sampleWord} (${featured.samplePinyin})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(4.dp))
                        AutoFitSingleLineText(
                            text = featured.mnemonic,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            minFontSize = 8.5.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .background(softBg, HomeIconShape20),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = featured.symbol,
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 34.sp,
                        color = accent
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = HoneyGold,
                            modifier = Modifier.size(16.dp)
                        )
                        AutoFitSingleLineText(
                            text = "今日小明星 · ${featured.category.badge}",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    AutoFitSingleLineText(
                        text = "${featured.emoji} ${featured.sampleWord} (${featured.samplePinyin})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                    AutoFitSingleLineText(
                        text = featured.mnemonic,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        minFontSize = 8.5.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(accent, CircleShape)
                ) {
                    IconButton(
                        onClick = { onSpeakFeatured(featured) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("daily_speak_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "听今日拼音发音",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KingdomCard(
    category: PinyinCategory,
    mastered: Int,
    previewLetters: String,
    compactVertical: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = categoryAccentColor(category)
    val container = adaptiveCardTint(categoryContainerColor(category), accent, 0.22f)
    val letterGlyph = when (category) {
        PinyinCategory.INITIALS -> "b"
        PinyinCategory.FINALS -> "ā"
        PinyinCategory.WHOLE_SYLLABLES -> "yi"
    }
    Box(
        modifier = modifier
            .clip(HomeCardShape28)
            .background(MaterialTheme.colorScheme.surface, HomeCardShape28)
            .border(1.8.dp, accent.copy(alpha = 0.28f), HomeCardShape28)
            .clickable(onClick = onClick)
            .testTag("kingdom_card_${category.name.lowercase()}")
    ) {
        if (compactVertical) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(container, HomeIconShape16),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = letterGlyph,
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = accent
                        )
                    }
                    Box(modifier = Modifier.background(container, CircleShape)) {
                        Text(
                            text = "$mastered/${category.totalCount}",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                AutoFitSingleLineText(
                    text = category.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )
                AutoFitSingleLineText(
                    text = category.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )
                AutoFitSingleLineText(
                    text = previewLetters,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FredokaFontFamily,
                        fontSize = 14.sp
                    ),
                    color = accent,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .background(container, HomeIconShape18),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = letterGlyph,
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = accent
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AutoFitSingleLineText(
                            text = category.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Box(modifier = Modifier.background(container, CircleShape)) {
                            Text(
                                text = "$mastered/${category.totalCount}",
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    AutoFitSingleLineText(
                        text = category.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(4.dp))
                    AutoFitSingleLineText(
                        text = previewLetters,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FredokaFontFamily,
                            fontSize = 14.sp
                        ),
                        color = accent,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "进入${category.title}",
                    tint = accent
                )
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    container: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dark = isDarkPalette()
    val cardBg = adaptiveCardTint(container, accent, 0.20f)
    Column(
        modifier = modifier
            .clip(HomeCardShape28)
            .background(cardBg, HomeCardShape28)
            .border(1.8.dp, accent.copy(alpha = 0.32f), HomeCardShape28)
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag(tag),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(
                    if (dark) MaterialTheme.colorScheme.surface else Color.White.copy(alpha = 0.88f),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(24.dp)
            )
        }
        AutoFitSingleLineText(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth()
        )
        AutoFitSingleLineText(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun EncouragementStationCard(
    note: EncouragementNote,
    onSpeakEncouragement: () -> Unit,
    onNextEncouragement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dark = isDarkPalette()
    val warmBg = adaptiveCardTint(HoneyGoldContainer.copy(alpha = 0.56f), HoneyGold, 0.16f)
    val badgeBg = adaptiveCardTint(PrimaryPeachContainer, PrimaryCoral, 0.22f)
    val titleColor = if (dark) HoneyGold else Color(0xFF78350F)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(warmBg, HomeCardShape28)
            .border(1.8.dp, HoneyGold.copy(alpha = 0.58f), HomeCardShape28)
            .padding(16.dp)
            .testTag("home_encouragement_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(badgeBg, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = "小雪的加油鼓励",
                        tint = PrimaryCoral,
                        modifier = Modifier.size(19.dp)
                    )
                }
                AutoFitSingleLineText(
                    text = "🌟 小雪加油鼓励站",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = titleColor,
                    modifier = Modifier.weight(1f)
                )
            }
            Box(
                modifier = Modifier
                    .background(badgeBg, CircleShape)
                    .border(1.dp, PrimaryCoral.copy(alpha = 0.35f), CircleShape)
            ) {
                Text(
                    text = note.badge,
                    style = MaterialTheme.typography.labelMedium,
                    color = PrimaryCoral,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            AutoFitSingleLineText(
                text = note.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = note.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onSpeakEncouragement,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("speak_encouragement_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryCoral)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                AutoFitSingleLineText("听小雪鼓励")
            }
            OutlinedButton(
                onClick = onNextEncouragement,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("next_encouragement_button"),
                shape = CircleShape,
                border = BorderStroke(1.4.dp, HoneyGold.copy(alpha = 0.8f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = titleColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(4.dp))
                AutoFitSingleLineText("换一句", color = titleColor)
            }
        }
    }
}

@Composable
private fun DailyTaskHomeCard(
    status: DailyTaskStatus,
    onStartDailyTask: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dark = isDarkPalette()
    val totalSteps = DailyTaskCatalog.QUESTIONS_PER_DAY
    val completedToday = status.isCompletedToday
    val cardBg = if (completedToday) {
        adaptiveCardTint(SecondaryMintContainer.copy(alpha = 0.65f), SecondaryMint, 0.20f)
    } else {
        adaptiveCardTint(PrimaryPeachContainer.copy(alpha = 0.68f), PrimaryCoral, 0.20f)
    }
    val borderColor = if (completedToday) {
        SecondaryMint.copy(alpha = 0.55f)
    } else {
        PrimaryCoral.copy(alpha = 0.52f)
    }
    val accent = if (completedToday) SecondaryMint else PrimaryCoral
    val flowerChipBg = if (dark) MaterialTheme.colorScheme.surface else Color.White.copy(alpha = 0.92f)
    val streakInk = if (dark) HoneyGold else Color(0xFF78350F)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(HomeCardShape28)
            .background(cardBg, HomeCardShape28)
            .border(1.8.dp, borderColor, HomeCardShape28)
            .clickable(onClick = onStartDailyTask)
            .padding(16.dp)
            .testTag("home_daily_task_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(flowerChipBg, CircleShape)
                        .border(1.2.dp, accent.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (completedToday) "💐" else "🌸",
                        fontSize = 18.sp
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    AutoFitSingleLineText(
                        text = "每日拼音任务",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                    AutoFitSingleLineText(
                        text = if (completedToday) {
                            "今日 5 题已完成 (${status.correctCount}/$totalSteps 正确)"
                        } else {
                            "随机 5 题 · 额外赢 +2~3 朵小红花"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        minFontSize = 8.5.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (status.streakDays > 0) {
                    Row(
                        modifier = Modifier
                            .background(adaptiveCardTint(HoneyGoldContainer, HoneyGold, 0.24f), CircleShape)
                            .border(1.dp, HoneyGold.copy(alpha = 0.6f), CircleShape)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = "连续打卡天数",
                            tint = HoneyGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${status.streakDays}天",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = streakInk,
                            maxLines = 1
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .background(flowerChipBg, CircleShape)
                        .border(1.2.dp, PrimaryCoral.copy(alpha = 0.55f), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("daily_task_flower_badge"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "🌸", fontSize = 14.sp)
                    Text(
                        text = "${status.totalRedFlowers} 朵",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryCoral,
                        maxLines = 1
                    )
                }
            }
        }

        // 5-Step Progress Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (step in 1..totalSteps) {
                val done = step <= status.answeredCount
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .background(
                            color = if (done) accent else flowerChipBg,
                            shape = CircleShape
                        )
                        .border(
                            width = 1.2.dp,
                            color = if (done) accent else accent.copy(alpha = 0.35f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (done) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "第${step}题已完成",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Text(
                            text = "$step",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AutoFitSingleLineText(
                text = if (completedToday) {
                    "明日再来领新花朵，也可再练一遍！"
                } else if (status.answeredCount == 0) {
                    "全对 5 题最高可摘 +3 🌸 小红花哦"
                } else {
                    "还差 ${status.remainingCount} 题就能摘下今日小红花！"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (completedToday) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                minFontSize = 8.5.sp,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = onStartDailyTask,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(44.dp)
                    .testTag("home_daily_task_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
            ) {
                AutoFitSingleLineText(
                    text = when {
                        completedToday -> "再练一次"
                        status.answeredCount > 0 -> "继续 (${status.answeredCount}/$totalSteps)"
                        else -> "去答题"
                    },
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

