# ADR-015 — Plusieurs fermes, import de fichiers, dossier comptable, changement de téléphone

- **Statut** : proposé le 2026-12-15, à la suite des décisions du fondateur du même jour
- **Décideur** : ingénieur principal
- **Exigences** : US-100 et US-101 (E11), US-110 et US-111 (E12), US-43 et US-44 (E5), CA-81.2, ENF-7.2, ENF-7.4, R1, R10
- **Liens** : ADR-006 (données), ADR-008 (plateforme), ADR-009 (synchronisation), ADR-010 (numérotation des reçus), ADR-011 (licence), ADR-014 (chiffrement)

## Contexte

Le fondateur a tranché le 2026-12-15 :
- **plusieurs fermes**, sélecteur et vue consolidée, **tout en M2** ;
- **import** de CSV libres et de PDF dont le modèle est connu ;
- **export** des éléments de la comptabilité ;
- **changement ou perte de téléphone** couvert par la sauvegarde automatique d'Android, en plus du fichier de sauvegarde.

Trois de ces choix touchent la structure des données dès M1. Ce sont eux qu'on ne peut pas rattraper plus tard.

## Décision

### 1. Plusieurs fermes

**Périmètre des données.**
- Chaque table métier porte `farmId` (déjà prévu par ADR-006). Ce qui change : **la ferme n'est jamais implicite**. Aucun dépôt ne lit une « ferme courante » globale. Chaque requête reçoit `farmId` en paramètre.
- La ferme active est un `StateFlow<FarmId>` (`ActiveFarm`, dans `core:domain`, persisté dans DataStore). Les écrans le lisent et le passent aux cas d'usage.
- **Garde outillée :** un test Konsist vérifie que chaque requête d'un DAO sur une table qui a `farmId` filtre par `farmId`. Il est éprouvé par une violation volontaire (méthode FOYANG TECH).
- **Contacts partagés :** une table `party` (personne ou entreprise) sans `farmId`, et une table `party_farm (partyId, farmId, ...)` qui porte tout ce qui est propre à une ferme : soldes, prix habituel, canal. Une dette n'est jamais partagée entre deux fermes (CA-100.4).

**Vue consolidée (US-101).**
- Un module de lecture `PortfolioQueries` agrège ferme par ferme, puis **par devise**. Le type de retour est `Map<CurrencyCode, Money>`, jamais un `Money` seul. Il est donc impossible d'additionner du XAF et du XOF par erreur, même en écrivant vite.
- Le conseiller produit ses cartes ferme par ferme ; le tri final se fait sur toutes, et chaque carte garde son `farmId`.

**Interface.**
- Bascule de ferme : retour à Aujourd'hui de la ferme choisie, avec une transition d'éléments partagés sur le nom de la ferme (charte de mouvement, US-06).
- Le splash affiche le nom de la ferme active (CA-00.1).
- La recherche (ADR-013) indexe la ferme active, et offre « dans toutes les fermes » en second niveau.

**Licence (ADR-011).** Les codes sont déjà liés à une ferme. Aucune structure ne change. Le prix d'une deuxième ferme est une décision commerciale de M7.

**Synchronisation (ADR-009).** `party` est la seule table hors ferme. En M6, elle appartient au **compte**, pas à une ferme. Le curseur de réception devient « par ferme, plus le compte ».

### 2. Import de fichiers

**Chaîne en cinq étapes, toutes dans `core:domain` sauf la lecture des octets :**

1. **Source :** octets et nom du fichier, obtenus par le sélecteur de fichiers du système (ADR-008).
2. **Lecture :**
   - CSV : lecteur RFC 4180 écrit en `commonMain`. Il détecte le BOM, l'UTF-8 et Windows-1252, et devine le séparateur (`,` `;` tabulation) ;
   - PDF : extraction du texte derrière une interface `PdfTextReader` (ADR-008). Le choix de la bibliothèque est un **spike de M3** (voir « Non vérifié »).
3. **Association :** colonnes du fichier → champs de Pisca. Les associations sont retenues par empreinte d'en-tête (`ImportProfile`). Le format d'export de Pisca a un profil intégré.
4. **Validation et doublons :**
   - **montants lus en texte puis convertis en `Long` d'unités mineures**, jamais par `Double` (R1). « 1 500,50 » et « 1,500.50 » sont reconnus ; un montant ambigu (« 1.500 ») fait poser la question une fois par fichier ;
   - **empreinte de doublon** : hachage de `(date, montant, référence normalisée, tiers normalisé)`, comparé aux écritures existantes et aux imports passés (`import_line.fingerprint`, unique par ferme).
5. **Engagement :** une seule transaction Room écrit le lot d'import (`import_batch`), ses événements avec `source = import` et `importBatchId`, et leurs lignes d'outbox (ADR-009).

**Annulation (CA-110.5).** Les événements sont en ajout seul (ADR-006). Annuler un import écrit les **événements inverses** de tout le lot, dans une transaction. Une ligne importée qui a déjà servi à émettre un reçu ne s'annule pas silencieusement : l'aperçu de l'annulation la signale, et elle demande un avoir (ADR-010 §2).

**Relevés MTN MoMo et Orange Money (CA-111.2).**
- Les modèles sont des données du `CountryPack` (R10) : version, marqueurs qui reconnaissent le relevé, expressions par colonne, correspondance des types d'opération.
- Chaque modèle a ses tests de référence, à partir de **relevés réels anonymisés**. Tant qu'aucun relevé réel n'est disponible, le modèle reste au statut HYPOTHÈSE (ADR-007) et n'est pas proposé à l'utilisatrice.

