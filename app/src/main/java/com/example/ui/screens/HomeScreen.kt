package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsVoice
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.TtsEngineState
import com.example.model.CatRewardsCatalog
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

@Composable
fun HomeScreen(
    uiState: PinyinUiState,
    onOpenCategory: (PinyinCategory) -> Unit,
    onOpenDetail: (PinyinItem) -> Unit,
    onSpeakFeatured: (PinyinItem) -> Unit,
    onNavigateToBlend: () -> Unit,
    onNavigateToQuiz: () -> Unit,
    onOpenParentGuide: () -> Unit,
    onPlayCatMeow: (String) -> Unit,
    onNextEncouragement: () -> Unit,
    onSpeakEncouragement: () -> Unit,
    onOpenTtsInstall: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    onRetryAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCatAlbum by remember { mutableStateOf(false) }
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isTablet = maxWidth >= 680.dp
        val isWideTablet = maxWidth >= 860.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = if (isTablet) 28.dp else 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top Welcome Bar with Cute Cartoon Avatar
            item(key = "home_welcome_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AsyncDrawableImage(
                            resId = R.drawable.img_launcher_mascot,
                            contentDescription = "小雪卡通头像",
                            contentScale = ContentScale.Crop,
                            maxDimPx = 192,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .border(2.5.dp, PrimaryCoral.copy(alpha = 0.7f), CircleShape)
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        ) {
                            AutoFitSingleLineText(
                                text = "小雪学拼音",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_app_title")
                            )
                            AutoFitSingleLineText(
                                text = "🐾 和小雪一起快乐学拼音",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StarBadgePill(stars = uiState.stats.totalStars)
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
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
                item(key = "home_tts_notice") {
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
                item(key = "home_hero_and_featured_tablet") {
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
                item(key = "home_hero_banner") {
                    HeroGardenBanner(
                        masteredCount = uiState.masteredCount,
                        totalCount = uiState.allItems.size,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item(key = "home_daily_featured") {
                    DailyFeaturedCard(
                        featured = uiState.dailyFeaturedItem,
                        onOpenDetail = onOpenDetail,
                        onSpeakFeatured = onSpeakFeatured,
                        verticalLayout = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Encouragement Station dedicated for Sun Jiayang & Xiaoxue
            item(key = "home_encouragement_station") {
                EncouragementStationCard(
                    note = uiState.currentEncouragement,
                    onSpeakEncouragement = onSpeakEncouragement,
                    onNextEncouragement = onNextEncouragement
                )
            }

            // Section: Three Pinyin Kingdoms
            item(key = "home_kingdoms_header") {
                Text(
                    text = "🌈 拼音三座小岛",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item(key = "home_kingdoms_list") {
                val categories = PinyinCategory.entries
                if (isWideTablet) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        categories.forEach { category ->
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
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        categories.forEach { category ->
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
                }
            }

            // Section: Interactive Play & Practice Modes
            item(key = "home_practice_header") {
                Text(
                    text = "🎈 趣味练习营",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item(key = "home_quick_actions") {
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

            item(key = "home_cat_album") {
                val cards = uiState.allRewardCards
                val progressMap = uiState.rewardProgressMap
                val unlockedTotal = CatRewardsCatalog.totalUnlockedPieces(cards, progressMap)
                val totalPossible = CatRewardsCatalog.totalPossiblePieces(cards)
                val completedCards = CatRewardsCatalog.completedCardsCount(cards, progressMap)
                val firstCompletedCard = cards.firstOrNull { card ->
                    (progressMap[card.id] ?: 0) >= card.pieceCount
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .clickable { showCatAlbum = true }
                        .testTag("home_cat_album_card"),
                    shape = RoundedCornerShape(26.dp),
                    color = adaptiveCardTint(PrimaryPeachContainer.copy(alpha = 0.72f), PrimaryCoral, 0.20f),
                    border = BorderStroke(1.8.dp, PrimaryCoral.copy(alpha = 0.42f)),
                    shadowElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (firstCompletedCard != null) {
                            RewardCardImage(
                                source = firstCompletedCard.imageSource,
                                contentDescription = "小雪拼图画册封面",
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.5.dp, Color.White, RoundedCornerShape(16.dp))
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isDarkPalette()) MaterialTheme.colorScheme.surface else Color.White
                                    )
                                    .border(1.5.dp, PrimaryCoral.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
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
            }

            item(key = "home_bottom_spacer") { Spacer(Modifier.height(12.dp)) }
        }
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
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tts_missing_banner"),
        shape = RoundedCornerShape(22.dp),
        color = adaptiveCardTint(HoneyGoldContainer, HoneyGold, 0.20f),
        border = BorderStroke(1.5.dp, HoneyGold)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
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
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(194.dp)
        ) {
            AsyncDrawableImage(
                resId = R.drawable.img_hero_garden,
                contentDescription = "小雪学拼音彩虹草地插画",
                contentScale = ContentScale.Crop,
                maxDimPx = 768,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xEBFFF4F8),
                                Color(0xA6FFF4F8),
                                Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = HoneyGoldContainer,
                    border = BorderStroke(1.2.dp, HoneyGold.copy(alpha = 0.5f))
                ) {
                    AutoFitSingleLineText(
                        text = "🐾 已掌握 $masteredCount / $totalCount 个拼音",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF78350F),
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
                    LinearProgressIndicator(
                        progress = {
                            if (totalCount == 0) 0f else masteredCount.toFloat() / totalCount
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(11.dp)
                            .clip(CircleShape),
                        color = PrimaryCoral,
                        trackColor = Color.White.copy(alpha = 0.9f),
                        strokeCap = StrokeCap.Round
                    )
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
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(30.dp))
            .clickable { onOpenDetail(featured) }
            .testTag("daily_featured_card"),
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(2.dp, accent.copy(alpha = 0.4f)),
        shadowElevation = 0.dp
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
                    Surface(shape = CircleShape, color = accent) {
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
                            .clip(RoundedCornerShape(20.dp))
                            .background(softBg),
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
                        .clip(RoundedCornerShape(20.dp))
                        .background(softBg),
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
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Surface(shape = CircleShape, color = accent) {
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
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onClick)
            .testTag("kingdom_card_${category.name.lowercase()}"),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.8.dp, accent.copy(alpha = 0.28f)),
        shadowElevation = 0.dp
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
                            .clip(RoundedCornerShape(16.dp))
                            .background(container),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (category) {
                                PinyinCategory.INITIALS -> "b"
                                PinyinCategory.FINALS -> "ā"
                                PinyinCategory.WHOLE_SYLLABLES -> "yi"
                            },
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = accent
                        )
                    }
                    Surface(shape = CircleShape, color = container) {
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
                        .clip(RoundedCornerShape(18.dp))
                        .background(container),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when (category) {
                            PinyinCategory.INITIALS -> "b"
                            PinyinCategory.FINALS -> "ā"
                            PinyinCategory.WHOLE_SYLLABLES -> "yi"
                        },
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
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(shape = CircleShape, color = container) {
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
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    container: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dark = isDarkPalette()
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(28.dp),
        color = adaptiveCardTint(container, accent, 0.20f),
        border = BorderStroke(1.8.dp, accent.copy(alpha = 0.32f)),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (dark) MaterialTheme.colorScheme.surface else Color.White.copy(alpha = 0.88f)),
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

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_encouragement_card"),
        shape = RoundedCornerShape(28.dp),
        color = warmBg,
        border = BorderStroke(1.8.dp, HoneyGold.copy(alpha = 0.58f)),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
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
                            .clip(CircleShape)
                            .background(badgeBg),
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
                Surface(
                    shape = CircleShape,
                    color = badgeBg,
                    border = BorderStroke(1.dp, PrimaryCoral.copy(alpha = 0.35f))
                ) {
                    AutoFitSingleLineText(
                        text = note.badge,
                        style = MaterialTheme.typography.labelMedium,
                        color = PrimaryCoral,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            AnimatedContent(
                targetState = note,
                transitionSpec = {
                    fadeIn(animationSpec = tween(160)) togetherWith fadeOut(animationSpec = tween(120))
                },
                label = "encouragementNoteTransition"
            ) { current ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AutoFitSingleLineText(
                        text = current.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = current.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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
}

