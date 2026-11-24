package com.example.ui.components

import android.content.res.Resources
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.ErrorOutline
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextPainter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PinyinCategory
import com.example.model.PinyinTone
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.ErrorRoseContainer
import com.example.ui.theme.FredokaFontFamily
import kotlin.math.hypot
import kotlin.math.roundToInt
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldContainer
import com.example.ui.theme.PrimaryCoral
import com.example.ui.theme.PrimaryPeachContainer
import com.example.ui.theme.SecondaryMint
import com.example.ui.theme.SecondaryMintContainer
import com.example.ui.theme.TertiarySky
import com.example.ui.theme.TertiarySkyContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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
fun isDarkPalette(): Boolean = MaterialTheme.colorScheme.background == DarkBackground

@Composable
fun adaptiveCardTint(lightContainer: Color, accent: Color, darkAlpha: Float = 0.18f): Color {
    return if (isDarkPalette()) {
        accent.copy(alpha = darkAlpha).compositeOver(MaterialTheme.colorScheme.surface)
    } else {
        lightContainer
    }
}

object AppBitmapCache {
    private const val MAX_ENTRIES = 28
    private val cache = object : LruCache<String, ImageBitmap>(MAX_ENTRIES) {}

    fun get(key: String): ImageBitmap? = synchronized(cache) { cache.get(key) }

    fun put(key: String, bitmap: ImageBitmap) {
        synchronized(cache) { cache.put(key, bitmap) }
    }

    fun calculateSampleSize(rawW: Int, rawH: Int, maxDimPx: Int): Int {
        var sample = 1
        if (rawW > maxDimPx || rawH > maxDimPx) {
            val halfW = rawW / 2
            val halfH = rawH / 2
            while ((halfW / sample) >= maxDimPx && (halfH / sample) >= maxDimPx) {
                sample *= 2
            }
        }
        return sample.coerceAtLeast(1)
    }

    fun decodeSampledResource(res: Resources, @DrawableRes resId: Int, maxDimPx: Int): ImageBitmap? {
        val key = "res_${resId}_$maxDimPx"
        get(key)?.let { return it }
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(res, resId, bounds)
            val sampleSize = calculateSampleSize(bounds.outWidth, bounds.outHeight, maxDimPx)
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            BitmapFactory.decodeResource(res, resId, decodeOpts)?.asImageBitmap()?.also {
                put(key, it)
            }
        }.getOrNull()
    }

    fun decodeSampledFile(filePath: String, maxDimPx: Int): ImageBitmap? {
        val key = "file_${filePath}_$maxDimPx"
        get(key)?.let { return it }
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(filePath, bounds)
            val sampleSize = calculateSampleSize(bounds.outWidth, bounds.outHeight, maxDimPx)
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            BitmapFactory.decodeFile(filePath, decodeOpts)?.asImageBitmap()?.also {
                put(key, it)
            }
        }.getOrNull()
    }
}

