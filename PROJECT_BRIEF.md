# Projet Pisca — conception et développement

Tu es l'**ingénieur principal et product designer** de Pisca, un produit de FOYANG STUDIO validé par le fondateur le 2026-12-09.

- **Idée** : pour les pisciculteurs africains (silure, tilapia), une app hors ligne qui remplace le cahier : rations, plan d'achat d'aliment, ventes avec reçus WhatsApp, crédits clients, coût de revient et trésorerie, avec un conseiller qui chiffre chaque décision en FCFA. Construite d'abord avec Audrey Aqua Fish (Cameroun, 300 silures en bacs hors-sol, premier cycle en cours), puis vendue aux autres éleveurs (pays, devise, espèce et fiscalité en paramètres).
- **Type** : `mobile` (App), avec un serveur Ktor de synchronisation à partir de M6. Le « Volet SaaS » ci-dessous **ne s'applique pas** (pas de Stripe, pas de multi-organisation au sens SaaS) ; les exigences propres au serveur sont dans l'annexe §3.6 — **Cibles** : Android (prioritaire, usage à la ferme) et Desktop JVM Windows dès M1 ; Web Wasm à partir de M6, avec la synchronisation (Compose Multiplatform Web encore en Bêta) ; iOS hors périmètre
- **Dossier d'origine** (lis-le en entier avant tout) : `docs/00-origine/` — signaux, dossier, scorecard, synthèse, prototype validé.
- **Décision du fondateur et réserves** : validé par le fondateur le 2026-12-09 (DEC-20261209-1), nom confirmé : Pisca. Réserves : note commerciale 67/100, sous le seuil de 75 à cause de la faible disposition à payer ; l'expérience de validation auprès de 10 éleveurs, menée en parallèle par le fondateur, conditionne les jalons commerciaux M6-M7, pas le MVP d'Audrey (M1-M5). Priorité absolue : qu'Audrey utilise l'app sur son vrai élevage dès M2
- **Monétisation visée** : Découverte gratuit (2 bacs, 1 utilisateur) ; Ferme 2 500 F/mois ou 25 000 F/an ; licence Programme 12 000 F par ferme et par an. Paiement V1 par code d'activation acheté en mobile money. Relais de croissance : Nigeria et anglais, multi-élevage (volaille, porc), licences B2B2C

Le **prototype validé est le contrat d'expérience** : le produit doit en tenir les promesses (parcours, moment « aha », paywall). Toute divergence est une décision documentée, pas une dérive.

**Si le type est `saas` ou `mobile+saas`**, la section « Volet SaaS » ci-dessous s'applique en plus de tout le reste : un SaaS est un service exploité en continu, pas seulement une application livrée. Il est vendu à des professionnels qui lui confient leurs données et leur travail quotidien ; la fiabilité, la sécurité et la facturation font partie du produit.

## Principes

1. **Méthode avant code.** Les phases 0 à 3 produisent des documents relus avant la première ligne de code de production.
2. **Tranches verticales vérifiées.** Chaque jalon livre un parcours qui fonctionne de bout en bout, **vérifié en exécution** sur chaque cible testable, pas seulement compilé.
3. **Décisions tracées.** Chaque choix structurant = un ADR court dans `docs/adr/` (contexte, options, décision, conséquences).
4. **Rien de mémoire sur les versions.** Les versions de Kotlin, Compose Multiplatform, AGP, Gradle et des bibliothèques sont vérifiées en ligne (pages de versions officielles) au moment de la phase 0.
5. **`STATUS.md` est tenu à jour** à la fin de chaque session de travail (format défini dans `_studio/prompts/02-cockpit.md` §6). Toute décision qui revient au fondateur y figure en ligne `[DEC]` avec ta recommandation.
6. **Contrainte d'environnement** : le poste de développement est sous **Windows**. Android, Web (Wasm) et Desktop (JVM) se construisent et se testent localement. **iOS ne peut pas être compilé ni lancé sous Windows** : le code iOS est vérifié par une CI sur runner macOS (GitHub Actions) ou sur un Mac ; tant que ce n'est pas le cas, la cible iOS est marquée « non testable » dans `STATUS.md`, jamais « ✅ ».

