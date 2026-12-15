# Jalons M1 à M7

Le périmètre vient du PRD §2 (colonnes Must et Should) et de `completude.md` (E11 à E14, US-43, US-44, P1 à P15). Les cibles viennent de `qualite.md`.

**Chaque jalon est livrable, démontrable et indépendant.** Il se clôt par la porte commune (§1) et par son journal, qui contient toujours une section « Non vérifié à ce stade ».

> **Réestimation du 2026-12-15.** Ce document remplace le calendrier de `PROJECT_BRIEF.md` (12,5 semaines) et l'estimation précédente de Dev (environ 26 semaines). Aucune des deux ne comptait les ajouts du 2026-12-15. **Nouvelle estimation : 35,5 à 64 semaines de travail, environ 45 probables**, plus une demi-semaine de fêtes et les attentes du §4.4. Aucune fonction validée n'est retirée.
>
> **Tant que la vitesse de M1 n'est pas mesurée, la valeur probable est plutôt une borne basse, et la haute n'est pas un plafond.** L'estimation a déjà doublé une fois (12,5 → 26 semaines), puis pris 74 % (26 → 45). La disponibilité de 15 à 25 h par semaine porte à elle seule un écart de ± 25 % : 45 semaines font 675 à 1 125 heures. Les ajouts sont chiffrés par comparaison, sans découpage en tâches.
> Deux ordres sont proposés au §4 : l'ordre décidé (A) et un ordre qui raccourcit M2 (B). **Le choix revient au fondateur (`[DEC]`).**

## 0. Comment lire les estimations

- **Une seule personne développe**, à 15-25 h par semaine, comme pour l'estimation précédente. La revue, les corrections demandées par la Revue et le journal de jalon sont compris.
- Une estimation se lit **basse / probable / haute**, en semaines :
  - **basse** : tout se passe comme prévu ;
  - **probable** : quelques reprises, une porte à refaire ;
  - **haute** : chaque point de la ligne « ce qui la fait varier » coûte cher. La somme des hautes suppose que tout dérape en même temps. Ce n'est pas un plafond : une vitesse plus lente que prévu la dépasse (encadré de tête).
- La ligne de base de chaque jalon est l'estimation précédente (environ 26 semaines au total). Les ajouts du 2026-12-15 sont chiffrés à part, pour que le fondateur voie ce que chacun coûte.
- **Rien n'est mesuré.** Le spike a compilé le socle, mais il ne dit rien de la vitesse sur du code métier. La vitesse réelle de M1 recalibre tout le reste (§6).

## 1. Porte commune à tous les jalons

1. **CI verte** sur `main`, avec la vérification Roborazzi (`verifyRoborazziJvm` depuis le spike, `spike-m1-rapport.md`). Toutes les gardes de `tests.md` §2.4 passent, et chacune a été **éprouvée** une fois.
2. **Test de chaîne sans doublure** allongé des fonctions du jalon (`tests.md` §2.1).
3. **Isolation entre fermes** : le test de comportement de l'ADR-015 §1 couvre chaque DAO ajouté au jalon. Deux fermes sont remplies, et aucune lecture pour la ferme A ne rend une ligne de la ferme B.
4. **Articles d'aide** de chaque écran, fonction et réglage livrés au jalon. La garde CA-05.3 est verte. La **recherche unique** trouve chaque fonction et chaque réglage du jalon.
5. **Mode avion** : parcours complet sur un appareil réel (ENF-1.1).
6. **Cibles bloquantes** de `qualite.md` mesurées et consignées.
7. **Scénarios de retour** (PRD §5) des écritures du jalon : testés.
8. **Recherche des modules morts** : chaque module déclaré dans `settings.gradle.kts` est importé quelque part.
9. **Journal du jalon**, avec « Non vérifié à ce stade » rempli.

## 2. Les jalons, dans l'ordre décidé (A)

Les éléments marqués **↪ B** changent de jalon dans l'ordre B (§4). Ils sont ici à leur place décidée.

### M1 — Socle, design system et premier lancement

**Estimation : 2,5 / 3,25 / 4,5 semaines.**

