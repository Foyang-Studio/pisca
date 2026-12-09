# B — Marché et concurrence : app de gestion piscicole (Clarias / tilapia), Afrique puis monde

Date de recherche : 2026-12-09. Toutes les URL ont été consultées le 2026-12-09.
Format des signaux : `signal — chiffre ou citation — URL — date de consultation`.
Ce qui n'est pas sourcé porte la mention **HYPOTHÈSE**.

Méthode : recherches web standard et étendues, lecture des pages (WebFetch). Fiches Google Play lues dans un navigateur (vitrine Nigeria `gl=NG`, plus Kenya et Indonésie pour AquaRech et JALA), le 2026-12-09. Rapport JICA (PDF) converti en texte et lu en entier pour la partie Cameroun.

Sources inaccessibles ou limitées :
- TechCabal (article Kippa) : HTTP 403. Le contenu a été repris d'extraits de recherche.
- AppBrain : 403.
- Bulletin statistique du Kenya (kefs.go.ke) : erreur de certificat. Chiffres repris d'extraits de recherche.
- Fiche Play « My Fish Manager » (Bivatec) : 404 sur la vitrine Nigeria. L'app est peut-être retirée ou non disponible dans ce pays.
- Taille des groupes Facebook et WhatsApp : rien n'est indexé, aucun chiffre trouvé.

---

## 0. Verdict en une page

- **Le marché existe, mais il est très fragmenté et pauvre en données.** Il est dominé par le Nigeria : environ 285 000 à 300 000 producteurs de catfish, dont 60 % de petits (FAO FISH4ACP). Le Kenya compte 50 810 pisciculteurs (2023), l'Ouganda 9 463 fermes (recensement 2024-2025) et le Cameroun environ 3 700 fermes recensées sur 8 régions en 2020 (MINEPIA via JICA).
- **La douleur est réelle et chiffrée.** L'aliment pèse 60 à 85 % des coûts. Les fermes de moins de 5 t/an sont « mostly unprofitable » au Nigeria. Le vol pousse des petits éleveurs à fermer. 40 % des mareyeurs sondés subissent des impayés sur les ventes à crédit.
- **La concurrence directe est faible.** Les logiciels « pro » (Innovasea Farm360 ex-Aquanetix, aquaManager) visent l'industriel, sur devis. Les apps Play Store de niche ont presque toutes moins de 5 000 téléchargements et aucune note affichée. Aucune n'est en français, sauf peut-être en option. Aucune ne cible le Cameroun.
- **Le vrai concurrent est le cahier, Excel et WhatsApp.** Les apps génériques africaines de tenue de livres ont souffert : Kippa est inaccessible depuis janvier 2024 et ses utilisateurs ont perdu leurs données.
- **La disposition à payer est faible mais réelle à bas prix.** Elle tourne autour de 0,5 à 1 USD/mois pour du conseil agricole au Kenya (Ksh 91 à 100). Bumpa démarre vers 5 000 NGN/mois. Les modèles qui scalent en aquaculture monétisent **l'intrant (aliment) et le crédit**, pas l'abonnement : AquaRech, eFishery et Aquaconnect. Aquaconnect est passé de l'abonnement par bassin à la vente d'intrants « Dr.Grow ».
- **Leçon eFishery :** le crédit intrant adossé aux données marche comme mécanisme, mais il exige une gouvernance des chiffres irréprochable. Le chiffre d'affaires avait été gonflé de près de 600 M USD sur 9 mois. Il y avait 24 000 nourrisseurs réels contre 400 000 annoncés.

---

## 1. Concurrents directs (logiciels et apps de gestion piscicole)

### 1.1 Tableau des concurrents

