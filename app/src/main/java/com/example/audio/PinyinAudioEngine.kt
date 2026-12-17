package com.example.audio

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Bundle
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.util.Log
import com.example.model.PinyinTone
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

sealed interface TtsEngineState {
    data object Checking : TtsEngineState
    data class Ready(val engineLabel: String) : TtsEngineState
    data class MissingChineseData(val enginePackage: String?, val engineLabel: String?) : TtsEngineState
    data object Unavailable : TtsEngineState
}

class PinyinAudioEngine(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var isChineseVoiceAvailable = false
    private var audioJob: Job? = null

    private val _ttsState = MutableStateFlow<TtsEngineState>(TtsEngineState.Checking)
    val ttsState: StateFlow<TtsEngineState> = _ttsState.asStateFlow()

    @Volatile
    private var pendingSpeech: Pair<String, Boolean>? = null

    private val chineseLocales = listOf(
        Locale.SIMPLIFIED_CHINESE,
        Locale.CHINA,
        Locale.forLanguageTag("zh-CN"),
        Locale.CHINESE,
        Locale.TAIWAN,
        Locale.TRADITIONAL_CHINESE
    )

    private val preferredChineseEngines = listOf(
        "com.google.android.tts",
        "com.iflytek.speechcloud",
        "com.xiaomi.mibrain.speech",
        "com.huawei.hiai",
        "com.baidu.duersdk.opensdk",
        "com.samsung.SMT"
    )

    init {
        scope.launch {
            initDefaultTts()
        }
    }

    fun retryInit() {
        releaseTtsOnly()
        _ttsState.value = TtsEngineState.Checking
        scope.launch {
            initDefaultTts()
        }
    }

    private fun initDefaultTts() {
        try {
            var tempTts: TextToSpeech? = null
            tempTts = TextToSpeech(appContext) { status ->
                val engine = tempTts ?: tts ?: return@TextToSpeech
                if (status == TextToSpeech.SUCCESS) {
                    handleEngineConnected(engine, remainingCandidates = null, firstMissingEngine = null)
                } else {
                    Log.w("PinyinAudioEngine", "Default TTS init failed ($status), probing other engines")
                    probeOtherEngines(engine, remainingCandidates = null, firstMissingEngine = null)
                }
            }
            tts = tempTts
        } catch (e: Exception) {
            Log.w("PinyinAudioEngine", "TTS unavailable: ${e.message}")
            isTtsReady = false
            isChineseVoiceAvailable = false
            _ttsState.value = TtsEngineState.Unavailable
        }
    }

    private fun handleEngineConnected(
        engine: TextToSpeech,
        remainingCandidates: List<TextToSpeech.EngineInfo>?,
        firstMissingEngine: Pair<String, String>?
    ) {
        val defaultPkg = runCatching { engine.defaultEngine }.getOrNull()
        val allEngines = runCatching { engine.engines }.getOrDefault(emptyList())
        val currentPkg = defaultPkg ?: allEngines.firstOrNull()?.name
        val currentLabel = allEngines.firstOrNull { it.name == currentPkg }?.label ?: currentPkg ?: "系统语音"

        val langResult = tryApplyChineseLocale(engine)
        if (langResult == LocaleCheckResult.SUPPORTED) {
            configureMediaAttributes(engine)
            tts = engine
            isTtsReady = true
            isChineseVoiceAvailable = true
            _ttsState.value = TtsEngineState.Ready(currentLabel)
            flushPendingSpeech()
            return
        }

        val updatedMissing = if (langResult == LocaleCheckResult.MISSING_DATA && firstMissingEngine == null) {
            (currentPkg ?: "") to currentLabel
        } else {
            firstMissingEngine
        }

        // Default or current engine didn't support Chinese; try other installed engines
        val candidates = remainingCandidates ?: buildCandidateEngines(allEngines, excludePkg = defaultPkg)
        if (candidates.isNotEmpty()) {
            try {
                engine.shutdown()
            } catch (_: Exception) {
            }
            probeOtherEngines(engine = null, remainingCandidates = candidates, firstMissingEngine = updatedMissing)
        } else {
            isTtsReady = true
            isChineseVoiceAvailable = false
            _ttsState.value = if (updatedMissing != null) {
                TtsEngineState.MissingChineseData(
                    enginePackage = updatedMissing.first.ifBlank { null },
                    engineLabel = updatedMissing.second
                )
            } else {
                TtsEngineState.MissingChineseData(enginePackage = currentPkg, engineLabel = currentLabel)
            }
        }
    }

    private fun probeOtherEngines(
        engine: TextToSpeech?,
        remainingCandidates: List<TextToSpeech.EngineInfo>?,
        firstMissingEngine: Pair<String, String>?
    ) {
        val allEngines = if (remainingCandidates == null && engine != null) {
            val list = runCatching { engine.engines }.getOrDefault(emptyList())
            val defPkg = runCatching { engine.defaultEngine }.getOrNull()
            try {
                engine.shutdown()
            } catch (_: Exception) {
            }
            buildCandidateEngines(list, excludePkg = defPkg)
        } else {
            remainingCandidates.orEmpty()
        }

        if (allEngines.isEmpty()) {
            isTtsReady = false
            isChineseVoiceAvailable = false
            _ttsState.value = if (firstMissingEngine != null) {
                TtsEngineState.MissingChineseData(
                    enginePackage = firstMissingEngine.first.ifBlank { null },
                    engineLabel = firstMissingEngine.second
                )
            } else {
                TtsEngineState.Unavailable
            }
            return
        }

        val next = allEngines.first()
        val tail = allEngines.drop(1)
        try {
            var candidateTts: TextToSpeech? = null
            candidateTts = TextToSpeech(appContext, { status ->
                val active = candidateTts ?: return@TextToSpeech
                if (status == TextToSpeech.SUCCESS) {
                    val res = tryApplyChineseLocale(active)
                    if (res == LocaleCheckResult.SUPPORTED) {
                        configureMediaAttributes(active)
                        tts = active
                        isTtsReady = true
                        isChineseVoiceAvailable = true
                        _ttsState.value = TtsEngineState.Ready(next.label ?: next.name)
                        flushPendingSpeech()
                    } else {
                        val nextMissing = if (res == LocaleCheckResult.MISSING_DATA && firstMissingEngine == null) {
                            next.name to (next.label ?: next.name)
                        } else {
                            firstMissingEngine
                        }
                        try {
                            active.shutdown()
                        } catch (_: Exception) {
                        }
                        probeOtherEngines(null, tail, nextMissing)
                    }
                } else {
                    try {
                        active.shutdown()
                    } catch (_: Exception) {
                    }
                    probeOtherEngines(null, tail, firstMissingEngine)
                }
            }, next.name)
            tts = candidateTts
        } catch (e: Exception) {
            Log.w("PinyinAudioEngine", "Failed probing engine ${next.name}: ${e.message}")
            probeOtherEngines(null, tail, firstMissingEngine)
        }
    }

    private fun buildCandidateEngines(
        engines: List<TextToSpeech.EngineInfo>,
        excludePkg: String?
    ): List<TextToSpeech.EngineInfo> {
        return engines
            .filter { it.name != excludePkg }
            .sortedBy { info ->
                val idx = preferredChineseEngines.indexOf(info.name)
                if (idx >= 0) idx else Int.MAX_VALUE
            }
    }

    private enum class LocaleCheckResult { SUPPORTED, MISSING_DATA, NOT_SUPPORTED }

    private fun tryApplyChineseLocale(engine: TextToSpeech): LocaleCheckResult {
        var sawMissingData = false
        for (locale in chineseLocales) {
            val res = runCatching { engine.setLanguage(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (res == TextToSpeech.LANG_AVAILABLE ||
                res == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
                res == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE
            ) {
                return LocaleCheckResult.SUPPORTED
            }
            if (res == TextToSpeech.LANG_MISSING_DATA) {
                sawMissingData = true
            }
        }
        return if (sawMissingData) LocaleCheckResult.MISSING_DATA else LocaleCheckResult.NOT_SUPPORTED
    }

    private fun configureMediaAttributes(engine: TextToSpeech) {
        runCatching {
            engine.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
        }
    }

    private fun flushPendingSpeech() {
        val pending = pendingSpeech ?: return
        pendingSpeech = null
        speakTtsInternal(pending.first, pending.second, TextToSpeech.QUEUE_FLUSH)
    }

    fun createInstallTtsDataIntent(): Intent {
        val intent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val state = _ttsState.value
        if (state is TtsEngineState.MissingChineseData && !state.enginePackage.isNullOrBlank()) {
            intent.setPackage(state.enginePackage)
        }
        return intent
    }

    fun createTtsSettingsIntent(): Intent {
        return Intent("com.android.settings.TTS_SETTINGS").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun createFallbackSettingsIntent(): Intent {
        return Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun speakMandarin(
        text: String,
        slowSpeech: Boolean,
        toneChime: PinyinTone? = null,
        playChime: Boolean = true
    ) {
        if (!isTtsReady && _ttsState.value is TtsEngineState.Checking) {
            pendingSpeech = text to slowSpeech
        } else {
            speakTtsInternal(text = text, slowSpeech = slowSpeech, queueMode = TextToSpeech.QUEUE_FLUSH)
        }

        if (playChime && toneChime != null) {
            playToneContour(toneChime)
        } else if (!isTtsReady || !isChineseVoiceAvailable) {
            playGentlePop()
        }
    }

    /**
     * Speaks a list of syllables/words sequentially (used for random multi-syllable train blending).
     */
    fun speakSequence(
        items: List<Pair<String, PinyinTone?>>,
        slowSpeech: Boolean,
        playChime: Boolean
    ) {
        if (items.isEmpty()) return
        audioJob?.cancel()
        audioJob = scope.launch {
            for ((index, pair) in items.withIndex()) {
                if (!isActive) break
                val (text, tone) = pair
                if (isTtsReady && isChineseVoiceAvailable) {
                    speakTtsInternal(
                        text = text,
                        slowSpeech = slowSpeech,
                        queueMode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                    )
                }
                if (playChime && tone != null) {
                    val buffer = buildToneContourBuffer(tone)
                    playPcmBuffer(buffer, 22050)
                } else if (!isTtsReady || !isChineseVoiceAvailable) {
                    val noteFreq = 523.25 + index * 65.0
                    playNotes(listOf(noteFreq to 0.14))
                }
                delay(if (slowSpeech) 820L else 620L)
            }
        }
    }

    /**
     * Plays a joyful kitten celebration: bright bell fanfare + two cute synthesized meows
     * and optional friendly Mandarin cheer.
     */
    fun playHappyCatCelebration(playVoice: Boolean = true) {
        audioJob?.cancel()
        audioJob = scope.launch {
            val sampleRate = 22050
            val samples = mutableListOf<Short>()

            appendBellNotes(
                samples,
                listOf(523.25 to 0.08, 659.25 to 0.08, 783.99 to 0.09, 1046.50 to 0.15),
                sampleRate
            )
            appendSilence(samples, 0.06, sampleRate)
            appendCuteMeow(samples, durationSec = 0.28, baseFreq = 560.0, peakFreq = 920.0, sampleRate = sampleRate)
            appendSilence(samples, 0.07, sampleRate)
            appendCuteMeow(samples, durationSec = 0.34, baseFreq = 640.0, peakFreq = 1080.0, sampleRate = sampleRate)

            playPcmBuffer(samples.toShortArray(), sampleRate)

            if (playVoice && isTtsReady && isChineseVoiceAvailable) {
                delay(120L)
                speakTtsInternal(
                    text = "喵呜！小雪真棒！",
                    slowSpeech = false,
                    queueMode = TextToSpeech.QUEUE_FLUSH
                )
            }
        }
    }

    /**
     * Plays a single gentle cute kitten meow when tapping a cat reward card or mascot.
     */
    fun playMeowSound(voicePhrase: String? = null) {
        audioJob?.cancel()
        audioJob = scope.launch {
            val sampleRate = 22050
            val samples = mutableListOf<Short>()
            appendCuteMeow(samples, durationSec = 0.32, baseFreq = 590.0, peakFreq = 960.0, sampleRate = sampleRate)
            playPcmBuffer(samples.toShortArray(), sampleRate)

            if (!voicePhrase.isNullOrBlank() && isTtsReady && isChineseVoiceAvailable) {
                delay(80L)
                speakTtsInternal(
                    text = voicePhrase,
                    slowSpeech = false,
                    queueMode = TextToSpeech.QUEUE_FLUSH
                )
            }
        }
    }

    /**
     * Multi-step Voice Coach playback: speaks ordered instructional segments with pauses
     * and optional gentle rhythmic cues, notifying the UI of the current step index.
     */
    fun speakCoachSequence(
        segments: List<Pair<String, Long>>,
        slowSpeech: Boolean,
        playBeatBetween: Boolean = false,
        onStepChanged: (Int) -> Unit = {},
        onFinished: () -> Unit = {}
    ) {
        if (segments.isEmpty()) {
            onFinished()
            return
        }
        audioJob?.cancel()
        audioJob = scope.launch {
            for ((index, pair) in segments.withIndex()) {
                if (!isActive) return@launch
                onStepChanged(index)
                val (text, waitMs) = pair
                if (playBeatBetween && index > 0) {
                    playNotes(listOf(659.25 to 0.08, 783.99 to 0.10))
                }
                if (isTtsReady && isChineseVoiceAvailable) {
                    speakTtsInternal(
                        text = text,
                        slowSpeech = slowSpeech,
                        queueMode = TextToSpeech.QUEUE_FLUSH
                    )
                } else {
                    playNotes(listOf((523.25 + index * 55.0) to 0.14))
                }
                val adjustedWait = if (slowSpeech) (waitMs * 1.25f).toLong() else waitMs
                delay(adjustedWait)
            }
            if (isActive) {
                onFinished()
            }
        }
    }

    fun stopCoachAudio() {
        audioJob?.cancel()
        runCatching { tts?.stop() }
    }

    private fun speakTtsInternal(text: String, slowSpeech: Boolean, queueMode: Int) {
        if (isTtsReady && isChineseVoiceAvailable) {
            try {
                val params = Bundle().apply {
                    putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
                }
                tts?.setSpeechRate(if (slowSpeech) 0.68f else 0.95f)
                tts?.setPitch(1.10f)
                val status = tts?.speak(text, queueMode, params, "pinyin_${System.currentTimeMillis()}")
                if (status == TextToSpeech.ERROR) {
                    Log.w("PinyinAudioEngine", "TTS speak returned ERROR, re-initializing engine")
                    retryInit()
                }
            } catch (e: Exception) {
                Log.w("PinyinAudioEngine", "TTS speak failed: ${e.message}")
            }
        }
    }

    fun playToneContour(tone: PinyinTone, delayMs: Long = 0L) {
        audioJob?.cancel()
        audioJob = scope.launch {
            if (delayMs > 0) delay(delayMs)
            val buffer = buildToneContourBuffer(tone)
            playPcmBuffer(buffer, 22050)
        }
    }

    private fun buildToneContourBuffer(tone: PinyinTone): ShortArray {
        val sampleRate = 22050
        val durationSec = 0.36
        val numSamples = (sampleRate * durationSec).toInt()
        val buffer = ShortArray(numSamples)
        var phase = 0.0

        for (i in 0 until numSamples) {
            val t = i.toDouble() / numSamples
            val freq = when (tone) {
                PinyinTone.FIRST -> 440.0
                PinyinTone.SECOND -> 300.0 + 180.0 * t
                PinyinTone.THIRD -> {
                    if (t < 0.45) 330.0 - 100.0 * (t / 0.45)
                    else 230.0 + 190.0 * ((t - 0.45) / 0.55)
                }
                PinyinTone.FOURTH -> 520.0 - 270.0 * t
            }
            val envelope = when {
                t < 0.08 -> t / 0.08
                t > 0.85 -> (1.0 - t) / 0.15
                else -> 1.0
            }
            phase += 2.0 * PI * freq / sampleRate
            val sample = (sin(phase) * 0.78 + sin(phase * 2.0) * 0.18) * envelope * 0.28
            buffer[i] = (sample * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    fun playSuccessChime() {
        audioJob?.cancel()
        audioJob = scope.launch {
            playNotes(listOf(523.25 to 0.10, 659.25 to 0.10, 783.99 to 0.18))
        }
    }

    fun playGentleTryAgain() {
        audioJob?.cancel()
        audioJob = scope.launch {
            playNotes(listOf(330.0 to 0.12, 293.66 to 0.16))
        }
    }

    private fun playGentlePop() {
        audioJob?.cancel()
        audioJob = scope.launch {
            playNotes(listOf(523.25 to 0.10))
        }
    }

    private fun appendCuteMeow(
        out: MutableList<Short>,
        durationSec: Double,
        baseFreq: Double,
        peakFreq: Double,
        sampleRate: Int
    ) {
        val count = (sampleRate * durationSec).toInt()
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val pitchContour = when {
                t < 0.28 -> baseFreq + (peakFreq - baseFreq) * (t / 0.28)
                t < 0.55 -> peakFreq + sin((t - 0.28) * 18.0) * 18.0
                else -> peakFreq - (peakFreq - baseFreq * 0.92) * ((t - 0.55) / 0.45)
            }
            val env = when {
                t < 0.10 -> t / 0.10
                t > 0.75 -> (1.0 - t) / 0.25
                else -> 1.0
            }
            phase += 2.0 * PI * pitchContour / sampleRate
            val wave = sin(phase) * 0.62 +
                sin(phase * 2.0) * 0.26 +
                sin(phase * 3.0) * 0.12
            val sample = wave * env * 0.34
            out.add(
                (sample * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            )
        }
    }

    private fun appendBellNotes(
        out: MutableList<Short>,
        notes: List<Pair<Double, Double>>,
        sampleRate: Int
    ) {
        for ((freq, dur) in notes) {
            val count = (sampleRate * dur).toInt()
            for (i in 0 until count) {
                val t = i.toDouble() / count
                val env = (1.0 - t) * (if (t < 0.06) t / 0.06 else 1.0)
                val s = (sin(2.0 * PI * freq * i / sampleRate) * 0.8 +
                    sin(2.0 * PI * freq * 2.0 * i / sampleRate) * 0.18) * env * 0.24
                out.add(
                    (s * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                )
            }
        }
    }

    private fun appendSilence(out: MutableList<Short>, durationSec: Double, sampleRate: Int) {
        val count = (sampleRate * durationSec).toInt()
        repeat(count) { out.add(0) }
    }

    private fun playNotes(notes: List<Pair<Double, Double>>) {
        val sampleRate = 22050
        val allSamples = mutableListOf<Short>()
        for ((freq, dur) in notes) {
            val count = (sampleRate * dur).toInt()
            for (i in 0 until count) {
                val t = i.toDouble() / count
                val env = (1.0 - t) * (if (t < 0.05) t / 0.05 else 1.0)
                val s = sin(2.0 * PI * freq * i / sampleRate) * env * 0.25
                allSamples.add((s * Short.MAX_VALUE).toInt().toShort())
            }
        }
        playPcmBuffer(allSamples.toShortArray(), sampleRate)
    }

    private fun playPcmBuffer(buffer: ShortArray, sampleRate: Int) {
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(maxOf(minBuf, buffer.size * 2))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(buffer, 0, buffer.size)
            track.play()
            val sleepMs = (buffer.size * 1000L) / sampleRate + 60L
            Thread.sleep(sleepMs)
            track.stop()
            track.release()
        } catch (e: Exception) {
            Log.w("PinyinAudioEngine", "AudioTrack playback skipped: ${e.message}")
        }
    }

    private fun releaseTtsOnly() {
        isTtsReady = false
        isChineseVoiceAvailable = false
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
    }

    fun release() {
        audioJob?.cancel()
        releaseTtsOnly()
    }
}
