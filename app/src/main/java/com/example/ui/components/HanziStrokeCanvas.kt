package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HanziStrokeGuide
import com.example.model.StrokePoint
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.ErrorRoseContainer
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.PrimaryCoral
import com.example.ui.theme.PrimaryPeachContainer
import com.example.ui.theme.SecondaryMint
import com.example.ui.theme.TertiarySky
import kotlin.math.hypot
import kotlin.math.min
import kotlinx.coroutines.delay

private val HanziPadShape = RoundedCornerShape(24.dp)

private fun buildNormalizedPath(points: List<StrokePoint>, width: Float, height: Float): Path {
    val path = Path()
    if (points.isEmpty()) return path
    path.moveTo(points.first().x * width, points.first().y * height)
    if (points.size == 2) {
        path.lineTo(points[1].x * width, points[1].y * height)
        return path
    }
    for (i in 1 until points.size) {
        val prev = points[i - 1]
        val curr = points[i]
        val px = prev.x * width
        val py = prev.y * height
        val cx = curr.x * width
        val cy = curr.y * height
        if (i < points.lastIndex) {
            path.quadraticTo(px, py, (px + cx) / 2f, (py + cy) / 2f)
        } else {
            path.lineTo(cx, cy)
        }
    }
    return path
}

private fun DrawScope.drawMiZiGeGrid(borderColor: Color, gridColor: Color) {
    val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
    val w = size.width
    val h = size.height
    drawLine(color = gridColor, start = Offset(w / 2f, 0f), end = Offset(w / 2f, h), strokeWidth = 2f, pathEffect = dash)
    drawLine(color = gridColor, start = Offset(0f, h / 2f), end = Offset(w, h / 2f), strokeWidth = 2f, pathEffect = dash)
    drawLine(color = gridColor.copy(alpha = 0.6f), start = Offset(0f, 0f), end = Offset(w, h), strokeWidth = 1.5f, pathEffect = dash)
    drawLine(color = gridColor.copy(alpha = 0.6f), start = Offset(w, 0f), end = Offset(0f, h), strokeWidth = 1.5f, pathEffect = dash)
    drawRect(
        color = borderColor.copy(alpha = 0.25f),
        style = Stroke(width = 3f)
    )
}

/**
 * Evaluates whether a drawn finger stroke matches the expected HanziStrokeGuide
 * in proximity and start->end stroke direction.
 */
internal fun checkUserStrokeMatchesGuide(
    userPoints: List<Offset>,
    guide: HanziStrokeGuide,
    canvasSize: IntSize
): Boolean {
    if (userPoints.size < 2 || guide.points.size < 2 || canvasSize.width <= 0 || canvasSize.height <= 0) {
        return false
    }
    val w = canvasSize.width.toFloat()
    val h = canvasSize.height.toFloat()
    val minDim = min(w, h)
    val tolerancePx = minDim * 0.19f

    val guideSamples = samplePolyline(guide.points.map { Offset(it.x * w, it.y * h) }, stepsPerSeg = 14)
    if (guideSamples.size < 2) return false

    var onTrack = 0
    for (pt in userPoints) {
        val minDist = guideSamples.minOf { g -> hypot(pt.x - g.x, pt.y - g.y) }
        if (minDist <= tolerancePx) {
            onTrack++
        }
    }
    val onTrackRatio = onTrack.toFloat() / userPoints.size.toFloat()
    if (onTrackRatio < 0.62f) return false

    var covered = 0
    for (g in guideSamples) {
        val nearUser = userPoints.any { pt -> hypot(pt.x - g.x, pt.y - g.y) <= tolerancePx * 1.15f }
        if (nearUser) covered++
    }
    val coverageRatio = covered.toFloat() / guideSamples.size.toFloat()
    if (coverageRatio < 0.45f) return false

    // Direction check: user start should be closer to guide start than user end is (unless tiny dot)
    val guideStart = guideSamples.first()
    val guideEnd = guideSamples.last()
    val guideSpan = hypot(guideEnd.x - guideStart.x, guideEnd.y - guideStart.y)
    if (guideSpan > minDim * 0.18f) {
        val startDistToStart = hypot(userPoints.first().x - guideStart.x, userPoints.first().y - guideStart.y)
        val startDistToEnd = hypot(userPoints.first().x - guideEnd.x, userPoints.first().y - guideEnd.y)
        if (startDistToStart > startDistToEnd + tolerancePx * 0.4f) {
            return false
        }
    }
    return true
}

