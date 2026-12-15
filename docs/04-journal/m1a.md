# Journal du lot M1a : socle et design system

- Brief : `.team/briefs/m1.md` (lot M1a). Porte : `docs/03-architecture/jalons.md` §2, M1.
- Début de M1 : **2026-12-15**. La vitesse de M1 se compte à partir de cette date.
- PR visée : 2026-12-23 (fourchette du 21 au 29 décembre).

## 1. Ce qui est fait

| Étape | Contenu | Preuve |
|---|---|---|
| 1. Modules | Aucun module créé dans ce lot (voir §2) | Graphe inchangé |
| 2. Gardes R2, R4, R9 | `konsist/.../DesignSystemRulesTest.kt`. R2 : `Text("…")` en dur. R4 : couleur, dimension, durée littérales. R9 : chaque `@Preview` a son test d'image | Violations volontaires, §3 |
| 3. Tokens Kotlin | `docs/02-design/outils/tokens_kotlin.py`, appelé par `tokens.py`. Il écrit `core/designsystem/.../tokens/` (10 fichiers) et des données de parité en `commonTest`. Le job « Packs et tokens » compare aussi ces fichiers | `git diff` vide après `tokens.py` ; Spotless et detekt sans remarque sur le code généré |
| 4. Palettes | 4 palettes statiques et la Dynamique, en clair et en sombre. Le générateur OKLCH est porté en Kotlin (`color/Oklch.kt`, `TonalRamps.kt`, `DynamicColorScheme.kt`). Couleur source sur Android 12+ : `system_accent1_600`. Retour à Eau profonde sans couleur source | `ColorParityTest` : 6 couleurs sources × 2 modes, rôle par rôle, **égalité exacte** avec `tokens.py`. Balayage 24 teintes × 2 chromas × 2 modes, toutes les paires de contraste de `tokens.py` tenues |
| 5. Typographie | Quatre accords (`PiscaTypePairing` : Pisca, Lisible, Net, Chaleureux), générés depuis `sys.typePairings`. Six polices réduites par `docs/02-design/outils/polices.py` (fontTools). Les chiffres passent par la face `num` de l'accord ; plafond de 200 % appliqué à la taille combinée, sans remplacer la densité de la plateforme | `EmbeddedFontsTest` lit la table GSUB des fichiers embarqués (« tnum »), la licence de chaque police et le poids total ; `TypeTokensTest` (5 tests) ; `ThemeTextScaleTest` (3 tests) ; 8 images (4 accords à 100 % et à 200 %) |
| 6. Mouvement | `PiscaMotion` : ressorts expressifs, ressorts standard en mouvement réduit, fondus inchangés, ambiance coupée, montée nulle, haptique conservée. `LocalReducedMotion`. Réglage système lu sur Android (échelle d'animation à 0) et sur le web (`prefers-reduced-motion`). Le `MotionScheme` de Material suit les mêmes ressorts | `PiscaMotionTest` (5 tests) |
| 7. Galerie | `gallery/DesignSystemGallery.kt` : rôles, escalier des surfaces, domaine, eau, chiffres tabulaires. Deux previews (clair, sombre) paramétrées par palette, et 10 tests d'image | `GalleryScreenshotTest` |
| Thème | `PiscaTheme(palette, darkTheme, textScale, reducedMotion)` ; `PiscaTheme.domain`, `.numeric`, `.motion`. Taille du texte : multipliée par la taille système, bornée aux pas des tokens | Compilé sur Android, JVM et web |

Build locale (Windows), le 2026-12-15, sans la comparaison d'images (qui se fait sous Ubuntu, voir §2) :

```
./gradlew spotlessCheck checkVersionsAgainstAdr check koverVerify :androidApp:lintDebug :webApp:compileKotlinWasmJs :androidApp:assembleRelease
BUILD SUCCESSFUL
```

APK `release` universel : 6 170 144 octets avec les six polices (5 931 160 avant, comme au spike). detekt : 0 remarque sur chaque jeu de sources.

## 2. Écarts et décisions

- **Modules.** `core:ui` et `core:testing` ne sont pas créés dans ce lot. Un module apparaît avec son premier consommateur, pour qu'aucun module ne soit vide (méthode : « un module déclaré et jamais importé ») :
  - `core:testing` (`FixedClock`, bases en mémoire) arrive en M1b, avec le test à deux fermes ;
  - `core:ui` (états communs, formateurs) arrive en M1c.

  Le graphe de `modules.md` se remplit donc lot par lot. **Accordé par la coordination le 2026-12-15** : `core:testing` en M1b, `core:ui` en M1c, chacun avec son premier consommateur.
- **Gardes en Konsist, et non en Lint ou detekt.** detekt reste non bloquant (ADR-001 §3.3). Une règle Lint ne verrait que la variante Android et demanderait `lint-api`, absent de l'ADR-001. Konsist lit toutes les sources et casse `check`. `tests.md` §2.4 est mis à jour en ce sens.
- **Téléchargements.** Accord du fondateur relayé par la coordination le 2026-12-15 (« Oui, les deux »), puis confirmé directement : artefact `images-de-reference`, six polices, fontTools. Chaque téléchargement dans un dossier vide hors du dépôt ; scripts lancés avec `python -I`.
- **Typographie : Inter réduite autrement que prévu.** `identite.md` §6.1 prévoyait, si Inter dépassait 300 Ko après sous-ensemble, des instances statiques 400 et 600. Mesuré : 369 Ko avec ses deux axes. Deux instances statiques auraient pesé 277 Ko et perdu les graisses 500 et 700 de l'échelle. Retenu : axe de taille optique figé (14, sa valeur par défaut), axe de graisse gardé de 400 à 700 : **219 Ko**, toutes les graisses. Le même traitement s'applique aux six familles (graisse réduite à l'intervalle des graisses de `tokens.json`) ; Fraunces a sa taille optique figée à 36, celle des titres, et SOFT et WONK à leur valeur par défaut, lue dans la table `fvar` de Fraunces 1.000 : SOFT 0 (de 0 à 100) et WONK 1 (de 0 à 1). `polices.py` les écrit explicitement, `'SOFT': 0, 'WONK': 1`.
- **Images de référence.** 18 images (10 de la galerie, 8 de la typographie), enregistrées sous Ubuntu par `roborazzi-record` (run 49595913788, sur le commit 19cb5bc), téléchargées, relues une à une, puis versionnées. L'ancienne image `theme.png` du spike est retirée : la galerie la remplace. Sous Windows, `verifyRoborazziJvm` échoue comme prévu (`ci.md` §2) : de 0,7 à 1,8 % de pixels différents, tous sur le texte, et 2 à 4 px de hauteur en plus sur les images typographiques (métriques du texte, polices de repli des lettres camerounaises). La comparaison qui fait foi est celle de la CI, sous Ubuntu.
- **Taille du texte : plafond éprouvé, densité de la plateforme gardée (revue de la PR #12, B1 et C2).** Le thème remplaçait la densité par `Density(density, fontScale × taille de l'app)`. Deux défauts :
  - Le plafond de 200 % n'avait aucun test qui morde (B1). Les images « 200 » fixent la taille système à 2,0 et celle de l'app à 1,0 : le produit vaut 2,0, plafond ou pas.
  - Une densité construite à la main perd la conversion non linéaire d'Android 14 (C2). À 200 %, un titre de 48 sp serait passé à 96 sp au lieu de grossir moins que le texte courant.

  Correction : le thème ne touche plus la densité. La taille de l'app multiplie les tailles des styles (`appTextScale`, bornée pour que le produit avec la taille système reste sous 200 %), et la taille système s'applique ensuite par la densité de la plateforme, avec sa courbe. `ThemeTextScaleTest` (3 tests) :
  - taille système 2,0 × app 1,3 : le texte courant sort à 200 %, pas à 260 % ;
  - sous le plafond, le produit s'applique ;
  - une densité non linéaire fournie au thème est celle que lisent les composables, et un titre suit sa courbe.

  Épreuve : `min` retiré, le premier test casse ; densité reconstruite à la main, le troisième casse.
- **Générateur et fins de ligne.** Les fichiers Kotlin générés prennent la fin de ligne du système, comme les autres sorties de `tokens.py` : Spotless l'exige sous Windows, et Git normalise en LF.

### Les polices embarquées

Sources : dépôt `github.com/google/fonts`, commit `99c71a05dd6b9e1224bd42d3ecef52ad91f72f65`, dossiers `ofl/<famille>/`, fichiers droits seulement (pas d'italique). Licence : SIL Open Font License 1.1 pour les six, `OFL.txt` copié à côté de chaque police (`composeResources/font/OFL-<nom>.txt`). Outil : fontTools 4.69.1 (PyPI).

| Famille | Version (table name) | Dépôt amont (METADATA.pb) | Source (octets) | Embarquée (octets) | tnum | ɛ ɔ ŋ ə et capitales |
|---|---|---|---|---|---|---|
| Sora | 2.000 | sora-xor/sora-font | 111 400 | 80 848 | oui | ŋ Ŋ |
| Figtree | 2.002 | googlefonts/figtree | 62 712 | 53 648 | oui | ŋ Ŋ |
| Atkinson Hyperlegible Next | 2.001 | googlefonts/atkinson-hyperlegible-next | 114 552 | 69 748 | oui | aucune |
| Manrope | 4.505 | googlefonts/manrope | 164 700 | 86 060 | oui | ŋ ə Ŋ |
| Inter | 4.001 | googlefonts/inter | 876 576 | 218 856 | oui | toutes |
| Fraunces | 1.000 | undercasetype/Fraunces | 360 440 | 86 264 | **non** (titres seulement) | ŋ ə Ŋ Ə |
| **Total** | | | 1 690 380 | **595 424** | | |

Budget de `identite.md` §6.1 : 700 Ko visés, Net retiré au-delà de 1 Mo. **Mesuré : 595 Ko, les quatre accords restent.** Le test `EmbeddedFontsTest` casse la build au-delà de 1 000 000 octets.

Caractères **demandés** au sous-ensemble : ASCII, Latin-1, Latin étendu A, Ɛ ɛ Ɔ ɔ Ə ə, diacritiques combinants (tons), espaces fines, tirets, guillemets, symboles monétaires, ≈ ≤ ≥ −. Une police ne garde que ceux qu'elle dessine ; les autres viennent de la police du système. Toutes les fonctions OpenType sont gardées, le hinting est retiré.

Ce qui manque, lu dans les fichiers embarqués :

- **L'espace fine insécable U+202F**, que le formateur français met entre les milliers : seule Inter l'a. Dans les cinq autres polices, elle vient de la police du système ; sa largeur peut différer de celle des chiffres voisins.
- **« ≈ »** : absent de Sora et de Figtree.
- **Les diacritiques combinants des tons** (grave, aigu, circonflexe, caron, macron) : absents de Manrope. Un ton écrit en Net sur un titre vient de la police du système.

`polices.py` imprime ce tableau à chaque passage, avec l'empreinte de chaque fichier (voir plus bas).

Épreuve des tests de polices (violation, puis retrait) :

| Violation | Résultat |
|---|---|
| Chaleureux confie ses chiffres à Fraunces | `Chaleureux : fraunces.ttf sans « tnum »` FAILED |
| `OFL-figtree.txt` retiré | `licence absente : OFL-figtree.txt` FAILED |
| Un fichier `orpheline.ttf` de 500 000 octets ajouté | `polices : [..., orpheline.ttf, ...]` FAILED |

## 3. Les gardes mordent (violation volontaire, puis retrait)

Chaque ligne a été ajoutée seule, `./gradlew :konsist:test` lancé, puis la ligne retirée.

| Garde | Ligne ajoutée | Résultat |
|---|---|---|
| R2 | `Text("Bonjour")` dans `TodayScreen.kt` | `R2 - aucun texte visible écrit en dur… FAILED` |
| R4 couleur | `Color(0xFF00FF00)` dans `TodayScreen.kt` | `R4 - aucune couleur littérale… FAILED` |
| R4 dimension | `16.dp` dans `TodayScreen.kt` | `R4 - aucune dimension littérale… FAILED` |
| R4 durée | `tween<Float>(300)` dans `TodayScreen.kt` | `R4 - aucune durée d'animation littérale FAILED` |
| R4 durée | `tween<Float>(durationMillis = 300)` | Même échec |
| R9 | `@Preview fun OrphanPreview()` sans test | `R9 - chaque preview a son test d'image FAILED` |

Après retrait : `BUILD SUCCESSFUL`.

La première version de la garde de durée **ne mordait pas** sur `tween<Float>(300)`, à cause de l'argument de type. La preuve l'a montré ; l'expression est corrigée.

**Après la revue de la PR #12.** La Revue a trouvé douze formes courantes qui passaient (C1), et R9 ne voyait que `@Preview` (C3). Les gardes sont élargies ; chaque ligne ci-dessous a été ajoutée seule dans `TodayScreen.kt`, puis retirée :

| Garde | Ligne ajoutée | Résultat |
|---|---|---|
| R2 | `Text(modifier = Modifier, text = "Bonjour")` | R2 FAILED |
| R2 | `Icon(icon, contentDescription = "Fermer")` | R2 FAILED |
| R2 | `Label(title = "Valider")` | R2 FAILED |
| R4 couleur | `Color.Red` | R4 couleur FAILED |
| R4 couleur | `Color(255, 0, 0)` | R4 couleur FAILED |
| R4 couleur | `Color(red = 1f, green = 0f, blue = 0f)` | R4 couleur FAILED |
| R4 dimension | `(8 * 2).dp` | R4 dimension FAILED |
| R4 dimension | `Dp(value = 16f)` | R4 dimension FAILED |
| R4 dimension | `TextUnit(16f, TextUnitType.Sp)` | R4 dimension FAILED |
| R4 mouvement | `spring<Float>(dampingRatio = 0.5f, stiffness = 300f)` | `R4 - aucune spécification d'animation hors du design system` FAILED |
| R4 mouvement | `tween<Float>(durationMillis = DURATION)`, constante locale | même échec |
| R4 mouvement | `snap<Float>(150)` | R4 durée et R4 mouvement FAILED |
| R9 | `@Preview annotation class PiscaPreviews`, puis `@PiscaPreviews fun OrphanComposedPreview()` sans test | R9 FAILED |
| R9 | `@PreviewLightDark fun OrphanLibraryPreview()` sans test | R9 FAILED |

Les quatre violations d'origine (`Text("Bonjour")`, `Color(0xFF00FF00)`, `16.dp`, `tween<Float>(300)`) ont été rejouées sur les gardes élargies : elles échouent toujours. Après retrait : `BUILD SUCCESSFUL`.

Ce que les gardes élargies ont trouvé dans le code existant :

- **Le titre de la fenêtre desktop**, `title = "Pisca"` : une vraie violation de R2. Il passe désormais par `stringResource(Res.string.app_name)`.
- **Le générateur OKLCH** (`color/`) écrit `Color.Black`, `Color.White` et `Color(red = rgb[0], …)` : les tons 0 et 100 sont le noir et le blanc, et le reste est calculé. Ce dossier est exclu de la garde de couleur, comme les tokens générés : il calcule les couleurs, il n'en choisit aucune.

## 4. Non vérifié à ce stade

- **Dynamique sur un vrai téléphone Android 12+.** Le choix de `system_accent1_600` comme couleur source n'est vérifié sur aucun appareil, ni le renouvellement après un changement de fond d'écran.
- **Réglage système des animations sur Android.** Il n'est lu qu'au changement de configuration : une échelle remise à 0 pendant que l'app tourne n'est prise en compte qu'au prochain changement de configuration.
- **Réglage `prefers-reduced-motion` sur le web.** Il est compilé, mais aucune page n'a été lancée dans un navigateur.
- **Desktop.** Il n'a pas de réglage système lu : seul l'interrupteur de l'app compte. L'app desktop n'a pas été lancée dans ce lot.
- **Gardes par lecture de texte.** Elles peuvent manquer une forme écrite autrement, par exemple une couleur construite par une fonction maison. La revue reste le filet.
- **Taille du texte à 200 %** : vérifiée sur la galerie typographique seulement. Les composants et les écrans auront leurs images à 200 % avec eux (M1c et après).
- **Lettres camerounaises absentes d'une police** : elles tombent sur la police du système. Vu dans les images de la JVM, pas sur Android (Roboto ou Noto attendus).
- **Axes figés.** La taille optique d'Inter est figée à 14 : `moneyHero` (48 sp) en Net n'a pas le dessin optique d'affichage. Fraunces est figée à 36. Écart visuel non jugé sur appareil.
- **Police variable sur Android.** `FontVariation.Settings` est passé à chaque instance ; le rendu des graisses intermédiaires n'est vu que sur la JVM.
- **Poids dans l'APK par ABI.** Mesuré sur l'APK universel seulement : 5 931 160 octets avant les polices, 6 170 144 après (+239 Ko, les polices se compressent). Pas d'App Bundle ni de découpage par ABI dans ce lot.
