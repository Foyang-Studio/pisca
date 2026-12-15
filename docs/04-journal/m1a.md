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
| 6. Mouvement | `PiscaMotion` : ressorts expressifs, ressorts standard en mouvement réduit, fondus inchangés, ambiance coupée, montée nulle, haptique conservée. `LocalReducedMotion`. Réglage système lu sur Android (échelle d'animation à 0) et sur le web (`prefers-reduced-motion`). Le `MotionScheme` de Material suit les mêmes ressorts | `PiscaMotionTest` (5 tests) |
| 7. Galerie | `gallery/DesignSystemGallery.kt` : rôles, escalier des surfaces, domaine, eau, chiffres tabulaires. Deux previews (clair, sombre) paramétrées par palette, et 10 tests d'image | `GalleryScreenshotTest` |
| Thème | `PiscaTheme(palette, darkTheme, textScale, reducedMotion)` ; `PiscaTheme.domain`, `.numeric`, `.motion`. Taille du texte : multipliée par la taille système, bornée aux pas des tokens | Compilé sur Android, JVM et web |

Build locale (Windows), le 2026-12-15 :

```
./gradlew spotlessCheck checkVersionsAgainstAdr check verifyRoborazziJvm koverVerify :androidApp:lintDebug :webApp:compileKotlinWasmJs :androidApp:assembleRelease
BUILD SUCCESSFUL
```

APK `release` universel : 5 931 160 octets (5,93 Mo, comme au spike). detekt : 0 remarque sur chaque jeu de sources.

## 2. Écarts et décisions

- **Modules.** `core:ui` et `core:testing` ne sont pas créés dans ce lot. Un module apparaît avec son premier consommateur, pour qu'aucun module ne soit vide (méthode : « un module déclaré et jamais importé ») :
  - `core:testing` (`FixedClock`, bases en mémoire) arrive en M1b, avec le test à deux fermes ;
  - `core:ui` (états communs, formateurs) arrive en M1c.

  Le graphe de `modules.md` se remplit donc lot par lot. **Accordé par la coordination le 2026-12-15** : `core:testing` en M1b, `core:ui` en M1c, chacun avec son premier consommateur.
- **Gardes en Konsist, et non en Lint ou detekt.** detekt reste non bloquant (ADR-001 §3.3). Une règle Lint ne verrait que la variante Android et demanderait `lint-api`, absent de l'ADR-001. Konsist lit toutes les sources et casse `check`. `tests.md` §2.4 est mis à jour en ce sens.
- **Typographie (étape 5) : en attente.** Le téléchargement des polices et l'installation de fonttools attendent l'accord du fondateur. D'ici là, le thème garde Sora (déjà dans le dépôt depuis le spike) pour les titres et les chiffres, et la police du système pour le texte courant.
- **Images de référence : en attente.** Elles se font sous Ubuntu (`ci.md` §2). Le workflow `roborazzi-record` les produit ; le téléchargement de l'artefact attend un accord. L'ancienne image `theme.png` du spike est retirée : la galerie la remplace.
- **Générateur et fins de ligne.** Les fichiers Kotlin générés prennent la fin de ligne du système, comme les autres sorties de `tokens.py` : Spotless l'exige sous Windows, et Git normalise en LF.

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
- **Images de référence sous Ubuntu.** Les 10 images ont été relues dans leur rendu Windows seulement.
- **Gardes par lecture de texte.** Elles peuvent manquer une forme écrite autrement, par exemple une couleur construite par une fonction maison. La revue reste le filet.
- **Taille du texte à 200 %.** Aucun test d'image à `fontScale` 2,0 dans ce lot : il arrive avec les composants (M1c).
