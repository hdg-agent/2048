# Politique de sécurité & Vérification / Security Policy

**PRISMA 2048** est conçu selon un principe de **confidentialité par construction** : aucune donnée utilisateur ne quitte jamais votre appareil.

---

## 1. Garanties de vie privée & Permissions

L'application Android (`com.hdgagent.prisma2048`) fonctionne **100 % hors-ligne** :

| Propriété | État |
| --- | --- |
| Permission `INTERNET` | **Absente** (vérifiée automatiquement à chaque build CI) |
| Permission `ACCESS_NETWORK_STATE` | **Absente** |
| Permissions déclarées | Uniquement `android.permission.VIBRATE` (retour haptique) |
| Trackers / Analytics / Publicités | **Aucun** |
| Stockage des données | Strictement local (`SharedPreferences` privées de l'application) |
| Code source & Pipeline de build | 100 % ouvert et auditable dans `.github/workflows/release.yml` |

Vous pouvez auditer directement les permissions d'un APK téléchargé :
```bash
aapt2 dump permissions prisma-2048-v1.0.0-universal-release.apk
```
Sortie attendue : uniquement `uses-permission: name='android.permission.VIBRATE'`.

---

## 2. Certificat officiel de signature Android

Toutes les versions officielles distribuées via [GitHub Releases](https://github.com/hdg-agent/2048/releases) (APK universel et AAB Play Store) sont signées par le certificat de production RSA 4096 bits suivant :

| Champ | Valeur publique officielle |
| --- | --- |
| **Application ID** | `com.hdgagent.prisma2048` |
| **Alias** | `prisma2048` |
| **Subject / Issuer (DN)** | `CN=PRISMA 2048, OU=Mobile, O=hdg-agent, L=Paris, C=FR` |
| **Algorithme** | RSA 4096 bits · `SHA384withRSA` (schémas APK v2 + v3) |
| **Validité** | `2026-12-29` → `2054-05-16` (10 000 jours) |
| **Empreinte SHA-256 (deux-points)** | `05:0D:50:E1:66:AB:61:BF:00:C9:B4:BC:6B:C0:7A:D5:27:2A:68:70:AE:F2:9C:DA:D9:C3:12:FD:4F:ED:1F:4E` |
| **Empreinte SHA-256 (`apksigner` hex)** | `050d50e166ab61bf00c9b4bc6bc07ad5272a6870aef29cdad9c312fd4fed1f4e` |
| **Empreinte SHA-1** | `0E:48:28:03:54:99:F2:A7:0F:C7:FD:68:60:AC:5B:91:5D:96:43:64` |

> **Avertissement** : Ne jamais installer un APK PRISMA 2048 dont le digest SHA-256 du certificat diffère de l'empreinte ci-dessus (sauf si vous avez compilé et signé le projet vous-même, ou si Google Play App Signing re-signe une future distribution Play Store avec une clé Play dédiée documentée séparément).

---

## 3. Vérifier l'authenticité des binaires

### Vérification des empreintes SHA-256

Téléchargez `SHA256SUMS.txt` depuis la même release GitHub puis exécutez :

```bash
sha256sum -c SHA256SUMS.txt
```

### Vérification cryptographique de l'APK (`apksigner`)

```bash
apksigner verify --verbose --print-certs prisma-2048-v1.0.0-universal-release.apk
```

Vérifiez que la sortie contient :
- `Verifies`
- `Verified using v2 scheme (APK Signature Scheme v2): true`
- `Verified using v3 scheme (APK Signature Scheme v3): true`
- `Signer #1 certificate DN: CN=PRISMA 2048, OU=Mobile, O=hdg-agent, L=Paris, C=FR`
- `Signer #1 certificate SHA-256 digest: 050d50e166ab61bf00c9b4bc6bc07ad5272a6870aef29cdad9c312fd4fed1f4e`

### Vérification sur téléphone Android (sans PC)

Vous pouvez utiliser [AppVerifier](https://github.com/soupslurpr/AppVerifier) ou la vérification d'empreinte intégrée d'**Obtainium** en renseignant le SHA-256 ci-dessus dans les options de vérification du certificat.

### Vérification du Play Store App Bundle (`.aab`)

```bash
jarsigner -verify -verbose prisma-2048-v1.0.0-playstore.aab
```

---

## 4. Gestion de la clé privée de signature

- Le fichier keystore (`*.jks`) et ses mots de passe ne sont **jamais** stockés dans le dépôt Git (interdits par `.gitignore` et vérifiés en CI).
- En CI/CD, la signature s'exécute exclusivement sur tag `v*.*.*` via les **GitHub Actions Secrets** chiffrés (`ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`).
- Le keystore décodé temporairement dans `$RUNNER_TEMP` (permissions `0600`) est supprimé systématiquement dans une étape `if: always()` en fin de job.

---

## 5. Versions supportées & Signalement de vulnérabilité

| Version | Support sécurité |
| --- | --- |
| `1.0.x` | :white_check_mark: Supportée |

### Comment signaler une faille de sécurité

Si vous découvrez une vulnérabilité (dans l'application Android, les workflows GitHub Actions ou le site GitHub Pages) :

1. **Ne publiez pas d'issue publique** détaillant l'exploitation avant qu'un correctif soit disponible.
2. Utilisez les **[GitHub Security Advisories privées](https://github.com/hdg-agent/2048/security/advisories/new)** du dépôt `hdg-agent/2048`.
3. Indiquez la version affectée, les étapes de reproduction et l'impact estimé.

Nous nous engageons à accuser réception sous **72 heures** et à publier un correctif signé dans les plus brefs délais.