**PDF produits par Pisca (CA-111.1).** Ils embarquent leurs données en pièce jointe PDF (`/EmbeddedFiles`, JSON versionné comme la sauvegarde). Le réimport lit cette pièce jointe, pas la mise en page.

### 3. Dossier comptable (US-43)

- Le dossier est une archive ZIP : CSV par journal, PDF lisible, reçus émis, pièces justificatives.
- L'écriture du ZIP est derrière une interface d'ADR-008 : `java.util.zip` sur Android et desktop, à décider pour le web en M6.
- La correspondance avec le plan SYSCOHADA (`accounting.chartMapping`) est une donnée du `CountryPack`, au statut HYPOTHÈSE jusqu'à sa relecture par un comptable (R10).

### 4. Changement ou perte de téléphone (US-44)

**Sauvegarde automatique d'Android.**
- `android:allowBackup="true"` :
  - `fullBackupContent` pour Android 11 et moins ;
  - `dataExtractionRules` pour Android 12 et plus, avec deux sections : `cloud-backup` (compte Google) et `device-transfer` (transfert direct à la mise en route du nouveau téléphone, par câble ou sans fil).
- **Inclus :** la base Room **avec ses fichiers `-wal` et `-shm`**, et les fichiers DataStore.
- **Exclus :** caches, index de recherche (reconstruit), polices téléchargées s'il y en a.
- **Chiffrement :** la sauvegarde Google est chiffrée de bout en bout quand le téléphone a un verrouillage d'écran. On choisit `disableIfNoEncryptionCapabilities="false"`. Pour Audrey, perdre ses données est un risque plus grave que leur exposition dans son propre compte Google (ADR-014). Paramètres conseille d'activer un verrouillage d'écran si aucun n'est actif.

**Détection d'une restauration.**
- Un marqueur d'installation est écrit dans `noBackupFilesDir`, qu'Android n'inclut jamais dans une sauvegarde.
- Si une base existe au démarrage mais que le marqueur manque, l'app sait qu'elle a été **restaurée sur un autre appareil**. Elle :
  1. applique ADR-010 §3 : nouvelle série de reçus, sauf si l'utilisatrice déclare l'ancien téléphone perdu ou remis à zéro (choix écrit au journal d'audit) ;
  2. vérifie l'intégrité de la base et reconstruit les projections (ADR-006) ;
  3. affiche « Ferme retrouvée : données du <date de la dernière écriture> ».

**Limites, dites à l'utilisatrice.**
- La sauvegarde automatique ne passe qu'une fois par jour environ (Wi-Fi, téléphone inactif et en charge). On peut perdre jusqu'à un jour de saisies. Le rappel hebdomadaire du fichier (CA-40.3) reste.
- Le quota est de **25 Mo**. Au-delà, Android cesse de sauvegarder l'app **sans rien dire**. Pisca mesure la taille de ses fichiers sauvegardés et, à 80 % du quota, affiche une carte qui invite au fichier de sauvegarde.

**Desktop :** le fichier de sauvegarde (US-40) reste le moyen de transfert jusqu'au compte de M6.

## Options écartées

- **Ferme implicite globale** (singleton « ferme courante » lu par les dépôts). Plus court à écrire, mais une seule requête oubliée mélange deux fermes, et rien ne le voit avant un client.
- **Total consolidé converti dans une devise.** Il faudrait un taux de change, donc une donnée externe datée. Les fermes du même pays ont la même devise ; un total par devise suffit.
- **Lecture de PDF quelconques ou scannés.** Taux d'erreur incompatible avec des chiffres comptables. Repoussé (décision du fondateur).
- **Sauvegarde dans Google Drive par l'API.** Il faut une connexion OAuth, un écran de consentement Google et une revue de l'app par Google, ce qui va contre ENF-7.2. La sauvegarde automatique du système donne l'essentiel sans compte.
- **Transfert direct par QR et Wi-Fi local.** Non retenu par le fondateur pour l'instant. Le transfert à la mise en route (`device-transfer`) en couvre une partie.

## Conséquences

- **M1** : `ActiveFarm`, `party` et `party_farm`, la garde Konsist sur `farmId` et `import_batch` entrent dans le schéma initial. Ils coûtent peu maintenant ; une migration les coûterait beaucoup.
- **M2** grossit : sélecteur, vue consolidée, sauvegarde automatique et détection de restauration.
- **M3** : import CSV, PDF de Pisca, dossier comptable. **M4** : relevés MoMo.
- Les jalons sont à réestimer (`completude.md` §4).

## Non vérifié

- **Extraction de texte PDF.** Trois pistes pour le spike de M3, aucune mesurée :
  - API de texte de `PdfRenderer` ou d'`androidx.pdf` : versions d'Android couvertes **à vérifier**, probablement pas Android 7 à 14 ;
  - PdfBox-Android : complet, mais son poids dans l'APK n'est pas mesuré et pèse sur le budget de 15 Mo par ABI ;
  - un lecteur minimal limité aux PDF texte non compressés : léger, mais peut-être insuffisant pour les relevés réels.
- **Formats réels des relevés MoMo et Orange Money** : aucun exemplaire en main. À demander à Audrey (`recueil-audrey.md`).
- **Sauvegarde automatique :** restauration réelle (`bmgr backupnow`, désinstallation, réinstallation) et transfert à la mise en route, à faire sur un appareil à la porte de M2. Robolectric ne l'exerce pas.
- **Taille de la base** au bout d'un an d'usage par rapport au quota de 25 Mo : HYPOTHÈSE de quelques Mo, à mesurer en M2.
- **Comportement de la sauvegarde avec une base ouverte en WAL :** Android arrête l'app avant de copier ses fichiers, ce qui devrait donner une copie cohérente. À prouver par le test de restauration de M2.
