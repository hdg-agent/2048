<div align="center">

# PRISMA 2048

### Le 2048 Android natif, tactile & lumineux — *Kotlin · Jetpack Compose · Material 3*

**7 modes illustrés · 5 mondes panoramiques vivants · Compagnon Lumi réactif · Effets visuels 120 fps · Synthétiseur PCM & haptique ludique · 18 médailles · 100 % hors-ligne**

[![CI](https://github.com/hdg-agent/2048/actions/workflows/ci.yml/badge.svg)](https://github.com/hdg-agent/2048/actions/workflows/ci.yml)
[![GitHub Pages](https://github.com/hdg-agent/2048/actions/workflows/pages.yml/badge.svg)](https://hdg-agent.github.io/2048/)
[![Release](https://img.shields.io/github/v/release/hdg-agent/2048?label=Release&color=EB5A3C)](https://github.com/hdg-agent/2048/releases/latest)
[![Android minSdk 24](https://img.shields.io/badge/Android-7.0%2B%20(API%2024%E2%80%9335)-14A89B?logo=android&logoColor=white)](https://github.com/hdg-agent/2048/releases/latest)
[![License: MIT](https://img.shields.io/badge/License-MIT-F49D37.svg)](LICENSE)
[![Offline & Zero Tracker](https://img.shields.io/badge/Privacy-100%25%20Offline%20%C2%B7%20Zero%20Tracker-159A72)](#vie-priv%C3%A9e--s%C3%A9curit%C3%A9)

<br/>

[![Jouer en ligne — Site vitrine](https://img.shields.io/badge/%E2%96%B6%20Site%20Vitrine%20%26%20D%C3%A9mo%20Jouable-hdg--agent.github.io%2F2048-EB5A3C?style=for-the-badge)](https://hdg-agent.github.io/2048/)
[![Télécharger APK Signé](https://img.shields.io/badge/%E2%AC%87%20T%C3%A9l%C3%A9charger%20APK%20Sign%C3%A9-GitHub%20Releases-2C1E16?style=for-the-badge&logo=github)](https://github.com/hdg-agent/2048/releases/latest)
[![Installer via Obtainium](https://img.shields.io/badge/%F0%9F%94%84%20Installer%20en%201%20clic-Obtainium-14A89B?style=for-the-badge)](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22com.hdgagent.prisma2048%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fhdg-agent%2F2048%22%2C%22author%22%3A%22hdg-agent%22%2C%22name%22%3A%22PRISMA%202048%22%2C%22preferredApkIndex%22%3A0%2C%22additionalSettings%22%3A%22%7B%5C%22includePrereleases%5C%22%3Afalse%2C%5C%22fallbackToOlderReleases%5C%22%3Atrue%2C%5C%22verifyLatestTag%5C%22%3Afalse%2C%5C%22versionDetection%5C%22%3Atrue%2C%5C%22apkFilterRegEx%5C%22%3A%5C%22prisma-2048-.%2A-universal-release%5C%5C%5C%5C.apk%24%5C%22%2C%5C%22invertAPKFilter%5C%22%3Afalse%2C%5C%22autoApkFilterByArch%5C%22%3Afalse%2C%5C%22appName%5C%22%3A%5C%22PRISMA%202048%5C%22%7D%22%2C%22overrideSource%22%3A%22GitHub%22%7D)

</div>

---

> **English summary** — **PRISMA 2048 v2.0** is a studio-grade native Android 2048 puzzle game crafted in **Kotlin + Jetpack Compose + Material 3**. It features **5 living scenic worlds** (including an Okabe-Ito colorblind-safe high-contrast mode with geometric watermarks), **Lumi** an expressive tappable prism companion, bespoke bundled display typography, crafted heirloom tiles, 7 illustrated game modes, a 60/120fps Canvas particle & shockwave engine, a pure-Kotlin procedural pentatonic PCM synthesizer (with soft wall-bump & Lumi chirp cues), tiered Android haptics, an 18-medal cabinet, bilingual FR/EN UI, zero ads, zero trackers, and **zero network permissions**. Try the live interactive browser edition on **[GitHub Pages](https://hdg-agent.github.io/2048/)** or install the signed Android APK via **[Obtainium](docs/INSTALL_OBTAINIUM.md)**.

---

## Points forts & Fonctionnalités / Feature Matrix

| Catégorie | Détails |
| --- | --- |
| **5 Mondes panoramiques vivants** | **Soleil Corail** (dunes méditerranéennes & céramique solaire, par défaut), **Aurore Boréale** (fjord nordique & aurores bioluminescentes), **Kyoto Sakura** (mont Fuji, washi & laque), **Néon Arcade** (horizon minuit & vert citron/cyan), **Contraste Élevé** (palette Okabe-Ito + 10 filigranes géométriques). Sélecteur en cartes postales illustrées. |
| **Compagnon Lumi & Artisanat v2** | **Lumi**, compagnon cristal expressif (expressions *calme*, *ravi*, *étoilé*, *inquiet*, *couronné* + gazouillis cristallin au toucher), typographie d'affichage dédiée embarquée, tuiles artisanales gravées et rebond tactile sur paroi bloquée. |
| **7 Modes illustrés** | **Prisme** (4×4 + combos, Fièvre & pouvoirs), **Classique** (4×4 pur), **Défi Quotidien** (graine UTC partagée), **Blitz 2 min** (contre-la-montre + bonus temps), **Méga 5×5**, **Mini 3×3**, **Blocs de Glace** (tuiles gelées à dégeler par fusion adjacente). |
| **Pouvoirs & Fièvre** | **Annuler** (3 charges, historique 5 coups), **Échanger** (60 énergie Prisme), **Éclair 2** (85 énergie — pulvérise tous les `2`), **Multiplicateur Combo** (jusqu'à ×3,0) et **Mode Fièvre Prisme** (5 coups à score ×2 + bordure arc-en-ciel animée). |
| **Moteur VFX 60/120 fps** | Particules facettées synchronisées par `withFrameNanos`, ondes de choc radiales (double onde ≥ 256, prisme ≥ 1024), popups de score flottants, micro-secousses & rebond de paroi amortis, halo ambiant réactif et supernova 2048. Option **Mouvement réduit** intégrée. |
| **Synthétiseur & Haptique** | Synthétiseur PCM procédural (`PrismaWaveSynth`, 44,1 kHz, gamme pentatonique Do majeur C5–C7, *blop* de paroi bloquée et carillon de Lumi — **aucun fichier audio externe**). Haptique progressive API 24–35 avec primitives `VibrationEffect.Composition` (API 30+). |
| **Médailles & i18n** | **Cabinet de 18 médailles**, statistiques détaillées par mode, série quotidienne, persistance locale complète de chaque partie, interface bilingue **Français / Anglais**. |
| **Vie privée absolue** | **Zéro publicité, zéro télémétrie, aucune permission `INTERNET`** (`AndroidManifest.xml` ne déclare que `VIBRATE`). |

---

## Installation sur Android

### Option 1 — Obtainium (Recommandée · Mises à jour automatiques)

[Obtainium](https://github.com/ImranR98/Obtainium) suit directement les *GitHub Releases* de PRISMA 2048 et vous notifie dès qu'une nouvelle version signée est publiée.

1. Installez Obtainium sur votre téléphone Android.
2. Appuyez sur le bouton **[Installer en 1 clic — Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22com.hdgagent.prisma2048%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fhdg-agent%2F2048%22%2C%22author%22%3A%22hdg-agent%22%2C%22name%22%3A%22PRISMA%202048%22%2C%22preferredApkIndex%22%3A0%2C%22additionalSettings%22%3A%22%7B%5C%22includePrereleases%5C%22%3Afalse%2C%5C%22fallbackToOlderReleases%5C%22%3Atrue%2C%5C%22verifyLatestTag%5C%22%3Afalse%2C%5C%22versionDetection%5C%22%3Atrue%2C%5C%22apkFilterRegEx%5C%22%3A%5C%22prisma-2048-.%2A-universal-release%5C%5C%5C%5C.apk%24%5C%22%2C%5C%22invertAPKFilter%5C%22%3Afalse%2C%5C%22autoApkFilterByArch%5C%22%3Afalse%2C%5C%22appName%5C%22%3A%5C%22PRISMA%202048%5C%22%7D%22%2C%22overrideSource%22%3A%22GitHub%22%7D)** (ou scannez le QR code sur **[hdg-agent.github.io/2048](https://hdg-agent.github.io/2048/#download)**).
3. Vous pouvez aussi ajouter manuellement l'URL `https://github.com/hdg-agent/2048` ou importer [`obtainium.json`](obtainium.json).

Lien profond direct (`obtainium://app/...`) :
```text
obtainium://app/%7B%22id%22%3A%22com.hdgagent.prisma2048%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fhdg-agent%2F2048%22%2C%22author%22%3A%22hdg-agent%22%2C%22name%22%3A%22PRISMA%202048%22%2C%22preferredApkIndex%22%3A0%2C%22additionalSettings%22%3A%22%7B%5C%22includePrereleases%5C%22%3Afalse%2C%5C%22fallbackToOlderReleases%5C%22%3Atrue%2C%5C%22verifyLatestTag%5C%22%3Afalse%2C%5C%22versionDetection%5C%22%3Atrue%2C%5C%22apkFilterRegEx%5C%22%3A%5C%22prisma-2048-.%2A-universal-release%5C%5C%5C%5C.apk%24%5C%22%2C%5C%22invertAPKFilter%5C%22%3Afalse%2C%5C%22autoApkFilterByArch%5C%22%3Afalse%2C%5C%22appName%5C%22%3A%5C%22PRISMA%202048%5C%22%7D%22%2C%22overrideSource%22%3A%22GitHub%22%7D
```

Guide détaillé : **[docs/INSTALL_OBTAINIUM.md](docs/INSTALL_OBTAINIUM.md)**

### Option 2 — Téléchargement direct (APK signé & Play Store AAB)

Chaque release GitHub ([`Releases`](https://github.com/hdg-agent/2048/releases/latest)) publie trois artefacts vérifiés :
- **`prisma-2048-vX.Y.Z-universal-release.apk`** — APK universel signé (Android 7.0+ / API 24–35)
- **`prisma-2048-vX.Y.Z-playstore.aab`** — Android App Bundle signé prêt pour Google Play Console ([guide Play Store](docs/PLAY_STORE_RELEASE.md))
- **`SHA256SUMS.txt`** — Empreintes SHA-256 des binaires

---

## Architecture

PRISMA 2048 suit une architecture **UDF / MVVM réactive** en Kotlin pur, séparant strictement le moteur déterministe (`GameEngine`) de la couche UI Compose, du synthétiseur PCM, des haptiques et de la persistance.

```mermaid
flowchart TD
    UI["Jetpack Compose UI (Material 3)<br/>GameScreen · GameBoard · Sheets"] -->|"Actions (onSwipe, power-ups, settings)"| VM["GameViewModel<br/>StateFlow&lt;GameUiState&gt; + Blitz Ticker"]
    VM -->|"Pure deterministic transitions"| ENG["GameEngine (Pure Kotlin)<br/>Physics · Combos · Fever · Frost · Daily RNG"]
    ENG -->|"EngineActionResult + MoveEffect"| VM
    VM -->|"Persist sessions, stats, settings"| REPO["GameRepository<br/>SharedPreferences + org.json"]
    VM -->|"MoveEffect audio cues"| AUDIO["PrismaSoundEngine<br/>PrismaWaveSynth PCM 44.1kHz → AudioTrack"]
    VM -->|"Tiered tactile cues"| HAP["PrismaHaptics<br/>VibrationEffect / Composition API 24–35"]
    VM -->|"StateFlow&lt;GameUiState&gt;"| UI
    UI -->|"MergeEvent & zappedPositions"| VFX["PrismaVfxEngine &amp; VfxOverlay<br/>60/120fps Canvas Particles · Shockwaves · Shake"]
```

Architecture détaillée : **[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)**

---

## Compilation locale & Tests / Local Build

### Prérequis
- **JDK 21** (bytecode cible Java 17)
- **Android SDK** (`compileSdk = 35`, `build-tools 35.0.0`)

### Commandes Gradle

```bash
cd android

# Exécuter toute la suite de tests unitaires JUnit
./gradlew testDebugUnitTest

# Vérifier Android Lint
./gradlew lintDebug

# Compiler l'APK Debug
./gradlew assembleDebug

# Compiler APK + AAB Release signés (requiert les variables d'environnement ou android/keystore.properties)
export PRISMA_KEYSTORE_PATH="/chemin/vers/prisma2048-release.jks"
export PRISMA_KEYSTORE_PASSWORD="..."
export PRISMA_KEY_ALIAS="prisma2048"
export PRISMA_KEY_PASSWORD="..."
./gradlew assembleRelease bundleRelease
```

---

## Vie privée & Sécurité

### Certificat officiel de signature APK

Tous les APK et AAB officiels publiés sur `hdg-agent/2048` sont signés par la clé de production RSA 4096 bits (`CN=PRISMA 2048, OU=Mobile, O=hdg-agent, L=Paris, C=FR`) :

- **SHA-256 (format deux-points)** :
  ```text
  05:0D:50:E1:66:AB:61:BF:00:C9:B4:BC:6B:C0:7A:D5:27:2A:68:70:AE:F2:9C:DA:D9:C3:12:FD:4F:ED:1F:4E
  ```
- **SHA-256 (`apksigner` hex)** :
  ```text
  050d50e166ab61bf00c9b4bc6bc07ad5272a6870aef29cdad9c312fd4fed1f4e
  ```
- **SHA-1** :
  ```text
  0E:48:28:03:54:99:F2:A7:0F:C7:FD:68:60:AC:5B:91:5D:96:43:64
  ```

### Vérification cryptographique d'un binaire téléchargé

```bash
# 1. Vérifier les empreintes de fichiers
sha256sum -c SHA256SUMS.txt

# 2. Vérifier la signature APK et l'empreinte du certificat
apksigner verify --verbose --print-certs prisma-2048-v2.0.0-universal-release.apk

# 3. Vérifier la signature du Play Store App Bundle (.aab)
jarsigner -verify -verbose prisma-2048-v2.0.0-playstore.aab
```

Consultez **[SECURITY.md](SECURITY.md)** pour la politique de divulgation et l'audit des permissions.

---

## Documentation complète

| Document | Contenu |
| --- | --- |
| **[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)** | Architecture Kotlin/Compose, flux UDF, moteur pur, audio PCM, haptique, persistance et CI/CD |
| **[docs/GAMEPLAY.md](docs/GAMEPLAY.md)** | Règles détaillées des 7 modes, formules de combos/Fièvre, pouvoirs et liste des 18 trophées |
| **[docs/DESIGN_SYSTEM.md](docs/DESIGN_SYSTEM.md)** | Tokens colorimétriques des 5 mondes, filigranes Okabe-Ito, physique d'animation et effets VFX |
| **[docs/INSTALL_OBTAINIUM.md](docs/INSTALL_OBTAINIUM.md)** | Installation en 1 clic via Obtainium, schéma JSON, QR code et vérification de signature |
| **[docs/PLAY_STORE_RELEASE.md](docs/PLAY_STORE_RELEASE.md)** | Pipeline signé `.aab`, Play App Signing, gestion sécurisée du keystore et checklist Google Play |
| **[CHANGELOG.md](CHANGELOG.md)** | Historique complet des versions |
| **[CONTRIBUTING.md](CONTRIBUTING.md)** | Guide de contribution, conventions de code et tests |
| **[SECURITY.md](SECURITY.md)** | Sécurité, empreintes officielles, vie privée 100 % hors-ligne et signalement de faille |

---

## Licence

Distribué sous licence **[MIT](LICENSE)** — Copyright © 2026 `hdg-agent`.
