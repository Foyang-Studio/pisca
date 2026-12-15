# Journal du lot M1b : base multi-fermes

- Brief : `.team/briefs/m1.md` (lot M1b). Références : ADR-006 §1 et §2, ADR-007 §1, ADR-009 §1, ADR-015 §1, ENF-2.2, ENF-4.2, ENF-7.6.
- Commencé le **2026-12-15**, sans attendre la fusion de M1a : PR empilée sur `m1a/socle-design-system`, rebasculée sur `main` après la fusion de #12 (consigne de la coordination du même jour).

## 1. Ce qui est fait

| Étape | Contenu | Preuve |
|---|---|---|
| Base Room, version 1 | `farm`, `party`, `party_farm`, `outbox` avec sa portée, `local_sequence`, `installation`. Schéma exporté dans `core/data/schemas/` ; aucun n'est publié (`tests.md` §2.5), donc la version 1 remplace celle du spike | `FarmWriteTest` : chaque écriture relue par le chemin de lecture réel |
| Colonnes communes | `recordedAt`, `seq`, `deviceId`, `source`, `importBatchId`, `deletedAt` sur les entités. `occurredAt`, `reversesId` et `packVersion` sont des colonnes d'événement : elles arrivent avec les premiers événements, en M2 | `seq` croît à chaque écriture et ne recule pas quand l'horloge recule de 3 jours ; un seul `deviceId` par installation |
| Outbox dans la transaction | `LocalWriter` est la seule porte d'écriture : la donnée, ses colonnes et sa ligne d'outbox dans une même transaction. Le contact part dans la portée `account`, son lien dans `farm:<id>` | `OutboxAtomicityTest` : un déclencheur SQLite refuse l'insertion dans l'outbox ; ni la ferme, ni le contact, ni son lien ne sont écrits, et `seq` n'avance pas |
| Isolation des fermes | Chaque lecture reçoit `farmId` | `FarmIsolationTest` : deux fermes et un contact partagé ; aucune lecture de A ne rend une ligne de B |
| Ferme active | `ActiveFarm` (domaine), `DataStoreActiveFarm` (données) : un `StateFlow<FarmId?>` persisté dans DataStore 1.3.0, fichier `active_farm.preferences_pb`. Choisir une ferme inconnue est refusé ; une valeur stockée qui ne désigne plus une ferme existante se lit `null` | `ActiveFarmTest`, sur un vrai fichier et une vraie base : rien avant le premier choix, le choix survit à une relance, ferme inconnue refusée, ferme purgée plus active |
| Purge d'une ferme (ENF-7.6) | `RoomFarmPurge`, en une transaction : liens, contacts devenus orphelins, opérations d'outbox de la ferme et de ces contacts, puis la ferme | La ferme B, son outbox et le contact partagé restent intacts |
| Journal de plantage (ENF-4.2) | `CrashJournal` : pile, version, écran, dans son propre fichier `crash.db`, hors de Room ; les 50 plus récents. Branché sur Android (`PiscaApplication`) et le desktop ; le gestionnaire précédent suit | `CrashJournalTest`, `CrashRecorderTest` ; **sur l'émulateur Android 11** : `am crash` puis lecture de `files/crash.db`, version `0.1.0`, écran `Today`, pile complète |
| Packs embarqués et validés | `core:packs` : `syncPacks` copie les trois packs ; `PackLoader` les lit au premier accès, les valide et les garde en mémoire | `PackSyncTest`, `EmbeddedPacksTest`, `PackValidatorTest` : chaque règle sur une copie abîmée d'un pack réel, un champ du mauvais type (`"2"` pour `schemaVersion`, `"true"` pour `editable`), six textes mal formés (vide, tronqué, tableau, objet vide…) |
| `core:testing` | `FixedClock` (R7), qui avance et recule | `FixedClockTest` ; utilisée par les tests de `core:data` et de `composeApp` |

## 2. Écarts et décisions

- **Journal de plantage hors de Room.** Il s'écrit depuis le gestionnaire d'exceptions d'un processus qui meurt : il faut une écriture synchrone, sans coroutine (R6), et un fichier qui survive à une base principale illisible (une migration ratée, par exemple). Il passe donc par le pilote SQLite directement. Il entrera dans la sauvegarde avec elle, en M2.
- **Écart à l'ADR-007 §1 : lecture des packs sur l'arbre JSON, pas en classes typées.** L'ADR prévoit des classes `@Serializable` par type de pack. M1b lit l'arbre JSON (`JsonObject`) et le valide : enveloppe, puis les règles de `verifier.py` qui portent sur un pack seul.
  - *Raison* : aucun code ne lit encore une valeur de pack ; les classes typées s'écrivent avec les moteurs qui les lisent (ration, conseiller, reçus), en M2, quand on sait quels champs ils consomment. Le plugin de sérialisation n'est donc pas ajouté en M1b.
  - *Coût* : sans classes typées, un champ mal nommé ou du mauvais type n'apparaît qu'à l'exécution, à la lecture, et non à la compilation ni au chargement. La validation au chargement ne couvre que l'enveloppe, les statuts, les sources et le type des champs qu'elle lit (`schemaVersion`, `packType`, `editable`). Un test refuse un pack mal formé et un champ du mauvais type, sans conversion silencieuse.
  - *Retour à l'ADR* : en M2, chaque moteur décode sa partie du pack en classe typée, et un test charge chaque pack réel dans ces classes. La Revue juge l'écart.
