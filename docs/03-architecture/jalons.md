# Jalons M1 à M7

Le périmètre vient du PRD §2 (colonnes Must et Should), et les cibles de `qualite.md`.

**Chaque jalon est livrable, démontrable et indépendant.** Il se clôt par la porte commune (§1) et par son journal, qui contient toujours une section « Non vérifié à ce stade ».

Dates : M1 démarre le 2026-12-24 au plus tôt (`00-plan-phases-1-3.md`). Les durées ci-dessous sont des **estimations** à 15-25 h par semaine. Elles seront revues à la fin de M1, sur la vitesse réelle.

## 1. Porte commune à tous les jalons

1. **CI verte** sur `main`, avec `verifyRoborazziDebug`. Toutes les gardes de `tests.md` §2.4 passent, et chacune a été **éprouvée** une fois.
2. **Test de chaîne sans doublure** allongé des fonctions du jalon (`tests.md` §2.1).
3. **Articles d'aide** de chaque écran, fonction et réglage livrés au jalon. La garde CA-05.3 est verte. La **recherche unique** trouve chaque fonction et chaque réglage du jalon.
4. **Mode avion** : parcours complet sur un appareil réel (ENF-1.1).
5. **Cibles bloquantes** de `qualite.md` mesurées et consignées.
6. **Scénarios de retour** (PRD §5) des écritures du jalon : testés.
7. **Recherche des modules morts** : chaque module déclaré dans `settings.gradle.kts` est importé quelque part.
8. **Journal du jalon**, avec « Non vérifié à ce stade » rempli.

## 2. Les jalons

### M1 — Socle, design system et premier lancement (environ 3 semaines)
- **Jour 1 :** le **spike de compilation** (`spike-m1.md`). On n'écrit pas de code de production avant qu'il passe.
- **Socle :**
  - modules de `modules.md` ;
  - plugins de convention ;
  - catalogue contrôlé contre l'ADR-001 ;
  - gardes R1, R2, R3, R4, R6, R7 et R9, éprouvées.
- **Design system :**
  - tokens générés depuis `tokens.json` ;
  - 5 palettes, dont la dynamique ;
  - 4 accords typographiques réduits aux caractères utiles ; poids mesuré, **retrait de l'accord Net au-delà de 1 Mo** (décision du 2026-12-10) ;
  - taille du texte ;
  - mouvement (`PiscaMotion`) ;
  - composants de `composants.md` avec previews et tests d'image.
- **Écran d'ouverture** livré en M1 : les deux étages de l'ADR-004, avec le concept tranché par le fondateur.
- **Accueil (E1)** : pays, espèce, bacs et volume, boîte de mesure (US-01 à US-03). Packs embarqués et validés.
- **Paramètres :** rubrique **Apparence** (couleurs, police, taille, aperçu en direct).
- **Recherche unique et aide contextuelle sur les écrans de M1.** Index en mémoire (ADR-013) ; l'index FTS arrive avec les premières données, en M2.
- **Base Room avec outbox** (ADR-006, ADR-009 §1) ; journal de plantage local.
- **Porte de M1 :**
  - accueil en moins de 2 minutes, sans réseau ;
  - démarrage mesuré (non bloquant) ;
  - taille de l'APK mesurée (alerte) ;
  - contrastes à 0 échec.

### M2 — Le vrai élevage d'Audrey (environ 4 semaines)
- **Objectif inchangé : Audrey utilise l'app sur son vrai élevage.**
- **Fonctions :**
  - bacs, lots, **reprise en cours de cycle**, jumeau avec fourchettes (ADR-006 §5) ;
  - alimentation : plan de repas, « Nourri » en un geste, appétit, rappels, **action Nourri depuis la notification** (I1), raccourcis (I2) ;
  - morts, pesées, comptages ;
  - sauvegarde, restauration (chiffrée en option, ADR-014) et export CSV.