## Barre de qualité — non négociable

Le studio vend des produits **premium**. Une app fonctionnelle mais quelconque est un échec : elle ne convertit pas, ne retient pas et ne justifie pas un abonnement. La qualité est un critère de livraison, au même rang que les fonctionnalités. Fixe les cibles chiffrées ci-dessous dans `docs/03-architecture/qualite.md` (ajuste-les par ADR si le produit l'exige, jamais à la baisse sans accord du fondateur).

**Expérience et finition**
- Fidèle au prototype validé et au design system : aucune valeur de couleur, d'espacement ou de taille codée en dur hors des tokens.
- Chaque écran a ses états **chargement, vide, erreur, hors ligne, succès** conçus, avec un texte utile (jamais « Une erreur est survenue » seul) et une action de sortie.
- Transitions et micro-interactions cohérentes ; retour haptique sur les actions clés (mobile) ; thème clair et sombre ; mise en page adaptée téléphone, tablette, web, desktop.
- Textes relus (ton de voix défini), pluriels et formats de dates / nombres / devises localisés ; aucune chaîne en dur dans le code.

**Performance** (mesurée, pas supposée, sur un appareil Android milieu de gamme et dans le navigateur)
- Démarrage à froid ≤ 1,5 s jusqu'au premier écran utile ; défilement sans saccade (pas d'images perdues visibles) ; aucune opération lourde sur le thread principal.
- Budget de taille d'application défini en phase 3 et suivi à chaque jalon ; Web : temps de premier affichage mesuré et suivi.

**Fiabilité**
- Objectif ≥ 99,5 % de sessions sans plantage après lancement ; aucune perte de données sur coupure réseau, rotation, mise en arrière-plan ou mort du processus.
- Erreurs réseau et cas limites gérés explicitement (délais, réessais, conflits de synchronisation).

**Accessibilité** — niveau WCAG 2.2 AA : contrastes conformes, cibles tactiles ≥ 48 dp, libellés pour lecteurs d'écran (TalkBack / VoiceOver), taille de police système respectée jusqu'à 200 % sans casse de mise en page, navigation clavier sur web et desktop.

**Sécurité et vie privée** — référentiel OWASP MASVS pour le mobile, OWASP ASVS pour le SaaS : secrets jamais dans le dépôt, stockage chiffré des données sensibles, minimisation des données, consentement RGPD, export et suppression de compte.

**Service (SaaS)** — disponibilité ≥ 99,9 % par mois ; temps de réponse de l'API au 95ᵉ centile ≤ 300 ms sur les parcours courants ; pages de l'application interactives en ≤ 2 s ; **aucune fuite de données entre organisations**, prouvée par des tests automatisés ; sauvegardes quotidiennes avec **restauration testée** (perte de données maximale 24 h, remise en service ≤ 4 h) ; toute erreur serveur visible dans le suivi et alertée.

**Code**
- Logique métier dans `commonMain` couverte par des tests (objectif ≥ 80 % sur domaine et données) ; parcours critiques couverts par des tests d'interface ; tests de captures d'écran sur les composants du design system.
- Zéro avertissement de compilation ou de lint laissé sans justification, zéro `TODO` sur la branche principale, API publiques des modules documentées, nommage et structure homogènes.

**Définition de « terminé »** pour toute fonctionnalité : critères d'acceptation vérifiés en exécution, états d'erreur et vides traités, tests écrits et verts, accessibilité vérifiée, textes localisés, performance non dégradée, documentation et `STATUS.md` à jour.