- **Règles entre packs.** Les références croisées et la liste fermée des invariants restent vérifiées par `verifier.py` en CI, qui voit tous les packs à la fois.
- **Purge et outbox.** Les opérations non envoyées d'une ferme purgée sont effacées avec elle : sinon, ses données partiraient au serveur après la purge. La propagation d'une purge au serveur se décide en M6 (ADR-009).
- **`ActiveFarm` et le démarrage.** Le `StateFlow` vaut `null` jusqu'à la première lecture du fichier. Pour décider entre l'accueil et la dernière ferme sans clignotement, l'app lira `current()`, qui attend le fichier. Le DataStore vit dans une portée fournie par l'app : un seul par fichier, sinon DataStore refuse (constaté au test de relance).
- **`ActiveFarm` et la purge.** Une ferme purgée ne se lit plus active (`current()` et toute nouvelle émission). Le `StateFlow` déjà émis ne change qu'à la prochaine écriture du fichier ; l'écran de purge (M7) choisira une autre ferme ou reviendra à l'accueil.
- **Exemptions de la garde `farmId`.** `FarmDao.farms` est le sélecteur de fermes. `PartyDao.purgeOrphans` sert la purge.
- **Gardes de M2.** La garde « aucun `DELETE` sur une table d'événements » attend la première table d'événements. Les packs ne sont lus par aucun écran avant l'accueil (M1d) : l'écriture d'un pack invalide au journal de plantage s'y branchera.

## 3. Les gardes mordent (violation volontaire, puis retrait)

| Garde | Violation | Résultat |
|---|---|---|
| Filtre `farmId` | `party_farm.farmId = :farmId` retiré de `partiesOf` | FAILED : `PartyDao.partiesOf` |
| `farmId` sur chaque table | Entité `note` sans `farmId` | FAILED : `note` |
| Pas de requête brute | `@RawQuery` dans `FarmDao` | FAILED : `FarmDao.raw` |
| SQL en littéral | `@Query(FARM_SQL)` | FAILED : SQL hors littéral |
| Couverture du test à deux fermes | Nouvelle lecture `links(farmId)`, non appelée par le test | FAILED : `PartyDao.links` |
| Trou lexical (ADR-015 §1) | `WHERE party_farm.farmId = :farmId OR 1 = 1 AND …` | Konsist passe, comme prévu ; **`FarmIsolationTest` échoue** sur ses 3 tests |
| Packs : copie | `version` de `CM.json` modifiée dans la source, sans `syncPacks` | FAILED : `PackSyncTest` |
| Packs : type des champs | Contrôle de type retiré du validateur (`"2"` lu comme 2) | FAILED : « un champ du mauvais type est refusé » |
| Ferme purgée | Contrôle d'existence retiré de `DataStoreActiveFarm` | FAILED : « une ferme purgée ne reste pas active » |

Après retrait : vert.

## 4. Non vérifié à ce stade

- **La base sur Android et sur le desktop.** Les tests tournent sur la JVM, avec le pilote SQLite embarqué. L'app ne l'ouvre pas encore : elle le fera avec l'accueil (M1d).
- **Les packs dans l'APK.** Ils sont lus depuis les ressources sur la JVM seulement ; aucun écran ne les charge encore sur Android.
- **Le journal de plantage sur le desktop.** Il est branché et compilé, mais aucun plantage n'y a été provoqué ; sous Android, il a été provoqué sur l'émulateur.
- **Un processus tué au milieu d'une transaction.** La panne est provoquée par SQLite, dans le processus. L'arrêt brutal du processus relève du test d'instrumentation de l'ADR-009 §1, qui demande un appareil.
- **`ActiveFarm` dans l'app** : implémentée et testée sur la JVM, pas encore branchée ; l'accueil (M1d) la créera dans la portée de l'application. DataStore n'a pas été exercé sur Android.
- **Les champs des packs** : voir l'écart à l'ADR-007 §1 (§2) ; un champ mal nommé ne se verra qu'à la lecture, en M2.

## 5. Suite de la Revue de la PR #13 (PR m1b-suite)

Rapport : `.team/revue/pr13.md` (verdict `revue:ok`, cinq points à corriger avant que le schéma se fige en M2, et quatre remarques).

