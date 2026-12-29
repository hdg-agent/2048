# Architecture technique — PRISMA 2048

Ce document décrit l'architecture complète de **PRISMA 2048** : l'application Android native (`android/`), le site vitrine statique (`site/`) et la chaîne DevOps GitHub Actions (`.github/workflows/`).

---

## 1. Vue d'ensemble du dépôt

```text
2048/
├── android/                          # Application Android native (AGP 8.7.3 · Kotlin 2.1.0 · Compose BOM 2024.12.01)
│   └── app/src/
│       ├── main/
│       │   ├── AndroidManifest.xml   # Zéro permission réseau — uniquement VIBRATE
│       │   ├── res/                  # Icônes adaptatives + monochrome, thèmes, strings FR/EN
│       │   └── java/com/hdgagent/prisma2048/
│       │       ├── MainActivity.kt   # Edge-to-edge, contrastes barres système, cycle de vie timer Blitz
│       │       ├── model/            # GameModels.kt (enums & data classes immuables)
│       │       ├── engine/           # GameEngine.kt (moteur 2048 pur & déterministe)
│       │       ├── data/             # GameRepository.kt (SharedPreferences + org.json)
│       │       ├── audio/            # PrismaSoundEngine.kt & PrismaWaveSynth (PCM 44.1kHz)
│       │       ├── haptics/          # PrismaHaptics.kt (VibrationEffect API 24–35)
│       │       ├── viewmodel/        # GameViewModel.kt (StateFlow<GameUiState> + coroutines)
│       │       └── ui/
│       │           ├── theme/        # PrismaThemes.kt (5 mondes chromatiques + Material 3)
│       │           ├── vfx/          # PrismaVfxEngine.kt & VfxOverlay.kt (Canvas 60/120fps)
│       │           ├── components/   # GameBoard.kt, PrismaIcons.kt, panneaux & barres
│       │           ├── screens/      # Écran principal, modales Modes / Thèmes / Trophées / Réglages
│       │           └── i18n/         # PrismaStrings.kt (FR + EN)
│       └── test/                     # Tests unitaires JUnit 4 + kotlinx-coroutines-test
├── site/                             # Site vitrine GitHub Pages (HTML5 / CSS3 / Vanilla JS, zéro build)
│   ├── index.html
│   ├── styles.css
│   ├── app.js
│   ├── game-demo.js                  # Démo jouable PRISMA 2048 (Canvas VFX + 5 thèmes)
│   ├── audio-synth.js                # Synthétiseur harmonique Web Audio API
│   ├── qr.js                         # Générateur de QR codes 100 % hors-ligne en JS pur
│   ├── obtainium.json                # Miroir exact de /obtainium.json
│   └── assets/                       # favicon.svg, og-card.svg
├── docs/                             # Documentation détaillée (Architecture, Gameplay, Design, Obtainium, Play Store)
├── .github/workflows/                # ci.yml, pages.yml, release.yml (100 % GitHub Free Tier)
└── obtainium.json                    # Configuration canonique Obtainium
```

---

## 2. Flux de données unidirectionnel (UDF / MVVM)

L'application Android adopte un flux unidirectionnel strict autour d'un état immuable unique `GameUiState` exposé par `GameViewModel` via `StateFlow<GameUiState>`.

```mermaid
flowchart LR
    User["Gestes & Taps<br/>Swipe · Pouvoirs · Thèmes"] --> UI["Jetpack Compose UI<br/>GameScreen · GameBoard"]
    UI -->|"Intentions (onSwipe, useUndo, ...)"| VM["GameViewModel"]
    VM -->|"Transition pure"| Engine["GameEngine"]
    Engine -->|"EngineActionResult<br/>(Session + MoveEffect)"| VM
    VM -->|"Sauvegarde asynchrone"| Repo["GameRepository<br/>SharedPreferences + org.json"]
    VM -->|"Effets sonores"| Sound["PrismaSoundEngine<br/>AudioTrack PCM"]
    VM -->|"Retours tactiles"| Haptics["PrismaHaptics<br/>Vibrator / Composition"]
    VM -->|"StateFlow&lt;GameUiState&gt;"| UI
    UI -->|"lastEffect (merges, zaps, fever)"| VFX["PrismaVfxEngine<br/>withFrameNanos Canvas"]
```

### Principe de séparation stricte
- **`model/` et `engine/` ne dépendent d'aucune API Android UI** : tout est en Kotlin pur, déterministe (injection possible d'un `Random` ou d'une graine quotidienne UTC) et exécutable instantanément sur la JVM via `./gradlew testDebugUnitTest`.
- **`GameUiState` contient un événement `lastEffect: MoveEffect?` identifié par un `id` monotonically croissant** : la couche Compose déclenche exactement une salve VFX par coup, puis acquitte l'événement via `clearLastEffect()`.

---

## 3. Modules clés de l'application Android

### 3.1 Moteur de jeu (`engine/GameEngine.kt`)
- Gère toutes les tailles de grille (`3×3`, `4×4`, `5×5`) avec un identifiant unique `Tile.id` conservé entre coups et des coordonnées `prevRow`/`prevCol` + `mergedFromIds` permettant une interpolation fluide des tuiles.
- Applique la règle canonique 2048 : **une tuile ne fusionne au maximum qu'une fois par coup**.
- Implémente les règles avancées : combos consécutifs, jauge **Fièvre Prisme**, **Énergie Prisme**, pouvoirs (`UNDO` avec pile de 5 `GameSnapshot`, `SWAP`, `ZAP_LOW`), **Défi Quotidien** (graine UTC `YYYY-MM-DD`), **Blitz** (bonus secondes plafonné à 180 s), **Blocs de Glace** (dégel par fusion adjacente) et évaluation des **18 trophées**.

