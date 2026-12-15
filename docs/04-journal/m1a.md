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

APK `release` universel : **6 408 436 octets** avec les 16 instances statiques, mesuré sur un build propre (`clean` puis `assembleRelease` sur `main` à 0a98de7), le même chiffre que la CI. Le premier chiffre écrit ici, 6 697 195, venait d'un build incrémental où restaient les anciennes polices variables (remarque de la Revue sur la PR #12). Pour comparaison : 5 931 160 sans polices, comme au spike ; 6 170 144 avec les six polices variables de la première version ; ces deux chiffres viennent de builds incrémentaux et n'ont pas été remesurés. detekt : 0 remarque sur chaque jeu de sources.

## 2. Écarts et décisions

- **Modules.** `core:ui` et `core:testing` ne sont pas créés dans ce lot. Un module apparaît avec son premier consommateur, pour qu'aucun module ne soit vide (méthode : « un module déclaré et jamais importé ») :
  - `core:testing` (`FixedClock`, bases en mémoire) arrive en M1b, avec le test à deux fermes ;
  - `core:ui` (états communs, formateurs) arrive en M1c.

  Le graphe de `modules.md` se remplit donc lot par lot. **Accordé par la coordination le 2026-12-15** : `core:testing` en M1b, `core:ui` en M1c, chacun avec son premier consommateur.
