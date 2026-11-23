package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.ui.text.font.FontWeight
import com.example.BuildConfig
import com.example.audio.TtsEngineState
import com.example.data.local.UserPreferences
import com.example.ui.components.AutoFitSingleLineText
import com.example.ui.components.adaptiveCardTint
import com.example.ui.components.isDarkPalette
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.BerryPlumContainer
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldContainer
import com.example.ui.theme.PrimaryCoral
import com.example.ui.theme.PrimaryPeachContainer
import com.example.ui.theme.SecondaryMintContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ParentGuideSheet(
    preferences: UserPreferences,
    ttsState: TtsEngineState,
    onSetSlowSpeech: (Boolean) -> Unit,
    onSetAutoPronounce: (Boolean) -> Unit,
    onSetToneChime: (Boolean) -> Unit,
    onTestVoice: () -> Unit,
    onOpenTtsInstall: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    onRetryAudio: () -> Unit,
    onRequestHiddenGallery: () -> Unit,
    onResetProgress: () -> Unit,
    onDismiss: () -> Unit
) {
    var showResetConfirm by remember { mutableStateOf(false) }
    var secretTapCount by remember { mutableIntStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "伴学设置与拼音教学贴士",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            TtsDiagnosticCard(
                ttsState = ttsState,
                onTestVoice = onTestVoice,
                onOpenTtsInstall = onOpenTtsInstall,
                onOpenTtsSettings = onOpenTtsSettings,
                onRetryAudio = onRetryAudio
            )

            SettingToggleRow(
                title = "慢速清晰朗读",
                subtitle = "放慢语音速度，方便初学者听清声母与韵母",
                checked = preferences.slowSpeech,
                onCheckedChange = onSetSlowSpeech,
                tag = "pref_slow_speech"
            )

            SettingToggleRow(
                title = "进入卡片自动发音",
                subtitle = "打开拼音详情页时自动朗读示范音",
                checked = preferences.autoPronounce,
                onCheckedChange = onSetAutoPronounce,
                tag = "pref_auto_pronounce"
            )

            SettingToggleRow(
                title = "声调音高旋律提示",
                subtitle = "伴随平/扬/拐/降旋律提示，加深四声印象",
                checked = preferences.toneChimeEnabled,
                onCheckedChange = onSetToneChime,
                tag = "pref_tone_chime"
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SecondaryMintContainer
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "伴学口诀：标调歌",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "有 a 不放过，无 a 找 o e；\ni u 并列标在后，单个韵母不用说。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PrimaryPeachContainer
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "伴学建议：声母轻短 · 韵母响亮",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "指导初学者时，注意 b p m f 等声母呼读轻而短；j q x y 与 ü 相拼时要去掉 ü 上两点（如 ju、qu、xu、yu）。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            OutlinedButton(
                onClick = { showResetConfirm = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("reset_progress_button"),
                shape = CircleShape,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRose)
            ) {
                Text("重置所有学习与星星进度")
            }

            // About & Special Dedication Card
            AboutDedicationCard(
                versionName = BuildConfig.VERSION_NAME
            )

            // Discreet hidden entry for parent custom gallery (long-press or tap 5 times)
            Text(
                text = "小雪学拼音 v${BuildConfig.VERSION_NAME} · 家长伴学配置（长按此处进入自定义图库）",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = {
                            secretTapCount += 1
                            if (secretTapCount >= 5) {
                                secretTapCount = 0
                                onRequestHiddenGallery()
                            }
                        },
                        onLongClick = {
                            secretTapCount = 0
                            onRequestHiddenGallery()
                        }
                    )
                    .padding(vertical = 10.dp)
                    .testTag("hidden_parent_gallery_entry")
            )

            Spacer(Modifier.height(14.dp))
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("确认重置进度？") },
            text = { Text("将会清空所有已掌握的拼音打卡、描红记录和星星数量，无法恢复哦。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetProgress()
                        showResetConfirm = false
                        onDismiss()
                    },
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text("确认重置", color = ErrorRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(tag)
            )
        }
    }
}

@Composable
private fun TtsDiagnosticCard(
    ttsState: TtsEngineState,
    onTestVoice: () -> Unit,
    onOpenTtsInstall: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    onRetryAudio: () -> Unit
) {
    val isReady = ttsState is TtsEngineState.Ready
    val bgColor = if (isReady) SuccessGreenContainer else HoneyGoldContainer
    val borderColor = if (isReady) SuccessGreen.copy(alpha = 0.5f) else HoneyGold

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        border = BorderStroke(1.2.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val statusTitle = when (ttsState) {
                is TtsEngineState.Checking -> "正在检测设备中文语音引擎..."
                is TtsEngineState.Ready -> "中文发音已就绪（${ttsState.engineLabel}）"
                is TtsEngineState.MissingChineseData -> "未检测到中文语音包（${ttsState.engineLabel ?: "系统语音"}）"
                is TtsEngineState.Unavailable -> "未检测到系统文字转语音（TTS）引擎"
            }
            Text(
                text = "🔊 发音引擎检测：$statusTitle",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF2B2420)
            )
            Text(
                text = if (isReady) {
                    "若音色不满意，可在系统“文字转语音（TTS）设置”中切换中文语音引擎，或点击试听检查音量。"
                } else {
                    "如果换新手机/平板后无法朗读，请点击下方安装中文语音包或在系统语音设置中启用中文 TTS 引擎。"
                },
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF544B45)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isReady) {
                    Button(
                        onClick = onTestVoice,
                        modifier = Modifier.minimumInteractiveComponentSize(),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                    ) {
                        Text("试听发音")
                    }
                } else {
                    Button(
                        onClick = onOpenTtsInstall,
                        modifier = Modifier.minimumInteractiveComponentSize(),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryCoral)
                    ) {
                        Text("安装语音包")
                    }
                }
                OutlinedButton(
                    onClick = onOpenTtsSettings,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                    shape = CircleShape
                ) {
                    Text("语音设置")
                }
                Spacer(Modifier.width(2.dp))
                OutlinedButton(
                    onClick = onRetryAudio,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                    shape = CircleShape
                ) {
                    Text("重测")
                }
            }
        }
    }
}

@Composable
private fun AboutDedicationCard(
    versionName: String
) {
    val dark = isDarkPalette()
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("about_dedication_card"),
        shape = RoundedCornerShape(22.dp),
        color = adaptiveCardTint(BerryPlumContainer, BerryPlum, 0.20f),
        border = BorderStroke(1.4.dp, BerryPlum.copy(alpha = 0.38f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                        tint = HoneyGold
                    )
                    AutoFitSingleLineText(
                        text = "关于版本 · 致孙嘉阳小朋友",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (dark) Color(0xFFE5DBFF) else BerryPlum,
                        modifier = Modifier.weight(1f)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = adaptiveCardTint(HoneyGoldContainer, HoneyGold, 0.24f),
                    border = BorderStroke(1.dp, HoneyGold.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = "v$versionName",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (dark) HoneyGold else Color(0xFF78350F),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = "「小雪学拼音」是专为孙嘉阳小朋友量身打造的学习小乐园。愿可爱的小雪能一直陪着嘉阳一起成长、一起学习，从认识每一个声母、韵母与四声调开始，在快乐拼读中打牢语文基础；在今后的每一段成长旅程里，勤学善思、力争上游，天天向上，闪闪发光！",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
