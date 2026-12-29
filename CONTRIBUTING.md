# Contribuer à PRISMA 2048 / Contributing Guide

Merci de votre intérêt pour **PRISMA 2048** ! Ce guide explique comment configurer votre environnement local, respecter l'architecture du projet et proposer des contributions propres et vérifiées.

---

## 1. Environnement de développement

### Prérequis
- **JDK 21** (compilation Kotlin/Android configurée pour cibler Java 17 bytecode)
- **Android SDK** : `compileSdk = 35`, `targetSdk = 35`, `minSdk = 24`, `build-tools 35.0.0`
- **Node.js 22+** (validation syntaxique de la démo web dans `site/`)
- **Python 3.10+** (validation JSON / scripts auxiliaires)

### Cloner et vérifier le projet

```bash
git clone https://github.com/hdg-agent/2048.git
cd 2048

# 1. Tests unitaires + Lint + APK Debug
cd android
./gradlew testDebugUnitTest lintDebug assembleDebug

# 2. Validation du site statique et de la configuration Obtainium
cd ..
for f in site/*.js; do node --check "$f"; done
python3 -c 'import json; assert json.load(open("obtainium.json")) == json.load(open("site/obtainium.json"))'
```

Pour prévisualiser le site vitrine localement :
```bash
python3 -m http.server 8080 --directory site
```

---

## 2. Structure du dépôt

```text
2048/
├── android/                   # Application Android native (Kotlin + Jetpack Compose)
│   └── app/src/
│       ├── main/java/com/hdgagent/prisma2048/
│       │   ├── model/         # Modèles immuables (GameModels.kt)
│       │   ├── engine/        # Moteur 2048 pur & déterministe (GameEngine.kt)
│       │   ├── data/          # Persistance SharedPreferences + org.json
│       │   ├── audio/         # Synthétiseur PCM procédural (PrismaWaveSynth)
│       │   ├── haptics/       # Retour haptique API 24–35
│       │   ├── viewmodel/     # GameViewModel (StateFlow + timer Blitz)
│       │   └── ui/            # Thèmes, VFX Canvas, composants, écrans, i18n FR/EN
│       └── test/              # Tests unitaires JUnit 4 (JVM)
├── site/                      # Site vitrine GitHub Pages (HTML5 / CSS / Vanilla JS)
├── docs/                      # Documentation technique et guides utilisateur
├── .github/workflows/         # CI, Pages et Release signée (free-tier GitHub Actions)
└── obtainium.json             # Configuration canonique Obtainium
```

---

## 3. Règles d'or du projet

1. **Vie privée stricte (100 % hors-ligne)** :
   - Ne jamais ajouter `android.permission.INTERNET` ni aucun SDK d'analytics, de crash reporting tiers ou de publicité dans `android/`. La CI bloque automatiquement toute PR ajoutant la permission `INTERNET`.
2. **Moteur pur et testable** :
   - Toute logique de jeu appartient à `engine/GameEngine.kt` sans dépendance aux APIs Android UI. Chaque nouvelle mécanique doit être couverte par un test unitaire dans `android/app/src/test/`.
3. **Bilinguisme FR / EN & Accessibilité** :
   - Toute chaîne visible ajoutée dans l'application Android doit être traduite en français **et** en anglais dans `ui/i18n/PrismaStrings.kt` (et dans `site/app.js` pour le site web).
   - Respecter l'option `reducedMotion` pour toute nouvelle animation ou secousse d'écran, ainsi que les contrastes WCAG sur les 5 thèmes (en particulier `HIGH_CONTRAST`).
4. **Hygiène GitHub Free Tier** :
   - Ne pas introduire de binaires volumineux, de fichiers audio/vidéo lourds ou de Git LFS. L'audio est synthétisé en code et les icônes sont vectorielles.
   - Ne **jamais** commiter de keystore (`*.jks`, `*.keystore`, `keystore.properties`, `*.env`).
5. **Synchronisation Obtainium** :
   - Si vous modifiez `obtainium.json`, maintenez `site/obtainium.json` strictement identique (vérifié automatiquement en CI).

---

## 4. Conventions de commits et Pull Requests

- Utilisez des messages de commit clairs au format [Conventional Commits](https://www.conventionalcommits.org/) (`feat:`, `fix:`, `docs:`, `test:`, `ci:`, `refactor:`).
- Créez une branche dédiée depuis `main` (`feat/ma-fonctionnalite`, `fix/mon-correctif`).
- Avant d'ouvrir une PR, vérifiez que :
  - `./gradlew testDebugUnitTest lintDebug assembleDebug` réussit sans erreur ;
  - `node --check site/*.js` réussit ;
  - la documentation dans `docs/` et `README.md` reste alignée avec vos changements.

---

## 5. Signaler un bug ou proposer une idée

Ouvrez une [GitHub Issue](https://github.com/hdg-agent/2048/issues) en précisant :
- la version de PRISMA 2048 (ex. `v1.0.0`),
- le modèle d'appareil et la version Android (ou le navigateur pour la démo web),
- les étapes exactes pour reproduire le problème.