| Concurrent | Prix | Cible | Plateformes | Hors ligne | Langue | Note store (Play, 2026-12-09) | Forces | Faiblesses | Source |
|---|---|---|---|---|---|---|---|---|---|
| **Innovasea Farm360** (ex-**Aquanetix**, UK) | Sur devis. Historiquement indexé sur le tonnage d'aliment annuel | Fermes moyennes et industrielles, plutôt saumon et bar | Web cloud et app de saisie | Saisie mobile, synchronisation cloud | EN | — | Rapports de production en temps réel, crédibilité industrielle | Prix opaque, surdimensionné pour 300 poissons, pas de ventes, factures ni mobile money | https://www.globalseafood.org/advocate/data-collection-app-provides-cloud-coverage/ ; https://www.innovasea.com/aquaculture-intelligence/farm-management-software |
| **aquaManager** (Grèce, Ocean 14) | Éditions Start-up, Business et Enterprise, sans prix public (démo obligatoire) | Fermes moyennes et grandes. Déployé chez Yalelo (tilapia, Zambie et Ouganda) | Web et mobile | Non vérifié | EN (+ autres) | — | Profondeur fonctionnelle, environ 500 fermes revendiquées, référence en Afrique (Yalelo) | Vente par démo, pas de catfish confirmé, pas de cible micro-ferme | https://thefishsite.com/articles/a-digital-upgrade-for-africas-leading-tilapia-producer ; https://www.guideflow.com/blog/aquaculture-software |
| **eFishery** (Indonésie) | Location de nourrisseur : 40 à 100 USD/mois (2015) ou 300 000 IDR/mois. Crédit intrant « Kabayan » | Petits et moyens éleveurs indonésiens (tilapia, catfish, crevette) | App, IoT (eFeeder) et marketplace | — | ID | Absent des vitrines NG et ID sous ce nom | Modèle intégré : IoT, aliment à crédit, marketplace | **Fraude 2024-2025** : CA gonflé de près de 600 M USD sur 9 mois, 24 000 feeders réels contre plus de 400 000 annoncés | https://e27.co/inside-indonesian-fishtech-startup-efisherys-two-year-plan-20150928/ ; https://www.scmp.com/news/asia/southeast-asia/article/3295771/indonesias-us14-billion-fish-start-faked-most-sales-report-claims |
| **Aquaconnect** (ex-**FarmMOJO**, Inde) | 2018-2019 : 500 INR par bassin (basique) à 2 000-10 000 INR par bassin et par cycle. L'app est aujourd'hui gratuite | Crevette et poisson, Inde. 60 000 à 90 000 éleveurs revendiqués | Android et iOS | Non vérifié | EN et langues indiennes (« Mee Cheruvuki Doctor », télougou) | Package `org.cari.farm_mojo` renommé **« Dr.Grow »** : 10K+ téléchargements, note non affichée | Conseil IA sur les maladies, marketplace et financement | A pivoté de l'abonnement vers la vente de produits « Dr.Grow ». Un critique cité par Inc42 jugeait les prix « way out of the affordability range » | https://inc42.com/startups/aquaconnect-shrimp-farmers-app ; https://play.google.com/store/apps/details?id=org.cari.farm_mojo |
| **AquaRech** (Kenya) | App gratuite. Revenu par marge sur aliment et poisson vendus. Capteur, app et conseil « under $50 a year » | Petits pisciculteurs (tilapia), lac Victoria | Android, capteur IoT de température | Non vérifié | EN | **4,7 ★ (19 avis), 1K+ téléchargements** | Aliment à crédit 90 jours remboursé en poisson. Prêts Equity Bank garantis (AquaFedha). Agents de terrain | Faible volume app, dépendance au bilan propre pour le crédit, Kenya seulement | https://play.google.com/store/apps/details?id=com.aquarech.farmerapp&gl=KE ; https://www.globalseafood.org/advocate/kenyan-entrepreneur-aims-to-set-fish-farmers-up-for-success/ ; https://www.technoserve.org/wp-content/uploads/2026/03/Aquarech-Case-Study-Innovative-Financing.pdf |
| **Fish Farm Pro: Feed & Harvest** (dév. « FarmTrack ») | Gratuit avec achats intégrés (premium : synchronisation cloud, etc.) | **« Built for African fish farmers »** : catfish et tilapia, Nigeria, Kenya, Zimbabwe, Tanzanie, Zambie | Android | **Oui** (« with or without internet ») | EN | **1K+ téléchargements, pas de note**, MAJ 23 nov. 2026 | Concurrent le plus proche du positionnement visé (coût par kg, multi-bassins, export) | Jeune, très peu d'utilisateurs, EN seulement, pas de factures ni mobile money visibles | https://play.google.com/store/apps/details?id=com.asif.aquafarm |
| **My Fish Manager** (Bivatec, Ouganda) | Gratuit avec achats intégrés | Petites et moyennes fermes | Android | **Oui** | EN | Fiche Play introuvable (404) en NG le 2026-12-09. Dernière MAJ connue : 7 août 2025 (appgoblin) | Trésorerie, stocks d'aliment et de poisson, multi-sites, export PDF, Excel et CSV, multi-utilisateurs | Disponibilité incertaine. L'app sœur volaille (100K+, 4,5 ★) reçoit ce reproche : « too cumbersome… Too many clicks to do simple tasks like feeding » | https://appgoblin.info/apps/com.bivatec.fish_manager ; https://play.google.com/store/apps/details?id=com.bivatec.poultry_farmers_app |
| **Aqua Records: Fish & Shrimp** (Inde) | Essai de 120 jours puis abonnement annuel | Carpe, pangasius et crevette en Inde | Android | Non vérifié | Langues indiennes | **5K+, pas de note** | Profit par lot, prix bord-champ locaux | Pas d'Afrique, pas de catfish | https://play.google.com/store/apps/details?id=com.nari.aquafarm.official |
| **Aqua Farm Tracker** | Gratuit, sans achats intégrés | Généraliste | Android | **Oui, 100 % local** | 10 langues | **100+, pas de note** | Bassins, eau, santé, récolte, finances | Aucune traction, pas de cloud ni de multi-appareils | https://play.google.com/store/apps/details?id=com.ngoctd.aqua_farm_tracker |
| **LeleLife: Fish Farm Manager** (Indonésie) | Achats intégrés | Catfish (« lele ») | Android | Non vérifié | EN et ID | **100+, pas de note** | Spécifique catfish | Aucune traction |  https://play.google.com/store/apps/details?id=com.pengembangsebelah.lelelife |
| **JALA** (Indonésie, crevette) | Freemium, abonnement « JALA Plus » | Crevetticulteurs | Android et iOS | **Oui** (« Offline recording ») | ID et EN | **4,5 ★ (279 avis), 10K+** | Référence UX de la catégorie : rôles « feeder », saisie assistée par IA, prix du marché | Crevette seulement. Avis : « Crash pada saat input water quality » (2021) | https://play.google.com/store/apps/details?id=tech.jala.android&gl=ID |
| **AquaTrack** (Port Harcourt, Nigeria) | Inconnu (SaaS) | Pisciculteurs nigérians | Web | Inconnu | EN | — | Fondatrices issues d'une ferme, « 400 local datasets » revendiqués | Financement minuscule (3 000 USD de prix Verto 2025, 50 000 USD selon CB Insights) | https://techcabal.com/2025/12/05/7-african-startups-advancing-aquaculture-analytics-and-access-to-finance/ ; https://www.startuplist.africa/startups/aquatrack |
| **Aquamet** (Ghana) | Prix non publié | Petits pisciculteurs | Sonde IoT solaire, SMS et app | Alertes SMS sur téléphone basique | EN | — | Alertes oxygène, pH et température par SMS, estimateur d'aliment. 145 fermes servies | Matériel, échelle réduite | https://www.newsghana.com.gh/ghanas-aquamet-technologies-pioneers-smart-aquaculture-solutions/ ; https://www.hackster.io/news/west-african-fish-farmers-manage-their-ponds-with-an-iot-enabled-smart-probe-997b50bdde15 |
| **e-AquaHealth** (Nigeria, projet USAID Fish Innovation Lab) | Gratuit (projet) | Catfish et tilapia, États de Delta et d'Ogun | Web | — | EN | — | Lien vers vétérinaires aquacoles | Projet bailleur, durabilité incertaine | https://agrilinks.org/post/e-aquahealth-web-platform-aquaculture-intervention |
| **Farmbrite** (généraliste US) | À partir de 29 USD/mois (élevage), 59 à 109 USD/mois en « Complete » | Fermes nord-américaines | Web et mobile | Partiel | EN | — | Module « fish and aquaponics » | Prix en USD hors de portée, aucune adaptation à l'Afrique | https://www.capterra.com/p/136765/Farmbrite/pricing/ ; https://www.farmbrite.com/solutions/fish-and-aquaponics |
| **Farmable** (Norvège, généraliste) | Pro à environ 400 USD/an selon un avis | Vergers et petites fermes | Android et iOS | — | Multi | **3,0 ★ (280 à 300 avis), 100K+** | Version gratuite riche | Avis du 20 oct. 2026 : « the pro version which costs $400 per year! I don't know many if any farmers who will pay that much » | https://play.google.com/store/apps/details?id=tech.farmable.farmable |

