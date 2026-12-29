# Changelog

Toutes les modifications notables de **PRISMA 2048** sont documentées dans ce fichier.
Le format suit [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/) et le projet adhère au [Gestionnaire sémantique de versions (SemVer)](https://semver.org/lang/fr/).

---

## [1.0.1] — 2026-12-29

### Corrigé / Fixed
- **Activité de lancement Android (`AndroidManifest.xml`)** : correction de la catégorie d'intent `android.intent.category.CATEGORY_LAUNCHER` en `android.intent.category.LAUNCHER`, permettant l'apparition immédiate de l'icône **PRISMA 2048** dans le lanceur Android et l'activation du bouton **Ouvrir** après installation.
- **Sécurité rendu Canvas (`VfxOverlay.kt`)** : garde-fous contre les rayons nuls dans `Brush.radialGradient` lors des premières passes de mise en page ou du redimensionnement multi-fenêtre.
- **Règles R8 (`proguard-rules.pro`)** : conservation explicite des classes `AndroidViewModel` et de leur constructeur `(Application)`.
- **CI / Release (`ci.yml`, `release.yml`)** : ajout d'une vérification automatique `aapt2 dump badging` validant que `com.hdgagent.prisma2048.MainActivity` est bien déclarée comme `launchable-activity`.

---

## [1.0.0] — 2026-12-29

### Ajouté / Added

#### Application Android native (`com.hdgagent.prisma2048`)
- **Moteur de jeu déterministe (`GameEngine`)** : glissements fluides 4 directions, règle de fusion unique par coup, suivi précis des positions précédentes et des tuiles fusionnées pour les animations, détection fiable de fin de partie (y compris avec tuiles gelées).
- **7 modes de jeu** :
  - **Prisme** (4×4 avec combos, Fièvre et pouvoirs)
  - **Classique** (4×4 pur sans pouvoirs)
  - **Défi Quotidien** (graine déterministe UTC `YYYY-MM-DD` identique pour tous les joueurs)
  - **Blitz 2 min** (compte à rebours 120 s avec bonus de temps sur fusions, plafonné à 180 s)
  - **Méga 5×5** (grille élargie 5×5)
  - **Mini 3×3** (grille compacte haute intensité)
  - **Blocs de Glace** (apparition périodique de tuiles gelées à dégeler par fusion adjacente pour un bonus de points et d'énergie)
- **Systèmes avancés** : multiplicateur de combos (jusqu'à ×3,0), jauge **Mode Fièvre Prisme** (5 coups à score ×2), énergie Prisme (0–100) et 3 pouvoirs (**Annuler** 5 charges / historique 5 coups, **Échanger** 30 énergie, **Zap 2** 45 énergie).
- **5 mondes chromatiques** (`PrismaThemes`) : *Soleil Corail* (défaut), *Aurore Boréale*, *Kyoto Sakura*, *Néon Arcade* et *Contraste Élevé* (palette Okabe-Ito + 10 filigranes géométriques vectoriels).
- **Moteur VFX Canvas 60/120 fps** (`PrismaVfxEngine` & `VfxOverlay`) : particules facettées, ondes de choc simples/doubles/prismatiques, popups de score et combo, micro-secousses amorties, halo ambiant réactif, bordure Fièvre arc-en-ciel, supernova 2048 et mode **Mouvement réduit**.
- **Synthétiseur audio procédural** (`PrismaWaveSynth` / `PrismaSoundEngine`) : synthèse PCM 44,1 kHz en Kotlin pur sur gamme pentatonique Do majeur (C5–C7), zéro fichier audio externe.
- **Retour haptique progressif** (`PrismaHaptics`) : support API 24–35 avec primitives `VibrationEffect.Composition` sur Android 11+.
- **18 trophées**, statistiques persistantes par mode, série quotidienne, interface bilingue **Français / Anglais**, icône adaptative vectorielle + icône monochrome Material You.
- **Confidentialité absolue** : aucune permission `INTERNET`, zéro tracker, zéro publicité.

#### Site Vitrine GitHub Pages (`site/`)
- Déploiement statique gratuit sur `https://hdg-agent.github.io/2048/`.
- Démo interactive jouable en direct (clavier, tactile, souris, combos, Fièvre, pouvoirs, Canvas VFX, synthétiseur Web Audio API, sélecteur des 5 mondes).
- Hub de téléchargement dynamique (APK signé, AAB Play Store, `SHA256SUMS.txt`), lien profond Obtainium 1 clic et générateur de QR codes 100 % hors-ligne en JavaScript pur.
- Interface bilingue FR/EN et portail de documentation intégré.

#### DevOps, Signature & Distribution
- Workflow **CI** (`.github/workflows/ci.yml`) : tests unitaires JUnit, Android Lint, build debug, vérification syntaxique JS, validation `obtainium.json` et garde-fou anti-secrets / anti-permission `INTERNET`.
- Workflow **GitHub Pages** (`.github/workflows/pages.yml`) : publication automatique du dossier `site/`.
- Workflow **Release signée** (`.github/workflows/release.yml`) : build signé RSA 4096 bits, vérification `apksigner` + `jarsigner`, génération de `SHA256SUMS.txt` et publication directe vers GitHub Releases (`.apk`, `.aab`, checksums).
- Configuration **Obtainium** officielle (`obtainium.json` et `site/obtainium.json`).
