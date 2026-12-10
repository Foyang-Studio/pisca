# ADR-011 — Codes d'activation : essai de 30 jours, licences, licence pilote d'Audrey

- **Statut** : proposé le 2026-12-10
- **Décideur** : ingénieur principal. Les prix et les paliers relèvent du fondateur
- **Exigences** : CA-90.1 (essai de 30 jours par code gratuit, une fois par ferme), CA-90.2 (rien de perdu ni bloqué en lecture à la fin), CA-91.1 (code saisi hors ligne, vérifié localement, format signé, avec une durée), CA-91.2 (licence pilote d'Audrey sans limite)

## Contexte

- Le paiement se fait en mobile money, hors du store : le paiement in-app est en Won't.
- L'app doit vérifier un code **sans réseau**.
- Le code doit donc porter sa propre preuve.

## Décision

### 1. Contenu d'un code
Une **licence** est un petit message signé :

| Champ | Taille | Sens |
|---|---|---|
| `v` | 1 octet | Version du format |
| `tier` | 1 octet | `ferme` ou `programme` ; `essai` est un palier Ferme limité dans le temps |
| `farm` | 8 octets | Les 8 premiers octets de l'identifiant de ferme, ou zéro pour un code **non lié** (essai, code acheté avant la création de la ferme) |
| `issued` | 4 octets | Jour d'émission (jours depuis 2026-01-01) |
| `days` | 2 octets | Durée en jours ; `0xFFFF` = sans limite (licence pilote) |
| `nonce` | 4 octets | Rend chaque code unique |
| `sig` | 64 octets | Signature **Ed25519** des champs précédents |

- **Taille :** 84 octets, encodés en **Base32 Crockford**, soit 135 caractères en groupes de 5. C'est trop long à taper : le code se colle ou se lit par **QR**. Pour la saisie au clavier, une forme courte est prévue en M7 si l'expérience l'exige, avec une signature tronquée vérifiée en ligne.
- **Clé :** la clé publique est embarquée dans l'app. La clé privée reste **hors du dépôt**, dans le gestionnaire de secrets du fondateur. Les codes sont émis par un outil en ligne de commande (`tools/licence`, M7) qui lit la clé dans une variable d'environnement.

### 2. Vérification et état
- **Vérification :** l'app vérifie la signature, puis le lien à la ferme (si `farm ≠ 0`), puis l'unicité : un `nonce` déjà utilisé sur cette ferme est refusé. L'essai, lui, est refusé si un essai a déjà été activé sur la ferme (CA-90.1).
- **Enregistrement :** la licence active va dans la base (table `licence`), dans la sauvegarde, et au journal d'audit.
- **Fin de période :** les fonctions du palier passent en **lecture seule** (CA-90.2). Aucune donnée n'est effacée ni masquée.
- **Horloge :** l'expiration se compare au **plus grand instant jamais vu** par l'app, gardé dans DataStore, et non à l'horloge du téléphone seule. Reculer la date ne prolonge pas une licence.

### 3. Licence pilote d'Audrey
Un code `tier = ferme`, `days = 0xFFFF`, lié à sa ferme, émis une fois en M2 (CA-91.2).

## Options écartées

- **HMAC avec une clé partagée.** La clé serait dans l'app, donc extractible, et quiconque pourrait fabriquer des codes.
- **Vérification en ligne seule.** Contraire à « saisi hors ligne » (CA-91.1).
- **Licence par le Play Store.** Pas de mobile money, et Won't au PRD.

## Conséquences

- **Contournement accepté :** une app modifiée peut sauter la vérification. Le risque est accepté, à la hauteur du prix. Il n'y a pas d'obfuscation lourde ni de contrôle d'intégrité avant M7.
- **Ed25519 :** il est natif dans le JDK 15 et plus. Côté Android, il ne serait disponible qu'à partir d'une API récente (l'API 33, selon ce que nous en savons ; **non vérifié** dans la documentation). **Avec `minSdk` 24, on ne peut donc pas compter dessus.** Il faut une implémentation en `commonMain` : une bibliothèque KMP vérifiée en M7, ou une vérification maison testée contre les vecteurs de la RFC 8032. Ce choix est à trancher en M7. **Non vérifié.**
- **Révocation :** il n'y en a pas avant M6. En M6, le serveur peut publier une liste de `nonce` révoqués.
