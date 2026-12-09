# Brief projet Pisca : reformulation de la demande, champs du lancement, plan de réalisation

Ce fichier sert à deux choses :
- **à la validation**, le Cockpit copie `_studio/prompts/03-lancement-projet.md` dans `apps/<NomProjet>/PROJECT_BRIEF.md`, remplit les `{{…}}` avec la partie 2 et ajoute la partie 3 en annexe obligatoire ;
- **la partie 1** est la reformulation demandée par le fondateur.

---

## 1. La demande du fondateur, reformulée

> **Contexte.** Audrey Aqua Fish est une jeune entreprise camerounaise d'élevage de silures (*Clarias gariepinus*) en bacs hors-sol. Son premier cycle compte 300 poissons et les premières ventes sont faites. Elle vit déjà cinq problèmes : la qualité de l'eau, le suivi de l'argent, le coût et les ruptures d'aliment, la mortalité, les ventes et les clients.
>
> **Objectif.** Concevoir et construire une application de gestion complète d'un élevage piscicole, de qualité premium et prête pour la production. Elle doit être à la fois :
> 1. **un cahier de comptes intelligent** : ventes, dépenses, reçus, créances, caisses espèces et mobile money, coût de revient, marge par lot, trésorerie ;
> 2. **un technicien d'élevage** : rations calculées (poids, température, appétit), repas du jour, prévision et plan d'achat d'aliment, qualité de l'eau, santé, pesées, tri ;
> 3. **un comptable qui dit quoi faire et quand** : alertes chiffrées en argent, prix plancher, relances, provisions, planification des empoissonnements, bilans.
>
> **Contraintes.**
> - Utile dès un seul bac et 300 poissons, sans saisie lourde : un geste par action.
> - Hors ligne d'abord.
> - Conçue d'emblée pour être vendue à d'autres éleveurs : pays, devise, langue, espèce et fiscalité en paramètres demandés à l'accueil.
> - Kotlin Multiplatform et Compose Multiplatform, cibles Android, Desktop et Web, iOS plus tard.
> - Dernières versions stables vérifiées en ligne.
> - Design innovant et brillant sur une base Material 3 Expressive.
>
> **Méthode.**
> - Analyse rigoureuse et sourcée du métier, du marché et des finances avant le code.
> - Chaque calcul est adossé à une source et vérifié par des tests issus de cas chiffrés.
> - Développement par jalons vérifiés en exécution, avec une revue qualité ≥ 8/10 à chaque jalon.
> - Les décisions sont tracées dans des ADR.
> - Audrey teste chaque jalon sur son vrai élevage.

## 2. Champs du prompt 03

| Champ | Valeur |
|---|---|
| `{{NOM_PROJET}}` | **Pisca** (nom de travail ; à confirmer à la validation ; alternatives : Nasse, Clario) |
| `{{DATE_VALIDATION}}` | date de la décision du fondateur |
| `{{ONELINER}}` | Pour les pisciculteurs africains (silure, tilapia), une app hors ligne qui remplace le cahier : rations, plan d'achat d'aliment, ventes avec reçus WhatsApp, crédits clients, coût de revient et trésorerie, avec un conseiller qui chiffre chaque décision. D'abord construite avec Audrey Aqua Fish (Cameroun). |
| Type | `mobile` (App), avec un serveur Ktor de synchronisation à partir de M6. Le « Volet SaaS » du prompt 03 **ne s'applique pas** (pas de Stripe, pas de multi-organisation B2B au sens SaaS). Les exigences du serveur sont dans l'annexe §3.6 |
| `{{CIBLES}}` | Android (prioritaire), Desktop JVM (Windows), Web Wasm (à partir de M6, Bêta assumée). iOS hors périmètre |
| `{{DECISION_ET_RESERVES}}` | Réserves connues : note commerciale de 67/100, sous le seuil, à cause de la faible disposition à payer. La version commerciale (M6-M7) dépend de l'expérience de validation (dossier §13) |
| `{{MONETISATION}}` | Découverte gratuit (2 bacs) ; Ferme à 2 500 F/mois ou 25 000 F/an ; licence Programme à 12 000 F par ferme et par an. Paiement V1 par code d'activation acheté en mobile money. Relais : multi-élevage et B2B2C |

## 3. Annexe obligatoire au PROJECT_BRIEF : exigences propres à Pisca

