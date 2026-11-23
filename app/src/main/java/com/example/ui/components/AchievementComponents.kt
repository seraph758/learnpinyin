package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.BadgeTier
import com.example.model.PinyinAchievementsCatalog
import com.example.model.PinyinMasterBadge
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
import com.example.ui.theme.TertiarySky
import com.example.ui.theme.TertiarySkyContainer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class BadgeVisualStyle(
    val accent: Color,
    val ringColor: Color,
    val container: Color,
    val icon: ImageVector
)

private fun badgeVisualStyle(tier: BadgeTier): BadgeVisualStyle = when (tier) {
    BadgeTier.SPROUT -> BadgeVisualStyle(
        accent = SecondaryMint,
        ringColor = Color(0xFF8BEAD5),
        container = SecondaryMintContainer,
        icon = Icons.Rounded.Star
    )
    BadgeTier.EXPLORER -> BadgeVisualStyle(
        accent = TertiarySky,
        ringColor = Color(0xFF9CD0FF),
        container = TertiarySkyContainer,
        icon = Icons.Rounded.Explore
    )
    BadgeTier.EXPERT -> BadgeVisualStyle(
        accent = PrimaryCoral,
        ringColor = Color(0xFFFFB2C4),
        container = PrimaryPeachContainer,
        icon = Icons.Rounded.Psychology
    )
    BadgeTier.MASTER -> BadgeVisualStyle(
        accent = BerryPlum,
        ringColor = Color(0xFFCBB6FF),
        container = BerryPlumContainer,
        icon = Icons.Rounded.MilitaryTech
    )
    BadgeTier.CHAMPION -> BadgeVisualStyle(
        accent = Color(0xFFD97706),
        ringColor = Color(0xFFFDE08D),
        container = HoneyGoldContainer,
        icon = Icons.Rounded.EmojiEvents
    )
    BadgeTier.GRANDMASTER -> BadgeVisualStyle(
        accent = ErrorRose,
        ringColor = HoneyGold,
        container = ErrorRoseContainer,
        icon = Icons.Rounded.WorkspacePremium
    )
}

@Composable
fun PinyinBadgeEmblem(
    badge: PinyinMasterBadge,
    unlocked: Boolean,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val style = badgeVisualStyle(badge.tier)
    val dark = isDarkPalette()
    val scale by animateFloatAsState(
        targetValue = if (unlocked) 1f else 0.94f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 360f),
        label = "badgeEmblemScale"
    )

    Box(
        modifier = modifier
            .size(size)
            .scale(scale),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val outerR = this.size.minDimension / 2f

            // Subtle outer scalloped medal silhouette
            val points = 12
            val outerScallop = outerR * 0.96f
            val innerScallop = outerR * 0.84f
            val path = Path()
            for (i in 0 until points * 2) {
                val angle = (i * PI / points).toFloat() - (PI / 2f).toFloat()
                val r = if (i % 2 == 0) outerScallop else innerScallop
                val pt = Offset(center.x + r * cos(angle), center.y + r * sin(angle))
                if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
            }
            path.close()

            if (unlocked) {
                drawPath(
                    path = path,
                    brush = Brush.linearGradient(
                        colors = listOf(style.ringColor, style.accent)
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(style.accent, style.accent.copy(alpha = 0.88f)),
                        center = center,
                        radius = outerR * 0.72f
                    ),
                    radius = outerR * 0.72f,
                    center = center
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.72f),
                    radius = outerR * 0.72f,
                    center = center,
                    style = Stroke(width = (outerR * 0.07f).coerceAtLeast(1.5f))
                )
            } else {
                val lockedFill = if (dark) Color(0xFF392B31) else Color(0xFFF3E9ED)
                val lockedStroke = if (dark) Color(0xFF5D4851) else Color(0xFFD6C2CA)
                drawPath(path = path, color = lockedFill)
                drawPath(
                    path = path,
                    color = lockedStroke,
                    style = Stroke(width = (outerR * 0.05f).coerceAtLeast(1.2f))
                )
                drawCircle(
                    color = lockedStroke.copy(alpha = 0.45f),
                    radius = outerR * 0.68f,
                    center = center,
                    style = Stroke(width = 1.2f)
                )
            }
        }

        Icon(
            imageVector = if (unlocked) style.icon else Icons.Rounded.Lock,
            contentDescription = if (unlocked) badge.title else "${badge.title}（未解锁）",
            tint = if (unlocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.size(size * 0.43f)
        )

        if (unlocked) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                border = BorderStroke(1.dp, style.accent),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((size * 0.34f).coerceAtLeast(16.dp))
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "已解锁",
                    tint = style.accent,
                    modifier = Modifier.padding(1.dp)
                )
            }
        }
    }
}

