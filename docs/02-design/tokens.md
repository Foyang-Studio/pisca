# Tokens de Pisca

Source unique : [`tokens.json`](tokens.json), **généré** par [`outils/tokens.py`](outils/tokens.py) à partir des couleurs clés et de [`outils/base.json`](outils/base.json) (typographie, espacements, formes, élévations, mouvement). On ne modifie jamais `tokens.json` à la main.

```
python docs/02-design/outils/tokens.py
```

Le script régénère `tokens.json` et [`contrastes.md`](contrastes.md), et **sort en erreur si une paire n'atteint pas son seuil** : c'est le contrôle ENF-5.1, à brancher en CI en M1. Les tokens seront implémentés en M1 dans `core:designsystem` (un fichier Kotlin généré à partir de `tokens.json`, en-tête « GÉNÉRÉ »).

## 1. Trois niveaux

| Niveau | Exemple | Qui l'utilise |
|---|---|---|
| `ref` : valeurs brutes | `ref.palette.primary.40 = #1B6C67` | Le seul thème |
| `sys` : rôles | `sys.color.light.primary`, `sys.domain.dark.money.color`, `sys.motion.spring.fastSpatial` | Composants et écrans |
| `comp` : composants | `comp.feedButton.height = 56` | Le composant concerné |

Les écrans n'utilisent que `sys` et `comp` (règle R4, outillée en M1 par detekt).

## 2. Couleurs

### 2.1 Génération