### 3.2 Synthétiseur audio procédural (`audio/PrismaSoundEngine.kt`)
- Séparé en deux couches :
  1. **`PrismaWaveSynth`** (Kotlin pur, testable sur JVM) : génère des tableaux `ShortArray` PCM 16 bits mono à **44 100 Hz** sur une gamme pentatonique Do majeur (`C5` = 523,25 Hz → `C7` = 2093,00 Hz) avec enveloppes percussives de type marimba/carillon.
  2. **`PrismaSoundEngine`** : joue les buffers générés via `AudioTrack` sur un dispatcher coroutine dédié (`Dispatchers.Default`), avec repli silencieux propre dans les environnements sans matériel audio.
- **Avantage** : zéro fichier `.mp3`/`.ogg` dans l'APK → taille binaire minimale et harmoniques dynamiques qui grimpent réellement avec la valeur de la tuile et la longueur du combo.

### 3.3 Retour haptique progressif (`haptics/PrismaHaptics.kt`)
- Compatible **Android 7.0 (API 24) → Android 15 (API 35)** :
  - API 31+ : `VibratorManager.defaultVibrator`
  - API 30+ : primitives matérielles `VibrationEffect.Composition` (`PRIMITIVE_LOW_TICK`, `PRIMITIVE_CLICK`, `PRIMITIVE_THUD`, etc.) si supportées par l'actionneur linéaire du téléphone
  - API 26–29 : `VibrationEffect.createOneShot` avec amplitudes graduées
  - API 24–25 : repli `Vibrator.vibrate(durationMs)` sécurisé

### 3.4 Persistance légère (`data/GameRepository.kt`)
- Utilise **`SharedPreferences` + `org.json`** inclus dans le SDK Android : aucune dépendance lourde (Room/KSP/Gson), démarrage quasi instantané et sérialisation JSON complète par `GameMode` (grille, tuiles gelées, pile d'historique Undo, score, combo, Fièvre, énergie, timer Blitz) ainsi que `PlayerStats` et `UserSettings`.

### 3.5 Moteur VFX 60/120 fps (`ui/vfx/PrismaVfxEngine.kt` & `VfxOverlay.kt`)
- Boucle d'animation pilotée par `withFrameNanos` qui **s'endort automatiquement** (0 % CPU/GPU) lorsqu'aucune particule, onde de choc, texte flottant ou secousse n'est actif.
- Calcule les coordonnées exactes de chaque cellule via `BoardMetrics.cellCenter(row, col)` pour aligner les explosions de particules et les ondes radiales au pixel près sur les tuiles qui fusionnent.
- Respecte `UserSettings.reducedMotion` en supprimant secousses et effets intensifs.

---

## 4. Pipeline CI/CD & Optimisation GitHub Free Tier

Le dépôt public `hdg-agent/2048` est entièrement conçu pour fonctionner gratuitement et durablement sur le **GitHub Free Tier** :

| Workflow | Déclencheur | Actions | Politique de stockage |
| --- | --- | --- | --- |
| [`.github/workflows/ci.yml`](../.github/workflows/ci.yml) | `push` / `pull_request` sur `main` | Audit manifeste anti-`INTERNET`, `./gradlew testDebugUnitTest lintDebug assembleDebug`, `node --check site/*.js`, validation JSON `obtainium.json`, audit anti-secrets | **0 artefact Actions** (cache Gradle uniquement via `gradle/actions/setup-gradle@v4`) |
| [`.github/workflows/pages.yml`](../.github/workflows/pages.yml) | `push` sur `main` (`site/**`) | Vérification de `site/index.html` & `site/obtainium.json` puis déploiement `actions/deploy-pages@v4` | GitHub Pages gratuit (`https://hdg-agent.github.io/2048/`) |
| [`.github/workflows/release.yml`](../.github/workflows/release.yml) | Tag `v*.*.*` ou `workflow_dispatch` | Tests unitaires, décodage temporaire du keystore (`0600`), `./gradlew assembleRelease bundleRelease`, vérification `apksigner` + `jarsigner`, génération `SHA256SUMS.txt`, publication directe GitHub Release, suppression `if: always()` du keystore | Upload direct vers **GitHub Releases** (0 artefact Actions stocké, 0 Git LFS, 0 GitHub Packages) |

---

## 5. Compilation, R8 & Empreinte applicative

- **SDK** : `compileSdk = 35`, `targetSdk = 35`, `minSdk = 24`, bytecode **Java 17** compilé sous **JDK 21**.
- **Optimisation Release** : `isMinifyEnabled = true` (R8 full mode) + `isShrinkResources = true` avec règles `android/app/proguard-rules.pro`.
- **Signature** : clé RSA 4096 bits PKCS12 (`PRISMA_KEYSTORE_PATH`, `PRISMA_KEYSTORE_PASSWORD`, `PRISMA_KEY_ALIAS`, `PRISMA_KEY_PASSWORD`) avec schémas de signature **APK v2 + v3** activés pour Android 7.0 (API 24) à Android 15+.
