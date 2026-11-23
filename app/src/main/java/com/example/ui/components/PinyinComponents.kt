package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PinyinCategory
import com.example.model.PinyinTone
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldContainer
import com.example.ui.theme.PrimaryCoral
import com.example.ui.theme.PrimaryPeachContainer
import com.example.ui.theme.SecondaryMint
import com.example.ui.theme.SecondaryMintContainer
import com.example.ui.theme.TertiarySky
import com.example.ui.theme.TertiarySkyContainer

fun categoryAccentColor(category: PinyinCategory): Color = when (category) {
    PinyinCategory.INITIALS -> PrimaryCoral
    PinyinCategory.FINALS -> SecondaryMint
    PinyinCategory.WHOLE_SYLLABLES -> TertiarySky
}

fun categoryContainerColor(category: PinyinCategory): Color = when (category) {
    PinyinCategory.INITIALS -> PrimaryPeachContainer
    PinyinCategory.FINALS -> SecondaryMintContainer
    PinyinCategory.WHOLE_SYLLABLES -> TertiarySkyContainer
}

@Composable
fun isDarkPalette(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

@Composable
fun adaptiveCardTint(lightContainer: Color, accent: Color, darkAlpha: Float = 0.18f): Color {
    return if (isDarkPalette()) {
        accent.copy(alpha = darkAlpha).compositeOver(MaterialTheme.colorScheme.surface)
    } else {
        lightContainer
    }
}

/**
 * Automatically shrinks font size smoothly to keep labels/titles/subtitles on a single line
 * without orphan 1-2 character wrapping on narrow phone screens or larger font scales.
 */
@Composable
fun AutoFitSingleLineText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign = TextAlign.Start,
    minFontSize: TextUnit = 10.sp
) {
    val resolvedColor = if (color != Color.Unspecified) color else LocalContentColor.current
    val baseStyle = style.merge(
        TextStyle(
            color = resolvedColor,
            fontWeight = fontWeight ?: style.fontWeight
        )
    )
    val baseFontSp = if (baseStyle.fontSize != TextUnit.Unspecified) baseStyle.fontSize.value else 14f
    val minFontSp = minOf(baseFontSp, minFontSize.value)
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    val boxAlignment = when (textAlign) {
        TextAlign.Center -> Alignment.Center
        TextAlign.End -> Alignment.CenterEnd
        else -> Alignment.CenterStart
    }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = boxAlignment
    ) {
        val maxPx = if (constraints.hasBoundedWidth) constraints.maxWidth else Int.MAX_VALUE
        val fittedSizeSp = remember(text, baseStyle, maxPx, density.fontScale, minFontSp) {
            if (maxPx == Int.MAX_VALUE || maxPx <= 0) {
                baseFontSp
            } else {
                var candidate = baseFontSp
                while (candidate > minFontSp) {
                    val result = textMeasurer.measure(
                        text = text,
                        style = baseStyle.copy(fontSize = candidate.sp),
                        maxLines = 1,
                        softWrap = false,
                        constraints = Constraints(maxWidth = Int.MAX_VALUE)
                    )
                    if (result.size.width <= maxPx) break
                    candidate = (candidate - 0.5f).coerceAtLeast(minFontSp)
                }
                candidate
            }
        }

        val scaleRatio = if (baseFontSp > 0f) fittedSizeSp / baseFontSp else 1f
        val adjustedLineHeight = if (baseStyle.lineHeight != TextUnit.Unspecified) {
            (baseStyle.lineHeight.value * scaleRatio).sp
        } else {
            TextUnit.Unspecified
        }

        Text(
            text = text,
            style = baseStyle.copy(
                fontSize = fittedSizeSp.sp,
                lineHeight = adjustedLineHeight
            ),
            textAlign = textAlign,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

fun Modifier.bouncyPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.95f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "bouncyPress"
    )
    this.scale(scale)
}

@Composable
fun StarBadgePill(
    stars: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = HoneyGoldContainer,
        border = BorderStroke(1.8.dp, HoneyGold.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = "星星数量",
                tint = HoneyGold,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "$stars",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF78350F)
            )
        }
    }
}

