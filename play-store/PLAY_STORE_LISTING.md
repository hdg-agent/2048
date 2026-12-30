# Fiche complète Google Play Store — PRISMA 2048

Guide de publication clé en main pour **PRISMA 2048** (`com.hdgagent.prisma2048`, version `2.0.0`, `versionCode = 4`).
Tous les textes respectent strictement les limites de caractères de la **Google Play Console** et tous les visuels sont exportés aux dimensions exactes en PNG 24 bits (RGB sans transparence).

---

## 1. Informations générales de l'application

| Champ Play Console | Valeur à renseigner |
| --- | --- |
| **Nom de l'application** | `PRISMA 2048` (`11 / 30` caractères) |
| **ID de package (`applicationId`)** | `com.hdgagent.prisma2048` |
| **Version actuelle** | `2.0.0` (`versionCode = 4`) |
| **Type** | Jeu (`Game`) |
| **Catégorie** | **Réflexion** (`Puzzle`) |
| **Modèle économique** | **Gratuit** (aucun achat intégré, aucune publicité) |
| **Langue par défaut recommandée** | Français (`fr-FR`) + traduction Anglais (`en-US`) |
| **Compatibilité Android** | `minSdk 24` (Android 7.0+) → `targetSdk 35` (Android 15) |
| **Permissions Android** | `android.permission.VIBRATE` uniquement (**pas** de permission `INTERNET`) |
| **URL Politique de confidentialité** | `https://hdg-agent.github.io/2048/privacy.html` |
| **Site web** | `https://hdg-agent.github.io/2048/` |
| **Code source / Support** | `https://github.com/hdg-agent/2048/issues` |
| **Balises (Tags) recommandées (5 max)** | `Réflexion` (`Puzzle`), `Logique` (`Logic`), `Hors connexion` (`Offline`), `Solo` (`Single player`), `Minimaliste` (`Stylized`) |

---

## 2. Fiche Store — Français (`fr-FR`)

Les fichiers bruts compatibles **Fastlane Supply** se trouvent dans [`play-store/metadata/fr-FR/`](./metadata/fr-FR/).

### Titre (`11 / 30` caractères)

```text
PRISMA 2048
```

### Brève description (`77 / 80` caractères)

```text
2048 vivant : 5 mondes illustrés, compagnon Lumi, combos et 100 % hors-ligne.
```

### Description complète (`2444 / 4000` caractères)

```text
Redécouvrez le 2048 dans un écrin lumineux, tactile et plein de charme.

PRISMA 2048 réinvente le puzzle mythique avec des paysages vectoriels vivants, des tuiles 3D en céramique émaillée, une musique harmonique générée en direct et « Lumi », votre petit compagnon prisme qui réagit à chacun de vos coups.

✨ UN JEU VIVANT AVEC UNE VRAIE PERSONNALITÉ
• Compagnon Lumi : il suit vos glissements du regard, sourit à chaque fusion, s’illumine d’étoiles en Mode Prisme, s’inquiète quand la grille se resserre et célèbre votre 2048 couronné. Touchez-le pour le faire tournoyer !
• 5 mondes illustrés & animés : Soleil Corail (arches méditerranéennes), Aurore Boréale (aurores ondulantes sur fjords), Kyoto Sakura (torii et pétales flottants), Néon Arcade (soleil rétro) et Haut Contraste (palette Okabe-Ito daltonien-compatible + motifs géométriques).
• Tuiles-artefacts 3D : 11 motifs évolutifs de 2 à 2048+, animations élastiques à 120 Hz, éclats de particules, ondes de choc et rebond élastique sur coup bloqué.

🎮 7 MODES POUR NE JAMAIS SE LASSER
• Prisma (4×4) : l’expérience signature avec combos jusqu’à ×3, Mode Prisme ×2 et pouvoirs tactiques.
• Défi du Jour : la même grille déterministe chaque jour pour tous les joueurs, avec suivi de série.
• Blitz 2 min : course contre la montre où chaque fusion rapporte de précieuses secondes bonus.
• Givre (4×4) : des tuiles gelées verrouillent le plateau — fusionnez à côté pour les dégeler.
• Classique (4×4) : le 2048 pur et authentique, sans pouvoirs.
• Mini 3×3 & Méga 5×5 : format sprint ultra-nerveux ou grand plateau taillé pour 4096 et 8192.

⚡ COMBOS, MODE PRISME & POUVOIRS ÉQUILIBRÉS
Enchaînez les fusions pour grimper le multiplicateur jusqu’à ×3 et déclencher 5 coups en points doublés. Cumulez l’énergie Prisme à la sueur de vos fusions pour utiliser 3 retours tactiques, Échanger deux tuiles (60) ou pulvériser tous les « 2 » avec Éclair (85).

🏆 COLLECTION & SENSATIONS SUR-MESURE
• 18 médailles émaillées à débloquer et étagère de vos plus hautes tuiles forgées.
• Synthétiseur audio pentatonique 100 % procédural (zéro boucle répétitive) et retours haptiques gradués.
• Interface bilingue Français / Anglais et mode Mouvements réduits pour un confort visuel total.

🔒 100 % HORS-LIGNE · ZÉRO PUB · ZÉRO TRACEUR
Aucune connexion Internet requise (la permission réseau n’est même pas demandée), aucun compte, aucune publicité et aucun achat intégré. Jouez partout, l’esprit libre.
```

