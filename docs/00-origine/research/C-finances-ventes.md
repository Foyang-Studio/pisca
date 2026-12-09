# C. Finances, ventes, facturation et paiements : le « comptable virtuel » du pisciculteur de clarias

Recherche du 2026-12-09, rédigée du point de vue d'un contrôleur de gestion spécialisé dans les petites exploitations agricoles africaines.
Cas pilote : Audrey Aqua Fish (Cameroun), 300 silures (*Clarias gariepinus*) en bacs hors-sol, premières ventes en cours.

**Conventions**
- Chaque fait sourcé suit le format `fait — chiffre ou citation — URL — date de consultation (2026-12-09)`.
- **HYPOTHÈSE (confiance haute / moyenne / basse)** signale ce qui n'est pas sourcé : choix de modélisation ou déduction.
- Les montants sont en FCFA (XAF). Dans l'app, la devise, le pays et les taux doivent être des paramètres.
- Une mention « extrait moteur » signale un chiffre lu dans un extrait de résultat de recherche, quand la page n'a pas pu être ouverte ou n'existe plus. Il est à revérifier avant usage public.

---

## 0. Ce qu'il faut retenir (pour le produit)

1. **L'aliment fait la rentabilité.** Il pèse **69 à 75 %** du coût complet dans nos comptes types, ce qui rejoint les 60-70 % des coûts variables relevés par la FAO et les 79-84 % mesurés au Nigeria. L'indicateur que l'app doit suivre en priorité est le **coût d'aliment par kg produit**, soit l'IC multiplié par le prix de l'aliment au kg.
2. **Aux prix courants, la marge est mince.** Avec un poisson vendu 2 300 F/kg, un aliment à 1 300 F/kg et un IC de 1,3, on est à peu près à l'équilibre. Avec un poisson à 2 000 F/kg, on perd de l'argent à toutes les tailles. Pour dégager une marge, il faut un **IC proche de 1,1-1,2, un aliment acheté moins cher et une vente au détail ou par circuit court à 2 500 F/kg ou plus**.
3. **La trésorerie se creuse pendant 6 mois.** Pour 300 poissons, environ **410 000 F** sortent avant la première vente, dont 70 % pendant les mois 4 à 6. Le besoin d'argent arrive donc tard, au moment où l'éleveur est le moins préparé.
4. **Fiscalité :** depuis la LF 2025, l'**IGS** remplace l'impôt libératoire et le régime simplifié en dessous de 50 M F de chiffre d'affaires. L'IGS est forfaitaire par classe de chiffre d'affaires et vaut paiement de la TVA. La facturation électronique « temps réel » prévue par la LF 2026 vise d'abord le régime réel. L'app doit produire des reçus propres et numérotés, sans prétendre être un dispositif « homologué DGI » tant que l'agrément n'existe pas.
5. **Paiements :** la vente se fait en cash et en Mobile Money (MTN MoMo, Orange Money). Pour la V1, il suffit de **saisir le mode de paiement et la référence de transaction**. L'encaissement par API (MoMo Collections, OM Web Payment, ou un agrégateur entre 1,5 et 3,5 %) peut attendre la V2.

---

## 1. Économie d'un élevage de clarias (Cameroun, Afrique de l'Ouest)

### 1.1 Faits sourcés

**Prix de vente du poisson**
- Silure vivant vendu par un producteur de Douala — « 2000 frs/kg », dégressif à 1 850 F à partir de 20 kg — https://www.espaceagro.com/silure-vivant/exp-silure-vivant.html — 2026-12-09
- Silure à Yaoundé, prix d'annonces — de 2 000 F/kg « à l'étang » à 2 500 F/kg avec livraison dès 10 kg ; un lot à 2 200 F/kg en novembre 2025 — https://www.espaceagro.com/producteur-silure-yaounde/exp-producteur-silure-yaounde.html — 2026-12-09
- Écart entre gros et détail — « 2300 prix de détail 2000 prix de gros (à partir de 100kg) » — https://www.espaceagro.com/silure/exp-silure.html — 2026-12-09
- Silure fumé (annonce sans date) — 9 000 F/kg en gros à partir d'une tonne, 10 000 F/kg au détail ; même annonceur : frais à 2 000 en gros et 2 200 au détail — https://www.espaceagro.com/poissons/vente-poissons-bchat-b-frais-e_i701663.html — 2026-12-09 (extrait moteur)
- Prix du silure frais à Yaoundé selon un business plan — 2 300 F/kg ; les braiseurs revendent le poisson braisé à 4 000 F — https://www.develop-group.net/2021/08/18/business-plan-pisciculture/ — 2026-12-09
- Témoignage d'un pisciculteur hors-sol camerounais — environ 1 000 silures, vendus 2 700 F/kg, croissance d'environ 6 mois — https://agripreneursdafrique.com/article/cameroun-un-passionne-de-la-pisciculture-hors-sol — 2026-12-09 (extrait moteur, article non daté)
- Contexte 2026 — pénurie de poisson importé congelé, hausse de 4,6 % entre avril et mai 2026, tensions annoncées jusqu'en mars 2027 — https://www.koaci.com/article/2026/11/05/cameroun/societe/cameroun-fetes-de-fin-dannee-sans-poisson-congelcam-alerte-mbarga-atangana-recadre-et-redistribue-les-quotas_202304.html — 2026-12-09 (extrait moteur)
- Importations de poisson du Cameroun en 2025 — 267 601 t, environ 231 milliards F — https://afrique.le360.ma/economie/cameroun-alternative-a-la-penurie-de-poisson-lelevage-familial-nest-pas-du-menu-fretin_QQRKGYVD5RC3FKHEXMKUNWAUPM/ — 2026-12-09

