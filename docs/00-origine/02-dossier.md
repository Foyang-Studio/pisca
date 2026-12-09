# Dossier IDEA-20261209-pisca : Pisca, gestion complète d'un élevage piscicole

**Type** : App (Kotlin Multiplatform : Android, Desktop, Web ; iOS plus tard), avec serveur de synchronisation à partir du jalon M6.
**Origine** : idée du fondateur, proposée le 2026-12-09, avec une première cliente réelle : Audrey Aqua Fish (Cameroun).
**Sources** : `research/A-zootechnie-clarias.md` (24 sources), `research/B-marche-concurrence.md` (52), `research/C-finances-ventes.md` (32), `research/D-stack-technique.md`. La conception détaillée est dans `05-conception-produit.md`.

## 1. En une phrase
Pour les petits et moyens pisciculteurs africains (silure, tilapia), Pisca remplace le cahier, Excel et WhatsApp par une app hors ligne qui dit chaque jour combien nourrir, quand acheter l'aliment, à quel prix vendre et qui doit de l'argent, et qui chiffre en FCFA chaque décision. Nous la construisons d'abord avec une ferme réelle.

## 2. Le métier réel
Le travail à accomplir n'est pas de « tenir des comptes ». C'est **faire de la marge sur un cycle de 5 à 7 mois où l'argent sort chaque jour et ne rentre qu'à la fin**. Trois leviers font la différence entre perte et profit (C §1.3-1.5) :
- l'indice de consommation (IC) ;
- le prix d'achat de l'aliment ;
- le prix de vente.

L'aliment pèse 69 à 85 % du coût (C §0, B §0). Les sept questions quotidiennes de l'éleveuse sont détaillées dans `05` §1.

## 3. Personas
Les personas sont détaillés dans `05` §3. L'acheteuse est aussi l'utilisatrice principale : la gérante, Audrey. Le nourrisseur est un utilisateur secondaire à qui l'on cache les montants. Le payeur futur peut être un programme (licence B2B2C).