- **Gardes en Konsist, et non en Lint ou detekt.** detekt reste non bloquant (ADR-001 §3.3). Une règle Lint ne verrait que la variante Android et demanderait `lint-api`, absent de l'ADR-001. Konsist lit toutes les sources et casse `check`. `tests.md` §2.4 est mis à jour en ce sens.
- **Téléchargements.** Accord du fondateur relayé par la coordination le 2026-12-15 (« Oui, les deux »), puis confirmé directement : artefact `images-de-reference`, six polices, fontTools. Chaque téléchargement dans un dossier vide hors du dépôt ; scripts lancés avec `python -I`.
- **Polices en instances statiques, seuil porté à 1,1 Mo (revue de la PR #12, B2).** La première version embarquait six polices variables (595 Ko) et réglait chaque graisse par `FontVariation.Settings`. Or Compose n'applique ces réglages qu'à partir de l'API 26 : sous Android 7.0 et 7.1 (`minSdk` 24), `AndroidAssetFont.doLoad` charge le fichier par `Typeface.createFromAsset`, sans eux. Tout le texte y serait sorti à la graisse par défaut du fichier : 400 pour cinq polices, 700 pour Fraunces. Vérifié dans le bytecode de `ui-text-android` 1.13.0, la version que résout l'app (`SDK_INT < 26` → `createFromAsset`), et non plus seulement dans les sources 1.11.4 lues par la Revue.

  Options mesurées sur les sous-ensembles et envoyées à la coordination : variables + statiques pour l'API 24 et 25, 1 659 748 octets ; statiques seuls, 1 064 324 ; statiques avec Inter en 400 et 600 seulement, 787 432 ; Net retiré sous Android 7, 1 106 192 au total.

  **Décision du fondateur du 2026-12-15 (« Limite à 1,1 Mo »), qui remplace celle du 2026-12-10 (1 Mo, `identite.md` §6.1) : instances statiques seules, sur toutes les plateformes, et seuil porté à 1,1 Mo.** Une instance par famille et par graisse que l'échelle lui demande, soit 16 fichiers et **1 064 232 octets** ; les fichiers variables sont retirés. La liste vient de `tokens.json`, par `graisses_par_face` (`tokens_kotlin.py`). `polices.py` produit les fichiers à partir de cette liste, et `tokens.py` écrit `tokens/EmbeddedFonts.kt`, qui les charge. Un même chemin de rendu, d'Android 7 au web. L'écart d'abord retenu pour Inter (variable, 219 Ko) n'a plus d'objet. Les axes autres que la graisse restent figés : taille optique 14 pour Inter, 36 pour Fraunces ; SOFT 0 et WONK 1 pour Fraunces, leurs valeurs par défaut, lues dans la table `fvar` de Fraunces 1.000 (SOFT de 0 à 100, WONK de 0 à 1).
- **Images de référence.** 18 images (10 de la galerie, 8 de la typographie), enregistrées sous Ubuntu par `roborazzi-record` (run 49595913788, sur le commit 19cb5bc), téléchargées, relues une à une, puis versionnées. Réenregistrées après le passage aux instances statiques (run 49646874648, commit b2e1765) : mêmes tailles, mêmes graisses, seuls les bords des glyphes changent (de 1 274 à 9 254 pixels par image, arrondi des contours) ; relues une à une à nouveau. L'ancienne image `theme.png` du spike est retirée : la galerie la remplace. Sous Windows, `verifyRoborazziJvm` échoue comme prévu (`ci.md` §2) : de 0,7 à 1,8 % de pixels différents, tous sur le texte, et 2 à 4 px de hauteur en plus sur les images typographiques (métriques du texte, polices de repli des lettres camerounaises). La comparaison qui fait foi est celle de la CI, sous Ubuntu.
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

| Famille | Version (table name) | Dépôt amont (METADATA.pb) | Source (octets) | Graisses embarquées | Embarquée (octets) | tnum | ɛ ɔ ŋ ə et capitales |
|---|---|---|---|---|---|---|---|
| Sora | 2.000 | sora-xor/sora-font | 111 400 | 600, 700 | 102 264 | oui | ŋ Ŋ |
| Figtree | 2.002 | googlefonts/figtree | 62 712 | 400, 500, 600, 700 | 138 032 | oui | ŋ Ŋ |
| Atkinson Hyperlegible Next | 2.001 | googlefonts/atkinson-hyperlegible-next | 114 552 | 400, 500, 600, 700 | 167 300 | oui | aucune |
| Manrope | 4.505 | googlefonts/manrope | 164 700 | 600 | 52 768 | oui | ŋ ə Ŋ |
| Inter | 4.001 | googlefonts/inter | 876 576 | 400, 500, 600, 700 | 553 520 | oui | toutes |
| Fraunces | 1.000 | undercasetype/Fraunces | 360 440 | 600 | 50 348 | **non** (titres seulement) | ŋ ə Ŋ Ə |
| **Total** | | | 1 690 380 | 16 fichiers | **1 064 232** | | |

Seuil : 1,1 Mo, décision du fondateur du 2026-12-15 (voir §2). **Mesuré : 1 064 232 octets, les quatre accords restent.** Le test `EmbeddedFontsTest` casse la build au-delà de 1 100 000 octets, et si les fichiers présents ne sont pas exactement ceux que charge `EmbeddedFonts.kt`.

Caractères **demandés** au sous-ensemble : ASCII, Latin-1, Latin étendu A, Ɛ ɛ Ɔ ɔ Ə ə, diacritiques combinants (tons), espaces fines, tirets, guillemets, symboles monétaires, ≈ ≤ ≥ −. Une police ne garde que ceux qu'elle dessine ; les autres viennent de la police du système. Toutes les fonctions OpenType sont gardées, le hinting est retiré.

Ce qui manque, lu dans les fichiers embarqués :

- **L'espace fine insécable U+202F**, que le formateur français met entre les milliers : seule Inter l'a. Dans les cinq autres polices, elle vient de la police du système ; sa largeur peut différer de celle des chiffres voisins.
- **« ≈ »** : absent de Sora et de Figtree.
- **Les diacritiques combinants des tons** (grave, aigu, circonflexe, caron, macron) : absents de Manrope. Un ton écrit en Net sur un titre vient de la police du système.

`polices.py` imprime ces tableaux à chaque passage. Sa sortie est reproductible : il garde la date de la source dans la table `head`, et deux passages donnent les mêmes octets (vérifié). Les fichiers embarqués ne se rejouent pas en CI, puisque les sources sont hors du dépôt ; leurs empreintes permettent de voir un fichier changé à la main :

| Fichier embarqué | Octets | SHA-256 | Caractères demandés mais absents |
|---|---|---|---|
| sora_600.ttf | 51 156 | `eed5b5bebf63d1e691ace0770052a69e75fd6e047f580df7a3c4f378376ad734` | U+202F (espace des milliers), ≈ |
| sora_700.ttf | 51 108 | `edc3aeea47b63402512ac0575601bf85b3c14699c68f2c9343311faf80518086` | U+202F (espace des milliers), ≈ |
| figtree_400.ttf | 34 496 | `7cdc4f823e32807969ca29bda5bad7e496125833065fa1267e789f1ece4542fe` | U+202F (espace des milliers), ≈ |
| figtree_500.ttf | 34 504 | `277f4d0ccd57cb3b2e18587031f472f785287133ca157872623a7bea421fe2bd` | U+202F (espace des milliers), ≈ |
| figtree_600.ttf | 34 516 | `b0b702685cbd596a00c7f27380f3aaf1d495131692a1320839e94ea48a5bbbd1` | U+202F (espace des milliers), ≈ |
| figtree_700.ttf | 34 516 | `330e79407128f1b90473586fcd95b4acc36235b92124bce1b9565337c0c9d956` | U+202F (espace des milliers), ≈ |
| atkinson_hyperlegible_next_400.ttf | 41 884 | `c8d3eee38e2dd98be059a9211c14c91f151a0739bd2424a4eb2b711b2a687765` | U+202F (espace des milliers) |
| atkinson_hyperlegible_next_500.ttf | 41 840 | `71b891ca91b7b4e34a1804d72cc739a9ff3bfb4e14ec845f8aff0160fe9b5ba5` | U+202F (espace des milliers) |
| atkinson_hyperlegible_next_600.ttf | 41 772 | `150dfe8bf93492a3416ee0b3cfb07bfc24e2b2e504d6bf4dc8a36b4aa201e517` | U+202F (espace des milliers) |
| atkinson_hyperlegible_next_700.ttf | 41 804 | `7697d2e5c19b454f2c765ac7c34423d0655bda345c2ffe972a26ab79ba88e1cf` | U+202F (espace des milliers) |
| manrope_600.ttf | 52 768 | `6814fd72f253ba0e42661f080d1402f808affd150aab05523cf54eca2e5c913a` | U+202F (espace des milliers), ton grave, ton aigu, ton circonflexe, ton caron, ton macron |
| inter_400.ttf | 138 072 | `41f3ce95658b534a04b177e65212d56e8477517b83bbefecf40abc8e2b283556` | aucun |
| inter_500.ttf | 138 228 | `ad6808d867f6d9ad24f2a9a7d1d54e9e6602f65f6c74c65656be4ad40d7487f9` | aucun |
| inter_600.ttf | 138 556 | `c0e2d8a8cd73341d7dc9ca4ad00ebeaa843ec7e9b2110d413fc894c1d1c7531a` | aucun |
| inter_700.ttf | 138 664 | `f41bb1dd3455bd968c9b17e3ed9185b18727fc96f87686ede112ba20cee7e472` | aucun |
| fraunces_600.ttf | 50 348 | `cde75c6489b7e71c313a5c6f6c9542072f49d0e9a69030ca1babf6a6e59bb84c` | U+202F (espace des milliers) |

Épreuve des tests de polices (violation, puis retrait) :

| Violation | Résultat |
|---|---|
| Chaleureux confie ses chiffres à Fraunces | `Chaleureux : fraunces.ttf sans « tnum »` FAILED |
| `OFL-figtree.txt` retiré | `licence absente : OFL-figtree.txt` FAILED |
| Un fichier `orpheline.ttf` de 500 000 octets ajouté | `polices : [..., orpheline.ttf, ...]` FAILED |

Rejouée après le passage aux instances statiques :

| Violation | Résultat |
|---|---|
| 40 000 octets ajoutés à `inter_700.ttf` (total 1 104 232) | `polices : 1104232 octets, au-delà du seuil de 1100000` FAILED |
| `manrope_700.ttf` ajouté, que le code ne charge pas | `polices : [...], attendu [...]` FAILED |
| `sora_700.ttf` retiré | la compilation échoue : `Res.font.sora_700` n'existe plus |
| Chaleureux confie ses chiffres à Fraunces | `Chaleureux : fraunces_600.ttf sans « tnum »` FAILED |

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
- **Android 7 (API 24 et 25).** Aucun émulateur de cette version sur la machine : seules des images système 30 à 36 sont installées, et en télécharger une demande un accord. Les instances statiques ne dépendent plus des réglages de variation, mais le rendu sur Android 7 n'est pas vu.
- **Échelle non linéaire d'Android 14 sur un appareil.** Le thème laisse passer la densité de la plateforme, et `ThemeTextScaleTest` le prouve avec une densité non linéaire simulée. La courbe réelle d'Android 14 n'est pas vue sur un émulateur.
- **Poids dans l'APK par ABI.** Mesuré sur l'APK universel seulement : 5 931 160 octets sans polices, 6 408 436 avec les instances statiques, sur build propre (+477 Ko ; +238 Ko par rapport aux polices variables, mesurées sur un build incrémental). Pas d'App Bundle ni de découpage par ABI dans ce lot.