**Intrants**
- Alevins de silure de l'écloserie Aquafarm (Mfou) — 60 F l'unité (5 g), 80 F (10 g), livraison en sus — https://aquafarmcameroun.cm/alevins.html — 2026-12-09
- Prix de l'aliment déduit d'un appel d'offres public 2024-2025 (CDPM/PULCCA) — 10 755 sacs de 15 kg en 2, 3 et 4 mm pour un coût prévisionnel HT de 244 590 030 F, soit **environ 22 740 F le sac de 15 kg et 1 516 F/kg HT**, livraison comprise dans les délégations MINEPIA de l'Est, de l'Extrême-Nord et de l'Adamaoua — https://pridesoft.armp.cm/_lib/file/doc/0903/2024/11/25/CDPM/DAO%20PULCCA%20ALIMENTS.pdf — 2026-12-09
- Aliment dans deux comptes prévisionnels camerounais — « 20 000 » F le sac (taille du sac non précisée) — https://www.develop-group.net/2023/08/03/rentabilite-de-laquaculture-urbaine/ — 2026-12-09
- Aliment local pour silure à Yaoundé (petite annonce d'environ 2 ans, retirée depuis) — sac de 15 kg à 10 000 F (environ 667 F/kg), sac de 1 kg à 1 000 F — https://cm.loozap.com/ads/aliment-local-de-poisson-silure-yaounde-cameroun/12777233.html — 2026-12-09 (extrait moteur)
- Provende importée au Sud-Bénin — 765 F/kg en moyenne, contre 360 F/kg pour l'aliment autoproduit — https://www.researchgate.net/publication/311965354 — 2026-12-09 (extrait moteur)

**Technique et poids de l'aliment**
- Croissance et IC (revue FAO de Hecht) — « grown from 1 g to 800 g in seven months » à 26-28 °C ; IC de 1,2 atteignable de 25 à 800 g — https://www.fao.org/fi/static-media/FI/CDrom/T583/root/17.pdf — 2026-12-09
- Élevage intensif en bacs (même revue) — de 12 g à 850 g en environ 154 jours, avec un IC de 1,1 à 1,6 ; empoissonnement de 150 à 400 poissons/m³ ; 107 à 385 kg/m³ par cycle de 6 mois ; 5 à 6 repas par jour ; pesée d'un échantillon chaque semaine ou tous les 10 jours — même URL — 2026-12-09
- Poids de l'aliment dans les coûts (même revue, citant Isyagi et al., Ouganda) — « Feed costs make up approximately 60-70 percent of variable costs » ; on prévoit 10 % de mortalité en grossissement — même URL — 2026-12-09
- Nigeria — l'aliment représente 79,18 % du coût opérationnel (Ibadan) et 84 % du coût total (Lagos) ; les fermes de moins de 5 t/an sont le plus souvent non rentables — https://ageconsearch.umn.edu/record/230365/files/P6-p57-65.pdf — 2026-12-09 (extrait moteur ; page en 403 à l'ouverture)
- Rendement en bacs hors-sol au Cameroun — « entre 50 kg et 80 kg par mètre cube » ; cycle de 4 mois ; eau renouvelée à 100 % chaque jour — https://www.develop-group.net/2023/08/03/rentabilite-de-laquaculture-urbaine/ — 2026-12-09

**Comptes publiés et contraintes**
- Compte prévisionnel camerounais pour 2 800 alevins — alevins 280 000 ; aliment 38 sacs × 20 000 = 760 000 ; électricité 35 000 ; transport 12 000 ; prophylaxie 50 000 ; main-d'œuvre 4 × 25 000 ; amortissement 65 125 ; imprévus 10 000 ; total 1 312 125 F ; chiffre d'affaires 950 kg × 1 800 = 1 710 000 ; bénéfice brut 397 875 F — même URL — 2026-12-09
- Business plan de Yaoundé (5 bacs, 21 m³) — bacs 740 000 F la première année (environ 35 000 F/m³) ; charges annuelles 2 864 250 F, dont aliment 1 680 000 (59 %) et alevins 600 000 ; chiffre d'affaires 4 000 000 F. Ce document contient une incohérence : 1 000 kg × 2 000 affichés contre 4 M de chiffre d'affaires — https://www.develop-group.net/2021/08/18/business-plan-pisciculture/ — 2026-12-09
- Contrainte de capital (Bafoussam) — le grossissement « dure près de 6 mois avant la commercialisation », et l'activité « nécessite un gros capital financier » — https://revues.acaref.net/wp-content/uploads/sites/3/2024/05/8-Jacquette-Hortance-NGOU-DJOU.pdf — 2026-12-09

**Lecture critique.** Les deux comptes de DEVELOP GROUP donnent un coût d'aliment d'environ 800 à 840 F par kg de poisson vendu. Si le sac fait 15 kg, cela suppose un IC inférieur à 0,7, ce qui est irréaliste. Si le sac fait 25 kg, l'IC est d'environ 1,05, ce qui reste optimiste. Ces documents de vulgarisation **surestiment probablement la marge**. Nos comptes ci-dessous sont plus prudents.

### 1.2 Hypothèses du compte d'exploitation type (un cycle d'environ 6 mois)