**Constat Play Store (vitrine Nigeria, 2026-12-09)** — recherche « fish farm management ». Sur environ 30 résultats, la moitié sont des **jeux**. Les apps de gestion piscicole réelles affichent toutes **moins de 5 000 téléchargements et aucune note**, faute d'avis en nombre suffisant. AquaBook en compte 50+, FarmProfit 5+, Fish Farm Tracker 500+ et Aqua Service 100+. Aucune n'est en français et aucune n'est camerounaise — https://play.google.com/store/search?q=fish%20farm%20management&c=apps&hl=en&gl=NG — 2026-12-09.

**Constat Cameroun** — aucune app camerounaise de **gestion** d'élevage piscicole trouvée. On trouve seulement des marketplaces : AquaAgri Link (vente producteurs vers consommateurs) et eFarm.cm — https://vc4a.com/ventures/aquaagri-link/ ; https://vc4a.com/ventures/efarm-cm/?lang=fr — 2026-12-09.

### 1.2 Faiblesses citées dans les avis (citations réelles)

- Prix trop élevé — « the pro version which costs $400 per year! I don't know many if any farmers who will pay that much just to track their farm operations! » (Alan M, 20 oct. 2026, Farmable) — https://play.google.com/store/apps/details?id=tech.farmable.farmable — 2026-12-09
- Saisie trop lourde — « Too many clicks to do simple tasks like feeding » (Jeff Pohlman, 17 août 2022, My Poultry Manager de Bivatec, même éditeur que My Fish Manager) — https://play.google.com/store/apps/details?id=com.bivatec.poultry_farmers_app — 2026-12-09
- Bug sur la saisie de la qualité d'eau — « Crash pada saat input water quality » (Nelson Koswandi, 4 oct. 2021, JALA) — https://play.google.com/store/apps/details?id=tech.jala.android — 2026-12-09
- Accessibilité prix (Inde) — critique citée : la tarification d'Aquaconnect est « way out of the affordability range for the Indian market » — https://inc42.com/startups/aquaconnect-shrimp-farmers-app — 2026-12-09
- Avis positifs AquaRech, qui pointent ce qui est valorisé : « Excellent initiative on market aggregation » (Beth Wagude, 2022) et « a user friendly app » (2026) — https://play.google.com/store/apps/details?id=com.aquarech.farmerapp — 2026-12-09

---

## 2. Concurrents indirects

| Alternative | Signal — chiffre ou citation — URL — date |
|---|---|
| **Cahier papier** | Le carnet d'élevage manuel « remains the old stand-by for farm record keeping due to its ease of use » (guide Sea Grant via résultats agrégés) — https://www.farmraise.com/farm-finance/record-keeping-toolbox — 2026-12-09 |
| **Excel / tableurs** | Le YouTubeur nigérian Kenneth Odoemenam (chaîne « Catfish Farm Enterprise ») vend une formation dont le module 2 porte sur les finances et la tenue de registres. Ses tableurs calculent « expenditures and income automatically » — https://thefishsite.com/articles/kenneth-odoemenam-nigerias-catfish-farming-youtube-sensation — 2026-12-09. Limite d'Excel : sa nature ouverte laisse « slip through the cracks » des catégories à suivre — https://learn.farmhub.ag/articles/julianne-grenn/limitations-of-using-an-excel-spreadsheet-for-tracking-aquaponics-data/ — 2026-12-09 |
| **Dispersion des données** | La donnée de production est éclatée entre « a feeding spreadsheet, a mortality notebook, a sensor dashboard, and one person's memory » (éditeur RaftLabs, donc source intéressée) — https://www.raftlabs.com/services/aquaculture-management — 2026-12-09 |
| **Kippa** (Nigeria, tenue de livres PME) | App **inaccessible depuis janvier 2024**. Les commerçants ont perdu l'accès à des données critiques, la cause officielle étant une « temporary AWS downtime ». Pivot vers l'edtech. KippaPay fermé le 15 nov. 2023, 40 licenciements — https://techcabal.com/2024/02/23/kippa-users-left-in-the-dark/ (403, contenu lu via extraits) ; https://techpoint.africa/news/nigerian-fintech-startup-kippa-to-shut-down-offline-payment-product-to-lay-off-employees-in-december/ — 2026-12-09 |
| **OZÉ** (Ghana) | Tenue de livres hors ligne « in as few as 3 clicks ». Plus de 125 000 commerçants au Ghana et au Nigeria (janv. 2022). Levée de 3 M USD. Statut actuel non confirmé — https://techcrunch.com/2022/01/25/ghanas-oze-gets-3m-to-scale-its-digital-recordkeeping-and-embedded-finance-products — 2026-12-09 |
| **Bumpa** (Nigeria, commerce social et inventaire) | Offre Basic gratuite. Starter à environ 5 000 NGN/mois et Pro à environ 10 000 NGN/mois (facturation trimestrielle), Growth à 25 000 NGN/mois (semestriel). Les sources se contredisent sur les montants — https://getbumpa.com/pricing ; https://support.getbumpa.com/support/solutions/articles/150000024383 — 2026-12-09 |
| **Vendy** (Nigeria, paiement par WhatsApp) | Plans SaaS existants mais montants non récupérés — https://intercom.help/vendy-inc/en/articles/6586029-offerings-and-pricing-plans — 2026-12-09 |
| **Apps agricoles généralistes** (Farmbrite, Farmable, xFarm, FamFarm) | Farmbrite à 29 USD/mois. Farmable à 3,0 ★ avec une plainte sur le prix de 400 USD/an. FamFarm à 4,7 ★ (52 avis), 10K+ — voir tableau ; https://play.google.com/store/apps/details?id=co.techies.famfarm — 2026-12-09 |

**Pourquoi les éleveurs n'adoptent pas ou abandonnent (synthèse) :**
1. **Prix en USD** et abonnements annuels inadaptés (Farmable, Farmbrite, Aquaconnect 2019). Sourcé, voir ci-dessus.
2. **Saisie trop longue** par rapport au bénéfice perçu (avis Bivatec). Sourcé.
3. **Risque de perte de données** quand l'éditeur disparaît (Kippa). Sourcé. Cela plaide pour une approche hors ligne d'abord, avec export local.
4. **Rien n'est spécifique** au silure en bacs hors-sol : tri par taille, cannibalisme, ventes au kilo ou à la pièce, fumage. **HYPOTHÈSE** (absence constatée dans les fiches, non testée auprès d'éleveurs).
5. **WhatsApp reste le canal de vente et de commande.** **HYPOTHÈSE** forte, non chiffrée : aucune taille de groupe trouvée.