@Composable
fun AsyncDrawableImage(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    maxDimPx: Int = 512,
    placeholderColor: Color = PrimaryPeachContainer.copy(alpha = 0.45f)
) {
    val cacheKey = "res_${resId}_$maxDimPx"
    val cached = remember(cacheKey) { AppBitmapCache.get(cacheKey) }
    if (cached != null) {
        Image(
            bitmap = cached,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
        return
    }
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, cacheKey) {
        value = withContext(Dispatchers.IO) {
            AppBitmapCache.decodeSampledResource(context.resources, resId, maxDimPx)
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
        Box(modifier = modifier.background(placeholderColor))
    }
}

/**
 * Single-line auto-fitting text without BoxWithConstraints subcomposition.
 * Uses TextOverflow.Clip while shrinking so Android does not mask overflow before measurement,
 * then computes the exact target font size in one shot.
 */
@Composable
fun AutoFitSingleLineText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign = TextAlign.Start,
    minFontSize: TextUnit = 9.sp
) {
    val resolvedColor = if (color != Color.Unspecified) color else LocalContentColor.current
    val baseStyle = remember(style, resolvedColor, fontWeight) {
        style.merge(
            TextStyle(
                color = resolvedColor,
                fontWeight = fontWeight ?: style.fontWeight
            )
        )
    }
    val baseFontSp = if (baseStyle.fontSize != TextUnit.Unspecified) baseStyle.fontSize.value else 14f
    val minFontSp = minOf(baseFontSp, minFontSize.value)
    var fittedSp by remember(text, baseFontSp, minFontSp) { mutableFloatStateOf(baseFontSp) }

    val scaleRatio = if (baseFontSp > 0f) fittedSp / baseFontSp else 1f
    val adjustedLineHeight = if (baseStyle.lineHeight != TextUnit.Unspecified) {
        (baseStyle.lineHeight.value * scaleRatio).sp
    } else {
        TextUnit.Unspecified
    }
    val boxAlignment = when (textAlign) {
        TextAlign.Center -> Alignment.Center
        TextAlign.End -> Alignment.CenterEnd
        else -> Alignment.CenterStart
    }
    val atMinSize = fittedSp <= minFontSp + 0.05f

    Box(
        modifier = modifier,
        contentAlignment = boxAlignment
    ) {
        Text(
            text = text,
            style = baseStyle.copy(
                fontSize = fittedSp.sp,
                lineHeight = adjustedLineHeight
            ),
            textAlign = textAlign,
            maxLines = 1,
            softWrap = false,
            overflow = if (atMinSize) TextOverflow.Ellipsis else TextOverflow.Clip,
            onTextLayout = { layoutResult ->
                val hasOverflow = layoutResult.didOverflowWidth || layoutResult.isLineEllipsized(0)
                if (hasOverflow && fittedSp > minFontSp) {
                    val availablePx = layoutResult.size.width.toFloat()
                    val intrinsicPx = maxOf(
                        layoutResult.multiParagraph.maxIntrinsicWidth,
                        layoutResult.multiParagraph.width
                    )
                    val nextSp = if (availablePx > 0f && intrinsicPx > availablePx) {
                        (fittedSp * (availablePx / intrinsicPx) * 0.94f)
                            .coerceAtMost(fittedSp - 0.5f)
                            .coerceAtLeast(minFontSp)
                    } else {
                        (fittedSp - 1f).coerceAtLeast(minFontSp)
                    }
                    if (nextSp < fittedSp) {
                        fittedSp = nextSp
                    }
                }
            }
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
    Row(
        modifier = modifier
            .background(HoneyGoldContainer, CircleShape)
            .border(1.5.dp, HoneyGold.copy(alpha = 0.65f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = "星星数量",
            tint = HoneyGold,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = "$stars",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF78350F)
        )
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

private sealed interface TracingCheckResult {
    data object Passed : TracingCheckResult
    data class Failed(val message: String) : TracingCheckResult
}

private fun evaluateTracingAccuracy(
    symbol: String,
    strokes: List<List<Offset>>,
    canvasSize: IntSize,
    density: Density,
    textMeasurer: TextMeasurer
): TracingCheckResult {
    if (strokes.isEmpty() || canvasSize.width <= 0 || canvasSize.height <= 0) {
        return TracingCheckResult.Failed("请先沿着灰色字母描一描，再提交检验哦！")
    }

    var totalStrokeLengthPx = 0f
    var totalPointCount = 0
    for (stroke in strokes) {
        totalPointCount += stroke.size
        for (i in 1 until stroke.size) {
            val prev = stroke[i - 1]
            val curr = stroke[i]
            totalStrokeLengthPx += hypot(curr.x - prev.x, curr.y - prev.y)
        }
    }
    val totalStrokeLengthDp = totalStrokeLengthPx / density.density
    if (totalPointCount < 4 || totalStrokeLengthDp < 40f) {
        return TracingCheckResult.Failed("笔画太短啦，请把整个字母描完整后再重新描写一遍！")
    }
    if (totalStrokeLengthDp > 950f) {
        return TracingCheckResult.Failed("涂画线条太多啦，请沿着灰色字母工整地重新描写一遍！")
    }

    val gridH = 120
    val aspect = canvasSize.width.toFloat() / canvasSize.height.toFloat()
    val gridW = (gridH * aspect).roundToInt().coerceIn(80, 320)
    val scaleX = gridW.toFloat() / canvasSize.width.toFloat()
    val scaleY = gridH.toFloat() / canvasSize.height.toFloat()
    val totalCells = gridW * gridH

    val textResult = textMeasurer.measure(
        text = AnnotatedString(symbol),
        style = TextStyle(
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 112.sp,
            color = Color.Black
        )
    )

    val bitmap = ImageBitmap(gridW, gridH, ImageBitmapConfig.Argb8888)
    val offscreen = ComposeCanvas(bitmap)
    offscreen.save()
    offscreen.scale(scaleX, scaleY)
    offscreen.translate(
        (canvasSize.width - textResult.size.width) / 2f,
        (canvasSize.height - textResult.size.height) / 2f
    )
    TextPainter.paint(offscreen, textResult)
    offscreen.restore()

    val pixels = IntArray(totalCells)
    bitmap.readPixels(pixels)

    val templateMask = BooleanArray(totalCells)
    var templateCount = 0
    var minTx = gridW
    var maxTx = -1
    var minTy = gridH
    var maxTy = -1
    for (y in 0 until gridH) {
        val rowOffset = y * gridW
        for (x in 0 until gridW) {
            val idx = rowOffset + x
            val alpha = (pixels[idx] ushr 24) and 0xFF
            if (alpha > 32) {
                templateMask[idx] = true
                templateCount++
                if (x < minTx) minTx = x
                if (x > maxTx) maxTx = x
                if (y < minTy) minTy = y
                if (y > maxTy) maxTy = y
            }
        }
    }
    if (templateCount == 0 || maxTx < minTx || maxTy < minTy) {
        return TracingCheckResult.Passed
    }

    val userMask = BooleanArray(totalCells)
    var userCellCount = 0
    for (stroke in strokes) {
        if (stroke.isEmpty()) continue
        fun markPoint(px: Float, py: Float) {
            val gx = (px * scaleX).roundToInt().coerceIn(0, gridW - 1)
            val gy = (py * scaleY).roundToInt().coerceIn(0, gridH - 1)
            val idx = gy * gridW + gx
            if (!userMask[idx]) {
                userMask[idx] = true
                userCellCount++
            }
        }
        markPoint(stroke.first().x, stroke.first().y)
        for (i in 1 until stroke.size) {
            val p0 = stroke[i - 1]
            val p1 = stroke[i]
            val dist = hypot(p1.x - p0.x, p1.y - p0.y)
            val steps = (dist / 2f).roundToInt().coerceAtLeast(1)
            for (s in 1..steps) {
                val t = s.toFloat() / steps.toFloat()
                markPoint(p0.x + (p1.x - p0.x) * t, p0.y + (p1.y - p0.y) * t)
            }
        }
    }
    if (userCellCount == 0) {
        return TracingCheckResult.Failed("请沿着灰色字母描一描，再点击检验哦！")
    }

    val dpPerGridY = (canvasSize.height / density.density) / gridH.toFloat()
    val toleranceR = (14f / dpPerGridY).roundToInt().coerceIn(5, 13)
    val coverageR = (15f / dpPerGridY).roundToInt().coerceIn(6, 14)

    fun computeBfsDistances(seeds: BooleanArray, maxDist: Int): IntArray {
        val dist = IntArray(totalCells) { Int.MAX_VALUE }
        val queue = IntArray(totalCells)
        var head = 0
        var tail = 0
        for (i in 0 until totalCells) {
            if (seeds[i]) {
                dist[i] = 0
                queue[tail++] = i
            }
        }
        while (head < tail) {
            val cur = queue[head++]
            val curDist = dist[cur]
            if (curDist >= maxDist) continue
            val nextDist = curDist + 1
            val x = cur % gridW
            val y = cur / gridW
            if (x > 0) {
                val n = cur - 1
                if (dist[n] > nextDist) {
                    dist[n] = nextDist
                    queue[tail++] = n
                }
            }
            if (x + 1 < gridW) {
                val n = cur + 1
                if (dist[n] > nextDist) {
                    dist[n] = nextDist
                    queue[tail++] = n
                }
            }
            if (y > 0) {
                val n = cur - gridW
                if (dist[n] > nextDist) {
                    dist[n] = nextDist
                    queue[tail++] = n
                }
            }
            if (y + 1 < gridH) {
                val n = cur + gridW
                if (dist[n] > nextDist) {
                    dist[n] = nextDist
                    queue[tail++] = n
                }
            }
        }
        return dist
    }

    val distToTemplate = computeBfsDistances(templateMask, toleranceR + 1)
    var onTrackCount = 0
    for (i in 0 until totalCells) {
        if (userMask[i] && distToTemplate[i] <= toleranceR) {
            onTrackCount++
        }
    }
    val onTrackRatio = onTrackCount.toFloat() / userCellCount.toFloat()
    if (onTrackRatio < 0.72f) {
        return TracingCheckResult.Failed("描得偏离字母轮廓太多啦，请沿着灰色字母重新描写一遍！")
    }

    val distToUser = computeBfsDistances(userMask, coverageR + 1)
    var coveredTemplateCount = 0
    val regionTotal = IntArray(16)
    val regionHit = IntArray(16)
    val spanW = (maxTx - minTx + 1).coerceAtLeast(1)
    val spanH = (maxTy - minTy + 1).coerceAtLeast(1)

    for (y in minTy..maxTy) {
        val gy = (((y - minTy) * 4) / spanH).coerceIn(0, 3)
        val rowOffset = y * gridW
        for (x in minTx..maxTx) {
            val idx = rowOffset + x
            if (templateMask[idx]) {
                val gx = (((x - minTx) * 4) / spanW).coerceIn(0, 3)
                val regionIdx = gy * 4 + gx
                regionTotal[regionIdx]++
                if (distToUser[idx] <= coverageR) {
                    coveredTemplateCount++
                    regionHit[regionIdx]++
                }
            }
        }
    }

    val coverageRatio = coveredTemplateCount.toFloat() / templateCount.toFloat()
    var activeRegions = 0
    var hitRegions = 0
    for (r in 0 until 16) {
        if (regionTotal[r] >= 3) {
            activeRegions++
            if (regionHit[r] > 0) {
                hitRegions++
            }
        }
    }
    val regionRatio = if (activeRegions == 0) 1f else hitRegions.toFloat() / activeRegions.toFloat()
    if (coverageRatio < 0.68f || regionRatio < 0.75f) {
        return TracingCheckResult.Failed("还有部分笔画没有描完整哦，请对照灰色字母重新描写一遍！")
    }

    return TracingCheckResult.Passed
}

/**
 * Interactive finger-tracing pad inside 四线三格 for practicing Pinyin writing.
 */
@Composable
fun TracingPadCanvas(
    symbol: String,
    accentColor: Color,
    tracingCount: Int,
    onCompleteTracing: () -> Unit,
    modifier: Modifier = Modifier,
    onValidationFailed: () -> Unit = {}
) {
    val crayonColors = remember {
        listOf(PrimaryCoral, SecondaryMint, TertiarySky, BerryPlum)
    }
    var selectedCrayon by remember { mutableStateOf(accentColor) }
    val completedStrokes = remember(symbol) { mutableStateListOf<ColoredStroke>() }
    val activePoints = remember(symbol) { mutableListOf<Offset>() }
    var activeDrawTick by remember(symbol) { mutableIntStateOf(0) }
    var celebrated by remember(symbol) { mutableStateOf(false) }
    var validationError by remember(symbol) { mutableStateOf<String?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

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
                .border(
                    width = 2.dp,
                    color = if (validationError != null) ErrorRose else accentColor.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(24.dp)
                )
                .onSizeChanged { canvasSize = it }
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

            // User drawing layer (reads activeDrawTick inside DrawScope to skip recomposition during drags)
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(symbol, selectedCrayon) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                if (validationError != null) {
                                    completedStrokes.clear()
                                    validationError = null
                                }
                                celebrated = false
                                activePoints.clear()
                                activePoints.add(offset)
                                activeDrawTick++
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                activePoints.add(change.position)
                                activeDrawTick++
                            },
                            onDragEnd = {
                                if (activePoints.size > 1) {
                                    completedStrokes.add(ColoredStroke(selectedCrayon, activePoints.toList()))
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

        AnimatedVisibility(visible = validationError != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tracing_validation_error"),
                shape = RoundedCornerShape(16.dp),
                color = adaptiveCardTint(ErrorRoseContainer, ErrorRose, 0.22f),
                border = BorderStroke(1.2.dp, ErrorRose.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = "描写检验未通过",
                        tint = ErrorRose,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = validationError.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDarkPalette()) Color(0xFFFFB4C6) else Color(0xFF881337),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    completedStrokes.clear()
                    activePoints.clear()
                    activeDrawTick++
                    celebrated = false
                    validationError = null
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
                        when (val result = evaluateTracingAccuracy(
                            symbol = symbol,
                            strokes = completedStrokes.map { it.points },
                            canvasSize = canvasSize,
                            density = density,
                            textMeasurer = textMeasurer
                        )) {
                            is TracingCheckResult.Passed -> {
                                validationError = null
                                celebrated = true
                                onCompleteTracing()
                            }
                            is TracingCheckResult.Failed -> {
                                validationError = result.message
                                celebrated = false
                                onValidationFailed()
                            }
                        }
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
                AutoFitSingleLineText(
                    if (celebrated) {
                        com.example.model.EncouragementCatalog.tracingPraiseFor(tracingCount)
                    } else {
                        "完成描红 +1★"
                    }
                )
            }
        }
    }
}
