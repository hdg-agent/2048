package com.hdgagent.prisma2048.audio

import com.hdgagent.prisma2048.model.PowerUpType
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class PrismaWaveSynthTest {

    private fun peakAmplitude(samples: ShortArray): Int {
        var peak = 0
        for (s in samples) {
            val a = abs(s.toInt())
            if (a > peak) peak = a
        }
        return peak
    }

    @Test
    fun slideWaveformHasValidDurationAndNonZeroAudibleEnergy() {
        val pcm = PrismaWaveSynth.synthesizeSlide()
        assertTrue("Slide should be ~40-60ms", pcm.size in 1500..3000)
        val peak = peakAmplitude(pcm)
        assertTrue("Slide waveform should be audible (peak=$peak)", peak > 500)
        assertTrue("Slide waveform should not clip (peak=$peak)", peak < Short.MAX_VALUE)
    }

    @Test
    fun mergeFrequencyScalesWithTileValueAndCombo() {
        val f4 = PrismaWaveSynth.frequencyForMerge(4, comboCount = 1)
        val f16 = PrismaWaveSynth.frequencyForMerge(16, comboCount = 1)
        val f256 = PrismaWaveSynth.frequencyForMerge(256, comboCount = 1)
        val f16Combo4 = PrismaWaveSynth.frequencyForMerge(16, comboCount = 4)

        assertTrue("Higher tile should produce higher pitch ($f4 < $f16 < $f256)", f4 < f16 && f16 < f256)
        assertTrue("Higher combo should raise pitch ($f16 < $f16Combo4)", f16 < f16Combo4)

        val lowMerge = PrismaWaveSynth.synthesizeMerge(tileValue = 4, comboCount = 1, isFever = false)
        val feverMerge = PrismaWaveSynth.synthesizeMerge(tileValue = 256, comboCount = 3, isFever = true)

        assertTrue(lowMerge.isNotEmpty())
        assertTrue("Fever merge should sustain longer than basic merge", feverMerge.size > lowMerge.size)
        assertTrue(peakAmplitude(lowMerge) > 1000)
        assertTrue(peakAmplitude(feverMerge) > 1000)
    }

    @Test
    fun arpeggiosAndPowerUpWaveformsAreAudibleAndClean() {
        val waveforms = listOf(
            "fever" to PrismaWaveSynth.synthesizeFeverStart(),
            "victory" to PrismaWaveSynth.synthesizeVictory2048(),
            "gameOver" to PrismaWaveSynth.synthesizeGameOver(),
            "thaw" to PrismaWaveSynth.synthesizeThaw(),
            "undo" to PrismaWaveSynth.synthesizePowerUp(PowerUpType.UNDO),
            "swap" to PrismaWaveSynth.synthesizePowerUp(PowerUpType.SWAP),
            "zap" to PrismaWaveSynth.synthesizePowerUp(PowerUpType.ZAP_LOW)
        )

        for ((name, pcm) in waveforms) {
            assertTrue("$name waveform must be non-empty", pcm.size > 4000)
            val peak = peakAmplitude(pcm)
            assertTrue("$name peak=$peak should be audible", peak > 1000)
            assertTrue("$name peak=$peak should stay within PCM16 headroom", peak <= Short.MAX_VALUE)
        }
    }

    @Test
    fun blockedBumpWaveformIsShortAudibleAndClipSafe() {
        val pcm = PrismaWaveSynth.synthesizeBlockedBump()
        assertTrue("Blocked bump should be ~45-70ms (size=${pcm.size})", pcm.size in 1800..3200)
        val peak = peakAmplitude(pcm)
        assertTrue("Blocked bump should be audible (peak=$peak)", peak > 1000)
        assertTrue("Blocked bump must not clip (peak=$peak)", peak < Short.MAX_VALUE)
        assertTrue("Blocked bump should start cleanly without pop", abs(pcm.first().toInt()) < 500)
        assertTrue("Blocked bump should end cleanly without pop", abs(pcm.last().toInt()) < 500)
    }

    @Test
    fun companionChirpWaveformIsTwoNoteAudibleAndClipSafe() {
        val pcm = PrismaWaveSynth.synthesizeCompanionChirp()
        assertTrue("Companion chirp should span ~160-360ms (size=${pcm.size})", pcm.size in 7000..16000)
        val peak = peakAmplitude(pcm)
        assertTrue("Companion chirp should be audible (peak=$peak)", peak > 1000)
        assertTrue("Companion chirp must not clip (peak=$peak)", peak < Short.MAX_VALUE)

        val splitIdx = pcm.size / 2
        val firstNotePeak = peakAmplitude(pcm.copyOfRange(0, splitIdx))
        val secondNotePeak = peakAmplitude(pcm.copyOfRange(splitIdx, pcm.size))
        assertTrue("First chime note (E6) should be audible (peak=$firstNotePeak)", firstNotePeak > 1000)
        assertTrue("Second chime note (A6) should be audible (peak=$secondNotePeak)", secondNotePeak > 500)
    }
}
