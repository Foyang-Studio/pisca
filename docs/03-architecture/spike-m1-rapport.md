# Rapport du spike de compilation de M1

- **Date :** 2026-12-10
- **Branche :** `lot/spike-m1`
- **Plan :** `spike-m1.md`
- **Socle :** celui de l'ADR-001, sans repli de version.
- **Écarts :** deux (§2), dont un avenant à l'ADR-001.
- **Aucun code métier.**

## 1. Résultat des preuves

| # | Preuve | Résultat | Détail |
|---|---|---|---|
| S1 | Configuration avec Gradle 9.8.1, AGP 9.4.1, KGP 2.5.0 | **Réussi** | `./gradlew help` passe. Le démon tourne sous JDK 21 (`gradle/gradle-daemon-jvm.properties`). Le DSL `kotlin { android { } }` du plugin de bibliothèque KMP d'AGP 9 est accepté |
| S2 | Un écran Compose par cible, thème Material3 | **Android : réussi.** Desktop et web : **compilés**, non lancés | Capture Android ci-dessous. Le statut de `MaterialExpressiveTheme` n'a **pas** été regardé (§4) |
| S3 | Room 3.0.3 et KSP 2.3.15 : insertion et lecture | **JVM : réussi.** Android : **compilé** (`kspAndroid`), non exécuté | `PiscaDatabaseTest` sur la JVM avec `sqlite-bundled` |
| S4 | FTS4 et FTS5 | **Réussi sur la JVM, pour les deux** | FTS4 par Room (`@Fts4`, requête de préfixe) ; **FTS5 avec le tokenizer `trigram`** par le pilote : « ouleu » trouve « coleurs et couleurs ». L'hypothèse de l'ADR-013 se lève donc **sur la JVM**. Sur Android, le même `sqlite-bundled` est embarqué, mais ce n'est **pas exécuté** |
| S5 | `Uuid.generateV7()` en `commonMain` | **Réussi** | Version 7 et ordre croissant vérifiés. Il faut l'opt-in `@OptIn(ExperimentalUuidApi::class)` |
| S6 | Ressources Compose : chaîne, pluriel, police | **Réussi** sur Android (capture) et en test d'image JVM | Il faut `androidResources { enable = true }` dans la cible Android des modules Compose (§3) |
| S7 | Roborazzi : enregistrer, puis vérifier, et l'échec qui mord | **Réussi** | `recordRoborazziJvm`, puis `verifyRoborazziJvm`. Changer la couleur primaire fait échouer `verifyRoborazziJvm` (`AssertionError`) ; la remettre le refait passer |
| S8 | La garde R3 mord | **Réussi, deux fois** | **Configuration** : une dépendance `:feature:today` → `:feature:fake` fait échouer `help` avec « R3 : :feature:today ne peut pas dépendre de :feature:fake ». **Konsist** : voir §1.1 |
| S9 | Kover, Spotless et ktlint, detekt 2.0.0-alpha.7 | **Réussi** | ktlint 1.8 analyse Kotlin 2.5 sans erreur. Spotless est **bloquant**. detekt tourne sur chaque jeu de sources principal, sans signalement, mais reste **non bloquant** (ADR-001). Kover s'exécute (`koverVerify`), sans seuil au spike |
| S10 | Taille de l'APK release (R8) | **5,93 Mo** universel, 4 ABI | Par ABI, avec `sqlite-bundled` : environ 1,2-1,3 Mo de code natif ; dex 0,73 Mo ; ressources Compose 0,06 Mo. **Estimation pour arm64 seul : environ 2,3 Mo** (§4) |
| S11 | Démarrage à froid sur émulateur | `TotalTime` **2 619 ms** (`am start -W`, release, Perf_API35, tablette 2560 × 1600) | Tendance seulement : émulateur, sans Baseline Profile, premier lancement après installation |

### 1.1 Les gardes mordent (injection volontaire, puis retrait)

Fichiers injectés : `ViolationR3.kt` (import de `feature.sales`), `ViolationR1.kt` (`val price: Double`), `ViolationR7.kt` (`Thread.sleep` et `Clock.System` dans `core:domain`). Résultat de `:konsist:test` :

```
ArchitectureRulesTest > R1 - jamais de Double ni de Float pour un montant FAILED
ArchitectureRulesTest > R7 - l'horloge système n'est lue que dans l'assemblage FAILED
ArchitectureRulesTest > R3 - une feature n'importe jamais une autre feature FAILED
ArchitectureRulesTest > R6 - ni runBlocking, ni GlobalScope, ni Thread sleep en production FAILED
6 tests completed, 4 failed
```

Une fois les fichiers retirés, les 6 tests passent.

