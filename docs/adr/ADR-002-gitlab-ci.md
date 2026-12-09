# ADR-002 — Hébergement du code et intégration continue sur GitLab

- **Statut** : **remplacé par l'ADR-003** le 2026-12-09 (retour sur GitHub, décision du fondateur). Accepté le 2026-12-09.
- **Décideur** : le fondateur a choisi GitLab privé (décision du 2026-12-09, transmise par le Cockpit), contre la recommandation initiale, qui était GitHub. Cet ADR en tire les conséquences techniques.
- **Remplace** : la mention de GitHub Actions dans l'ADR-001 §3.3 et dans la recherche D §5.

## Contexte

Le brief demande une CI qui fasse trois choses :
- construire et tester chaque cible ;
- tester la restauration d'une sauvegarde ;
- produire les artefacts, dont le **MSI Windows**, qui ne se construit que sous Windows (`jpackage`, pas de compilation croisée).

iOS est hors périmètre ; un runner macOS n'est donc pas nécessaire avant longtemps.

Faits vérifiés le 2026-12-09 :
- **Runners hébergés Windows sur GitLab.com** : statut **Beta**, tag `saas-windows-medium-amd64` (2 vCPU, 7,5 Go), facteur de coût 1, environ 5 minutes pour démarrer une VM, pas d'image Docker ; les jobs sur image bêta ne sont pas couverts par le SLA. Sources : https://docs.gitlab.com/ci/runners/hosted_runners/windows/ et https://docs.gitlab.com/ci/pipelines/compute_minutes/
- **Quota gratuit** : 400 minutes de calcul par mois pour un espace en palier Free. Les runners Linux small ont un facteur de coût 1, les medium un facteur 2. Source : https://docs.gitlab.com/ci/pipelines/compute_minutes/
- **GitLab Runner** auto-hébergé sous Windows : version v19.5.5 (2026-12-03). Il tourne en service, ou en session utilisateur si l'on veut des tests avec interface graphique. Source : https://docs.gitlab.com/runner/install/windows/ et l'API des releases de `gitlab-org/gitlab-runner`.

Un pipeline KMP complet (compilation Android, JVM et Wasm, tests, lint) prend de l'ordre de 10 à 20 minutes sur une petite machine (HYPOTHÈSE, à mesurer en M1). 400 minutes par mois ne couvrent donc qu'environ 20 à 40 pipelines : c'est trop juste pour un rythme de travail quotidien.

## Options

| Option | Pour | Contre |
|---|---|---|
| A. Tout sur les runners hébergés de GitLab (Linux, plus Windows en bêta pour le MSI) | Rien à installer | Quota de 400 min vite épuisé ; Windows en bêta sans SLA ; démarrage lent ; achat de minutes probable |
| B. **Runner auto-hébergé sur le PC Windows du fondateur** pour les jobs lourds, et runners Linux hébergés pour les contrôles légers | Minutes illimitées ; le PC a déjà le SDK Android, les JDK 17, 21 et 25 et des émulateurs ; MSI natif ; peut lancer les tests sur émulateur | Le PC doit être allumé pour que le pipeline avance ; il faut sécuriser le runner |
| C. Runner auto-hébergé sur un petit serveur Linux, plus un runner Windows pour le MSI | Disponible en permanence | Coût et administration d'une machine de plus ; prématuré |

## Décision

**Option B.**
- Un **GitLab Runner auto-hébergé sur le PC de développement**, avec l'exécuteur `shell` (PowerShell), installé comme service Windows. Il porte les tags `windows`, `pisca-local` et `android-sdk`. Il exécute la compilation de toutes les cibles, les tests JVM et Android, Kover, les captures Roborazzi, le test de restauration, le MSI et, à partir de M2, les tests d'interface sur émulateur, qui demandent un runner en session utilisateur.
- Les **runners Linux hébergés** (`saas-linux-small-amd64`) ne servent qu'aux contrôles rapides qui ne compilent pas tout le projet, par exemple la validation de `.gitlab-ci.yml` et des schémas JSON des packs. Ils restent largement sous le quota.
- Le **runner Windows hébergé (bêta)** sert de **secours documenté** pour le MSI quand le PC est indisponible. Il n'est pas sur le chemin critique.

