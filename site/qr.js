/**
 * PRISMA 2048 — Zero-dependency ISO/IEC 18004 QR Code Generator (Versions 1–20)
 * Supports Byte mode (UTF-8), Error Correction Levels L & M, automatic version selection,
 * optimal 8-mask evaluation, crisp vector SVG output, and Canvas rendering.
 */
(function (global) {
  'use strict';

  // Alignment pattern center coordinates for Versions 1–20 (ISO/IEC 18004 Annex E)
  const ALIGNMENT_CENTERS = [
    [],
    [6, 18],
    [6, 22],
    [6, 26],
    [6, 30],
    [6, 34],
    [6, 22, 38],
    [6, 24, 42],
    [6, 26, 46],
    [6, 28, 50],
    [6, 30, 54],
    [6, 32, 58],
    [6, 34, 62],
    [6, 26, 46, 66],
    [6, 26, 48, 70],
    [6, 26, 50, 74],
    [6, 30, 54, 78],
    [6, 30, 56, 82],
    [6, 30, 58, 86],
    [6, 34, 62, 90]
  ];

  // Reed-Solomon block tables: [ecCodewordsPerBlock, g1Blocks, g1DataCW, g2Blocks, g2DataCW]
  const RS_BLOCKS = {
    L: [
      [7, 1, 19, 0, 0],     // V1
      [10, 1, 34, 0, 0],    // V2
      [15, 1, 55, 0, 0],    // V3
      [20, 1, 80, 0, 0],    // V4
      [26, 1, 108, 0, 0],   // V5
      [18, 2, 68, 0, 0],    // V6
      [20, 2, 78, 0, 0],    // V7
      [24, 2, 97, 0, 0],    // V8
      [30, 2, 116, 0, 0],   // V9
      [18, 2, 68, 2, 69],   // V10
      [20, 4, 81, 0, 0],    // V11
      [24, 2, 92, 2, 93],   // V12
      [26, 4, 107, 0, 0],   // V13
      [30, 3, 115, 1, 116], // V14
      [22, 5, 87, 1, 88],   // V15
      [24, 5, 98, 1, 99],   // V16
      [28, 1, 107, 5, 108], // V17
      [30, 5, 120, 1, 121], // V18
      [28, 3, 113, 4, 114], // V19
      [28, 3, 107, 5, 108]  // V20
    ],
    M: [
      [10, 1, 16, 0, 0],    // V1
      [16, 1, 28, 0, 0],    // V2
      [26, 1, 44, 0, 0],    // V3
      [18, 2, 32, 0, 0],    // V4
      [24, 2, 43, 0, 0],    // V5
      [16, 4, 27, 0, 0],    // V6
      [18, 4, 31, 0, 0],    // V7
      [22, 2, 38, 2, 39],   // V8
      [22, 3, 36, 2, 37],   // V9
      [26, 4, 43, 1, 44],   // V10
      [30, 1, 50, 4, 51],   // V11
      [22, 6, 36, 2, 37],   // V12
      [22, 8, 37, 1, 38],   // V13
      [24, 4, 40, 5, 41],   // V14
      [24, 5, 41, 5, 42],   // V15
      [28, 7, 45, 3, 46],   // V16
      [28, 10, 46, 1, 47],  // V17
      [26, 9, 43, 4, 44],   // V18
      [26, 3, 44, 11, 45],  // V19
      [26, 3, 41, 13, 42]   // V20
    ]
  };

  // Format indicator bits: L = 01, M = 00
  const EC_FORMAT_BITS = { L: 1, M: 0 };

  // GF(256) arithmetic with primitive polynomial 0x11D
  const GF_EXP = new Uint8Array(512);
  const GF_LOG = new Uint8Array(256);
  (function initGaloisField() {
    let x = 1;
    for (let i = 0; i < 255; i++) {
      GF_EXP[i] = x;
      GF_LOG[x] = i;
      x <<= 1;
      if (x & 0x100) x ^= 0x11d;
    }
    for (let i = 255; i < 512; i++) {
      GF_EXP[i] = GF_EXP[i - 255];
    }
  })();

  function gfMul(a, b) {
    if (a === 0 || b === 0) return 0;
    return GF_EXP[GF_LOG[a] + GF_LOG[b]];
  }

  function rsGeneratorPoly(degree) {
    let poly = [1];
    for (let i = 0; i < degree; i++) {
      const next = new Array(poly.length + 1).fill(0);
      const factor = GF_EXP[i];
      for (let j = 0; j < poly.length; j++) {
        next[j] ^= poly[j];
        next[j + 1] ^= gfMul(poly[j], factor);
      }
      poly = next;
    }
    return poly;
  }

  function rsComputeRemainder(data, ecCount) {
    const gen = rsGeneratorPoly(ecCount);
    const res = new Uint8Array(ecCount);
    for (let i = 0; i < data.length; i++) {
      const factor = data[i] ^ res[0];
      for (let j = 0; j < ecCount - 1; j++) {
        res[j] = res[j + 1];
      }
      res[ecCount - 1] = 0;
      if (factor !== 0) {
        for (let j = 0; j < ecCount; j++) {
          res[j] ^= gfMul(gen[j + 1], factor);
        }
      }
    }
    return res;
  }

  function encodeUtf8(str) {
    if (typeof TextEncoder !== 'undefined') {
      return Array.from(new TextEncoder().encode(str));
    }
    const bytes = [];
    for (let i = 0; i < str.length; i++) {
      let c = str.charCodeAt(i);
      if (c < 0x80) {
        bytes.push(c);
      } else if (c < 0x800) {
        bytes.push(0xc0 | (c >> 6), 0x80 | (c & 0x3f));
      } else if (c >= 0xd800 && c <= 0xdbff && i + 1 < str.length) {
        const c2 = str.charCodeAt(++i);
        const cp = 0x10000 + (((c - 0xd800) << 10) | (c2 - 0xdc00));
        bytes.push(
          0xf0 | (cp >> 18),
          0x80 | ((cp >> 12) & 0x3f),
          0x80 | ((cp >> 6) & 0x3f),
          0x80 | (cp & 0x3f)
        );
      } else {
        bytes.push(0xe0 | (c >> 12), 0x80 | ((c >> 6) & 0x3f), 0x80 | (c & 0x3f));
      }
    }
    return bytes;
  }

  function totalDataCodewords(version, ecLevel) {
    const [, g1b, g1d, g2b, g2d] = RS_BLOCKS[ecLevel][version - 1];
    return g1b * g1d + g2b * g2d;
  }

  function pickVersion(byteLength, ecLevel) {
    for (let v = 1; v <= 20; v++) {
      const charCountBits = v <= 9 ? 8 : 16;
      const capacityBits = totalDataCodewords(v, ecLevel) * 8;
      const neededBits = 4 + charCountBits + byteLength * 8;
      if (neededBits <= capacityBits) return v;
    }
    throw new Error('QR payload exceeds Version 20 capacity (' + byteLength + ' bytes).');
  }

  function buildDataCodewords(bytes, version, ecLevel) {
    const capacityCW = totalDataCodewords(version, ecLevel);
    const capacityBits = capacityCW * 8;
    const bits = [];

    function pushBits(val, count) {
      for (let i = count - 1; i >= 0; i--) {
        bits.push((val >>> i) & 1);
      }
    }

    // Byte mode indicator (0100)
    pushBits(0b0100, 4);
    // Character count indicator (8 bits for V1-9, 16 bits for V10-20)
    pushBits(bytes.length, version <= 9 ? 8 : 16);
    // Payload bytes
    for (let i = 0; i < bytes.length; i++) {
      pushBits(bytes[i], 8);
    }
    // Terminator (up to 4 zero bits)
    const termLen = Math.min(4, capacityBits - bits.length);
    for (let i = 0; i < termLen; i++) bits.push(0);
    // Pad to byte boundary
    while (bits.length % 8 !== 0) bits.push(0);

    const codewords = [];
    for (let i = 0; i < bits.length; i += 8) {
      let cw = 0;
      for (let b = 0; b < 8; b++) cw = (cw << 1) | bits[i + b];
      codewords.push(cw);
    }

    // Alternating pad bytes 0xEC, 0x11
    let padToggle = 0;
    while (codewords.length < capacityCW) {
      codewords.push(padToggle === 0 ? 0xec : 0x11);
      padToggle ^= 1;
    }
    return codewords;
  }

  function interleaveBlocks(dataCW, version, ecLevel) {
    const [ecLen, g1Blocks, g1DataLen, g2Blocks, g2DataLen] = RS_BLOCKS[ecLevel][version - 1];
    const dataBlocks = [];
    const ecBlocks = [];
    let offset = 0;

    for (let i = 0; i < g1Blocks; i++) {
      const slice = dataCW.slice(offset, offset + g1DataLen);
      offset += g1DataLen;
      dataBlocks.push(slice);
      ecBlocks.push(rsComputeRemainder(slice, ecLen));
    }
    for (let i = 0; i < g2Blocks; i++) {
      const slice = dataCW.slice(offset, offset + g2DataLen);
      offset += g2DataLen;
      dataBlocks.push(slice);
      ecBlocks.push(rsComputeRemainder(slice, ecLen));
    }

    const result = [];
    const maxDataLen = Math.max(g1DataLen, g2DataLen);
    for (let i = 0; i < maxDataLen; i++) {
      for (let b = 0; b < dataBlocks.length; b++) {
        if (i < dataBlocks[b].length) result.push(dataBlocks[b][i]);
      }
    }
    for (let i = 0; i < ecLen; i++) {
      for (let b = 0; b < ecBlocks.length; b++) {
        result.push(ecBlocks[b][i]);
      }
    }
    return result;
  }

  function createEmptyMatrix(size) {
    const modules = Array.from({ length: size }, () => new Uint8Array(size));
    const isFunction = Array.from({ length: size }, () => new Uint8Array(size));
    return { size, modules, isFunction };
  }

  function setFunctionModule(ctx, r, c, dark) {
    ctx.modules[r][c] = dark ? 1 : 0;
    ctx.isFunction[r][c] = 1;
  }

  function drawFinder(ctx, topRow, leftCol) {
    const size = ctx.size;
    for (let dr = -1; dr <= 7; dr++) {
      for (let dc = -1; dc <= 7; dc++) {
        const r = topRow + dr;
        const c = leftCol + dc;
        if (r < 0 || r >= size || c < 0 || c >= size) continue;
        const inOuter = dr >= 0 && dr <= 6 && dc >= 0 && dc <= 6;
        const isBorder = dr === 0 || dr === 6 || dc === 0 || dc === 6;
        const isCenter = dr >= 2 && dr <= 4 && dc >= 2 && dc <= 4;
        setFunctionModule(ctx, r, c, inOuter && (isBorder || isCenter));
      }
    }
  }

  function drawAlignment(ctx, centerR, centerC) {
    for (let dr = -2; dr <= 2; dr++) {
      for (let dc = -2; dc <= 2; dc++) {
        const dist = Math.max(Math.abs(dr), Math.abs(dc));
        setFunctionModule(ctx, centerR + dr, centerC + dc, dist !== 1);
      }
    }
  }

  function drawFunctionPatterns(ctx, version) {
    const n = ctx.size;

    // 3 Finder patterns + separators
    drawFinder(ctx, 0, 0);
    drawFinder(ctx, 0, n - 7);
    drawFinder(ctx, n - 7, 0);

    // Timing patterns
    for (let i = 8; i < n - 8; i++) {
      const dark = i % 2 === 0;
      setFunctionModule(ctx, 6, i, dark);
      setFunctionModule(ctx, i, 6, dark);
    }

    // Alignment patterns
    const centers = ALIGNMENT_CENTERS[version - 1];
    for (let i = 0; i < centers.length; i++) {
      for (let j = 0; j < centers.length; j++) {
        const isTopLeft = i === 0 && j === 0;
        const isTopRight = i === 0 && j === centers.length - 1;
        const isBottomLeft = i === centers.length - 1 && j === 0;
        if (isTopLeft || isTopRight || isBottomLeft) continue;
        drawAlignment(ctx, centers[i], centers[j]);
      }
    }

    // Reserve format info areas (filled after masking)
    for (let i = 0; i <= 8; i++) {
      if (i !== 6) {
        setFunctionModule(ctx, 8, i, false);
        setFunctionModule(ctx, i, 8, false);
      }
    }
    for (let i = 0; i < 8; i++) {
      setFunctionModule(ctx, 8, n - 1 - i, false);
    }
    for (let i = 0; i < 7; i++) {
      setFunctionModule(ctx, n - 1 - i, 8, false);
    }
    // Dark module
    setFunctionModule(ctx, n - 8, 8, true);

    // Version info for Version >= 7
    if (version >= 7) {
      let rem = version;
      for (let i = 0; i < 12; i++) {
        rem = (rem << 1) ^ ((rem >>> 11) * 0x1f25);
      }
      const bits = (version << 12) | rem;
      for (let i = 0; i < 18; i++) {
        const dark = ((bits >>> i) & 1) === 1;
        const a = n - 11 + (i % 3);
        const b = Math.floor(i / 3);
        setFunctionModule(ctx, a, b, dark);
        setFunctionModule(ctx, b, a, dark);
      }
    }
  }

  function placeCodewords(ctx, allCodewords) {
    const n = ctx.size;
    let bitIndex = 0;
    const totalBits = allCodewords.length * 8;
    let upward = true;

    for (let rightCol = n - 1; rightCol >= 1; rightCol -= 2) {
      if (rightCol === 6) rightCol = 5; // Skip vertical timing column
      for (let step = 0; step < n; step++) {
        const r = upward ? n - 1 - step : step;
        for (let offset = 0; offset < 2; offset++) {
          const c = rightCol - offset;
          if (!ctx.isFunction[r][c]) {
            let dark = 0;
            if (bitIndex < totalBits) {
              const cw = allCodewords[bitIndex >>> 3];
              dark = (cw >>> (7 - (bitIndex & 7))) & 1;
              bitIndex++;
            }
            ctx.modules[r][c] = dark;
          }
        }
      }
      upward = !upward;
    }
  }

  function maskBit(maskId, r, c) {
    switch (maskId) {
      case 0: return (r + c) % 2 === 0;
      case 1: return r % 2 === 0;
      case 2: return c % 3 === 0;
      case 3: return (r + c) % 3 === 0;
      case 4: return (Math.floor(r / 2) + Math.floor(c / 3)) % 2 === 0;
      case 5: return ((r * c) % 2) + ((r * c) % 3) === 0;
      case 6: return (((r * c) % 2) + ((r * c) % 3)) % 2 === 0;
      case 7: return (((r + c) % 2) + ((r * c) % 3)) % 2 === 0;
      default: return false;
    }
  }

  function applyMask(ctx, maskId) {
    const n = ctx.size;
    for (let r = 0; r < n; r++) {
      for (let c = 0; c < n; c++) {
        if (!ctx.isFunction[r][c] && maskBit(maskId, r, c)) {
          ctx.modules[r][c] ^= 1;
        }
      }
    }
  }

  function drawFormatBits(ctx, ecLevel, maskId) {
    const n = ctx.size;
    const data = (EC_FORMAT_BITS[ecLevel] << 3) | maskId;
    let rem = data;
    for (let i = 0; i < 10; i++) {
      rem = (rem << 1) ^ ((rem >>> 9) * 0x537);
    }
    const bits = ((data << 10) | rem) ^ 0x5412;

    // Copy 1: around top-left finder
    const coords1 = [
      [8, 0], [8, 1], [8, 2], [8, 3], [8, 4], [8, 5], [8, 7], [8, 8],
      [7, 8], [5, 8], [4, 8], [3, 8], [2, 8], [1, 8], [0, 8]
    ];
    for (let i = 0; i < 15; i++) {
      const dark = ((bits >>> (14 - i)) & 1) === 1;
      const [r, c] = coords1[i];
      ctx.modules[r][c] = dark ? 1 : 0;
    }

    // Copy 2: bottom-left (bits 14..8) and top-right (bits 7..0)
    for (let i = 0; i < 7; i++) {
      const dark = ((bits >>> (14 - i)) & 1) === 1;
      ctx.modules[n - 1 - i][8] = dark ? 1 : 0;
    }
    for (let i = 0; i < 8; i++) {
      const dark = ((bits >>> (7 - i)) & 1) === 1;
      ctx.modules[8][n - 8 + i] = dark ? 1 : 0;
    }
  }

  function computePenalty(modules) {
    const n = modules.length;
    let penalty = 0;

    // Rule 1: 5+ consecutive same-color modules in rows & columns
    for (let r = 0; r < n; r++) {
      let runColor = modules[r][0];
      let runLen = 1;
      for (let c = 1; c < n; c++) {
        if (modules[r][c] === runColor) {
          runLen++;
        } else {
          if (runLen >= 5) penalty += 3 + (runLen - 5);
          runColor = modules[r][c];
          runLen = 1;
        }
      }
      if (runLen >= 5) penalty += 3 + (runLen - 5);
    }
    for (let c = 0; c < n; c++) {
      let runColor = modules[0][c];
      let runLen = 1;
      for (let r = 1; r < n; r++) {
        if (modules[r][c] === runColor) {
          runLen++;
        } else {
          if (runLen >= 5) penalty += 3 + (runLen - 5);
          runColor = modules[r][c];
          runLen = 1;
        }
      }
      if (runLen >= 5) penalty += 3 + (runLen - 5);
    }

    // Rule 2: 2x2 blocks of same color
    for (let r = 0; r < n - 1; r++) {
      for (let c = 0; c < n - 1; c++) {
        const v = modules[r][c];
        if (v === modules[r][c + 1] && v === modules[r + 1][c] && v === modules[r + 1][c + 1]) {
          penalty += 3;
        }
      }
    }

    // Rule 3: Finder-like 1:1:3:1:1 patterns with 4 light modules on either side
    const patA = [1, 0, 1, 1, 1, 0, 1, 0, 0, 0, 0];
    const patB = [0, 0, 0, 0, 1, 0, 1, 1, 1, 0, 1];
    for (let r = 0; r < n; r++) {
      for (let c = 0; c <= n - 11; c++) {
        let mA = true;
        let mB = true;
        for (let k = 0; k < 11; k++) {
          if (modules[r][c + k] !== patA[k]) mA = false;
          if (modules[r][c + k] !== patB[k]) mB = false;
        }
        if (mA || mB) penalty += 40;
      }
    }
    for (let c = 0; c < n; c++) {
      for (let r = 0; r <= n - 11; r++) {
        let mA = true;
        let mB = true;
        for (let k = 0; k < 11; k++) {
          if (modules[r + k][c] !== patA[k]) mA = false;
          if (modules[r + k][c] !== patB[k]) mB = false;
        }
        if (mA || mB) penalty += 40;
      }
    }

    // Rule 4: Dark module ratio deviation from 50%
    let darkCount = 0;
    for (let r = 0; r < n; r++) {
      for (let c = 0; c < n; c++) darkCount += modules[r][c];
    }
    const pct = (darkCount * 100) / (n * n);
    const k = Math.floor(Math.abs(pct - 50) / 5);
    penalty += k * 10;

    return penalty;
  }

  /**
   * Generate a QR Code matrix from a UTF-8 string.
   * @param {string} text
   * @param {{ ecLevel?: 'L' | 'M' }} [options]
   * @returns {{ version: number, size: number, ecLevel: string, mask: number, modules: Uint8Array[] }}
   */
  function encode(text, options) {
    const bytes = encodeUtf8(String(text));
    // Auto-select M for shorter payloads, L for longer payloads (>200 bytes) to keep QR density crisp
    const requestedEc = options && options.ecLevel;
    const ecLevel = requestedEc === 'L' || requestedEc === 'M'
      ? requestedEc
      : (bytes.length > 200 ? 'L' : 'M');

    const version = pickVersion(bytes.length, ecLevel);
    const size = 17 + version * 4;
    const dataCW = buildDataCodewords(bytes, version, ecLevel);
    const finalCW = interleaveBlocks(dataCW, version, ecLevel);

    const ctx = createEmptyMatrix(size);
    drawFunctionPatterns(ctx, version);
    placeCodewords(ctx, finalCW);

    let bestMask = 0;
    let bestPenalty = Infinity;

    for (let mask = 0; mask < 8; mask++) {
      applyMask(ctx, mask);
      drawFormatBits(ctx, ecLevel, mask);
      const score = computePenalty(ctx.modules);
      if (score < bestPenalty) {
        bestPenalty = score;
        bestMask = mask;
      }
      applyMask(ctx, mask); // XOR is self-inverse
    }

    applyMask(ctx, bestMask);
    drawFormatBits(ctx, ecLevel, bestMask);

    return {
      version,
      size,
      ecLevel,
      mask: bestMask,
      modules: ctx.modules
    };
  }

  /**
   * Render a crisp vector SVG string with a 4-module quiet zone.
   */
  function renderSVG(text, options) {
    const opts = options || {};
    const qr = encode(text, opts);
    const quiet = typeof opts.quietZone === 'number' ? opts.quietZone : 4;
    const darkColor = opts.darkColor || '#231A14';
    const lightColor = opts.lightColor || '#FFFFFF';
    const label = opts.ariaLabel || 'QR Code';
    const total = qr.size + quiet * 2;

    // Build compact single SVG path for all dark modules (crisp subpixel-free edges!)
    const parts = [];
    for (let r = 0; r < qr.size; r++) {
      const row = qr.modules[r];
      let c = 0;
      while (c < qr.size) {
        if (row[c] === 1) {
          let run = 1;
          while (c + run < qr.size && row[c + run] === 1) run++;
          parts.push(`M${c + quiet},${r + quiet}h${run}v1h-${run}z`);
          c += run;
        } else {
          c++;
        }
      }
    }

    const safeLabel = String(label).replace(/[&<>"']/g, (ch) => ({
      '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    }[ch]));

    return (
      `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${total} ${total}" ` +
      `shape-rendering="crispEdges" role="img" aria-label="${safeLabel}" class="qr-svg">` +
      `<rect width="${total}" height="${total}" fill="${lightColor}"/>` +
      `<path d="${parts.join('')}" fill="${darkColor}"/>` +
      `</svg>`
    );
  }

  /**
   * Render onto an HTMLCanvasElement with crisp integer pixel scaling.
   */
  function renderCanvas(canvas, text, options) {
    const opts = options || {};
    const qr = encode(text, opts);
    const quiet = typeof opts.quietZone === 'number' ? opts.quietZone : 4;
    const darkColor = opts.darkColor || '#231A14';
    const lightColor = opts.lightColor || '#FFFFFF';
    const total = qr.size + quiet * 2;
    const targetPx = opts.size || 240;
    const scale = Math.max(2, Math.floor(targetPx / total));
    const dim = total * scale;

    canvas.width = dim;
    canvas.height = dim;
    const ctx = canvas.getContext('2d');
    ctx.fillStyle = lightColor;
    ctx.fillRect(0, 0, dim, dim);
    ctx.fillStyle = darkColor;
    for (let r = 0; r < qr.size; r++) {
      for (let c = 0; c < qr.size; c++) {
        if (qr.modules[r][c] === 1) {
          ctx.fillRect((c + quiet) * scale, (r + quiet) * scale, scale, scale);
        }
      }
    }
    return qr;
  }

  const api = { encode, renderSVG, renderCanvas, _internals: { RS_BLOCKS, ALIGNMENT_CENTERS, rsComputeRemainder } };

  if (typeof module !== 'undefined' && module.exports) {
    module.exports = api;
  } else {
    global.PrismaQR = api;
  }
})(typeof window !== 'undefined' ? window : globalThis);
