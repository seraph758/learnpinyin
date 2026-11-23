package com.example.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.CatRewardCard
import com.example.model.CatRewardsCatalog
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.PrimaryCoral
import com.example.ui.theme.PrimaryPeachContainer
import com.example.ui.theme.SecondaryMint
import com.example.ui.theme.SecondaryMintContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ParentMathGateDialog(
    onVerified: () -> Unit,
    onDismiss: () -> Unit
) {
    val factorA = remember { (4..9).random() }
    val factorB = remember { (4..9).random() }
    val expected = factorA * factorB
    var answerInput by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = PrimaryCoral)
                Text("家长身份验证")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "此入口为家长隐藏图库管理，请先答对下方乘法题，避免宝宝误入：",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PrimaryPeachContainer.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "$factorA × $factorB = ?",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryCoral,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
                OutlinedTextField(
                    value = answerInput,
                    onValueChange = {
                        answerInput = it.filter { ch -> ch.isDigit() }.take(3)
                        showError = false
                    },
                    label = { Text("请输入答案") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = showError,
                    supportingText = if (showError) {
                        { Text("答案不对哦，请再算一遍") }
                    } else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("parent_math_gate_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (answerInput.toIntOrNull() == expected) {
                        onVerified()
                    } else {
                        showError = true
                    }
                },
                modifier = Modifier.testTag("parent_math_gate_confirm")
            ) {
                Text("验证进入")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
fun CustomGalleryManagerDialog(
    customCards: List<CatRewardCard>,
    progressMap: Map<String, Int>,
    onAddCustomRewards: (items: List<Pair<Uri, String>>, pieceCount: Int, onFinished: (Int) -> Unit) -> Unit,
    onDeleteCustomReward: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var pendingUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var titleInput by remember { mutableStateOf("") }
    var selectedPieceCount by remember { mutableIntStateOf(CatRewardsCatalog.PIECES_PER_CARD) }
    var isSavingBatch by remember { mutableStateOf(false) }
    var lastSavedBanner by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 20)
    ) { uris ->
        if (uris.isNotEmpty()) {
            val wasEmpty = pendingUris.isEmpty()
            val existingSet = pendingUris.mapTo(mutableSetOf()) { it.toString() }
            val merged = pendingUris + uris.filter { existingSet.add(it.toString()) }
            pendingUris = merged
            lastSavedBanner = null
            if (wasEmpty) {
                titleInput = if (merged.size == 1) {
                    "专属奖励画片 #${customCards.size + 1}"
                } else {
                    "专属奖励画片"
                }
                selectedPieceCount = CatRewardsCatalog.PIECES_PER_CARD
            }
        }
    }

    Dialog(
        onDismissRequest = { if (!isSavingBatch) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 680.dp)
                .heightIn(max = 720.dp)
                .testTag("custom_gallery_manager_dialog"),
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.8.dp, PrimaryCoral.copy(alpha = 0.4f)),
            shadowElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PrimaryPeachContainer.copy(alpha = 0.65f))
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🔒 家长自定义奖励图库",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "支持一次多选图片，自动拆分成拼图碎片供宝宝闯关收集",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(shape = CircleShape, color = Color.White) {
                        IconButton(
                            onClick = { if (!isSavingBatch) onDismiss() },
                            enabled = !isSavingBatch,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("custom_gallery_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "关闭自定义图库",
                                tint = PrimaryCoral
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Button(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = !isSavingBatch,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .height(50.dp)
                                .testTag("custom_gallery_pick_photo_button"),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryCoral)
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (pendingUris.isEmpty()) {
                                    "从手机相册添加图片（支持多选）"
                                } else {
                                    "继续从相册追加更多图片"
                                }
                            )
                        }
                    }

                    val banner = lastSavedBanner
                    if (!banner.isNullOrBlank()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SecondaryMintContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = banner,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF1F4E46),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    if (pendingUris.isNotEmpty()) {
                        item {
                            PendingCustomRewardBatchConfigCard(
                                uris = pendingUris,
                                title = titleInput,
                                onTitleChange = { titleInput = it },
                                selectedPieceCount = selectedPieceCount,
                                onSelectPieceCount = { selectedPieceCount = it },
                                isSaving = isSavingBatch,
                                onRemoveUri = { index ->
                                    pendingUris = pendingUris.filterIndexed { i, _ -> i != index }
                                },
                                onConfirm = {
                                    val baseTitle = titleInput.trim().ifBlank { "专属奖励画片" }
                                    val startNumber = customCards.size + 1
                                    val batchItems = if (pendingUris.size == 1) {
                                        listOf(pendingUris.first() to baseTitle)
                                    } else {
                                        pendingUris.mapIndexed { idx, uri ->
                                            uri to "$baseTitle #${startNumber + idx}"
                                        }
                                    }
                                    isSavingBatch = true
                                    onAddCustomRewards(batchItems, selectedPieceCount) { savedCount ->
                                        isSavingBatch = false
                                        pendingUris = emptyList()
                                        lastSavedBanner = if (savedCount > 0) {
                                            "✅ 已成功添加 $savedCount 张图画！"
                                        } else {
                                            "⚠️ 图片读取失败，请重新选择"
                                        }
                                    }
                                },
                                onCancel = { pendingUris = emptyList() }
                            )
                        }
                    }

                    if (customCards.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = SecondaryMintContainer.copy(alpha = 0.7f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "还没有添加自定义图片哦！\n点击上方按钮可一次选 1 张或多张宝宝喜欢的玩具、绘本或宠物照片，应用会自动拆成 4 / 6 / 9 块拼图，优先安排在宝宝接下来的闯关奖励里。",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF1F4E46),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        }
                    } else {
                        item {
                            Text(
                                text = "已添加的自定义图画（${customCards.size} 张）",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        items(customCards, key = { it.id }) { card ->
                            val unlocked = (progressMap[card.id] ?: 0).coerceIn(0, card.pieceCount)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("custom_gallery_item_${card.id}"),
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    RewardCardImage(
                                        source = card.imageSource,
                                        contentDescription = card.title,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = card.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "拆分 ${card.pieceCount} 块（${card.gridRows}×${card.gridCols}） · 已收集 $unlocked/${card.pieceCount} 块",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteCustomReward(card.id) },
                                        enabled = !isSavingBatch,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("custom_gallery_delete_${card.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "删除${card.title}",
                                            tint = ErrorRose
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PendingCustomRewardBatchConfigCard(
    uris: List<Uri>,
    title: String,
    onTitleChange: (String) -> Unit,
    selectedPieceCount: Int,
    onSelectPieceCount: (Int) -> Unit,
    isSaving: Boolean,
    onRemoveUri: (Int) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    val isBatch = uris.size > 1

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(2.dp, SecondaryMint)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isBatch) "已选 ${uris.size} 张图片 · 批量设置拼图" else "设置拼图碎片样式",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SecondaryMint
            )

            if (isBatch) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(uris, key = { index, uri -> "${index}_$uri" }) { index, uri ->
                        PendingPhotoThumbnail(
                            uri = uri,
                            showRemoveButton = !isSaving,
                            onRemove = { onRemoveUri(index) }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { onTitleChange(it.take(16)) },
                    label = { Text("画片名称前缀（将自动编号 #1, #2…）") },
                    singleLine = true,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PendingPhotoThumbnail(
                        uri = uris.first(),
                        showRemoveButton = false,
                        onRemove = {}
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { onTitleChange(it.take(18)) },
                        label = { Text("画片名称") },
                        singleLine = true,
                        enabled = !isSaving,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isBatch) "每张图片拆分成几块拼图碎片：" else "拆分成几块拼图碎片：",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val options = listOf(4 to "4块 (2×2)", 6 to "6块 (2×3)", 9 to "9块 (3×3)")
                    options.forEach { (count, label) ->
                        val active = selectedPieceCount == count
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = !isSaving) { onSelectPieceCount(count) }
                                .testTag("piece_count_option_$count"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) SecondaryMint else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.2.dp, if (active) SecondaryMint else MaterialTheme.colorScheme.outline)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    enabled = !isSaving,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize(),
                    shape = CircleShape
                ) {
                    Text("取消")
                }
                Button(
                    onClick = onConfirm,
                    enabled = !isSaving,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("confirm_add_custom_reward"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryMint)
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("保存中...")
                    } else {
                        Text(if (isBatch) "全部添加 (${uris.size}张)" else "确认添加")
                    }
                }
            }
        }
    }
}

@Composable
private fun PendingPhotoThumbnail(
    uri: Uri,
    showRemoveButton: Boolean,
    onRemove: () -> Unit
) {
    val context = LocalContext.current
    val previewBitmap by produceState<ImageBitmap?>(initialValue = null, uri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, opts)?.asImageBitmap()
                }
            }.getOrNull()
        }
    }

    Box(modifier = Modifier.size(84.dp)) {
        val loaded = previewBitmap
        if (loaded != null) {
            Image(
                bitmap = loaded,
                contentDescription = "待添加图片预览",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .align(Alignment.BottomStart)
                    .clip(RoundedCornerShape(16.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .align(Alignment.BottomStart)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PrimaryPeachContainer)
            )
        }

        if (showRemoveButton) {
            Box(
                contentAlignment = Alignment.TopEnd,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(48.dp)
                    .clickable(onClick = onRemove)
            ) {
                Surface(
                    shape = CircleShape,
                    color = ErrorRose,
                    modifier = Modifier.size(24.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "移除此图片",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}