## 4. Preuves (les plus fortes)
1. **L'aliment fait la rentabilité.** « Feed costs make up approximately 60-70 percent of variable costs » (FAO, Hecht 2013, C §1.1). Au Nigeria, l'aliment pèse 79 à 84 % des coûts (C §1.1).
2. **La marge est mince aux prix camerounais.** Compte type de 300 poissons : +13 374 F. Pour 1 000 poissons : −91 134 F. Bien géré, les mêmes fermes font +114 585 F et +279 569 F (calculs C §1.3-1.4, à partir de prix sourcés : alevin à 80 F chez Aquafarm, silure de 2 000 à 2 500 F/kg à Yaoundé, aliment à environ 1 516 F/kg selon un appel d'offres MINEPIA).
3. **Le vol.** Il est cité comme contrainte par 60 % des pisciculteurs du Centre du Cameroun (A §6). Un éleveur nigérian dit : « I don't know whether someone stole from the pond » (B §6).
4. **Les impayés.** « 40 percent of respondents faced the risk of buyers who buy on credit and refused to pay » (WAS 2021, B §6).
5. **L'abandon.** Le sac d'aliment est passé de 18 000 à 36 000 NGN à Lagos entre 2023 et 2024, ce qui « has led many to give up the business » (B §6). Les fermes de moins de 5 t/an sont « mostly unprofitable » (B §0).
6. **Le besoin de trésorerie.** Pour 300 poissons, environ 410 000 F sortent avant la première vente, dont plus de 70 % pendant les mois 4 à 6 (C §1.6). Le grossissement « nécessite un gros capital financier » (Bafoussam, C §1.1).
7. **Personne ne couvre le sujet en français.** Sur le Play Store, les apps de gestion piscicole ont moins de 5 000 téléchargements, aucune n'est en français et aucune n'est camerounaise (B §1).
8. **Le moment est favorable.** Le Cameroun connaît une pénurie de poisson congelé, avec des tensions annoncées jusqu'en mars 2027. Le pays a importé 267 601 t de poisson en 2025 (C §1.1). De nouveaux programmes existent : PROFIP (2025), PD-CVEP et PEA-Jeunes (B §5).
9. **Une utilisatrice réelle a déjà ces cinq problèmes** : l'eau, l'argent, l'aliment, la mortalité et les ventes (fondateur, 2026-12-09).

## 5. Proposition de valeur et différenciateurs défendables
1. **Production et argent réunis dans un seul jumeau du bac.** Les logiciels aquacoles suivent la production ; les apps de gestion de PME ignorent l'élevage. Le croisement « marge par bac, créances, reçus WhatsApp » n'existe pas (B §8.3).
2. **Un plan d'achat d'aliment relié à la trésorerie**, avec un conseiller qui chiffre l'enjeu de chaque action. Il répond au « too many clicks » reproché aux concurrents (B §1.2) par des actions toutes prêtes.
3. **Le français, le Cameroun, le hors ligne et le mobile money** : un marché francophone vierge (B §8.1, 8.4, 8.6).

## 6. Paysage concurrentiel
Le tableau complet est dans B §1.1. En résumé :

| Concurrent | Prix | Cible | Faiblesse clé |
|---|---|---|---|
| Innovasea Farm360, aquaManager | Sur devis | Fermes industrielles | Surdimensionnés, en anglais, sans ventes ni mobile money |
| Fish Farm Pro (Android) | Freemium | Afrique anglophone | Plus de 1 000 téléchargements, pas de factures ni de MoMo, anglais seulement |
| My Fish Manager (Bivatec) | Freemium | Petites fermes | Introuvable sur le Play Store en décembre 2026 ; « too many clicks » sur l'app sœur |
| AquaRech (Kenya) | Gratuit, financé par la vente d'intrants | Tilapia, Kenya | Kenya seulement, dépend de la vente d'aliment |
| JALA (crevette) | Freemium | Indonésie | Référence en expérience utilisateur, mais hors sujet |
| Cahier, Excel, WhatsApp | Gratuit | Tous | Pas de calculs, pas de prévisions, pas d'alertes |

## 7. Périmètre du MVP
**Boucle de valeur (« aha »)** : reprise en cours de cycle → la biomasse, la valeur et le coût de revient s'affichent → la ration du jour s'enregistre en un geste → une vente produit un reçu WhatsApp et une alerte de prix plancher (`05` §8).

- **Must** : accueil avec packs pays et espèce ; bacs et lots avec jumeau ; reprise en cours de cycle ; ration et « Nourri » en un geste ; morts ; pesées ; stock d'aliment et plan d'achat ; ventes avec reçus, crédit et réservations ; caisses et dépenses ; compte du lot, trésorerie et simulateur ; conseiller (règles prioritaires) ; guide santé ; eau ; notifications ; sauvegarde et export.
- **Should** (version commerciale) : synchronisation, rôles, mode nourrisseur, journal d'audit ; comptage anti-vol ; tri ; rapprochement MoMo ; empoissonnements décalés ; dossier de crédit ; packs tilapia et autres pays ; anglais ; abonnement.
- **Won't (cette version)** : encaissement par API, IA photo, conseiller en langage naturel, sondes, marketplace, multi-élevage, iOS.

## 8. Plateformes
- **Android** : usage principal à la ferme.
- **Desktop** (Windows, JVM) : comptabilité, rapports et saisie confortable.
- **Web** (Wasm) : consultation et gestion depuis n'importe où. **Compose Multiplatform Web est encore en Bêta** et Room sur le web limite à un onglet (D, risques 1-2). Le web arrive donc avec la synchronisation (M6), pas avant.
- **iOS** : hors périmètre initial (poste Windows).

## 9. Esquisse technique
L'architecture complète est dans `06-brief-projet.md`. En résumé :
- **Socle** : Kotlin 2.5.0, Compose Multiplatform 1.13.0 (Material3 1.5.0 Expressive, Navigation3 1.2.0), AGP 9.5.3 avec `com.android.kotlin.multiplatform.library`, Gradle 9.8.1.
- **Données et dépendances** : Room 3.0.3 sur Android, JVM et Wasm ; Koin 4.2.2 ; Ktor 3.6.2 ; Vico 3.4.0 ; Alarmee 2.8.0 ; FileKit 0.17.1. Versions relevées le 2026-12-09 (D), **à revérifier en phase 0**.
- **Données** : locales d'abord. Synchronisation maison (outbox, journal d'opérations en ajout seul, serveur Ktor et Postgres hébergé en UE). Les événements métier sont en ajout seul, donc les conflits sont quasi nuls.
- **PDF** : `expect/actual` (PdfDocument sur Android, PDFBox sur JVM, génération serveur pour le web). Impression thermique Bluetooth : Android seulement, plus tard.
- **Connaissances métier** : données versionnées (packs espèce, pays, règles), pas du code.
- **Coût d'infrastructure** : un petit VPS en UE avec Postgres (HYPOTHÈSE : 10-20 €/mois) suffit jusqu'à plusieurs milliers de fermes.

