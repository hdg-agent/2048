/**
 * PRISMA 2048 — Web Audio API Pentatonic Harmonic Synthesizer
 * Pure procedural synthesis (zero external audio files): warm ceramic marimba tones,
 * climbing pentatonic chimes by tile value & combo, crystalline Fever shimmers.
 */
(function (global) {
  'use strict';

  // C Major Pentatonic across C5 -> G7 (Hz)
  const PENTATONIC_HZ = [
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
    2093.00, // C7
    2349.32, // D7
    2637.02, // E7
    3135.96  // G7
  ];

  class PrismaAudioSynth {
    constructor() {
      this.ctx = null;
      this.masterGain = null;
      this.enabled = true;
      try {
        const saved = localStorage.getItem('prisma2048_sound');
        if (saved === 'off') this.enabled = false;
      } catch (_) {
        // Ignore storage restrictions
      }
    }

    isEnabled() {
      return this.enabled;
    }

    setEnabled(flag) {
      this.enabled = Boolean(flag);
      try {
        localStorage.setItem('prisma2048_sound', this.enabled ? 'on' : 'off');
      } catch (_) {
        // Ignore storage restrictions
      }
      if (this.enabled) {
        this._ensureContext();
        this.playThemeSwitch();
      }
    }

    toggle() {
      this.setEnabled(!this.enabled);
      return this.enabled;
    }

    _ensureContext() {
      if (!this.enabled) return null;
      const AudioCtx = global.AudioContext || global.webkitAudioContext;
      if (!AudioCtx) return null;
      if (!this.ctx) {
        this.ctx = new AudioCtx();
        const comp = this.ctx.createDynamicsCompressor();
        comp.threshold.value = -16;
        comp.knee.value = 18;
        comp.ratio.value = 4;
        comp.attack.value = 0.003;
        comp.release.value = 0.14;

        this.masterGain = this.ctx.createGain();
        this.masterGain.gain.value = 0.42;
        this.masterGain.connect(comp);
        comp.connect(this.ctx.destination);
      }
      if (this.ctx.state === 'suspended') {
        this.ctx.resume().catch(() => {});
      }
      return this.ctx;
    }

    _playTone(freq, startOffset, duration, peakGain, type, detuneCents) {
      const ctx = this._ensureContext();
      if (!ctx || !this.masterGain) return;
      const t0 = ctx.currentTime + (startOffset || 0);
      const osc = ctx.createOscillator();
      const env = ctx.createGain();
      osc.type = type || 'sine';
      osc.frequency.setValueAtTime(freq, t0);
      if (detuneCents) osc.detune.setValueAtTime(detuneCents, t0);

      env.gain.setValueAtTime(0.0001, t0);
      env.gain.linearRampToValueAtTime(peakGain, t0 + 0.006);
      env.gain.exponentialRampToValueAtTime(0.0001, t0 + duration);

      osc.connect(env);
      env.connect(this.masterGain);
      osc.start(t0);
      osc.stop(t0 + duration + 0.02);
    }

    playSlide() {
      const ctx = this._ensureContext();
      if (!ctx || !this.masterGain) return;
      const t0 = ctx.currentTime;
      const osc = ctx.createOscillator();
      const env = ctx.createGain();
      osc.type = 'sine';
      osc.frequency.setValueAtTime(210, t0);
      osc.frequency.exponentialRampToValueAtTime(125, t0 + 0.048);

      env.gain.setValueAtTime(0.0001, t0);
      env.gain.linearRampToValueAtTime(0.11, t0 + 0.004);
      env.gain.exponentialRampToValueAtTime(0.0001, t0 + 0.052);

      osc.connect(env);
      env.connect(this.masterGain);
      osc.start(t0);
      osc.stop(t0 + 0.06);
    }

    playMerge(value, combo, isFever) {
      if (!this.enabled) return;
      const tier = Math.max(0, Math.round(Math.log2(Math.max(4, value))) - 2);
      const comboBoost = Math.min(4, Math.max(0, (combo || 1) - 1));
      const idx = Math.min(PENTATONIC_HZ.length - 1, tier + Math.floor(comboBoost * 0.7));
      const baseHz = PENTATONIC_HZ[idx];

      // Warm ceramic fundamental
      this._playTone(baseHz, 0, 0.24, 0.34, 'sine', 0);
      // Soft woody 2nd harmonic
      this._playTone(baseHz * 2, 0, 0.12, 0.09, 'triangle', 3);

      // Richer harmonic bloom for >= 64
      if (value >= 64) {
        const fifth = PENTATONIC_HZ[Math.min(PENTATONIC_HZ.length - 1, idx + 2)];
        this._playTone(fifth, 0.028, 0.28, 0.17, 'sine', -4);
      }

      // Crystalline high shimmer during Fever or >= 256
      if (isFever || value >= 256) {
        const shimmer = Math.min(4186, baseHz * 2);
        this._playTone(shimmer, 0.045, 0.26, 0.14, 'sine', 7);
        this._playTone(shimmer * 1.25, 0.08, 0.22, 0.09, 'sine', -5);
      }
    }

    playFeverStart() {
      if (!this.enabled) return;
      const notes = [523.25, 659.25, 783.99, 1046.5, 1318.51];
      notes.forEach((hz, i) => {
        this._playTone(hz, i * 0.052, 0.36, 0.24, 'sine', i % 2 === 0 ? 4 : -4);
        this._playTone(hz * 2, i * 0.052 + 0.01, 0.18, 0.08, 'triangle', 0);
      });
    }

    playPowerUp(type) {
      if (!this.enabled) return;
      if (type === 'undo') {
        this._playTone(659.25, 0, 0.12, 0.2, 'sine', 0);
        this._playTone(523.25, 0.055, 0.16, 0.22, 'sine', 0);
      } else if (type === 'swap') {
        this._playTone(587.33, 0, 0.13, 0.2, 'triangle', 0);
        this._playTone(880.0, 0.06, 0.18, 0.22, 'sine', 0);
      } else if (type === 'zap') {
        [1318.51, 1046.5, 1567.98, 2093.0].forEach((hz, i) => {
          this._playTone(hz, i * 0.036, 0.22, 0.2, 'sine', 5);
        });
      }
    }

    playWin() {
      if (!this.enabled) return;
      const chord = [523.25, 659.25, 783.99, 987.77, 1174.66, 1567.98];
      chord.forEach((hz, i) => {
        this._playTone(hz, i * 0.075, 0.65, 0.22, 'sine', (i - 2) * 3);
      });
    }

    playGameOver() {
      if (!this.enabled) return;
      const notes = [587.33, 523.25, 440.0, 392.0];
      notes.forEach((hz, i) => {
        this._playTone(hz, i * 0.1, 0.34, 0.18, 'sine', 0);
      });
    }

    playThemeSwitch() {
      if (!this.enabled) return;
      this._playTone(783.99, 0, 0.09, 0.14, 'sine', 0);
      this._playTone(1046.5, 0.032, 0.13, 0.11, 'sine', 0);
    }

    playBlockedBump() {
      const ctx = this._ensureContext();
      if (!ctx || !this.masterGain) return;
      const t0 = ctx.currentTime;

      // Warm muffled wooden/ceramic blop: ~145Hz -> 95Hz (~55ms)
      const osc = ctx.createOscillator();
      const env = ctx.createGain();
      osc.type = 'sine';
      osc.frequency.setValueAtTime(145, t0);
      osc.frequency.exponentialRampToValueAtTime(95, t0 + 0.055);

      env.gain.setValueAtTime(0.0001, t0);
      env.gain.linearRampToValueAtTime(0.18, t0 + 0.004);
      env.gain.exponentialRampToValueAtTime(0.0001, t0 + 0.058);

      osc.connect(env);
      env.connect(this.masterGain);
      osc.start(t0);
      osc.stop(t0 + 0.068);

      // Soft ceramic 2nd overtone tap
      const over = ctx.createOscillator();
      const overEnv = ctx.createGain();
      over.type = 'triangle';
      over.frequency.setValueAtTime(290, t0);
      over.frequency.exponentialRampToValueAtTime(190, t0 + 0.042);

      overEnv.gain.setValueAtTime(0.0001, t0);
      overEnv.gain.linearRampToValueAtTime(0.045, t0 + 0.003);
      overEnv.gain.exponentialRampToValueAtTime(0.0001, t0 + 0.045);

      over.connect(overEnv);
      overEnv.connect(this.masterGain);
      over.start(t0);
      over.stop(t0 + 0.052);
    }

    playCompanionChirp() {
      if (!this.enabled) return;
      // Sparkling 2-note crystalline ascending chime: E6 -> A6 with soft bell overtones
      this._playTone(1318.51, 0, 0.16, 0.2, 'sine', 0);
      this._playTone(2637.02, 0.004, 0.11, 0.06, 'triangle', 4);
      this._playTone(1760.0, 0.068, 0.21, 0.22, 'sine', 3);
      this._playTone(3520.0, 0.072, 0.13, 0.055, 'triangle', -3);
    }
  }

  const api = { PrismaAudioSynth };
  if (typeof module !== 'undefined' && module.exports) {
    module.exports = api;
  } else {
    global.PrismaAudio = api;
  }
})(typeof window !== 'undefined' ? window : globalThis);