@Composable
fun SoundButton(
    text: String,
    onClick: () -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .bouncyPressScale(interactionSource)
            .minimumInteractiveComponentSize()
            .height(52.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp, pressedElevation = 1.dp)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = "播放发音",
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

/**
 * Authentic Chinese elementary school 四线三格 (4-line 3-space) Pinyin display.
 */
@Composable
fun FourLineGridPinyinDisplay(
    pinyinText: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 72.sp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(152.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xFFFFFCFE))
            .border(2.dp, accentColor.copy(alpha = 0.34f), RoundedCornerShape(28.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            val h = size.height
            val w = size.width
            val lines = listOf(h * 0.18f, h * 0.39f, h * 0.64f, h * 0.85f)
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
            lines.forEachIndexed { index, y ->
                val isMiddle = index == 1 || index == 2
                drawLine(
                    color = if (isMiddle) accentColor.copy(alpha = 0.45f) else Color(0xFFE5C8D3),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = if (index == 2) 3f else 2f,
                    pathEffect = if (index == 1) dashEffect else null
                )
            }
        }
        Text(
            text = pinyinText,
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            color = accentColor,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

/**
 * Visualizes the 4 Mandarin tone pitch contours (55, 35, 214, 51) on a clean Canvas.
 */
@Composable
fun ToneContourCanvas(
    selectedTone: PinyinTone,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = 0.7f),
        label = "toneAnim"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Subtle pitch level guide lines (high, mid, low)
            listOf(0.15f, 0.5f, 0.85f).forEach { ratio ->
                drawLine(
                    color = Color(0xFFCCBBAE).copy(alpha = 0.45f),
                    start = Offset(0f, h * ratio),
                    end = Offset(w, h * ratio),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
            }

            val path = Path()
            val endPt: Offset
            val startPt: Offset
            when (selectedTone) {
                PinyinTone.FIRST -> {
                    startPt = Offset(w * 0.08f, h * 0.18f)
                    endPt = Offset(w * 0.92f * animProgress, h * 0.18f)
                    path.moveTo(startPt.x, startPt.y)
                    path.lineTo(endPt.x, endPt.y)
                }
                PinyinTone.SECOND -> {
                    startPt = Offset(w * 0.08f, h * 0.65f)
                    endPt = Offset(w * 0.92f * animProgress, h * 0.16f)
                    path.moveTo(startPt.x, startPt.y)
                    path.quadraticTo(w * 0.52f, h * 0.48f, endPt.x, endPt.y)
                }
                PinyinTone.THIRD -> {
                    startPt = Offset(w * 0.08f, h * 0.52f)
                    endPt = Offset(w * 0.92f * animProgress, h * 0.30f)
                    path.moveTo(startPt.x, startPt.y)
                    path.cubicTo(
                        w * 0.32f, h * 0.92f,
                        w * 0.56f, h * 0.92f,
                        endPt.x, endPt.y
                    )
                }
                PinyinTone.FOURTH -> {
                    startPt = Offset(w * 0.08f, h * 0.16f)
                    endPt = Offset(w * 0.92f * animProgress, h * 0.84f)
                    path.moveTo(startPt.x, startPt.y)
                    path.quadraticTo(w * 0.55f, h * 0.42f, endPt.x, endPt.y)
                }
            }

            drawPath(
                path = path,
                color = accentColor,
                style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawCircle(color = Color.White, radius = 10f, center = startPt)
            drawCircle(color = accentColor, radius = 6f, center = startPt)
            drawCircle(color = accentColor, radius = 11f, center = endPt)
            drawCircle(color = Color.White, radius = 5f, center = endPt)
        }
    }
}

private data class ColoredStroke(
    val color: Color,
    val points: List<Offset>
)

/**
 * Interactive finger-tracing pad inside 四线三格 for practicing Pinyin writing.
 */
@Composable
fun TracingPadCanvas(
    symbol: String,
    accentColor: Color,
    tracingCount: Int,
    onCompleteTracing: () -> Unit,
    modifier: Modifier = Modifier
) {
    val crayonColors = remember {
        listOf(PrimaryCoral, SecondaryMint, TertiarySky, BerryPlum)
    }
    var selectedCrayon by remember { mutableStateOf(accentColor) }
    val completedStrokes = remember(symbol) { mutableStateListOf<ColoredStroke>() }
    var activePoints by remember(symbol) { mutableStateOf<List<Offset>>(emptyList()) }
    var celebrated by remember(symbol) { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AutoFitSingleLineText(
                text = "用手指描一描 ($tracingCount 次)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                crayonColors.forEach { crayon ->
                    val isSelected = selectedCrayon == crayon
                    val scale by animateFloatAsState(
                        targetValue = if (isSelected) 1.18f else 1f,
                        label = "crayonScale"
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .scale(scale)
                            .clip(CircleShape)
                            .background(crayon)
                            .border(
                                width = if (isSelected) 3.dp else 1.5.dp,
                                color = if (isSelected) Color.White else crayon.copy(alpha = 0.4f),
                                shape = CircleShape
                            )
                            .clickable { selectedCrayon = crayon }
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFFFFDF9))
                .border(2.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                .testTag("tracing_canvas"),
            contentAlignment = Alignment.Center
        ) {
            // 4-line guide background
            Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                val h = size.height
                val w = size.width
                val lines = listOf(h * 0.16f, h * 0.38f, h * 0.65f, h * 0.86f)
                val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                lines.forEachIndexed { idx, y ->
                    drawLine(
                        color = Color(0xFFD9CCBF),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = if (idx == 2) 2.5f else 1.5f,
                        pathEffect = if (idx == 1 || idx == 2) dash else null
                    )
                }
            }

            // Ghost template letter
            Text(
                text = symbol,
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 112.sp,
                color = accentColor.copy(alpha = 0.16f),
                textAlign = TextAlign.Center
            )

            // User drawing layer
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(symbol, selectedCrayon) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                celebrated = false
                                activePoints = listOf(offset)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                activePoints = activePoints + change.position
                            },
                            onDragEnd = {
                                if (activePoints.size > 1) {
                                    completedStrokes.add(ColoredStroke(selectedCrayon, activePoints))
                                }
                                activePoints = emptyList()
                            },
                            onDragCancel = {
                                activePoints = emptyList()
                            }
                        )
                    }
            ) {
                fun drawSmoothStroke(points: List<Offset>, color: Color) {
                    if (points.size < 2) return
                    val path = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            val prev = points[i - 1]
                            val curr = points[i]
                            quadraticTo(
                                prev.x,
                                prev.y,
                                (prev.x + curr.x) / 2f,
                                (prev.y + curr.y) / 2f
                            )
                        }
                        lineTo(points.last().x, points.last().y)
                    }
                    drawPath(
                        path = path,
                        color = color,
                        style = Stroke(
                            width = 18f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

                completedStrokes.forEach { stroke ->
                    drawSmoothStroke(stroke.points, stroke.color)
                }
                drawSmoothStroke(activePoints, selectedCrayon)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    completedStrokes.clear()
                    activePoints = emptyList()
                    celebrated = false
                },
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("clear_tracing_button"),
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "清除重写",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                AutoFitSingleLineText("清除重写")
            }

            Button(
                onClick = {
                    if (completedStrokes.isNotEmpty() && !celebrated) {
                        celebrated = true
                        onCompleteTracing()
                    }
                },
                enabled = completedStrokes.isNotEmpty() && !celebrated,
                modifier = Modifier
                    .weight(1.3f)
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("complete_tracing_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (celebrated) SecondaryMint else accentColor
                )
            ) {
                Icon(
                    imageVector = if (celebrated) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                    contentDescription = "完成描红",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                AutoFitSingleLineText(if (celebrated) "太棒了 +1★" else "完成描红 +1★")
            }
        }
    }
}