## 10. Modèle économique
Le détail est dans `05` §11. En résumé :
- **Paliers** : Découverte gratuit (2 bacs au plus) ; Ferme à 2 500 F/mois ou 25 000 F/an (≈ 3,8 €/mois) ; licence Programme à 12 000 F par ferme et par an.
- **Chemin vers 1 000 €/mois (≈ 656 000 F)**, HYPOTHÈSE de confiance faible à moyenne, deux façons :
  - environ 260 fermes payantes ;
  - ou 2 conventions de programme couvrant 500 fermes (500 × 12 000 F / 12 = 500 000 F/mois) plus environ 60 abonnés.
- **Chemin vers 10 000 €/mois** : environ 2 600 abonnés équivalents. C'est hors de portée du poisson seul en Afrique francophone, dont le marché adressable en abonnement est estimé à 0,4-0,8 M USD d'ARR (B §0). Il faut **Nigeria et anglais**, plus le **multi-élevage** (volaille, porc), plus les **licences B2B2C**. Horizon réaliste : **plus de 24 mois** (HYPOTHÈSE).
- **Marge brute** : supérieure à 90 %. Le coût marginal par ferme est quasi nul hors synchronisation.

## 11. Mise sur le marché : les 100 premières fermes
1. **Audrey Aqua Fish comme vitrine.** Un cas réel chiffré, avec l'avant et l'après d'un cycle (IC, coût de revient au kg, marge), publié avec son accord.
2. **Fournisseurs d'alevins et d'aliment** : Aquafarm Cameroun à Mfou, qui livre plus de 10 villes et encaisse par MoMo (A §6), et les distributeurs d'aliment. Pisca leur sert d'outil de fidélisation (« vos clients nourrissent mieux »).
3. **Programmes** : PD-CVEP (280 pisciculteurs formés), PPEA et PEA-Jeunes (250 jeunes incubés), PROFIP, Royal Fish (10 000 pisciculteurs à fédérer). Une licence payée par le bailleur (B §5).
4. **Groupes Facebook et WhatsApp de pisciculture**, au Cameroun puis au Nigeria. Le contenu à publier : le simulateur, « combien coûte vraiment ton kg de silure ? ».
5. **Store** : un Play Store en français où il n'y a aucun concurrent, sur les requêtes « gestion pisciculture », « élevage silure », « ration poisson ».
6. **Action testable en semaine 1** : présenter le prototype à 10 éleveurs via Audrey et les fournisseurs, et mesurer combien veulent l'essayer et combien paieraient 2 500 F/mois.

