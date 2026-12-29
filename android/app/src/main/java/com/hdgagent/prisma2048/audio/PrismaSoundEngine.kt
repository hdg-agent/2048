package com.hdgagent.prisma2048.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.hdgagent.prisma2048.engine.GameEngine
import com.hdgagent.prisma2048.model.PowerUpType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Pure Kotlin procedural PCM waveform synthesizer (zero external audio files).
 * Separated from Android AudioTrack playback so waveforms are directly unit-testable.
 */
object PrismaWaveSynth {
    const val SAMPLE_RATE = 44100

    // Lush C-major pentatonic scale spanning C5..C7 (in Hz)
    private val PENTATONIC_FREQS = doubleArrayOf(
        523.25,  // C5
        587.33,  // D5
        659.25,  // E5
        783.99,  // G5
        880.00,  // A5
        1046.50, // C6
        1174.66, // D6
        1318.51, // E6
        1567.98, // G6
        1760.00, // A6
        2093.00  // C7
    )

    fun frequencyForMerge(tileValue: Int, comboCount: Int): Double {
        val tier = (GameEngine.log2Int(tileValue) - 2).coerceAtLeast(0)
        val comboStep = (comboCount - 1).coerceAtLeast(0)
        val idx = (tier + comboStep).coerceIn(0, PENTATONIC_FREQS.lastIndex)
        return PENTATONIC_FREQS[idx]
    }