**Revue qualité à chaque jalon** (avant de déclarer le jalon terminé), consignée dans `docs/milestones/M<n>/revue-qualite.md` :
1. Revue de code de la tranche (skill `code-review`), corrections appliquées.
2. Critique design des écrans livrés face au prototype et au design system (skill `design:design-critique`).
3. Audit d'accessibilité (skill `design:accessibility-review`).
4. Mesures de performance comparées aux cibles.
5. Un **score qualité sur 10** honnête avec la liste des écarts restants ; un jalon sous 8/10 n'est pas clos sans accord écrit du fondateur.

## Phase 0 — Versions et socle (ADR-001)

- Recherche les **dernières versions stables** : Kotlin, Compose Multiplatform, Android Gradle Plugin, Gradle, et les bibliothèques pressenties. Note pour chacune la source et la date. Préfère le stable ; une version alpha/bêta n'est retenue que si une fonctionnalité indispensable l'exige (ADR).
- Choix de bibliothèques à arbitrer et justifier (exemples à vérifier, pas à imposer) : navigation multiplateforme, injection de dépendances, persistance (Room KMP ou SQLDelight), réseau (Ktor client), sérialisation (kotlinx.serialization), dates (kotlinx-datetime), images (Coil 3), préférences (DataStore), journalisation, abonnements in-app multiplateformes, suivi des plantages, analytics respectueuses du RGPD.
- **SaaS** : vérifie aussi les versions du serveur Ktor, du pilote PostgreSQL, de l'outil de migrations et des SDK de facturation et d'authentification ; les choix d'architecture SaaS sont arbitrés en phase 3 (section « Volet SaaS »).

## Phase 1 — Spécification produit (`docs/01-spec/`)