| Paramètre | Valeur retenue | Base |
|---|---|---|
| Alevin | 80 F (10 g) + transport | Aquafarm (sourcé) |
| Survie | 90 % | FAO, 10 % de mortalité prévue (sourcé) ; HYPOTHÈSE pour des bacs tenus par un débutant (confiance moyenne) |
| Poids de vente | 0,8 kg | FAO, 800 g en 6-7 mois (sourcé) |
| IC (kg d'aliment / kg de gain) | 1,3 | Milieu de la fourchette FAO 1,1-1,6 en bacs. HYPOTHÈSE (moyenne) |
| Prix de l'aliment extrudé | 1 300 F/kg (≈ 19 500 F le sac de 15 kg) | Entre « 20 000 F/sac » et l'appel d'offres CDPM à 1 516 F/kg livré. HYPOTHÈSE (moyenne) |
| Prix de vente | 2 300 F/kg | Yaoundé (sourcé), milieu des annonces |
| Bacs | 35 000 F/m³ ; 60 kg de poisson/m³ en fin de cycle | develop-group (sourcé) |
| Équipement (pompe, tuyaux, balance, épuisettes, groupe ou forage pour 5 000) | 100 000 / 250 000 / 1 500 000 F | HYPOTHÈSE (basse) |
| Amortissement | 6 cycles (3 ans, 2 cycles par an) | HYPOTHÈSE (moyenne) |
| Électricité et pompage | 3 000 / 6 000 / 25 000 F par mois | Repère develop-group : 8 750 F/mois pour 2 800 poissons. HYPOTHÈSE (basse) |
| Prophylaxie | 18 F par poisson | 50 000 F / 2 800 poissons chez develop-group |
| Main-d'œuvre | 0 (familiale) / 25 000 F par mois / 80 000 F par mois | develop-group : 25 000 F/mois. HYPOTHÈSE pour 5 000 poissons |
| Transport des ventes | 10 000 / 30 000 / 120 000 F | HYPOTHÈSE (basse) |
| Divers et imprévus | 3 % | HYPOTHÈSE |
| IGS | Barème par classe, calculé sur 2 cycles par an puis divisé par 2 | lefisk.cm (sourcé, voir §4) |

Formules :
- kg vendus = N × survie × 0,8
- kg d'aliment = (kg vendus − N × 0,01) × IC
- volume des bacs = kg vendus / 60

### 1.3 Compte d'exploitation type, scénario de base (IC 1,3 ; aliment 1 300 F/kg ; vente 2 300 F/kg)

| Poste (FCFA) | 300 poissons | 1 000 poissons | 5 000 poissons |
|---|---:|---:|---:|
| Poissons vendus (kg) | 216 | 720 | 3 600 |
| Aliment (kg / sacs de 15 kg) | 277 kg / 19 sacs | 923 kg / 62 sacs | 4 615 kg / 308 sacs |
| **Chiffre d'affaires** | **496 800** | **1 656 000** | **8 280 000** |
| Alevins + transport | 29 000 | 90 000 | 425 000 |
| **Aliment** | **359 970** | **1 199 900** | **5 999 500** |
| Électricité et eau (6 mois) | 18 000 | 36 000 | 150 000 |
| Prophylaxie et médicaments | 5 000 | 18 000 | 90 000 |
| Main-d'œuvre salariée | 0 | 150 000 | 480 000 |
| Transport et livraison des ventes | 10 000 | 30 000 | 120 000 |
| Amortissement (bacs + équipement) | 37 667 (invest. 226 000) | 111 667 (invest. 670 000) | 600 000 (invest. 3 600 000) |
| Divers 3 % | 13 789 | 49 067 | 235 935 |
| IGS (quote-part du cycle) | 10 000 | 62 500 | 350 000 |
| **Total des charges** | **483 426** | **1 747 134** | **8 450 435** |
| **Résultat du cycle** | **+13 374** | **−91 134** | **−170 435** |
| Part de l'aliment dans le coût | 74,5 % | 68,7 % | 71,0 % |
| **Coût de revient / kg** | **2 238** | **2 427** | **2 347** |
| Coût d'aliment / kg produit (IC × prix) | 1 690 | 1 690 | 1 690 |
| Point mort en kg (charges fixes / marge sur coût variable par kg) | 176 kg sur 216 | 933 kg sur 720 | 3 932 kg sur 3 600 |
| Volume de bacs | 3,6 m³ | 12 m³ | 60 m³ |

Lecture :
- **300 poissons.** Le cycle est juste à l'équilibre. Les +13 000 F rémunèrent le travail de l'exploitante, qui n'est pas payé, à peu près rien.
- **1 000 et 5 000 poissons.** La main-d'œuvre salariée, l'amortissement et l'IGS font basculer le résultat en perte au prix de 2 300 F. **Grandir ne suffit pas.** Il faut d'abord améliorer l'IC, le prix d'achat de l'aliment et le prix de vente.

### 1.4 Scénario « bien géré » (IC 1,15 ; aliment 1 200 F/kg acheté en gros ; vente 2 500 F/kg en circuit court)

| | 300 | 1 000 | 5 000 |
|---|---:|---:|---:|
| Chiffre d'affaires | 540 000 | 1 800 000 | 9 000 000 |
| Total des charges | 425 415 | 1 520 431 | 7 316 920 |
| **Résultat du cycle** | **+114 585** | **+279 569** | **+1 683 080** |
| Coût de revient / kg | 1 970 | 2 112 | 2 032 |
| Marge nette / chiffre d'affaires | 21 % | 16 % | 19 % |

### 1.5 Sensibilité, cas des 300 poissons (résultat du cycle en F)

| IC \ prix de l'aliment | 700 | 1 000 | 1 300 | 1 600 |
|---|---:|---:|---:|---:|
| 1,1 | +215 213 | +142 814 | +70 416 | −1 983 |
| 1,3 | +184 498 | +98 936 | +13 374 | −72 188 |
| 1,6 | +138 427 | +33 119 | −72 188 | −177 495 |
| 2,0 | +76 997 | −54 637 | −186 271 | −317 905 |

Effet du prix de vente sur le scénario de base (résultat / marge nette) :

| Prix de vente | 300 | 1 000 | 5 000 |
|---|---|---|---|
| 2 000 F/kg | −51 426 (−11 %) | −282 134 (−16 %) | −1 150 435 (−14 %) |
| 2 500 F/kg | +46 574 (+9 %) | +52 866 (+3 %) | +549 565 (+7 %) |
| 2 800 F/kg | +111 374 (+23 %) | +268 866 (+15 %) | +1 479 565 (+17 %) |

Une survie de 70 % au lieu de 90 % fait monter le coût de revient de 2 238 à 2 352 F/kg pour 300 poissons, et de 2 347 à 2 456 F/kg pour 5 000.

**Seuil de rentabilité à retenir (HYPOTHÈSE dérivée, confiance moyenne).** En petite exploitation, il faut un coût d'aliment par kg produit inférieur à environ 70 % du prix de vente au kg pour que le cycle couvre ses coûts.

### 1.6 Trésorerie sur le cycle, scénario de base (cumul des sorties, investissement exclu)

| Fin du mois | 0 | 1 | 2 | 3 | 4 | 5 | 6 | Après la vente |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| 300 poissons | −29 000 | −47 705 | −85 508 | −146 210 | −228 543 | −321 947 | −411 970 | +74 830 |
| 1 000 poissons | −90 000 | −173 573 | −320 803 | −544 365 | −840 033 | −1 172 600 | −1 493 900 | +132 100 |
| 5 000 poissons | −425 000 | −792 867 | −1 479 017 | −2 546 825 | −3 975 167 | −5 588 000 | −7 144 500 | +1 015 500 |

Sacs d'aliment de 15 kg consommés par mois pour 300 poissons : 0,8 → 1,7 → 2,9 → 4,0 → 4,6 → 4,4. **Plus de 70 % de l'aliment part pendant les mois 4 à 6.** La courbe de poids retenue est 10 → 40 → 110 → 230 → 400 → 600 → 800 g (HYPOTHÈSE, moyenne, calée sur les 7 mois de la FAO).

---

## 2. Indicateurs de gestion propres à la pisciculture

| Indicateur | Calcul | Seuil ou repère | Comment le dire à un non-comptable |
|---|---|---|---|
| **Coût de revient au kg** | Total des charges du cycle / kg vendus | Doit rester sous le prix de vente ; repère base 2 240-2 430 F | « Chaque kg vendu t'a coûté X F. » |
| **IC (indice de consommation)** | kg d'aliment distribués / (biomasse finale − biomasse initiale) | 1,1-1,6 en bacs, 1,2 atteignable (FAO) | « Il t'a fallu X kg d'aliment pour faire 1 kg de poisson. » |
| **Coût d'aliment par kg produit (IC économique)** | IC × prix de l'aliment au kg | < 70 % du prix de vente (HYPOTHÈSE) | « Rien que l'aliment coûte X F par kg ; tu vends Y F. » |
| **Marge par cycle** | Chiffre d'affaires − charges du cycle (y compris l'amortissement) | > 0 et ≥ rémunération voulue | « Ce lot t'a laissé X F. » |
| **Marge par poisson** | Marge / poissons vendus | — | « Chaque poisson t'a rapporté X F. » |
| **Rendement par m³** | kg récoltés / m³ de bacs | 50-80 kg/m³ (Cameroun), jusqu'à 385 kg/m³ en intensif bien conduit (FAO) | « Ton bac de 1 m³ a produit X kg. » |
| **Survie** | Poissons vendus ou en stock / alevins | ≥ 90 % (FAO : 10 % de mortalité prévue) | « Sur 100 alevins, X sont arrivés à la vente. » |
| **Point mort (kg)** | Charges fixes / (prix − coût variable par kg) | — | « À partir du Xe kg vendu, tu gagnes de l'argent. » |
| **Prix plancher** | Coût de revient au kg (+ marge voulue) | — | « Ne vends pas sous X F le kg. » |
| **Besoin de trésorerie du cycle** | Somme des sorties prévues jusqu'à la première vente | ≈ 410 000 F pour 300 poissons (§1.6) | « Garde X F de côté pour finir ce lot. » |
| **Mois d'aliment en stock** | Stock d'aliment (kg) / consommation prévue du mois | ≥ 1 mois | « Tu as de l'aliment pour X jours. » |
| **Créances clients** | Ventes à crédit non encore encaissées | ≤ 10-15 % du chiffre d'affaires du mois (HYPOTHÈSE) | « On te doit X F, dont Y F depuis plus de 7 jours. » |

