# ADR-009 — Synchronisation (M6) : outbox, `SyncEngine`, plan B

- **Statut** : proposé le 2026-12-10. Décision de structure à prendre **dès M1** ; l'implémentation arrive en M6
- **Décideur** : ingénieur principal
- **Exigences** : ENF-2.2 (outbox dans la transaction), ENF-4.3 (réessais, idempotence par `opId`, dernière écriture gagnante par champ), CA-81.1, CA-81.2

## Contexte

La synchronisation n'arrive qu'en M6, mais **deux choix ne se rattrapent pas** s'ils sont faits trop tard :
- écrire l'outbox dans la même transaction que la donnée ;
- donner aux identifiants et aux événements une forme qui supporte plusieurs appareils.

## Décision

### 1. Dès M1 : l'outbox
- **Table `outbox`** : `opId` (UUIDv7), `scope` (`farm:<farmId>`, ou `account` pour `party` ; ADR-015 §1), `entityType`, `entityId`, `kind` (`insert-event` ou `upsert-entity`), `payload` (JSON, schéma versionné), `occurredAt`, `attempts`, `lastError`, `sentAt`.
- **Écriture :** chaque cas d'usage qui écrit ajoute sa ligne d'outbox **dans la même transaction Room** (ADR-006). Un test d'instrumentation tue le processus au milieu, puis vérifie qu'on a tout ou rien.
- **Avant M6 :** l'outbox se remplit et n'est jamais vidée. Sa taille est surveillée : à 10 000 événements par lot (ENF-3.3), cela fait environ 3 Mo, ce qui est acceptable. Une purge des lignes de plus de 90 jours est possible tant qu'aucun serveur n'est configuré. Elle est décidée en M2 sur mesure.

### 2. En M6 : `SyncEngine`
- **Interface dans `core:domain`** : `push()`, `pull(since)`, `status: Flow<SyncStatus>`. L'implémentation est dans `core:data`, avec un client Ktor.
- **Envoi :** par lots de 200, en ordre d'`opId`. Le serveur est **idempotent par `opId`**, et une opération reçue deux fois n'a qu'un effet.
- **Réception :** un curseur par ferme où l'on a un rôle, plus un curseur pour le compte (`party`, filtré côté serveur par `party_farm`, ADR-015 §1) ; les événements reçus sont rejoués par les mêmes cas d'usage, avec `source = sync`.
- **Conflits :**
  - **les événements ne sont jamais en conflit** : ils s'ajoutent ;
  - pour les entités modifiables, **la dernière écriture gagne, champ par champ**. Chaque champ porte son horloge hybride (HLC : instant et compteur) ;
  - la numérotation des reçus a sa propre règle (ADR-010).
- **Réessais :** temporisation croissante (1 s, 2 s, 4 s… plafonnée à 15 min), avec un aléa de ± 20 %. Sur une erreur 4xx de validation, l'opération est mise de côté et signalée, jamais rejouée à l'infini.
- **Isolation :** chaque requête porte la ferme. Le serveur vérifie le rôle à chaque opération (CA-80.1), et des tests prouvent qu'une ferme ne lit jamais une autre (CA-81.2).

### 3. Plan B : PowerSync
Si le serveur maison n'est pas prêt en M6, ou si les conflits dépassent ce que la règle par champ traite, **PowerSync** (Kotlin 1.16.3, ADR-001 §3.4) remplace l'implémentation de `SyncEngine` :
- PostgreSQL côté serveur ;
- SQLite côté client.

L'interface et l'outbox ne changent pas. Le prix et l'hébergement de PowerSync sont à revérifier en M6.

## Options écartées

- **Ajouter l'outbox en M6.** Il faudrait reprendre toutes les écritures, et les données d'avant M6 n'auraient pas d'opération à envoyer.
- **Synchroniser la base entière (fichier).** Pas de fusion possible entre deux appareils.
- **Firebase.** Hors ligne non garanti sur la JVM et le web, modèle non relationnel (ADR-001 §4).

## Conséquences

- Le schéma du `payload` est versionné, comme la sauvegarde : un appareil plus ancien refuse un payload d'un schéma inconnu et le dit.
- **Non vérifié :**
  - le coût en batterie et en données de la synchronisation ;
  - le comportement de `sqlite-web` (une seule connexion) avec un `SyncEngine` actif dans le navigateur.

  Les deux sont à mesurer en M6.