- **Analyse du concept en profondeur** : relis le dossier, reformule le métier réel, confirme personas, douleurs, différenciateurs, non-objectifs. Le skill `foyang-android` contient une méthode d'analyse de concept, d'identité et de design system éprouvée : charge-le et applique ses phases d'analyse, d'identité et de design system en **remplaçant toute hypothèse « Android seul » par Kotlin Multiplatform**.
- PRD : objectifs mesurables, périmètre MVP (Must/Should/Won't), récits utilisateurs avec **critères d'acceptation** testables, cas limites, exigences non fonctionnelles (hors ligne, performance, accessibilité, langues, RGPD).
- Plan de mesure : événements analytiques reliés aux objectifs (activation, rétention, conversion).
- Questions ouvertes → `[DEC]` dans `STATUS.md`, posées au fondateur avec une option recommandée (outil AskUserQuestion si la session est interactive).

## Phase 2 — Identité et design system (`docs/02-design/`)

- Nom définitif, logotype, 3 concepts d'icône, palette, typographie, ton de voix.
- Design system à **tokens** (couleurs clair/sombre, typographie, espacements, formes, élévations, mouvement) implémentés en Compose Multiplatform dans un module `core:designsystem` partagé par toutes les cibles ; composants de base documentés.
- Maquettes des écrans du MVP alignées sur le prototype validé, avec états vides, chargement, erreur, et adaptations par taille d'écran (téléphone, tablette, web, desktop).

## Phase 3 — Architecture (`docs/03-architecture/`)

- Modularisation : `composeApp` (points d'entrée par plateforme), `core:*` (domain, data, designsystem, ui, testing…), `feature:*` par domaine fonctionnel ; plugins de convention Gradle et catalogue de versions.
- Couches : UI (état immuable, flux unidirectionnel) → domaine (cas d'usage, purs Kotlin) → données (dépôts, sources locales/distantes). `expect/actual` réservé aux vrais besoins plateforme, isolé.
- Stratégie hors ligne et synchronisation, gestion d'erreurs, sécurité (stockage des secrets, chiffrement si nécessaire).
- Qualité : tests unitaires `commonTest`, tests de flux (Turbine), tests d'interface Compose, tests de captures d'écran ; détection statique (detekt) et formatage (ktlint/spotless).
- CI : build + tests sur chaque cible, runner macOS pour iOS, artefacts de build.
- Plan de jalons : M1 = squelette multi-cible + design system + navigation, vérifié sur chaque cible ; puis un jalon par tranche verticale du MVP ; dernier jalon = pré-lancement.

## Volet SaaS (type `saas` ou `mobile+saas`)

Chaque point fait l'objet d'un ADR en phase 3 et figure dans le plan de jalons. Les noms d'outils sont des pistes à vérifier, pas des obligations.

**Architecture du service**
- Serveur **Ktor**, **PostgreSQL**, migrations versionnées (Flyway ou équivalent), accès aux données typé (Exposed ou équivalent). Le **modèle de domaine et les contrats d'API sont dans un module Kotlin partagé** entre serveur, application web et app mobile : une seule définition des règles métier.
- **Multi-organisation** : stratégie d'isolation choisie par ADR (colonne `organization_id` + sécurité au niveau des lignes PostgreSQL, ou schéma par organisation) ; toute requête est filtrée par organisation dès la couche d'accès aux données, jamais « à la main » dans les écrans.
- API versionnée et documentée (OpenAPI), pagination, limitation de débit, idempotence des opérations sensibles ; tâches de fond (e-mails, exports, synchronisations) dans une file avec reprise sur erreur.

**Comptes, équipes, droits**
- Inscription en libre-service, connexion par e-mail + mot de passe et lien magique, connexion Google / Microsoft si la cible l'utilise ; double authentification ; SSO d'entreprise réservé à un palier supérieur.
- Organisations, invitations, rôles (au minimum propriétaire, administrateur, membre) et permissions vérifiées côté serveur ; **journal d'audit** des actions sensibles.

**Facturation**
- Stripe (Billing + Checkout + portail client) : essai gratuit, paliers, mensuel / annuel, changement de palier au prorata, TVA européenne, factures conformes, relances de paiement échoué, gel du compte puis réactivation. Les webhooks sont vérifiés, idempotents et testés.
- Limites de palier appliquées côté serveur (nombre d'utilisateurs, volumes, fonctionnalités) ; mesure de l'usage si la tarification en dépend.

**Expérience client SaaS**
- Onboarding guidé jusqu'au moment « aha » en moins de 10 minutes, avec données d'exemple ; liste de démarrage ; états vides qui enseignent.
- E-mails transactionnels (bienvenue, invitation, fin d'essai, facture, échec de paiement) soignés et localisés.
- Import de données depuis ce que le client utilise aujourd'hui (tableur CSV / Excel, concurrent principal) — c'est souvent ce qui décide l'achat ; export complet à tout moment.
- Intégrations prévues au dossier, webhooks sortants, et API publique si elle est vendue.

**Fronts**
- Application web en **Compose Multiplatform Web** ; **site vitrine séparé et statique** (pages tarifs, fonctionnalités, cas d'usage, blog) car le référencement est un canal d'acquisition majeur et une application Wasm n'est pas indexable.
- App mobile compagnon (si `mobile+saas`) : mêmes comptes, mêmes droits, mode hors ligne pour l'usage terrain, notifications.
- **Back-office d'administration** interne : organisations, abonnements, usage, support (consultation d'un compte avec traçabilité), drapeaux de fonctionnalités.

**Exploitation**
- Environnements développement, préproduction et production ; déploiement continu par conteneurs ; hébergement **dans l'Union européenne** ; secrets dans un coffre, jamais dans le dépôt.
- Observabilité : journaux structurés, métriques, traces, suivi des erreurs, alertes, page de statut publique.
- Sauvegardes automatiques et exercice de restauration documenté ; procédure d'incident écrite.
- **Coût d'infrastructure par organisation** mesuré et suivi : il doit rester compatible avec une marge brute ≥ 75 %.
- Tout le service se lance localement sous Windows (Docker Compose : base, serveur, application web) pour que chaque jalon soit vérifié en exécution dans le navigateur.

**Mesure** — événements produit reliés à l'activation, la rétention et la conversion de l'essai ; tableau de bord des indicateurs SaaS (MRR, nouveaux clients, attrition, conversion essai → payant, revenu par client) que le Cockpit pourra lire.

## Phase 4 — Développement par jalons

Pour chaque jalon :
1. Annonce le périmètre et les critères d'acceptation du jalon.
2. Implémente la tranche verticale avec ses tests.
3. **Porte de qualité** (le jalon n'est pas terminé sans elle) : build de toutes les cibles, tests verts, lint propre, application **lancée et le parcours exécuté** sur émulateur Android, dans le navigateur (Web) et en JVM (Desktop si dans le périmètre) avec captures dans `docs/milestones/M<n>/` ; iOS via CI ; pour un SaaS, en plus : service lancé localement, parcours exécuté avec deux organisations distinctes pour vérifier l'isolation, migrations appliquées depuis une base vide, puis déploiement en préproduction ; **revue qualité** complète (section « Barre de qualité ») avec score ≥ 8/10.
4. Mets à jour `STATUS.md`, et demande au fondateur la validation du jalon avant d'attaquer le suivant si une décision produit en dépend.

## Phase 5 — Pré-lancement

**Audit qualité final** sur l'ensemble du produit (toutes les sections de la barre de qualité, toutes les cibles), test complet du parcours d'un nouvel utilisateur jusqu'au paiement, puis correction de tous les écarts bloquants avant soumission. Pour un SaaS, en plus : test de charge sur les parcours principaux, revue de sécurité (OWASP ASVS, tests d'isolation entre organisations), exercice de restauration de sauvegarde réussi, facturation testée de bout en bout en mode test Stripe (essai, paiement, échec, changement de palier, résiliation), CGU / CGV, accord de traitement des données (DPA) et registre RGPD, page de statut et canal de support en place. Ensuite : fiches stores (textes, captures, mots-clés), politique de confidentialité et mentions RGPD, intégration abonnements et paywall testés en mode bac à sable, suivi des plantages, analytics, page d'atterrissage, checklist de publication par store, plan de lancement aligné sur le go-to-market du dossier (100 premiers clients).

## Démarrage

Commence maintenant par la phase 0 (l'annexe ci-dessous fait partie du brief et prime sur les exemples génériques) : lis `docs/00-origine/`, vérifie les versions, écris ADR-001, initialise `STATUS.md`, puis présente au fondateur le plan des phases 1 à 3 avec les questions qui conditionnent la suite.

---

# Annexe obligatoire : exigences propres à Pisca

### §3.1 Sources de vérité métier
- Lire **en entier** avant la phase 1 :
  - `docs/00-origine/05-conception-produit.md` (carte fonctionnelle, moteurs, parcours) ;
  - `docs/00-origine/research/A` (tables de ration, courbes, seuils d'eau et de santé, doses) ;
  - `docs/00-origine/research/C` (comptes types, 30 règles du conseiller, fiscalité, paiements).
- Toute valeur métier (ration, seuil, dose, taux, barème) vit dans des **packs de données versionnés** (`SpeciesPack`, `CountryPack`, `RulePack` en JSON), avec la source de chaque valeur. Aucune constante métier dans le code.
- Les valeurs marquées HYPOTHÈSE dans la recherche sont modifiables dans les paramètres avancés et signalées comme telles.

### §3.2 Moteurs de calcul et tests de référence
- **Moteurs dans `core:domain`, en Kotlin pur et sans dépendance de plateforme** : `StockEstimator`, `GrowthModel`, `RationEngine`, `FeedForecaster`, `FcrCalculator`, `CostEngine`, `CashflowForecaster`, `Simulator`, `AdvisorEngine`, `TaxEngine`.
- **Couverture de tests de 100 % sur les moteurs.** Golden tests issus des sources, au minimum :
  - la table FAO de ration (A §0.3), avec interpolation aux points d'appui ;
  - l'exemple Oladele : 500 juvéniles, 551 kg d'aliment en 24 semaines, IC ≈ 1,11 (A §0.6) ;
  - les comptes types et la sensibilité (C §1.3-1.5) : coût de revient de 2 238 F/kg pour 300 poissons dans le scénario de base ;
  - le bac de 300 poissons visés à 500 g, qui demande au moins 3,4 m³ d'eau à 40 kg/m³ (A §0.8).
- **Argent** : entiers en unité mineure de la devise et code ISO 4217 ; arrondis explicites ; aucun `Double` pour les montants.
- **Estimations avec fourchette** : l'effectif et le poids s'affichent avec un intervalle qui se resserre aux pesées et aux comptages.

### §3.3 Données et synchronisation
- **Room 3** (Android, JVM, Wasm) comme source de vérité locale.
- Événements métier **en ajout seul** :
  - repas, morts, pesées, ventes, paiements, dépenses, mouvements de stock ;
  - toute correction se fait par un événement inverse, et un reçu n'est jamais supprimé.
- Identifiants UUIDv7, suppression logique, journal d'audit.
- **Outbox écrite dans la même transaction que la donnée**, `SyncEngine` derrière une interface (plan B : PowerSync). Serveur Ktor et Postgres hébergé en UE, curseur monotone, idempotence par `opId`, dernière écriture gagnante par champ pour les entités modifiables (D, « Architecture de synchronisation »).
- **Sauvegarde et restauration complètes** dès M2 : fichier unique, export CSV. La restauration est testée en CI.

### §3.4 Expérience
- **Un geste** pour « Nourri », pour un mort et pour l'appétit. **4 champs au plus** pour une vente et 3 pour une dépense.
- Écran **Aujourd'hui** : les tâches à l'heure et 3 cartes du conseiller au plus, classées par enjeu en FCFA × urgence.
- Chaque alerte donne : l'action, la quantité ou le montant, l'échéance et la source (« pourquoi ? »).
- **Mode nourrisseur** (M6) : sans montants, gros boutons, pictogrammes.
- Partage WhatsApp : reçus (PDF et image), relances préremplies, affiche « poissons disponibles ». L'envoi est toujours fait par l'utilisateur.
- **Santé** : seuls les traitements sourcés et sûrs (sel, doses de A §4.2), calculés pour le volume du bac. **Jamais** de vert de malachite, de furazolidone, de chloramphénicol ni d'antibiotique ; renvoi vers un vétérinaire.
- Langues : français (M1), anglais (M7). Tutoiement en français.

### §3.5 Conformité Cameroun (pack pays)
- Reçus numérotés sans trou, avec la mention « TVA non applicable – IGS » ; NIU et RCCM facultatifs, sans validation stricte du format du NIU (C §4).
- Journal des recettes et des dépenses au format du système minimal de trésorerie SYSCOHADA, et provision IGS.
- Les barèmes (IGS, seuils, frais mobile money) **sont à confirmer dans les textes officiels en phase 1**. Ce sont des données du pack, pas du code.
- L'app ne se présente pas comme un dispositif de facturation « homologué DGI ».

### §3.6 Serveur (à partir de M6)
- Ktor et Postgres en conteneurs, hébergés dans l'UE.
- Authentification par téléphone, ou par e-mail et code.
- Ferme = espace isolé ; rôles gérante, nourrisseur et observateur vérifiés côté serveur.
- Tests automatisés d'isolation entre fermes.
- Sauvegardes quotidiennes avec restauration testée.
- Journaux structurés et alertes.
- Génération des PDF pour le web.

### §3.7 Points à mesurer chez Audrey (phase 1)
Les recueillir avant de figer les valeurs par défaut :
- prix et marque de l'aliment, taille des sacs, délai du fournisseur ;
- dimensions des bacs et fréquence de renouvellement de l'eau ;
- température ;
- date d'empoissonnement, nombre de départ, morts et ventes à ce jour ;
- prix obtenus par canal et part des ventes à crédit ;
- MoMo ou OM, et numéro personnel ou dédié ;
- NIU et RCCM.

## Plan de réalisation (15 à 25 h par semaine)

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
