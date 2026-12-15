# Jalons M1 à M7

Le périmètre vient du PRD §2 (colonnes Must et Should), et les cibles de `qualite.md`.

**Chaque jalon est livrable, démontrable et indépendant.** Il se clôt par la porte commune (§1) et par son journal, qui contient toujours une section « Non vérifié à ce stade ».

> **Avertissement du 2026-12-15 :** les durées ci-dessous ne comptent pas les ajouts du 2026-12-15 (plusieurs fermes, import, dossier comptable, sauvegarde automatique, Risques ; `completude.md`). Le calendrier est réestimé avant le début de M2 ([DEC] fondateur).

Dates : M1 démarre le 2026-12-24 au plus tôt (`00-plan-phases-1-3.md`). **Les durées sont celles de `PROJECT_BRIEF.md`**, le calendrier de référence : 12,5 semaines pour M1 à M7. Audrey utilise l'app en production à la fin de M2, environ 3,5 semaines après le début de M1, et dispose du MVP complet à la fin de M4.

**Risque de calendrier, décision du fondateur (`[DEC]`).** Pour ce périmètre (PRD §2 et demandes du 2026-12-10 : aide complète, recherche, mouvement, Apparence, mode « À satiété »), Dev estime **environ 26 semaines** à 15-25 h par semaine, soit environ le double. Le détail est au §4. Ce lot ne tranche pas : il garde le calendrier du brief et signale l'écart. La vitesse réelle de M1 dira lequel des deux tient, et le fondateur choisira alors entre réduire le périmètre (ce qui est Should glisse d'abord) et décaler les dates.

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

### M1 — Socle, design system et premier lancement (1,5 semaine)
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

### M2 — Le vrai élevage d'Audrey (2 semaines)
- **Objectif inchangé : Audrey utilise l'app sur son vrai élevage.**
- **Fonctions :**
  - bacs, lots, **reprise en cours de cycle**, jumeau avec fourchettes (ADR-006 §5) ;
  - alimentation : plan de repas, « Nourri » en un geste, appétit, rappels, **action Nourri depuis la notification** (I1), raccourcis (I2) ;
  - **mode « À satiété » (US-20b)**, le défaut d'Audrey :
    - horaires préréglés « toutes les 4 h de 7 h à 19 h » (`meals.satietySchedulePresets`) ;
    - quantité réellement donnée, préremplie avec celle de la veille ;
    - ration calculée affichée comme référence ;
    - carte A11 au-delà de +25 % trois jours de suite ;
  - morts, pesées, comptages ;
  - sauvegarde, restauration (chiffrée en option, ADR-014) et export CSV.
- **Préalable levé :** le raccord de la ration (ADR-012) est accepté (option 1), et ses golden tests sont modifiés (G1.5 à G1.12, lot 3b).
- **Licence pilote d'Audrey :** un code permanent (ADR-011). L'outil d'émission minimal est prêt en M2, même si les paliers payants viennent en M7.
- **Porte de M2 :**
  - reprise chronométrée avec Audrey (≤ 5 min, CA-10.5) ;
  - Q1, Q2, Q3, Q6, Q13 et Q15 bloquants ;
  - **restauration testée en CI** ;
  - O1 commence à se mesurer (≥ 85 % des jours avec un « Nourri » sur 4 semaines).

### M3 — Ventes, reçus, caisses (2 semaines)
- **Ventes :** vente rapide en 4 champs, prix conseillé et plancher, **reçu numéroté** (ADR-010), avoir, partage WhatsApp, crédit et relances, réservations.
- **Caisses et dépenses** ; SMS MoMo (I6).
- **Should :** affiche « poissons disponibles » (I4), QR du reçu (I5), palette de commandes et mode marché (I11, I13).
- **Index FTS** des clients, reçus et ventes.
- **Porte de M3 :**
  - vente en ≤ 30 s (CA-50.5) ;
  - Q4 et Q7 bloquants ;
  - formules interdites absentes de tous les textes (test) ;
  - essai d'un partage WhatsApp de bout en bout avec Audrey.

### M4 — Aliment et pilotage (1,5 semaine) : MVP d'Audrey complet
- **Fonctions :** stock par produit, jours d'autonomie, plan d'achat lié à la trésorerie, compte du lot, coût d'un poisson, trésorerie sur 12 mois, simulateur, « et si » sur le jumeau (I8).
- **Should :** photo d'étiquette (I7).
- **Porte de M4 :**
  - prévision d'aliment comparée à la consommation réelle sur 2 semaines, avec un écart ≤ ± 15 % (CA-61.4, O3). En mode « À satiété », la consommation réelle est la somme des quantités données ;
  - **fin du MVP d'Audrey** (`PROJECT_BRIEF.md`) : elle n'a plus besoin du cahier.

### M5 — Conseiller, eau, santé (1,5 semaine)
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
  - liste noire de molécules testée contre tous les textes.

### M6 — Multi-appareils et web (Should, 2,5 semaines)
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

### M7 — Pré-lancement (Should, 1,5 semaine)
- **Fonctions :**
  - paliers, **essai de 30 jours par code**, codes payés en mobile money (ADR-011), paywall ;
  - anglais ;
  - packs tilapia, Côte d'Ivoire et Nigeria (Should) ;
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

## 3. Ce qui fait glisser un jalon

- **Un Must manquant :** le jalon n'est pas clos.
- **Un Should :** il glisse d'un jalon, par décision écrite dans le journal.
- **Une porte non tenue :** le jalon reste ouvert. On ne baisse pas une cible sans l'accord du fondateur (`qualite.md`).

## 4. Estimation de Dev, pour l'arbitrage du fondateur

| Jalon | Brief | Estimation de Dev | Ce qui pèse |
|---|---|---|---|
| M1 | 1,5 sem. | environ 3 sem. | Design system complet (5 palettes, 4 accords, mouvement), écran d'ouverture A, recherche et aide, gardes R2, R4 et R9 |
| M2 | 2 sem. | environ 4 sem. | Reprise en cours de cycle, jumeau à fourchettes, deux modes d'alimentation, notifications avec action, sauvegarde chiffrée |
| M3 | 2 sem. | environ 4 sem. | Reçus PDF et image sur deux plateformes, crédit, séries de numérotation, FTS |
| M4 | 1,5 sem. | environ 3 sem. | Prévision, trésorerie sur 12 mois, simulateur |
| M5 | 1,5 sem. | environ 3 sem. | 41 règles, chacune testée (déclencheur et message), widget |
| M6 | 2,5 sem. | environ 5 sem. | Serveur, synchronisation, rôles, cible web |
| M7 | 1,5 sem. | environ 4 sem. | Paywall et codes, anglais, packs, publications, audit |
| **Total** | **12,5 sem.** | **environ 26 sem.** | |

Cette estimation n'est **pas mesurée** : elle sera remplacée par la vitesse réelle à la fin de M1.