@Composable
fun QuizAchievementBannerCard(
    completedQuizzes: Int,
    onOpenAchievements: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badges = PinyinAchievementsCatalog.badges
    val unlocked = PinyinAchievementsCatalog.unlockedBadges(completedQuizzes)
    val highest = PinyinAchievementsCatalog.currentHighestBadge(completedQuizzes)
    val nextBadge = PinyinAchievementsCatalog.nextLockedBadge(completedQuizzes)
    val progress = PinyinAchievementsCatalog.progressFractionToNext(completedQuizzes)
    val accent = highest?.let { badgeVisualStyle(it.tier).accent } ?: PrimaryCoral
    val tintBg = highest?.let { adaptiveCardTint(badgeVisualStyle(it.tier).container, accent, 0.22f) }
        ?: adaptiveCardTint(HoneyGoldContainer, HoneyGold, 0.20f)
    val interactionSource = remember { MutableInteractionSource() }
    val dark = isDarkPalette()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .bouncyPressScale(interactionSource)
            .clip(RoundedCornerShape(26.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onOpenAchievements
            )
            .testTag("quiz_achievement_banner"),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.8.dp, accent.copy(alpha = 0.40f)),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(tintBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = "拼音小达人勋章",
                            tint = accent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        AutoFitSingleLineText(
                            text = if (highest != null) {
                                "🏅 当前勋章：${highest.title}"
                            } else {
                                "🏅 拼音小达人勋章馆"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                        AutoFitSingleLineText(
                            text = if (nextBadge != null) {
                                val remain = (nextBadge.requiredQuizzes - completedQuizzes).coerceAtLeast(1)
                                "已解锁 ${unlocked.size}/${badges.size} 枚 · 再闯 $remain 关解锁【${nextBadge.title}】"
                            } else {
                                "🎉 太厉害了！${badges.size} 枚小达人勋章全部点亮！"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = tintBg,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        AutoFitSingleLineText(
                            text = "勋章墙",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (dark && highest == null) HoneyGold else accent
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "打开拼音小达人勋章墙",
                            tint = if (dark && highest == null) HoneyGold else accent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(CircleShape),
                color = accent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                badges.forEach { badge ->
                    val isBadgeUnlocked = PinyinAchievementsCatalog.isUnlocked(badge, completedQuizzes)
                    val badgeStyle = badgeVisualStyle(badge.tier)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("achievement_mini_${badge.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PinyinBadgeEmblem(
                            badge = badge,
                            unlocked = isBadgeUnlocked,
                            size = 42.dp
                        )
                        AutoFitSingleLineText(
                            text = "${badge.requiredQuizzes}关",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isBadgeUnlocked) FontWeight.Bold else FontWeight.Medium,
                            color = if (isBadgeUnlocked) badgeStyle.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NewlyUnlockedBadgesCard(
    badges: List<PinyinMasterBadge>,
    onOpenAchievements: () -> Unit,
    onSpeakCheer: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (badges.isEmpty()) return
    val primaryBadge = badges.last()
    val style = badgeVisualStyle(primaryBadge.tier)
    val dark = isDarkPalette()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("quiz_newly_unlocked_badge_card"),
        shape = RoundedCornerShape(26.dp),
        color = adaptiveCardTint(HoneyGoldContainer, HoneyGold, 0.24f),
        border = BorderStroke(2.dp, HoneyGold),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PinyinBadgeEmblem(
                badge = primaryBadge,
                unlocked = true,
                size = 72.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = adaptiveCardTint(style.container, style.accent, 0.26f)
                ) {
                    AutoFitSingleLineText(
                        text = "🏅 解锁新勋章 · ${primaryBadge.rankLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = style.accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                AutoFitSingleLineText(
                    text = badges.joinToString(" & ") { "【${it.title}】" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (dark) HoneyGold else Color(0xFF78350F),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = primaryBadge.cheerPhrase,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onSpeakCheer(primaryBadge.cheerPhrase) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("new_badge_cheer_audio_button"),
                        shape = CircleShape,
                        border = BorderStroke(1.2.dp, style.accent.copy(alpha = 0.55f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "听勋章祝贺语音",
                            tint = style.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        AutoFitSingleLineText("听祝贺", color = style.accent)
                    }
                    OutlinedButton(
                        onClick = onOpenAchievements,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("new_badge_open_wall_button"),
                        shape = CircleShape,
                        border = BorderStroke(1.2.dp, HoneyGold)
                    ) {
                        AutoFitSingleLineText("查看勋章墙")
                    }
                }
            }
        }
    }
}

@Composable
fun PinyinAchievementWallDialog(
    completedQuizzes: Int,
    onSpeakCheer: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val badges = PinyinAchievementsCatalog.badges
    val unlockedCount = PinyinAchievementsCatalog.unlockedBadges(completedQuizzes).size
    val highest = PinyinAchievementsCatalog.currentHighestBadge(completedQuizzes)
    val nextBadge = PinyinAchievementsCatalog.nextLockedBadge(completedQuizzes)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 720.dp)
                .heightIn(max = 720.dp)
                .testTag("achievement_wall_dialog"),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(2.dp, HoneyGold.copy(alpha = 0.65f)),
            shadowElevation = 6.dp
        ) {
            BoxWithConstraints {
                val useTwoColumns = maxWidth >= 560.dp

                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(adaptiveCardTint(HoneyGoldContainer.copy(alpha = 0.72f), HoneyGold, 0.22f))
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
                                text = "🏅 拼音小达人勋章墙",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.fillMaxWidth()
                            )
                            AutoFitSingleLineText(
                                text = "已获 $unlockedCount / ${badges.size} 枚勋章 · 已完成 $completedQuizzes 次闯关",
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
                                    .testTag("achievement_wall_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "关闭勋章墙",
                                    tint = PrimaryCoral
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { unlockedCount.toFloat() / badges.size.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = HoneyGold,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round
                    )

                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = adaptiveCardTint(PrimaryPeachContainer, PrimaryCoral, 0.18f),
                                border = BorderStroke(1.2.dp, PrimaryCoral.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = HoneyGold,
                                        modifier = Modifier.size(26.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        AutoFitSingleLineText(
                                            text = if (highest != null) {
                                                "当前最高荣誉：【${highest.title}】"
                                            } else {
                                                "还没点亮勋章，快来闯关吧！"
                                            },
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        AutoFitSingleLineText(
                                            text = if (nextBadge != null) {
                                                "下一目标：【${nextBadge.title}】（需累计完成 ${nextBadge.requiredQuizzes} 关）"
                                            } else {
                                                "你已经集齐全部勋章，是最棒的拼音小达人！"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }

                        if (useTwoColumns) {
                            val pairs = badges.chunked(2)
                            items(pairs.size) { rowIdx ->
                                val rowBadges = pairs[rowIdx]
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowBadges.forEach { badge ->
                                        AchievementBadgeDetailCard(
                                            badge = badge,
                                            completedQuizzes = completedQuizzes,
                                            onClick = {
                                                if (PinyinAchievementsCatalog.isUnlocked(badge, completedQuizzes)) {
                                                    onSpeakCheer(badge.cheerPhrase)
                                                }
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (rowBadges.size == 1) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        } else {
                            items(badges.size) { idx ->
                                val badge = badges[idx]
                                AchievementBadgeDetailCard(
                                    badge = badge,
                                    completedQuizzes = completedQuizzes,
                                    onClick = {
                                        if (PinyinAchievementsCatalog.isUnlocked(badge, completedQuizzes)) {
                                            onSpeakCheer(badge.cheerPhrase)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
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
private fun AchievementBadgeDetailCard(
    badge: PinyinMasterBadge,
    completedQuizzes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val unlocked = PinyinAchievementsCatalog.isUnlocked(badge, completedQuizzes)
    val style = badgeVisualStyle(badge.tier)
    val interactionSource = remember { MutableInteractionSource() }
    val clampedCount = completedQuizzes.coerceIn(0, badge.requiredQuizzes)
    val badgeProgress = clampedCount.toFloat() / badge.requiredQuizzes.toFloat()

    Surface(
        modifier = modifier
            .bouncyPressScale(interactionSource)
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                enabled = unlocked,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .testTag("achievement_card_${badge.id}"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (unlocked) 2.dp else 1.4.dp,
            color = if (unlocked) style.accent.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline
        ),
        shadowElevation = if (unlocked) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PinyinBadgeEmblem(
                badge = badge,
                unlocked = unlocked,
                size = 64.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (unlocked) {
                            adaptiveCardTint(style.container, style.accent, 0.24f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    ) {
                        AutoFitSingleLineText(
                            text = "${badge.rankLabel} · ${if (unlocked) "已解锁" else "未解锁"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (unlocked) style.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                    if (unlocked) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "点击听勋章语音祝贺",
                            tint = style.accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                AutoFitSingleLineText(
                    text = badge.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = badge.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { badgeProgress },
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(CircleShape),
                        color = if (unlocked) style.accent else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round
                    )
                    Text(
                        text = "$clampedCount/${badge.requiredQuizzes}关",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (unlocked) style.accent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