    fun synthesizeSlide(): ShortArray {
        val durationSec = 0.048
        val sampleCount = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(sampleCount)
        var phase = 0.0
        var noiseState = 0x12345678
        for (i in 0 until sampleCount) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / sampleCount
            val freq = 210.0 - 95.0 * progress
            phase += 2.0 * PI * freq / SAMPLE_RATE

            // Fast linear congruential soft breath noise
            noiseState = noiseState * 1664525 + 1013904223
            val noise = ((noiseState ushr 16) / 32768.0) - 1.0

            val env = sin(PI * progress) * exp(-18.0 * t)
            val wave = (0.72 * sin(phase) + 0.28 * noise) * env * 0.24
            samples[i] = floatToPcm16(wave)
        }
        return samples
    }

    fun synthesizeMerge(tileValue: Int, comboCount: Int, isFever: Boolean): ShortArray {
        val baseFreq = frequencyForMerge(tileValue, comboCount)
        val isHighTier = tileValue >= 128
        val durationSec = when {
            isFever -> 0.24
            isHighTier -> 0.21
            else -> 0.15
        }
        val sampleCount = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(sampleCount)
        val decayRate = if (isHighTier || isFever) 10.5 else 15.0

        for (i in 0 until sampleCount) {
            val t = i.toDouble() / SAMPLE_RATE
            val attack = (t / 0.004).coerceAtMost(1.0)
            val env = attack * exp(-decayRate * t)

            val fundamental = sin(2.0 * PI * baseFreq * t)
            val secondHarmonic = 0.32 * sin(2.0 * PI * (baseFreq * 2.0) * t) * exp(-18.0 * t)
            val thirdHarmonic = if (isHighTier || isFever) {
                0.18 * sin(2.0 * PI * (baseFreq * 3.0) * t) * exp(-22.0 * t)
            } else {
                0.08 * sin(2.0 * PI * (baseFreq * 3.0) * t) * exp(-26.0 * t)
            }
            val feverShimmer = if (isFever) {
                0.22 * sin(2.0 * PI * (baseFreq * 1.5) * t) * exp(-12.0 * t)
            } else {
                0.0
            }

            val amp = if (isFever) 0.42 else 0.36
            val sample = (fundamental + secondHarmonic + thirdHarmonic + feverShimmer) * env * amp
            samples[i] = floatToPcm16(sample)
        }
        return samples
    }

    fun synthesizeFeverStart(): ShortArray {
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 880.00, 1046.50)
        return synthesizeArpeggio(
            frequencies = notes,
            stepSec = 0.055,
            noteTailSec = 0.18,
            amplitude = 0.34,
            bright = true
        )
    }

    fun synthesizeVictory2048(): ShortArray {
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 987.77, 1046.50, 1318.51)
        return synthesizeArpeggio(
            frequencies = notes,
            stepSec = 0.075,
            noteTailSec = 0.28,
            amplitude = 0.36,
            bright = true
        )
    }

    fun synthesizeGameOver(): ShortArray {
        val notes = doubleArrayOf(392.00, 329.63, 261.63)
        return synthesizeArpeggio(
            frequencies = notes,
            stepSec = 0.11,
            noteTailSec = 0.24,
            amplitude = 0.30,
            bright = false
        )
    }

    fun synthesizeThaw(): ShortArray {
        val notes = doubleArrayOf(1318.51, 1760.00, 2093.00)
        return synthesizeArpeggio(
            frequencies = notes,
            stepSec = 0.032,
            noteTailSec = 0.13,
            amplitude = 0.28,
            bright = true
        )
    }

    fun synthesizePowerUp(type: PowerUpType): ShortArray = when (type) {
        PowerUpType.UNDO -> synthesizeArpeggio(
            frequencies = doubleArrayOf(659.25, 523.25),
            stepSec = 0.05,
            noteTailSec = 0.12,
            amplitude = 0.28,
            bright = false
        )
        PowerUpType.SWAP -> synthesizeArpeggio(
            frequencies = doubleArrayOf(783.99, 1046.50),
            stepSec = 0.045,
            noteTailSec = 0.12,
            amplitude = 0.30,
            bright = true
        )
        PowerUpType.ZAP_LOW -> synthesizeZapSparkle()
    }

    fun synthesizeBlockedBump(): ShortArray {
        val durationSec = 0.055
        val sampleCount = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(sampleCount)
        var phase = 0.0
        for (i in 0 until sampleCount) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / sampleCount
            // Warm wooden/ceramic pitch drop from ~145 Hz down to ~95 Hz
            val freq = 95.0 + 50.0 * (1.0 - progress) * (1.0 - progress)
            phase += 2.0 * PI * freq / SAMPLE_RATE

            val attack = (t / 0.0025).coerceAtMost(1.0)
            val release = ((durationSec - t) / 0.006).coerceIn(0.0, 1.0)
            val env = attack * release * exp(-26.0 * t)

            val fundamental = sin(phase)
            val warmSecond = 0.20 * sin(2.0 * phase) * exp(-45.0 * t)
            val ceramicTap = 0.08 * sin(3.15 * phase) * exp(-70.0 * t)
            val wave = (fundamental + warmSecond + ceramicTap) * env * 0.34
            samples[i] = floatToPcm16(wave)
        }
        return samples
    }

    fun synthesizeCompanionChirp(): ShortArray {
        // Sparkling 2-note crystalline ascending chime: E6 -> A6
        val notes = doubleArrayOf(1318.51, 1760.00)
        val stepSec = 0.068
        val noteTailSec = 0.17
        val totalDuration = (notes.size - 1) * stepSec + noteTailSec
        val totalSamples = (SAMPLE_RATE * totalDuration).toInt()
        val mix = DoubleArray(totalSamples)

        for (nIdx in notes.indices) {
            val freq = notes[nIdx]
            val startSample = (nIdx * stepSec * SAMPLE_RATE).toInt()
            val noteSamples = (noteTailSec * SAMPLE_RATE).toInt()
            for (j in 0 until noteSamples) {
                val outIdx = startSample + j
                if (outIdx >= totalSamples) break
                val t = j.toDouble() / SAMPLE_RATE
                val attack = (t / 0.003).coerceAtMost(1.0)
                val release = ((noteTailSec - t) / 0.012).coerceIn(0.0, 1.0)
                val env = attack * release * exp(-13.5 * t)

                val fundamental = sin(2.0 * PI * freq * t)
                val octaveBell = 0.26 * sin(2.0 * PI * (freq * 2.0) * t) * exp(-18.0 * t)
                val sparkleOver = 0.10 * sin(2.0 * PI * (freq * 3.0) * t) * exp(-28.0 * t)
                mix[outIdx] += (fundamental + octaveBell + sparkleOver) * env * 0.28
            }
        }

        val out = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val clamped = mix[i].coerceIn(-0.98, 0.98)
            out[i] = floatToPcm16(clamped)
        }
        return out
    }

    private fun synthesizeZapSparkle(): ShortArray {
        val durationSec = 0.22
        val sampleCount = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(sampleCount)
        var phase = 0.0
        for (i in 0 until sampleCount) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / sampleCount
            val freq = 1800.0 - 1150.0 * progress + 220.0 * sin(2.0 * PI * 36.0 * t)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = (t / 0.004).coerceAtMost(1.0) * exp(-11.0 * t)
            val tone = (0.7 * sin(phase) + 0.3 * sin(2.0 * phase)) * env * 0.36
            samples[i] = floatToPcm16(tone)
        }
        return samples
    }

    private fun synthesizeArpeggio(
        frequencies: DoubleArray,
        stepSec: Double,
        noteTailSec: Double,
        amplitude: Double,
        bright: Boolean
    ): ShortArray {
        val totalDuration = (frequencies.size - 1) * stepSec + noteTailSec
        val totalSamples = (SAMPLE_RATE * totalDuration).toInt()
        val mix = DoubleArray(totalSamples)

        for (nIdx in frequencies.indices) {
            val freq = frequencies[nIdx]
            val startSample = (nIdx * stepSec * SAMPLE_RATE).toInt()
            val noteSamples = (noteTailSec * SAMPLE_RATE).toInt()
            for (j in 0 until noteSamples) {
                val outIdx = startSample + j
                if (outIdx >= totalSamples) break
                val t = j.toDouble() / SAMPLE_RATE
                val attack = (t / 0.005).coerceAtMost(1.0)
                val env = attack * exp(-10.5 * t)
                val overtone = if (bright) {
                    0.28 * sin(2.0 * PI * (freq * 2.0) * t) * exp(-16.0 * t)
                } else {
                    0.12 * sin(2.0 * PI * (freq * 2.0) * t) * exp(-20.0 * t)
                }
                mix[outIdx] += (sin(2.0 * PI * freq * t) + overtone) * env * amplitude
            }
        }

        val out = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            // Soft tanh-like headroom limiting
            val clamped = mix[i].coerceIn(-0.98, 0.98)
            out[i] = floatToPcm16(clamped)
        }
        return out
    }

    private fun floatToPcm16(value: Double): Short {
        val clamped = value.coerceIn(-1.0, 1.0)
        return (clamped * Short.MAX_VALUE).toInt().toShort()
    }
}