- **Préalable :** le **raccord de la ration (ADR-012)** est tranché et ses golden tests modifiés **avant** le début de M2.
- **Licence pilote d'Audrey :** un code permanent (ADR-011). L'outil d'émission minimal est prêt en M2, même si les paliers payants viennent en M7.
- **Porte de M2 :**
  - reprise chronométrée avec Audrey (≤ 5 min, CA-10.5) ;
  - Q1, Q2, Q3, Q6, Q13 et Q15 bloquants ;
  - **restauration testée en CI** ;
  - O1 commence à se mesurer (≥ 85 % des jours avec un « Nourri » sur 4 semaines).

### M3 — Ventes, reçus, caisses (environ 4 semaines)
- **Ventes :** vente rapide en 4 champs, prix conseillé et plancher, **reçu numéroté** (ADR-010), avoir, partage WhatsApp, crédit et relances, réservations.
- **Caisses et dépenses** ; SMS MoMo (I6).
- **Should :** affiche « poissons disponibles » (I4), QR du reçu (I5), palette de commandes et mode marché (I11, I13).
- **Index FTS** des clients, reçus et ventes.
- **Porte de M3 :**
  - vente en ≤ 30 s (CA-50.5) ;
  - Q4 et Q7 bloquants ;
  - formules interdites absentes de tous les textes (test) ;
  - essai d'un partage WhatsApp de bout en bout avec Audrey.

### M4 — Aliment et pilotage (environ 3 semaines)
- **Fonctions :** stock par produit, jours d'autonomie, plan d'achat lié à la trésorerie, compte du lot, coût d'un poisson, trésorerie sur 12 mois, simulateur, « et si » sur le jumeau (I8).
- **Should :** photo d'étiquette (I7).
- **Porte de M4 :** prévision d'aliment comparée à la consommation réelle sur 2 semaines, avec un écart ≤ ± 15 % (CA-61.4, O3).

### M5 — Conseiller, eau, santé (environ 3 semaines)
- **Fonctions :**
  - moteur de règles et fil des 3 cartes ;
  - bilan du dimanche ;
  - eau (relevé en 10 s, seuils, renouvellement) ;
  - santé : guide, dose de sel, journal ;
  - widget (I3) ;
  - bilan partageable (I9) ;
  - ration qui apprend (I10).
- **Should :** score de la ferme. S'il manque de temps, il passe en M7 sans retarder la clôture de M5.
- **Porte de M5 :**
  - aucun faux positif sur une semaine de données réelles d'Audrey (CA-70.5) ;
  - liste noire de molécules testée contre tous les textes ;
  - **fin du MVP d'Audrey.**

### M6 — Multi-appareils et web (Should, environ 5 semaines)
- **Fonctions :**
  - serveur Ktor ;
  - **synchronisation** (ADR-009) ;
  - séries de reçus attribuées par le serveur (ADR-010 §4) ;
  - rôles vérifiés côté serveur ;
  - mode nourrisseur sans aucun montant ;
  - comptage anti-vol ;
  - cible **web** (Wasm, `sqlite-web`) ;
  - vérification en ligne du QR des reçus.
- **Porte de M6 :**
  - synchronisation sans perte ni doublon (test d'idempotence) ;
  - isolation entre fermes prouvée ;
  - temps de premier affichage web mesuré.

### M7 — Commercial (Should, environ 4 semaines)
- **Fonctions :**
  - paliers, **essai de 30 jours par code**, codes payés en mobile money (ADR-011), paywall ;
  - anglais ;
  - packs d'autres pays (Should) ;
  - Sentry UE avec consentement ;
  - page de confidentialité.
- **Onboarding de découverte, en dernier**, une fois toutes les fonctions établies (demande du 2026-12-10).
- **Porte de M7 :**
  - Q8 (≥ 99,5 % de sessions sans plantage) suivi dans Sentry ;
  - expérience de validation commerciale (O6).

## 3. Ce qui fait glisser un jalon

- **Un Must manquant :** le jalon n'est pas clos.
- **Un Should :** il glisse d'un jalon, par décision écrite dans le journal.
- **Une porte non tenue :** le jalon reste ouvert. On ne baisse pas une cible sans l'accord du fondateur (`qualite.md`).