### Notes de version `v2.0.0` (`versionCode = 4`, `480 / 500` caractères)

```text
• 5 paysages illustrés animés en arrière-plan et en cartes postales dans le Studio d'univers.
• Nouveau compagnon prisme « Lumi » qui suit vos coups, célèbre vos fusions et réagit au toucher.
• Nouvelle police géométrique Fredoka et 11 motifs de tuiles 3D évolutifs.
• Interfaces repensées : galerie de modes illustrée, vitrine de 18 médailles émaillées, dock flottant épuré.
• Économie Prisme rééquilibrée (départ à 0, 3 retours, Échange 60, Éclair 85) et rebond sur coup bloqué.
```

---

## 3. Store Listing — English (`en-US`)

Raw Fastlane-compatible files live in [`play-store/metadata/en-US/`](./metadata/en-US/).

### Title (`11 / 30` chars)

```text
PRISMA 2048
```

### Short description (`72 / 80` chars)

```text
Vibrant 2048: 5 living worlds, Lumi companion, 3× combos & 100% offline.
```

### Full description (`2233 / 4000` chars)

```text
Rediscover 2048 in a vibrant, tactile, handcrafted puzzle experience.

PRISMA 2048 elevates the classic number puzzle with animated vector landscapes, sculpted 3D glazed ceramic tiles, a live procedural pentatonic synth, and “Lumi”—your expressive floating prism companion who reacts to every swipe.

✨ A LIVING GAME FULL OF CHARM
• Lumi Companion: glances in your swipe direction, smiles on merges, gets starry golden eyes in Prism Fever, sweats nervously when space runs low, and wears a tiny crown at 2048. Tap Lumi for a sparkling twirl!
• 5 Living Illustrated Worlds: Coral Sun (sunlit terracotta arches), Aurora Glass (flowing northern lights over snowy fjords), Kyoto Sakura (vermilion torii & tumbling cherry blossoms), Neon Arcade (retro synthwave horizon), and High Contrast (colorblind-safe Okabe-Ito palette + distinct geometric tile patterns).
• Heirloom 3D Tiles: 11 evolving tier motifs from 2 to 2048+, silky 120Hz spring physics, particle bursts, shockwaves, and playful wall-bump recoil.

🎮 7 GAME MODES FOR ENDLESS REPLAYABILITY
• Prisma (4×4): flagship mode with up to 3× combos, 2× Prism Fever, and tactical skills.
• Daily Challenge: the exact same seeded board every day worldwide, with streak tracking.
• Blitz 2 Min: fast-paced arcade rush where every merge adds bonus seconds.
• Frost (4×4): ice-locked tiles thaw when you merge right next to them.
• Classic (4×4): pure, unmodified 2048.
• Mini 3×3 & Mega 5×5: ultra-tight sprints or expansive boards built for 4096 and 8192.

⚡ BALANCED COMBOS, FEVER & TACTICAL SKILLS
Chain consecutive merges to climb up to a 3× combo multiplier and unleash 5 moves of double-score Prism Fever. Earn Prism Energy through skillful merges to unlock Undo (3 charges), Swap any two tiles (60), or Zap all 2-tiles off the board (85).

🏆 COLLECTIBLE MEDALS & TAILORED SENSORY POLISH
• 18 enameled collectible medals + a showcase shelf of your highest forged tiles.
• Pure procedural pentatonic chime synthesizer + tiered Android haptics.
• Instant French / English toggle and Reduced Motion accessibility mode.

🔒 100% OFFLINE · ZERO ADS · ZERO TRACKERS
No internet permission requested, no accounts, no ads, and no in-app purchases. Play anywhere with complete peace of mind.
```

