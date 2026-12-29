# Installer & Mettre à jour PRISMA 2048 avec Obtainium

**[Obtainium](https://github.com/ImranR98/Obtainium)** est un gestionnaire Android libre et open-source qui télécharge et met à jour vos applications **directement depuis les GitHub Releases officielles**, sans passer par un store intermédiaire ni attendre de miroir tiers.

---

## 1. Prérequis : installer Obtainium

Si vous n'avez pas encore Obtainium sur votre téléphone Android :
1. Téléchargez la dernière version depuis [github.com/ImranR98/Obtainium/releases](https://github.com/ImranR98/Obtainium/releases/latest) (ou via F-Droid / IzzyOnDroid).
2. Autorisez l'installation d'applications depuis Obtainium lorsque Android vous le demande (*Paramètres → Installer des applis inconnues*).

---

## 2. Ajouter PRISMA 2048 en 1 clic (Méthode recommandée)

### Option A — Depuis votre téléphone (Bouton ou QR code)

- **Bouton 1 clic** : ouvrez [hdg-agent.github.io/2048/#download](https://hdg-agent.github.io/2048/#download) sur votre téléphone et touchez **« Installer via Obtainium »**, ou appuyez sur ce lien de redirection officiel :

  👉 **[Ajouter PRISMA 2048 à Obtainium (1 clic)](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22com.hdgagent.prisma2048%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fhdg-agent%2F2048%22%2C%22author%22%3A%22hdg-agent%22%2C%22name%22%3A%22PRISMA%202048%22%2C%22preferredApkIndex%22%3A0%2C%22additionalSettings%22%3A%22%7B%5C%22includePrereleases%5C%22%3Afalse%2C%5C%22fallbackToOlderReleases%5C%22%3Atrue%2C%5C%22verifyLatestTag%5C%22%3Afalse%2C%5C%22versionDetection%5C%22%3Atrue%2C%5C%22apkFilterRegEx%5C%22%3A%5C%22prisma-2048-.%2A-universal-release%5C%5C%5C%5C.apk%24%5C%22%2C%5C%22invertAPKFilter%5C%22%3Afalse%2C%5C%22autoApkFilterByArch%5C%22%3Afalse%2C%5C%22appName%5C%22%3A%5C%22PRISMA%202048%5C%22%7D%22%2C%22overrideSource%22%3A%22GitHub%22%7D)**

- **QR Code depuis un PC** : ouvrez [hdg-agent.github.io/2048/#download](https://hdg-agent.github.io/2048/#download) sur votre ordinateur, sélectionnez l'onglet **QR Obtainium** et scannez-le avec l'appareil photo de votre téléphone Android.
- Obtainium ouvre une boîte de dialogue *« Importer l'application »* avec la configuration pré-remplie → touchez **Continuer**, puis **Installer**.

### Option B — Ajout manuel par URL GitHub

1. Ouvrez **Obtainium** → onglet **Ajouter une application**.
2. Dans **URL source de l'application**, collez :
   ```text
   https://github.com/hdg-agent/2048
   ```
3. *(Optionnel mais recommandé)* Dans **Options supplémentaires** :
   - **Filtrer les APK par expression régulière** :
     ```regex
     prisma-2048-.*-universal-release\.apk$
     ```
   - **Filtrer automatiquement les APK par architecture** : **Désactivé** (l'APK officiel est universel).
4. Touchez **Ajouter**, puis **Installer**.

### Option C — Importer via JSON

Le fichier canonique [`obtainium.json`](../obtainium.json) (identique à `site/obtainium.json`) contient la configuration exacte de l'application :

```json
{
  "id": "com.hdgagent.prisma2048",
  "url": "https://github.com/hdg-agent/2048",
  "author": "hdg-agent",
  "name": "PRISMA 2048",
  "preferredApkIndex": 0,
  "additionalSettings": "{\"includePrereleases\":false,\"fallbackToOlderReleases\":true,\"verifyLatestTag\":false,\"versionDetection\":true,\"apkFilterRegEx\":\"prisma-2048-.*-universal-release\\\\.apk$\",\"invertAPKFilter\":false,\"autoApkFilterByArch\":false,\"appName\":\"PRISMA 2048\"}",
  "overrideSource": "GitHub"
}
```

> **Note pour `Paramètres → Importer/Exporter → Importer (Obtainium)`** : le menu d'import de fichier complet d'Obtainium attend une enveloppe `{ "apps": [ ... ] }`. Placez simplement l'objet ci-dessus dans un tableau `apps` :
> ```json
> {
>   "apps": [
>     {
>       "id": "com.hdgagent.prisma2048",
>       "url": "https://github.com/hdg-agent/2048",
>       "author": "hdg-agent",
>       "name": "PRISMA 2048",
>       "preferredApkIndex": 0,
>       "additionalSettings": "{\"includePrereleases\":false,\"fallbackToOlderReleases\":true,\"verifyLatestTag\":false,\"versionDetection\":true,\"apkFilterRegEx\":\"prisma-2048-.*-universal-release\\\\.apk$\",\"invertAPKFilter\":false,\"autoApkFilterByArch\":false,\"appName\":\"PRISMA 2048\"}",
>       "overrideSource": "GitHub"
>     }
>   ]
> }
> ```

---

## 3. Liens profonds Obtainium (référence technique)

- **Import complet avec filtres (`obtainium://app/...`)** :
  ```text
  obtainium://app/%7B%22id%22%3A%22com.hdgagent.prisma2048%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fhdg-agent%2F2048%22%2C%22author%22%3A%22hdg-agent%22%2C%22name%22%3A%22PRISMA%202048%22%2C%22preferredApkIndex%22%3A0%2C%22additionalSettings%22%3A%22%7B%5C%22includePrereleases%5C%22%3Afalse%2C%5C%22fallbackToOlderReleases%5C%22%3Atrue%2C%5C%22verifyLatestTag%5C%22%3Afalse%2C%5C%22versionDetection%5C%22%3Atrue%2C%5C%22apkFilterRegEx%5C%22%3A%5C%22prisma-2048-.%2A-universal-release%5C%5C%5C%5C.apk%24%5C%22%2C%5C%22invertAPKFilter%5C%22%3Afalse%2C%5C%22autoApkFilterByArch%5C%22%3Afalse%2C%5C%22appName%5C%22%3A%5C%22PRISMA%202048%5C%22%7D%22%2C%22overrideSource%22%3A%22GitHub%22%7D
  ```
- **Pré-remplissage simple par URL (`obtainium://add/...`)** :
  ```text
  obtainium://add/https://github.com/hdg-agent/2048
  ```

---

## 4. Vérification du certificat de signature

Pour une sécurité maximale, comparez le certificat de l'APK installé (ou configurez l'empreinte attendue dans Obtainium) avec le certificat officiel PRISMA 2048 :

- **Application ID** : `com.hdgagent.prisma2048`
- **DN** : `CN=PRISMA 2048, OU=Mobile, O=hdg-agent, L=Paris, C=FR` (RSA 4096 bits)
- **SHA-256 (deux-points)** :
  ```text
  05:0D:50:E1:66:AB:61:BF:00:C9:B4:BC:6B:C0:7A:D5:27:2A:68:70:AE:F2:9C:DA:D9:C3:12:FD:4F:ED:1F:4E
  ```
- **SHA-256 (hex)** :
  ```text
  050d50e166ab61bf00c9b4bc6bc07ad5272a6870aef29cdad9c312fd4fed1f4e
  ```

Dès qu'un nouveau tag `vX.Y.Z` est publié sur `hdg-agent/2048`, la pipeline signée `.github/workflows/release.yml` attache `prisma-2048-vX.Y.Z-universal-release.apk`, et Obtainium vous propose la mise à jour transparente sans perte de vos parties ni de vos trophées !
