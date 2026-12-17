package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.VoiceCoachMode
import com.example.ui.VoiceCoachUiState
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.BerryPlumContainer
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.PrimaryCoral
import com.example.ui.theme.SecondaryMint
import com.example.ui.theme.TertiarySky

private val CoachCardShape = RoundedCornerShape(26.dp)
private val CoachTabShape = RoundedCornerShape(16.dp)

@Composable
fun XiaoxueVoiceCoachCard(
    targetKey: String,
    coachState: VoiceCoachUiState,
    accentColor: Color,
    subtitleTip: String,
    onStartCoach: (VoiceCoachMode) -> Unit,
    onStopCoach: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isThisPlaying = coachState.isPlaying && coachState.targetKey == targetKey
    var selectedMode by remember(targetKey) {
        mutableStateOf(
            if (coachState.targetKey == targetKey) coachState.mode else VoiceCoachMode.SLOW_DEMO
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("xiaoxue_voice_coach_card"),
        shape = CoachCardShape,
        color = adaptiveCardTint(BerryPlumContainer.copy(alpha = 0.72f), BerryPlum, 0.20f),
        border = BorderStroke(1.6.dp, BerryPlum.copy(alpha = 0.42f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(BerryPlum.copy(alpha = 0.16f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isThisPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.RecordVoiceOver,
                        contentDescription = "小雪语音教练",
                        tint = BerryPlum,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AutoFitSingleLineText(
                            text = "🎙️ 小雪语音教练",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = CircleShape,
                            color = HoneyGold.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = selectedMode.badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDarkPalette()) HoneyGold else Color(0xFF92400E),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    AutoFitSingleLineText(
                        text = subtitleTip,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 3 Voice Coach mode selector pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VoiceCoachMode.entries.forEach { mode ->
                    val activeMode = if (isThisPlaying) coachState.mode else selectedMode
                    val isSelected = activeMode == mode
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(CoachTabShape)
                            .clickable {
                                selectedMode = mode
                                onStartCoach(mode)
                            }
                            .testTag("voice_coach_mode_${mode.name.lowercase()}"),
                        shape = CoachTabShape,
                        color = if (isSelected) BerryPlum else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.2.dp,
                            if (isSelected) BerryPlum else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AutoFitSingleLineText(
                                text = mode.title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Text(
                text = (if (isThisPlaying) coachState.mode else selectedMode).description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AnimatedVisibility(visible = isThisPlaying) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                        .border(1.dp, BerryPlum.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val total = coachState.totalSteps.coerceAtLeast(1)
                    val progress = ((coachState.currentStepIndex + 1).toFloat() / total.toFloat()).coerceIn(0f, 1f)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "第 ${coachState.currentStepIndex + 1} / $total 步 · 跟小雪一起读",
                            style = MaterialTheme.typography.labelMedium,
                            color = BerryPlum
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = BerryPlum,
                        trackColor = BerryPlumContainer,
                        strokeCap = StrokeCap.Round
                    )
                    Text(
                        text = coachState.currentPrompt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Button(
                onClick = {
                    if (isThisPlaying) {
                        onStopCoach()
                    } else {
                        onStartCoach(selectedMode)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("voice_coach_action_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isThisPlaying) PrimaryCoral else accentColor
                )
            ) {
                Icon(
                    imageVector = if (isThisPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(6.dp))
                AutoFitSingleLineText(
                    text = if (isThisPlaying) "暂停语音教练" else "开始【${selectedMode.title}】"
                )
            }
        }
    }
}
