package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.DailyTaskCatalog
import com.example.model.DailyTaskSessionState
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

private val DailyDialogShape32 = RoundedCornerShape(32.dp)
private val DailyCardShape26 = RoundedCornerShape(26.dp)
private val DailyCardShape22 = RoundedCornerShape(22.dp)
private val DailyCardShape20 = RoundedCornerShape(20.dp)

@Composable
fun DailyTaskDialog(
    session: DailyTaskSessionState,
    onReplayAudio: () -> Unit,
    onSubmitAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onPlayCelebration: () -> Unit,
    onDismiss: () -> Unit
) {
    if (session is DailyTaskSessionState.Idle) return

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 680.dp)
                .heightIn(max = 720.dp)
                .testTag("daily_task_dialog"),
            shape = DailyDialogShape32,
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(2.dp, PrimaryCoral.copy(alpha = 0.48f)),
            shadowElevation = 8.dp
        ) {
            when (session) {
                is DailyTaskSessionState.Active -> DailyTaskActiveContent(
                    state = session,
                    onReplayAudio = onReplayAudio,
                    onSubmitAnswer = onSubmitAnswer,
                    onNextQuestion = onNextQuestion,
                    onDismiss = onDismiss
                )
                is DailyTaskSessionState.Completed -> DailyTaskCompletedContent(
                    state = session,
                    onPlayCelebration = onPlayCelebration,
                    onDismiss = onDismiss
                )
                DailyTaskSessionState.Idle -> Unit
            }
        }
    }
}