**Présentation pour un non-comptable** (HYPOTHÈSE de design, confiance moyenne) :
- **Trois chiffres en haut :** « Dans la caisse », « On me doit », « Ce lot m'a coûté par kg ».
- **Une jauge par lot :** la jauge compare le coût de revient prévu au prix de vente et passe au vert, à l'orange ou au rouge.
- **Les unités du terrain :** sacs, bacs, poissons, kg. Le vocabulaire est celui du métier : « lot », « bac », « sac », « vente », « dette ».

---

## 3. Ventes

### 3.1 Faits sourcés
- Canaux à Bafoussam, enquête 2023 auprès de 42 pisciculteurs et commerçants — circuit direct, sans intermédiaire, pour **56,7 %** ; un intermédiaire pour 2,3 % ; circuits longs (grossistes, semi-grossistes, détaillants) pour les gros producteurs, dont 30 % ont 5 à 10 intermédiaires — https://revues.acaref.net/wp-content/uploads/sites/3/2024/05/8-Jacquette-Hortance-NGOU-DJOU.pdf — 2026-12-09
- Clients (même étude) — ménages 42 %, restaurants 29 % (39 % sur le graphique), grossistes 10 %, hôtels 9 % ; « les premiers clients des producteurs sont les voisins » — même URL — 2026-12-09
- Communication (même étude) — **80 %** des vendeurs utilisent le téléphone (Facebook, WhatsApp, Messenger, appels) contre 20 % le bouche-à-oreille ; « Le pisciculteur détient un carnet comportant l'adresse et la quantité sollicitée par chaque consommateur » — même URL — 2026-12-09
- Pesée et commande (même étude) — après la commande, le producteur « utilise une balance pour peser la quantité de poisson » puis livre ; les braiseries de Yaoundé commandent par téléphone — même URL — 2026-12-09
- Volumes (même étude) — 42 % des producteurs vendent plus de 40 kg par jour, 15 % moins de 10 kg — même URL — 2026-12-09
- Braise (même étude) — la majorité vend à des spécialistes de la braise ; le silure braisé est encore peu répandu face au tilapia et à la carpe, et le poisson d'eau douce coûte plus cher que le congelé — même URL — 2026-12-09
- Débouchés événementiels — « Nous sommes à l'Ouest où il y a les évènements tous les weekends » (chef de centre MINEPIA) — même URL — 2026-12-09
- Braiseurs comme clients principaux (business plan de Yaoundé) — 35 « vendeurs à la braise » × 25 kg par jour à 2 000 F/kg ; revente du braisé à 4 000 F — https://www.develop-group.net/2021/08/18/business-plan-pisciculture/ — 2026-12-09
- Crédit dans le poisson fumé (Limbe) — vente généralement au comptant, crédit seulement en période d'abondance ou entre proches — https://beep.ird.fr/collect/ocisca/index/assoc/D20/20.pdf — 2026-12-09 (extrait moteur)
- Financement des bayam-sellam de Yaoundé — elles empruntent surtout par les **tontines** et auprès de membres de tontine — https://edition-efua.acaref.net/wp-content/uploads/sites/6/2023/05/Loic-Bertrand-BIANGO-NYAMA.pdf — 2026-12-09 (extrait moteur)
- Fêtes de fin d'année — des pisciculteurs formés ont écoulé une bonne partie de leur production pendant les fêtes de fin d'année ; le silure est « en vogue » à cette période sur un marché de Douala — https://cameroon-tribune.cm/article.html/44426/fr.html/tendance-le-poisson-deau-douce-en-force — 2026-12-09 (extrait moteur, date imprécise)
- Fin 2026 — Congelcam annonce une pénurie et une hausse des prix du congelé dès fin novembre, jusqu'en mars 2027. C'est une **fenêtre favorable au poisson d'élevage local** — https://cameroun24.net/article/76483-cameroun-congelcam-alerte-sur-une-possible-penurie-de-poisson-des-fin-novembre-et-interpelle-letat.html — 2026-12-09 (extrait moteur)

### 3.2 Ce que l'app doit modéliser (HYPOTHÈSES, confiance moyenne sauf mention contraire)
- **Canaux à paramétrer :** vente au bord du bac (voisins, ménages), revendeuse ou bayam-sellam, braiseur ou restaurant, hôtel, marché, événement (deuil, mariage, réunion), transformation (fumé). Chaque canal a son prix habituel, ses conditions de crédit et ses frais de livraison.
- **Unité de vente :** au kg, avec pesée, ou à la pièce. Le prix à la pièce doit être converti en prix au kg équivalent à partir du poids moyen du lot, pour qu'on puisse le comparer au coût de revient.
- **Réservations :** une liste de commandes (client, kg ou pièces, date souhaitée) reprend le « carnet » observé à Bafoussam. Si les réservations dépassent la biomasse disponible, l'app affiche une alerte.
- **Crédit client :** pour chaque client, l'app suit le plafond, l'échéance, le reste dû et l'ancienneté de la dette. La relance passe par un message WhatsApp ou SMS prérempli, que l'éleveur envoie lui-même.
- **Saisonnalité :** les fêtes de fin d'année sont sourcées. Carême et Pâques : aucune source chiffrée trouvée, donc **HYPOTHÈSE basse** d'une demande de poisson plus forte chez les catholiques pendant le carême. Les week-ends d'événements dans l'Ouest sont sourcés.
- **Fumage :** environ 9 000-10 000 F/kg de fumé (annonce). La perte de poids au fumage n'a pas été sourcée ici ; à mesurer sur le terrain avant de calculer la rentabilité. HYPOTHÈSE basse : 3 à 4 kg de frais pour 1 kg de fumé.

---

## 4. Facturation et obligations au Cameroun