### 3.1 Sources de vérité métier
- Lire **en entier** avant la phase 1 :
  - `docs/00-origine/05-conception-produit.md` (carte fonctionnelle, moteurs, parcours) ;
  - `research/A` (tables de ration, courbes, seuils d'eau et de santé, doses) ;
  - `research/C` (comptes types, 30 règles du conseiller, fiscalité, paiements).
- Toute valeur métier (ration, seuil, dose, taux, barème) vit dans des **packs de données versionnés** (`SpeciesPack`, `CountryPack`, `RulePack` en JSON), avec la source de chaque valeur. Aucune constante métier dans le code.
- Les valeurs marquées HYPOTHÈSE dans la recherche sont modifiables dans les paramètres avancés et signalées comme telles.

### 3.2 Moteurs de calcul et tests de référence
- **Moteurs dans `core:domain`, en Kotlin pur et sans dépendance de plateforme** : `StockEstimator`, `GrowthModel`, `RationEngine`, `FeedForecaster`, `FcrCalculator`, `CostEngine`, `CashflowForecaster`, `Simulator`, `AdvisorEngine`, `TaxEngine`.
- **Couverture de tests de 100 % sur les moteurs.** Golden tests issus des sources, au minimum :
  - la table FAO de ration (A §0.3), avec interpolation aux points d'appui ;
  - l'exemple Oladele : 500 juvéniles, 551 kg d'aliment en 24 semaines, IC ≈ 1,11 (A §0.6) ;
  - les comptes types et la sensibilité (C §1.3-1.5) : coût de revient de 2 238 F/kg pour 300 poissons dans le scénario de base ;
  - le bac de 300 poissons visés à 500 g, qui demande au moins 3,4 m³ d'eau à 40 kg/m³ (A §0.8).
- **Argent** : entiers en unité mineure de la devise et code ISO 4217 ; arrondis explicites ; aucun `Double` pour les montants.
- **Estimations avec fourchette** : l'effectif et le poids s'affichent avec un intervalle qui se resserre aux pesées et aux comptages.

### 3.3 Données et synchronisation
- **Room 3** (Android, JVM, Wasm) comme source de vérité locale.
- Événements métier **en ajout seul** :
  - repas, morts, pesées, ventes, paiements, dépenses, mouvements de stock ;
  - toute correction se fait par un événement inverse, et un reçu n'est jamais supprimé.
- Identifiants UUIDv7, suppression logique, journal d'audit.
- **Outbox écrite dans la même transaction que la donnée**, `SyncEngine` derrière une interface (plan B : PowerSync). Serveur Ktor et Postgres hébergé en UE, curseur monotone, idempotence par `opId`, dernière écriture gagnante par champ pour les entités modifiables (D, « Architecture de synchronisation »).
- **Sauvegarde et restauration complètes** dès M2 : fichier unique, export CSV. La restauration est testée en CI.

### 3.4 Expérience
- **Un geste** pour « Nourri », pour un mort et pour l'appétit. **4 champs au plus** pour une vente et 3 pour une dépense.
- Écran **Aujourd'hui** : les tâches à l'heure et 3 cartes du conseiller au plus, classées par enjeu en FCFA × urgence.
- Chaque alerte donne : l'action, la quantité ou le montant, l'échéance et la source (« pourquoi ? »).
- **Mode nourrisseur** (M6) : sans montants, gros boutons, pictogrammes.
- Partage WhatsApp : reçus (PDF et image), relances préremplies, affiche « poissons disponibles ». L'envoi est toujours fait par l'utilisateur.
- **Santé** : seuls les traitements sourcés et sûrs (sel, doses de A §4.2), calculés pour le volume du bac. **Jamais** de vert de malachite, de furazolidone, de chloramphénicol ni d'antibiotique ; renvoi vers un vétérinaire.
- Langues : français (M1), anglais (M7). Tutoiement en français.

### 3.5 Conformité Cameroun (pack pays)
- Reçus numérotés sans trou, avec la mention « TVA non applicable – IGS » ; NIU et RCCM facultatifs, sans validation stricte du format du NIU (C §4).
- Journal des recettes et des dépenses au format du système minimal de trésorerie SYSCOHADA, et provision IGS.
- Les barèmes (IGS, seuils, frais mobile money) **sont à confirmer dans les textes officiels en phase 1**. Ce sont des données du pack, pas du code.
- L'app ne se présente pas comme un dispositif de facturation « homologué DGI ».

### 3.6 Serveur (à partir de M6)
- Ktor et Postgres en conteneurs, hébergés dans l'UE.
- Authentification par téléphone, ou par e-mail et code.
- Ferme = espace isolé ; rôles gérante, nourrisseur et observateur vérifiés côté serveur.
- Tests automatisés d'isolation entre fermes.
- Sauvegardes quotidiennes avec restauration testée.
- Journaux structurés et alertes.
- Génération des PDF pour le web.

### 3.7 Points à mesurer chez Audrey (phase 1)
Les recueillir avant de figer les valeurs par défaut :
- prix et marque de l'aliment, taille des sacs, délai du fournisseur ;
- dimensions des bacs et fréquence de renouvellement de l'eau ;
- température ;
- date d'empoissonnement, nombre de départ, morts et ventes à ce jour ;
- prix obtenus par canal et part des ventes à crédit ;
- MoMo ou OM, et numéro personnel ou dédié ;
- NIU et RCCM.

## 4. Plan de réalisation (15 à 25 h par semaine)

| Jalon | Durée | Contenu | Livré à Audrey ? | Porte de sortie |
|---|---|---|---|---|
| **Phases 0-3** | 2 sem. | Versions vérifiées (ADR-001), spec (PRD et critères d'acceptation), identité et design system à tokens, architecture, packs de données silure et Cameroun, plan de tests | — | Documents relus ; questions `[DEC]` tranchées |
| **M1** Socle | 1,5 sem. | Projet KMP (structure AGP 9 : `shared`, `androidApp`, `desktopApp`, `webApp`), `core:designsystem` (Material 3 Expressive), navigation, accueil (pays, devise, espèce, bacs), Room 3, chargement des packs | Aperçu | Build Android, JVM et Wasm, lancées et vérifiées ; revue qualité ≥ 8/10 |
| **M2** Jumeau et alimentation | 2 sem. | Bacs et lots, **reprise en cours de cycle**, `RationEngine`, `GrowthModel`, `StockEstimator`, Aujourd'hui avec « Nourri », appétit, morts, pesées, notifications de repas, sauvegarde et export | **Oui : première utilisation réelle** | Golden tests au vert ; une semaine d'usage par Audrey |
| **M3** Ventes et argent | 2 sem. | Vente rapide, prix plancher, reçus PDF et WhatsApp, clients et crédits, relances, réservations ; caisses, dépenses, perso ou pro | Oui | Reçus conformes au pack ; rapprochement manuel juste |
| **M4** Aliment et pilotage | 1,5 sem. | Stock par granulé, `FeedForecaster`, plan d'achat relié à la trésorerie ; compte du lot, coût de revient au kg en direct, trésorerie sur 12 mois, simulateur, bilan de cycle | Oui (**MVP d'Audrey complet**) | Prévision d'aliment comparée à la consommation réelle sur 2 semaines |
| **M5** Conseiller et santé | 1,5 sem. | `AdvisorEngine` (30 règles de C et règles de A), fil priorisé, bilan du dimanche ; eau (relevés, seuils) ; guide santé et doses ; tri ; score de la ferme | Oui | Chaque règle testée (déclencheur et message) ; aucun faux positif sur les données d'Audrey |
| **M6** Multi-appareils | 2,5 sem. | Serveur Ktor et Postgres, synchronisation, comptes et rôles, mode nourrisseur, journal d'audit, comptage anti-vol, **cible Web** | Oui (le fondateur sur desktop et web) | Isolation testée ; hors ligne puis reconnexion sans perte ; restauration testée |
| **M7** Pré-lancement | 1,5 sem. | Anglais, packs tilapia, Côte d'Ivoire, Nigeria ; dossier de crédit PDF ; journal SMT ; empoissonnements décalés ; abonnement par code d'activation ; fiche Play Store, MSI Windows ; audit qualité final | Oui | Barre qualité complète ; parcours nouvel utilisateur → abonnement |

**Total** : environ 14,5 semaines. Audrey utilise l'app en production à environ **5,5 semaines** (M2), et dispose du **MVP complet à environ 9 semaines** (M4).

**En attendant M2**, Audrey note dès aujourd'hui sur un cahier, en quatre colonnes : chaque achat d'aliment (sacs, prix), chaque mort, chaque vente (kg ou pièces, prix, client, payé ou crédit) et chaque dépense. La reprise en cours de cycle de M2 importera ces totaux.

### Risques de réalisation et parades
1. **Web en Bêta, `skiko.wasm` de 7,4 Mo, Room web limité à un onglet** → le web arrive en M6 ; on mesure le premier affichage ; on avertit sur les navigateurs anciens.
2. **Alignement des versions (Kotlin 2.5, AGP 9.5, Gradle 9.8.1), detekt 2 en alpha** → ADR-001 ; les outils non alignés sont non bloquants jusqu'à leur stabilisation.
3. **PDF multiplateforme immature** → `expect/actual` derrière une interface `ReceiptRenderer` ; test de rendu par plateforme.
4. **Valeurs métier secondaires** (IGS, frais MoMo) → données de pack, vérifiées en phase 1, modifiables sans nouvelle version.
5. **Dérive du périmètre** (« beaucoup d'autres situations ») → tout ajout passe par la carte fonctionnelle et la colonne V. M1-M5 ne prennent que des fonctions V=1.