| Point | Ce qui change | Preuve qu'il mord |
|---|---|---|
| 1. `PackSyncTest` sautée par le cache | `docs/01-spec/packs` est une entrée déclarée des tests de `core:packs` | Pack source modifié, tests lancés sans `--rerun` : voir §5.1 |
| 2. Lecture de `party` sans ferme | Garde Konsist : toute requête qui cite `party` cite aussi `party_farm` filtré sur `farmId = :farmId`, hors trois exemptions nommées (lecture par identifiant, deux requêtes de purge) | Le `SELECT * FROM party WHERE deletedAt IS NULL` de la Revue : FAILED |
| 3. « Seule porte d'écriture » | Écritures déplacées dans des DAO d'écriture (`FarmWriteDao`, `PartyWriteDao`, `OutboxWriteDao`, `PurgeDao` ; `DeviceDao`). Konsist : aucune écriture ailleurs, et ces DAO ne sont joignables que depuis le paquet `write` et `RoomFarmPurge`. `WriteScope` les expose (`farmWrites`, `partyWrites`) ; `LocalWriter.write` refuse et annule une écriture qui ne laisse pas sa ligne d'outbox | `db.farmWriteDao()` appelé dans un dépôt : FAILED ; `@Insert` dans `FarmDao` : FAILED ; `outbox(…)` retiré de la création d'une ferme : les tests qui créent une ferme échouent sur « Écriture sans ligne d'outbox » |
| 4. Schéma exporté non contrôlé | Étape CI après la compilation : `git diff --exit-code` et aucun fichier non versionné dans `core/data/schemas` | Voir §5.1 |
| 5. Outbox lue par `opId` | Colonne `seq` (compteur `outbox` de l'appareil, index unique) ; lecture `ORDER BY seq`. L'`opId` est un UUIDv7 daté par l'horloge injectée (`PiscaId.at`), comme le reste (R7) | `WriteGateTest` : l'horloge recule de 3 jours, `opId` et `occurredAt` reculent, l'ordre de lecture reste celui d'écriture. Lecture par `opId` : FAILED |
| 6. Écart à l'ADR-007 §1 | Inscrit dans l'ADR-007 §1, daté, échéance porte de M2 ; porte de remise de M2 dans `jalons.md` : packs lus en classes typées | — |

Remarques :
- **Lien effacé puis relié** : la même ligne revit (l'index unique l'impose), avec de nouvelles colonnes communes et sa ligne d'outbox. Retirer ce chemin fait échouer `WriteGateTest`.
- **`OutboxAtomicityTest`** : le second test compte les lignes de `party` et de `party_farm` dans les tables mêmes, au lieu de passer par `partiesOf`.
- **Journal de plantage au démarrage** : le pilote natif n'est chargé qu'au premier plantage (le construire ne lève plus), et `PiscaApplication` installe le journal sous `runCatching` : en cas d'échec, l'app démarre sans journal. Test : un pilote qui lève `UnsatisfiedLinkError` n'empêche ni la construction ni le rapport du plantage d'origine.
- **`ActiveFarm` avant la première lecture** : l'interface expose `ActiveFarmState` (`Loading`, `None`, `Selected`) ; « pas encore lue » n'est plus confondue avec « aucune ferme ». L'accueil (M1d) ne s'ouvre que sur `None`.
- **detekt** : `CrashJournal` portait 7 remarques `MagicNumber` (indices de paramètres et de colonnes), passées inaperçues en M1b parce que detekt est réglé avec `ignoreFailures = true` (`pisca.quality.gradle.kts`, depuis le spike). Corrigées par des constantes nommées.

### 5.1 Preuves sur arbre propre

- **Packs, sans `--rerun`.** `:core:packs:jvmTest` est d'abord `UP-TO-DATE`. Après passage de `version` à `2.0.1` dans `docs/01-spec/packs/country/CM.json`, la tâche se relance d'elle-même et `PackSyncTest` échoue (FAILED). Le pack remis, la tâche revient du cache, verte.
- **Schéma.** Ajout d'une colonne `note` à `InstallationEntity`, puis compilation : le schéma régénéré diffère de celui versionné, et l'étape de CI sort en erreur (« Schéma Room non versionné »). Entité remise, arbre propre.

### 5.2 Non vérifié à ce stade

- **L'étape de CI du schéma sur GitHub.** Sa commande a été jouée en local sur l'arbre propre ; sur la CI, elle n'a tourné que sur un schéma à jour.
- **Les images de référence en local.** `verifyRoborazziJvm` échoue sous Windows sur la galerie et la typographie : les images sont enregistrées sous Ubuntu, en CI (journal M1a). Le design system n'est pas touché ici ; c'est la CI qui les vérifie.
- **`PiscaApplication` qui démarre sans journal.** Le chemin d'échec n'est éprouvé que sur la JVM, par un pilote qui lève ; aucun échec réel du pilote natif n'a été provoqué sur Android.
- **detekt ne casse pas le build** (`ignoreFailures = true` depuis le spike) : une remarque nouvelle passe sans échec. Signalé à la coordination ; ce n'est pas changé ici.