### 4.1 Faits sourcés
- IGS (impôt général synthétique) — remplace l'impôt libératoire et le régime simplifié, fusionnés par la **LF 2025** ; seuil de 50 M F de chiffre d'affaires HT pour les activités commerciales, artisanales ou **agropastorales** (art. C39) ; l'impôt est « unique et libératoire » de la patente, de la TVA et de l'IRPP (art. C38) — https://lefisk.cm/blog/igs-regime-reel-cameroun-classes-montants-obligations-guide — 2026-12-09
- Barème IGS (art. C40) — classe 1, jusqu'à 500 000 F : exonérée (un commentaire sous l'article conteste ce point) ; classe 2, jusqu'à 1 M : 20 000 F ; classe 3, jusqu'à 2 M : 40 000 ; classe 4, jusqu'à 3 M : 75 000 ; classe 5, jusqu'à 5 M : 125 000 ; … ; classe 12, jusqu'à 50 M : 2 000 000 F. Réduction de 50 % avec adhésion à un CGA ; déclaration au plus tard le **15 avril**, paiement trimestriel possible ; les classes 8 à 12 (≥ 10 M) tiennent le **système minimal de trésorerie** et déposent une DSF avant le 15 mai — même URL — 2026-12-09
- Projet de LF 2026 — « Régime de l'Impôt libératoire ……………… (supprimé) » — https://www.dgb.cm/wp-content/uploads/2025/11/PROJET-DE-LOI-FINANCES-2026_FR_26112025.pdf — 2026-12-09 (extrait moteur)
- LF 2026 et facture électronique — facturation électronique obligatoire au **régime réel** depuis 2024 ; la LF 2026 ajoute un « régime de taxation en temps réel » par dispositifs agréés par la DGI ; les modalités (prestataires agréés, sanctions) attendent des textes d'application ; le champ hors régime réel reste flou — https://omamori.cm/blog/loi-de-finances-2026-cameroun-7-mesures-pme — 2026-12-09
- TVA — taux effectif de 19,25 % (17,5 % + 10 % de CAC) ; « activités agricoles primaires (vente directe par le producteur) » parmi les exonérations de l'art. 128 — https://lefisk.cm/blog/regimes-tva-cameroun-reel-simplifie-exonerations — 2026-12-09
- Art. 128 du CGI — exonère notamment les intrants agricoles, d'élevage et de pêche utilisés par les producteurs ; l'annexe vise les petits matériels de pêche et les équipements d'écloserie ; l'art. 128 ter prévoit une application d'office — https://www.juriafrica.com/lex/art-128-code-general-impots-cameroun-22545.htm — 2026-12-09 (extrait moteur)
- Mentions de facture recommandées par des éditeurs camerounais — NIU (« mention la plus surveillée »), RCCM, raison sociale, numérotation continue, date, client, désignation, TVA ou mention « TVA non applicable », NIU du client en B2B — https://yorine.app/blog/facturation-cameroun/ — 2026-12-09 (source secondaire, éditeur de logiciel)
- NIU — les formats publiés se contredisent selon les sites (14 ou 15 caractères) ; ne pas coder de validation stricte — https://lefisk.cm/blog/numero-identifiant-fiscal-cameroun-niu-format-obtention-verification — 2026-12-09 (extrait moteur)
- SYSCOHADA révisé, système minimal de trésorerie (SMT) — ouvert aux entités dont le chiffre d'affaires HT est inférieur à **60 M F (négoce), 40 M F (artisanat et assimilés), 30 M F (services)** ; états financiers tirés d'une comptabilité de trésorerie (recettes et dépenses) — https://www.labase-lextenso.fr/ouvrages/droit-des-societes-en-afrique-ohada-9782275125312/section-3-systemes-et-organisation-comptables-9782275125312-291 — 2026-12-09 (extrait moteur ; à confirmer dans le texte de l'AUDCIF 2017)

### 4.2 Conséquences pour l'app
- **Audrey Aqua Fish** fait environ 0,5 à 1,1 M F de chiffre d'affaires par an sur 1 à 2 cycles de 300 poissons. Elle est en **IGS classe 1 à 3**, soit 0 à 40 000 F par an, sans TVA à facturer (HYPOTHÈSE de classement, confiance haute si le barème est confirmé).
- **Reçu ou facture minimal** (HYPOTHÈSE, confiance moyenne : mélange du droit commun et des bonnes pratiques citées) :
  - nom ou raison sociale, adresse, téléphone ;
  - NIU s'il existe, et RCCM s'il existe ;
  - **numéro séquentiel sans trou** et date ;
  - nom du client, et son NIU pour une vente à une entreprise ou un hôtel ;
  - désignation (« silure frais », kg ou pièces), prix unitaire et total ;
  - mention « TVA non applicable – IGS » ;
  - mode de paiement et référence MoMo ou OM ;
  - reste dû en cas de crédit.
- **Facture électronique « temps réel » :** ne concerne pas encore Audrey. L'architecture doit tout de même prévoir l'immuabilité des reçus (annulation par avoir, jamais par suppression), des exports, et un futur connecteur vers un dispositif agréé.
- **Journal de trésorerie conforme au SMT :** il suffit de **journaux de recettes et de dépenses classés**, avec un état annuel. L'app peut l'exporter dès le premier jour.
- **Paramétrage multi-pays :** pays, devise, régime fiscal, taux de TVA, seuils et mentions obligatoires doivent vivre dans une table de règles, pas dans le code.

---

## 5. Paiements

### 5.1 Faits sourcés
- Taxe sur les transferts — 0,2 % sur les montants transférés ou retirés depuis le 1er janvier 2022 ; excluait les virements bancaires et les dépôts en espèces — https://ecomatin.net/loi-de-finances-une-taxe-de-02-sur-les-transferts-dargent-via-mobile-money-en-vigueur-des-2022 — 2026-12-09
- Prélèvement de 4 F par opération (LF 2025, art. 228 quinquies) — une lettre du MINFI du 2 juillet 2025 l'étend aux virements, retraits et paiements par carte ; prélèvements sur les transferts : 42,7 milliards F en 2025 — https://ecomatin.net/cameroun-letat-a-preleve-43-milliards-fcfa-sur-les-transferts-dargent-en-2025-en-hausse-de-35 — 2026-12-09 (extrait moteur)
- Frais côté particuliers — Orange a supprimé les frais de transfert via l'appli **Max it** (septembre 2025) ; transfert MTN à « 50 FCFA pour 10 000 FCFA (0,5 %) » ; retrait à 1 % chez les deux opérateurs (article mis à jour le 30 mai 2026) — https://kamer-android.com/2025/09/26/orange-money-cameroun-transferts-dargent-gratuits-et-guerre-des-tarifs-face-a-mtn/ — 2026-12-09
- Paiement marchand — gratuit pour le client chez les deux opérateurs et hors du champ de la taxe de 0,2 % (selon des sources secondaires) — https://lefisk.cm/blog/orange-money-cameroun-fonctionnement-comptes-frais-taxe-guide — 2026-12-09 (extrait moteur)
- MTN MoMo API Cameroon Collections — paiements initiés par le client (USSD, appli, web) ou par le marchand (demande de débit à valider) ; compte Collections ouvert par MMC ; fonds disponibles dès la transaction ; « A Fee of between 1% shall be charged per transaction », négociable selon le profil ; aucun coût par appel d'API ; reversement possible sur un compte bancaire — https://momoapi.mtn.com/Cameroon_Collection_productDetails — 2026-12-09
- Sandbox MoMo — identifiants générés par l'API ; RequestToPay asynchrone, réponse « 202 Accepted », puis callback ; en production, identifiants délivrés par le portail partenaire après KYC et contrat — https://momodeveloper.mtn.com/faqs — 2026-12-09 (extrait moteur)
- Orange Money Web Payment — l'API officielle demande trois étapes : souscription marchand, intégration, paiement du client ; tests possibles avant la mise en production — https://developer.orange.com/apis/om-webpay — 2026-12-09
- Agrégateurs (ordres de grandeur 2026, source commerciale) — Notch Pay 1,5-2,5 %, versement en T+1 à T+3 ; Fapshi 1,7-3 % ; MeSomb 1,5-2 % ; Flutterwave 2-3,5 %, T+2 à T+5 — https://kolonell.com/fr/blog/comparatif-agregateurs-paiement-cameroun-2026 — 2026-12-09
- Campay — fintech camerounaise (TAKWID GROUP) qui collecte via MTN et Orange depuis janvier 2021 ; environnement de démo demo.campay.net ; décaissements à activer séparément — https://documenter.getpostman.com/view/2391374/T1LV8PVA — 2026-12-09 (extrait moteur)
- CinetPay — aucune grille officielle trouvée ; 2,5 à 3,5 % cités pour « CinetPay ou Notch Pay » par une source commerciale — https://kolonell.com/fr/blog/grille-tarifaire-agregateur-paiement-cameroun-2026 — 2026-12-09 (extrait moteur)

