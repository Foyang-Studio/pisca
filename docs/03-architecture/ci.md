# Intégration continue

Décision : ADR-003 (GitHub Actions ; runners hébergés Ubuntu et Windows ; runner auto-hébergé sur le PC du fondateur pour l'émulateur). Les workflows sont dans `.github/workflows/`. Les versions des actions sont vérifiées à la source (API GitHub Releases, le 2026-12-10) :
- `actions/checkout` v7.0.1 ;
- `actions/setup-java` v6.3.0 ;
- `gradle/actions/setup-gradle` v6.4.1 ;
- `actions/upload-artifact` v7.0.2.

## 1. Workflows

| Fichier | Job | Runner | Déclenchement | Ce qu'il fait | Bloque une PR |
|---|---|---|---|---|---|
| `ci.yml` | `packs` | `ubuntu-latest` | Chaque push et chaque PR | Schémas et cohérence des packs (`verifier.py --strict`, ADR-007) ; régénération des tokens et des contrastes de la phase 2, puis contrôle que les fichiers générés sont à jour | Oui, **dès maintenant** |
| `ci.yml` | `build-test` | `ubuntu-latest` | Chaque push et chaque PR | Si le projet Gradle existe :<br>• catalogue contre l'ADR-001 ;<br>• `check` : tests JVM, Konsist, detekt, Spotless ;<br>• `verifyRoborazziDebug` ;<br>• `koverVerify` ;<br>• Android Lint ;<br>• restauration aller-retour ;<br>• taille de l'APK release | Oui, à partir du spike de M1 |
| `package-msi.yml` | `msi` | `windows-latest` | Étiquette `v*`, ou manuel | MSI du desktop, avec JDK 25 | Non |
| `ui-test.yml` | `emulateur` | Auto-hébergé : `self-hosted`, `windows`, `pisca-emulateur` | Manuel (suite `instrumentation` ou `perf`) | Tests d'instrumentation ; Macrobenchmark P1-P9 | Non ; exigé à la porte de jalon |

**Avant le spike de M1**, les étapes Gradle se signalent et passent, sans échouer : le dépôt n'a pas encore de projet Gradle. Le job `packs` est, lui, réel dès ce lot.

**Rien ne se vérifie en enregistrant.** `gradle test` *enregistre* les images Roborazzi, il ne les compare pas. La CI lance `verifyRoborazziDebug`. Les images de référence sont versionnées, et une image changée se valide en PR en regardant le diff.

## 2. Protection de `main` : non disponible, décision à prendre

**Constat** (API GitHub, le 2026-12-10) : `GET /repos/Foyang-Studio/pisca/branches/main/protection` et `GET …/rulesets` répondent **HTTP 403 : « Upgrade to GitHub Pro or make this repository public to enable this feature »**. Dans l'offre gratuite d'organisation, un dépôt privé ne peut avoir ni protection de branche ni ruleset.

L'ADR-003 prévoyait « protection de `main` (PR et CI au vert) dès que la CI existe ». Elle n'est donc **pas possible en l'état**.

| Option | Coût | Effet |
|---|---|---|
| a. **Discipline d'équipe** : personne ne pousse sur `main` ; seule la Coordination fusionne, après `revue:ok` et CI verte (`docs/equipe.md`) | 0 | Aucun garde-fou technique ; repose sur les consignes, déjà appliquées depuis le 2026-12-09 |
| b. **GitHub Team** pour l'organisation | Payant, par utilisateur et par mois (**prix non relevé** : à lire sur github.com/pricing avant décision) | Protection réelle : PR obligatoire, CI verte obligatoire |
| c. Rendre le dépôt public | 0 | Code exposé ; contraire au choix d'un dépôt privé |

**Recommandation : (a) jusqu'à M2, puis (b) si un second humain contribue.** C'est une décision du fondateur (`[DEC]`, voir le rapport du lot). En attendant, un contrôle de repli est possible : un job qui échoue si un commit de `main` n'est pas issu d'une PR. Ce n'est qu'un signal a posteriori, il n'empêche rien.

## 3. Runner auto-hébergé (M2)

- Enregistré **sur le dépôt** (pas sur l'organisation), avec les étiquettes `self-hosted`, `windows` et `pisca-emulateur`.
- Il tourne en session utilisateur, pour que l'émulateur ait un affichage.
- Le jeton d'enregistrement est généré et collé par le fondateur. Il n'est écrit dans aucun fichier.
- Il ne sert pas les PR venant de forks : le dépôt est privé et sans fork.
- **Passage au nocturne en M2**, une fois le runner enregistré : ajouter un déclencheur `schedule` (`cron: '0 2 * * *'`, soit 3 h à Douala). Avant cela, un déclencheur programmé sans runner resterait en file indéfiniment.

## 4. Secrets

| Secret | Où | Utilisé par |
|---|---|---|
| Clé de signature Android (keystore en base64, mot de passe, alias) | Secrets d'**environnement** `release`, accessibles seulement depuis une étiquette `v*` | `assembleRelease` signé (M2) |
| Certificat de signature Windows | Idem | MSI signé (M7) |
| Clé privée des licences (ADR-011) | **Jamais en CI.** Gestionnaire de secrets du fondateur | Outil `tools/licence`, en local |

Aucun secret n'est dans le dépôt (ENF-7.1). Les journaux de CI masquent les secrets, et les builds de PR n'y ont pas accès.

## 5. Budget

L'offre gratuite inclut 12 $ de calcul par mois (ADR-003). Estimation, **HYPOTHÈSE** à mesurer en M1 :
- `build-test` d'environ 12 min ;
- environ 6 PR et 30 pushes par semaine ;
- soit environ 1 500 min Linux par mois, environ 9 $.

Si le budget est dépassé deux mois de suite, `build-test` passe sur le runner du PC pour les pushes hors PR (avenant à l'ADR-003).

## 6. Non vérifié à ce stade

- **Les workflows n'ont tourné que pour le job `packs`.** Les étapes Gradle n'ont jamais été exécutées : les noms de tâches (`checkVersionsAgainstAdr`, `reportApkSize`, `:benchmark`) sont ceux que M1 doit créer.
- **Le chemin du MSI** dépend de la configuration de Compose Desktop. À ajuster au spike.