## 12. Risques et parades (pre-mortem à 18 mois)
| Cause d'échec probable | Parade |
|---|---|
| Faible disposition à payer : la moitié des agriculteurs kényans ne paient à aucun prix (B §4) | Palier gratuit utile ; licences payées par les programmes ; prix en FCFA ; valeur chiffrée en FCFA dans l'app (« Pisca t'a fait économiser X ») |
| Saisie abandonnée au bout de 3 semaines | Un geste par saisie ; tâches à l'heure ; mode nourrisseur ; bilan du dimanche gratifiant |
| Calculs faux (ration, coûts) qui détruisent la confiance | Moteurs purs couverts par des golden tests issus des sources ; fourchettes affichées ; recalage par les pesées |
| Marché trop petit pour 10 k€/mois | Nigeria et anglais en 1+ ; multi-élevage ; B2B2C ; intermédiation d'intrants plus tard |
| Web en Bêta, synchronisation complexe | Le web arrive en M6 seulement ; interface `SyncEngine` avec PowerSync en plan B (D) |
| Concurrent anglophone qui passe au français (Fish Farm Pro) | Profondeur finances et ventes, packs pays OHADA, intégration WhatsApp et MoMo, relation directe avec les programmes |
| Responsabilité sur un conseil santé | Seuls des traitements sourcés et sûrs (sel) ; renvoi vers un vétérinaire ; mention « aide à la décision » |

**Le meilleur concurrent réagit (steelman).** Fish Farm Pro ajoute le français et des factures. Notre avantage tient au lien finances, aliment et trésorerie, aux packs pays, au mobile money et à la qualité premium. Il tient surtout à une ferme réelle qui sert de laboratoire : les règles sont calées sur un vrai terrain camerounais.

**Le client sceptique.** « Mon cahier me suffit, et je n'ai pas le temps. » Réponse : « Ton cahier ne te dit pas que tu as donné 6 kg d'aliment de trop cette semaine (8 000 F), ni que Mme N. te doit 12 000 F depuis 9 jours. Pisca te le dit en 30 secondes par jour. »

## 13. Expérience de validation (< 7 jours, en parallèle de la conception)
1. Audrey utilise le prototype à voix haute pendant 30 minutes : on note les blocages et le vocabulaire.
2. On présente le prototype à 10 éleveurs (réseau d'Audrey, Aquafarm, un groupe Facebook).
3. **Seuils de succès** :
   - au moins 6 sur 10 disent « je l'utiliserais » ;
   - au moins 3 sur 10 disent qu'ils paieraient 2 500 F/mois ;
   - au moins 1 fournisseur ou programme accepte un rendez-vous.

Ces seuils ne bloquent pas le projet pour Audrey. Ils conditionnent l'investissement dans la version commerciale (jalons M6-M7).

## 14. Extensions futures (avec leur effet sur le revenu)
1. **Multi-élevage** (volaille, porc) : multiplie le marché par plus de 10 (B §8.10).
2. **Encaissement par API** MoMo ou OM : rétention et commission éventuelle.
3. **IA photo** (poids, comptage) : un différenciateur premium (palier supérieur).
4. **Conseiller en langage naturel** en français et en anglais : conversion vers le palier Ferme.
5. **Tableau de bord programme ou coopérative** : licences B2B2C.
6. **Comparaison anonymisée** (« ta ferme contre la moyenne ») : rétention et effet de réseau doux.
7. **Intermédiation d'intrants** (aliment, alevins) : commission.
8. **iOS** : marché de la diaspora et des fermes plus grandes.

## 15. Idée de réserve
Elle est **intégrée** plutôt que séparée : un « Pisca Volaille », poulet de chair sur 45 jours, utiliserait le même moteur (lots, aliment, mortalité, ventes, coûts). Il viserait un marché beaucoup plus large (Bivatec Poultry dépasse 100 000 téléchargements). C'est la première extension à étudier une fois le MVP poisson stabilisé.