### 5.2 Usages et recommandations (HYPOTHÈSES, confiance moyenne)
- **Usage réel des petits commerçants :** la plupart reçoivent un **transfert de personne à personne** sur leur numéro personnel MoMo ou OM, pas un paiement marchand. La preuve de paiement est le SMS de l'opérateur ou une capture d'écran envoyée sur WhatsApp. Cette pratique mélange argent personnel et argent de l'entreprise.
- **V1 de l'app (sans API) :**
  - à chaque vente, l'éleveur choisit le mode de paiement (espèces, MoMo, OM, mixte, crédit) ;
  - il peut saisir l'ID de transaction, ou coller le SMS, que l'app analyse localement ;
  - l'app suit un portefeuille séparé « MoMo pro », qui est la cible.
- **Rapprochement :** une fois par semaine, l'app demande « Solde MoMo pro affiché ? », le compare au solde théorique (encaissements − dépenses MoMo − frais), et affiche l'écart.
- **V2 :** encaissement par Request-to-Pay, via MoMo Collections ou un agrégateur comme Campay ou NotchPay. Le coût de 1,5 à 3 % est significatif quand la marge nette est de 3 à 20 %. **À réserver aux clients réguliers (restaurants, hôtels) et aux paiements à distance.**
- **Frais à intégrer dans le coût de revient :** retrait à 1 % si l'éleveur retire du cash pour payer l'aliment, taxe de 0,2 % et 4 F par opération.

---

## 6. Pratiques de bonne gestion (base des règles automatiques)

Les faits sourcés qui fondent ces pratiques :
- **Aliment :** il fait la rentabilité (FAO 60-70 % des coûts variables ; Nigeria 79-84 %).
- **Pesée régulière :** la FAO recommande une pesée d'échantillon chaque semaine ou tous les 10 jours et l'ajustement quotidien des rations, car l'aliment coûte cher (revue FAO de Hecht, URL du §1.1).
- **Capital :** il est le premier frein, avec un cycle de 6 mois avant la vente (Bafoussam).
- **Taille :** les fermes de moins de 5 t/an sont le plus souvent non rentables au Nigeria (ageconsearch, extrait moteur).

