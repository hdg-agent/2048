package com.hdgagent.prisma2048.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.hdgagent.prisma2048.model.PowerUpType

class PrismaHaptics(context: Context) {
    @Volatile
    var enabled: Boolean = true

    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    fun onSlide() {
        if (!enabled) return
        vibrateSafely { vib ->
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    vib.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_LOW_TICK) -> {
                    val effect = VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.35f)
                        .compose()
                    vib.vibrate(effect)
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                    vib.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_TICK) -> {
                    val effect = VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.28f)
                        .compose()
                    vib.vibrate(effect)
                }
                else -> vibrateOneShot(vib, durationMs = 8L, amplitude = 50)
            }
        }
    }

    fun onMerge(maxMergedValue: Int, comboCount: Int) {
        if (!enabled) return
        vibrateSafely { vib ->
            when {
                maxMergedValue >= 256 -> {
                    val boost = (0.75f + 0.05f * comboCount.coerceAtMost(5)).coerceAtMost(1.0f)
                    when {
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                            vib.areAllPrimitivesSupported(
                                VibrationEffect.Composition.PRIMITIVE_THUD,
                                VibrationEffect.Composition.PRIMITIVE_CLICK
                            ) -> {
                            val effect = VibrationEffect.startComposition()
                                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, boost)
                                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.7f, 18)
                                .compose()
                            vib.vibrate(effect)
                        }
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                            vib.areAllPrimitivesSupported(
                                VibrationEffect.Composition.PRIMITIVE_QUICK_RISE,
                                VibrationEffect.Composition.PRIMITIVE_CLICK
                            ) -> {
                            val effect = VibrationEffect.startComposition()
                                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE, boost)
                                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.8f, 18)
                                .compose()
                            vib.vibrate(effect)
                        }
                        else -> vibrateOneShot(vib, durationMs = 34L, amplitude = 230)
                    }
                }
                maxMergedValue >= 32 -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                        vib.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_CLICK)
                    ) {
                        val scale = (0.68f + 0.05f * comboCount.coerceAtMost(4)).coerceAtMost(0.95f)
                        val effect = VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, scale)
                            .compose()
                        vib.vibrate(effect)
                    } else {
                        vibrateOneShot(vib, durationMs = 20L, amplitude = 165)
                    }
                }
                else -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                        vib.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_TICK)
                    ) {
                        val effect = VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.58f)
                            .compose()
                        vib.vibrate(effect)
                    } else {
                        vibrateOneShot(vib, durationMs = 14L, amplitude = 110)
                    }
                }
            }
        }
    }

    fun onFeverStart() {
        if (!enabled) return
        vibrateSafely { vib ->
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    vib.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_QUICK_RISE,
                        VibrationEffect.Composition.PRIMITIVE_THUD
                    ) -> {
                    val effect = VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE, 0.85f)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, 1.0f, 32)
                        .compose()
                    vib.vibrate(effect)
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                    vib.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_QUICK_RISE,
                        VibrationEffect.Composition.PRIMITIVE_CLICK
                    ) -> {
                    val effect = VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE, 0.85f)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1.0f, 32)
                        .compose()
                    vib.vibrate(effect)
                }
                else -> vibrateWaveform(vib, longArrayOf(0, 24, 38, 42), intArrayOf(0, 180, 0, 255))
            }
        }
    }

    fun onVictory2048() {
        if (!enabled) return
        vibrateSafely { vib ->
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    vib.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_CLICK,
                        VibrationEffect.Composition.PRIMITIVE_QUICK_RISE,
                        VibrationEffect.Composition.PRIMITIVE_THUD
                    ) -> {
                    val effect = VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.7f)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE, 0.9f, 45)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, 1.0f, 50)
                        .compose()
                    vib.vibrate(effect)
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                    vib.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_CLICK,
                        VibrationEffect.Composition.PRIMITIVE_QUICK_RISE
                    ) -> {
                    val effect = VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.7f)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE, 0.9f, 45)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1.0f, 50)
                        .compose()
                    vib.vibrate(effect)
                }
                else -> vibrateWaveform(
                    vib,
                    longArrayOf(0, 24, 40, 32, 45, 55),
                    intArrayOf(0, 160, 0, 210, 0, 255)
                )
            }
        }
    }

    fun onPowerUp(type: PowerUpType) {
        if (!enabled) return
        vibrateSafely { vib ->
            when (type) {
                PowerUpType.UNDO -> vibrateOneShot(vib, durationMs = 15L, amplitude = 100)
                PowerUpType.SWAP -> vibrateWaveform(vib, longArrayOf(0, 14, 24, 14), intArrayOf(0, 130, 0, 160))
                PowerUpType.ZAP_LOW -> vibrateWaveform(vib, longArrayOf(0, 18, 20, 28), intArrayOf(0, 180, 0, 240))
            }
        }
    }

    fun onGameOver() {
        if (!enabled) return
        vibrateSafely { vib ->
            vibrateWaveform(vib, longArrayOf(0, 28, 50, 36), intArrayOf(0, 120, 0, 80))
        }
    }

    fun onBlockedBump() {
        if (!enabled) return
        vibrateSafely { vib ->
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    vib.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_THUD) -> {
                    val effect = VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, 0.40f)
                        .compose()
                    vib.vibrate(effect)
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    vib.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_LOW_TICK) -> {
                    val effect = VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.48f)
                        .compose()
                    vib.vibrate(effect)
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                    vib.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_TICK) -> {
                    val effect = VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.42f)
                        .compose()
                    vib.vibrate(effect)
                }
                else -> vibrateOneShot(vib, durationMs = 10L, amplitude = 75)
            }
        }
    }

    fun onCompanionTap() {
        if (!enabled) return
        vibrateSafely { vib ->
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                    vib.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_TICK) -> {
                    val effect = VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.45f)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.62f, 45)
                        .compose()
                    vib.vibrate(effect)
                }
                else -> vibrateWaveform(
                    vib,
                    longArrayOf(0, 10, 40, 12),
                    intArrayOf(0, 95, 0, 135)
                )
            }
        }
    }

    private fun vibrateSafely(block: (Vibrator) -> Unit) {
        val vib = vibrator ?: return
        runCatching {
            if (!vib.hasVibrator()) return
            block(vib)
        }
    }

    private fun vibrateOneShot(vib: Vibrator, durationMs: Long, amplitude: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
        } else {
            @Suppress("DEPRECATION")
            vib.vibrate(durationMs)
        }
    }

    private fun vibrateWaveform(vib: Vibrator, timings: LongArray, amplitudes: IntArray) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vib.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        } else {
            @Suppress("DEPRECATION")
            vib.vibrate(timings, -1)
        }
    }
}