private fun samplePolyline(pts: List<Offset>, stepsPerSeg: Int): List<Offset> {
    if (pts.isEmpty()) return emptyList()
    val out = ArrayList<Offset>(pts.size * stepsPerSeg)
    out.add(pts.first())
    for (i in 1 until pts.size) {
        val a = pts[i - 1]
        val b = pts[i]
        for (s in 1..stepsPerSeg) {
            val t = s.toFloat() / stepsPerSeg
            out.add(Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t))
        }
    }
    return out
}

@Composable
fun AnimatedHanziStrokeCard(
    character: String,
    strokes: List<HanziStrokeGuide>,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onSpeakStroke: ((Int, HanziStrokeGuide) -> Unit)? = null
) {
    var replaySeed by remember(character) { mutableIntStateOf(0) }
    var activeStrokeIndex by remember(character) { mutableIntStateOf(0) }
    var activeStrokeProgress by remember(character) { mutableFloatStateOf(0f) }

    LaunchedEffect(character, strokes.size, replaySeed) {
        if (strokes.isEmpty()) return@LaunchedEffect
        while (true) {
            for (idx in strokes.indices) {
                activeStrokeIndex = idx
                activeStrokeProgress = 0f
                val durationNs = 780_000_000L
                val startNs = withFrameNanos { it }
                while (true) {
                    val now = withFrameNanos { it }
                    val t = ((now - startNs).toFloat() / durationNs.toFloat()).coerceIn(0f, 1f)
                    activeStrokeProgress = t
                    if (t >= 1f) break
                }
                delay(240L)
            }
            delay(1150L)
        }
    }

    val currentGuide = strokes.getOrNull(activeStrokeIndex)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 220.dp)
                .fillMaxWidth(0.62f)
                .aspectRatio(1f)
                .clip(HanziPadShape)
                .background(Color(0xFFFFFCF7))
                .border(2.dp, accentColor.copy(alpha = 0.45f), HanziPadShape)
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                drawMiZiGeGrid(borderColor = accentColor, gridColor = Color(0xFFE3C8D1))

                val strokeWidthPx = size.minDimension * 0.085f
                val pathMeasure = PathMeasure()
                val partialPath = Path()

                // 1. Faint full character template
                strokes.forEach { guide ->
                    val path = buildNormalizedPath(guide.points, size.width, size.height)
                    drawPath(
                        path = path,
                        color = accentColor.copy(alpha = 0.14f),
                        style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                // 2. Completed previous strokes
                for (i in 0 until activeStrokeIndex.coerceAtMost(strokes.size)) {
                    val path = buildNormalizedPath(strokes[i].points, size.width, size.height)
                    drawPath(
                        path = path,
                        color = Color(0xFF3E2D33),
                        style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                // 3. Animated current stroke + glowing pen head
                val guide = strokes.getOrNull(activeStrokeIndex)
                if (guide != null) {
                    val fullPath = buildNormalizedPath(guide.points, size.width, size.height)
                    pathMeasure.setPath(fullPath, false)
                    val len = pathMeasure.length
                    if (len > 0f) {
                        partialPath.reset()
                        pathMeasure.getSegment(0f, len * activeStrokeProgress, partialPath, true)
                        drawPath(
                            path = partialPath,
                            color = accentColor,
                            style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                        val headPos = pathMeasure.getPosition(len * activeStrokeProgress)
                        drawCircle(
                            color = HoneyGold.copy(alpha = 0.45f),
                            radius = strokeWidthPx * 0.85f,
                            center = headPos
                        )
                        drawCircle(
                            color = Color.White,
                            radius = strokeWidthPx * 0.42f,
                            center = headPos
                        )
                    }
                }
            }
        }

        if (currentGuide != null) {
            Surface(
                shape = CircleShape,
                color = adaptiveCardTint(PrimaryPeachContainer, accentColor, 0.20f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(enabled = onSpeakStroke != null) {
                        onSpeakStroke?.invoke(activeStrokeIndex, currentGuide)
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "第 ${activeStrokeIndex + 1}/${strokes.size} 笔：${currentGuide.name}",
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor
                    )
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = "重播笔顺",
                        tint = accentColor,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { replaySeed++ }
                    )
                }
            }
        }
    }
}