Pratiques retenues (HYPOTHÈSES de gestion, confiance haute pour les principes, moyenne pour les seuils) :
1. Séparer la caisse personnelle et la caisse de l'exploitation, avec un portefeuille MoMo dédié et un « salaire » fixe pour l'éleveur.
2. **Provisionner l'aliment du cycle complet** au moment de l'empoissonnement. Ne pas empoissonner sans avoir sécurisé l'argent ou le stock nécessaire.
3. Constituer un **fonds de roulement** d'au moins un cycle de charges courantes, aliment compris.
4. **Empoissonner en décalé** (par exemple 1/6 des alevins chaque mois sur 6 bacs) pour vendre chaque mois et lisser la trésorerie.
5. Réinvestir une part fixe de chaque marge de cycle : bacs, géniteurs, stock d'aliment.
6. Fixer un **prix plancher** égal au coût de revient prévisionnel plus une marge.
7. Plafonner et suivre le crédit client.
8. Acheter l'aliment par lots plus importants quand le gain sur le prix couvre le risque de stockage (date de péremption, humidité ; le cahier des charges CDPM exige date de fabrication et de péremption, protéines et IC sur l'emballage).
9. Faire un bilan de fin de cycle (coût de revient, IC, survie) avant de relancer.
10. Profiter de la saison haute (fin d'année, pénurie de congelé) pour caler les récoltes.

---

## 7. Financement

### 7.1 Faits sourcés
- **PEA-Jeunes (FIDA / MINADER-MINEPIA)** — programme lancé en 2012, valorisé à 33,5 milliards F sur 6 ans dont 22,8 milliards du FIDA ; incubation de jeunes entrepreneurs agropastoraux ; phase II avec un prêt FIDA d'environ 23,3 M USD — https://webapps.ifad.org/members/eb/144/docs/french/EB-2025-144-R-5-Rev-2.pdf — 2026-12-09 (extrait moteur)
- **PPEA (Projet de Promotion de l'Entrepreneuriat Aquacole)** — convention du 10 septembre 2020 avec PEA-Jeunes ; plus d'un milliard F pour 250 jeunes du Sud, du Littoral, du Centre et du Nord-Ouest ; démarche diagnostic → sélection → formation → financement → incubation ; phase pilote 2016-2019 : 300 petites entreprises, 1 500 emplois — https://cameroon.un.org/en/node/98733 — 2026-12-09
- **PROFIP (coopération japonaise)** — 1,2 milliard F, lancé le 25 juillet 2025 ; objectif de 25 000 t d'ici 2029 ; appui technique et accès aux intrants (pas de crédit direct) — https://www.investiraucameroun.com/cooperation/2807-22291-pisciculture-un-don-japonais-de-1-2-milliard-fcfa-pour-soutenir-le-developpement-des-fermes-au-cameroun — 2026-12-09
- **PD-CVEP (BAD)** — 84 M EUR ; géniteurs améliorés de clarias et de tilapia, cible jeunes et femmes — https://www.afdb.org/fr/success-stories/cameroun-le-pari-gagnant-de-la-pisciculture-pour-ameliorer-les-conditions-de-vie-des-populations-86510 — 2026-12-09 (extrait moteur)
- **PULCCA / CDPM** — 500 bénéficiaires (Est, Adamaoua, Extrême-Nord) recevront des kits ; achat public d'aliment piscicole (voir §1.1) — https://www.newsducamer.com/aquaculteur-500-producteurs-recevront-des-appuis-dans-3-regions-du-pays/ — 2026-12-09 (extrait moteur)
- **Tontines** — appelées « njangui » ou « tchwa » ; principal canal d'emprunt des bayam-sellam ; elles servent aussi à financer des projets — https://afrique.le360.ma/economie/cameroun-les-tontines-nous-aident-a-investir-quand-la-microfinance-permet-de-grands-projets_UWRJHU5FAVB5ZAAHM2C6JBVLQI/ — 2026-12-09 (extrait moteur)
- **Microfinance rurale** — contraintes citées : taux élevés, délais de remboursement courts, petits montants — https://orbi.uliege.be/bitstream/2268/99282/1/Th%c3%a8se%20AHOUISSOU%202011.pdf — 2026-12-09 (extrait moteur)
- **Pièces d'un dossier de crédit en EMF camerounais** — statuts légalisés pour une personne morale (GIC, GIE, société) ; extrait RCCM de moins d'un mois ; business plan (résumé, objectifs, management, RH, finances) pour un crédit d'investissement ; examen de l'ancienneté, des antécédents et des garanties — https://www.memoireonline.com/10/12/6217/m_Gestion-de-credit-et-recouvrement-des-creances-dans-un-etablissement-de-micro-finance-le-cas-de8.html — 2026-12-09 (extrait moteur)
- **Ratio de couverture du service de la dette** — une étude kenyane juge la trésorerie suffisante quand ce ratio dépasse 1,5 — https://www.fao.org/4/i3363e/i3363e.pdf — 2026-12-09 (extrait moteur ; attribution du document à vérifier)

### 7.2 Dossier de crédit que l'app peut générer (HYPOTHÈSE, confiance moyenne)
1. **Fiche d'identité :** exploitation, NIU, RCCM ou GIC, localisation, volume de bacs.
2. **Historique certifié par l'app :** ventes et dépenses mois par mois sur 6 à 12 mois, nombre de cycles, survie et IC réels, liste des clients réguliers.
3. **Compte d'exploitation prévisionnel par cycle** (format du §1.3) et **plan de trésorerie mensuel** (format du §1.6) sur 12 mois.
4. **Besoin de financement :** investissement (bacs, pompe) et fonds de roulement (aliment du cycle), avec l'échéancier de remboursement calé sur les dates de récolte (différé de 6 mois).
5. **Ratios :** couverture de la dette ≥ 1,5, apport personnel en %, sensibilité au prix de vente et à l'IC.
6. **Export PDF et partage WhatsApp.**

---

## 8. Règles du comptable virtuel

Format : **déclencheur** → **calcul** → **message affiché**. Les seuils sont des paramètres (HYPOTHÈSES, confiance moyenne) que l'éleveur ou un conseiller peut ajuster. Abréviations : CA = chiffre d'affaires, CR = coût de revient, IC = indice de consommation.

| # | Règle | Déclencheur | Calcul | Message affiché |
|---|---|---|---|---|
| R1 | Aliment du cycle provisionné | Création d'un lot (empoissonnement) | Besoin = N × survie × poids cible × IC × prix aliment ; comparer à la caisse pro + stock d'aliment valorisé | « Pour finir ce lot de {N} poissons, il te faudra environ {sacs} sacs d'aliment ({montant} F). Tu as {disponible} F. Il manque {écart} F : garde-les de côté avant d'aller plus loin. » |
| R2 | Stock d'aliment bas | Chaque jour | Jours restants = stock (kg) / ration du jour prévue (tous lots) | « Il te reste de l'aliment pour {j} jours. Commande {sacs} sacs avant le {date}, le fournisseur met souvent 2 à 3 jours. » |
| R3 | Pic d'aliment à venir | Lot qui entre dans son 3e mois | Besoin des mois 4 à 6 ≈ 70 % de l'aliment du cycle | « Les 3 prochains mois, tes poissons vont manger {x} sacs, soit {montant} F. C'est la période où l'argent manque le plus. » |
| R4 | Séparation perso / pro | Dépense saisie avec la catégorie « personnel » payée depuis la caisse pro, ou plus de 2 par mois | Compteur mensuel | « {montant} F de la caisse du poisson ont servi à des dépenses perso ce mois-ci. Fixe-toi un salaire de {salaire} F par mois et ne prends rien de plus. » |
| R5 | Salaire de l'éleveur | Fin de cycle avec une marge positive | Salaire conseillé = min(marge × 40 %, plafond) | « Ce lot a laissé {marge} F. Tu peux te verser {salaire} F. Le reste sert à repartir. » |
| R6 | Réinvestissement | Fin de cycle, marge > 0 | Fonds de roulement visé ← 30 % ; investissement ← 20 % ; épargne ← 10 % | « Mets {a} F dans ta réserve d'aliment, {b} F de côté pour un nouveau bac, et {c} F en épargne. » |
| R7 | Fonds de roulement | Chaque mois | Ratio = (caisse pro + MoMo pro) / sorties prévues jusqu'à la prochaine vente | Si < 1 : « Tu n'as pas assez pour tenir jusqu'à la prochaine récolte ({manque} F manquants). Réduis les dépenses non urgentes ou pré-vends une partie du lot. » |
| R8 | Coût de revient prévisionnel au-dessus du prix | À chaque pesée ou saisie d'aliment | CR prévu = (charges engagées + charges restantes estimées) / kg attendus | « Au rythme actuel, ton kg te coûtera {CR} F alors que tu vends {prix} F. Vérifie l'aliment gaspillé et la mortalité. » |
| R9 | IC dérivant | Pesée d'échantillon saisie | IC = aliment distribué depuis la pesée précédente / gain de biomasse | Si IC > 1,5 : « Tes poissons ont mangé {kg} kg pour prendre {gain} kg (IC {ic}). L'objectif est 1,2. Diminue la ration ou vérifie l'eau. » |
| R10 | Pesée oubliée | Aucune pesée depuis 10 jours sur un lot actif | Date de la dernière pesée | « Pèse 10 poissons du bac {bac} aujourd'hui. Sans pesée, la ration est calculée à l'aveugle (la FAO conseille une pesée chaque semaine ou tous les 10 jours). » |
| R11 | Coût d'aliment par kg trop élevé | Changement du prix d'achat de l'aliment | Ratio = IC × prix aliment / prix de vente moyen | Si > 70 % : « Avec cet aliment à {p} F/kg, l'aliment seul te coûte {x} F par kg de poisson, soit {r} % de ton prix de vente. Compare avec un autre fournisseur ou négocie l'achat par 10 sacs. » |
| R12 | Prix plancher | Saisie d'une vente | Prix au kg (prix à la pièce ramené au kg via le poids moyen du lot) comparé au CR prévu | Si prix < CR : « Tu vends {p} F/kg, ça te coûte {CR} F. Tu perds {perte} F sur cette vente. Ton prix plancher est {plancher} F. » |
| R13 | Vente à la pièce | Vente saisie « à la pièce » | Prix équivalent = prix pièce / poids moyen du dernier échantillon | « À {pp} F la pièce de {g} g, tu vends à {pkg} F le kg. » |
| R14 | Remise grossiste | Vente de plus de 20 kg avec un prix réduit | Marge restante = (prix − CR) × kg | « Remise acceptée : il te reste {marge} F de marge sur ces {kg} kg. Sous {CR} F, refuse. » |
| R15 | Plafond de crédit client | Vente à crédit | Encours client + nouvelle vente comparés au plafond (par défaut 1 semaine d'achats habituels) | « {client} te doit déjà {encours} F. Avec cette vente, ce sera {total} F. Demande au moins {acompte} F maintenant. » |
| R16 | Relance d'impayé | Dette échue depuis 3 jours, puis 7 jours | Ancienneté de la dette | « {client} te doit {montant} F depuis {j} jours. Envoyer le rappel WhatsApp ? » (texte prérempli, envoi par l'éleveur) |
| R17 | Poids des créances | Fin de semaine | Créances / CA du mois | Si > 15 % : « {r} % de tes ventes du mois ne sont pas encaissées. Plus de crédit pour les clients en retard. » |
| R18 | Rapprochement MoMo / OM | Chaque dimanche | Solde théorique = solde précédent + encaissements − dépenses − frais estimés (1 % retrait, 0,2 % + 4 F) ; écart avec le solde saisi | « Ton solde MoMo pro devrait être {théorique} F. Tu as saisi {réel} F, écart de {écart} F. Une vente ou une dépense a-t-elle été oubliée ? » |
| R19 | Reçu systématique | Vente saisie sans reçu envoyé | Compteur | « Envoie le reçu n° {num} à {client} par WhatsApp. Un client qui a son reçu discute moins ses dettes. » |
| R20 | Empoissonnement décalé | Moins de 2 lots actifs ou mois sans récolte prévue dans les 6 prochains mois | Calendrier des récoltes = date d'empoissonnement + durée de cycle | « Aucune vente prévue en {mois}. Mets {n} alevins dans le bac {b} le {date} pour avoir du poisson à vendre chaque mois. » |
| R21 | Récolte avant la saison haute | Lot proche du poids de vente entre octobre et décembre, ou alerte de pénurie de congelé | Écart entre la date de récolte prévue et le 15 décembre | « Les fêtes arrivent et le poisson congelé manque. Garde {kg} kg pour la semaine du {date} et préviens tes clients. » |
| R22 | Réservations et stock | Réservations saisies | Somme des kg réservés comparée à la biomasse estimée du lot | Si > 90 % : « Tu as promis {r} kg alors qu'il te reste environ {s} kg. Ne prends plus de commande sur ce lot. » |
| R23 | Mortalité anormale | Mortalité saisie > 2 % du lot en 3 jours | Morts sur 3 jours / effectif | « {n} poissons morts en 3 jours, soit {montant} F déjà dépensés en alevins et en aliment. Vérifie l'eau et contacte un technicien. » |
| R24 | Poids cible atteint | Poids moyen ≥ poids de vente cible | Coût de garder une semaine de plus = aliment de la semaine + risque | « Tes poissons font {g} g. Chaque semaine de plus coûte {x} F d'aliment. Vends maintenant, sauf commande déjà prévue. » |
| R25 | Bilan de fin de cycle | Lot clôturé | CR/kg, IC, survie, marge, rendement/m³, comparés au lot précédent | « Lot {nom} : {kg} kg vendus, {CR} F/kg, IC {ic}, survie {s} %, marge {m} F. Par rapport au lot précédent : {comparatif}. » |
| R26 | Seuil fiscal IGS | CA cumulé sur 12 mois qui franchit une borne de classe | Barème IGS paramétré par pays | « Ton CA sur 12 mois atteint {ca} F. Ton IGS passe à {montant} F par an. Mets {montant/4} F de côté chaque trimestre. Échéance : 15 avril. » |
| R27 | Échéance fiscale | 30 jours et 7 jours avant le 15 avril, ou avant les échéances trimestrielles si l'option est prise | Calendrier paramétré | « L'IGS de {montant} F est à payer avant le {date}. Tu as {provision} F de côté. » |
| R28 | Approche du régime réel | CA sur 12 mois > 40 M F (80 % du seuil de 50 M) | Projection du CA | « À ce rythme, tu dépasseras 50 M F de CA en {mois}. Tu passerais au régime réel (TVA, factures électroniques). Parle à un comptable. » |
| R29 | Prêt adapté au cycle | Simulation de crédit | Ratio de couverture = marge prévue avant remboursement / échéance ; différé ≥ durée du cycle | Si ratio < 1,5 : « Avec ce prêt, tu rembourserais {e} F par mois alors que tu ne vends rien avant {date}. Demande un différé de {n} mois ou un montant de {max} F au plus. » |
| R30 | Dossier de crédit prêt | 6 mois d'historique et au moins 1 cycle clôturé | Complétude des données | « Ton historique est assez complet pour un dossier de crédit ou une candidature à un programme d'appui. Générer le PDF ? » |

---

## 9. Limites et points à vérifier sur le terrain avec Audrey Aqua Fish

- **Prix réel de son aliment :** marque, taille du sac, prix rendu ferme. C'est le paramètre le plus sensible.
- **Ce qu'elle a déjà mesuré :** son IC et sa survie.
- **Ses ventes :** prix effectivement obtenus par canal, et part à crédit.
- **Statut fiscal :** a-t-elle un NIU, un RCCM ou un GIC ? A-t-elle déjà payé l'IGS ?
- **Paiements :** MoMo ou OM, et le numéro utilisé est-il personnel ou dédié ?
- **Sources secondaires :** les barèmes IGS, les seuils SMT et les frais Mobile Money viennent de sites secondaires ou d'extraits de recherche. Ils doivent être confirmés dans le CGI 2026 (DGI), l'AUDCIF 2017 et les grilles officielles des opérateurs avant d'être utilisés dans l'app.
- **Fumage :** aucune source chiffrée n'a été trouvée sur la perte de poids au fumage, sur la saisonnalité liée au carême ou à Pâques, ni sur les pratiques de crédit propres aux braiseurs.

## 10. Index des sources (32 sources distinctes)

espaceagro.com (4 annonces) · develop-group.net (2023 et 2021) · aquafarmcameroun.cm · agripreneursdafrique.com · pridesoft.armp.cm (DAO CDPM/PULCCA) · cm.loozap.com · researchgate (Sud-Bénin) · fao.org T583 (Hecht) · fao.org i3363e · ageconsearch.umn.edu · revues.acaref.net (Bafoussam) · edition-efua.acaref.net (bayam-sellam) · beep.ird.fr (Limbe) · cameroon-tribune.cm · koaci.com · cameroun24.net · afrique.le360.ma (2 articles) · lefisk.cm (IGS, TVA, NIU, Orange Money) · omamori.cm · dgb.cm (PLF 2026) · juriafrica.com · yorine.app · labase-lextenso.fr · ecomatin.net (2 articles) · kamer-android.com · momoapi.mtn.com · momodeveloper.mtn.com · developer.orange.com · kolonell.com · documenter.getpostman.com (Campay) · webapps.ifad.org · cameroon.un.org · investiraucameroun.com · afdb.org · newsducamer.com · orbi.uliege.be · memoireonline.com
