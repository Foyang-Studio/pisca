# ADR-007 — Packs : format, statuts, versions, surcharges, validation

- **Statut** : proposé le 2026-12-10
- **Décideur** : ingénieur principal
- **Base** : `docs/01-spec/packs/README.md` (schéma 2 du lot 2). Constats de la Revue C5, C7 et C10 (phase 1).

## Contexte

Toute valeur métier vit dans un pack (R10). Le format et les cinq statuts (`SOURCED`, `CALCULATED`, `HYPOTHESIS`, `TO_CONFIRM`, `INVARIANT`) sont posés en phase 1. Cet ADR tranche ce qui ne l'est pas encore :
- le chargement ;
- la règle des versions ;
- les surcharges ;
- la validation en CI, dont les références entre packs (C10).

## Décision

### 1. Format et chargement
- **Source unique :** les fichiers de `docs/01-spec/packs/`. En M1, une tâche Gradle (`syncPacks`) les copie dans `core/packs/src/commonMain/composeResources/files/packs/`. Un test vérifie que les deux copies sont identiques.
- **Lecture :** au premier accès, par kotlinx.serialization. Les objets valeur sont lus en `PackValue<T>(value, unit, source, status, confidence, editable, note)`, et les grandes tables en types dédiés. Les packs sont lus une fois, puis gardés en mémoire.
  - **Écart en cours (2026-12-15, M1b, accepté par la Revue de la PR #13). Échéance : porte de remise de M2.** M1 lit chaque pack comme un arbre JSON (`JsonObject`) et le valide au chargement : enveloppe, schéma lisible, grades et sources citées, HYPOTHÈSES modifiables avec confiance, INVARIANTS figés, type des champs lus (`PackValidator`). Aucune classe `PackValue<T>` n'existe encore, parce qu'aucun moteur ne lit de valeur avant M2 : des classes sans lecteur seraient du code mort.
  - **Coût, tant que l'écart dure :** un champ mal nommé ou du mauvais type n'apparaît qu'à l'exécution, au moment où on le lit. Il n'apparaît ni à la compilation ni au chargement.
  - **Retour à cette décision en M2 :** chaque moteur lit sa partie du pack en classes typées, et un test charge chaque pack réel dans ces classes. C'est une condition de la porte de remise de M2 (`jalons.md`). Une fois l'écart fermé, ce paragraphe disparaît.
- **Pack invalide au chargement.** C'est un bug, pas un cas d'utilisation, car il a passé la CI. L'app écrit l'erreur au journal de plantage local et refuse d'utiliser ce pack. Si c'est le pack de l'espèce ou du pays de la ferme, elle affiche un écran d'erreur qui propose l'envoi du journal. Elle ne calcule jamais avec une valeur par défaut inventée.

### 2. Statuts : ce qu'ils déclenchent dans l'app

| Statut | Affiché | Modifiable | Exemple |
|---|---|---|---|
| `SOURCED` | Source et grade dans « D'où vient ce chiffre ? ». « Source officielle » seulement pour le grade `official` | Selon `editable` | Table FAO |
| `CALCULATED` | Source et calcul (`note`) | Selon `editable` | Mortalité de 0,0005 par jour |
| `HYPOTHESIS` | Badge « hypothèse » et confiance, dans les paramètres avancés | **Toujours** | Densité maximale de 40 kg/m³ |
| `TO_CONFIRM` | Badge « à confirmer » | Selon `editable` | Mentions de la liste libératoire |
| `INVARIANT` | Rien, ou la raison si on la demande | **Jamais** | Numérotation sans trou |

### 3. Versions
- **SemVer, comme le README :**
  - majeure : le schéma ou le sens d'une valeur change ;
  - mineure : une nouvelle valeur ;
  - corrective : une correction de valeur.
- **`schemaVersion`** est un entier, augmenté à chaque changement de structure. Le code lit les schémas 2 et suivants ; un pack d'un schéma inconnu est refusé au chargement.
- **Calcul figé :** chaque calcul enregistré porte `packVersion` (ADR-006). Un changement de pack ne réécrit pas l'historique.
- **Mises à jour sans nouvelle version de l'app :** à partir de M6 seulement, par le serveur, facultatives et signées (ENF-1.2). Jusque-là, un pack ne change qu'avec l'app.

### 4. Surcharges (`PackOverride`)
- **Table `pack_override` :** `farmId`, `packId`, `path` (JSON Pointer, par exemple `/density/maxKgPerM3Static/value`), `value` (JSON), `previousPackVersion`, `occurredAt`. Elle est tracée au journal d'audit et incluse dans la sauvegarde.
- **Surcharges permises :** seulement pour un objet valeur `editable: true`, ce qui inclut toutes les HYPOTHÈSES. Le chemin doit exister dans la version courante du pack. Une surcharge d'INVARIANT est refusée par le domaine, et ce refus est testé.
- **Quand le pack change de version :**
  - si le chemin existe toujours, la surcharge survit ;
  - si la valeur du pack a changé depuis la surcharge, une carte le dit : « la valeur conseillée est passée de 40 à 35 kg/m³, tu gardes 45 » ;
  - si le chemin a disparu, la surcharge est archivée et la carte le dit.
- **Réglage :** « Revenir à la valeur conseillée » supprime logiquement la surcharge.

### 5. Validation en CI (ENF-9.4)

Deux niveaux, **exécutables dès la phase 3**, avant tout code Kotlin.

1. **Schémas JSON**, draft 2020-12, dans `docs/01-spec/packs/schema/` :
   - un schéma commun (enveloppe, objet valeur, sources) ;
   - un schéma par type de pack.

   Ils fixent les règles de forme :
   - une HYPOTHÈSE a une confiance et `editable: true` ;
   - un INVARIANT a `editable: false` ;
   - chaque source a un `sourceGrade`.
2. **Contrôle de cohérence** (`docs/01-spec/packs/outils/verifier.py`, Python standard) :
   - chaque `source` cite une clé de `sources` ;
   - la liste des invariants est exactement celle du README ;
   - les tables sont monotones quand elles doivent l'être ;
   - **les références entre packs existent** : chaque `countryPack.x.y` ou `speciesPack.x.y` cité par une règle du RulePack doit exister (constat C10).

La CI lance les deux à chaque push (`ci.md`, job `packs`). En M1, le même contrôle est réécrit en test Kotlin dans `core:packs`. Les deux doivent alors donner le même résultat sur les mêmes fichiers.

## Conséquences

- Un pack mal formé ne peut pas atteindre `main`.
- Les schémas deviennent un contrat : ajouter un champ demande de modifier le schéma et d'augmenter `schemaVersion` si la structure change.
- **Ce qui n'est pas validé par schéma :**
  - la justesse d'une valeur : c'est le rôle des golden tests ;
  - le texte des messages : c'est le rôle des ressources traduisibles.
