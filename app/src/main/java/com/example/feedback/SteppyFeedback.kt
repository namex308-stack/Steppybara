package com.example.feedback

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure PCM synthesizer producing warm kalimba/celesta-like acoustic notes with
 * zero external audio assets. All arrays are normalized and anti-click faded.
 */
object SynthEngine {
    const val SAMPLE_RATE = 22_050

    data class NoteSpec(
        val freqHz: Double,
        val startMs: Int,
        val durationMs: Int,
        val gain: Double = 0.24,
        val glideEndFreqHz: Double? = null,
        val decayRate: Double = 7.5
    )

    fun renderNotesToPcm(notes: List<NoteSpec>, sampleRate: Int = SAMPLE_RATE): ShortArray {
        if (notes.isEmpty()) return ShortArray(0)
        val totalMs = notes.maxOf { it.startMs + it.durationMs } + 40
        val totalSamples = (totalMs * sampleRate) / 1000
        val mix = DoubleArray(totalSamples)

        for (note in notes) {
            val startIdx = (note.startMs * sampleRate) / 1000
            val lengthSamples = ((note.durationMs * sampleRate) / 1000).coerceAtLeast(1)
            val attackSamples = (0.008 * sampleRate).toInt().coerceAtLeast(1) // 8ms soft attack
            val releaseSamples = (0.025 * sampleRate).toInt().coerceAtLeast(1) // 25ms tail fade
            var phase = 0.0

            for (i in 0 until lengthSamples) {
                val idx = startIdx + i
                if (idx >= totalSamples) break
                val tSec = i.toDouble() / sampleRate
                val progress = i.toDouble() / lengthSamples

                val freq = if (note.glideEndFreqHz != null) {
                    note.freqHz + (note.glideEndFreqHz - note.freqHz) * progress
                } else {
                    note.freqHz
                }
                phase += (2.0 * PI * freq) / sampleRate

                // Soft woody warmth: fundamental + subtle 2nd & 3rd overtones
                val fundamental = sin(phase)
                val second = 0.22 * sin(2.0 * phase) * exp(-note.decayRate * 1.6 * tSec)
                val third = 0.06 * sin(3.0 * phase) * exp(-note.decayRate * 2.5 * tSec)
                val raw = fundamental + second + third

                val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
                val release = if (i > lengthSamples - releaseSamples) {
                    ((lengthSamples - i).toDouble() / releaseSamples).coerceAtLeast(0.0)
                } else 1.0
                val env = attack * release * exp(-note.decayRate * tSec)

                mix[idx] += raw * env * note.gain
            }
        }

        // Soft limiter prevents any clipping when overlapping chime notes ring together
        return ShortArray(totalSamples) { i ->
            val v = mix[i].coerceIn(-0.92, 0.92)
            (v * Short.MAX_VALUE).toInt().toShort()
        }
    }

    fun petNotes(pitchJitter: Double = 1.0): List<NoteSpec> = listOf(
        NoteSpec(freqHz = 523.25 * pitchJitter, startMs = 0, durationMs = 130, gain = 0.20, decayRate = 11.0), // C5
        NoteSpec(freqHz = 659.25 * pitchJitter, startMs = 55, durationMs = 170, gain = 0.16, decayRate = 9.5)  // E5
    )

    fun softPopNotes(): List<NoteSpec> = listOf(
        NoteSpec(freqHz = 410.0, glideEndFreqHz = 640.0, startMs = 0, durationMs = 75, gain = 0.16, decayRate = 15.0)
    )

    fun milestoneChimeNotes(): List<NoteSpec> = listOf(
        NoteSpec(freqHz = 523.25, startMs = 0, durationMs = 360, gain = 0.20, decayRate = 5.5),   // C5
        NoteSpec(freqHz = 659.25, startMs = 95, durationMs = 380, gain = 0.19, decayRate = 5.2),  // E5
        NoteSpec(freqHz = 783.99, startMs = 190, durationMs = 460, gain = 0.18, decayRate = 4.6)  // G5
    )

    fun goalReachedNotes(): List<NoteSpec> = listOf(
        NoteSpec(freqHz = 523.25, startMs = 0, durationMs = 420, gain = 0.20, decayRate = 4.8),   // C5
        NoteSpec(freqHz = 659.25, startMs = 90, durationMs = 430, gain = 0.19, decayRate = 4.6),  // E5
        NoteSpec(freqHz = 783.99, startMs = 180, durationMs = 450, gain = 0.18, decayRate = 4.4), // G5
        NoteSpec(freqHz = 987.77, startMs = 270, durationMs = 500, gain = 0.16, decayRate = 4.0), // B5
        NoteSpec(freqHz = 1174.66, startMs = 360, durationMs = 620, gain = 0.14, decayRate = 3.6) // D6
    )

