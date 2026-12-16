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
| Documents | ADR-001 : ligne de detekt au §3.3 et avenant daté au §8. `tests.md` : lignes de R6 et R12, et paragraphe « Pourquoi Konsist » |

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

## 3. Non vérifié à ce stade

- **Erreurs de compilation pendant l'analyse typée.** detekt signale « N compiler errors found during analysis », par exemple 6 sur `core:designsystem`. Le mode `debug` n'a pas dit lesquelles. Une règle qui a besoin des types peut donc manquer un appel dont le type n'est pas résolu. R6 est aussi tenue par Konsist, sur le texte.
- **Valeurs littérales non relevées.** La configuration par défaut de `MagicNumber` n'a pas relevé `42` ni `300` dans des variables locales. R4 (durées) est tenue par Konsist.
- **La 2.0.0-alpha.7 est une préversion.** Une fausse remarque pourrait casser le build. Si cela arrive, elle va dans la baseline avec son motif, consigné dans l'ADR-001 §8.
