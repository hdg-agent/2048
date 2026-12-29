# Système de Design & Effets Visuels — PRISMA 2048

**PRISMA 2048** rejette les esthétiques génériques sombres et uniformes pour proposer un design **tactile, lumineux et artisanal** décliné en 5 mondes chromatiques distincts, un moteur Canvas 60/120 fps et une accessibilité complète.

---

## 1. Les 5 Mondes Chromatiques (`PrismaThemes.kt`)

Chaque monde définit une palette complète (`PrismaPalette`) couvrant le dégradé de fond, les orbes ambiantes, les surfaces, le plateau, les 12 styles de tuiles (`2` → `2048+`), le spectre Fièvre et les contrastes des barres système Android.

| Monde (`ThemeId`) | Ambiance | Fond (Haut → Bas) | Plateau | Accent principal | Accent secondaire | Texte principal |
| --- | --- | --- | --- | --- | --- | --- |
| **Soleil Corail** (`CORAL_SUN` · *Défaut*) | Albâtre méditerranéen & céramique terre cuite | `#FBF4EC` → `#F2E4D4` | `#E6D5C3` | `#EB5A3C` | `#F49D37` | `#2C1E16` |
| **Aurore Boréale** (`AURORA_GLASS`) | Fjord nordique, verre givré & menthe polaire | `#071824` → `#0F293A` | `#0D2535` | `#2DD4BF` | `#38BDF8` | `#EAF7FF` |
| **Kyoto Sakura** (`KYOTO_SAKURA`) | Papier washi chaud, fleur de cerisier & matcha | `#FBF6F2` → `#F3E9E2` | `#E6D9D1` | `#D9536F` | `#5E8C61` | `#281F23` |
| **Néon Arcade** (`NEON_ARCADE`) | Anthracite minuit, citron vert & cyan laser | `#0D1117` → `#141B24` | `#131A24` | `#A3E635` | `#00E5FF` | `#F4F8FC` |
| **Contraste Élevé** (`HIGH_CONTRAST`) | Palette daltonien-safe **Okabe-Ito** + filigranes | `#FAF9F5` → `#F0EEE6` | `#1F242B` | `#0072B2` | `#D55E00` | `#0B0E11` |

### Progression lumineuse des tuiles (Exemple *Soleil Corail*)
- **`2` → `4`** : ivoire pêche (`#FFF8F0`) et abricot doux (`#FEE3C4`) — texte brun profond (`#4B3427`)
- **`8` → `16` → `32` → `64`** : mandarine (`#FB9E58`) → corail (`#F56C4F`) → vermillon (`#E4413A`) → rubis (`#CC234C`)
- **`128` → `256` → `512`** : or miel (`#F6C244`) → ambre solaire (`#F7A116`) → soleil ardent (`#FF7A1A`) avec **halo lumineux** (`glowColor`)
- **`1024`** : turquoise-or en fusion (`#1CC2B0` + bordure or `#FAD064`)
- **`2048+`** : or prismatique iridescent (`isPrismatic = true`) avec reflet animé

---

## 2. Accessibilité & Mode Contraste Élevé

Le monde **`HIGH_CONTRAST`** combine :
1. Une palette inspirée des travaux d'**Okabe & Ito** distinguable par tous les profils de daltonisme (protanopie, deutéranopie, tritanopie).
2. **10 filigranes géométriques vectoriels (`TileWatermarkPattern`)** dessinés subtilement derrière chaque chiffre pour associer **forme + motif + contraste** à chaque puissance de 2 :
   `DOTS`, `DIAGONAL_STRIPES`, `CHEVRON`, `DIAMOND`, `CROSSHATCH`, `CONCENTRIC_RINGS`, `HEXAGON`, `STARBURST`, `WAVES`, `PRISM_CROWN`.
3. Des chiffres tabulaires (`fontFeatureSettings = "tnum"`) auto-dimensionnés pour `3×3`, `4×4` et `5×5`.
4. Un réglage **Mouvement réduit** (`UserSettings.reducedMotion`) désactivant les micro-secousses d'écran et allégeant les particules.

---

## 3. Physique des tuiles & Moteur VFX (`PrismaVfxEngine.kt`)

| Effet | Déclencheur | Implémentation |
| --- | --- | --- |
| **Glissement interpolé** | Tout coup valide | Interpolation `Animatable` de `(prevRow, prevCol)` vers `(row, col)` (~120 ms ease-out) avec légère anticipation au glissement tactile. |
| **Rebond élastique de fusion** | Chaque fusion | Ressort tactile (`1.0 → 1.18 → 0.96 → 1.0`) + reflet spéculaire sur le bord supérieur de la tuile. |
| **Apparition & Givre** | Spawn / Blocs de Glace | Pop-in doux à l'apparition ; voile cristallin et bordure glacée (`frostTint` / `frostBorder`) sur `isFrozen = true`, éclats `ICE_SHARD` au dégel. |
| **Système de particules** | `MergeEvent`, `zappedPositions`, `2048` | Simulation 60/120 fps (`withFrameNanos`) de 5 formes : `SPARK`, `DIAMOND`, `MOTE`, `CONFETTI`, `ICE_SHARD` avec gravité, traînée et rotation. |
| **Ondes de choc radiales** | Fusion `≥ 32` | Anneau simple (`≥ 32`), double anneau (`≥ 256`), onde prismatique arc-en-ciel (`≥ 1024` ou Fièvre). |
| **Popups flottants** | Fusions & événements | `+64`, `COMBO ×4!`, `DOUBLE FUSION!`, `TRIPLE FUSION!`, `MODE PRISME!` ancrés sur `BoardMetrics.cellCenter(row, col)`. |
| **Micro-secousse amortie** | Fusion `≥ 256`, Fièvre, Zap 2 | Oscillation spring amortie sur le plateau (automatiquement coupée si `reducedMotion = true`). |
| **Bordure Fièvre & Bokeh** | `feverMovesRemaining > 0` / tuile max | Dégradé balayé animé autour du plateau et orbes lumineuses en arrière-plan s'adaptant à `accentForHighestTile`. |

---

## 4. Direction visuelle du Site Vitrine (`site/`)

Le site GitHub Pages (`https://hdg-agent.github.io/2048/`) partage exactement les mêmes 5 palettes chromatiques que l'application Android :
- Par défaut dans l'univers chaleureux **Soleil Corail**, avec bascule en direct de toute la page et de la démo jouable vers les 5 mondes.
- Typographie éditoriale : `Plus Jakarta Sans`, `Space Grotesk` et `JetBrains Mono` (pour empreintes SHA-256 et commandes) avec repli système propre.
- Favicon SVG (`site/assets/favicon.svg`) et carte sociale OpenGraph (`site/assets/og-card.svg`) reprenant le prisme facetté de l'icône adaptative Android.