Rampes tonales en **OKLCH** : la teinte de la clé est conservée (avec une légère dérive, comme un pigment qui s'éclaircit), la clarté suit les tons Material (L* CIELAB converti par la luminance relative), la chroma vise 90-98 % de la limite du gamut sRGB, plafonnée en absolu et resserrée sur les tons clairs pour que les conteneurs ne deviennent pas fluo. Neutres **teintés d'eau** (chroma 0,012 et 0,022) : une crème d'eau en clair, une laque verte en sombre.

| Rampe | Clé | Rôle |
|---|---|---|
| `primary` | `#0E5A57` | Eau profonde |
| `secondary` | `#4F6B66` | Vert d'eau éteint |
| `tertiary` | `#B9482A` | Latérite |
| `error` | `#A8125E` | Framboise |
| `money` | `#C79A1E` | Or de palme |
| `success` | `#1F7A4A` | Vert de feuille |
| `neutral`, `neutralVariant` | `#1E3431` | Neutres teintés |

### 2.2 Rôles Material 3, clair et sombre

Mappage ton par ton (schéma à conteneurs de surface). Deux écarts assumés avec Material :
- `onXContainer` au **ton 10** en clair (Material récent : 30) : plus de contraste pour les cartes lues dehors, au soleil ;
- sombre « pensé pour la nuit » : fond au ton 6 teinté d'eau, texte au **ton 90** et non au blanc (le blanc pur éblouit dans le noir, pendant les repas de 20 h à 23 h).

| Rôle | Clair | Ton | Sombre | Ton |

|---|---|---|---|---|

| `primary` | `#1B6C67` | primary40 | `#89D7D6` | primary80 |

| `onPrimary` | `#FFFFFF` | primary100 | `#113834` | primary20 |

| `primaryContainer` | `#B4F0F0` | primary90 | `#16514C` | primary30 |

| `onPrimaryContainer` | `#09201D` | primary10 | `#B4F0F0` | primary90 |

| `secondary` | `#3C6860` | secondary40 | `#ACCFCA` | secondary80 |

| `onSecondary` | `#FFFFFF` | secondary100 | `#203531` | secondary20 |

| `secondaryContainer` | `#CCEAE5` | secondary90 | `#2E4E48` | secondary30 |

| `onSecondaryContainer` | `#121E1C` | secondary10 | `#CCEAE5` | secondary90 |

| `tertiary` | `#A13419` | tertiary40 | `#F8B49D` | tertiary80 |

| `onTertiary` | `#FFFFFF` | tertiary100 | `#57180D` | tertiary20 |

| `tertiaryContainer` | `#FADBD0` | tertiary90 | `#7C2412` | tertiary30 |

| `onTertiaryContainer` | `#340D07` | tertiary10 | `#FADBD0` | tertiary90 |

| `error` | `#9F295E` | error40 | `#F8AEC6` | error80 |

| `onError` | `#FFFFFF` | error100 | `#551330` | error20 |

| `errorContainer` | `#FAD8E2` | error90 | `#7C1947` | error30 |

| `onErrorContainer` | `#320B1B` | error10 | `#FAD8E2` | error90 |

| `surface` | `#F6FBFA` | neutral98 | `#0D1514` | neutral6 |

| `surfaceDim` | `#D2DDDB` | neutral87 | `#0D1514` | neutral6 |

| `surfaceBright` | `#F6FBFA` | neutral98 | `#333B3A` | neutral24 |

| `surfaceContainerLowest` | `#FFFFFF` | neutral100 | `#08100F` | neutral4 |

| `surfaceContainerLow` | `#EDF6F4` | neutral96 | `#151D1C` | neutral10 |

| `surfaceContainer` | `#E6F0EF` | neutral94 | `#192220` | neutral12 |

| `surfaceContainerHigh` | `#E0EBE9` | neutral92 | `#242C2B` | neutral17 |

| `surfaceContainerHighest` | `#DAE5E3` | neutral90 | `#2E3735` | neutral22 |

| `onSurface` | `#151D1C` | neutral10 | `#DAE5E3` | neutral90 |

| `onSurfaceVariant` | `#3A4B48` | neutralVariant30 | `#B8CBC8` | neutralVariant80 |

| `outline` | `#697C79` | neutralVariant50 | `#829592` | neutralVariant60 |

| `outlineVariant` | `#B8CBC8` | neutralVariant80 | `#3A4B48` | neutralVariant30 |

| `inverseSurface` | `#2A3231` | neutral20 | `#DAE5E3` | neutral90 |

| `inverseOnSurface` | `#EAF3F2` | neutral95 | `#2A3231` | neutral20 |

| `inversePrimary` | `#89D7D6` | primary80 | `#1B6C67` | primary40 |

| `scrim` | `#000000` | neutral0 | `#000000` | neutral0 |

| `shadow` | `#000000` | neutral0 | `#000000` | neutral0 |



| Token | Clair | Sombre |

|---|---|---|

| `money.color` | `#664F0A` | `#F4BD48` |

| `money.onColor` | `#FFFFFF` | `#3B2F08` |

| `money.container` | `#FCDEAB` | `#57440A` |

| `money.onContainer` | `#221B05` | `#FCDEAB` |

| `success.color` | `#1E6F44` | `#92DAAB` |

| `success.onColor` | `#FFFFFF` | `#123923` |

| `success.container` | `#B8F3CB` | `#195333` |

| `success.onContainer` | `#0A2113` | `#B8F3CB` |

| `attention.color` | `#A13419` | `#F8B49D` |

| `attention.onColor` | `#FFFFFF` | `#57180D` |

| `attention.container` | `#FADBD0` | `#7C2412` |

| `attention.onContainer` | `#340D07` | `#FADBD0` |

| `water.color` | `#208883` | `#208883` |

| `water.band` | `#89D7D6` | `#5ABEBC` |

| `water.deep` | `#16514C` | `#113834` |

`money.color` en clair est au **ton 35** (or bruni), pas 40 : au ton 40 l'or donne 6,2:1 sur la surface ; au ton 35 il atteint 7,5:1, ce qui permet de l'employer pour un montant secondaire. **Les grands montants s'écrivent en `onSurface`** (≥ 13:1) ; l'or marque l'argent (pastille, conteneur, soulignement, flèche de variation), il ne porte pas seul le chiffre critique.

`attention` **est** la latérite (pas de teinte propre, voir `identite.md` §2). `water.*` sert au jumeau vivant : `color` l'eau, `band` la fourchette, `deep` sa limite.

### 2.3 Contrastes vérifiés par calcul

**92 paires, 0 échec**, en clair et en sombre (tableau complet : [`contrastes.md`](contrastes.md)). Ratio WCAG 2.x calculé sur les hexadécimaux livrés. Seuils :
- **7:1** pour `onSurface` sur toutes les surfaces (chiffres critiques), et pour le texte sur conteneur coloré (`onPrimaryContainer`…), sauf l'erreur (4,5:1) ;
- **4,5:1** pour le texte secondaire et le texte coloré ;
- **3:1** pour les bordures interactives (`outline`) et les objets graphiques (eau du jumeau), WCAG 1.4.11.

Les paires les plus justes :

| Mode | Seuil | Paire la plus faible | Ratio |
|---|---|---|---|
| clair | 3 | `outline` sur `surfaceContainerHighest` | 3,42 |
| clair | 4,5 | `success.color` sur `surfaceContainerHighest` | 4,78 |
| sombre | 3 | `outline` sur `surfaceContainerHighest` | 3,89 |
| sombre | 4,5 | `inversePrimary` sur `inverseSurface` | 4,81 |
| sombre | 7 | `onSecondaryContainer` sur `secondaryContainer` | 7,16 |

**Séparation des accents** (distance OKLab, détail dans `contrastes.md`) : latérite et framboise 0,099 en clair, 0,063 en sombre ; vert de succès et eau profonde 0,058 en clair. Ces paires restent proches : la règle ENF-5.6 (icône + mot) n'est pas négociable. **Point faible connu** : en clair, `tertiaryContainer` et `errorContainer` sont deux roses pâles à 0,028 l'un de l'autre ; un conteneur d'erreur porte donc toujours l'icône d'erreur et un titre explicite.

Non vérifié : le rendu sur écrans réels d'entrée de gamme (dalles TN, luminosité maximale en plein soleil) ; les ratios sont calculés en sRGB idéal.

### 2.4 Thème dynamique (Material You)

Proposé en option à partir d'Android 12. Il remplace `primary`, `secondary`, `tertiary` et les neutres, **jamais** les tokens de domaine (`money`, `success`, `attention`, `water`), la typographie, les formes ni le mouvement. Un « payé » reste vert même sous une primaire dynamique verte.

## 3. Typographie

Deux familles, toutes deux SIL OFL 1.1, toutes deux avec chiffres tabulaires (`tnum`), vérifiés dans les fichiers (`identite.md` §6) : **Sora** pour les titres et tous les chiffres, **Figtree** pour le texte.

| Style | Famille | Graisse | Taille / interligne (sp) |
|---|---|---|---|
| `displayLarge` / `Medium` / `Small` | Sora | 600 | 57/64, 45/52, 36/44 |
| `headlineLarge` / `Medium` / `Small` | Sora | 600 | 32/40, 28/36, 24/32 |
| `titleLarge` | Sora | 600 | 22/28 |
| `titleMedium` / `Small` | Figtree | 600 | 16/24, 14/20 |
| `bodyLarge` / `Medium` / `Small` | Figtree | 400 | 16/24, 14/20, 12/16 |
| `labelLarge` / `Medium` / `Small` | Figtree | 600 | 14/20, 12/16, 11/16 |

**Échelle numérique**, nommée par importance, **toujours en `tnum`** :

| Style | Famille | Graisse | Taille / interligne | Usage |
|---|---|---|---|---|
| `moneyHero` | Sora | 700 | 48/56 | Le chiffre de l'écran (valeur du lot, solde) |
| `moneyLarge` | Sora | 600 | 32/40 | Montant d'une carte |
| `moneyMedium` | Sora | 600 | 22/28 | Ligne de total |
| `moneySmall` | Figtree | 600 | 16/24 | Montant en liste |
| `figureRange` | Figtree | 500 | 14/20 | Fourchette « 230 – 241 » |
| `clock` | Sora | 600 | 14/20 | Heures du ruban et des tâches |

Le symbole « F » ou « FCFA » est posé par le formateur de la locale (espace insécable, ENF-6.3), jamais concaténé. À 200 % de taille de police (ENF-5.4), `moneyHero` passe sur deux lignes plutôt que de rétrécir.

## 4. Espacements et mise en page

Base 4 dp : `0, 4, 8, 12, 16, 20, 24, 32, 40, 48, 64` (`sys.spacing.0` à `16`).

| Classe de largeur | Seuil | Marge | Navigation |
|---|---|---|---|
| Compacte | 0 | 16 | Barre d'outils flottante (direction retenue, voir `directions/`) |
| Moyenne | 600 | 24 | Rail |
| Étendue | 840 | 24 | Rail large dépliable |
| Large / très large | 1200 / 1600 | 32 | Rail large + volet de support |

Cibles tactiles : **48 dp** minimum, **56 dp** pour Nourri, Mort et l'appétit (ENF-5.2). Prose plafonnée à 640 dp ; les formulaires et les listes ne sont **jamais** plafonnés : ils passent en deux colonnes ou en grille.

## 5. Formes (Material 3 Expressive)

Échelle lue dans androidx (`ShapeTokens.kt`, branche principale, 2026-12-09) :

| Token | dp | Usage chez Pisca |
|---|---|---|
| `extraSmall` | 4 | Pastilles de statut |
| `small` | 8 | Champs |
| `medium` | 12 | Bouton Nourri **pressé** |
| `large` | 16 | Lignes de tâche |
| `largeIncreased` | 20 | Volets |
| `extraLarge` | 28 | Cartes (conseiller, jumeau), menu de saisie, Nourri **fait** |
| `extraLargeIncreased` | 32 | Feuilles du bas |
| `extraExtraLarge` | 48 | Bouton de saisie déployé |
| `full` | pilule | Boutons, barre d'outils flottante, jauge |

Le changement de forme **porte un sens** : un bouton pilule qui devient carré arrondi quand on appuie, puis carte quand c'est fait. Les formes expressives (`MaterialShapes` : cookie, soft burst…) servent uniquement aux confirmations (« Nourri ✓ ») et aux états vides.

## 6. Élévation

Niveaux Material : 0, 1, 3, 6, 8, 12 dp. La profondeur se dit par la **teinte de surface** (`surfaceContainer*`). Ombre douce **en clair uniquement** (en sombre, une ombre grise salit la laque). La barre d'outils flottante et le bouton de saisie sont au niveau 3 ; rien ne dépasse le niveau 3 hors des dialogues.

## 7. Mouvement

Schéma **expressif** de Material 3. Paramètres de ressort lus dans androidx (`ExpressiveMotionTokens.kt`, `StandardMotionTokens.kt`, branche principale, 2026-12-09). On stocke les paramètres, pas un `SpringSpec` figé :

| Token | Amortissement | Raideur | Usage |
|---|---|---|---|
| `fastSpatial` | 0,6 | 800 | Bouton Nourri qui change de forme, menu de saisie qui se déploie |
| `defaultSpatial` | 0,8 | 380 | Cartes qui entrent, barre d'outils qui se rétracte |
| `slowSpatial` | 0,8 | 200 | Niveau d'eau du jumeau, fourchette qui se resserre |
| `fastEffects` | 1,0 | 3800 | Couleur d'un état pressé |
| `defaultEffects` | 1,0 | 1600 | Fondus, chiffre qui change |
| `slowEffects` | 1,0 | 800 | Signature du splash |

**Réduction des animations** (réglage système) : les ressorts spatiaux passent au schéma standard sans rebond (0,9), les animations décoratives sont coupées, les fondus restent. Le même interrupteur `animationsEnabled` sert aux tests d'image (une animation infinie fige une capture).

À vérifier au spike M1 : que ces valeurs sont celles de **Material3 1.5.0** sous Compose Multiplatform 1.13 (lues ici sur la branche principale d'androidx, pas sur l'étiquette de version).

### Catalogue des animations signature

| # | Déclencheur | Animation | Token |
|---|---|---|---|
| M1 | Appui sur « Nourri » | Pilule → carré arrondi pressé → carte « Nourri ✓ » ; retour haptique | `fastSpatial` |
| M2 | Saisie d'un mort | Le montant de la valeur du lot glisse (« −1 450 F ») puis se pose | `defaultEffects` |
| M3 | Pesée enregistrée | La bande de fourchette du jumeau se resserre | `slowSpatial` |
| M4 | Bouton de saisie | Le bouton s'étire en menu ; les entrées arrivent en cascade de 30 ms | `fastSpatial` |
| M5 | Défilement | La barre d'outils flottante se rétracte en pastille, revient au moindre retour vers le haut | `defaultSpatial` |
| M6 | Heure qui passe | Le repère « maintenant » du ruban avance, sans animation continue (une fois par minute) | aucune |

Une animation hors de ce catalogue n'a rien à faire dans l'app.

## 8. Tokens de composants

Dans `tokens.json` → `comp` : `feedButton` (56 dp, pilule, pressé `medium`, fait `extraLarge`), `quickEntry` (bouton 80 dp, entrées 56 dp), `advisorCard`, `taskRow` (72 dp), `costGauge` (12 dp), `figureRange` (bande à 28 % d'opacité), `floatingToolbar` (64 dp, à 16 dp du bas), `dayRibbon` (108 dp, deux couloirs pour les événements à moins de 70 min), `tankTwin`. Détail dans [`composants.md`](composants.md).
