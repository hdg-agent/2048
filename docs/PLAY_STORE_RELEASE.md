# Publication sur Google Play Store & Pipeline de Release Signée

Chaque release taggée `v*.*.*` de **PRISMA 2048** compile, signe cryptographiquement et vérifie automatiquement **à la fois** :
1. `prisma-2048-vX.Y.Z-universal-release.apk` (installation directe & Obtainium),
2. `prisma-2048-vX.Y.Z-playstore.aab` (**Android App Bundle** prêt à être téléversé dans Google Play Console),
3. `SHA256SUMS.txt` (empreintes cryptographiques des deux binaires).

---

## 1. Architecture de signature

| Élément | Configuration |
| --- | --- |
| **Application ID** | `com.hdgagent.prisma2048` |
| **SDK** | `minSdk = 24` · `targetSdk = 36` · `compileSdk = 36` (conforme aux exigences Google Play API 36+) |
| **Minification** | `isMinifyEnabled = true` (R8) + `isShrinkResources = true` |
| **Type de Keystore** | PKCS12 · RSA 4096 bits · `SHA384withRSA` · validité 10 000 jours |
| **Alias** | `prisma2048` |
| **Distinguished Name** | `CN=PRISMA 2048, OU=Mobile, O=hdg-agent, L=Paris, C=FR` |
| **SHA-256 public** | `05:0D:50:E1:66:AB:61:BF:00:C9:B4:BC:6B:C0:7A:D5:27:2A:68:70:AE:F2:9C:DA:D9:C3:12:FD:4F:ED:1F:4E` |

### Secrets GitHub Actions requis

Le workflow [`.github/workflows/release.yml`](../.github/workflows/release.yml) lit les 4 secrets chiffrés du dépôt `hdg-agent/2048` :

| Secret GitHub | Variable Gradle mappée | Rôle |
| --- | --- | --- |
| `ANDROID_KEYSTORE_BASE64` | décodé → `PRISMA_KEYSTORE_PATH` | Fichier keystore PKCS12 encodé en Base64 (`base64 -w0`) |
| `ANDROID_KEYSTORE_PASSWORD` | `PRISMA_KEYSTORE_PASSWORD` | Mot de passe du keystore |
| `ANDROID_KEY_ALIAS` | `PRISMA_KEY_ALIAS` | Alias de la clé (`prisma2048`) |
| `ANDROID_KEY_PASSWORD` | `PRISMA_KEY_PASSWORD` | Mot de passe de la clé (identique au store en PKCS12) |

> **Important** : Conservez une sauvegarde hors-ligne chiffrée de votre keystore `.jks` et de ses identifiants (coffre-fort de mots de passe). Si la clé de signature est perdue, il devient impossible de mettre à jour les installations existantes signées hors Play App Signing.

---

## 2. Créer une nouvelle Release (`vX.Y.Z`)

1. **Incrémentez la version** dans `android/app/build.gradle.kts` :
   - `versionCode` : entier strictement croissant (`1`, `2`, `3`, … — obligatoire pour Google Play).
   - `versionName` : version sémantique correspondante (`"1.0.0"`, `"1.1.0"`, …).
2. **Mettez à jour `CHANGELOG.md`** avec la nouvelle section `[X.Y.Z]`.
3. **Vérifiez en local** :
   ```bash
   cd android
   ./gradlew testDebugUnitTest lintDebug assembleDebug
   ```
4. **Committez, taguez et poussez** :
   ```bash
   git tag -a v1.1.0 -m "PRISMA 2048 v1.1.0"
   git push origin main --tags
   ```
5. Le workflow **`Release Android APK & Play Store AAB`** s'exécute automatiquement :
   - lance `./gradlew testDebugUnitTest`,
   - compile `./gradlew assembleRelease bundleRelease` avec la clé de signature,
   - vérifie la signature v2/v3 de l'APK via `apksigner verify --verbose --print-certs`,
   - vérifie la signature du `.aab` via `jarsigner -verify -verbose`,
   - publie la GitHub Release avec `prisma-2048-vX.Y.Z-universal-release.apk`, `prisma-2048-vX.Y.Z-playstore.aab` et `SHA256SUMS.txt`,
   - supprime le keystore temporaire (`if: always()`).

---

## 3. Téléverser le `.aab` sur Google Play Console

### Première publication
1. Créez l'application dans **[Google Play Console](https://play.google.com/console)** :
   - Nom : **PRISMA 2048**
   - Langue par défaut : Français (France) + fiche traduite en Anglais
   - Type : **Jeu** · Catégorie : **Réflexion (Puzzle)** · **Gratuit**, **Sans publicité**, **Sans achats intégrés**
2. **Play App Signing** :
   - **Option recommandée** : laissez Google Play gérer la clé de distribution (*Play App Signing*) et utilisez votre keystore `prisma2048` comme **clé d'importation (*Upload Key*)** (vous pouvez aussi exporter et téléverser la clé d'origine via PEPK si vous souhaitez conserver exactement le même certificat entre GitHub/Obtainium et Play Store).
   - *Note de compatibilité* : si Play App Signing utilise une clé de distribution différente de celle des GitHub Releases, un utilisateur ne pourra pas mettre à jour une installation Play Store avec un APK Obtainium sans réinstallation. Documentez l'empreinte Play dans `SECURITY.md` si vous choisissez une clé distincte.
3. **Sécurité des données (Data Safety)** :
   - L'application ne collecte **aucune donnée**, ne partage **aucune donnée** et ne possède **aucune permission `INTERNET`**. Déclarez simplement *"Non, cette application ne collecte ni ne partage aucune donnée utilisateur"*.
4. **Classification du contenu (IARC)** :
   - Jeu de réflexion abstrait sans violence, sans interactions en ligne ni publicités → classification *PEGI 3 / Tout public*.
5. **Téléversement** :
   - Téléchargez `prisma-2048-vX.Y.Z-playstore.aab` depuis la [GitHub Release](https://github.com/hdg-agent/2048/releases/latest).
   - Vérifiez son empreinte avec `sha256sum -c SHA256SUMS.txt` et `jarsigner -verify -verbose prisma-2048-vX.Y.Z-playstore.aab`.
   - Importez le `.aab` dans **Test interne → Test fermé → Production**, joignez les notes de version bilingues et soumettez pour examen.

---

## 4. Compilation locale d'un AAB signé (dépannage)

Si vous devez générer et vérifier le `.aab` localement sans passer par GitHub Actions :

```bash
source /chemin/securise/keystore.env
cd android
./gradlew clean testDebugUnitTest assembleRelease bundleRelease

# Vérification APK
$ANDROID_HOME/build-tools/35.0.0/apksigner verify --verbose --print-certs \
  app/build/outputs/apk/release/app-release.apk

# Vérification AAB
jarsigner -verify -verbose app/build/outputs/bundle/release/app-release.aab

# Inspection du contenu du bundle
jar tf app/build/outputs/bundle/release/app-release.aab | head -n 30
```