    fun stageUnlockNotes(): List<NoteSpec> = listOf(
        NoteSpec(freqHz = 392.00, startMs = 0, durationMs = 420, gain = 0.17, decayRate = 4.5),   // G4
        NoteSpec(freqHz = 493.88, startMs = 85, durationMs = 430, gain = 0.17, decayRate = 4.3),  // B4
        NoteSpec(freqHz = 587.33, startMs = 170, durationMs = 460, gain = 0.18, decayRate = 4.1), // D5
        NoteSpec(freqHz = 783.99, startMs = 255, durationMs = 520, gain = 0.19, decayRate = 3.9), // G5
        NoteSpec(freqHz = 880.00, startMs = 340, durationMs = 540, gain = 0.16, decayRate = 3.7), // A5
        NoteSpec(freqHz = 987.77, startMs = 430, durationMs = 700, gain = 0.18, decayRate = 3.2)  // B5
    )
}

/**
 * Coordinates subtle tactile haptics and gentle synthesized audio cues across STEPPYBARA.
 * Respects user Settings toggles, system silent/vibrate mode, and never blocks the UI thread.
 */
object SteppyFeedback {
    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var hapticsEnabled: Boolean = true

    @Volatile
    private var lastSoftPopMs: Long = -100L

    private const val SOFT_POP_MIN_INTERVAL_MS = 45L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val rng = Random(System.currentTimeMillis())

    fun configure(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        this.soundEnabled = soundEnabled
        this.hapticsEnabled = hapticsEnabled
    }

    /** Soft double-tap + gentle warm kalimba boop when petting the capybara. */
    fun playPet(context: Context) {
        val jitter = 0.96 + rng.nextDouble() * 0.09
        vibratePattern(
            context = context,
            timings = longArrayOf(0, 12, 34, 16),
            amplitudes = intArrayOf(0, 75, 0, 105)
        )
        playPcmAsync(context) { SynthEngine.renderNotesToPcm(SynthEngine.petNotes(jitter)) }
    }

    /** Delicate bubble-pop + single micro tick when equipping an accessory, scrubbing, or toggling a control. */
    fun playSoftPop(context: Context) {
        val now = SystemClock.elapsedRealtime()
        if (now - lastSoftPopMs < SOFT_POP_MIN_INTERVAL_MS) return
        lastSoftPopMs = now
        vibratePattern(
            context = context,
            timings = longArrayOf(0, 10),
            amplitudes = intArrayOf(0, 70)
        )
        playPcmAsync(context) { SynthEngine.renderNotesToPcm(SynthEngine.softPopNotes()) }
    }

    /** Uplifting 3-note kalimba arpeggio for halfway progress or newly unlocked badges. */
    fun playMilestoneChime(context: Context) {
        vibratePattern(
            context = context,
            timings = longArrayOf(0, 18, 50, 22, 50, 28),
            amplitudes = intArrayOf(0, 85, 0, 120, 0, 155)
        )
        playPcmAsync(context) { SynthEngine.renderNotesToPcm(SynthEngine.milestoneChimeNotes()) }
    }

    /** Joyful major-9th celesta shimmer when reaching the daily step goal. */
    fun playGoalReached(context: Context) {
        vibratePattern(
            context = context,
            timings = longArrayOf(0, 20, 52, 24, 52, 32, 48, 42),
            amplitudes = intArrayOf(0, 95, 0, 130, 0, 165, 0, 195)
        )
        playPcmAsync(context) { SynthEngine.renderNotesToPcm(SynthEngine.goalReachedNotes()) }
    }

    /** Magical sunlit ascending cascade for Evolution stage unlocks. */
    fun playStageUnlock(context: Context) {
        vibratePattern(
            context = context,
            timings = longArrayOf(0, 16, 42, 22, 42, 28, 42, 34, 48, 48),
            amplitudes = intArrayOf(0, 80, 0, 115, 0, 150, 0, 180, 0, 210)
        )
        playPcmAsync(context) { SynthEngine.renderNotesToPcm(SynthEngine.stageUnlockNotes()) }
    }

    private fun vibratePattern(context: Context, timings: LongArray, amplitudes: IntArray) {
        if (!hapticsEnabled) return
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (!vibrator.hasVibrator()) return
            val effect = if (vibrator.hasAmplitudeControl()) {
                VibrationEffect.createWaveform(timings, amplitudes, -1)
            } else {
                VibrationEffect.createWaveform(timings, -1)
            }
            vibrator.vibrate(effect)
        }
    }

    private fun playPcmAsync(context: Context, buildPcm: () -> ShortArray) {
        if (!soundEnabled) return
        val appContext = context.applicationContext
        scope.launch {
            var track: AudioTrack? = null
            try {
                val audioManager = appContext.getSystemService(AudioManager::class.java)
                if (audioManager != null && audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) {
                    return@launch
                }
                val pcm = buildPcm()
                if (pcm.isEmpty()) return@launch

                val bufferBytes = pcm.size * 2
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                val format = AudioFormat.Builder()
                    .setSampleRate(SynthEngine.SAMPLE_RATE)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()

                track = AudioTrack.Builder()
                    .setAudioAttributes(attrs)
                    .setAudioFormat(format)
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val sleepMs = (pcm.size * 1000L) / SynthEngine.SAMPLE_RATE + 120L
                delay(sleepMs)
            } catch (_: Throwable) {
                // Keep synthesized cues strictly best-effort and non-fatal
            } finally {
                runCatching { track?.stop() }
                runCatching { track?.release() }
            }
        }
    }
}