Les gardes R2 (chaîne en dur), R4 (valeur littérale hors tokens) et R9 (preview sans test d'image) **ne sont pas écrites** au spike. **Ce sont des conditions d'entrée du premier écran de M1** : aucun écran métier avant qu'elles existent et mordent.

### 1.2 La CI locale

C'est la commande du job `build-test` (`.github/workflows/ci.yml`) :

```
./gradlew checkVersionsAgainstAdr check verifyRoborazziJvm koverVerify :androidApp:lintDebug :webApp:compileKotlinWasmJs
```

**Résultat : BUILD SUCCESSFUL.** `checkVersionsAgainstAdr` répond : « Catalogue conforme à l'ADR-001 : 23 versions et Gradle 9.8.1 ».

![Écran du spike sur l'émulateur Android](spike-m1-android.png)

## 2. Écarts avec l'ADR-001

| Écart | Pourquoi | Consigné |
|---|---|---|
| **`compileSdk` 37.1** au lieu de 37 (`targetSdk` reste 37) | Les AAR de Compose 1.13.0 (`animation-android`) exigent de compiler contre l'API 37.1 au moins (`checkAarMetadata`). La plateforme 37.1 est stable, et a été installée sur le poste. AGP 9.4.1 l'accepte | ADR-001 §7 (avenant) |
| **Konsist 0.18.1, Activity Compose 1.13.0, JUnit 4.13.2** ajoutés au catalogue | Absents des tableaux de l'ADR-001, mais nécessaires aux gardes, à l'écran Android et aux tests d'image | ADR-001 §7 |
| **Tests web désactivés** jusqu'en M6 | Ils exigent Node.js. La cible web reste compilée à chaque CI | Ici, et dans `pisca.kmp.web` |
| **Cible web sans base de données** | Le pilote `sqlite-web` arrive en M6. `webApp` affiche l'écran sans `core:data` | Ici |

Aucun repli de version : Kotlin, AGP, Gradle, Compose, Room, KSP, Koin et Navigation 3 sont exactement ceux de l'ADR-001.

## 3. Pièges rencontrés (pour M1)

- **Ressources Compose absentes de l'APK.** Sans `androidResources { enable = true }`, l'app plante au lancement avec « Missing resource with path ». La compilation, elle, passe. **Seul le lancement sur l'émulateur l'a montré.**
- **Classes valeur en `commonMain`.** Il faut `@JvmInline`.
- **Room 3 en KMP.** Il génère un `actual object`, ce qui exige `-Xexpect-actual-classes` avec `allWarningsAsErrors`.
- **API dépréciées en Kotlin 2.5 et Compose 1.13**, refusées par `allWarningsAsErrors` :
  - `KoinApplication(application = …)` devient `koinConfiguration { }` ;
  - `runDesktopComposeUiTest` passe par `…test.v2` ;
  - `compose.desktop.currentOs` est remplacé par des dépendances explicites.
- **detekt en KMP.** La tâche `detekt` ne voit aucune source : il faut brancher les tâches par jeu de sources principal, **sans** les tâches `detektBaseline…`, qui écrivent des fichiers de référence.
- **Outils web.** Node.js, Yarn et Binaryen doivent être déclarés dans `settings.gradle.kts`, car le build refuse les dépôts ajoutés par les projets.
- **Les images de référence Roborazzi se font sur Linux.** Le même texte se rend à un ou deux pixels près différemment sous Windows et sous Linux (police et anticrénelage) : la première CI a échoué sur ce seul point. **La CI (Ubuntu) fait foi.** Les images de référence s'enregistrent par le workflow manuel `roborazzi-record`, sous Ubuntu. Sous Windows, `compareRoborazziJvm` montre l'écart sans échouer ; `verifyRoborazziJvm` n'a de sens qu'en CI.
- **`gradlew` en LF.** Il est forcé par `.gitattributes`, sinon il ne s'exécute pas sur le runner Ubuntu. Il est aussi marqué exécutable dans l'index.
- **Réseau lent sur le poste**, environ 120 Ko/s. Le wrapper reçoit `networkTimeout=120000` et `retries=3`, et le premier build a duré 12 min.

## 4. Non vérifié à ce stade

- **Desktop et web jamais lancés.** Ils sont compilés seulement, sans capture ni fenêtre ouverte.
- **Room sur Android jamais exécuté.** Il est compilé, mais aucun test d'instrumentation n'a tourné. Il en va de même pour FTS5 sur Android.
- **`MaterialExpressiveTheme`.** Son statut dans CMP 1.13 n'a pas été regardé. Le thème du spike utilise `MaterialTheme`.
- **Taille d'un APK par ABI :** elle n'est pas mesurée, puisqu'il n'y a pas encore de découpage par ABI ni d'App Bundle. Les 2,3 Mo d'arm64 sont une **estimation** tirée de la composition de l'APK universel.
- **Démarrage à froid :** il n'a été mesuré que sur l'émulateur, sans Baseline Profile. Ce n'est pas une mesure de Q1.
- **Kover :** aucun seuil n'est appliqué. La couverture n'a pas de sens sans code.
- **Gardes R2, R4 et R9 :** elles ne sont pas écrites (§1.1).
- **CI GitHub :** les jobs Gradle n'ont tourné qu'en local. Le premier passage sur GitHub se fait avec cette PR.
- **Identifiant d'application `tech.foyang.pisca` :** c'est un choix provisoire du spike. Il est **irréversible une fois publié** sur le Play Store, et doit être confirmé par le fondateur avant M2. **Confirmé par le fondateur le 2026-12-15.**
