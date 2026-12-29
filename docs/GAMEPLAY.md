# Guide de Gameplay — PRISMA 2048

**PRISMA 2048** réinvente le classique 2048 avec des mécaniques tactiques profondes, 7 modes distincts, des pouvoirs énergétiques, un système de combos/Fièvre et 18 trophées.

---

## 1. Règles fondamentales

- Glissez dans les **4 directions** (haut, bas, gauche, droite) pour déplacer toutes les tuiles libres jusqu'au bord de la grille.
- Lorsque deux tuiles identiques entrent en collision, elles fusionnent en une tuile de **valeur double** (`2 + 2 → 4`, `4 + 4 → 8`, …, `1024 + 1024 → 2048` et au-delà !).
- **Règle de fusion unique** : une tuile issue d'une fusion ne peut pas fusionner une seconde fois durant le même coup.
- Après chaque coup valide, une nouvelle tuile apparaît sur une case libre (**90 % de `2`**, **10 % de `4`**).
- Atteindre **2048** déclenche la célébration *Supernova 2048* — vous pouvez ensuite choisir de **Continuer en mode infini** (4096, 8192 et plus) ou de lancer une nouvelle partie.

---

## 2. Les 7 modes de jeu

| Mode (`GameMode`) | Grille | Pouvoirs | Chrono | Spécificité |
| --- | :---: | :---: | :---: | --- |
| **Prisme** (`PRISMA`) | `4×4` | Oui | — | Mode signature : combos, jauge Fièvre Prisme et les 3 pouvoirs tactiques. |
| **Classique** (`CLASSIC`) | `4×4` | Non | — | L'expérience 2048 puriste sans pouvoirs ni énergie, avec vos thèmes et VFX. |
| **Défi Quotidien** (`DAILY`) | `4×4` | Oui | — | Grille initialisée par une graine déterministe UTC (`YYYY-MM-DD`) identique pour tous les joueurs du monde ce jour-là. Alimente votre série quotidienne (*Daily Streak*). |
| **Blitz 2 min** (`BLITZ`) | `4×4` | Oui | `120 s` | Contre-la-montre intense ! Chaque fusion rajoute **+1 s** (**+2 s** pour une fusion `≥ 64`), plafonné à **180 s**. La partie se termine à `0 s` ou si plus aucun coup n'est possible. |
| **Méga 5×5** (`MEGA_5X5`) | `5×5` | Oui | — | Terrain spacieux idéal pour construire des combos gigantesques et viser `4096` / `8192`. |
| **Mini 3×3** (`MINI_3X3`) | `3×3` | Oui | — | Format éclair ultra-tendu où chaque placement compte. |
| **Blocs de Glace** (`FROST`) | `4×4` | Oui | — | Tous les **6 coups** (jusqu'à **3 tuiles gelées** simultanées), une tuile apparaît prise dans le givre. Une tuile gelée ne peut ni glisser ni fusionner jusqu'à ce qu'une **fusion adjacente** la dégèle ! Chaque dégel accorde **+50 pts × multiplicateur** et **+5 Énergie Prisme**. |

---

## 3. Combos & Mode Fièvre Prisme

### Multiplicateur de Combo
- Enchaîner des coups produisant au moins une fusion incrémente votre **Combo** (`comboCount`).
- Formule du multiplicateur :
  $$\text{multiplicateur}_{\text{combo}} = \min\!\bigl(3.0,\; 1.0 + 0.25 \times (\text{combo} - 1)\bigr)$$
  - Combo 1 : `×1,00` · Combo 2 : `×1,25` · Combo 3 : `×1,50` · Combo 5 : `×2,00` · Combo 9+ : `×3,00` (plafond).
- Un coup sans aucune fusion réinitialise le combo à `0`.

### Mode Fièvre Prisme (*Fever Mode*)
- Hors Fièvre, chaque fusion remplit la **jauge de Fièvre** (`0 % → 100 %`) selon la formule :
  $$\Delta_{\text{fièvre}} = \sum_{\text{fusions}} \bigl(0.08 + 0.02 \cdot \log_2(\text{valeur})\bigr) + 0.05 \cdot (\text{nbFusions} - 1) + 0.02 \cdot \min(\text{combo}, 5)$$
- Un coup sans fusion fait légèrement décroître la jauge (`-2 %`).
- À **100 %**, le **Mode Fièvre Prisme** s'enclenche immédiatement pour **5 coups** :
  - **Score ×2** cumulable avec le multiplicateur de Combo (jusqu'à **×6,0** au total !),
  - Bordure prismatique arc-en-ciel animée autour du plateau, halo ambiant amplifié et arpège lumineux.

---

## 4. Énergie Prisme & Pouvoirs tactiques

Dans les modes avec pouvoirs (`hasPowerUps = true`), vous démarrez à **0 / 100 Énergie Prisme** et **3 charges d'Annulation** afin que chaque pouvoir soit mérité et réellement tactique.

### Gain d'Énergie Prisme
- Barème progressif par tuile forgée : `4` (+1), `8` (+2), `16` (+3), `32` (+5), `64` (+7), `128` (+10), `256` (+14), `512+` (+18).
- Bonus combo (`combo >= 3`) : `+1` à ×3, `+2` à ×4, `+3` à ×5, plafonné à `+4`.
- Bonus dégel (mode Blocs de Glace) : `+4` énergie par tuile dégelée.

### Les 3 Pouvoirs

| Pouvoir | Coût | Effet |
| --- | --- | --- |
| **Annuler** (`UNDO`) | `0` énergie (1 charge · 3 par partie) | Revient à l'état exact du coup précédent (pile jusqu'à 5 sauvegardes : grille, score, combo, Fièvre, énergie). |
| **Échanger** (`SWAP`) | `60` énergie | Active le mode Échange : touchez deux tuiles non gelées pour inverser leurs positions et débloquer une fusion décisive. |
| **Zap 2** (`ZAP_LOW`) | `85` énergie | Pulvérise instantanément **toutes les tuiles de valeur `2`** présentes sur le plateau avec éclats de particules (requiert au moins un `2`). |

---

## 5. Les 18 Trophées (`AchievementId`)

| # | Identifiant | Objectif de déblocage |
| :---: | --- | --- |
| 1 | `FIRST_SPARK` | Réaliser votre toute première fusion. |
| 2 | `REACH_128` | Créer une tuile `128`. |
| 3 | `REACH_512` | Créer une tuile `512`. |
| 4 | `REACH_1024` | Créer une tuile `1024`. |
| 5 | `LEGEND_2048` | Atteindre la tuile mythique `2048` ! |
| 6 | `BEYOND_4096` | Poursuivre en mode infini jusqu'à `4096`. |
| 7 | `TRANSCEND_8192` | Atteindre la tuile légendaire `8192`. |
| 8 | `COMBO_3` | Réussir un combo de `3` coups consécutifs avec fusion. |
| 9 | `COMBO_5` | Réussir un combo de `5` coups consécutifs. |
| 10 | `COMBO_8` | Réussir un combo de `8` coups consécutifs. |
| 11 | `FEVER_FIRST` | Déclencher le Mode Fièvre Prisme pour la première fois. |
| 12 | `FEVER_MASTER` | Déclencher 3 Fièvres dans une même partie **ou** fusionner `≥ 256` pendant la Fièvre. |
| 13 | `TRIPLE_FUSION` | Produire au moins `3` fusions simultanées en un seul glissement. |
| 14 | `TACTICAL_SWAP` | Utiliser le pouvoir **Échanger** (`SWAP`). |
| 15 | `ZAP_CLEANER` | Utiliser le pouvoir **Zap 2** (`ZAP_LOW`). |
| 16 | `DAILY_HERO` | Compléter un **Défi Quotidien** (atteindre `2048`). |
| 17 | `BLITZ_SCORER` | Marquer au moins `3 000` points en mode **Blitz 2 min**. |
| 18 | `WORLD_EXPLORER` | Explorer les **5 mondes chromatiques** dans le Studio de Thèmes. |
