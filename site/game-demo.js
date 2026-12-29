/**
 * PRISMA 2048 — Authentic Live Interactive Web Demo Engine & Canvas VFX
 * 4x4 2048 physics, Combo multiplier, Fever Mode (2x + prism border),
 * Undo / Swap / Zap-2s power-ups, HiDPI Canvas particles/shockwaves/popups,
 * Web Audio pentatonic synth integration, full touch/mouse/keyboard controls.
 */
(function (global) {
  'use strict';

  const GRID_SIZE = 4;
  const MAX_UNDO = 3;
  const INITIAL_ENERGY = 0;
  const SWAP_COST = 60;
  const ZAP_COST = 85;
  const FEVER_DURATION = 5;
  const BEST_STORAGE_KEY = 'prisma2048_demo_best';

  // Per-theme accent & tile particle palettes for Canvas VFX
  const THEME_VFX_PALETTES = {
    'coral-sun': {
      2: '#F6CFAF', 4: '#F3B483', 8: '#F49956', 16: '#EE7446',
      32: '#E1533A', 64: '#C9383B', 128: '#EAB044', 256: '#E68E28',
      512: '#DE6E20', 1024: '#23948E', 2048: '#F7C948',
      fever: ['#F7C948', '#EE7446', '#D9434E', '#23948E', '#F49956'],
      textShadow: 'rgba(35, 26, 20, 0.36)',
      popupLight: '#FFFDF9',
      popupDark: '#231A14'
    },
    'aurora-glass': {
      2: '#5BD4C4', 4: '#3FC4DE', 8: '#2CE5B3', 16: '#32B3E6',
      32: '#2791D6', 64: '#37C98E', 128: '#F2B84B', 256: '#F08C4B',
      512: '#EA636C', 1024: '#6CEAD8', 2048: '#FFF0A6',
      fever: ['#2CE5B3', '#36C6E8', '#F2B84B', '#EA636C', '#9EF7E8'],
      textShadow: 'rgba(4, 15, 24, 0.65)',
      popupLight: '#F3FDFF',
      popupDark: '#061520'
    },
    'kyoto-sakura': {
      2: '#F4C7D2', 4: '#E89EB1', 8: '#D96B84', 16: '#DE6F48',
      32: '#C9443A', 64: '#5F8D6B', 128: '#D99E32', 256: '#3B4F7A',
      512: '#B5384B', 1024: '#C78A28', 2048: '#E6B94D',
      fever: ['#D96B84', '#E6B94D', '#5F8D6B', '#DE6F48', '#3B4F7A'],
      textShadow: 'rgba(37, 31, 36, 0.36)',
      popupLight: '#FFFDFB',
      popupDark: '#251F24'
    },
    'neon-arcade': {
      2: '#29E3F5', 4: '#6BF07A', 8: '#B4F03C', 16: '#FFD03B',
      32: '#FF8533', 64: '#FF4E6A', 128: '#29E3F5', 256: '#B4F03C',
      512: '#FFD03B', 1024: '#FF4E6A', 2048: '#FFFFFF',
      fever: ['#B4F03C', '#29E3F5', '#FF4E6A', '#FFD03B', '#FFFFFF'],
      textShadow: 'rgba(0, 0, 0, 0.72)',
      popupLight: '#FFFFFF',
      popupDark: '#0D1117'
    },
    'high-contrast': {
      2: '#E69F00', 4: '#56B4E9', 8: '#009E73', 16: '#0072B2',
      32: '#D55E00', 64: '#CC79A7', 128: '#E69F00', 256: '#0072B2',
      512: '#009E73', 1024: '#D55E00', 2048: '#111111',
      fever: ['#E69F00', '#56B4E9', '#009E73', '#0072B2', '#D55E00'],
      textShadow: 'rgba(0, 0, 0, 0.45)',
      popupLight: '#FFFFFF',
      popupDark: '#111111'
    }
  };

  const DEMO_COPY = {
    fr: {
      combo: (n, mult) => `COMBO ×${n} (${mult.toFixed(2).replace(/\.00$/, '')}×)`,
      doubleMerge: 'DOUBLE FUSION !',
      tripleMerge: 'TRIPLE FUSION !',
      megaMerge: 'MÉGA FUSION !',
      feverStart: 'MODE PRISME ×2 !',
      feverActive: (m) => `MODE PRISME ×2 · ${m} coup${m > 1 ? 's' : ''}`,
      feverIdle: 'Jauge Prisme',
      swapPrompt: 'Touchez 2 tuiles à échanger',
      swapSecond: 'Choisissez la 2ᵉ tuile',
      swapDone: 'ÉCHANGE !',
      zapDone: (c) => `${c} TUILES « 2 » DISSIPÉES !`,
      zapEmpty: 'Aucune tuile 2 sur le plateau',
      needEnergy: (c) => `${c} d’énergie requise`,
      winTitle: '2048 ATTEINT !',
      winSub: 'Éclat prismatique débloqué. Continuez vers 4096 !',
      overTitle: 'PARTIE TERMINÉE',
      overSub: (s, max) => `Score ${s.toLocaleString('fr-FR')} · Meilleure tuile ${max}`,
      soundOn: 'Son activé',
      soundOff: 'Son coupé'
    },
    en: {
      combo: (n, mult) => `COMBO ×${n} (${mult.toFixed(2).replace(/\.00$/, '')}×)`,
      doubleMerge: 'DOUBLE MERGE!',
      tripleMerge: 'TRIPLE MERGE!',
      megaMerge: 'MEGA MERGE!',
      feverStart: 'PRISM FEVER ×2!',
      feverActive: (m) => `PRISM FEVER ×2 · ${m} move${m > 1 ? 's' : ''}`,
      feverIdle: 'Prism Fever',
      swapPrompt: 'Tap 2 tiles to swap',
      swapSecond: 'Pick the 2nd tile',
      swapDone: 'SWAPPED!',
      zapDone: (c) => `ZAPPED ${c} TWO${c > 1 ? 'S' : ''}!`,
      zapEmpty: 'No 2-tiles on the board',
      needEnergy: (c) => `Requires ${c} energy`,
      winTitle: '2048 REACHED!',
      winSub: 'Prismatic milestone unlocked. Keep pushing for 4096!',
      overTitle: 'GAME OVER',
      overSub: (s, max) => `Score ${s.toLocaleString('en-US')} · Highest tile ${max}`,
      soundOn: 'Sound on',
      soundOff: 'Sound muted'
    }
  };

  function prefersReducedMotion() {
    return typeof window !== 'undefined' &&
      window.matchMedia &&
      window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  }

  class PrismaGameDemo {
    constructor(options) {
      this.els = options.elements;
      this.synth = options.synth || null;
      this.lang = options.lang || 'fr';
      this.theme = options.theme || 'coral-sun';

      this.nextTileId = 1;
      this.tiles = [];
      this.ghostTiles = [];
      this.score = 0;
      this.displayedScore = 0;
      this.scoreRaf = null;
      this.bestScore = this._loadBest();
      this.combo = 0;
      this.feverCharge = 0;
      this.feverMoves = 0;
      this.prismEnergy = INITIAL_ENERGY;
      this.undoCharges = MAX_UNDO;
      this.history = [];
      this.swapMode = false;
      this.swapFirstId = null;
      this.hasWon2048 = false;
      this.endlessMode = false;
      this.showWinOverlay = false;
      this.isGameOver = false;
      this.boardHasFocus = false;

      // VFX state
      this.particles = [];
      this.rings = [];
      this.popups = [];
      this.vfxRaf = null;
      this.lastFrameTs = 0;
      this.boardWidth = 300;
      this.boardHeight = 300;
      this.statusTimeout = null;
      this.ghostTimeout = null;
      this.lumiMoodTimer = null;
      this.lumiGiggleTimer = null;
      this.bumpTimeout = null;

      this._initBoardGrid();
      this._initCanvas();
      this._bindEvents();
      this.newGame(true);
    }

    _loadBest() {
      try {
        const val = parseInt(localStorage.getItem(BEST_STORAGE_KEY) || '0', 10);
        return Number.isFinite(val) && val > 0 ? val : 0;
      } catch (_) {
        return 0;
      }
    }

    _saveBest(score) {
      if (score > this.bestScore) {
        this.bestScore = score;
        try {
          localStorage.setItem(BEST_STORAGE_KEY, String(score));
        } catch (_) {
          // Ignore storage restrictions
        }
      }
    }

    setLanguage(lang) {
      this.lang = lang === 'en' ? 'en' : 'fr';
      this._renderHUD();
      this._updateSoundButton();
    }

    setTheme(theme) {
      this.theme = THEME_VFX_PALETTES[theme] ? theme : 'coral-sun';
    }

    _copy() {
      return DEMO_COPY[this.lang] || DEMO_COPY.fr;
    }

    _palette() {
      return THEME_VFX_PALETTES[this.theme] || THEME_VFX_PALETTES['coral-sun'];
    }

    _initBoardGrid() {
      const bg = this.els.gridBg;
      if (!bg) return;
      bg.innerHTML = '';
      for (let i = 0; i < GRID_SIZE * GRID_SIZE; i++) {
        const cell = document.createElement('div');
        cell.className = 'demo-cell';
        bg.appendChild(cell);
      }
    }

    _initCanvas() {
      const canvas = this.els.vfxCanvas;
      const board = this.els.board;
      if (!canvas || !board) return;

      const resize = () => {
        const rect = board.getBoundingClientRect();
        if (rect.width <= 0 || rect.height <= 0) return;
        const dpr = Math.min(2, window.devicePixelRatio || 1);
        this.boardWidth = rect.width;
        this.boardHeight = rect.height;
        canvas.width = Math.round(rect.width * dpr);
        canvas.height = Math.round(rect.height * dpr);
        const ctx = canvas.getContext('2d');
        ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
      };

      resize();
      if (typeof ResizeObserver !== 'undefined') {
        this._ro = new ResizeObserver(resize);
        this._ro.observe(board);
      } else {
        window.addEventListener('resize', resize);
      }
    }

    _bindEvents() {
      const board = this.els.board;
      if (!board) return;

      // Focus tracking for polite keyboard capture
      board.addEventListener('focus', () => { this.boardHasFocus = true; });
      board.addEventListener('blur', () => { this.boardHasFocus = false; });

      // Keyboard controls (Arrows + WASD + U/Z undo)
      window.addEventListener('keydown', (e) => {
        const tag = e.target && e.target.tagName;
        if (tag === 'INPUT' || tag === 'TEXTAREA' || tag === 'SELECT' || (e.target && e.target.isContentEditable)) {
          return;
        }
        const key = e.key;
        let dir = null;
        if (key === 'ArrowUp' || key === 'w' || key === 'W') dir = 'up';
        else if (key === 'ArrowDown' || key === 's' || key === 'S') dir = 'down';
        else if (key === 'ArrowLeft' || key === 'a' || key === 'A') dir = 'left';
        else if (key === 'ArrowRight' || key === 'd' || key === 'D') dir = 'right';

        const rect = board.getBoundingClientRect();
        const boardVisible = rect.bottom > 80 && rect.top < (window.innerHeight || 800) - 40;
        const isArrow = key.startsWith('Arrow');
        if (dir) {
          // Only intercept Arrow/WASD keys when the board is visible in viewport or focused
          if (isArrow && !boardVisible && !this.boardHasFocus) return;
          if (!isArrow && !boardVisible && !this.boardHasFocus) return;
          if (e.metaKey || e.ctrlKey || e.altKey) return;
          e.preventDefault();
          this.move(dir);
          return;
        }

        if ((key === 'u' || key === 'U' || key === 'z' || key === 'Z') && !e.metaKey && !e.ctrlKey && (this.boardHasFocus || boardVisible)) {
          this.useUndo();
        }
      });

      // Unified Pointer / Touch Swipe & Tile Tap
      let startX = 0;
      let startY = 0;
      let pointerDown = false;
      let activePointerId = null;

      board.addEventListener('pointerdown', (e) => {
        if (e.button !== undefined && e.button !== 0) return;
        pointerDown = true;
        activePointerId = e.pointerId;
        startX = e.clientX;
        startY = e.clientY;
        this.boardHasFocus = true;
      });

      board.addEventListener('pointerup', (e) => {
        if (!pointerDown || e.pointerId !== activePointerId) return;
        pointerDown = false;
        const dx = e.clientX - startX;
        const dy = e.clientY - startY;
        const absX = Math.abs(dx);
        const absY = Math.abs(dy);
        const threshold = 24;

        if (Math.max(absX, absY) >= threshold) {
          if (absX > absY) {
            this.move(dx > 0 ? 'right' : 'left');
          } else {
            this.move(dy > 0 ? 'down' : 'up');
          }
        } else if (this.swapMode) {
          const tileEl = e.target && e.target.closest ? e.target.closest('.demo-tile') : null;
          if (tileEl && tileEl.dataset.tileId) {
            this._handleSwapTileTap(Number(tileEl.dataset.tileId));
          }
        }
      });

      board.addEventListener('pointercancel', () => {
        pointerDown = false;
      });

      // Control buttons
      if (this.els.btnNew) {
        this.els.btnNew.addEventListener('click', () => {
          if (this.synth) this.synth.playThemeSwitch();
          this.newGame(false);
        });
      }
      if (this.els.btnSound) {
        this.els.btnSound.addEventListener('click', () => {
          if (this.synth) this.synth.toggle();
          this._updateSoundButton();
        });
      }
      if (this.els.btnUndo) {
        this.els.btnUndo.addEventListener('click', () => this.useUndo());
      }
      if (this.els.btnSwap) {
        this.els.btnSwap.addEventListener('click', () => this.toggleSwapMode());
      }
      if (this.els.btnZap) {
        this.els.btnZap.addEventListener('click', () => this.useZapLow());
      }
      if (this.els.btnContinue) {
        this.els.btnContinue.addEventListener('click', () => {
          this.endlessMode = true;
          this.showWinOverlay = false;
          this._renderOverlays();
        });
      }
      if (this.els.btnWinReset) {
        this.els.btnWinReset.addEventListener('click', () => this.newGame(false));
      }
      if (this.els.btnOverReset) {
        this.els.btnOverReset.addEventListener('click', () => this.newGame(false));
      }
      if (this.els.btnOverUndo) {
        this.els.btnOverUndo.addEventListener('click', () => this.useUndo());
      }
      if (this.els.lumiBtn) {
        this.els.lumiBtn.addEventListener('click', () => this.tapCompanion());
      }

      this._updateSoundButton();
    }

    tapCompanion() {
      if (this.synth) this.synth.playCompanionChirp();
      const el = this.els.lumiBtn;
      if (el) {
        el.classList.remove('is-giggling');
        void el.offsetWidth;
        el.classList.add('is-giggling');
        clearTimeout(this.lumiGiggleTimer);
        this.lumiGiggleTimer = setTimeout(() => {
          el.classList.remove('is-giggling');
        }, 650);
      }
      const tapMood = this.hasWon2048 ? 'crown' : (this.feverMoves > 0 ? 'starry' : 'happy');
      this._setLumiReaction(tapMood, 760);
    }

    _computeBaseLumiMood() {
      if (this.hasWon2048) return 'crown';
      if (this.feverMoves > 0) return 'starry';
      if (this.isGameOver || this._emptyCells().length <= 2) return 'worried';
      return 'idle';
    }

    _syncLumiMood() {
      if (!this.els.lumiBtn) return;
      clearTimeout(this.lumiMoodTimer);
      this.lumiMoodTimer = null;
      this.els.lumiBtn.dataset.mood = this._computeBaseLumiMood();
    }

    _setLumiReaction(mood, durationMs) {
      if (!this.els.lumiBtn) return;
      this.els.lumiBtn.dataset.mood = mood;
      clearTimeout(this.lumiMoodTimer);
      if (durationMs > 0) {
        this.lumiMoodTimer = setTimeout(() => {
          this.lumiMoodTimer = null;
          if (this.els.lumiBtn) {
            this.els.lumiBtn.dataset.mood = this._computeBaseLumiMood();
          }
        }, durationMs);
      }
    }

    _updateSoundButton() {
      const btn = this.els.btnSound;
      if (!btn) return;
      const on = this.synth ? this.synth.isEnabled() : false;
      btn.setAttribute('aria-pressed', String(on));
      btn.setAttribute('aria-label', on ? this._copy().soundOn : this._copy().soundOff);
      btn.dataset.sound = on ? 'on' : 'off';
    }

    newGame(isInitial) {
      this.tiles = [];
      this.ghostTiles = [];
      this.score = 0;
      this.displayedScore = 0;
      this.combo = 0;
      this.feverCharge = 0;
      this.feverMoves = 0;
      this.prismEnergy = INITIAL_ENERGY;
      this.undoCharges = MAX_UNDO;
      this.history = [];
      this.swapMode = false;
      this.swapFirstId = null;
      this.hasWon2048 = false;
      this.endlessMode = false;
      this.showWinOverlay = false;
      this.isGameOver = false;
      this._clearTransientStatus();

      if (isInitial) {
        // Place 2 aligned '2' tiles + one '4' tile so the visitor's very first swipe triggers a satisfying merge!
        this._spawnAt(1, 1, 2);
        this._spawnAt(1, 2, 2);
        this._spawnAt(2, 2, 4);
      } else {
        this._spawnRandom();
        this._spawnRandom();
      }

      this._renderTiles(false);
      this._renderHUD();
      this._renderOverlays();
      this._syncLumiMood();
    }

    _spawnAt(row, col, value) {
      const tile = {
        id: this.nextTileId++,
        value,
        row,
        col,
        prevRow: row,
        prevCol: col,
        isNew: true,
        merged: false
      };
      this.tiles.push(tile);
      return tile;
    }

    _emptyCells() {
      const occupied = new Set(this.tiles.map((t) => `${t.row},${t.col}`));
      const cells = [];
      for (let r = 0; r < GRID_SIZE; r++) {
        for (let c = 0; c < GRID_SIZE; c++) {
          if (!occupied.has(`${r},${c}`)) cells.push([r, c]);
        }
      }
      return cells;
    }

    _spawnRandom() {
      const empties = this._emptyCells();
      if (empties.length === 0) return null;
      const [r, c] = empties[Math.floor(Math.random() * empties.length)];
      const value = Math.random() < 0.9 ? 2 : 4;
      return this._spawnAt(r, c, value);
    }

    _cloneSnapshot() {
      return {
        tiles: this.tiles.map((t) => ({
          id: t.id, value: t.value, row: t.row, col: t.col,
          prevRow: t.row, prevCol: t.col, isNew: false, merged: false
        })),
        score: this.score,
        combo: this.combo,
        feverCharge: this.feverCharge,
        feverMoves: this.feverMoves,
        prismEnergy: this.prismEnergy,
        hasWon2048: this.hasWon2048,
        endlessMode: this.endlessMode
      };
    }

    _cellCenterPx(row, col) {
      const pad = 10;
      const gap = 8;
      const cellW = (this.boardWidth - pad * 2 - gap * (GRID_SIZE - 1)) / GRID_SIZE;
      const cellH = (this.boardHeight - pad * 2 - gap * (GRID_SIZE - 1)) / GRID_SIZE;
      return {
        x: pad + col * (cellW + gap) + cellW / 2,
        y: pad + row * (cellH + gap) + cellH / 2,
        cellW
      };
    }

    move(direction) {
      if (this.isGameOver || this.showWinOverlay) return false;
      if (this.swapMode) {
        this.swapMode = false;
        this.swapFirstId = null;
        this._clearTransientStatus();
      }

      const snapshot = this._cloneSnapshot();

      // Build grid lookup
      const grid = Array.from({ length: GRID_SIZE }, () => new Array(GRID_SIZE).fill(null));
      for (const t of this.tiles) {
        grid[t.row][t.col] = t;
      }

      const nextTiles = [];
      const ghosts = [];
      const merges = [];
      let moved = false;

      const processLine = (coords) => {
        const line = [];
        for (const [r, c] of coords) {
          if (grid[r][c]) line.push(grid[r][c]);
        }

        let targetIdx = 0;
        let i = 0;
        while (i < line.length) {
          const [tr, tc] = coords[targetIdx];
          const curr = line[i];

          if (i + 1 < line.length && line[i + 1].value === curr.value) {
            const partner = line[i + 1];
            const newVal = curr.value * 2;
            moved = true;

            // Keep both gliding source tiles briefly as ghosts for silky merge motion
            ghosts.push(
              { id: curr.id, value: curr.value, prevRow: curr.row, prevCol: curr.col, row: tr, col: tc },
              { id: partner.id, value: partner.value, prevRow: partner.row, prevCol: partner.col, row: tr, col: tc }
            );

            const mergedTile = {
              id: this.nextTileId++,
              value: newVal,
              row: tr,
              col: tc,
              prevRow: tr,
              prevCol: tc,
              isNew: false,
              merged: true
            };
            nextTiles.push(mergedTile);
            merges.push({ value: newVal, row: tr, col: tc });
            i += 2;
          } else {
            if (curr.row !== tr || curr.col !== tc) moved = true;
            nextTiles.push({
              id: curr.id,
              value: curr.value,
              row: tr,
              col: tc,
              prevRow: curr.row,
              prevCol: curr.col,
              isNew: false,
              merged: false
            });
            i += 1;
          }
          targetIdx++;
        }
      };

      for (let idx = 0; idx < GRID_SIZE; idx++) {
        const coords = [];
        for (let step = 0; step < GRID_SIZE; step++) {
          if (direction === 'left') coords.push([idx, step]);
          else if (direction === 'right') coords.push([idx, GRID_SIZE - 1 - step]);
          else if (direction === 'up') coords.push([step, idx]);
          else if (direction === 'down') coords.push([GRID_SIZE - 1 - step, idx]);
        }
        processLine(coords);
      }

      if (!moved) {
        // Playful tactile wall-bump recoil + warm ceramic blop
        if (this.synth) this.synth.playBlockedBump();
        this._nudgeBoard(direction);
        if (!this.hasWon2048 && this.feverMoves === 0) {
          this._setLumiReaction('worried', 360);
        }
        return false;
      }

      // Push snapshot to Undo stack
      this.history.push(snapshot);
      if (this.history.length > MAX_UNDO) this.history.shift();

      this.tiles = nextTiles;
      this.ghostTiles = ghosts;

      // Score, Combo, Fever & Prism Energy calculations
      const wasInFever = this.feverMoves > 0;
      let triggeredFeverNow = false;
      let reached2048Now = false;
      let highestMergeVal = 0;

      if (merges.length > 0) {
        this.combo += 1;
        const comboMult = Math.min(3.0, 1 + 0.25 * (this.combo - 1));
        const feverMult = wasInFever ? 2 : 1;

        let highestMerge = 0;
        let energyGain = 0;
        let chargeGain = 0;

        for (const m of merges) {
          const pts = Math.round(m.value * comboMult * feverMult);
          m.points = pts;
          this.score += pts;
          if (m.value > highestMerge) highestMerge = m.value;
          const tierEnergy = m.value >= 512 ? 18
            : m.value >= 256 ? 14
            : m.value >= 128 ? 10
            : m.value >= 64 ? 7
            : m.value >= 32 ? 5
            : m.value >= 16 ? 3
            : m.value >= 8 ? 2 : 1;
          energyGain += tierEnergy;
          chargeGain += 0.035 + 0.014 * Math.log2(m.value);
          if (m.value >= 2048 && !this.hasWon2048) {
            this.hasWon2048 = true;
            reached2048Now = true;
          }
        }
        highestMergeVal = highestMerge;
        if (merges.length > 1) chargeGain += 0.03 * (merges.length - 1);
        chargeGain += 0.012 * Math.min(this.combo, 5);
        if (this.combo >= 3) energyGain += Math.min(4, this.combo - 2);

        this.prismEnergy = Math.min(100, this.prismEnergy + energyGain);

        if (wasInFever) {
          this.feverMoves = Math.max(0, this.feverMoves - 1);
          if (this.feverMoves === 0) this.feverCharge = 0;
        } else {
          this.feverCharge = Math.min(1, this.feverCharge + chargeGain);
          if (this.feverCharge >= 1) {
            this.feverMoves = FEVER_DURATION;
            triggeredFeverNow = true;
          }
        }

        this._saveBest(this.score);

        // Audio
        if (this.synth) {
          this.synth.playMerge(highestMerge, this.combo, wasInFever || triggeredFeverNow);
          if (triggeredFeverNow) this.synth.playFeverStart();
          if (reached2048Now) this.synth.playWin();
        }

        // VFX particles, shockwaves & floating score popups
        this._triggerMergeVfx(merges, triggeredFeverNow, reached2048Now, wasInFever || triggeredFeverNow);
      } else {
        this.combo = 0;
        if (wasInFever) {
          this.feverMoves = Math.max(0, this.feverMoves - 1);
          if (this.feverMoves === 0) this.feverCharge = 0;
        }
        if (this.synth) this.synth.playSlide();
      }

      // Spawn new tile
      this._spawnRandom();

      // Check win / game over
      if (reached2048Now && !this.endlessMode) {
        this.showWinOverlay = true;
      }
      if (!this._canMove()) {
        this.isGameOver = true;
        if (this.synth) this.synth.playGameOver();
      }

      this._renderTiles(true);
      this._renderHUD();
      this._renderOverlays();

      // Update Lumi Prism Companion reaction
      if (this.hasWon2048) {
        this._setLumiReaction('crown', 0);
      } else if (this.isGameOver) {
        this._setLumiReaction('worried', 0);
      } else if (triggeredFeverNow || this.feverMoves > 0 || highestMergeVal >= 128 || this.combo >= 3) {
        this._setLumiReaction('starry', this.feverMoves > 0 ? 0 : 900);
      } else if (merges.length > 0) {
        this._setLumiReaction('happy', 680);
      } else {
        this._syncLumiMood();
      }

      return true;
    }

    _canMove() {
      if (this.tiles.length < GRID_SIZE * GRID_SIZE) return true;
      const grid = Array.from({ length: GRID_SIZE }, () => new Array(GRID_SIZE).fill(0));
      for (const t of this.tiles) grid[t.row][t.col] = t.value;
      for (let r = 0; r < GRID_SIZE; r++) {
        for (let c = 0; c < GRID_SIZE; c++) {
          const v = grid[r][c];
          if (c + 1 < GRID_SIZE && grid[r][c + 1] === v) return true;
          if (r + 1 < GRID_SIZE && grid[r + 1][c] === v) return true;
        }
      }
      return false;
    }

    useUndo() {
      if (this.history.length === 0 || this.undoCharges <= 0) return false;
      const prev = this.history.pop();
      this.undoCharges -= 1;
      this.tiles = prev.tiles;
      this.ghostTiles = [];
      this.score = prev.score;
      this.displayedScore = prev.score;
      this.combo = prev.combo;
      this.feverCharge = prev.feverCharge;
      this.feverMoves = prev.feverMoves;
      this.prismEnergy = prev.prismEnergy;
      this.hasWon2048 = prev.hasWon2048;
      this.endlessMode = prev.endlessMode;
      this.isGameOver = false;
      this.showWinOverlay = false;
      this.swapMode = false;
      this.swapFirstId = null;

      if (this.synth) this.synth.playPowerUp('undo');
      this._clearTransientStatus();
      this._renderTiles(false);
      this._renderHUD();
      this._renderOverlays();
      this._syncLumiMood();
      return true;
    }

    toggleSwapMode() {
      if (this.isGameOver || this.showWinOverlay) return;
      if (this.swapMode) {
        this.swapMode = false;
        this.swapFirstId = null;
        this._clearTransientStatus();
        this._renderTiles(false);
        this._renderHUD();
        return;
      }
      if (this.prismEnergy < SWAP_COST || this.tiles.length < 2) {
        this._showTransientStatus(this._copy().needEnergy(SWAP_COST));
        return;
      }
      this.swapMode = true;
      this.swapFirstId = null;
      this._showTransientStatus(this._copy().swapPrompt, true);
      this._renderHUD();
    }

    _handleSwapTileTap(tileId) {
      const tile = this.tiles.find((t) => t.id === tileId);
      if (!tile) return;

      if (this.swapFirstId === null) {
        this.swapFirstId = tileId;
        this._showTransientStatus(this._copy().swapSecond, true);
        this._renderTiles(false);
        return;
      }
      if (this.swapFirstId === tileId) {
        this.swapFirstId = null;
        this._showTransientStatus(this._copy().swapPrompt, true);
        this._renderTiles(false);
        return;
      }

      const first = this.tiles.find((t) => t.id === this.swapFirstId);
      if (!first) {
        this.swapFirstId = null;
        return;
      }

      // Save undo snapshot before power-up
      this.history.push(this._cloneSnapshot());
      if (this.history.length > MAX_UNDO) this.history.shift();

      const r1 = first.row;
      const c1 = first.col;
      const r2 = tile.row;
      const c2 = tile.col;

      first.prevRow = r1; first.prevCol = c1; first.row = r2; first.col = c2; first.isNew = false; first.merged = false;
      tile.prevRow = r2; tile.prevCol = c2; tile.row = r1; tile.col = c1; tile.isNew = false; tile.merged = false;

      this.prismEnergy = Math.max(0, this.prismEnergy - SWAP_COST);
      this.swapMode = false;
      this.swapFirstId = null;
      this.ghostTiles = [];

      if (this.synth) this.synth.playPowerUp('swap');

      const pal = this._palette();
      const p1 = this._cellCenterPx(r1, c1);
      const p2 = this._cellCenterPx(r2, c2);
      this._spawnParticles(p1.x, p1.y, pal.fever[0], 14);
      this._spawnParticles(p2.x, p2.y, pal.fever[1], 14);
      this._spawnPopup((p1.x + p2.x) / 2, (p1.y + p2.y) / 2, this._copy().swapDone, pal.fever[0], 15);
      this._startVfxLoop();

      this._clearTransientStatus();
      this._renderTiles(true);
      this._renderHUD();
      if (!this.hasWon2048) this._setLumiReaction('happy', 680);
    }

    useZapLow() {
      if (this.isGameOver || this.showWinOverlay) return false;
      if (this.prismEnergy < ZAP_COST) {
        this._showTransientStatus(this._copy().needEnergy(ZAP_COST));
        return false;
      }
      const twos = this.tiles.filter((t) => t.value === 2);
      if (twos.length === 0) {
        this._showTransientStatus(this._copy().zapEmpty);
        return false;
      }

      // Ensure board won't become completely empty
      const remaining = this.tiles.filter((t) => t.value !== 2);
      this.history.push(this._cloneSnapshot());
      if (this.history.length > MAX_UNDO) this.history.shift();

      const pal = this._palette();
      for (const t of twos) {
        const pt = this._cellCenterPx(t.row, t.col);
        this._spawnParticles(pt.x, pt.y, pal[2] || pal.fever[0], 16);
        this._spawnRing(pt.x, pt.y, pal.fever[1], pt.cellW * 0.85, false);
      }
      this._spawnPopup(this.boardWidth / 2, this.boardHeight * 0.44, this._copy().zapDone(twos.length), pal.fever[1], 14);
      this._startVfxLoop();
      this._shakeBoard(5);

      this.tiles = remaining.map((t) => ({
        ...t, prevRow: t.row, prevCol: t.col, isNew: false, merged: false
      }));
      if (this.tiles.length === 0) this._spawnRandom();

      this.prismEnergy = Math.max(0, this.prismEnergy - ZAP_COST);
      this.swapMode = false;
      this.swapFirstId = null;
      this.ghostTiles = [];

      if (this.synth) this.synth.playPowerUp('zap');
      this._clearTransientStatus();
      this._renderTiles(false);
      this._renderHUD();
      if (!this.hasWon2048) this._setLumiReaction('starry', 760);
      return true;
    }

    _showTransientStatus(message, sticky) {
      const el = this.els.boardStatus;
      if (!el) return;
      el.textContent = message;
      el.classList.add('is-visible');
      clearTimeout(this.statusTimeout);
      if (!sticky) {
        this.statusTimeout = setTimeout(() => {
          el.classList.remove('is-visible');
        }, 1900);
      }
    }

    _clearTransientStatus() {
      clearTimeout(this.statusTimeout);
      if (this.els.boardStatus) {
        this.els.boardStatus.classList.remove('is-visible');
      }
    }

    _triggerMergeVfx(merges, triggeredFever, reached2048, isFever) {
      const pal = this._palette();
      let maxVal = 0;

      for (const m of merges) {
        if (m.value > maxVal) maxVal = m.value;
        const pt = this._cellCenterPx(m.row, m.col);
        const color = pal[Math.min(2048, m.value)] || pal[2048];
        const count = Math.min(34, 10 + Math.floor(Math.log2(m.value) * 2.5));
        this._spawnParticles(pt.x, pt.y, color, count, isFever ? pal.fever : null);

        if (m.value >= 16) {
          this._spawnRing(pt.x, pt.y, color, pt.cellW * (m.value >= 128 ? 1.35 : 0.95), m.value >= 512 || isFever);
        }
        if (m.value >= 128) {
          setTimeout(() => {
            this._spawnRing(pt.x, pt.y, pal.fever[0], pt.cellW * 1.55, isFever);
            this._startVfxLoop();
          }, 70);
        }

        this._spawnPopup(pt.x, pt.y - 6, `+${m.points}`, color, m.value >= 128 ? 17 : 15);
      }

      if (merges.length >= 2) {
        const label = merges.length === 2
          ? this._copy().doubleMerge
          : merges.length === 3 ? this._copy().tripleMerge : this._copy().megaMerge;
        this._spawnPopup(this.boardWidth / 2, this.boardHeight * 0.28, label, pal.fever[0], 15);
      }

      if (triggeredFever) {
        this._spawnPopup(this.boardWidth / 2, this.boardHeight * 0.45, this._copy().feverStart, pal.fever[1], 18);
        this._spawnRing(this.boardWidth / 2, this.boardHeight / 2, pal.fever[0], this.boardWidth * 0.6, true);
        this._shakeBoard(6);
      } else if (maxVal >= 64) {
        this._shakeBoard(maxVal >= 256 ? 6 : 3.5);
      }

      if (reached2048) {
        for (let i = 0; i < 65; i++) {
          const c = pal.fever[i % pal.fever.length];
          this.particles.push({
            x: Math.random() * this.boardWidth,
            y: -10 - Math.random() * 40,
            vx: (Math.random() - 0.5) * 140,
            vy: 80 + Math.random() * 170,
            size: 5 + Math.random() * 5,
            rot: Math.random() * Math.PI * 2,
            vrot: (Math.random() - 0.5) * 9,
            color: c,
            alpha: 1,
            life: 1.5 + Math.random() * 0.9,
            maxLife: 2.2,
            gravity: 160,
            diamond: true
          });
        }
        this._shakeBoard(7);
      }

      this._startVfxLoop();
    }

    _spawnParticles(x, y, baseColor, count, rainbowPalette) {
      if (prefersReducedMotion()) return;
      for (let i = 0; i < count; i++) {
        const angle = (Math.PI * 2 * i) / count + (Math.random() - 0.5) * 0.45;
        const speed = 55 + Math.random() * 155;
        const color = rainbowPalette && i % 3 === 0
          ? rainbowPalette[i % rainbowPalette.length]
          : baseColor;
        const life = 0.36 + Math.random() * 0.34;
        this.particles.push({
          x, y,
          vx: Math.cos(angle) * speed,
          vy: Math.sin(angle) * speed - 18,
          size: 3.2 + Math.random() * 4.4,
          rot: Math.random() * Math.PI,
          vrot: (Math.random() - 0.5) * 10,
          color,
          alpha: 1,
          life,
          maxLife: life,
          gravity: 240,
          diamond: i % 2 === 0
        });
      }
    }

    _spawnRing(x, y, color, maxRadius, rainbow) {
      if (prefersReducedMotion()) return;
      this.rings.push({
        x, y,
        radius: 10,
        maxRadius,
        color,
        rainbow: Boolean(rainbow),
        life: 0.42,
        maxLife: 0.42
      });
    }

    _spawnPopup(x, y, text, accentColor, fontSize) {
      this.popups.push({
        x: Math.max(48, Math.min(this.boardWidth - 48, x)),
        y: Math.max(26, Math.min(this.boardHeight - 20, y)),
        text,
        color: accentColor,
        fontSize: fontSize || 15,
        life: 0.85,
        maxLife: 0.85
      });
    }

    _startVfxLoop() {
      if (this.vfxRaf) return;
      this.lastFrameTs = performance.now();
      const tick = (now) => {
        const dt = Math.min(0.05, (now - this.lastFrameTs) / 1000);
        this.lastFrameTs = now;
        this._stepAndDrawVfx(dt);
        if (this.particles.length > 0 || this.rings.length > 0 || this.popups.length > 0) {
          this.vfxRaf = requestAnimationFrame(tick);
        } else {
          this.vfxRaf = null;
        }
      };
      this.vfxRaf = requestAnimationFrame(tick);
    }

    _stepAndDrawVfx(dt) {
      const canvas = this.els.vfxCanvas;
      if (!canvas) return;
      const ctx = canvas.getContext('2d');
      ctx.clearRect(0, 0, this.boardWidth, this.boardHeight);

      // Update & draw shockwave rings
      for (let i = this.rings.length - 1; i >= 0; i--) {
        const ring = this.rings[i];
        ring.life -= dt;
        if (ring.life <= 0) {
          this.rings.splice(i, 1);
          continue;
        }
        const t = 1 - ring.life / ring.maxLife;
        const ease = 1 - Math.pow(1 - t, 3);
        const r = ring.radius + (ring.maxRadius - ring.radius) * ease;
        ctx.save();
        ctx.globalAlpha = (1 - t) * 0.72;
        ctx.lineWidth = Math.max(1.2, 4 * (1 - t));
        if (ring.rainbow) {
          const grad = ctx.createLinearGradient(ring.x - r, ring.y - r, ring.x + r, ring.y + r);
          const cols = this._palette().fever;
          cols.forEach((c, idx) => grad.addColorStop(idx / (cols.length - 1), c));
          ctx.strokeStyle = grad;
        } else {
          ctx.strokeStyle = ring.color;
        }
        ctx.beginPath();
        ctx.arc(ring.x, ring.y, r, 0, Math.PI * 2);
        ctx.stroke();
        ctx.restore();
      }

      // Update & draw particles
      for (let i = this.particles.length - 1; i >= 0; i--) {
        const p = this.particles[i];
        p.life -= dt;
        if (p.life <= 0) {
          this.particles.splice(i, 1);
          continue;
        }
        p.vy += p.gravity * dt;
        p.vx *= 0.96;
        p.x += p.vx * dt;
        p.y += p.vy * dt;
        p.rot += p.vrot * dt;
        const alpha = Math.max(0, p.life / p.maxLife);

        ctx.save();
        ctx.globalAlpha = alpha;
        ctx.translate(p.x, p.y);
        ctx.rotate(p.rot);
        ctx.fillStyle = p.color;
        if (p.diamond) {
          const s = p.size * (0.45 + 0.55 * alpha);
          ctx.beginPath();
          ctx.moveTo(0, -s);
          ctx.lineTo(s * 0.72, 0);
          ctx.lineTo(0, s);
          ctx.lineTo(-s * 0.72, 0);
          ctx.closePath();
          ctx.fill();
        } else {
          ctx.beginPath();
          ctx.arc(0, 0, p.size * 0.52 * alpha, 0, Math.PI * 2);
          ctx.fill();
        }
        ctx.restore();
      }

      // Update & draw floating score/combo popups
      const pal = this._palette();
      for (let i = this.popups.length - 1; i >= 0; i--) {
        const pop = this.popups[i];
        pop.life -= dt;
        if (pop.life <= 0) {
          this.popups.splice(i, 1);
          continue;
        }
        const t = 1 - pop.life / pop.maxLife;
        const rise = 34 * (1 - Math.pow(1 - t, 2));
        const alpha = t < 0.72 ? 1 : Math.max(0, (1 - t) / 0.28);
        const scale = t < 0.16 ? 0.78 + (t / 0.16) * 0.3 : 1.08 - Math.min(0.08, (t - 0.16) * 0.3);

        ctx.save();
        ctx.globalAlpha = alpha;
        ctx.translate(pop.x, pop.y - rise);
        ctx.scale(scale, scale);
        ctx.font = `800 ${pop.fontSize}px "Space Grotesk", "Plus Jakarta Sans", system-ui, sans-serif`;
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        ctx.lineWidth = 4;
        ctx.strokeStyle = pal.textShadow;
        ctx.lineJoin = 'round';
        ctx.strokeText(pop.text, 0, 0);
        ctx.fillStyle = '#FFFFFF';
        ctx.fillText(pop.text, 0, 0);
        ctx.restore();
      }
    }

    _shakeBoard(intensity) {
      if (prefersReducedMotion() || !this.els.boardShell) return;
      const el = this.els.boardShell;
      const mag = Math.min(7, intensity);
      el.animate([
        { transform: 'translate3d(0, 0, 0)' },
        { transform: `translate3d(${-mag}px, ${mag * 0.6}px, 0)` },
        { transform: `translate3d(${mag * 0.8}px, ${-mag * 0.5}px, 0)` },
        { transform: `translate3d(${-mag * 0.45}px, ${mag * 0.25}px, 0)` },
        { transform: 'translate3d(0, 0, 0)' }
      ], { duration: 240, easing: 'cubic-bezier(0.22, 1, 0.36, 1)' });
    }

    _nudgeBoard(direction) {
      if (!this.els.boardShell) return;
      const shell = this.els.boardShell;
      const bumpClass = `is-bump-${direction}`;
      shell.classList.remove('is-bumping', 'is-bump-left', 'is-bump-right', 'is-bump-up', 'is-bump-down');
      if (prefersReducedMotion()) return;
      void shell.offsetWidth;
      shell.dataset.bumpDir = direction;
      shell.classList.add('is-bumping', bumpClass);
      clearTimeout(this.bumpTimeout);
      this.bumpTimeout = setTimeout(() => {
        shell.classList.remove('is-bumping', bumpClass);
        delete shell.dataset.bumpDir;
        this.bumpTimeout = null;
      }, 210);
    }

    _tileValueAttr(val) {
      return val > 2048 ? 'super' : String(val);
    }

    _renderTiles(animateSlide) {
      const layer = this.els.tileLayer;
      if (!layer) return;

      clearTimeout(this.ghostTimeout);
      layer.innerHTML = '';

      const createTileEl = (tile, isGhost) => {
        const el = document.createElement('div');
        el.className = 'demo-tile';
        if (isGhost) el.classList.add('is-ghost');
        if (tile.isNew) el.classList.add('is-new');
        if (tile.merged) el.classList.add('is-merged');
        if (this.swapMode && !isGhost) el.classList.add('is-swappable');
        if (this.swapMode && this.swapFirstId === tile.id) el.classList.add('is-swap-selected');

        el.dataset.tileId = String(tile.id);
        el.dataset.value = this._tileValueAttr(tile.value);

        const inner = document.createElement('div');
        inner.className = 'demo-tile-inner';
        const num = document.createElement('span');
        num.className = 'demo-tile-num';
        num.textContent = String(tile.value);
        inner.appendChild(num);
        el.appendChild(inner);

        const startR = animateSlide ? tile.prevRow : tile.row;
        const startC = animateSlide ? tile.prevCol : tile.col;
        el.style.setProperty('--r', String(startR));
        el.style.setProperty('--c', String(startC));
        return el;
      };

      const slidingEls = [];

      // Render ghosts first (behind merged tile)
      if (animateSlide && this.ghostTiles.length > 0) {
        for (const g of this.ghostTiles) {
          const el = createTileEl(g, true);
          layer.appendChild(el);
          slidingEls.push({ el, row: g.row, col: g.col });
        }
      }

      // Render live tiles
      for (const t of this.tiles) {
        const el = createTileEl(t, false);
        layer.appendChild(el);
        if (animateSlide && (t.prevRow !== t.row || t.prevCol !== t.col)) {
          slidingEls.push({ el, row: t.row, col: t.col });
        }
      }

      // Trigger GPU-composited slide on next frame
      if (slidingEls.length > 0) {
        void layer.offsetWidth;
        requestAnimationFrame(() => {
          for (const item of slidingEls) {
            item.el.style.setProperty('--r', String(item.row));
            item.el.style.setProperty('--c', String(item.col));
          }
        });
      }

      if (animateSlide && this.ghostTiles.length > 0) {
        this.ghostTimeout = setTimeout(() => {
          layer.querySelectorAll('.is-ghost').forEach((node) => node.remove());
          this.ghostTiles = [];
        }, 135);
      }
    }

    _animateScoreCounter() {
      if (this.scoreRaf) cancelAnimationFrame(this.scoreRaf);
      const startVal = this.displayedScore;
      const targetVal = this.score;
      if (startVal === targetVal) {
        if (this.els.scoreVal) this.els.scoreVal.textContent = targetVal.toLocaleString(this.lang === 'fr' ? 'fr-FR' : 'en-US');
        return;
      }
      const startTs = performance.now();
      const duration = 220;
      const step = (now) => {
        const t = Math.min(1, (now - startTs) / duration);
        const eased = 1 - Math.pow(1 - t, 3);
        this.displayedScore = Math.round(startVal + (targetVal - startVal) * eased);
        if (this.els.scoreVal) {
          this.els.scoreVal.textContent = this.displayedScore.toLocaleString(this.lang === 'fr' ? 'fr-FR' : 'en-US');
        }
        if (t < 1) {
          this.scoreRaf = requestAnimationFrame(step);
        } else {
          this.displayedScore = targetVal;
          this.scoreRaf = null;
        }
      };
      this.scoreRaf = requestAnimationFrame(step);
    }

    _renderHUD() {
      const locale = this.lang === 'fr' ? 'fr-FR' : 'en-US';
      this._animateScoreCounter();
      if (this.els.bestVal) {
        this.els.bestVal.textContent = this.bestScore.toLocaleString(locale);
      }

      // Combo pill
      if (this.els.comboBadge) {
        if (this.combo >= 2) {
          const mult = Math.min(3.0, 1 + 0.25 * (this.combo - 1));
          this.els.comboBadge.textContent = this._copy().combo(this.combo, mult);
          this.els.comboBadge.classList.add('is-active');
        } else {
          this.els.comboBadge.textContent = '';
          this.els.comboBadge.classList.remove('is-active');
        }
      }

      // Fever progress bar & board prism border
      const isFever = this.feverMoves > 0;
      const pct = isFever
        ? Math.round((this.feverMoves / FEVER_DURATION) * 100)
        : Math.round(this.feverCharge * 100);

      if (this.els.feverFill) {
        this.els.feverFill.style.width = `${pct}%`;
      }
      if (this.els.feverLabel) {
        this.els.feverLabel.textContent = isFever
          ? this._copy().feverActive(this.feverMoves)
          : `${this._copy().feverIdle} · ${pct}%`;
      }
      if (this.els.feverTrack) {
        this.els.feverTrack.classList.toggle('is-fever', isFever);
      }
      if (this.els.boardShell) {
        this.els.boardShell.classList.toggle('is-fever', isFever);
        this.els.boardShell.classList.toggle('is-swap', this.swapMode);
      }

      // Prism energy meter
      if (this.els.energyVal) {
        this.els.energyVal.textContent = `${this.prismEnergy}`;
      }
      if (this.els.energyBar) {
        this.els.energyBar.style.width = `${this.prismEnergy}%`;
      }

      // Power-up button states
      if (this.els.undoCount) {
        this.els.undoCount.textContent = String(this.undoCharges);
      }
      if (this.els.btnUndo) {
        this.els.btnUndo.disabled = this.history.length === 0 || this.undoCharges <= 0;
      }
      if (this.els.btnSwap) {
        this.els.btnSwap.classList.toggle('is-armed', this.swapMode);
        this.els.btnSwap.disabled = !this.swapMode && (this.prismEnergy < SWAP_COST || this.tiles.length < 2);
      }
      if (this.els.btnZap) {
        const hasTwo = this.tiles.some((t) => t.value === 2);
        this.els.btnZap.disabled = this.prismEnergy < ZAP_COST || !hasTwo;
      }
    }

    _renderOverlays() {
      const c = this._copy();
      if (this.els.winOverlay) {
        this.els.winOverlay.hidden = !this.showWinOverlay;
        if (this.els.winTitle) this.els.winTitle.textContent = c.winTitle;
        if (this.els.winSub) this.els.winSub.textContent = c.winSub;
      }
      if (this.els.overOverlay) {
        this.els.overOverlay.hidden = !this.isGameOver;
        if (this.isGameOver) {
          const maxTile = this.tiles.reduce((acc, t) => Math.max(acc, t.value), 0);
          if (this.els.overTitle) this.els.overTitle.textContent = c.overTitle;
          if (this.els.overSub) this.els.overSub.textContent = c.overSub(this.score, maxTile);
          if (this.els.btnOverUndo) {
            this.els.btnOverUndo.hidden = !(this.history.length > 0 && this.undoCharges > 0);
          }
        }
      }
    }
  }

  const api = { PrismaGameDemo, THEME_VFX_PALETTES };
  if (typeof module !== 'undefined' && module.exports) {
    module.exports = api;
  } else {
    global.PrismaDemo = api;
  }
})(typeof window !== 'undefined' ? window : globalThis);