@Composable
private fun DailyTaskActiveContent(
    state: DailyTaskSessionState.Active,
    onReplayAudio: () -> Unit,
    onSubmitAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onDismiss: () -> Unit
) {
    val question = state.questions.getOrNull(state.currentIndex) ?: return
    val answered = state.selectedOptionIndex != null
    val isCorrect = state.selectedOptionIndex == question.correctIndex
    val totalDayQuestions = if (state.isPracticeReplay) {
        state.questions.size.coerceAtLeast(1)
    } else {
        DailyTaskCatalog.QUESTIONS_PER_DAY
    }
    val offsetBefore = if (state.isPracticeReplay) {
        0
    } else {
        (DailyTaskCatalog.QUESTIONS_PER_DAY - state.questions.size).coerceAtLeast(0)
    }
    val questionNumber = (offsetBefore + state.currentIndex + 1).coerceIn(1, totalDayQuestions)
    val progressFraction = (questionNumber.toFloat() / totalDayQuestions.toFloat()).coerceIn(0f, 1f)
    val dark = isDarkPalette()

    Column(modifier = Modifier.fillMaxWidth()) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(adaptiveCardTint(PrimaryPeachContainer.copy(alpha = 0.78f), PrimaryCoral, 0.22f))
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AutoFitSingleLineText(
                    text = "🌸 每日拼音任务 · 第 $questionNumber/$totalDayQuestions 题",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                if (state.isPracticeReplay) {
                                    adaptiveCardTint(SecondaryMintContainer, SecondaryMint, 0.24f)
                                } else {
                                    adaptiveCardTint(HoneyGoldContainer, HoneyGold, 0.24f)
                                },
                                CircleShape
                            )
                            .border(
                                1.dp,
                                if (state.isPracticeReplay) SecondaryMint.copy(alpha = 0.5f) else HoneyGold.copy(alpha = 0.6f),
                                CircleShape
                            )
                    ) {
                        Text(
                            text = if (state.isPracticeReplay) "巩固加练" else "赢小红花 🌸",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (state.isPracticeReplay) {
                                SecondaryMint
                            } else if (dark) {
                                HoneyGold
                            } else {
                                Color(0xFF78350F)
                            },
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                    AutoFitSingleLineText(
                        text = question.mode.title,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("daily_task_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "暂退出每日任务",
                        tint = PrimaryCoral
                    )
                }
            }
        }

        // 2-Box lightweight progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progressFraction)
                    .fillMaxHeight()
                    .background(PrimaryCoral)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Prompt Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, DailyCardShape26)
                    .border(1.5.dp, MaterialTheme.colorScheme.outline, DailyCardShape26)
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(text = question.emojiHint, fontSize = 46.sp)
                Text(
                    text = question.promptText,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                SoundButton(
                    text = "再听一遍",
                    onClick = onReplayAudio,
                    accentColor = TertiarySky,
                    modifier = Modifier.testTag("daily_task_replay_audio")
                )
            }

            // 2x2 Options Grid
            val rows = question.options.chunked(2)
            rows.forEachIndexed { rowIdx, pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEachIndexed { colIdx, opt ->
                        val optIndex = rowIdx * 2 + colIdx
                        val isSelected = state.selectedOptionIndex == optIndex
                        val isRightOpt = optIndex == question.correctIndex

                        val bg = when {
                            !answered -> MaterialTheme.colorScheme.surface
                            isRightOpt -> adaptiveCardTint(SuccessGreenContainer, SuccessGreen, 0.24f)
                            isSelected -> adaptiveCardTint(ErrorRoseContainer, ErrorRose, 0.24f)
                            else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                        }
                        val borderColor = when {
                            !answered -> MaterialTheme.colorScheme.outline
                            isRightOpt -> SuccessGreen
                            isSelected -> ErrorRose
                            else -> MaterialTheme.colorScheme.outline
                        }
                        val textColor = when {
                            !answered -> MaterialTheme.colorScheme.onSurface
                            isRightOpt -> SuccessGreen
                            isSelected -> ErrorRose
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }

                        val optionInteraction = remember(optIndex, state.currentIndex) { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(84.dp)
                                .bouncyPressScale(optionInteraction)
                                .clip(DailyCardShape22)
                                .background(bg, DailyCardShape22)
                                .border(2.dp, borderColor, DailyCardShape22)
                                .clickable(
                                    enabled = !answered,
                                    interactionSource = optionInteraction,
                                    indication = androidx.compose.material3.ripple()
                                ) { onSubmitAnswer(optIndex) }
                                .padding(8.dp)
                                .testTag("daily_task_option_$optIndex"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = opt,
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (opt.length > 6) 17.sp else 26.sp,
                                color = textColor,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Immediate Feedback + Next Button
            AnimatedVisibility(visible = answered) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isCorrect) {
                                adaptiveCardTint(SuccessGreenContainer, SuccessGreen, 0.22f)
                            } else {
                                adaptiveCardTint(HoneyGoldContainer, HoneyGold, 0.22f)
                            },
                            DailyCardShape20
                        )
                        .border(
                            1.5.dp,
                            if (isCorrect) SuccessGreen.copy(alpha = 0.45f) else HoneyGold.copy(alpha = 0.6f),
                            DailyCardShape20
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = if (isCorrect) SuccessGreen else HoneyGold
                        )
                        AutoFitSingleLineText(
                            text = if (isCorrect) "答对啦！离小红花更近一步！" else "没关系，记住小口诀再试试：",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isCorrect) SuccessGreen else if (dark) HoneyGold else Color(0xFF78350F),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        text = question.explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val isLast = state.currentIndex == state.questions.lastIndex
                    Button(
                        onClick = onNextQuestion,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .height(48.dp)
                            .testTag("daily_task_next_button"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLast) PrimaryCoral else if (isCorrect) SuccessGreen else HoneyGold
                        )
                    ) {
                        AutoFitSingleLineText(
                            text = when {
                                !isLast -> "下一题"
                                state.isPracticeReplay -> "完成今日加练"
                                else -> "完成并领小红花 🌸"
                            },
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyTaskCompletedContent(
    state: DailyTaskSessionState.Completed,
    onPlayCelebration: () -> Unit,
    onDismiss: () -> Unit
) {
    val dark = isDarkPalette()
    val peachTint = adaptiveCardTint(PrimaryPeachContainer.copy(alpha = 0.72f), PrimaryCoral, 0.22f)
    val goldTint = adaptiveCardTint(HoneyGoldContainer.copy(alpha = 0.75f), HoneyGold, 0.22f)
    val mintTint = adaptiveCardTint(SecondaryMintContainer.copy(alpha = 0.75f), SecondaryMint, 0.20f)
    val perfectScore = state.correctCount >= state.totalQuestions

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(22.dp)
            .testTag("daily_task_completed_view"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        AsyncDrawableImage(
            resId = R.drawable.img_mascot_cheer,
            contentDescription = "小雪为每日任务欢呼",
            contentScale = ContentScale.Crop,
            maxDimPx = 360,
            modifier = Modifier
                .size(132.dp)
                .clip(CircleShape)
                .border(2.5.dp, PrimaryCoral.copy(alpha = 0.5f), CircleShape)
                .clickable(onClick = onPlayCelebration)
        )

        AutoFitSingleLineText(
            text = when {
                state.alreadyClaimedBefore -> "🌟 巩固加练完成啦！"
                perfectScore -> "🎉 今日全对大满贯！"
                else -> "🌸 今日拼音任务完成！"
            },
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = if (state.alreadyClaimedBefore) {
                "今日答对 ${state.correctCount} / ${state.totalQuestions} 题。今日小红花已全部收入囊中啦，小雪为认真的嘉阳鼓掌！"
            } else {
                "今日 5 题随机挑战答对 ${state.correctCount} / ${state.totalQuestions} 题，小雪特别为你送上额外小红花奖励！"
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        // Newly earned flowers + stars spotlight
        if (!state.alreadyClaimedBefore) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(peachTint, DailyCardShape22)
                        .border(1.8.dp, PrimaryCoral.copy(alpha = 0.55f), DailyCardShape22)
                        .padding(vertical = 14.dp, horizontal = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "🌸", fontSize = 28.sp)
                    AutoFitSingleLineText(
                        text = "+${state.earnedFlowers} 朵小红花",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryCoral,
                        textAlign = TextAlign.Center
                    )
                    AutoFitSingleLineText(
                        text = if (perfectScore) "全对特别加奖！" else "每日坚持奖励",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(goldTint, DailyCardShape22)
                        .border(1.8.dp, HoneyGold.copy(alpha = 0.6f), DailyCardShape22)
                        .padding(vertical = 14.dp, horizontal = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "⭐", fontSize = 28.sp)
                    AutoFitSingleLineText(
                        text = "+${state.earnedStars} 颗小星星",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (dark) HoneyGold else Color(0xFF92400E),
                        textAlign = TextAlign.Center
                    )
                    AutoFitSingleLineText(
                        text = "同步计入总星星",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Cumulative flowers & streak
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(mintTint, DailyCardShape20)
                .border(1.4.dp, SecondaryMint.copy(alpha = 0.45f), DailyCardShape20)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = "🌸", fontSize = 20.sp)
                Column {
                    Text(
                        text = "累计小红花",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${state.totalRedFlowers} 朵",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryCoral
                    )
                }
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(28.dp)
                    .background(SecondaryMint.copy(alpha = 0.35f))
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = HoneyGold,
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(
                        text = "累计打卡",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${state.streakDays} 天",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (dark) HoneyGold else Color(0xFF78350F)
                    )
                }
            }
        }

        // Warm note for Jiayang & Xiaoxue
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, DailyCardShape20)
                .border(1.2.dp, PrimaryCoral.copy(alpha = 0.3f), DailyCardShape20)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = PrimaryCoral,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "每天一点点，嘉阳和小雪一起变成拼音小明星，明天也要记得来摘小红花哦！",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Button(
            onClick = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .height(50.dp)
                .testTag("daily_task_done_button"),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryCoral)
        ) {
            AutoFitSingleLineText(
                text = "太棒啦，回首页",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