---

## 3. Taille du marché

| Pays / zone | Signal — chiffre — URL — date |
|---|---|
| **Nigeria — producteurs** | « an estimated 285 000 catfish producers, 60% of which are small-scale » (FISH4ACP) — https://www.fao.org/fish4acp/where-we-work/nigeria/en — 2026-12-09. Une page FAO de juin 2026 donne environ **300 000 producteurs en grossissement** — https://www.fao.org/fish4acp/media-hub/news/news-detail/report-shows-how-targeted-investment-can-transform-nigeria-s-key-catfish-aquaculture-sector/en — 2026-12-09 |
| **Nigeria — production** | Fourchettes contradictoires. FAO FishStat via source secondaire : 165 000 t de *Clarias gariepinus* (2022). Profil FAO : environ 260 000 t d'aquaculture. FISH4ACP : environ 1 Mt de catfish/an, prix d'environ 4 USD/kg, aliment à **78-85 % des coûts opérationnels** — https://www.fao.org/fishery/facp/nga/en ; https://favaherb.com/2026/11/24/nigeria-catfish-the-trade-statistics-and-import-paradox/ ; URL FISH4ACP ci-dessus — 2026-12-09 |
| **Nigeria — rentabilité par taille** | Thèse (Université d'Islande, 2024) : « farms producing less than 5 tons per year being mostly unprofitable » — https://opinvisindi.is/bitstreams/da5379b1-3d85-4c4f-b6a6-4eb7cc57722e/download — 2026-12-09. FCT : les petites fermes ont un revenu net négatif — https://agris.fao.org/search/en/records/65de5e417c7033e84beabaee — 2026-12-09 |
| **Cameroun — production** | **8 192 t en 2021** (MINEPIA). La JICA juge ce chiffre « sans doute surestimé », la FAO donnant environ 2 500 t. Espèces : silure (*Clarias gariepinus*) et tilapia, avec « le silure semble prédominer » — https://openjicareport.jica.go.jp/pdf/12375861.pdf (rapport d'août 2023, p. 2-14 et 2-15) — 2026-12-09 |
| **Cameroun — fermes** | Tableau MINEPIA : **3 742 fermes piscicoles recensées (2020)** sur les 8 régions renseignées (Nord et Sud-Ouest sans chiffre). Détail : Nord-Ouest 1 427, Centre 750, Est 473, Sud 469, Ouest 379, Littoral 141, Extrême-Nord 73, Adamaoua 30. Le Nord-Ouest est expliqué par « l'élevage hors-sol de silure » et les « micro-fermes » — même URL JICA, p. 2-15 — 2026-12-09 |
| **Cameroun — prix et coûts** | Silure d'élevage vendu « un peu moins de 2 000 FCFA/kg pour un poids de 350-500 g » (prix producteur). Aliment à 60-70 % du coût de production. La provende importée est « plus élevé[e] que dans les pays voisins » — même URL JICA, p. 2-15 et 2-16 — 2026-12-09. Le Cameroon Tribune cite près de 75 % — https://cameroon-tribune.cm/articles/11245/en/infrastructures-financements-intrants-etc.-choses-ameliorer — 2026-12-09 |
| **Cameroun — demande et objectifs** | Consommation d'environ 480 000 t/an dont 116 000 t importées (2024, MINEPIA). Le PROFIP revendique un passage de 12 000 à environ 20 000 t en 18 mois, avec un objectif de 25 000 t en 2029 — https://leconomie.info/article/cooperation-le-japon-accompagne-le-cameroun-dans-le-developpement-de-la-pisciculture ; http://www.cameroon-tribune.cm/article.html/80717/fr.html/pisciculture-continentale-20-000-tonnes-de-poisson — 2026-12-09. Le PD-CVEP (BAD, 84 M EUR) vise +10 000 t d'ici 2027 — https://fr.allafrica.com/stories/202509030513.html — 2026-12-09 |
| **Kenya** | **50 810 pisciculteurs en 2023** (bulletin statistique 2023, Kakamega en tête avec 8 454). La production aquacole est donnée à 31 655 t (environ 20 % du poisson national) ou à 8 095 t selon le passage cité, une incohérence relevée dans les extraits. Tilapia : environ 70 % — https://kefs.go.ke/sites/default/files/2024-09/FISHERIES%20ANNUAL%20STATISTICS%202023_.pdf (inaccessible, certificat, chiffres repris des extraits) — 2026-12-09 |
| **Ouganda** | Premier recensement aquacole (juil. 2024 à juin 2025) : **9 463 fermes, 65 444 t**, dont 72,1 % issues de fermes « urbaines ». 2e producteur d'Afrique subsaharienne après le Nigeria (FAO 2022) — https://www.monitor.co.ug/uganda/news/national/inside-move-to-revamp-uganda-fishing-sector-5635396 — 2026-12-09 |
| **Ghana** | Tilapia : environ 40 000 t/an, plus de 80 % de l'aquaculture (page FAO non datée). D'autres sources donnent bien moins. Nombre d'éleveurs non trouvé — https://www.fao.org/fishery/facp/gha/en — 2026-12-09 |
| **Côte d'Ivoire** | 8 467 t en 2023, objectif de 500 000 t en 2030 (FAO). 800 producteurs de tilapia et environ 1 762 fermes aquacoles (2021). Demande de tilapia supérieure à 45 000 t/an, dont 39 500 t importées — https://www.fao.org/newsroom/story/meeting-demand-for-tasty-tilapia-in-c%C3%B4te-divoire/en ; https://openknowledge.fao.org/server/api/core/bitstreams/99821707-921b-4439-8cb3-9fb3a38d7198/content — 2026-12-09 |
| **Bénin, RDC** | Non recherché en détail, faute de temps. **À compléter.** |
| **Afrique — croissance** | Un peu plus de 2,3 Mt en 2022, soit +2,2 % seulement depuis 2020 (SOFIA 2024). Environ 2,4 Mt en 2024, l'Afrique subsaharienne gagnant 104 800 t (+1,3 %) d'après SOFIA 2026. L'Afrique pèse environ 1,9 % de l'aquaculture mondiale — https://www.fao.org/3/cd0683en/online/sofia/2024/aquaculture-production.html ; https://openknowledge.fao.org/server/api/core/bitstreams/09d03e2f-7097-4d59-bf94-db65e95f44fd/content/sofia-2026/aquaculture-production.html — 2026-12-09 |

**Estimation du marché adressable (HYPOTHÈSE, calcul à partir des chiffres sourcés)**

- Population de fermes dans les 5 pays chiffrés : Nigeria environ 285 000, Kenya 50 810, Ouganda 9 463, Cameroun environ 3 700 (sous-estimé), Côte d'Ivoire environ 1 762. Cela fait environ **350 000 fermes**.
- Part équipée d'un smartphone et prête à payer : **HYPOTHÈSE** de 5 à 10 %, soit 17 000 à 35 000 clients potentiels.
- Au prix de 2 USD/mois, le marché adressable serait de **0,4 à 0,8 M USD d'ARR**.
- Conclusion : **un marché de niche en pur SaaS**. Il ne devient intéressant qu'avec la monétisation des intrants, du crédit ou d'une marketplace, ou avec une extension à d'autres élevages (volaille, porc). C'est le pari de Bivatec : 100K+ téléchargements pour sa seule app volaille.

---

## 4. Disposition à payer

| Signal — chiffre — URL — date |
|---|
| Kenya, conseil agro-météo : WTP moyenne de **Ksh 91/mois (environ 0,58 USD)**. Environ la moitié des agriculteurs ne paieraient à aucun prix testé — https://basis.ucdavis.edu/sites/g/files/dgvnsk466/files/2024-01/MRR%20Evidence%20Insight%202024-01_Kenya%20Willingness%20to%20Pay.pdf — 2026-12-09 |
| iShamba (Kenya) : **Ksh 100/mois ou Ksh 800/an**. Au moins 100 000 abonnés revendiqués (source partenaire) — https://trademarkafrica.com/project/ishamba — 2026-12-09 |
| Ghana (Vodafone Farmers' Club) : forte sensibilité au prix, mais la majorité paie un petit prix mensuel — https://fletcher.tufts.edu/research/research-publications/paying-digital-information-assessing-farmers-willingness-pay-digital — 2026-12-09 |
| GSMA mFarmer : les services agricoles à valeur ajoutée ne génèrent probablement pas de revenu direct des utilisateurs « for at least the first few years » — https://www.gsma.com/solutions-and-impact/connectivity-for-good/mobile-for-development/programme/agritech/reflections-on-the-mfarmer-initiative-pricing-agri-vas-services-for-a-low-income-market/ — 2026-12-09 |
| DigiFarm (Safaricom) : **gratuit pour l'agriculteur**. Environ 1,04 M d'inscrits mais seulement 30 % d'actifs — https://bigdata.cgiar.org/digital-intervention/safaricom-digifarm/ — 2026-12-09 |
| Bumpa (Nigeria, PME) : environ 5 000 à 25 000 NGN/mois selon le plan — https://getbumpa.com/pricing — 2026-12-09 |
| FarmMOJO (Inde, 2019) : 500 INR par bassin et par mois, ou 1 500 à 2 000 INR par bassin et par cycle — https://inc42.com/startups/aquaconnect-shrimp-farmers-app ; https://www.outlookbusiness.com/big-idea/shrimp-farmer-finds-mojo-5654 — 2026-12-09 |
| AquaRech : app gratuite, revenu par **marge sur aliment et poisson** et crédit intrant. 250 puis 3 859 éleveurs et commerçants (programme GSMA) — https://www.gsma.com/mobilefordevelopment/?p=82227 ; https://thefishsite.com/articles/aquarech-lands-1-7-million-investment — 2026-12-09 |
| Mobile money au Cameroun : **30,9 M de comptes fin 2024** (65 % de la CEMAC), environ 11,4 à 11,7 M actifs. Bancarisation, microfinance comprise, inférieure ou égale à 40 % — https://africtelegraph.com/blog/mobile-money-le-cameroun-pese-65-des-comptes-de-la-cemac-en-2024/ ; https://cameroun24.net/article/73868-mobile-money-le-cameroun-ecrase-la-cemac-avec-30-9-millions-de-comptes-et-plus-de-26-000-milliards-fcfa-de-transactions.html — 2026-12-09 |
| Ordre de grandeur de l'enjeu : un éleveur de 300 silures récolte environ 300 × 0,4 kg × moins de 2 000 FCFA, soit **moins de 240 000 FCFA par cycle**. **HYPOTHÈSE** de calcul sur le prix JICA et un poids de 350-500 g. Un abonnement de 1 000 à 2 000 FCFA/mois représenterait 3 à 5 % du chiffre d'affaires d'une micro-ferme, ce qui est lourd. Plus défendable : **gratuit pour une micro-ferme, payant à partir de plusieurs bacs ou de plusieurs utilisateurs**. **HYPOTHÈSE** à valider. |

---

## 5. Canaux d'acquisition

| Canal | Signal — chiffre — URL — date |
|---|---|
| **MINEPIA / PD-CVEP (BAD)** | 84 M EUR, cible jeunes et femmes. 2 600 géniteurs de clarias distribués, **280 pisciculteurs formés** — https://fr.allafrica.com/stories/202509030513.html — 2026-12-09 |
| **FIDA / PEA-Jeunes (Cameroun)** | Programme de 50,5 M USD, noté « satisfaisant ». Une convention PEA-Jeunes et PPEA vise 250 jeunes entrepreneurs aquacoles (Sud, Littoral, Centre, Nord-Ouest) en incubation — https://cameroon.un.org/en/node/98733 ; https://www.ifad.org/documents/48415603/49457717/CMR_1100001694_COMPLETION_REPORT_0024-1640889324-1544_7089.pdf — 2026-12-09 |
| **JICA (Cameroun)** | Conseiller en aquaculture continentale qui forme les pisciculteurs. Objectif : « augmentation du nombre absolu de pisciculteurs ». Les établissements de formation comptent 780 diplômés « aquaculture » — https://openjicareport.jica.go.jp/pdf/12375861.pdf — 2026-12-09 |
| **AgriPME (Cameroun)** | Aucune source trouvée sur un guichet pisciculture. **À vérifier.** |
| **Nigeria — CAFAN / CAFFAN** | Deux associations rivales en voie de réunification. Aucun effectif national publié. Une étude de 2013 interroge 100 membres de la seule section de Lagos — https://thefishsite.com/articles/nigerias-catfish-farmers-celebrate-unity-but-consider-new-species ; https://tapianimalsci.ui.edu.ng/index.php/journal/article/view/34 — 2026-12-09 |
| **Clusters et domaines piscicoles (Nigeria)** | Plus de 150 éleveurs dans un domaine d'Ikorodu (Lagos). Le cluster Liberty Fish Farm compte plus de 100 membres. FISH4ACP a accompagné 500 éleveurs dans 5 clusters, avec **94 000 USD consacrés à la prise de décision fondée sur les données** et un ratio bénéfice/coût de 1,54 — https://thefishsite.com/articles/meet-the-farmer-oladejo-olarenwaju-olumide-catfish-aquaculture-nigeria ; URL FISH4ACP juin 2026 — 2026-12-09 |
| **YouTube / formateurs** | Kenneth Odoemenam (« Catfish Farm Enterprise », lancé en 2020) vend une formation avec des tableurs. C'est un prescripteur ou un partenaire potentiel. Nombre d'abonnés non publié — https://thefishsite.com/articles/kenneth-odoemenam-nigerias-catfish-farming-youtube-sensation — 2026-12-09 |
| **Vendeurs d'aliment et d'alevins** | AquaRech démontre le modèle « l'aliment finance l'app ». Les éleveurs nigérians ont lancé leur propre marque d'aliment (sac de 15 kg à 6 500 NGN à l'époque) — https://thefishsite.com/articles/nigerian-catfish-farmers-launch-own-brand-feed — 2026-12-09. Au Cameroun, rôle prescripteur des écloseries (ex. Limitless Agro) : **HYPOTHÈSE** |
| **Groupes Facebook / WhatsApp** | **Aucun chiffre de taille trouvé** (non indexé). Pages repérées : NaijaCatfishBreeders, APDRA Pisciculture Paysanne, SARNISSA — https://lists.stir.ac.uk/mailman3/hyperkitty/list/sarnissa-french-aquaculture@lists.stir.ac.uk/thread/HZMI4GPIHR6UZIZOH54X4EYS62SE2HML/ — 2026-12-09. Il faut une recherche manuelle sur Facebook. |
| **Projet Royal Fish (Cameroun)** | Prévoit de fédérer **10 000 pisciculteurs** en coopératives. Cible partenaire potentielle — https://ecomatin.net/crowdfunding-le-camerounais-royal-fish-veut-lever-260-millions-pour-booster-la-production-locale-de-poisson — 2026-12-09 |

---

## 6. Signaux de douleur (citations sourcées)

| Douleur | Signal — citation ou chiffre — URL — date |
|---|---|
| Coût de l'aliment | « the cost of ingredients and fish feed is skyrocketing on a daily basis » (Anthony Hammed). Le sac est passé de 11 000 à 20 600 NGN (mars 2023) — https://nairametrics.com/2023/03/17/catfish-farmers-are-leaving-trade-due-to-increased-cost-of-feed-amid-cash-scarcity — 2026-12-09 |
| Aliment et abandon | Sac de 15 kg à Lagos : 18 000 NGN (2023) puis 36 000 NGN (2024). La hausse « has led many to give up the business » — https://businessday.ng/?p=858525 — 2026-12-09. Fermetures en série en avril 2024 — https://www.pressreader.com/nigeria/the-guardian-nigeria/20240401/281865828483198 — 2026-12-09 |
| Mortalité | « Not having enough feed results in increased mortality on the farms » (Kemi Egbucha) — URL Nairametrics ci-dessus — 2026-12-09 |
| Ruptures d'approvisionnement | Livraisons d'aliment « delayed for up to a month which in turn results in losses » — URL Nairametrics — 2026-12-09 |
| Vente à perte | « we do not break even but we still have a little margin of profit » — URL Nairametrics — 2026-12-09 |
| Ignorance de la rentabilité | « I don't know whether someone stole from the pond » ; « I was shocked to make less than N155, 000 » (Uche Ebuka). Des nouveaux venus « didn't come back after first harvest » — https://dailytrust.com/?p=905586 (Daily Trust, 7 fév. 2021) — 2026-12-09 |
| Ignorance de la rentabilité | FISH4ACP : les éleveurs « lack data for informed production decisions ». La productivité varie fortement — URL FISH4ACP juin 2026 — 2026-12-09 |
| Coûts sous-estimés | Forum Nairaland : un budget d'environ 400 NGN d'aliment par poisson, puis « above #550/fish » une fois l'électricité, la main-d'œuvre et les médicaments comptés (2018, anecdotique) — https://www.nairaland.com/8266651 — 2026-12-09 |
| Vols | Le vol a fait fermer beaucoup de petits éleveurs installés hors de chez eux (Daily Trust). Le grand producteur St Mosco a « about eight security people » et subit « still… theft » — https://dailytrust.com/?p=1037905 ; https://thefishsite.com/articles/southeast-nigerias-catfish-king-moses-njoku-uwa-st-mosco-feednation — 2026-12-09. Arrestations pour un vol de 750 000 NGN de poisson (Niger State) — https://guardian.ng/?p=2677783 — 2026-12-09 |
| Ventes à crédit | « 40 percent of respondents faced the risk of buyers who buy on credit and refused to pay » (mareyeurs, Adamawa, 2021) — https://was.org/Magazine/2021/01/62/ — 2026-12-09 |
| Pouvoir des intermédiaires | Les éleveurs « fall prey to fishmongers who pay them low prices » faute de crédit — https://thefishsite.com/articles/catfish-farmers-seek-to-break-mongers-monopoly — 2026-12-09 |
| Cameroun : dilemme de l'aliment | « les pisciculteurs sont confrontés à un dilemme : utiliser des aliments coûteux… ou… bon marché » — JICA p. 2-16 — 2026-12-09 |
| Finance | « finance is a major hindrance to meeting the demand » (K. Odoemenam) — URL thefishsite Odoemenam — 2026-12-09 |
| Tenue de registres | Selon des praticiens, beaucoup d'éleveurs trouvent les registres fastidieux ou ne savent pas quoi noter ni comment l'interpréter (LinkedIn, opinion non chiffrée) — https://ng.linkedin.com/in/bigchi — 2026-12-09 |
| Reddit r/aquaculture | Aucun fil pertinent remonté par la recherche. **Non couvert.** |

---

## 7. Angles innovants déjà tentés

| Angle | Ce qui a été tenté — résultat — URL — date |
|---|---|
| **Crédit intrant fondé sur les données** | eFishery « Kabayan » : plus de 11 M USD prêtés à plus de 6 000 éleveurs (juil. 2024), scoring à partir des données du nourrisseur — https://500.co/content/daily-markup-1103-efishery-provided-us11m-in-financing-to-help-6000-fish-farmers-across-indonesia-like-pak-joni-scale-their-business — 2026-12-09. AquaRech : aliment à crédit 90 jours remboursé en poisson, prêts Equity Bank garantis — URL TechnoServe 2026 — 2026-12-09. **Fonctionne à petite échelle, mais demande du capital et une discipline comptable.** |
| **IoT bas coût** | eFeeder d'eFishery : 400 à 700 USD l'unité, location de 40 à 100 USD/mois (2015). AquaRech : capteur de température avec app à moins de 50 USD/an. Aquamet : sonde solaire avec SMS, 145 fermes — URLs plus haut — 2026-12-09. **Adoption faible en Afrique hors subvention. Pour 300 poissons en bacs, une sonde est disproportionnée** (**HYPOTHÈSE**). |
| **Marketplace acheteurs-éleveurs** | AquaRech (agrégation, avis positifs), AquaAgri Link (Cameroun), Aquaconnect, « Fished Up » (Agrihack 2016, 5 000 USD, sans trace d'activité depuis) — https://bulletin.iita.org/?p=1176 — 2026-12-09. **Résultat mitigé. La marketplace pure peine sans logistique du poisson vivant.** |
| **Comptage par photo (IA)** | Seul produit trouvé : Bayline, qui compte des larves de crevette sur iPhone avec plus de 95 % de précision annoncée, gratuit avec achats intégrés. Aucune app de comptage d'alevins de silure n'a été trouvée — https://apps.apple.com/us/app/fish-identifier-ai-scan-learn/id6751507780 (résultats de recherche) — 2026-12-09. **Il y a une place, mais c'est techniquement risqué.** |
| **Poids par photo** | Recherche académique uniquement : YOLOv8 sur tilapia (Égypte) avec 94 % de précision et une app mobile en open source. Alevins de tilapia (Brésil) : R² = 0,99 et erreur absolue moyenne de 1,57 g — https://arxiv.org/abs/2409.08695v1 ; https://mdpi.com/2410-3888/10/8/371 — 2026-12-09. **Aucun produit commercial pour le silure.** |
| **Conseil IA / maladies** | Aquaconnect (FarmMOJO) a fini par pivoter vers la vente de produits (« Dr.Grow »). Le conseil a servi de canal vers la vente d'intrants — https://play.google.com/store/apps/details?id=org.cari.farm_mojo — 2026-12-09 |
| **eFishery : leçons de l'échec** | Revenu sur 9 mois (jusqu'à sept. 2024) d'environ 157 M USD réels contre 752 M USD annoncés. Double comptabilité. **24 000** nourrisseurs réels contre **plus de 400 000** annoncés. 314 M USD levés. Le PDG a été limogé en décembre 2024 — https://www.scmp.com/news/asia/southeast-asia/article/3295771/indonesias-us14-billion-fish-start-faked-most-sales-report-claims ; https://en.wikipedia.org/wiki/EFishery ; https://www.dealstreetasia.com/stories/efishery-police-investigation-431929 — 2026-12-09. **Leçons : l'IoT ne s'est pas diffusé aussi vite qu'annoncé, et le modèle intrants et crédit a des marges minces. Les investisseurs aquacoles (ex. Aqua-Spark) sont désormais plus prudents** — https://impactalpha.com/aqua-sparks-founders-on-lessons-learned-and-the-path-forward-after-efishery-scandal/ — 2026-12-09 |

---

## 8. Écarts exploitables

1. **Pas d'app en français pour la pisciculture africaine.** Toutes les apps trouvées sont en EN, ID ou langues indiennes. Le Cameroun, la Côte d'Ivoire, le Bénin, la RDC et le Sénégal sont **un marché francophone vierge**. Sourcé par l'absence dans le Play Store NG et la recherche Cameroun ; à confirmer sur la vitrine CM.
2. **Pas d'app « silure en bacs hors-sol »**, alors que c'est le système dominant des micro-fermes du Nord-Ouest camerounais (JICA). Fonctions métier à prévoir : tri et calibrage, mortalité et cannibalisme, vente au kg ou à la pièce, vivant ou fumé. Spécificité **HYPOTHÈSE** à valider avec la cliente.
3. **Finances, ventes et factures absentes** des outils aquacoles. Ces outils suivent la production (Farm360, aquaManager, JALA). Le gestionnaire de PME (Kippa, Bumpa) ne connaît pas l'élevage. **Le croisement « marge par bac, créances clients, facture WhatsApp » n'existe pas.** Il répond directement aux douleurs sourcées : ignorance de la rentabilité, 40 % d'impayés, intermédiaires.
4. **Hors ligne d'abord avec export local** pour rassurer après Kippa (perte de données) et pour les zones mal couvertes. Seules quelques apps sans traction le font (Fish Farm Pro, Aqua Farm Tracker).
5. **Saisie en 1 à 2 gestes**, pour éviter les « too many clicks » reprochés à Bivatec. Exemple : « nourri ce matin, même ration », mortalité en un tap.
6. **Prix local et mobile money** (MTN MoMo, Orange Money : 30,9 M de comptes au Cameroun) au lieu d'abonnements en USD (Farmable à 400 USD/an, Farmbrite à 29 USD/mois). Viser un palier gratuit pour les micro-fermes et un palier payant de l'ordre de **1 000 à 3 000 FCFA/mois**, ou **2 000 à 5 000 NGN/mois**. **HYPOTHÈSE** calée sur la WTP kényane d'environ 0,6 à 1 USD et sur Bumpa (5 000 NGN).
7. **Un journal anti-vol et de comptage**, pour réconcilier les stocks de poissons attendus et constatés. Il répond à « I don't know whether someone stole from the pond ». Faible coût technique, douleur sourcée.
8. **Un canal B2B2C** via les vendeurs d'aliment, les écloseries, les programmes (PD-CVEP, PEA-Jeunes, JICA) et les clusters FISH4ACP. Ils ont un intérêt à des données fiables : FISH4ACP a investi 94 000 USD dans la décision fondée sur les données, avec un ratio bénéfice/coût de 1,54. **Les bailleurs peuvent payer la licence à la place de l'éleveur.**
9. **Plus tard : un dossier de crédit ou de subvention exportable** (historique de production et de ventes en PDF). C'est la version sobre de Kabayan et d'AquaFedha, sans porter le risque de crédit, et tirée de la leçon eFishery.
10. **Le multi-élevage comme relais de croissance** (volaille, porc) pour dépasser le plafond d'environ 0,4 à 0,8 M USD d'ARR du pur piscicole. Bivatec montre la voie : 100K+ en volaille contre une app poisson marginale. **HYPOTHÈSE** stratégique.

**Risques principaux :**
- Faible disposition à payer : la moitié des agriculteurs kényans ne paient à aucun prix.
- Marché réellement adressable étroit hors Nigeria.
- Données nationales contradictoires : écarts de 1 à 3 entre MINEPIA et FAO, de 165 000 t à 1 Mt au Nigeria.
- L'IA photo (comptage et poids) relève encore de la recherche pour le silure.

---

## 9. Liste des sources distinctes (52)

1. https://www.fao.org/fish4acp/where-we-work/nigeria/en
2. https://www.fao.org/fish4acp/media-hub/news/news-detail/report-shows-how-targeted-investment-can-transform-nigeria-s-key-catfish-aquaculture-sector/en
3. https://www.fao.org/fishery/facp/nga/en
4. https://opinvisindi.is/bitstreams/da5379b1-3d85-4c4f-b6a6-4eb7cc57722e/download
5. https://agris.fao.org/search/en/records/65de5e417c7033e84beabaee
6. https://openjicareport.jica.go.jp/pdf/12375861.pdf
7. https://leconomie.info/article/cooperation-le-japon-accompagne-le-cameroun-dans-le-developpement-de-la-pisciculture
8. https://fr.allafrica.com/stories/202509030513.html
9. https://cameroon-tribune.cm/articles/11245/en/infrastructures-financements-intrants-etc.-choses-ameliorer
10. https://kefs.go.ke/sites/default/files/2024-09/FISHERIES%20ANNUAL%20STATISTICS%202023_.pdf (inaccessible, extraits)
11. https://www.monitor.co.ug/uganda/news/national/inside-move-to-revamp-uganda-fishing-sector-5635396
12. https://www.fao.org/fishery/facp/gha/en
13. https://www.fao.org/newsroom/story/meeting-demand-for-tasty-tilapia-in-c%C3%B4te-divoire/en
14. https://www.fao.org/3/cd0683en/online/sofia/2024/aquaculture-production.html
15. https://www.globalseafood.org/advocate/data-collection-app-provides-cloud-coverage/
16. https://www.innovasea.com/aquaculture-intelligence/farm-management-software
17. https://thefishsite.com/articles/a-digital-upgrade-for-africas-leading-tilapia-producer
18. https://www.scmp.com/news/asia/southeast-asia/article/3295771/indonesias-us14-billion-fish-start-faked-most-sales-report-claims
19. https://en.wikipedia.org/wiki/EFishery
20. https://e27.co/inside-indonesian-fishtech-startup-efisherys-two-year-plan-20150928/
21. https://500.co/content/daily-markup-1103-efishery-provided-us11m-in-financing-to-help-6000-fish-farmers-across-indonesia-like-pak-joni-scale-their-business
22. https://impactalpha.com/aqua-sparks-founders-on-lessons-learned-and-the-path-forward-after-efishery-scandal/
23. https://inc42.com/startups/aquaconnect-shrimp-farmers-app
24. https://play.google.com/store/apps/details?id=org.cari.farm_mojo
25. https://play.google.com/store/apps/details?id=com.aquarech.farmerapp
26. https://www.globalseafood.org/advocate/kenyan-entrepreneur-aims-to-set-fish-farmers-up-for-success/
27. https://www.technoserve.org/wp-content/uploads/2026/03/Aquarech-Case-Study-Innovative-Financing.pdf
28. https://play.google.com/store/apps/details?id=com.asif.aquafarm
29. https://appgoblin.info/apps/com.bivatec.fish_manager
30. https://play.google.com/store/apps/details?id=com.bivatec.poultry_farmers_app
31. https://play.google.com/store/apps/details?id=tech.jala.android
32. https://play.google.com/store/apps/details?id=tech.farmable.farmable
33. https://play.google.com/store/search?q=fish%20farm%20management&c=apps&hl=en&gl=NG
34. https://techcabal.com/2025/12/05/7-african-startups-advancing-aquaculture-analytics-and-access-to-finance/
35. https://www.newsghana.com.gh/ghanas-aquamet-technologies-pioneers-smart-aquaculture-solutions/
36. https://www.capterra.com/p/136765/Farmbrite/pricing/
37. https://techcabal.com/2024/02/23/kippa-users-left-in-the-dark/ (403, extraits)
38. https://techcrunch.com/2022/01/25/ghanas-oze-gets-3m-to-scale-its-digital-recordkeeping-and-embedded-finance-products
39. https://getbumpa.com/pricing
40. https://basis.ucdavis.edu/sites/g/files/dgvnsk466/files/2024-01/MRR%20Evidence%20Insight%202024-01_Kenya%20Willingness%20to%20Pay.pdf
41. https://trademarkafrica.com/project/ishamba
42. https://www.gsma.com/solutions-and-impact/connectivity-for-good/mobile-for-development/programme/agritech/reflections-on-the-mfarmer-initiative-pricing-agri-vas-services-for-a-low-income-market/
43. https://africtelegraph.com/blog/mobile-money-le-cameroun-pese-65-des-comptes-de-la-cemac-en-2024/
44. https://cameroon.un.org/en/node/98733
45. https://thefishsite.com/articles/nigerias-catfish-farmers-celebrate-unity-but-consider-new-species
46. https://thefishsite.com/articles/kenneth-odoemenam-nigerias-catfish-farming-youtube-sensation
47. https://nairametrics.com/2023/03/17/catfish-farmers-are-leaving-trade-due-to-increased-cost-of-feed-amid-cash-scarcity
48. https://businessday.ng/?p=858525
49. https://dailytrust.com/?p=905586
50. https://was.org/Magazine/2021/01/62/
51. https://arxiv.org/abs/2409.08695v1
52. https://vc4a.com/ventures/aquaagri-link/

## 10. Trous à combler (prochaine passe)

- Vitrine Play Store **Cameroun** (`gl=CM`) en français : vérifier qu'aucune app francophone n'existe.
- Taille réelle des groupes Facebook et WhatsApp de pisciculture au Cameroun et au Nigeria (recherche manuelle).
- Prix de l'aliment flottant (sac de 15 kg) à Yaoundé et Douala en 2026, en FCFA.
- AgriPME : existe-t-il un guichet pisciculture ?
- Chiffres pour le Bénin et la RDC.
- Entretien avec la cliente : système hors-sol, ventes à crédit, vols, outils actuels (cahier ou WhatsApp ?), disposition à payer.
