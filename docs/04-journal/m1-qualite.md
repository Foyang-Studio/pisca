# Journal qualité de M1 : detekt bloquant

- **Décision** (coordination, 2026-12-16) : detekt casse le build. Un `ignoreFailures = true` contredit la règle de la méthode : une garde qui ne casse rien est une garde morte. La décision est inscrite dans l'avenant de l'ADR-001 (§8).
- **Origine.** La PR m1b-suite (#16) a trouvé 7 remarques `MagicNumber` dans `CrashJournal`. Elles étaient passées inaperçues parce que detekt tournait avec `ignoreFailures = true` depuis le spike.
- **Exigences de la Revue.** Prouver R6 et R12 en CI, et vérifier R12 sur tout `main`.

## 1. Ce qui change

| Quoi | Détail |
|---|---|
| Réglage | `ignoreFailures = false` : une remarque fait échouer `check`, et donc la CI |
| Résolution de types | `check` lançait les tâches par jeu de sources (`detektCommonMainSourceSet`…), qui analysent sans types. `ForbiddenMethodCall` (R6) n'y relevait rien : un `Thread.sleep(10)` passait. `check` dépend désormais de `detektMain` (modules JVM), `detektMainJvm` et `detektMainAndroid` (modules KMP, `commonMain` compris) |
| Remarques sans types, sur `main` | `CrashJournal` : 7 `MagicNumber`, corrigées par des indices nommés. `PackValidator.validate` : `CyclomaticComplexMethod` à 20 pour 14 permis, corrigée en découpant la fonction (enveloppe, grades, nœuds) ; ses 9 tests restent verts |
| Remarques avec types, sur `main` | `DataStoreActiveFarm` : `requireNotNull`. `PackLoader` : `checkNotNull` au lieu de `!!`. `LongParameterList` sur `PiscaTheme` et `ConfiguredPiscaTheme` : la règle ignore les composables, motif écrit dans `detekt.yml` (convention de Compose, paramètres nommés avec valeurs par défaut) |
| Baseline | Une seule : `config/detekt/baseline/designsystem-main.xml`, avec deux `UnusedImport` dans `core:designsystem` (`PiscaTheme.kt`, `TypeToken.kt`). Motif écrit dans le fichier : ce module est tenu par le lot M1c, dont la branche porte aussi ces imports. À retirer quand M1c les supprime. Les baselines vivent hors des sources des modules |
| R12 | `tests.md` citait une garde Konsist (« au plus une classe ou interface publique de premier niveau par fichier, hors `sealed` »). **Elle n'existait pas.** Et `MatchingDeclarationName` ne voit rien quand un fichier a deux classes. La garde est écrite dans `ArchitectureRulesTest`, et `main` la passe sans exception |
| Wasm (correction de la Revue) | Les tâches typées ne couvrent que JVM et Android : sans autre réglage, `wasmJsMain` n'était plus analysé (un `catch` vide y passait). `check` dépend aussi de `detektWasmJsMainSourceSet` et `detektWebMainSourceSet`, sans types : les règles typées ne s'appliquent pas au code Wasm (ADR-001 §8). En M6, R6 y reste tenue par Konsist |
| `webApp` | N'applique pas detekt (ni `pisca.quality`) : à brancher en M6, quand le module aura du code (décision de la coordination) |
| R12 et les `object` | Décision de la coordination : un `object` public est un concept ; les `companion object` ne comptent pas. Sur `main`, deux fichiers dépassaient : `PiscaDatabase.kt` (`PiscaDatabaseConstructor` déplacé dans son propre fichier) et `DimensionTokens.kt`, généré par `tokens.py` (une famille de tokens par fichier). Les fichiers qui portaient l'en-tête « // GÉNÉRÉ par » étaient exemptés. Exemption corrigée ensuite (§1.1). Violation volontaire (`Pond` et `object Ponds` dans un fichier) : FAILED |
| Documents | ADR-001 : ligne de detekt au §3.3 et avenant daté au §8. `tests.md` : lignes de R6 et R12, et paragraphe « Pourquoi Konsist » |

### 1.1 Exemption R12 des fichiers générés (PR m1-r12-generes)

La Revue l'a contournée : la garde écartait tout fichier dont le texte commence par « // GÉNÉRÉ par ». Un faux en-tête dans `core:model`, sur un fichier de deux classes publiques, passait le contrôle.

- **R12 exempte par chemin**, le même que R4 : le dossier `tokens/` de `core:designsystem`. La constante `GENERATED_TOKENS` est partagée par les deux gardes (`GeneratedTokens.kt`).
- **Le job « Packs et tokens » refuse un fichier en trop.** `tokens_kotlin.py` compare les fichiers de ses dossiers de sortie à la liste de ce qu'il écrit. Un fichier qu'il n'écrit pas fait échouer `tokens.py`, donc le job. Sans cela, un fichier écrit à la main dans `tokens/` échapperait à R4 et à R12.

| Commit | Violation | Run | Résultat |
|---|---|---|---|
| `2319b54` | `Herd.kt` dans `core:model` : « // GÉNÉRÉ par la main » puis deux classes publiques | 49692491227 | failure : Konsist R12 (le job des tokens passe) |
| `5bab4c8` | `ExtraTokens.kt` dans `tokens/`, avec l'en-tête du générateur | 49692820191 | failure : job « Packs et tokens », « Fichiers que tokens.py n'écrit pas » (le build passe : le dossier est exempté, d'où ce second contrôle) |
| `997c04f` | aucune, arbre propre | 49693320553 | success |

## 2. Preuves

**R4 n'est pas codée en detekt.** Elle l'est en Konsist (`DesignSystemRulesTest`, écart décidé en M1a). Les deux outils passent par `check`, la commande de la CI.

### 2.1 En local, `./gradlew check --continue`

| Violation volontaire dans un fichier de production | Résultat |
|---|---|
| `fish * 37` (`feature:today`) | detekt FAILED, `[MagicNumber]`, seul échec |
| `tween<Float>(300)`, `16.dp`, `Color(0xFF00FF00)`, `runBlocking { }` (`feature:today`) | Konsist FAILED : les quatre gardes R4 (durée, spécification d'animation, dimension, couleur) et R6 |
| `Thread.sleep(PAUSE_MS)` (`desktopApp`) | Sans types (`detektMainSourceSet`) : rien. Avec types (`detektMain`) : `[ForbiddenMethodCall]` FAILED. Konsist R6 : FAILED |
| Deux classes publiques, `Pond` et `Cage`, dans `Pond.kt` | Konsist R12 FAILED. detekt : rien |

### 2.2 En CI, sur la PR

Une violation par commit, retirée au commit suivant. La commande de la CI n'a pas `--continue` : chaque run montre la première garde qui casse.

| Commit | Violation | Run | Résultat |
|---|---|---|---|
| `bb8781e` | `fish * 37` et `Color(0xFF2E7D32)` | 49669817721 | failure : Konsist R4, couleur littérale |
| `b726525` | `fish * 37` seul | 49682143632 | failure : `detektMainAndroid`, `[MagicNumber]` |
| `f7b7dc5` | `Thread.sleep(10)`, par une constante nommée pour isoler R6 | 49682761524 | failure : `desktopApp:detektMain`, `[ForbiddenMethodCall]` « R6 : jamais de Thread.sleep » |
| `d0848c8` | deux classes publiques dans un fichier | 49683238938 | failure : Konsist R12 |
| `02ced42` | aucune, arbre propre | 49683786134 | success |
| `312e422` | `catch` vide dans `wasmJsMain` de `core:designsystem` (correction de la Revue) | 49688521897 | failure : `detektWasmJsMainSourceSet`, `[EmptyCatchBlock]` et `[SwallowedException]` |
| `b7b6052` | aucune, arbre propre | 49689283185 | success |

## 3. « N compiler errors found during analysis »

Élucidé avec `debug = true` sur `core:designsystem` (6 erreurs). Les six disent « expect and corresponding actual are declared in the same module » (`rememberWallpaperSeed`, `rememberSystemReducedMotion`) : la tâche typée compile `commonMain` et `jvmMain` comme un seul module, et chaque paire `expect`/`actual` y devient une erreur. `core:model`, qui n'a pas d'`expect`, n'en signale aucune. Seules ces déclarations sont touchées ; le reste du code est résolu, et `ForbiddenMethodCall` a bien relevé `Thread.sleep` en CI. C'est une limite de detekt sur les modules KMP. Rien à corriger ici ; le doublon Konsist sur R6 reste.

## 4. Non vérifié à ce stade

- **La composition exacte des 21 erreurs** de la tâche de baseline de `core:designsystem`. La tâche de `check`, `detektMainAndroid`, en signale 6, toutes des paires `expect`/`actual` (lues le 2026-12-16), comme `detektMainJvm`. La tâche de baseline n'applique pas l'exclusion de `/build/` : elle lit aussi le code généré des ressources Compose, ce qui ajoute des erreurs. Elle n'a pas été relancée, pour ne pas réécrire la baseline.
- **Valeurs littérales non relevées.** La configuration par défaut de `MagicNumber` n'a pas relevé `42` ni `300` dans des variables locales. R4 (durées) est tenue par Konsist.
- **La 2.0.0-alpha.7 est une préversion.** Une fausse remarque pourrait casser le build. Si cela arrive, elle va dans la baseline avec son motif, consigné dans l'ADR-001 §8.