@Composable
fun GuidedHanziTracingPad(
    padKey: String,
    strokes: List<HanziStrokeGuide>,
    accentColor: Color,
    tracingCount: Int,
    onStrokeMatched: ((completedIndex: Int, totalStrokes: Int, nextGuide: HanziStrokeGuide?) -> Unit)? = null,
    onCompleteAll: () -> Unit,
    onValidationFailed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val crayonColors = remember { listOf(PrimaryCoral, SecondaryMint, TertiarySky, BerryPlum) }
    var selectedCrayon by remember { mutableStateOf(accentColor) }
    var guidedMode by remember(padKey) { mutableStateOf(true) }

    val matchedStrokeLines = remember(padKey) { mutableStateListOf<List<Offset>>() }
    val freeStrokes = remember(padKey) { mutableStateListOf<Pair<Color, List<Offset>>>() }
    val activePoints = remember(padKey) { mutableListOf<Offset>() }
    var activeDrawTick by remember(padKey) { mutableIntStateOf(0) }
    var currentStep by remember(padKey) { mutableIntStateOf(0) }
    var celebrated by remember(padKey) { mutableStateOf(false) }
    var feedbackHint by remember(padKey) { mutableStateOf<String?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    val activeGuide = strokes.getOrNull(currentStep)

    fun resetPad() {
        matchedStrokeLines.clear()
        freeStrokes.clear()
        activePoints.clear()
        activeDrawTick++
        currentStep = 0
        celebrated = false
        feedbackHint = null
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                AutoFitSingleLineText(
                    text = if (guidedMode) {
                        "米字格一笔一画练 ($tracingCount 次)"
                    } else {
                        "米字格自由临摹 ($tracingCount 次)"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                AutoFitSingleLineText(
                    text = when {
                        celebrated -> "太棒啦！全部 ${strokes.size} 笔写得工整又标准！"
                        guidedMode && activeGuide != null ->
                            "第 ${currentStep + 1}/${strokes.size} 笔【${activeGuide.name}】：${activeGuide.tip}"
                        else -> "按笔顺慢慢描完，点击下方完成打卡！"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (celebrated) SecondaryMint else accentColor
                )
            }

            Surface(
                shape = CircleShape,
                color = adaptiveCardTint(PrimaryPeachContainer, accentColor, 0.22f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable {
                        guidedMode = !guidedMode
                        resetPad()
                    }
            ) {
                Text(
                    text = if (guidedMode) "逐笔教练" else "自由练写",
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                crayonColors.forEach { crayon ->
                    val isSel = selectedCrayon == crayon
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(crayon)
                            .border(
                                width = if (isSel) 3.dp else 1.dp,
                                color = if (isSel) Color.White else crayon.copy(alpha = 0.4f),
                                shape = CircleShape
                            )
                            .clickable { selectedCrayon = crayon }
                    )
                }
            }
            Text(
                text = if (guidedMode) "跟着彩色闪亮起点写" else "共 ${strokes.size} 笔",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 320.dp)
                .aspectRatio(1f)
                .align(Alignment.CenterHorizontally)
                .clip(HanziPadShape)
                .background(Color(0xFFFFFDF9))
                .border(
                    width = 2.dp,
                    color = when {
                        celebrated -> SecondaryMint
                        feedbackHint != null -> ErrorRose
                        else -> accentColor.copy(alpha = 0.45f)
                    },
                    shape = HanziPadShape
                )
                .onSizeChanged { canvasSize = it }
                .testTag("hanzi_tracing_canvas")
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
                    .pointerInput(padKey, guidedMode, selectedCrayon, currentStep, celebrated) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                if (celebrated) return@detectDragGestures
                                feedbackHint = null
                                activePoints.clear()
                                activePoints.add(offset)
                                activeDrawTick++
                            },
                            onDrag = { change, _ ->
                                if (celebrated) return@detectDragGestures
                                change.consume()
                                activePoints.add(change.position)
                                activeDrawTick++
                            },
                            onDragEnd = {
                                if (!celebrated && activePoints.size > 1) {
                                    if (guidedMode) {
                                        val guide = strokes.getOrNull(currentStep)
                                        if (guide != null && checkUserStrokeMatchesGuide(activePoints, guide, canvasSize)) {
                                            matchedStrokeLines.add(activePoints.toList())
                                            val completedIdx = currentStep
                                            val nextIdx = currentStep + 1
                                            currentStep = nextIdx
                                            feedbackHint = null
                                            if (nextIdx >= strokes.size) {
                                                celebrated = true
                                                onCompleteAll()
                                            } else {
                                                onStrokeMatched?.invoke(completedIdx, strokes.size, strokes[nextIdx])
                                            }
                                        } else {
                                            feedbackHint = "这一笔是【${guide?.name.orEmpty()}】，从彩色圆点出发沿着虚影写哦！"
                                            onValidationFailed()
                                        }
                                    } else {
                                        freeStrokes.add(selectedCrayon to activePoints.toList())
                                    }
                                }
                                activePoints.clear()
                                activeDrawTick++
                            },
                            onDragCancel = {
                                activePoints.clear()
                                activeDrawTick++
                            }
                        )
                    }
            ) {
                @Suppress("UNUSED_VARIABLE")
                val tick = activeDrawTick

                drawMiZiGeGrid(borderColor = accentColor, gridColor = Color(0xFFE5CDD6))
                val strokeWidthPx = size.minDimension * 0.082f

                // Ghost guide strokes
                strokes.forEachIndexed { idx, guide ->
                    val path = buildNormalizedPath(guide.points, size.width, size.height)
                    val isCurrent = guidedMode && idx == currentStep && !celebrated
                    drawPath(
                        path = path,
                        color = if (isCurrent) accentColor.copy(alpha = 0.34f) else accentColor.copy(alpha = 0.13f),
                        style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    if (isCurrent && guide.points.isNotEmpty()) {
                        val startOffset = Offset(
                            guide.points.first().x * size.width,
                            guide.points.first().y * size.height
                        )
                        drawCircle(
                            color = HoneyGold.copy(alpha = 0.35f),
                            radius = strokeWidthPx * 0.9f,
                            center = startOffset
                        )
                        drawCircle(
                            color = accentColor,
                            radius = strokeWidthPx * 0.48f,
                            center = startOffset
                        )
                    }
                }

                fun drawUserLine(pts: List<Offset>, color: Color) {
                    if (pts.size < 2) return
                    val path = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        for (i in 1 until pts.size) {
                            val prev = pts[i - 1]
                            val curr = pts[i]
                            quadraticTo(prev.x, prev.y, (prev.x + curr.x) / 2f, (prev.y + curr.y) / 2f)
                        }
                        lineTo(pts.last().x, pts.last().y)
                    }
                    drawPath(
                        path = path,
                        color = color,
                        style = Stroke(width = strokeWidthPx * 0.92f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                if (guidedMode) {
                    matchedStrokeLines.forEach { pts ->
                        drawUserLine(pts, selectedCrayon)
                    }
                } else {
                    freeStrokes.forEach { (col, pts) ->
                        drawUserLine(pts, col)
                    }
                }
                drawUserLine(activePoints, selectedCrayon)
            }
        }

        AnimatedVisibility(visible = feedbackHint != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = adaptiveCardTint(ErrorRoseContainer, ErrorRose, 0.22f),
                border = BorderStroke(1.2.dp, ErrorRose.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = ErrorRose,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = feedbackHint.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { resetPad() },
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("hanzi_clear_tracing_button"),
                shape = CircleShape
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                AutoFitSingleLineText("重写")
            }

            if (!guidedMode) {
                Button(
                    onClick = {
                        if (freeStrokes.isNotEmpty() && !celebrated) {
                            celebrated = true
                            onCompleteAll()
                        }
                    },
                    enabled = freeStrokes.isNotEmpty() && !celebrated,
                    modifier = Modifier
                        .weight(1.2f)
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .testTag("hanzi_complete_tracing_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (celebrated) SecondaryMint else accentColor
                    )
                ) {
                    Icon(
                        imageVector = if (celebrated) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    AutoFitSingleLineText(if (celebrated) "完成啦 +1★" else "练完打卡 +1★")
                }
            } else {
                Surface(
                    shape = CircleShape,
                    color = if (celebrated) SecondaryMint else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        AutoFitSingleLineText(
                            text = if (celebrated) "🎉 全部完成 +1★" else "进度 $currentStep / ${strokes.size} 笔",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (celebrated) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * Interactive puzzle preview used inside the "笔顺排排坐" game & Dictation pad:
 * displays revealed strokes smoothly inside a 米字格.
 */
@Composable
fun StrokeRevealGridCanvas(
    strokes: List<HanziStrokeGuide>,
    revealedCount: Int,
    accentColor: Color,
    showFaintFullTemplate: Boolean = true,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(HanziPadShape)
            .background(Color(0xFFFFFDF9))
            .border(2.dp, accentColor.copy(alpha = 0.45f), HanziPadShape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            drawMiZiGeGrid(borderColor = accentColor, gridColor = Color(0xFFE5CDD6))
            val wPx = size.minDimension * 0.085f
            if (showFaintFullTemplate) {
                strokes.forEach { guide ->
                    drawPath(
                        path = buildNormalizedPath(guide.points, size.width, size.height),
                        color = accentColor.copy(alpha = 0.14f),
                        style = Stroke(width = wPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
            for (i in 0 until revealedCount.coerceAtMost(strokes.size)) {
                val color = if (i == revealedCount - 1) accentColor else Color(0xFF36262C)
                drawPath(
                    path = buildNormalizedPath(strokes[i].points, size.width, size.height),
                    color = color,
                    style = Stroke(width = wPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}

@Composable
fun DictationBlankPad(
    targetKey: String,
    strokes: List<HanziStrokeGuide>,
    accentColor: Color,
    showAnswerOverlay: Boolean,
    onToggleAnswerOverlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val drawnStrokes = remember(targetKey) { mutableStateListOf<List<Offset>>() }
    val activePoints = remember(targetKey) { mutableListOf<Offset>() }
    var tick by remember(targetKey) { mutableIntStateOf(0) }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 260.dp)
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(HanziPadShape)
                .background(Color(0xFFFFFDF9))
                .border(2.dp, accentColor.copy(alpha = 0.45f), HanziPadShape)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
                    .pointerInput(targetKey) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                activePoints.clear()
                                activePoints.add(offset)
                                tick++
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                activePoints.add(change.position)
                                tick++
                            },
                            onDragEnd = {
                                if (activePoints.size > 1) {
                                    drawnStrokes.add(activePoints.toList())
                                }
                                activePoints.clear()
                                tick++
                            },
                            onDragCancel = {
                                activePoints.clear()
                                tick++
                            }
                        )
                    }
            ) {
                @Suppress("UNUSED_VARIABLE")
                val drawTick = tick
                drawMiZiGeGrid(borderColor = accentColor, gridColor = Color(0xFFE5CDD6))
                val wPx = size.minDimension * 0.08f
                if (showAnswerOverlay) {
                    strokes.forEach { guide ->
                        drawPath(
                            path = buildNormalizedPath(guide.points, size.width, size.height),
                            color = PrimaryCoral.copy(alpha = 0.34f),
                            style = Stroke(width = wPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
                fun drawInk(pts: List<Offset>) {
                    if (pts.size < 2) return
                    val path = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        for (i in 1 until pts.size) {
                            val prev = pts[i - 1]
                            val curr = pts[i]
                            quadraticTo(prev.x, prev.y, (prev.x + curr.x) / 2f, (prev.y + curr.y) / 2f)
                        }
                        lineTo(pts.last().x, pts.last().y)
                    }
                    drawPath(
                        path = path,
                        color = Color(0xFF33262A),
                        style = Stroke(width = wPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
                drawnStrokes.forEach { drawInk(it) }
                drawInk(activePoints)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    drawnStrokes.clear()
                    activePoints.clear()
                    tick++
                },
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .height(48.dp),
                shape = CircleShape
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                AutoFitSingleLineText("重写")
            }
            Button(
                onClick = onToggleAnswerOverlay,
                modifier = Modifier
                    .weight(1.2f)
                    .minimumInteractiveComponentSize()
                    .height(48.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = accentColor)
            ) {
                Icon(
                    imageVector = if (showAnswerOverlay) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(4.dp))
                AutoFitSingleLineText(if (showAnswerOverlay) "隐藏对照" else "揭晓对照")
            }
        }
    }
}
