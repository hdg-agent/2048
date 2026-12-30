/**
 * PRISMA 2048 — Site Application Controller
 * Bilingual FR/EN engine, 5-World live theme orchestration, GitHub Releases API loader,
 * Obtainium 1-click deep link & JSON copy, offline QR station, accessible docs tabs.
 */
(function () {
  'use strict';

  const REPO_OWNER = 'hdg-agent';
  const REPO_NAME = '2048';
  const REPO_URL = `https://github.com/${REPO_OWNER}/${REPO_NAME}`;
  const LATEST_RELEASE_API = `https://api.github.com/repos/${REPO_OWNER}/${REPO_NAME}/releases/latest`;
  const FALLBACK_TAG = 'v2.0.1';

  // Canonical Obtainium configuration — mirrored byte-for-byte with /obtainium.json & site/obtainium.json
  const OBTAINIUM_CONFIG = {
    id: 'com.hdgagent.prisma2048',
    url: REPO_URL,
    author: REPO_OWNER,
    name: 'PRISMA 2048',
    preferredApkIndex: 0,
    additionalSettings: JSON.stringify({
      includePrereleases: false,
      fallbackToOlderReleases: true,
      verifyLatestTag: false,
      versionDetection: true,
      apkFilterRegEx: 'prisma-2048-.*-universal-release\\.apk$',
      invertAPKFilter: false,
      autoApkFilterByArch: false,
      appName: 'PRISMA 2048'
    }),
    overrideSource: 'GitHub'
  };

  const OBTAINIUM_JSON_PRETTY = JSON.stringify(OBTAINIUM_CONFIG, null, 2);
  const OBTAINIUM_DEEP_LINK = 'obtainium://app/' + encodeURIComponent(JSON.stringify(OBTAINIUM_CONFIG));
  const OBTAINIUM_REDIRECT_URL = 'https://apps.obtainium.imranr.dev/redirect?r=' + OBTAINIUM_DEEP_LINK;

  const THEME_META_COLORS = {
    'coral-sun': '#FBF4EC',
    'aurora-glass': '#071824',
    'kyoto-sakura': '#FBF6F2',
    'neon-arcade': '#0D1117',
    'high-contrast': '#FFFFFF'
  };

  const I18N = {
    fr: {
      pageTitle: 'PRISMA 2048 — Le jeu 2048 tactile pour Android',
      pageDesc: 'PRISMA 2048 réinvente le 2048 sur Android natif (Kotlin & Jetpack Compose) : 7 modes de jeu, 5 mondes panoramiques vivants, compagnon Lumi, Mode Fièvre, audio synthétisé et 0 traceur.',
      skipToContent: 'Aller au contenu principal',
      navPlay: 'Jouer',
      navDownload: 'Télécharger',
      navWorlds: 'Mondes',
      navModes: 'Modes',
      navDocs: 'Documentation',
      heroKicker: 'Android Natif v2.0 · Kotlin & Jetpack Compose',
      heroTitle: 'Le 2048 tactile, lumineux et réinventé.',
      heroLead: 'Enchaînez les combos sous le regard malicieux de Lumi, explorez cinq mondes panoramiques vivants, déclenchez le Mode Prisme ×2 et ressentez chaque fusion grâce à une synthèse audio pentatonique et des particules 120 Hz. Sans publicité, sans traceur, 100 % hors-ligne.',
      ctaDownloadApk: 'Télécharger l’APK signé',
      ctaObtainium: 'Installer via Obtainium',
      heroQrLink: 'QR codes & Play Store (.aab)',
      heroReleasesLink: 'Notes de version GitHub',
      specCompatLabel: 'Android',
      specContentLabel: 'Modes & Mondes',
      specContentVal: '7 modes · 5 mondes',
      specPrivacyLabel: 'Confidentialité',
      specPrivacyVal: '0 traceur · MIT',
      heroControlHint: 'Jouez en direct ci-contre : glissez au doigt/souris, touchez Lumi ou utilisez',
      demoModeTag: 'Prisme 4×4',
      demoNewAria: 'Nouvelle partie',
      demoScoreLabel: 'Score',
      demoBestLabel: 'Record',
      demoContinue: 'Continuer',
      demoPlayAgain: 'Rejouer',
      demoEnergyLabel: 'Énergie Prisme',
      demoUndoBtn: 'Annuler',
      demoChargesLeft: 'rest.',
      demoSwapBtn: 'Échanger',
      demoZapBtn: 'Éclair 2',
      themeCoralShort: 'Corail',
      themeAuroraShort: 'Aurore',
      themeKyotoShort: 'Sakura',
      themeNeonShort: 'Néon',
      themeContrastShort: 'Contraste',
      dlKicker: 'Distribution Android · Signée & Vérifiable',
      dlTitle: 'Installez PRISMA 2048 en un geste.',
      dlDesc: 'Chaque version est compilée, signée RSA-4096 et vérifiée par GitHub Actions. Choisissez l’APK direct, les mises à jour automatiques via Obtainium ou le paquet Play Store (.aab).',
      releaseDateFallback: 'Version de production',
      chApkTitle: 'APK Universel Signé (Direct)',
      chApkDesc: 'Installation immédiate sur tout téléphone ou tablette Android 7.0+ (ARM64, ARMv7, x86_64). Signé v2/v3, optimisé R8.',
      btnDownloadApk: 'Télécharger l’APK',
      btnVerifySig: 'Vérifier la signature SHA-256',
      chObtTitle: 'Obtainium — Mises à jour automatiques',
      chObtDesc: 'Recevez automatiquement chaque nouvelle version depuis GitHub Releases sans compte Google ni boutique intermédiaire.',
      btnOpenObtainium: 'Ajouter dans Obtainium',
      btnCopyObtJson: 'Copier JSON Obtainium',
      chObtFootnote: 'Filtre APK configuré :',
      chObtRedirect: 'Redirection HTTPS',
      chPlayTitle: 'Paquet Google Play Store (.aab)',
      chPlayDesc: 'Android App Bundle signé et prêt pour Google Play Console (pistes interne, fermée ou production) avec réduction R8 et ressources compressées.',
      btnDownloadAab: 'Télécharger le .aab',
      btnPlayGuide: 'Guide Play Console',
      qrTitle: 'Scanner depuis votre Android',
      qrTabApk: 'APK Direct',
      qrTabObt: 'Obtainium 1-Clic',
      qrCaptionApk: 'Scannez avec l’appareil photo Android pour télécharger directement l’APK signé.',
      qrCaptionObt: 'Scannez sur un appareil équipé d’Obtainium pour importer PRISMA 2048 en un seul geste.',
      qrMetaApk: 'QR 100 % hors-ligne · SVG vectoriel',
      qrMetaObt: 'obtainium://app/… · SVG vectoriel',
      qrCopyBtn: 'Copier le lien encodé',
      worldsKicker: 'Direction Artistique · 5 Mondes Panoramiques',
      worldsTitle: 'Chaque partie a sa propre lumière.',
      worldsDesc: 'Cliquez sur n’importe quel monde pour transformer instantanément tout le site, l’horizon illustré ainsi que la démo interactive ci-dessus.',
      wCoralName: 'Soleil Corail',
      wCoralDesc: 'Albâtre ensoleillé, céramique chaude, abricot, vermillon et or prismatique.',
      wAuroraName: 'Aurore Boréale',
      wAuroraDesc: 'Fjord ardoise profond, verre givré, menthe bioluminescente et cyan glaciaire.',
      wKyotoName: 'Kyoto Sakura',
      wKyotoDesc: 'Papier washi crème, fleur de cerisier, thé matcha, kaki et laque indigo.',
      wNeonName: 'Néon Arcade',
      wNeonDesc: 'Anthracite minuit net, vert agrume, cyan électrique et corail incandescent.',
      wContrastName: 'Contraste Élevé',
      wContrastDesc: 'Palette Okabe-Ito daltonisme + motifs géométriques gravés dans chaque tuile.',
      worldActiveBadge: '● Actif',
      modesKicker: 'Profondeur de Jeu · 7 Modes Distincts',
      modesTitle: 'Du classique pur aux tactiques prismatiques.',
      modesDesc: 'Chaque mode conserve sa propre partie en cours et son meilleur score indépendamment sur votre appareil.',
      mPrismaTitle: 'Prisme',
      mPrismaDesc: 'L’expérience signature : multiplicateurs de combos jusqu’à 3×, jauge de Fièvre ×2 et pouvoirs Annuler, Échanger et Éclair 2.',
      mClassicTitle: 'Classique',
      mClassicDesc: 'Les règles originelles intemporelles, sans pouvoirs tactiques : votre logique pure face à la grille 4×4.',
      mDailyTitle: 'Défi Quotidien',
      mDailyDesc: 'Une graine déterministe partagée chaque jour (AAAA-MM-JJ) pour comparer votre score et bâtir une série quotidienne.',
      mBlitzTitle: 'Blitz 2 min',
      mBlitzDesc: 'Course contre la montre haletante : chaque fusion ajoute des secondes bonus (+1 s à +2 s, jusqu’à 180 s max).',
      mMegaTitle: 'Méga 5×5',
      mMegaDesc: 'Vingt-cinq cases pour des combos colossaux et viser sereinement les sommets 4096, 8192 et au-delà.',
      mMiniTitle: 'Mini 3×3',
      mMiniDesc: 'Tension maximale sur neuf cases : chaque glissement compte dans des manches éclairs ultra-stratégiques.',
      mFrostTitle: 'Blocs de Glace',
      mFrostDesc: 'Des tuiles cristallisées se figent sur le plateau : déclenchez une fusion adjacente pour les dégeler et rafler un bonus.',
      crAchTitle: 'Succès à débloquer',
      crAchDesc: 'De la Première Étincelle à Transcendance 8192, en passant par Triple Fusion, Maître Fièvre et Explorateur des 5 mondes.',
      crAudioTitle: 'Audio synthétisé',
      crAudioDesc: 'Zéro fichier MP3 : un moteur PCM génère en temps réel des harmonies pentatoniques qui grimpent avec vos fusions.',
      crHapticTitle: 'Haptique & VFX natifs',
      crHapticDesc: 'VibrationEffect hiérarchisé (API 24–35), particules sur Canvas Compose et respect automatique du mode mouvements réduits.',
      crPrivacyTitle: 'Zéro traceur, 100 % local',
      crPrivacyDesc: 'Aucune permission réseau, aucune publicité, aucune télémétrie. Uniquement la permission VIBRATE, code source ouvert MIT.',
      docsKicker: 'Documentation Intégrée',
      docsTitle: 'Tout pour jouer, installer, compiler et vérifier.',
      docsDesc: 'Guides complets directement accessibles sur cette page et synchronisés avec les documents du dépôt GitHub.',
      docTabQuick: 'Démarrage & Contrôles',
      docTabObt: 'Obtainium & Auto-MàJ',
      docTabPlay: 'Play Store (.aab) & Signature',
      docTabBuild: 'Compilation Locale',
      docTabSec: 'Sécurité & Vérification',
      dqTitle: 'Démarrage rapide & mécaniques PRISMA',
      dqIntro: 'Glissez dans l’une des quatre directions pour déplacer toutes les tuiles simultanément. Deux tuiles identiques fusionnent en une tuile de valeur double, au plus une fois par coup.',
      dqMechTitle: 'Combos, Mode Prisme (Fièvre) & Pouvoirs',
      dqMech1: '<strong>Multiplicateur de Combo :</strong> enchaîner des coups contenant au moins une fusion fait grimper le bonus de +0,25× par coup consécutif (plafonné à 3,0×).',
      dqMech2: '<strong>Mode Prisme ×2 :</strong> chaque fusion remplit la jauge lumineuse. Une fois pleine, vos 5 prochains coups doublent tous les points gagnés (cumulable avec les combos !).',
      dqMech3: '<strong>Énergie Prisme (0–100) :</strong> gagnée progressivement sur les fusions et gros paliers pour alimenter <em>Échanger</em> (60) et <em>Éclair 2</em> (85), en plus de 3 charges <em>Annuler</em>.',
      dqMech4: '<strong>Annuler :</strong> 3 charges par partie permettant de remonter en arrière sans dépenser d’énergie.',
      dqCtrlTitle: 'Raccourcis sur cette démo Web',
      dqCtrlBody: 'Utilisez les touches fléchées, <code class="mono">WASD</code>, le glisser-déposer à la souris ou le balayage tactile. Appuyez sur <code class="mono">U</code> ou <code class="mono">Z</code> pour annuler le dernier coup.',
      doTitle: 'Installer et maintenir PRISMA 2048 à jour via Obtainium',
      doIntro: 'Obtainium suit directement les GitHub Releases officielles de <code class="mono">hdg-agent/2048</code> et installe l’APK signé universel dès qu’une nouvelle balise est publiée.',
      doStep1: 'Installez <strong>Obtainium</strong> sur votre téléphone Android depuis son dépôt officiel GitHub.',
      doStep2: 'Appuyez sur <strong>« Ajouter dans Obtainium »</strong> (ou scannez le QR code <em>Obtainium 1-Clic</em>) pour importer la configuration pré-remplie via le lien profond <code class="mono">obtainium://app/...</code>.',
      doStep3: 'Vous pouvez aussi ajouter l’URL simple <code class="mono">https://github.com/hdg-agent/2048</code> (ou coller le JSON ci-dessous dans <em>Importer/Exporter → Importer JSON</em>).',
      doJsonTitle: 'Configuration JSON canonique (site/obtainium.json)',
      dpTitle: 'Architecture de publication Play Store (.aab) & CI/CD',
      dpIntro: 'Chaque balise Git <code class="mono">v*.*.*</code> déclenche le workflow <code class="mono">.github/workflows/release.yml</code> qui exécute tous les tests unitaires, compile simultanément l’APK universel et l’Android App Bundle (<code class="mono">.aab</code>), les signe avec le certificat de production et vérifie chaque binaire avant publication.',
      dpItem1: '<strong>Identifiant d’application :</strong> <code class="mono">com.hdgagent.prisma2048</code> (minSdk 24, targetSdk 36, compileSdk 36).',
      dpItem2: '<strong>Optimisation Release :</strong> R8 activé (<code class="mono">isMinifyEnabled = true</code>, <code class="mono">isShrinkResources = true</code>) avec règles ProGuard dédiées.',
      dpItem3: '<strong>Play App Signing :</strong> téléversez directement <code class="mono">prisma-2048-vX.Y.Z-playstore.aab</code> dans Google Play Console ; la clé reste dans les GitHub Secrets chiffrés (<code class="mono">ANDROID_KEYSTORE_BASE64</code>) et n’est jamais commise dans le dépôt.',
      dpItem4: '<strong>Zéro coût hébergement :</strong> 100 % compatible offre gratuite GitHub (Actions publiques, GitHub Releases, GitHub Pages sans Git LFS).',
      dbTitle: 'Compiler PRISMA 2048 en local',
      dbIntro: 'Prérequis : <strong>JDK 21</strong> et <strong>Android SDK Platform 35</strong> (build-tools 35.0.0). Le projet embarque le Gradle Wrapper officiel dans <code class="mono">android/</code>.',
      dbOut: 'Les sorties signées sont générées dans <code class="mono">android/app/build/outputs/apk/release/</code> et <code class="mono">android/app/build/outputs/bundle/release/</code>.',
      dsTitle: 'Vérification cryptographique & empreinte du certificat',
      dsIntro: 'Avant d’installer un APK téléchargé manuellement, vous pouvez vérifier son intégrité SHA-256 et contrôler que sa signature correspond exactement au certificat officiel de PRISMA 2048 :',
      certSubjectLabel: 'Sujet / Émetteur',
      certAlgoLabel: 'Clé & Validité',
      dsCmdTitle: 'Commandes de vérification',
      copyBtn: 'Copier',
      copiedBtn: 'Copié !',
      toastObtCopied: 'JSON Obtainium copié dans le presse-papiers !',
      toastQrCopied: 'Lien encodé copié dans le presse-papiers !',
      toastCodeCopied: 'Copié dans le presse-papiers !',
      footerLicense: 'Open source sous licence MIT · Conçu par hdg-agent',
      footerReleases: 'Releases',
      footerPrivacy: 'Confidentialité',
      footerIssues: 'Signaler un bug',
      footerTop: 'Haut de page ↑',
      chObtBadge: '1-Clic',
      mClassicTag: '4×4 · Pur',
      mMegaTag: '5×5 · Infini',
      mFrostTag: '4×4 · Givre',
      crPrivacyStat: '0 Ko',
      ariaMainNav: 'Navigation principale',
      ariaGithubRepo: 'Dépôt GitHub hdg-agent/2048',
      ariaDemoFrame: 'Démo interactive PRISMA 2048',
      ariaLumiBtn: 'Lumi, compagnon prisme — touchez pour entendre son rire cristallin',
      ariaFeverProgress: 'Progression Mode Prisme',
      ariaDemoBoard: 'Grille interactive PRISMA 2048 4 par 4',
      ariaThemeDock: 'Choisir un monde chromatique',
      ariaQrType: 'Type de QR code',
      ariaWorldsGallery: 'Aperçu des 5 mondes chromatiques',
      ariaDocsTabs: 'Sections de documentation',
      buildCmdDebugComment: '# Tests unitaires + lint + APK Debug',
      buildCmdReleaseComment: '# Compilation Release signée (APK universel + Play Store AAB)',
      buildCmdKeystorePath: '/chemin/vers/prisma2048-release.jks',
      verifyCmdStep1: '# 1. Vérifier l’empreinte SHA-256 du fichier téléchargé',
      verifyCmdStep2: '# 2. Vérifier la signature APK v2/v3 et l’empreinte du certificat'
    },
    en: {
      pageTitle: 'PRISMA 2048 — Tactile Native Android 2048 Game',
      pageDesc: 'PRISMA 2048 reimagines 2048 natively on Android (Kotlin & Jetpack Compose): 7 game modes, 5 living scenic worlds, Lumi companion, Prism Fever mode, procedural synth audio, and zero trackers.',
      skipToContent: 'Skip to main content',
      navPlay: 'Play',
      navDownload: 'Download',
      navWorlds: 'Worlds',
      navModes: 'Modes',
      navDocs: 'Docs',
      heroKicker: 'Native Android v2.0 · Kotlin & Jetpack Compose',
      heroTitle: 'Tactile 2048, radiant and reimagined.',
      heroLead: 'Chain combos alongside Lumi, explore five living scenic worlds, ignite 2× Prism Fever, and feel every merge with procedural pentatonic audio and 120 Hz canvas particles. Zero ads, zero trackers, 100% offline.',
      ctaDownloadApk: 'Download Signed APK',
      ctaObtainium: 'Install via Obtainium',
      heroQrLink: 'QR codes & Play Store (.aab)',
      heroReleasesLink: 'GitHub Release Notes',
      specCompatLabel: 'Android',
      specContentLabel: 'Modes & Worlds',
      specContentVal: '7 modes · 5 worlds',
      specPrivacyLabel: 'Privacy',
      specPrivacyVal: '0 trackers · MIT',
      heroControlHint: 'Play live right here: swipe, drag, tap Lumi, or use',
      demoModeTag: 'Prisma 4×4',
      demoNewAria: 'New game',
      demoScoreLabel: 'Score',
      demoBestLabel: 'Best',
      demoContinue: 'Continue',
      demoPlayAgain: 'Play Again',
      demoEnergyLabel: 'Prism Energy',
      demoUndoBtn: 'Undo',
      demoChargesLeft: 'left',
      demoSwapBtn: 'Swap',
      demoZapBtn: 'Zap 2s',
      themeCoralShort: 'Coral',
      themeAuroraShort: 'Aurora',
      themeKyotoShort: 'Sakura',
      themeNeonShort: 'Neon',
      themeContrastShort: 'Contrast',
      dlKicker: 'Android Distribution · Signed & Verifiable',
      dlTitle: 'Install PRISMA 2048 in one tap.',
      dlDesc: 'Every release is built, RSA-4096 signed, and verified by GitHub Actions. Pick the direct APK, automatic updates via Obtainium, or the Play Store App Bundle (.aab).',
      releaseDateFallback: 'Production release',
      chApkTitle: 'Direct Signed Universal APK',
      chApkDesc: 'Immediate sideload on any Android 7.0+ phone or tablet (ARM64, ARMv7, x86_64). v2/v3 signed and R8-shrunk.',
      btnDownloadApk: 'Download APK',
      btnVerifySig: 'Verify SHA-256 signature',
      chObtTitle: 'Obtainium — Automatic GitHub Updates',
      chObtDesc: 'Receive every future signed release directly from GitHub Releases without a Google account or intermediary store.',
      btnOpenObtainium: 'Add to Obtainium',
      btnCopyObtJson: 'Copy Obtainium JSON',
      chObtFootnote: 'Configured APK regex:',
      chObtRedirect: 'HTTPS Redirect',
      chPlayTitle: 'Google Play Store Package (.aab)',
      chPlayDesc: 'Signed Android App Bundle ready for Google Play Console (internal, closed, or production tracks) with R8 minification and shrunk resources.',
      btnDownloadAab: 'Download .aab Bundle',
      btnPlayGuide: 'Play Console Guide',
      qrTitle: 'Scan from your Android',
      qrTabApk: 'Direct APK',
      qrTabObt: 'Obtainium 1-Tap',
      qrCaptionApk: 'Scan with your Android camera to download the latest signed APK directly.',
      qrCaptionObt: 'Scan on an Android device with Obtainium installed to import PRISMA 2048 in one tap.',
      qrMetaApk: '100% offline QR · Crisp SVG vector',
      qrMetaObt: 'obtainium://app/… · Crisp SVG vector',
      qrCopyBtn: 'Copy encoded link',
      worldsKicker: 'Art Direction · 5 Living Scenic Worlds',
      worldsTitle: 'Every run has its own light.',
      worldsDesc: 'Click any world below to instantly transform the entire page, its illustrated horizon, and the live interactive demo above.',
      wCoralName: 'Coral Sun',
      wCoralDesc: 'Sunlit alabaster, warm tactile ceramic, apricot, vermilion, and prismatic gold.',
      wAuroraName: 'Aurora Glass',
      wAuroraDesc: 'Deep Nordic fjord slate, frosted ice cells, bioluminescent mint, and glacial cyan.',
      wKyotoName: 'Kyoto Sakura',
      wKyotoDesc: 'Warm washi cream, cherry blossom pink, matcha green, persimmon, and indigo lacquer.',
      wNeonName: 'Neon Arcade',
      wNeonDesc: 'Crisp midnight charcoal, citrus lime, electric cyan, laser gold, and hot coral.',
      wContrastName: 'High Contrast',
      wContrastDesc: 'Okabe-Ito colorblind-safe palette paired with crisp geometric patterns inside every tile.',
      worldActiveBadge: '● Active',
      modesKicker: 'Gameplay Depth · 7 Distinct Modes',
      modesTitle: 'From pure Classic to prismatic tactics.',
      modesDesc: 'Each mode persists its own in-progress board and personal best independently on your device.',
      mPrismaTitle: 'Prisma',
      mPrismaDesc: 'The signature experience: combo multipliers up to 3×, 2× Prism Fever gauge, plus Undo, Swap, and Zap 2s power-ups.',
      mClassicTitle: 'Classic',
      mClassicDesc: 'Timeless original rules with no tactical power-ups — pure spatial strategy on the 4×4 grid.',
      mDailyTitle: 'Daily Challenge',
      mDailyDesc: 'A shared deterministic UTC seed (YYYY-MM-DD) every day to compare runs and grow your daily streak.',
      mBlitzTitle: 'Blitz 2 min',
      mBlitzDesc: 'Fast-paced 120-second sprint: every merge awards bonus time (+1s to +2s, capped at 180s).',
      mMegaTitle: 'Mega 5×5',
      mMegaDesc: 'Twenty-five cells built for massive combo chains and deep runs toward 4096, 8192, and beyond.',
      mMiniTitle: 'Mini 3×3',
      mMiniDesc: 'Razor-tight nine-cell arena where every single swipe matters in high-tension micro rounds.',
      mFrostTitle: 'Frost Blocks',
      mFrostDesc: 'Crystalline frozen tiles lock onto the board until an adjacent merge thaws them for bonus points.',
      crAchTitle: 'Achievements to unlock',
      crAchDesc: 'From First Spark to Transcend 8192, including Triple Fusion, Fever Master, Daily Hero, and World Explorer.',
      crAudioTitle: 'Synthesized audio',
      crAudioDesc: 'Zero MP3 bloat: a native PCM engine synthesizes live pentatonic harmonies that climb with your tile merges.',
      crHapticTitle: '120 Hz haptics & VFX',
      crHapticDesc: 'Tiered VibrationEffect feedback (API 24–35), Compose Canvas particles, and automatic reduced-motion support.',
      crPrivacyTitle: 'Zero trackers, 100% local',
      crPrivacyDesc: 'No internet permission, no ads, no analytics. Requests VIBRATE only — fully open source under MIT.',
      docsKicker: 'Integrated Documentation',
      docsTitle: 'Everything to play, install, build, and verify.',
      docsDesc: 'Complete guides readable right here and kept in sync with the repository docs.',
      docTabQuick: 'Quick Start & Controls',
      docTabObt: 'Obtainium & Auto-Updates',
      docTabPlay: 'Play Store (.aab) & Signing',
      docTabBuild: 'Local Build',
      docTabSec: 'Security & Verification',
      dqTitle: 'Quick start & PRISMA mechanics',
      dqIntro: 'Swipe in any of the four directions to slide all tiles together. Two matching tiles merge into double their value, at most once per move.',
      dqMechTitle: 'Combos, Prism Fever & Power-Ups',
      dqMech1: '<strong>Combo Multiplier:</strong> consecutive moves containing at least one merge raise your score multiplier by +0.25× per turn (capped at 3.0×).',
      dqMech2: '<strong>2× Prism Fever:</strong> every merge charges the Fever meter. Once full, your next 5 moves earn double points — stacking with combos!',
      dqMech3: '<strong>Prism Energy (0–100):</strong> earned progressively from merges and high tiers to fuel <em>Swap</em> (60) and <em>Zap 2s</em> (85), alongside 3 <em>Undo</em> charges.',
      dqMech4: '<strong>Undo:</strong> 3 charges per run allowing you to step back at zero energy cost.',
      dqCtrlTitle: 'Shortcuts in this Web Demo',
      dqCtrlBody: 'Play with arrow keys, <code class="mono">WASD</code>, mouse drag, or touch swipes. Press <code class="mono">U</code> or <code class="mono">Z</code> to undo the previous move.',
      doTitle: 'Install & auto-update PRISMA 2048 with Obtainium',
      doIntro: 'Obtainium tracks official GitHub Releases of <code class="mono">hdg-agent/2048</code> directly and installs the signed universal APK whenever a new release ships.',
      doStep1: 'Install <strong>Obtainium</strong> on your Android phone from its official GitHub repository.',
      doStep2: 'Tap <strong>“Add to Obtainium”</strong> (or scan the <em>Obtainium 1-Tap</em> QR code) to import the pre-configured entry via <code class="mono">obtainium://app/...</code>.',
      doStep3: 'Alternatively, add <code class="mono">https://github.com/hdg-agent/2048</code> directly or paste the JSON below under <em>Import/Export → Import JSON</em>.',
      doJsonTitle: 'Canonical JSON configuration (site/obtainium.json)',
      dpTitle: 'Play Store (.aab) & CI/CD Signing Architecture',
      dpIntro: 'Every Git tag <code class="mono">v*.*.*</code> runs <code class="mono">.github/workflows/release.yml</code>: executing all unit tests, compiling both the universal APK and Play Store App Bundle (<code class="mono">.aab</code>), signing them with the production key, and verifying both artifacts prior to publishing.',
      dpItem1: '<strong>Application ID:</strong> <code class="mono">com.hdgagent.prisma2048</code> (minSdk 24, targetSdk 36, compileSdk 36).',
      dpItem2: '<strong>Release Optimization:</strong> R8 enabled (<code class="mono">isMinifyEnabled = true</code>, <code class="mono">isShrinkResources = true</code>) with custom ProGuard rules.',
      dpItem3: '<strong>Play App Signing:</strong> upload <code class="mono">prisma-2048-vX.Y.Z-playstore.aab</code> directly to Google Play Console; the keystore lives solely inside encrypted GitHub Secrets (<code class="mono">ANDROID_KEYSTORE_BASE64</code>) and is never committed.',
      dpItem4: '<strong>Zero Hosting Cost:</strong> 100% GitHub free-tier architecture (public Actions, GitHub Releases, GitHub Pages, no Git LFS).',
      dbTitle: 'Build PRISMA 2048 locally',
      dbIntro: 'Prerequisites: <strong>JDK 21</strong> and <strong>Android SDK Platform 35</strong> (build-tools 35.0.0). The repository includes the Gradle Wrapper under <code class="mono">android/</code>.',
      dbOut: 'Signed outputs are written to <code class="mono">android/app/build/outputs/apk/release/</code> and <code class="mono">android/app/build/outputs/bundle/release/</code>.',
      dsTitle: 'Cryptographic Verification & Certificate Fingerprint',
      dsIntro: 'Before installing a manually downloaded APK, verify its SHA-256 checksum and confirm that its signing certificate matches the official PRISMA 2048 fingerprint:',
      certSubjectLabel: 'Subject / Issuer',
      certAlgoLabel: 'Key & Validity',
      dsCmdTitle: 'Verification commands',
      copyBtn: 'Copy',
      copiedBtn: 'Copied!',
      toastObtCopied: 'Obtainium JSON copied to clipboard!',
      toastQrCopied: 'Encoded link copied to clipboard!',
      toastCodeCopied: 'Copied to clipboard!',
      footerLicense: 'Open source under MIT License · Crafted by hdg-agent',
      footerReleases: 'Releases',
      footerPrivacy: 'Privacy',
      footerIssues: 'Report an issue',
      footerTop: 'Back to top ↑',
      chObtBadge: '1-Tap',
      mClassicTag: '4×4 · Pure',
      mMegaTag: '5×5 · Endless',
      mFrostTag: '4×4 · Frost',
      crPrivacyStat: '0 KB',
      ariaMainNav: 'Main navigation',
      ariaGithubRepo: 'GitHub repository hdg-agent/2048',
      ariaDemoFrame: 'PRISMA 2048 interactive demo',
      ariaLumiBtn: 'Lumi, prism companion — tap for a crystalline chirp',
      ariaFeverProgress: 'Prism Fever progress',
      ariaDemoBoard: 'Interactive PRISMA 2048 4 by 4 board',
      ariaThemeDock: 'Choose a color world',
      ariaQrType: 'QR code type',
      ariaWorldsGallery: 'Preview of the 5 color worlds',
      ariaDocsTabs: 'Documentation sections',
      buildCmdDebugComment: '# Unit tests + lint + Debug APK',
      buildCmdReleaseComment: '# Signed Release build (universal APK + Play Store AAB)',
      buildCmdKeystorePath: '/path/to/prisma2048-release.jks',
      verifyCmdStep1: '# 1. Verify SHA-256 checksum of the downloaded file',
      verifyCmdStep2: '# 2. Verify APK v2/v3 signature and signing certificate fingerprint'
    }
  };

  // HTML-containing i18n keys (explicit allowlist for innerHTML vs textContent)
  const HTML_I18N_KEYS = new Set([
    'dqMech1', 'dqMech2', 'dqMech3', 'dqMech4', 'dqCtrlBody',
    'doIntro', 'doStep1', 'doStep2', 'doStep3',
    'dpIntro', 'dpItem1', 'dpItem2', 'dpItem3', 'dpItem4',
    'dbIntro', 'dbOut'
  ]);

  const state = {
    lang: 'fr',
    theme: 'coral-sun',
    qrMode: 'apk',
    release: {
      tag: FALLBACK_TAG,
      publishedAt: null,
      apkUrl: `${REPO_URL}/releases/download/${FALLBACK_TAG}/prisma-2048-${FALLBACK_TAG}-universal-release.apk`,
      apkName: `prisma-2048-${FALLBACK_TAG}-universal-release.apk`,
      apkSize: null,
      aabUrl: `${REPO_URL}/releases/download/${FALLBACK_TAG}/prisma-2048-${FALLBACK_TAG}-playstore.aab`,
      aabName: `prisma-2048-${FALLBACK_TAG}-playstore.aab`,
      aabSize: null,
      checksumsUrl: `${REPO_URL}/releases/download/${FALLBACK_TAG}/SHA256SUMS.txt`
    }
  };

  let audioSynth = null;
  let gameDemo = null;
  let toastTimer = null;

  function showToast(msg) {
    const toast = document.getElementById('site-toast');
    if (!toast) return;
    toast.textContent = msg;
    toast.classList.add('is-visible');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => {
      toast.classList.remove('is-visible');
    }, 2400);
  }

  function copyText(text, successMsg) {
    const done = () => {
      if (successMsg) showToast(successMsg);
    };
    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard.writeText(text).then(done).catch(() => fallbackCopy(text, done));
    } else {
      fallbackCopy(text, done);
    }
  }

  function fallbackCopy(text, onDone) {
    const ta = document.createElement('textarea');
    ta.value = text;
    ta.setAttribute('readonly', '');
    ta.style.position = 'fixed';
    ta.style.left = '-9999px';
    document.body.appendChild(ta);
    ta.select();
    try {
      document.execCommand('copy');
    } catch (_) {
      // Ignore copy restriction
    }
    document.body.removeChild(ta);
    if (onDone) onDone();
  }

  function formatBytes(bytes) {
    if (!Number.isFinite(bytes) || bytes <= 0) return '';
    const isFr = state.lang === 'fr';
    if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(0)} ${isFr ? 'Ko' : 'KB'}`;
    return `${(bytes / (1024 * 1024)).toFixed(2)} ${isFr ? 'Mo' : 'MB'}`;
  }

  function applyLanguage(lang) {
    state.lang = lang === 'en' ? 'en' : 'fr';
    try {
      localStorage.setItem('prisma2048_lang', state.lang);
    } catch (_) {}

    const dict = I18N[state.lang];
    document.documentElement.lang = state.lang;
    document.title = dict.pageTitle;

    const metaDesc = document.querySelector('meta[name="description"]');
    if (metaDesc) metaDesc.setAttribute('content', dict.pageDesc);

    document.querySelectorAll('[data-i18n]').forEach((el) => {
      const key = el.dataset.i18n;
      if (dict[key] === undefined) return;
      if (HTML_I18N_KEYS.has(key)) {
        el.innerHTML = dict[key];
      } else {
        el.textContent = dict[key];
      }
    });

    document.querySelectorAll('[data-i18n-aria]').forEach((el) => {
      const key = el.dataset.i18nAria;
      if (dict[key]) el.setAttribute('aria-label', dict[key]);
    });

    document.querySelectorAll('.lang-btn').forEach((btn) => {
      btn.setAttribute('aria-pressed', String(btn.dataset.lang === state.lang));
    });

    updateWorldActiveLabels();
    renderReleaseUI();
    renderQR();
    if (gameDemo) gameDemo.setLanguage(state.lang);
  }

  function updateWorldActiveLabels() {
    const activeText = I18N[state.lang].worldActiveBadge;
    document.querySelectorAll('[data-world-status]').forEach((el) => {
      el.textContent = el.dataset.worldStatus === state.theme ? activeText : '';
    });
  }

  function applyTheme(themeId, playSound) {
    if (!THEME_META_COLORS[themeId]) return;
    state.theme = themeId;
    document.documentElement.dataset.theme = themeId;

    const metaTheme = document.getElementById('meta-theme-color');
    if (metaTheme) metaTheme.setAttribute('content', THEME_META_COLORS[themeId]);

    try {
      localStorage.setItem('prisma2048_theme', themeId);
    } catch (_) {}

    document.querySelectorAll('[data-set-theme]').forEach((btn) => {
      btn.setAttribute('aria-pressed', String(btn.dataset.setTheme === themeId));
    });

    updateWorldActiveLabels();
    if (gameDemo) gameDemo.setTheme(themeId);
    if (playSound && audioSynth) audioSynth.playThemeSwitch();
  }

  function renderReleaseUI() {
    const rel = state.release;
    const dict = I18N[state.lang];

    document.querySelectorAll('[data-apk-link]').forEach((a) => { a.href = rel.apkUrl; });
    document.querySelectorAll('[data-aab-link]').forEach((a) => { a.href = rel.aabUrl; });
    document.querySelectorAll('[data-checksums-link]').forEach((a) => { a.href = rel.checksumsUrl; });
    document.querySelectorAll('[data-obtainium-link]').forEach((a) => { a.href = OBTAINIUM_DEEP_LINK; });
    document.querySelectorAll('[data-obtainium-redirect]').forEach((a) => { a.href = OBTAINIUM_REDIRECT_URL; });

    const heroTag = document.getElementById('hero-version-tag');
    const relVer = document.getElementById('release-version-label');
    const btnApkTag = document.getElementById('btn-apk-tag');
    const apkNote = document.getElementById('apk-filename-note');
    const aabNote = document.getElementById('aab-filename-note');
    const apkSizeEl = document.getElementById('apk-size-label');
    const aabSizeEl = document.getElementById('aab-size-label');
    const dateEl = document.getElementById('release-date-label');
    const buildCmds = document.getElementById('docs-build-cmds');
    const verifyCmds = document.getElementById('docs-verify-cmds');

    if (heroTag) heroTag.textContent = rel.tag;
    if (relVer) relVer.textContent = rel.tag;
    if (btnApkTag) btnApkTag.textContent = rel.tag;
    if (apkNote) apkNote.textContent = rel.apkName;
    if (aabNote) aabNote.textContent = rel.aabName;
    if (apkSizeEl) apkSizeEl.textContent = rel.apkSize ? `APK · ${formatBytes(rel.apkSize)}` : 'APK';
    if (aabSizeEl) aabSizeEl.textContent = rel.aabSize ? `AAB · ${formatBytes(rel.aabSize)}` : 'AAB';

    if (dateEl) {
      if (rel.publishedAt) {
        const dt = new Date(rel.publishedAt);
        const formatted = new Intl.DateTimeFormat(state.lang === 'fr' ? 'fr-FR' : 'en-US', {
          year: 'numeric', month: 'short', day: 'numeric'
        }).format(dt);
        dateEl.textContent = formatted;
      } else {
        dateEl.textContent = dict.releaseDateFallback;
      }
    }

    if (buildCmds) {
      buildCmds.textContent =
        `git clone https://github.com/hdg-agent/2048.git\n` +
        `cd 2048/android\n\n` +
        `${dict.buildCmdDebugComment}\n` +
        `./gradlew testDebugUnitTest lintDebug assembleDebug\n\n` +
        `${dict.buildCmdReleaseComment}\n` +
        `export PRISMA_KEYSTORE_PATH="${dict.buildCmdKeystorePath}"\n` +
        `export PRISMA_KEY_ALIAS="prisma2048"\n` +
        `export PRISMA_KEYSTORE_PASSWORD="***"\n` +
        `export PRISMA_KEY_PASSWORD="***"\n` +
        `./gradlew assembleRelease bundleRelease`;
    }

    if (verifyCmds) {
      verifyCmds.textContent =
        `${dict.verifyCmdStep1}\n` +
        `sha256sum -c SHA256SUMS.txt --ignore-missing\n\n` +
        `${dict.verifyCmdStep2}\n` +
        `apksigner verify --verbose --print-certs ${rel.apkName}`;
    }
  }

  function currentQrTarget() {
    return state.qrMode === 'obtainium' ? OBTAINIUM_DEEP_LINK : state.release.apkUrl;
  }

  function renderQR() {
    const container = document.getElementById('qr-container');
    const caption = document.getElementById('qr-caption');
    const meta = document.getElementById('qr-meta-line');
    if (!container || !window.PrismaQR) return;

    const dict = I18N[state.lang];
    const target = currentQrTarget();
    const isObt = state.qrMode === 'obtainium';

    try {
      const svg = window.PrismaQR.renderSVG(target, {
        darkColor: '#1A1410',
        lightColor: '#FFFFFF',
        quietZone: 4,
        ariaLabel: isObt ? dict.qrTabObt : dict.qrTabApk
      });
      container.innerHTML = svg;
    } catch (err) {
      container.textContent = String(err.message || err);
    }

    if (caption) caption.textContent = isObt ? dict.qrCaptionObt : dict.qrCaptionApk;
    if (meta) meta.textContent = isObt ? dict.qrMetaObt : dict.qrMetaApk;

    document.querySelectorAll('[data-qr-mode]').forEach((btn) => {
      btn.setAttribute('aria-pressed', String(btn.dataset.qrMode === state.qrMode));
    });
  }

  function fetchLatestRelease() {
    if (typeof fetch !== 'function') return;
    const controller = typeof AbortController !== 'undefined' ? new AbortController() : null;
    const timer = controller ? setTimeout(() => controller.abort(), 5000) : null;

    fetch(LATEST_RELEASE_API, {
      headers: { Accept: 'application/vnd.github+json' },
      signal: controller ? controller.signal : undefined
    })
      .then((res) => (res.ok ? res.json() : null))
      .then((data) => {
        if (!data || !data.tag_name) return;
        const tag = data.tag_name;
        const assets = Array.isArray(data.assets) ? data.assets : [];

        const apkAsset = assets.find((a) => /prisma-2048-.*-universal-release\.apk$/i.test(a.name))
          || assets.find((a) => /\.apk$/i.test(a.name));
        const aabAsset = assets.find((a) => /\.aab$/i.test(a.name));
        const sumAsset = assets.find((a) => /SHA256SUMS\.txt$/i.test(a.name));

        state.release.tag = tag;
        state.release.publishedAt = data.published_at || null;
        if (apkAsset) {
          state.release.apkUrl = apkAsset.browser_download_url;
          state.release.apkName = apkAsset.name;
          state.release.apkSize = apkAsset.size;
        } else {
          state.release.apkName = `prisma-2048-${tag}-universal-release.apk`;
          state.release.apkUrl = `${REPO_URL}/releases/download/${tag}/${state.release.apkName}`;
        }
        if (aabAsset) {
          state.release.aabUrl = aabAsset.browser_download_url;
          state.release.aabName = aabAsset.name;
          state.release.aabSize = aabAsset.size;
        } else {
          state.release.aabName = `prisma-2048-${tag}-playstore.aab`;
          state.release.aabUrl = `${REPO_URL}/releases/download/${tag}/${state.release.aabName}`;
        }
        if (sumAsset) {
          state.release.checksumsUrl = sumAsset.browser_download_url;
        } else {
          state.release.checksumsUrl = `${REPO_URL}/releases/download/${tag}/SHA256SUMS.txt`;
        }

        renderReleaseUI();
        if (state.qrMode === 'apk') renderQR();
      })
      .catch(() => {
        // Silent graceful fallback to v2.0.1 canonical URLs
      })
      .finally(() => {
        if (timer) clearTimeout(timer);
      });
  }

  function activateDocTab(tabKey, focusTab) {
    const tabs = Array.from(document.querySelectorAll('[data-doc-tab]'));
    const panels = Array.from(document.querySelectorAll('[data-doc-panel]'));
    tabs.forEach((tab) => {
      const active = tab.dataset.docTab === tabKey;
      tab.setAttribute('aria-selected', String(active));
      tab.tabIndex = active ? 0 : -1;
      if (active && focusTab) tab.focus();
    });
    panels.forEach((panel) => {
      panel.hidden = panel.dataset.docPanel !== tabKey;
    });
  }

  function initDocsTabs() {
    const tabs = Array.from(document.querySelectorAll('[data-doc-tab]'));
    tabs.forEach((tab, idx) => {
      tab.addEventListener('click', () => activateDocTab(tab.dataset.docTab, false));
      tab.addEventListener('keydown', (e) => {
        let nextIdx = null;
        if (e.key === 'ArrowRight') nextIdx = (idx + 1) % tabs.length;
        else if (e.key === 'ArrowLeft') nextIdx = (idx - 1 + tabs.length) % tabs.length;
        else if (e.key === 'Home') nextIdx = 0;
        else if (e.key === 'End') nextIdx = tabs.length - 1;
        if (nextIdx !== null) {
          e.preventDefault();
          activateDocTab(tabs[nextIdx].dataset.docTab, true);
        }
      });
    });

    // Cross-section jump links that open a specific doc tab
    document.querySelectorAll('[data-open-doc]').forEach((el) => {
      el.addEventListener('click', () => {
        activateDocTab(el.dataset.openDoc, false);
      });
    });

    // Populate canonical Obtainium JSON viewer
    const obtPre = document.getElementById('docs-obtainium-json');
    if (obtPre) obtPre.textContent = OBTAINIUM_JSON_PRETTY;

    // Copy buttons inside code blocks
    document.querySelectorAll('[data-copy-target]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const target = document.getElementById(btn.dataset.copyTarget);
        if (!target) return;
        const dict = I18N[state.lang];
        copyText(target.textContent, dict.toastCodeCopied);
        btn.textContent = dict.copiedBtn;
        setTimeout(() => {
          btn.textContent = I18N[state.lang].copyBtn;
        }, 1600);
      });
    });
  }

  function initReveal() {
    const nodes = document.querySelectorAll('.reveal');
    if (!('IntersectionObserver' in window)) {
      nodes.forEach((n) => n.classList.add('is-in'));
      return;
    }
    const io = new IntersectionObserver((entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          entry.target.classList.add('is-in');
          io.unobserve(entry.target);
        }
      });
    }, { threshold: 0.08, rootMargin: '0px 0px -24px 0px' });
    nodes.forEach((n) => io.observe(n));
  }

  function init() {
    // Load persisted preferences (default: French + Soleil Corail)
    let savedLang = 'fr';
    let savedTheme = 'coral-sun';
    try {
      const l = localStorage.getItem('prisma2048_lang');
      if (l === 'fr' || l === 'en') savedLang = l;
      const t = localStorage.getItem('prisma2048_theme');
      if (t && THEME_META_COLORS[t]) savedTheme = t;
    } catch (_) {}

    // Initialize Web Audio synth & playable 2048 demo
    if (window.PrismaAudio) {
      audioSynth = new window.PrismaAudio.PrismaAudioSynth();
    }
    if (window.PrismaDemo) {
      gameDemo = new window.PrismaDemo.PrismaGameDemo({
        synth: audioSynth,
        lang: savedLang,
        theme: savedTheme,
        elements: {
          boardShell: document.getElementById('demo-board-shell'),
          board: document.getElementById('demo-board'),
          gridBg: document.getElementById('demo-grid-bg'),
          tileLayer: document.getElementById('demo-tile-layer'),
          vfxCanvas: document.getElementById('demo-vfx-canvas'),
          boardStatus: document.getElementById('demo-board-status'),
          lumiBtn: document.getElementById('demo-lumi'),
          scoreVal: document.getElementById('demo-score-val'),
          bestVal: document.getElementById('demo-best-val'),
          comboBadge: document.getElementById('demo-combo-badge'),
          feverLabel: document.getElementById('demo-fever-label'),
          feverTrack: document.getElementById('demo-fever-track'),
          feverFill: document.getElementById('demo-fever-fill'),
          energyVal: document.getElementById('demo-energy-val'),
          energyBar: document.getElementById('demo-energy-bar'),
          undoCount: document.getElementById('demo-undo-count'),
          btnSound: document.getElementById('demo-btn-sound'),
          btnNew: document.getElementById('demo-btn-new'),
          btnUndo: document.getElementById('demo-btn-undo'),
          btnSwap: document.getElementById('demo-btn-swap'),
          btnZap: document.getElementById('demo-btn-zap'),
          winOverlay: document.getElementById('demo-win-overlay'),
          winTitle: document.getElementById('demo-win-title'),
          winSub: document.getElementById('demo-win-sub'),
          btnContinue: document.getElementById('demo-btn-continue'),
          btnWinReset: document.getElementById('demo-btn-win-reset'),
          overOverlay: document.getElementById('demo-over-overlay'),
          overTitle: document.getElementById('demo-over-title'),
          overSub: document.getElementById('demo-over-sub'),
          btnOverUndo: document.getElementById('demo-btn-over-undo'),
          btnOverReset: document.getElementById('demo-btn-over-reset')
        }
      });
    }

    // Bind language buttons
    document.querySelectorAll('.lang-btn').forEach((btn) => {
      btn.addEventListener('click', () => applyLanguage(btn.dataset.lang));
    });

    // Bind 5-world theme switchers (both hero dock and Worlds showcase cards)
    document.querySelectorAll('[data-set-theme]').forEach((btn) => {
      btn.addEventListener('click', () => applyTheme(btn.dataset.setTheme, true));
    });

    // Bind QR toggle & copy actions
    document.querySelectorAll('[data-qr-mode]').forEach((btn) => {
      btn.addEventListener('click', () => {
        state.qrMode = btn.dataset.qrMode === 'obtainium' ? 'obtainium' : 'apk';
        renderQR();
      });
    });

    const btnCopyObt = document.getElementById('btn-copy-obtainium-json');
    if (btnCopyObt) {
      btnCopyObt.addEventListener('click', () => {
        const dict = I18N[state.lang];
        copyText(OBTAINIUM_JSON_PRETTY, dict.toastObtCopied);
        const orig = btnCopyObt.textContent;
        btnCopyObt.textContent = dict.copiedBtn;
        setTimeout(() => {
          btnCopyObt.textContent = I18N[state.lang].btnCopyObtJson || orig;
        }, 1600);
      });
    }

    const btnCopyQr = document.getElementById('btn-copy-qr-target');
    if (btnCopyQr) {
      btnCopyQr.addEventListener('click', () => {
        copyText(currentQrTarget(), I18N[state.lang].toastQrCopied);
      });
    }

    initDocsTabs();
    applyTheme(savedTheme, false);
    applyLanguage(savedLang);
    initReveal();
    fetchLatestRelease();
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', init);
  } else {
    init();
  }
})();