### Release notes `v2.0.0` (`versionCode = 4`, `471 / 500` chars)

```text
• 5 animated illustrated scenic worlds & living postcard previews in Theme Studio.
• Meet Lumi, your expressive prism companion who tracks swipes, celebrates merges, and giggles on tap.
• Bundled Fredoka geometric typography & 11 evolving 3D heirloom tile motifs.
• Boutique UI overhaul: illustrated 2-column Mode Gallery, 18-medal Trophy Cabinet, sculpted floating Pill Dock.
• Rebalanced Prism economy (start at 0, 3 Undos, Swap 60, Zap 85) & tactile blocked-wall bump.
```

---

## 4. Kit graphique prêt à téléverser (`play-store/assets/`)

Tous les visuels respectent les spécifications Google Play Console (PNG 24 bits RGB, zéro transparence, poids très inférieur aux plafonds autorisés).

| Emplacement Play Console | Fichier | Dimensions | Poids | Limite Google Play |
| --- | --- | --- | --- | --- |
| **Icône de l'application** | [`play-store/assets/icon-512x512.png`](./assets/icon-512x512.png) | `512 × 512 px` | `121.9 KB` | `512 × 512 px`, ≤ 1 Mo |
| **Image de présentation (FR)** | [`play-store/assets/feature-graphic-fr-1024x500.png`](./assets/feature-graphic-fr-1024x500.png) | `1024 × 500 px` | `243.0 KB` | `1024 × 500 px`, ≤ 15 Mo |
| **Feature Graphic (EN)** | [`play-store/assets/feature-graphic-en-1024x500.png`](./assets/feature-graphic-en-1024x500.png) | `1024 × 500 px` | `240.6 KB` | `1024 × 500 px`, ≤ 15 Mo |
| **Capture Téléphone #1** — Soleil Corail & Lumi | [`play-store/assets/screenshots/01-soleil-corail-gameplay.png`](./assets/screenshots/01-soleil-corail-gameplay.png) | `1080 × 1920 px` | `712.0 KB` | 9:16, 2–8 captures, ≤ 8 Mo |
| **Capture Téléphone #2** — Aurore Boréale & Mode Prisme | [`play-store/assets/screenshots/02-aurore-fever-mode.png`](./assets/screenshots/02-aurore-fever-mode.png) | `1080 × 1920 px` | `672.6 KB` | 9:16, ≤ 8 Mo |
| **Capture Téléphone #3** — 5 univers cartes postales | [`play-store/assets/screenshots/03-univers-cartes-postales.png`](./assets/screenshots/03-univers-cartes-postales.png) | `1080 × 1920 px` | `519.1 KB` | 9:16, ≤ 8 Mo |
| **Capture Téléphone #4** — 7 modes de jeu | [`play-store/assets/screenshots/04-modes-de-jeu.png`](./assets/screenshots/04-modes-de-jeu.png) | `1080 × 1920 px` | `530.6 KB` | 9:16, ≤ 8 Mo |
| **Capture Téléphone #5** — Vitrine de 18 médailles | [`play-store/assets/screenshots/05-vitrine-medailles.png`](./assets/screenshots/05-vitrine-medailles.png) | `1080 × 1920 px` | `632.1 KB` | 9:16, ≤ 8 Mo |
| **Capture Téléphone #6** — Victoire 2048 & 100 % hors-ligne | [`play-store/assets/screenshots/06-supernova-hors-ligne.png`](./assets/screenshots/06-supernova-hors-ligne.png) | `1080 × 1920 px` | `342.3 KB` | 9:16, ≤ 8 Mo |
| **Capture Tablette 10" (Paysage)** | [`play-store/assets/screenshots/07-tablette-paysage.png`](./assets/screenshots/07-tablette-paysage.png) | `1920 × 1200 px` | `740.4 KB` | 16:10, 1080–7680 px, ≤ 8 Mo |

> **Astuce Play Console** : vous pouvez aussi réutiliser `07-tablette-paysage.png` dans l'onglet **Tablette 7 pouces** et **Chromebook** si vous souhaitez optimiser la présentation grand écran.