## Sécurité du runner auto-hébergé
- Le runner est **spécifique au projet** (`project runner`), pas partagé à une instance ni à un groupe. Il est **verrouillé sur le projet** et n'exécute que les jobs étiquetés.
- Projet **privé** ; pas de pipelines de forks ; branche `main` protégée ; les secrets (clé de signature Android, plus tard le certificat de signature Windows) sont des variables CI **protégées et masquées**, jamais dans le dépôt.
- Le service tourne sous un compte Windows local dédié, sans droits d'administrateur, avec un répertoire de travail séparé (par exemple `D:\gitlab-runner\builds`).
- `GRADLE_USER_HOME` est partagé avec le poste, pour profiter du cache. Le dossier `builds` est nettoyé entre les jobs.

## Conséquences
- En phase 3, `ci.md` décrit un `.gitlab-ci.yml` avec ces étapes : `validate` (Linux hébergé) → `build-test` (local) → `quality` (local : Kover, lint, detekt non bloquant) → `package` (local : APK de debug, `packageMsi`) → `ui-test` (local, à partir de M2). Les artefacts gardés sont les APK, le MSI, les rapports de tests et de couverture, et les captures.
- **Dépôt** (créé par le Cockpit le 2026-12-09) : https://gitlab.com/foyangtech/android-projects/pisca, privé, branche par défaut `main`, ID 90109911. Accès par HTTPS avec Git Credential Manager ; aucun jeton dans la configuration ni dans un fichier.
- **Confirmation du fondateur (2026-12-09)** : « Pour Gitlab utilise mon PC ». Le runner Windows est bien celui du PC du fondateur.
- **Phase 3 / début de M1 : installation et enregistrement du runner**, avec le fondateur :
  1. Télécharger `gitlab-runner-windows-amd64.exe` depuis la source officielle (docs.gitlab.com/runner/install/windows) et vérifier sa somme de contrôle ; l'installer dans `D:\gitlab-runner\`.
  2. Créer le runner de projet dans GitLab (Paramètres → CI/CD → Runners → « New project runner »), avec les tags `windows,pisca-local,android-sdk` et « Run untagged jobs » désactivé. **Le fondateur** copie le jeton d'authentification ; il n'est jamais écrit ailleurs que dans le `config.toml` du runner.
  3. `gitlab-runner register` avec l'URL https://gitlab.com, l'exécuteur `shell` et le shell `pwsh` (PowerShell 7) ; puis `gitlab-runner install` en service Windows, sous un compte local dédié sans droits d'administrateur ; puis `gitlab-runner start`.
  4. Variables d'environnement du runner : `JAVA_HOME` (Temurin 21), `ANDROID_HOME=D:\mobile\Android\Sdk`, `GRADLE_USER_HOME` partagé.
  5. Pipeline de test (`gitlab-runner verify`, puis un job `pwsh -c ./gradlew --version`).
- **Jobs et tags** : `validate` (runner hébergé Linux, sans tag) ; `build-test`, `quality`, `package-apk`, `package-msi`, `restore-test` (tag `pisca-local`) ; `ui-test` (tags `pisca-local,android-sdk` ; à partir de M2, avec un runner en session utilisateur pour l'émulateur).
- **Runners partagés** : **gardés actifs** pour le seul job `validate`, qui consomme très peu du quota de 400 minutes. Tous les autres jobs portent le tag `pisca-local` et ne peuvent donc pas partir sur un runner partagé. Si le quota devient un problème, on désactive les runners partagés et `validate` passe en local.
- Le dépôt local est poussé vers `origin` (HTTPS) le 2026-12-09.
- Si les durées mesurées en M1 sont bien plus courtes que prévu, on pourra revenir à plus de runners hébergés (avenant à cet ADR).
