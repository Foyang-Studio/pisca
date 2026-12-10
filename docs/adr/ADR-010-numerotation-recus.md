# ADR-010 — Numérotation des reçus sur un ou plusieurs appareils

- **Statut** : proposé le 2026-12-10
- **Décideur** : ingénieur principal
- **Exigences** : CA-51.1 (numérotation continue, sans trou, par ferme et par série ; jamais réutilisée), CA-51.4 (avoir numéroté), PRD §4 (restauration d'une vieille sauvegarde). Pack CM : `receipt.numbering` (`sequentialNoGaps` et `cancellation`, INVARIANTS ; `pattern` `{prefix}-{year}-{seq:05}`, HYPOTHÈSE dont le préfixe par appareil est renvoyé à cet ADR)

## Contexte

Sur un seul appareil, un compteur dans la transaction de la vente suffit. Avec plusieurs appareils hors ligne (M6), deux téléphones peuvent émettre le même numéro le même jour. Un compteur central exigerait le réseau au moment de la vente : c'est contraire à ENF-1.

## Décision

### 1. Une série par appareil
- **Forme du numéro :** `{prefix}-{year}-{seq:05}`. Le préfixe est **la série de l'appareil** : une lettre et un chiffre (`A1`, `A2`, `B1`…) attribués à l'installation. Exemple : `A1-2027-00042`.
- **Séquence :** continue et sans trou **à l'intérieur de chaque série**. L'INVARIANT `sequentialNoGaps` s'applique à chaque série, ce qui est la seule garantie tenable hors ligne. La séquence repart à 1 au 1er janvier. **L'année est celle de l'émission du reçu** (`recordedAt`, dans le fuseau de la ferme), pas celle de la vente (`occurredAt`). Une vente de décembre saisie en janvier prend donc un numéro de la nouvelle année, et ne rouvre jamais la série d'une année close (Revue de la PR #4). Le reçu porte les deux dates : celle de la vente et celle de l'émission. Pour être juste, cette année d'émission ne doit pas reculer avec l'horloge : on prend `max(recordedAt, dernière émission connue)`.
- **Écriture :** la table `receipt_counter (farmId, series, year, last)` est incrémentée **dans la transaction** qui écrit la vente et son reçu. Un numéro n'existe jamais sans son reçu, et un reçu jamais sans son numéro.
- **Un seul appareil (M1 à M5) :** série `A1`. L'utilisatrice voit `A1-2027-00042`.

### 2. Avoirs
Un avoir prend un numéro de la **même série** que l'appareil qui l'émet, préfixé `AV` : `AV-A1-2027-00003`. Il cite le reçu annulé. Le reçu reste visible, marqué « annulé par AV-A1-2027-00003 ».

### 3. Restauration
- **Restaurer une sauvegarde** remet le compteur à `max(numéro de la sauvegarde, plus grand numéro connu sur l'appareil)` (PRD §4). Le plus grand numéro connu est conservé hors de la base, dans DataStore, et n'est jamais diminué.
- **Restaurer sur un autre téléphone :**
  - **avant M6**, il prend une **nouvelle série** (`A2`), sauf si l'utilisatrice déclare que l'ancien téléphone est perdu ou remis à zéro. Le choix est écrit au journal d'audit ;
  - **en M6**, le serveur attribue les séries et refuse une série déjà vivante.

### 4. M6, plusieurs appareils
Le serveur tient le registre des séries par ferme. Un appareil hors ligne garde sa série et numérote seul, sans conflit possible. Le relevé des reçus (export, bilan) trie par date, puis par série.

## Options écartées

- **Compteur central** (serveur). Exige le réseau à chaque vente.
- **Plages réservées** (l'appareil A reçoit 1-500, l'appareil B 501-1000). Les numéros ne suivent plus l'ordre du temps, et une plage épuisée hors ligne bloque la vente.
- **Numéro dérivé de l'UUID.** Non séquentiel, illisible au téléphone pour un client.

## Conséquences

- **Le pack CM change de version mineure :**
  - `receipt.numbering.pattern` garde sa forme ;
  - la note du préfixe renvoie à cet ADR ;
  - une clé `receipt.numbering.seriesFormat` (HYPOTHÈSE) décrit la forme de la série.

  À faire en M3.
- **Tests :**
  - **trou impossible :** propriété testée sur 10 000 ventes simulées, avec mort du processus aléatoire ;
  - **restauration d'une vieille sauvegarde :** le compteur ne recule pas ;
  - **deux séries :** aucune collision.
- **Non vérifié :** la mention de la série sur un reçu imprimé, et sa lisibilité pour les clients d'Audrey. À montrer à Audrey en M3.