| Poste | Basse | Probable | Haute |
|---|---|---|---|
| Base (estimation précédente) | 2,5 | 3 | 4 |
| Spike de compilation déjà fait (PR #5) | −0,25 | −0,25 | −0,25 |
| Schéma multi-fermes : `ActiveFarm`, `party` et `party_farm`, portée de l'outbox, `source = import` et `importBatchId` ; garde Konsist `farmId` intégrée ; test de comportement d'isolation | 0,25 | 0,5 | 0,75 |

Ce qui la fait varier : le design system complet (5 palettes, 4 accords typographiques, mouvement), les gardes R2, R4 et R9 encore à écrire et à éprouver.

- **Socle :**
  - modules de `modules.md` ;
  - plugins de convention et catalogue contrôlé contre l'ADR-001 (faits au spike) ;
  - gardes R1, R2, R3, R4, R6, R7 et R9, éprouvées (R1, R3, R6 et R7 le sont depuis le spike).
- **Design system :**
  - tokens générés depuis `tokens.json` ;
  - 5 palettes, dont la dynamique ;
  - 4 accords typographiques réduits aux caractères utiles ; poids mesuré, **retrait de l'accord Net au-delà de 1 Mo** (décision du 2026-12-10) ;
  - taille du texte ;
  - mouvement (`PiscaMotion`) ;
  - composants de `composants.md` avec previews et tests d'image.
- **Écran d'ouverture :** les deux étages de l'ADR-004, concept A « Goutte » seulement.
- **Accueil (E1)** : pays, espèce, bacs et volume, boîte de mesure (US-01 à US-03). Packs embarqués et validés.
- **Paramètres :** rubrique **Apparence** (couleurs, police, taille, aperçu en direct).
- **Recherche unique et aide contextuelle sur les écrans de M1.** Index en mémoire (ADR-013) ; l'index FTS arrive avec les premières données, en M2.
- **Base Room avec outbox** (ADR-006, ADR-009 §1), dans sa forme multi-fermes de l'ADR-015 §1 ; journal de plantage local.
- **Porte de M1 :**
  - accueil en moins de 2 minutes, sans réseau ;
  - démarrage mesuré (non bloquant) ;
  - taille de l'APK mesurée (alerte) ;
  - contrastes à 0 échec ;
  - **vitesse réelle consignée** dans le journal, et le §4 recalculé (§6).

### M2 — Le vrai élevage d'Audrey

**Estimation (ordre A) : 5,75 / 7,25 / 10,25 semaines. Ordre B : 4,25 / 5 / 7.**

| Poste | Basse | Probable | Haute | Ordre B |
|---|---|---|---|---|
| Base (estimation précédente) | 3,5 | 4 | 5 | reste, sauf I2 (0,25) ↪ M3 |
| Plusieurs fermes, partie données : sauvegarde de toutes les fermes ou d'une seule, recherche limitée à la ferme active, isolation des DAO de M2 | 0,5 | 0,5 | 0,75 | reste |
| Plusieurs fermes, partie écran : création d'une autre ferme, sélecteur, bascule animée, nom sur le splash (US-100) | 0,25 | 0,5 | 0,75 | ↪ M3 |
| Vue consolidée « Toutes mes fermes » (US-101) | 0,75 | 1 | 1,5 | ↪ M3, M4 et M5 |
| Sauvegarde automatique Android et détection de restauration (US-44) | 0,5 | 0,75 | 1,5 | reste |
| Verrouillage de l'app (P10) | 0,25 | 0,5 | 0,75 | ↪ M3 |

Ce qui la fait varier :
- la reprise en cours de cycle et le jumeau à fourchettes ;
- la sauvegarde automatique, qui ne s'éprouve que sur appareil (§5) ;
- la carte A11, qui demande un premier fil de cartes du conseiller trois jalons avant son moteur (M5).

- **Objectif inchangé : Audrey utilise l'app sur son vrai élevage.**
- **Fonctions :**
  - bacs, lots, **reprise en cours de cycle**, jumeau avec fourchettes (ADR-006 §5) ;
  - alimentation : plan de repas, « Nourri » en un geste, appétit, rappels, **action Nourri depuis la notification** (I1), raccourcis (I2, **↪ B**) ;
  - **mode « À satiété » (US-20b)**, le défaut d'Audrey :
    - horaires préréglés « toutes les 4 h de 7 h à 19 h » (`meals.satietySchedulePresets`) ;
    - quantité réellement donnée, préremplie avec celle de la veille ;
    - ration calculée affichée comme référence ;
    - carte A11 au-delà de +25 % trois jours de suite ;
  - morts, pesées, comptages ;
  - sauvegarde, restauration (chiffrée en option, ADR-014) et export CSV ;
  - **plusieurs fermes (E11)** : sélecteur et création (US-100, **↪ B**), vue consolidée (US-101, **↪ B**) ;
  - **sauvegarde automatique Android (US-44)** et détection d'une restauration sur un autre appareil (ADR-015 §4) ;
  - **verrouillage de l'app (P10, ↪ B)**.
- **Préalable levé :** le raccord de la ration (ADR-012) est accepté (option 1), et ses golden tests sont modifiés (G1.5 à G1.12, lot 3b).
- **Licence pilote d'Audrey :** un code permanent (ADR-011). L'outil d'émission minimal est prêt en M2, même si les paliers payants viennent en M7.
- **Porte de M2 :**
  - reprise chronométrée avec Audrey (≤ 5 min, CA-10.5) ;
  - Q1, Q2, Q3, Q6, Q13 et Q15 bloquants ;
  - **restauration testée en CI** ;
  - **restauration automatique réussie sur le même appareil** : `bmgr backupnow`, désinstallation, réinstallation d'un APK signé avec la même clé ;
  - **restauration réussie sur un autre téléphone**, le cas réel d'US-44 : compte Google restauré pendant la mise en route du nouveau téléphone, Pisca installé avec la même clé ; marqueur d'installation absent, donc `deviceId` régénéré et nouvelle série de reçus (CA-44.3) ; message « Ferme retrouvée » affiché ;
  - isolation entre fermes prouvée sur les DAO de M2 ;
  - **plusieurs fermes, partie écran** (dans l'ordre A) : bascule de ferme en un geste, retour à Aujourd'hui de la ferme choisie ; un brouillon commencé reste attaché à sa ferme d'origine (PRD §4) ;
  - **vue consolidée** (dans l'ordre A) : deux fermes de devises différentes donnent deux totaux, jamais additionnés ni convertis (CA-101.2), prouvé par un test ;
  - **verrouillage P10** (dans l'ordre A) : l'app ne s'ouvre qu'avec le code ou l'empreinte, et l'écran est masqué dans les apps récentes, vérifié sur un appareil réel ;
  - O1 commence à se mesurer (≥ 85 % des jours avec un « Nourri » sur 4 semaines).

### M3 — Ventes, reçus, caisses, fournisseurs, import

**Estimation (ordre A) : 7 / 9 / 13 semaines.**

| Poste | Basse | Probable | Haute |
|---|---|---|---|
| Base (estimation précédente) | 3,5 | 4 | 5,5 |
| Fournisseurs, achats à crédit, dettes fournisseurs (P1) | 0,75 | 1 | 1,5 |
| Pièces justificatives jointes (P3) | 0,5 | 0,75 | 1 |
| Import CSV : assistant, aperçu, doublons, annulation d'un bloc (US-110) | 1 | 1,5 | 2 |
| Réimport des PDF de Pisca (CA-111.1) | 0,25 | 0,5 | 1 |
| Dossier comptable (US-43), **à reprendre en M4** pour sa section stock (§4.1) | 0,75 | 1 | 1,5 |
| Spike d'extraction de texte PDF (ADR-015, Non vérifié), en ouverture du jalon | 0,25 | 0,25 | 0,5 |

Ce qui la fait varier :
- les reçus en PDF et en image sur deux plateformes ;
- le choix de la bibliothèque PDF, qui doit aussi **écrire** une pièce jointe (`/EmbeddedFiles`, CA-111.1) et tenir dans le budget de 15 Mo par ABI (Q6) ;
- les séries de numérotation ;
- les formats réels des CSV.

- **Ventes :** vente rapide en 4 champs, prix conseillé et plancher, **reçu numéroté** (ADR-010), avoir, partage WhatsApp, crédit et relances, réservations.
- **Caisses et dépenses** ; SMS MoMo (I6).
- **Fournisseurs (P1)** : carnet, achats à crédit avec échéance, « ce que je dois » à côté de « ce qu'on me doit », prix du sac dans le temps.
- **Pièces justificatives (P3, ↪ B en M4b)** : photo ou PDF joint à une dépense ou à un achat.
- **Import (E12, ↪ B en M4b)** : CSV libre (US-110) et PDF produits par Pisca (CA-111.1).
- **Dossier comptable (US-43, ↪ B en M4b)** : dans l'ordre A, il sort en M3 **sans le stock d'aliment** au début et à la fin de la période (CA-43.2), qui n'existe qu'en M4. Il est donc **à reprendre en M4**, où sa section stock s'écrit. Le poste garde son chiffre : le travail est le même, réparti sur deux jalons (§4.1).
- **Should :** affiche « poissons disponibles » (I4), QR du reçu (I5), palette de commandes et mode marché (I11, I13).
- **Index FTS** des clients, fournisseurs, reçus et ventes.
- **Porte de M3 :**
  - vente en ≤ 30 s (CA-50.5) ;
  - Q4 et Q7 bloquants ;
  - formules interdites absentes de tous les textes (test) ;
  - essai d'un partage WhatsApp de bout en bout avec Audrey ;
  - **fournisseurs P1** : un achat à crédit puis un paiement partiel donnent le bon « ce que je dois », par fournisseur et par ferme, prouvé par le test de chaîne ; l'échéance dépassée crée une alerte ;
  - dans l'ordre A : un export de Pisca réimporté sans perte (aller-retour CSV et PDF) ; un import annulé d'un bloc, avec l'aperçu des trois cas de l'ADR-015 §2 ; une pièce justificative jointe retrouvée dans le fichier de sauvegarde ;
  - **dossier comptable** (dans l'ordre A) : archive ZIP d'un mois de test, avec un CSV par journal, le PDF, les reçus et les pièces ; l'absence de la section stock est écrite dans le dossier et au journal du jalon ;
  - dans l'ordre B : les trois portes de M2 marquées « dans l'ordre A » (bascule de ferme, total par devise, verrouillage P10) passent ici.

### M4 — Aliment et pilotage : MVP d'Audrey complet

**Estimation (ordre A) : 4,75 / 6 / 8,75 semaines.**

| Poste | Basse | Probable | Haute |
|---|---|---|---|
| Base (estimation précédente) | 2,5 | 3 | 4 |
| Employés et paie (P2, partie paie) | 0,5 | 0,75 | 1 |
| Prêts et tontines dans la trésorerie (P5) | 0,5 | 0,75 | 1 |
| Budget de cycle comparé au réel (P6) | 0,5 | 0,5 | 0,75 |
| Relevés MTN MoMo et Orange Money (CA-111.2) | 0,75 | 1 | 2 |

Ce qui la fait varier :
- la prévision d'aliment, qu'on ne valide qu'avec deux semaines de données réelles ;
- la trésorerie sur 12 mois, qui reçoit maintenant la paie, les prêts et les tontines ;
- les relevés MoMo, dont aucun exemplaire réel n'est en main (§5).

- **Fonctions :** stock par produit, jours d'autonomie, plan d'achat lié à la trésorerie, compte du lot, coût d'un poisson, trésorerie sur 12 mois, simulateur, « et si » sur le jumeau (I8).
- **Complétude :** paie en dépense récurrente avec avances déduites (P2) ; échéancier de prêt ou de tontine dans la trésorerie et les alertes (P5) ; budget prévisionnel par lot, prérempli par le simulateur (P6).
- **Import des relevés MoMo et Orange Money (CA-111.2, ↪ B en M4b).**
- **Dossier comptable, reprise** (ordre A seulement) : section stock d'aliment au début et à la fin de la période.
- **Should :** photo d'étiquette (I7).
- **Porte de M4 :**
  - prévision d'aliment comparée à la consommation réelle sur 2 semaines, avec un écart ≤ ± 15 % (CA-61.4, O3). En mode « À satiété », la consommation réelle est la somme des quantités données ;
  - **paie P2** : un salaire mensuel avec une avance déduite apparaît une seule fois dans la trésorerie sur 12 mois et dans le compte du lot ;
  - **prêts et tontines P5** : un échéancier de test se retrouve, échéance par échéance, dans la trésorerie sur 12 mois, et une échéance proche crée une alerte ;
  - **budget de cycle P6** : un budget prérempli par le simulateur, puis l'écart au réel affiché sur le lot en cours d'Audrey ;
  - dans l'ordre A : un relevé MoMo réel reconnu, si Audrey en a fourni un ; sinon, le modèle reste en HYPOTHÈSE, n'est pas proposé (ADR-015 §2), et le journal le dit ;
  - **dossier comptable complet** (dans l'ordre A) : un mois réel d'Audrey, avec le stock d'aliment, remis à un comptable ;
  - **fin du MVP d'Audrey** (`PROJECT_BRIEF.md`) : elle n'a plus besoin du cahier.

### M5 — Conseiller, eau, santé, risques

**Estimation (ordre A) : 6,75 / 9 / 12,5 semaines, dont 4,25 / 5,25 / 7,25 pour les Must.**

| Poste | Priorité | Basse | Probable | Haute |
|---|---|---|---|---|
| Base (estimation précédente) | Must | 2,5 | 3 | 4 |
| Module Risques : carte, impacts chiffrés, tests de résistance, recalcul à chaque événement (E13) | Must | 1,5 | 2 | 3 |
| Inventaire du matériel critique : pompe, groupe, bâches, avec leur coût de remplacement (partie de P4 dont le module Risques a besoin) | Must | 0,25 | 0,25 | 0,25 |
| Entretien, rappels, coût des pannes, renouvellement (reste de P4) | Should | 0 | 0,25 | 0,5 |
| Transformation, fumé et braisé (P7) | Should | 0,5 | 0,75 | 1 |
| Traçabilité (P9) | Should | 0,25 | 0,5 | 0,75 |
| Rapport mensuel en PDF (P11) | Should | 0,5 | 0,75 | 1 |
| Agenda unique (P13) | Should | 0,75 | 1 | 1,25 |
| Objectifs par cycle (P14) | Should | 0,5 | 0,5 | 0,75 |

Ce qui la fait varier :
- les 41 règles, chacune testée (déclencheur et message) ;
- les impacts chiffrés en F, qui lisent presque toutes les projections ;
- l'agenda, alimenté par toutes les fonctions déjà livrées.

- **Fonctions :**
  - moteur de règles et fil des 3 cartes ;
  - bilan du dimanche ;
  - eau (relevé en 10 s, seuils, renouvellement) ;
  - santé : guide, dose de sel, journal ;
  - widget (I3) ;
  - bilan partageable (I9) ;
  - ration qui apprend (I10) ;
  - **module Risques (E13)** : carte par ferme, impact chiffré en F, signaux, parade, tests de résistance de la trésorerie.
- **Dépendance de Risques à P4.** La carte des risques chiffre la « panne de matériel » (CA-120.1). Il lui faut donc l'inventaire du matériel critique et son coût de remplacement. Cette partie de P4 passe en **Must** avec le module Risques. Le reste de P4 (rappels d'entretien, coût des pannes) reste Should : s'il glisse, le risque « panne » se chiffre sur le coût de remplacement seul, sans historique des pannes, et la carte le dit.
- **Should :** score de la ferme ; reste de P4, P7, P9, P11, P13 et P14. Un Should qui manque de temps glisse en M7 par décision écrite au journal (§3), sans retarder la clôture de M5.
- **Porte de M5 :**
  - aucun faux positif sur une semaine de données réelles d'Audrey (CA-70.5) ;
  - liste noire de molécules testée contre tous les textes ;
  - un test de résistance (« aliment +20 % ») vérifié à la main sur la trésorerie d'Audrey ;
  - l'impact chiffré de la panne d'une pompe recalculé après l'ajout d'un équipement à l'inventaire ;
  - **vue consolidée complète** : la colonne des risques ouverts et le tri des cartes sur toutes les fermes, chaque carte nommant sa ferme (CA-101.3).

### M6 — Multi-appareils et web (Should)

**Estimation : 5 / 6,25 / 9 semaines.**

| Poste | Basse | Probable | Haute |
|---|---|---|---|
| Base (estimation précédente) | 4 | 5 | 7 |
| `party` au compte, curseur de réception « par ferme, plus le compte » (ADR-009, ADR-015 §1) | 0,25 | 0,5 | 0,75 |
| Tâches par personne (P2) | 0,5 | 0,5 | 0,75 |
| Rôle observateur (P12) | 0,25 | 0,25 | 0,5 |

Ce qui la fait varier :
- l'hébergement du serveur, qui n'est pas choisi (le prix de PowerSync est à revérifier, ADR-009) ;
- la cible web : elle est compilée à chaque CI depuis le spike, mais ses tests sont désactivés et elle n'a pas encore de base de données (`spike-m1-rapport.md`).

- **Fonctions :**
  - serveur Ktor ;
  - **synchronisation** (ADR-009), avec `party` servi seulement à travers une ferme où l'on a un rôle ;
  - séries de reçus attribuées par le serveur (ADR-010 §4) ;
  - rôles vérifiés côté serveur, dont l'**observateur** (P12) ;
  - tâches du jour attribuées à une personne (P2) ;
  - mode nourrisseur sans aucun montant ;
  - comptage anti-vol ;
  - cible **web** (Wasm, `sqlite-web`) ;
  - vérification en ligne du QR des reçus.
- **Porte de M6 :**
  - synchronisation sans perte ni doublon (test d'idempotence) ;
  - isolation entre fermes prouvée côté serveur ;
  - temps de premier affichage web mesuré.

### M7 — Pré-lancement (Should)

**Estimation : 3,75 / 4,5 / 6 semaines.**

| Poste | Basse | Probable | Haute |
|---|---|---|---|
| Base (estimation précédente) | 3,5 | 4 | 5 |
| Licence et plusieurs fermes : essai lié à l'installation ou au compte, palier qui limite le nombre de fermes (ADR-015 §1) | 0,25 | 0,5 | 1 |

Ce qui la fait varier : les publications (Play Store, MSI signé), dont les délais de validation ne dépendent pas de Dev.

- **Fonctions :**
  - paliers, **essai de 30 jours par code**, codes payés en mobile money (ADR-011), paywall ;
  - les deux questions de licence de l'ADR-015 §1, tranchées avant M7 ;
  - anglais ;
  - packs tilapia (P15, donné « M6-M7 » par le PRD : le pack est livré ici, M6 peut l'avancer), Côte d'Ivoire et Nigeria (Should) ;
  - dossier de crédit en PDF ;
  - journal du système minimal de trésorerie (SMT) ;
  - empoissonnements décalés ;
  - Sentry UE avec consentement ;
  - page de confidentialité.
- **Onboarding de découverte, en dernier**, une fois toutes les fonctions établies (demande du 2026-12-10).
- **Publication :** fiche Play Store, MSI Windows signé.
- **Porte de M7 :**
  - **audit qualité final** : la barre de qualité complète ;
  - parcours nouvel utilisateur jusqu'à l'abonnement ;
  - Q8 (≥ 99,5 % de sessions sans plantage) suivi dans Sentry ;
  - expérience de validation commerciale (O6).

**Hors de cette version :** P8, l'écloserie, à confirmer avec Audrey.

## 3. Ce qui fait glisser un jalon

- **Un Must manquant :** le jalon n'est pas clos.
- **Un Should :** il glisse d'un jalon, par décision écrite dans le journal.
- **Une porte non tenue :** le jalon reste ouvert. On ne baisse pas une cible sans l'accord du fondateur (`qualite.md`).

## 4. Calendrier et ordre proposé (`[DEC]` fondateur)

### 4.1 Ordre B : un M2 plus court

**Ce qui reste en M2 dans l'ordre B**, c'est ce dont Audrey a besoin chaque jour pour ses 300 poissons :
- ses bacs et la reprise en cours de cycle ;
- le mode « À satiété » toutes les 4 h de 7 h à 19 h, avec « Nourri » depuis la notification ;
- les morts et les pesées ;
- sa sauvegarde, en fichier et automatique ;
- le modèle multi-fermes et son isolation.

**Ce qui glisse, dans l'ordre où je le propose :**

| # | Fonction | De → vers | Gain sur M2 | Pourquoi l'usage d'Audrey ne casse pas |
|---|---|---|---|---|
| 1 | Vue consolidée (US-101) | M2 → M3, M4, M5, colonne par colonne | 1 sem. | En M2, la vue n'aurait que deux colonnes sur huit : biomasse et valeur sur pied. Ventes et créances n'existent qu'en M3, trésorerie et stock en M4, risques en M5. Chaque colonne arrive avec ses données, au même coût total |
| 2 | Verrouillage de l'app (P10) | M2 → M3 | 0,5 sem. | Les montants sensibles (ventes, caisses, créances) arrivent en M3. En M2, seule la valeur sur pied est un montant |
| 3 | Création d'une autre ferme, sélecteur, bascule (partie écran d'US-100) | M2 → M3 | 0,5 sem. | Le modèle, l'isolation et la sauvegarde multi-fermes restent en M1 et M2 ; seul l'écran attend. **À confirmer :** le recueil (`recueil-audrey.md`) ne demande pas combien de fermes Audrey tient. Si elle en tient deux, ce point reste en M2 |
| 4 | Raccourcis (I2) | M2 → M3 | 0,25 sem. | La notification (I1) porte déjà l'action « Nourri » |

Avec les quatre glissements, M2 passe de **7,25 à 5 semaines probables**. Avec le seul n° 1, il passe à 6,25.

Si M2 doit être encore plus court, il reste un candidat : l'écran du mode calculé, environ 0,5 semaine. La ration calculée reste due en M2, comme référence du mode « À satiété ». Je ne le recommande pas : le mode calculé est le seul que le PRD décrit pour les autres éleveuses.

**Une dépendance qui change l'ordre de M3, dans A comme dans B.** Le dossier comptable (US-43, CA-43.2) contient « le stock d'aliment au début et à la fin de la période ». Le stock n'existe qu'en M4. Il dépend aussi de P1 (dettes fournisseurs) et de P3 (pièces). Dans l'ordre A, le dossier sort donc en M3 sans sa section stock, et il est **à reprendre en M4** (§2, M3 et M4).

**Je propose donc un jalon M4b, « Comptabilité et import »,** placé juste après le MVP d'Audrey :
- import CSV (US-110) ;
- PDF de Pisca (CA-111.1) ;
- relevés MoMo et Orange Money (CA-111.2) ;
- pièces justificatives (P3) ;
- dossier comptable (US-43), d'un seul tenant puisque le stock existe.

Le **spike PDF reste en ouverture de M3** dans l'ordre B aussi (R-2) : la bibliothèque qui écrit les reçus de M3 doit aussi savoir écrire la pièce jointe de CA-111.1. On ne la choisit qu'une fois.

Ce jalon regroupe tout ce qui lit ou produit des fichiers comptables. Sans lui, M3 dure à lui seul 9 semaines probables. Le fondateur peut aussi garder ces fonctions en M3 et M4 (ordre A) : seul US-43 a vraiment besoin d'attendre le stock.

**Estimation de M4b : 3,25 / 4,75 / 7,5 semaines.** Les postes viennent de M3 et M4 ci-dessus, avec les mêmes chiffres. Sa porte :
- un aller-retour export-import sans perte (CSV et PDF de Pisca) ;
- un import annulé d'un bloc, avec l'aperçu des trois cas de l'ADR-015 §2 ;
- une pièce justificative jointe retrouvée dans le fichier de sauvegarde et dans le dossier ;
- un dossier comptable d'un mois réel d'Audrey, avec le stock d'aliment, remis à un comptable ;
- un relevé MoMo réel reconnu, si Audrey en a fourni un. Sinon, le modèle reste en HYPOTHÈSE et non proposé (ADR-015 §2), et le journal le dit.

**Contenu de M3, M4 et M5 dans l'ordre B :**
- **M3** = base de M3, spike PDF, P1, P10, US-100 partie écran, I2, et US-101 avec biomasse, valeur sur pied, ventes et créances : **5,5 / 7 / 10 semaines**. Sa porte reprend celles de M2 marquées « dans l'ordre A » ;
- **M4** = base de M4, P2 paie, P5, P6, et US-101 avec trésorerie et stock : **4,25 / 5,25 / 7,25** ;
- **M5** reçoit la dernière colonne d'US-101 (risques) et le tri des cartes sur toutes les fermes : **7 / 9,25 / 13**.

### 4.2 Dates

**Départ :** M1 commence le **jeudi 2026-12-24**, au plus tôt.

**Jours fériés de fin d'année :**
- vendredi 2026-12-25 ;
- vendredi 2027-01-01.

Avec les jours qui les entourent, je compte **une demi-semaine perdue**, ajoutée à M1. Le calendrier fait donc 45,75 semaines probables, avant les attentes du §4.4.

Les dates sont calculées sur le cumul des semaines depuis le 2026-12-24, puis arrondies au jour. Elles supposent que chaque jalon commence le lendemain de la fin du précédent, **sans les attentes du §4.4**. Les colonnes « basse » et « haute » enchaînent des jalons tous bas ou tous hauts.

**Ordre A (décidé)**

| Jalon | Probable (sem.) | Début | Fin probable | Fin basse | Fin haute |
|---|---|---|---|---|---|
| M1 | 3,25 + 0,5 de fêtes | 2026-12-24 | 2027-01-18 | 2027-01-13 | 2027-01-27 |
| M2 | 7,25 | 2027-01-19 | **2027-03-10** | 2027-02-22 | 2027-04-09 |
| M3 | 9 | 2027-03-11 | 2027-05-12 | 2027-04-12 | 2027-07-09 |
| M4 | 6 | 2027-05-13 | 2027-06-23 | 2027-05-16 | 2027-09-08 |
| M5 | 9 | 2027-06-24 | 2027-08-25 | 2027-07-02 | 2027-12-04 |
| M6 | 6,25 | 2027-08-26 | 2027-10-08 | 2027-08-06 | 2028-02-06 |
| M7 | 4,5 | 2027-10-09 | **2027-11-08** | 2027-09-01 | 2028-03-19 |
| **Total** | **45,25** | | | 35,5 sem. | 64 sem. |

**Ordre B (proposé)**

| Jalon | Probable (sem.) | Début | Fin probable | Fin basse | Fin haute |
|---|---|---|---|---|---|
| M1 | 3,25 + 0,5 de fêtes | 2026-12-24 | 2027-01-18 | 2027-01-13 | 2027-01-27 |
| M2 | 5 | 2027-01-19 | **2027-02-22** | 2027-02-12 | 2027-03-17 |
| M3 | 7 | 2027-02-23 | 2027-04-12 | 2027-03-22 | 2027-05-26 |
| M4 | 5,25 | 2027-04-13 | **2027-05-19** | 2027-04-21 | 2027-07-16 |
| M4b | 4,75 | 2027-05-20 | 2027-06-21 | 2027-05-14 | 2027-09-06 |
| M5 | 9,25 | 2027-06-22 | 2027-08-25 | 2027-07-02 | 2027-12-06 |
| M6 | 6,25 | 2027-08-26 | 2027-10-08 | 2027-08-06 | 2028-02-07 |
| M7 | 4,5 | 2027-10-09 | **2027-11-08** | 2027-09-01 | 2028-03-20 |
| **Total** | **45,25** | | | 35,5 sem. | 64,25 sem. |

**Ce que B change :**
- le travail total est le même ;
- Audrey reçoit l'app **environ 2 semaines plus tôt** (2027-02-22 au lieu du 2027-03-10) ;
- le MVP d'Audrey arrive 5 semaines plus tôt (2027-05-19 au lieu du 2027-06-23), parce qu'il ne porte plus l'import ni le dossier comptable.

Le total haut de B dépasse celui de A d'un quart de semaine : US-101, découpée en trois, a trois marges au lieu d'une.

**Jours fériés du Cameroun pendant les jalons.** Ils comptent pour les portes faites avec Audrey (reprise chronométrée, partage WhatsApp, semaine de données réelles). La liste est **à confirmer par le fondateur**, et les fêtes musulmanes dépendent de l'observation de la lune :
- 11 février (Fête de la jeunesse) : pendant M2 ;
- vers le 10 mars (Aïd el-Fitr) et 26 mars (Vendredi saint) : fin de M2 dans A, M3 dans B ;
- 1er mai, 6 mai (Ascension), vers le 17 mai (Aïd el-Kébir), 20 mai (Fête nationale) : M3 et M4 dans A, fin de M4 et début de M4b dans B ;
- 15 août : M5.

### 4.3 Comparaison avec les calendriers précédents

| | Brief | Estimation précédente de Dev | Cette réestimation |
|---|---|---|---|
| Périmètre | PRD avant le 2026-12-10 | PRD et demandes du 2026-12-10 | Tout, y compris le 2026-12-15 |
| M1 à M7 | 12,5 sem. | environ 26 sem. | 35,5 à 64 sem., environ 45, plus 0,5 de fêtes et les attentes du §4.4 |
| Audrey utilise l'app (fin de M2, fêtes comprises) | environ 3,5 sem. | environ 7 sem. | ordre A : 8,75 à 15,25 sem., environ 11 ; ordre B : 7,25 à 12 sem., environ 8,75 |

Les ajouts du 2026-12-15 pèsent environ **19,5 semaines probables**, moins le quart de semaine du spike déjà fait :

| Jalon | Ajouts (sem. probables) |
|---|---|
| M1 | 0,5 |
| M2 | 3,25 |
| M3 | 5 |
| M4 | 3 |
| M5 | 6 |
| M6 | 1,25 |
| M7 | 0,5 |

Si le total paraît trop long, il ne faut pas retirer de fonctions validées. Les leviers sont, dans l'ordre :
1. les **Should de M5** (3,75 semaines probables), qui glissent en M7 ou après le lancement. L'inventaire du matériel, dont dépend le module Risques, n'en fait pas partie : il est Must (§2, M5) ;
2. **M6** (Should en entier), qui peut suivre le lancement ;
3. une seconde personne en M6, pour le serveur.

La décision revient au fondateur.

### 4.4 Attentes qui s'ajoutent aux dates

Le §4.2 enchaîne les jalons sans délai. Plusieurs portes imposent pourtant un temps d'usage par Audrey ou par un tiers, que le code ne raccourcit pas. S'y ajoute la revue.

| Attente | Jalon | Durée (sem.) |
|---|---|---|
| Rendez-vous de porte avec Audrey : reprise chronométrée ; restauration sur un autre téléphone | M2 | 0,5 |
| Partage WhatsApp de bout en bout avec Audrey | M3 | 0,25 |
| Deux semaines de consommation réelle d'aliment (CA-61.4) | M4 | 2 |
| Retour du comptable sur le dossier d'un mois réel | M4 (A) ou M4b (B) | 1 |
| Une semaine de données réelles sans faux positif (CA-70.5) | M5 | 1 |
| Revue de la dernière PR de chaque jalon, environ une demi-semaine par jalon | tous | 3,5 (A) ou 4 (B) |
| Congés de Dev | — | non chiffrés |

Ces attentes totalisent **8,25 semaines dans l'ordre A et 8,75 dans l'ordre B**.

**Si rien n'est mené en parallèle**, elles s'ajoutent entièrement : M7 finirait vers **début janvier 2028** au lieu du 2027-11-08.

**En parallèle**, le jalon suivant démarre pendant qu'une porte attend ses données, et le jalon précédent reste ouvert jusqu'à ce que sa porte passe (§3). Il resterait alors environ 2 à 3 semaines, surtout de la revue, et M7 finirait **vers fin novembre ou début décembre 2027**.

Je recommande le parallèle. Le fondateur doit savoir qu'il laisse deux jalons ouverts en même temps pendant ces attentes.

## 5. Risques et points non vérifiés

| # | Risque | Effet | Ce qui le réduit |
|---|---|---|---|
| R-1 | **La vitesse n'est pas mesurée.** Le spike a compilé le socle, rien de plus | Toutes les dates bougent ; la probable est plutôt une borne basse (encadré de tête) | Porte de M1 : vitesse consignée, §4 recalculé (§6) |
| R-2 | **Spike PDF de M3** : aucune piste mesurée (API de texte de `PdfRenderer` ou d'`androidx.pdf`, PdfBox-Android, lecteur minimal). Il faut aussi écrire une pièce jointe PDF (CA-111.1) | Reçus PDF, réimport, dossier comptable, relevés MoMo. Une bibliothèque lourde menace le budget de 15 Mo par ABI (Q6) | Spike en ouverture de M3, avant tout écran, dans les deux ordres |
| R-3 | **Relevés MoMo et Orange Money réels** : aucun exemplaire en main | CA-111.2 reste en HYPOTHÈSE et n'est pas proposé à l'utilisatrice (ADR-015 §2) | Demander des relevés anonymisés à Audrey dès M2 (`recueil-audrey.md`) |
| R-4 | **Sauvegarde automatique sur appareil** : restauration réelle sur un autre téléphone, APK installé hors du Play Store, `onFullBackup` et `onQuotaExceeded`, base ouverte en WAL, taille au bout d'un an face au quota de 25 Mo. Robolectric n'exerce rien de tout cela | US-44 ne passe pas la porte de M2 ; M2 s'allonge (haute à 1,5 sem. pour ce poste) | Essai sur deux appareils dès le début de M2, pas à la porte |
| R-5 | **Clé de signature de l'APK d'Audrey.** La restauration exige la même clé d'un APK à l'autre. L'identifiant `tech.foyang.pisca` est encore à confirmer, et l'environnement `release` n'existe pas (`ci.md` §4). Le contrôle qui refuse une signature de débogage sur une étiquette de version vaut aussi pour le paquet Windows | Un changement de clé ou d'identifiant après M2 fait perdre la sauvegarde automatique d'Audrey | Identifiant confirmé, clé Android et signature Windows réglées **avant** le premier APK remis à Audrey |
| R-6 | **Carte A11 en M2, moteur de règles en M5** | Un premier fil de cartes est écrit en M2, puis repris | Écrire en M2 l'interface de carte du conseiller ; le moteur s'y branche en M5 |
| R-7 | **Plan SYSCOHADA** (`accounting.chartMapping`) en HYPOTHÈSE jusqu'à la relecture d'un comptable (R10) | Le dossier comptable sort sans correspondance validée | Trouver le comptable avant le jalon qui livre US-43 |
| R-8 | **Disponibilité d'Audrey** pour les rendez-vous de porte : reprise chronométrée (M2), partage WhatsApp (M3) | Une porte reste ouverte sans que le code soit en cause | Fixer ces rendez-vous au début de chaque jalon, hors jours fériés (§4.2) |
| R-9 | **Délai de revue** entre la fin d'un jalon et sa fusion | Chiffré au §4.4, absent des dates du §4.2 | Revue au fil du jalon, par PR courtes |
| R-10 | **Garde `farmId` lexicale** : `WHERE farmId = :farmId OR …` la trompe (ADR-015 §1) | Une fuite entre fermes passerait la garde Konsist | Test de comportement exigé à chaque porte (§1, point 3) |
| R-11 | **Hébergement du serveur** non choisi ; prix de PowerSync à revérifier (ADR-009) | M6 haute à 9 sem. | Décision d'hébergement au plus tard à la fin de M5 |
| R-12 | **Cible web** : compilée à chaque CI, mais tests désactivés et sans base de données jusqu'en M6 (`spike-m1-rapport.md`) | Les écarts de comportement web apparaissent tous en M6 | Lancer l'app web une fois par jalon, sans attendre M6 |
| R-13 | **Questions de licence** de l'ADR-015 §1 (essai par ferme, nombre de fermes hors ligne) | M7 ne peut pas fixer ses paliers | Trancher avant M7 |
| R-14 | **Temps d'usage imposés par les portes** : deux semaines de consommation réelle (M4), une semaine de données réelles (M5), retour d'un comptable. Ces durées courent au rythme de la ferme, pas du code | Jusqu'à 8,25 à 8,75 semaines de plus si rien n'est mené en parallèle (§4.4) | Commencer la collecte dès que la fonction est entre les mains d'Audrey, et démarrer le jalon suivant pendant l'attente |
| R-15 | **Une seule personne développe, sans relais.** Une maladie, un empêchement ou une indisponibilité prolongée arrête tout le projet. Aucune autre personne ne connaît le code | Le calendrier glisse de toute la durée de l'arrêt ; Audrey reste sans correctif si un défaut bloque son usage | Code et décisions entièrement documentés (journaux, ADR) pour qu'un relais puisse reprendre ; garder une version stable installable chez Audrey et le fichier de sauvegarde comme filet ; décider tôt d'une seconde personne si M1 dérape (§4.3, levier 3) |

**Non vérifié dans cette réestimation :**
- **Chaque chiffre est une estimation, pas une mesure.** Les postes ajoutés ont été chiffrés par comparaison avec la base, sans découpage en tâches.
- Le nombre de fermes d'Audrey n'est pas connu (glissement n° 3 du §4.1). La question est à lui poser avant le début de M2.
- La liste des jours fériés du Cameroun n'a pas été vérifiée auprès d'une source officielle, et les dates des fêtes musulmanes sont approximatives.
- Les attentes du §4.4 sont des ordres de grandeur. Les congés de Dev ne sont pas comptés.

## 6. Recalibrage à la fin de M1

La porte de M1 consigne la vitesse réelle : semaines passées, rapportées à l'estimation probable de M1 (3,25 semaines).

- **Écart de moins de 20 %** : le calendrier du §4.2 tient.
- **Écart de plus de 20 %** : toutes les durées restantes sont multipliées par ce rapport. Le §4.2 est réécrit et soumis au fondateur avant le début de M2.

C'est aussi à ce moment que le fondateur confirme l'ordre (A ou B) et les glissements du §4.1.
