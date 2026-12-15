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
| 5. Typographie | Quatre accords (`PiscaTypePairing` : Pisca, Lisible, Net, Chaleureux), générés depuis `sys.typePairings`. Six polices réduites par `docs/02-design/outils/polices.py` (fontTools). Les chiffres passent par la face `num` de l'accord ; plafond de 200 % appliqué à la taille combinée | `EmbeddedFontsTest` lit la table GSUB des fichiers embarqués (« tnum »), la licence de chaque police et le poids total ; `TypeTokensTest` (5 tests) ; 8 images (4 accords à 100 % et à 200 %) |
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
- **Typographie : Inter réduite autrement que prévu.** `identite.md` §6.1 prévoyait, si Inter dépassait 300 Ko après sous-ensemble, des instances statiques 400 et 600. Mesuré : 369 Ko avec ses deux axes. Deux instances statiques auraient pesé 277 Ko et perdu les graisses 500 et 700 de l'échelle. Retenu : axe de taille optique figé (14, sa valeur par défaut), axe de graisse gardé de 400 à 700 : **219 Ko**, toutes les graisses. Le même traitement s'applique aux six familles (graisse réduite à l'intervalle des graisses de `tokens.json`) ; Fraunces a sa taille optique figée à 36, celle des titres, et SOFT et WONK à leur valeur par défaut.
- **Images de référence.** 18 images (10 de la galerie, 8 de la typographie), enregistrées sous Ubuntu par `roborazzi-record` (run 49595913788, sur le commit 19cb5bc), téléchargées, relues une à une, puis versionnées. L'ancienne image `theme.png` du spike est retirée : la galerie la remplace. Sous Windows, `verifyRoborazziJvm` échoue comme prévu (`ci.md` §2) : de 0,7 à 1,8 % de pixels différents, tous sur le texte, et 2 à 4 px de hauteur en plus sur les images typographiques (métriques du texte, polices de repli des lettres camerounaises). La comparaison qui fait foi est celle de la CI, sous Ubuntu.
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

Caractères gardés : ASCII, Latin-1, Latin étendu A, Ɛ ɛ Ɔ ɔ Ə ə, diacritiques combinants (tons), espaces fines, tirets, guillemets, symboles monétaires, ≈ ≤ ≥ −. Toutes les fonctions OpenType sont gardées, le hinting est retiré.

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