class PrismaSoundEngine {
    @Volatile
    var enabled: Boolean = true

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val slidePcm: ShortArray by lazy { PrismaWaveSynth.synthesizeSlide() }
    private val blockedBumpPcm: ShortArray by lazy { PrismaWaveSynth.synthesizeBlockedBump() }
    private val companionChirpPcm: ShortArray by lazy { PrismaWaveSynth.synthesizeCompanionChirp() }
    private val feverPcm: ShortArray by lazy { PrismaWaveSynth.synthesizeFeverStart() }
    private val victoryPcm: ShortArray by lazy { PrismaWaveSynth.synthesizeVictory2048() }
    private val gameOverPcm: ShortArray by lazy { PrismaWaveSynth.synthesizeGameOver() }
    private val thawPcm: ShortArray by lazy { PrismaWaveSynth.synthesizeThaw() }

    fun playSlide() {
        if (!enabled) return
        playPcmAsync(slidePcm)
    }

    fun playBlockedBump() {
        if (!enabled) return
        playPcmAsync(blockedBumpPcm)
    }

    fun playCompanionChirp() {
        if (!enabled) return
        playPcmAsync(companionChirpPcm)
    }

    fun playMerge(tileValue: Int, comboCount: Int, isFever: Boolean) {
        if (!enabled) return
        scope.launch {
            val pcm = PrismaWaveSynth.synthesizeMerge(tileValue, comboCount, isFever)
            playPcmBlocking(pcm)
        }
    }

    fun playFeverStart() {
        if (!enabled) return
        playPcmAsync(feverPcm)
    }

    fun playVictory2048() {
        if (!enabled) return
        playPcmAsync(victoryPcm)
    }

    fun playGameOver() {
        if (!enabled) return
        playPcmAsync(gameOverPcm)
    }

    fun playThaw() {
        if (!enabled) return
        playPcmAsync(thawPcm)
    }

    fun playPowerUp(type: PowerUpType) {
        if (!enabled) return
        scope.launch {
            val pcm = PrismaWaveSynth.synthesizePowerUp(type)
            playPcmBlocking(pcm)
        }
    }

    fun release() {
        scope.cancel()
    }

    private fun playPcmAsync(pcm: ShortArray) {
        scope.launch {
            playPcmBlocking(pcm)
        }
    }

    private suspend fun playPcmBlocking(pcm: ShortArray) {
        if (pcm.isEmpty()) return
        val byteSize = pcm.size * 2
        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(PrismaWaveSynth.SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(byteSize)
                .build()
        }.getOrNull() ?: return

        try {
            if (track.state != AudioTrack.STATE_INITIALIZED) {
                return
            }
            track.write(pcm, 0, pcm.size)
            track.play()
            val durationMs = ((pcm.size.toLong() * 1000L) / PrismaWaveSynth.SAMPLE_RATE) + 60L
            delay(durationMs)
        } catch (_: Throwable) {
            // Gracefully ignore audio errors in headless/test or restricted audio environments
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }
}
