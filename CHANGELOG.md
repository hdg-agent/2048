# Changelog

Toutes les modifications notables de **PRISMA 2048** sont documentées dans ce fichier.
Le format suit [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/) et le projet adhère au [Gestionnaire sémantique de versions (SemVer)](https://semver.org/lang/fr/).

---

## [2.0.1] — 2026-12-30

### Modifié / Changed
- **Migration Android 16 (API 36)** : passage à `compileSdk = 36`, `targetSdk = 36` et Android Gradle Plugin `8.9.1` (`versionCode = 5`) afin de respecter la nouvelle exigence Google Play (API 36 minimum).
- **Contrôle CI & Release API 36** : vérification automatique `targetSdkVersion >= 36` via `aapt2 dump badging` dans `.github/workflows/ci.yml` et `.github/workflows/release.yml`.
- **Fiche Play Store & Politique de confidentialité** : kit complet FR/EN (`play-store/`), visuels HD (`512×512`, bannières `1024×500`, 7 captures) et page HTTPS hébergée (`site/privacy.html`).

---

## [2.0.0] — 2026-12-29

### Ajouté & Transformé / Added & Elevated
- **Mondes panoramiques vivants (*Living Scenic Worlds*)** : chaque monde chromatique s'habille d'un paysage vectoriel illustré et animé en arrière-plan (`WorldScenery.kt`) — *Soleil Corail* (rayons dorés, collines terre cuite & villa méditerranéenne), *Aurore Boréale* (rideaux d'aurores, sommets enneigés & fjord miroir), *Kyoto Sakura* (soleil levant, montagnes brumeuses, torii vermillon & pétales de cerisier), *Néon Arcade* (soleil rétro tranché, crêtes obsidienne & grille perspective) et *Contraste Élevé* (composition cinétique suisse Bauhaus ultra-lisible) — réactif à la Fièvre Prisme et respectueux de *Mouvement réduit*.
- **Lumi, compagnon Prisme expressif (`PrismCompanion.kt`)** : un cristal hexagonal vivant dans le bandeau supérieur doté de 7 expressions (*calme*, *ravi*, *enthousiaste*, *Fièvre étoilée*, *inquiet*, *victoire couronnée*, *partie terminée*), regard réactif à la direction du glissement, clignement naturel et pirouette cristalline étincelante au toucher.
- **Typographie d'affichage sur mesure (`res/font/fredoka_*.ttf`)** : police géométrique **Fredoka** (licence SIL OFL 1.1, 4 graisses statiques embarquées localement) pour les chiffres des tuiles, scores et titres — 100 % hors-ligne.
- **Tuiles artisanales « héritage » (`GameBoard.kt`)** : 11 emblèmes de palier distincts (`2` à `2048+`), biseaux lumineux, rebond élastique de paroi bloquée (`±7 dp`), impulsion *squash-and-stretch* directionnelle et éclats stellaires `128/256/512/1024`.
- **Galerie de modes illustrée (`SheetsAndModals.kt`)** : carte héroïque dédiée au *Défi Quotidien* et grille illustrée 2 colonnes pour les 7 modes de jeu.
- **Studio de thèmes en cartes postales** : aperçus panoramiques miniatures des 5 mondes vivants dans l'app Android et sur le site vitrine.
- **Cabinet de médailles de collection** : frise de paliers forgés `64..4096` et 18 médailles émaillées uniques (`AchievementMedalIcon`).
- **Audio & Haptique tactiles ludiques (`PrismaSoundEngine.kt`, `PrismaHaptics.kt`, `GameViewModel.kt`)** :
  - *Choc de paroi doux* (`synthesizeBlockedBump` / `onBlockedBump`) : un *blop* céramique chaud (~55 ms, 145 → 95 Hz) accompagné du rebond élastique du plateau et d'une micro-impulsion haptique lorsqu'un glissement ne déplace aucune tuile.
  - *Gazouillis cristallin de Lumi* (`synthesizeCompanionChirp` / `onCompanionTap`) : carillon ascendant 2 notes `Mi6 → La6` + double-tic haptique joyeux au tap sur Lumi.
- **Site vitrine GitHub Pages v2.0.0 (`site/`)** : démo Web enrichie du compagnon Lumi réactif et cliquable, rebond de paroi sonore, horizons panoramiques des 5 mondes, cartes postales thématiques et parité bilingue FR/EN complète.

---

## [1.1.0] — 2026-12-29

### Amélioré / Changed
- **Interface épurée & lisible (`GameHud.kt`, `GameScreen.kt`, `PrismaStrings.kt`)** :
  - Barre supérieure condensée sur une ligne (cristal PRISMA + sélecteur de mode unique + 3 boutons icônes *Univers*, *Trophées*, *Réglages* — suppression du bouton *Modes* en doublon et du texte superflu).
  - Bandeau de score allégé (score chiffré pur + icône Couronne dorée pour le record, badges contextuels affichés uniquement quand actifs — zéro texte `SCORE` / `RECORD` / `COUPS`).
  - Jauge *Prisme / Fièvre* réduite à un ruban cristallin silencieux de `8 dp` au repos qui s'illumine en `×2` à l'activation.
  - Dock de pouvoirs 100 % iconique : 4 médaillons circulaires sculptés avec anneau radial de charge (zéro texte sous les boutons) et plateau de jeu agrandi.
  - Micro-textes raccourcis dans tous les panneaux (*Modes*, *Univers*, *Réglages*, *Guide*).
- **Économie Prisme rééquilibrée (`GameEngine.kt`, `site/game-demo.js`)** :
  - Départ à `0 / 100` d'énergie Prisme et `3` charges *Annuler* (au lieu de `40` et `5`).
  - Coûts tactiques rehaussés : *Échanger* à `60` et *Éclair 2* à `85`.
  - Gain progressif récompensant les vraies fusions et gros paliers (`4` → +1, `8` → +2, `16` → +3, `32` → +5, `64` → +7, `128` → +10, `256` → +14, `512+` → +18, bonus combo à partir de ×3) et montée en Fièvre plus progressive.
- **Identité visuelle, icônes & modèles 3D (`PrismaIcons.kt`, `GameBoard.kt`, `VfxOverlay.kt`)** :
  - Refonte complète des icônes en style duotone/cristal facetté (nouveaux *Prisme 6 facettes*, *Gemme Prisme*, *Couronne*, *Nuancier 3 cartes*, *Calice doré*, *Flèche chrono*, *Arcs de téléportation*, *Éclair facetté*).
  - Tuiles 3D en céramique émaillée avec tranche inférieure sculptée, reflets bombés, ombres incrustées et ornements évolutifs par palier (`2/4` points discrets, `8/16` éclat diagonal, `32/64` facettes laque, `128/256` aura & angles dorés, `512/1024` octogone taillé, `2048+` prisme irisé étoilé).
  - Plateau sculpté à puits creusés avec micro-gemmes d'angle et poussières de prisme flottantes en arrière-plan.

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