---

## 5. Réponses prêtes à cocher pour les questionnaires Play Console

### A. Contenu de l'application — Politique de confidentialité
- **URL** : `https://hdg-agent.github.io/2048/privacy.html` (hébergée en HTTPS sur GitHub Pages, bilingue FR/EN, accessible sans authentification).

### B. Accès à l'application
- **Toutes les fonctionnalités sont accessibles sans restriction particulière** : **Oui** (aucune connexion, aucun compte, aucun paywall).

### C. Annonces (Publicités)
- **Mon application contient des annonces** : **Non**.

### D. Classification du contenu (IARC)
- **Catégorie** : Jeu (`Game`)
- **Violence, peur, sexe, jeux d'argent, drogues, langage grossier** : **Non** à toutes les questions.
- **Interactions entre utilisateurs, partage de localisation, achats numériques** : **Non**.
- **Résultat attendu** : **PEGI 3** / **ESRB Everyone (E)** / **USK 0** / **IARC 3+**.

### E. Public cible et contenu
- **Tranche d'âge recommandée** : **9-12 ans, 13-15 ans, 16-17 ans et 18 ans et plus** (ou « 13 ans et plus » si vous ne souhaitez pas activer le contrôle renforcé *Conçu pour la famille*).
  - *Note* : le jeu convient techniquement à tous les âges et ne collecte aucune donnée, mais sélectionner uniquement « 13+ » évite le délai de revue supplémentaire du programme *Families Policy* sauf si vous ciblez explicitement les jeunes enfants.
- **L'application est-elle susceptible d'attirer involontairement les enfants ?** : répondre honnêtement selon votre choix ci-dessus (si vous cochez tous les âges incluant <13 ans, l'application respecte déjà 100 % la politique Famille : zéro pub, zéro SDK tiers, zéro collecte).

### F. Sécurité des données (Data Safety)
- **Votre application collecte-t-elle ou partage-t-elle l'un des types de données utilisateur requis ?** : **Non**.
- Justification technique vérifiable dans [`AndroidManifest.xml`](../android/app/src/main/AndroidManifest.xml) : la permission `android.permission.INTERNET` est absente et aucune bibliothèque d'analytique ou de crash reporting n'est présente dans [`build.gradle.kts`](../android/app/build.gradle.kts).

### G. Applications d'actualités / Gouvernement / Santé / Finance
- **Non** à chacune de ces déclarations.

### H. ID publicitaire (`Advertising ID`)
- **Votre application utilise-t-elle l'ID publicitaire ?** : **Non** (aucune permission `AD_ID` dans le manifeste fusionné).

---

## 6. Mise en ligne du fichier `.aab` & Signature Play App Signing

1. **Téléchargez le bundle signé** depuis la release GitHub `v2.0.0` :
   - [PRISMA 2048 v2.0.0 — GitHub Release](https://github.com/hdg-agent/2048/releases/tag/v2.0.0)
   - Fichier à envoyer dans Play Console : **`prisma-2048-v2.0.0-playstore.aab`** (`2.77 MiB`, `versionCode = 4`, `targetSdk = 35`, `jar verified.`).
2. **Play App Signing** (obligatoire pour les nouvelles apps Google Play) :
   - Dans **Version → Configuration → Signature d'application Play**, choisissez l'option recommandée **« Laisser Google gérer et protéger la clé de signature de votre application »**.
   - Votre keystore actuel (`ANDROID_KEYSTORE_BASE64`, SHA-256 public `050d50e166ab61bf00c9b4bc6bc07ad5272a6870aef29cdad9c312fd4fed1f4e`) sert automatiquement de **clé d'importation (Upload Key)** pour tous vos prochains `.aab` générés par GitHub Actions (`release.yml`).
   - Les builds GitHub / Obtainium (`.apk`) restent signés directement par cette même clé sans rien changer à votre pipeline.
3. **Parcours de publication recommandé** :
   - Créez d'abord une version en **Test interne** (ou **Test fermé** si compte développeur personnel créé après nov. 2023 : 12 testeurs inscrits pendant 14 jours requis avant la mise en production).
   - Importez `prisma-2048-v2.0.0-playstore.aab`, collez les notes de version FR (`<fr-FR>`) et EN (`<en-US>`), puis soumettez pour examen.
