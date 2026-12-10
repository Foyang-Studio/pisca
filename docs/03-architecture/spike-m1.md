# Spike de compilation, jour 1 de M1

Porte de l'ADR-001 (§6) et de l'ADR-005. **On n'écrit aucun code de production avant qu'il passe.**

Budget : une journée. Si le spike déborde au-delà de deux jours, on s'arrête et on rapporte à la Coordination avec l'état de chaque étape.

## 1. Ce qu'il construit

Un projet minimal, dans une branche `spike/m1`, avec **exactement** les versions de l'ADR-001. Ses modules :
- `build-logic`, avec les plugins de convention ;
- `core:model` ;
- `core:domain` ;
- `core:data` ;
- `core:designsystem` ;
- `feature:today` ;
- `composeApp`, `androidApp` et `desktopApp` ;
- `webApp`, pour la compilation seulement.

## 2. Ce qu'il doit prouver, dans cet ordre

| # | Preuve | Critère de réussite | Ce qu'elle débloque |
|---|---|---|---|
| S1 | Le build se configure avec Gradle 9.8.1, AGP 9.4.1 et KGP 2.5.0 | `./gradlew help` sans avertissement de compatibilité | Tout |
| S2 | `androidApp`, `desktopApp` et `webApp` affichent un écran Compose avec le thème Material3 1.5 | Capture de chaque cible ; statut de `MaterialExpressiveTheme` noté | Le design system |
| S3 | Room 3 et KSP 2.3.15 : une entité, insertion et lecture | Test sur la JVM vert ; test d'instrumentation sur l'émulateur API 35 vert | `core:data` |
| S4 | **FTS** : `CREATE VIRTUAL TABLE … USING fts4` et `fts5` sur Android et la JVM | Résultat noté pour chacun (ADR-013) | L'index de recherche |
| S5 | `Uuid.generateV7()` en `commonMain` | Deux identifiants croissants ; annotation d'opt-in notée | ADR-006 |
| S6 | Ressources Compose : une chaîne, un pluriel, une police (Sora) embarquée | Affichées sur Android et sur desktop | R2 ; typographie |
| S7 | Roborazzi : une capture sur la JVM, puis `verifyRoborazziDebug` qui **échoue** quand on change une couleur | Échec constaté, puis retour au vert | R9 |
| S8 | Konsist : la garde R3 **échoue** quand `feature:today` dépend d'une autre feature factice | Échec constaté | R3 |
| S9 | Kover, Spotless et ktlint, detekt 2.0.0-alpha.7 s'exécutent | Pas de plantage ; état bloquant ou non noté (ADR-001 §3.3) | La porte de qualité |
| S10 | **Taille** : APK release R8 d'arm64 avec Compose, Room et une police | Taille notée ; c'est la première mesure de Q6 | Le budget de l'APK |
| S11 | Démarrage à froid de l'écran minimal sur l'émulateur | Valeur notée, à titre de tendance seulement | Q1 |

## 3. Ordre de repli (ADR-001 §6)

1. **Si le problème vient d'AGP :** passer à AGP 9.5.3 (hors de la plage validée par KGP), et noter les avertissements.
2. **Sinon :** Kotlin 2.4.21 avec AGP 9.3.x.
3. **Un outil de qualité qui plante** (Kover, detekt, ktlint) : il passe en non bloquant, et l'écart est consigné.

Chaque repli fait l'objet d'un **avenant à l'ADR-001**, avec la source de la nouvelle version et la date.

## 4. Ce que produit le spike

- **Un rapport** (`docs/03-architecture/spike-m1-rapport.md`) :
  - S1 à S11 avec réussite ou échec ;
  - captures ;
  - tailles ;
  - replis.
- **Les avenants** à l'ADR-001 et à l'ADR-013 (FTS4 ou FTS5), s'il y en a.
- **La branche `spike/m1`** n'est pas fusionnée telle quelle. Le socle de M1 reprend ce qui a marché, proprement, dans une branche de lot.
