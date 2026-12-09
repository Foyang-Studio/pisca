# A. Zootechnie du silure africain (*Clarias gariepinus*) : données pour l'app de gestion

Date de consultation de toutes les sources : 2026-12-09.
Format des faits : `fait — chiffre ou citation — URL — date`. Ce qui n'a pas de source porte la mention **HYPOTHÈSE** avec un niveau de confiance (faible, moyen, élevé). Les chiffres marqués « calculé » viennent d'un calcul fait à partir d'une source citée ; le calcul est donné.

---

## 0. Règles de calcul pour l'app

### 0.1 Variables de base

| Symbole | Sens | Unité | Origine |
|---|---|---|---|
| `N0` | effectif empoissonné | poissons | saisie |
| `M(t)` | morts cumulés déclarés jusqu'au jour t | poissons | saisie quotidienne |
| `N(t)` | effectif vivant | poissons | `N(t) = N0 − M(t) − ventes_partielles(t)` |
| `W(t)` | poids moyen | g | pesée d'échantillon, sinon courbe de référence (§0.4) |
| `B(t)` | biomasse | kg | `B(t) = N(t) × W(t) / 1000` |
| `T` | température de l'eau | °C | saisie (thermomètre), sinon valeur par défaut 26 °C (**HYPOTHÈSE**, confiance moyenne pour le Cameroun forestier) |
| `V` | volume d'eau du bac | m³ | saisie (L × l × hauteur d'eau) |

### 0.2 Ration quotidienne

```
pct = TableRation(W, T)                      # % de la biomasse par jour, table 0.3 (FAO)
R_jour_kg = B × pct / 100 × k_appétit
R_repas_kg = R_jour_kg / nb_repas(W)
```

- `TableRation` : interpolation bilinéaire dans la table FAO (poids × température) du §0.3. Prendre le milieu de chaque classe de poids comme point d'appui (5,5 g ; 17,5 g ; 37,5 g ; 75 g ; 200 g ; 550 g). Au-dessus de 800 g, utiliser la colonne « 1000-1500 g » de la table Oladele (§0.3b), 1,2-1,4 % à 26-28 °C.
- `k_appétit` : 1,0 par défaut ; **0,75** si l'éleveur choisit le mode « économie d'aliment ». Source : « For optimal food conversion efficiency the feeding rate should be around 75% of the maximal (satiation) level » — Jauncey, Sorensen & Areola 2007, p. 14 — https://www.aquafeed.com/documents/15/1221089997_1.pdf — 2026-12-09.
- Correction par l'appétit observé (saisie après chaque repas : « tout mangé en moins de 20 min », « reste d'aliment », « n'a pas mangé ») :
  - tout mangé en moins de 20 min deux repas de suite : `k_appétit × 1,10` (**HYPOTHÈSE**, confiance moyenne ; le principe de nourrir à la réponse est sourcé, le pas de +10 % ne l'est pas) ;
  - reste d'aliment : `k_appétit × 0,90` (**HYPOTHÈSE**, même niveau) ;
  - refus de manger : alerte « eau ou santé » (§0.7) et ration du lendemain à 50 % (**HYPOTHÈSE**, confiance moyenne).
  - Base sourcée : un repas dure environ 20 min, la satiété se juge à la baisse de la réponse — Jauncey et al. 2007, p. 14 (URL ci-dessus) ; les tables de ration « serve largely as a guideline » — Hecht 2013, FAO T583, p. 464 — https://www.fao.org/fi/static-media/FI/CDrom/T583/root/17.pdf — 2026-12-09.
- Température : si `T < 20 °C`, la ration FAO tombe à 1-5 % chez les petits et 1-1,5 % au-delà de 50 g. Si `T ≤ 16 °C`, 0,2-1 %. L'app doit afficher « alimentation très réduite ». Au-dessus de 32 °C, utiliser la ligne 32 °C et lever une alerte température.

### 0.3 Table de ration de référence (FAO, % de la biomasse par jour)

Source : « Table 9. Recommended daily ration for North African catfish » (Hogendoorn et al. 1983 ; Hecht, Uys & Britz 1988) — https://www.fao.org/fileadmin/user_upload/affris/docs/North_African_Catfish/English/table_9.htm — 2026-12-09. Table reprise à l'identique dans Hecht 2013 (Table 5) et Jauncey et al. 2007.

| T (°C) | 1-10 g | 10-25 g | 25-50 g | 50-100 g | 100-300 g | 300-800 g |
|---|---|---|---|---|---|---|
| 16 | 1,0 | 0,6 | 0,4 | 0,3 | 0,2 | 0,2 |
| 18 | 3,0 | 1,6 | 1,0 | 0,8 | 0,6 | 0,5 |
| 20 | 5,0 | 3,0 | 2,0 | 1,5 | 1,2 | 1,0 |
| 22 | 6,8 | 4,5 | 3,0 | 2,4 | 2,0 | 1,7 |
| 24 | 8,1 | 6,0 | 4,0 | 3,0 | 2,5 | 2,2 |
| 26 | 9,5 | 6,6 | 5,1 | 3,6 | 3,2 | 2,8 |
| 28 | 10,0 | 7,0 | 5,5 | 4,0 | 3,5 | 3,1 |
| 30 | 9,8 | 6,8 | 5,3 | 3,7 | 3,2 | 2,9 |
| 32 | 9,5 | 6,5 | 5,0 | 3,5 | 3,0 | 2,8 |

Facteur température tiré de la table (calculé, rapport à 28 °C, classe 100-300 g) : 26 °C = 0,91 ; 24 °C = 0,71 ; 22 °C = 0,57 ; 20 °C = 0,34 ; 18 °C = 0,17.

### 0.3b Tableau complet poids → ration → repas → granulé → protéines (table par défaut de l'app)

Colonnes « % ration (Oladele) », « kg/1000 poissons » et « granulé » : table nigériane de terrain, valable sans précision de température (Nigeria, climat tropical) — Oladele O. O., « Catfish farming: avoiding pitfalls », 23 juillet 2025, diapositive « Feeding table for catfish » — https://soyexcellence.org/wp-content/uploads/2025/07/Catfish-Farming-1.pdf — 2026-12-09. Le texte extrait du PDF était décalé ; les colonnes ont été réalignées ligne à ligne (15 lignes dans chaque colonne). Contrôle de cohérence : 1,5 g × 13,5 % × 1000 = 0,20 kg (dans 0,15-0,24) ; 1250 g × 1,3 % × 1000 = 16 kg (dans 14-18). La ligne « 50-100 » de la source est très probablement une coquille pour « 70-100 ».

Colonne « % FAO 28 °C » : table 0.3. Colonne « Protéines » : voir sources sous le tableau. Colonne « repas/jour » : voir §0.5.

| Poids moyen (g) | % ration/j (Oladele) | % FAO 28 °C | kg aliment/j pour 1000 poissons | Granulé (mm) | Protéines brutes (%) | Repas/jour |
|---|---|---|---|---|---|---|
| 1-2 | 12,0-15,0 | 10,0 | 0,15-0,24 | 0,9-1,3 | 54-56 | 6 |
| 2-5 | 9,5-12,0 | 10,0 | 0,24-0,48 | 1,3-1,8 | 54-56 | 6 |
| 5-10 | 7,5-9,5 | 10,0 | 0,48-0,75 | 2 | 50-54 | 5-6 |
| 10-30 | 5,5-7,5 | 7,0 / 5,5 | 0,75-1,7 | 2 | 45-50 | 4-5 |
| 30-50 | 4,5-5,5 | 5,5 | 1,7-2,3 | 3 | 42-48 | 3-4 |
| 50-70 | 4,0-4,5 | 4,0 | 2,3-2,8 | 3 | 42-48 | 3-4 |
| 70-100 | 3,5-4,0 | 4,0 | 2,8-3,5 | 4,5 | 42 | 3 |
| 100-200 | 3,0-3,5 | 3,5 | 3,5-6 | 4,5 | 38-42 | 2-3 |
| 200-300 | 2,6-3,0 | 3,5 | 6-7,8 | 6 | 35-42 | 2 |
| 300-400 | 2,3-2,6 | 3,1 | 7,8-9,2 | 6 | 35-42 | 2 |
| 400-500 | 2,1-2,3 | 3,1 | 9,2-10,5 | 6 | 35-42 | 2 |
| 500-600 | 1,9-2,1 | 3,1 | 10,5-11,4 | 6 | 35-42 | 2 |
| 600-800 | 1,6-1,9 | 3,1 | 11,4-12,8 | 6 | 35-42 | 2 |
| 800-1000 | 1,4-1,6 | n.d. | 12,8-14 | 6 | 35-42 | 1-2 |
| 1000-1500 | 1,2-1,4 | n.d. | 14-18 | 6 | 35-42 | 1-2 |

Sources de la colonne protéines :
- Moins de 5 g : besoin « >50 percent » — Hecht 2013, résumé, p. 463 — https://www.fao.org/fi/static-media/FI/CDrom/T583/root/17.pdf — 2026-12-09.
- Aliment Alltech Coppens « Advance » : 56 % de protéines (0,2-0,8 mm), 54 % (1,0 et 1,5 mm) ; « Pre Grower-15 EF » 2,0 mm : 50 % ; « Special Pro » 3,0 mm : 48 %, 4,5 mm : 42 % ; « Grower-13 EF » 3,0/4,5/6,0 mm : 42 % — Alltech Coppens, brochure « Catfish 2022-2023 » — https://www.alltechcoppens.com/uploads/EN-CATFISH-2023_2023-02-02-122952_fnjy.pdf?v=1675340992 — 2026-12-09.
- 10-1000 g : protéines brutes minimum 40-43 % ; « least cost/appetite feeding protein requirement » 35-38 % — Hecht 2013, Table 6, p. 471 (URL ci-dessus).
- Grossissement en bacs de 12 g à 850 g avec des aliments à 30 % de protéines — Hecht 2013, p. 474.
- Alevins en élevage intensif : 40-48 % ; juvéniles et adultes en intensif : 30-35 % — NAERLS, Extension Bulletin n° 152, 2002 — https://naerls.gov.ng/wp-content/uploads/2022/11/Feed-Formulation-and-Feeding-Practices-in-Nigeria-Fish-Culture.pdf — 2026-12-09.
- Le découpage exact par classe de poids (par exemple 45-50 % pour 10-30 g) est un raccord entre ces sources : **HYPOTHÈSE**, confiance moyenne.

Granulés Coppens selon le poids, à 26-28 °C : 1,5 mm à 10 g ; 2,0 mm de 13 à 35 g ; 3,0 mm de 58 à 132 g ; 4,5 mm de 184 à 372 g ; 4,5/6,0 mm à partir de 441 g — Alltech Coppens 2022-2023 (URL ci-dessus). Autre repère : un granulé d'environ un quart de l'ouverture de la bouche (résultat de recherche citant un guide hébergé par la FAO, gh-f.org ; document non lu en entier).

### 0.4 Courbes de croissance de référence (poids moyen W selon le jour)

L'app propose deux courbes, à recaler sur les pesées réelles.

**Courbe « terrain » (défaut)** : bacs en plastique au Nigeria, empoissonnement à 6 g — Oladele 2025, diapositive « Growth pattern » — https://soyexcellence.org/wp-content/uploads/2025/07/Catfish-Farming-1.pdf — 2026-12-09.

| Semaine | 0 | 2 | 4 | 6 | 8 | 10 | 12 | 14 | 16 | 18 | 20 | 22 | 24 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| W (g) | 6 | 22 | 55 | 90 | 184 | 230 | 311 | 425 | 513 | 605 | 672 | 744 | 895 |

**Courbe « optimale »** : RAS (circuit recirculé) à 26-28 °C, avec le niveau d'alimentation qui donne le meilleur FCR — Alltech Coppens 2022-2023 (URL §0.3b).

| Jour | 0 | 7 | 14 | 21 | 28 | 35 | 42 | 49 | 56 | 63 | 70 | 77 | 84 | 91 | 98 | 105 | 112 | 119 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| W (g) | 10 | 19 | 35 | 58 | 90 | 132 | 184 | 242 | 305 | 372 | 441 | 514 | 589 | 669 | 754 | 845 | 940 | 1040 |
| % PV/j | 5,62 | 5,40 | 4,99 | 4,48 | 4,04 | 3,61 | 3,16 | 2,74 | 2,37 | 2,08 | 1,87 | 1,70 | 1,57 | 1,50 | 1,43 | 1,36 | 1,30 | 1,24 |

La ligne « % PV/j » a été réalignée : le PDF extrait affiche les pourcentages entre les lignes. Il y a 33 valeurs pour 33 lignes, et la série décroît sans rupture. Un décalage d'une ligne reste possible (**HYPOTHÈSE** d'alignement, confiance moyenne). La table continue jusqu'à 2000 g au jour 178 (0,84-0,86 %).

Interpolation : entre deux points, `W(t) = W1 × exp(SGR × (t − t1)/100)` avec `SGR = 100 × (ln W2 − ln W1)/(t2 − t1)`. Formule du taux de croissance spécifique (TCS) donnée par Koffi 2007, thèse EISMV — https://beep.ird.fr/collect/eismv/index/assoc/TD07-7.dir/TD07-7.pdf — 2026-12-09.

Durées tirées des courbes (calculées) :

| Poids visé | Courbe terrain (depuis 6 g) | Courbe optimale (depuis 10 g) | Autres repères sourcés |
|---|---|---|---|
| 400 g | environ 13-14 semaines (425 g à S14) | environ 65 jours | — |
| 500 g | environ 16 semaines (513 g à S16) | environ 76 jours | — |
| 850-1000 g | plus de 24 semaines (895 g à S24) | environ 112-118 jours | 12 g → 850 g en environ 154 jours à 26-28 °C en bacs (Hecht 2013, p. 474) ; 1 g → 800 g en 7 mois à 26-28 °C (Hecht 2013, p. 463) ; étang à renouvellement d'eau : 800 g après 10 mois (Hecht 2013, p. 472) |

Avertissement de terrain : certains nouveaux éleveurs se sont vu promettre des poissons à 1 kg en 4 mois — Oladele 2025 (URL ci-dessus). L'app doit afficher la courbe terrain par défaut.

### 0.5 Repas par jour et horaires

```
nb_repas(W) = 6 si W < 10 g ; 4 si 10 ≤ W < 100 ; 2 si 100 ≤ W < 800 ; 1 ou 2 si W ≥ 800
mode intensif (densité > 100 poissons/m³) : nb_repas = 5 à 6 quelle que soit la taille
```
- Bacs à forte densité : 5 à 6 repas/jour ; étangs : 2 à 3 — Hecht 2013, p. 464 et p. 474 (URL §0.2).
- Grossissement au-delà de 100 g : 2 repas/jour, davantage pour les petits ; au-delà de 800 g, un seul repas le matin suffit — Jauncey et al. 2007, p. 13-14 (URL §0.2).
- Alevins : idéalement 6 repas/jour, par exemple à 8 h, 11 h, 14 h, 17 h, 20 h et 23 h — Alltech Coppens 2022-2023 (URL §0.3b).
- Pratique courante : un repas le matin et un en fin d'après-midi — résultat de recherche citant un article de 2017 du directeur R&D d'Aller Aqua (International Aquafeed, issuu.com) ; article non lu en entier.
- Aller Aqua (Afrique de l'Ouest) : « usually 2-3 times daily » — https://www.aller-aqua.com/species/african-catfish-west-africa/ — 2026-12-09.
- Environ 70 % de l'activité alimentaire a lieu la nuit — FAO CASI repris par The Fish Site — https://thefishsite.com/articles/cultured-aquatic-species-north-african-catfish — 2026-12-09.
- Le seuil de 10-100 g à 4 repas est un raccord entre ces sources : **HYPOTHÈSE**, confiance moyenne.
- Horaires par défaut : 2 repas à 8 h et 17 h-18 h ; 3 repas à 8 h, 13 h et 18 h. Le dernier repas est placé tard parce que l'espèce mange surtout la nuit (**HYPOTHÈSE**, confiance moyenne).

### 0.6 Prévision d'aliment et achats

```
# Méthode 1 (par la ration, jour par jour)
Aliment_prévu(d1→d2) = Σ_{d=d1}^{d2} N(d) × W(d)/1000 × TableRation(W(d), T(d))/100 × k_appétit
avec N(d) = N(d1) × (1 − m_jour)^(d − d1)

# Méthode 2 (par le FCR, contrôle)
Aliment_prévu = (B_finale − B_initiale + B_morts) × FCR_cible

# Ventilation par taille de granulé
Pour chaque jour, granulé = Lookup(W(d)) (§0.3b) ; somme par taille de granulé.

# Sacs à acheter
Sacs(taille) = ceil( (Aliment_prévu(taille) − Stock(taille)) / poids_sac )
Date_commande = date_rupture − délai_fournisseur − marge_sécurité (7 j par défaut, HYPOTHÈSE)
```
- Mortalité journalière par défaut `m_jour` : à partir d'une survie de 90 % sur un cycle de 200 jours, `m_jour = 1 − 0,90^(1/200) ≈ 0,05 %/j` (calculé). Base sourcée : 10 % de mortalité prévue en grossissement (Hecht 2013, p. 472) ; 95 % de survie attendue (Oladele 2025).
- Exemple chiffré de contrôle : 500 juvéniles à 2 mm puis 6 mm consomment 551,07 kg d'aliment en 24 semaines et donnent 498,75 kg de poisson (95 % de survie, 1,05 kg en moyenne). Aliment par mois : 30,29 kg, 53,78 kg, 106 kg, 116 kg, 116 kg et 129 kg ; prix de ₦2 100 à ₦2 300 le kg — Oladele 2025 (URL §0.4). FCR apparent ≈ 551/(498,75 − 3) ≈ 1,11 (calculé, en supposant un empoissonnement à 6 g).
- Durée de stockage : 72,5 % des écloseries du Wouri (Douala) stockent l'aliment 7 à 14 jours — Fonkwa et al. 2026, J. Appl. Biosci. 222 — https://www.m.elewa.org/journals/wp-content/uploads/2026/08/8.Fonkwa.pdf — 2026-12-09. Pour les aliments faits à la ferme : préparer seulement ce qui sera utilisé en quelques jours (Hecht 2013, p. 473).

### 0.7 FCR (indice de consommation)

```
FCR_période = Aliment_distribué / (B_fin − B_début + B_morts_retirés + B_vendue)
```
| Seuil app | Valeur | Base |
|---|---|---|
| Bon | ≤ 1,2 | Moins de 1:1 entre 1 et 24 g ; 1,2:1 atteignable de 25 à 800 g (Hecht 2013, p. 464) |
| Moyen | 1,2 à 1,6 | 1,1 à 1,6:1 en bacs de 12 à 850 g (Hecht 2013, p. 474) |
| Mauvais | > 1,6 | **HYPOTHÈSE** (confiance moyenne) : au-delà de la fourchette haute observée en bacs |

Les seuils eux-mêmes sont une **HYPOTHÈSE** de découpage (confiance moyenne) ; les fourchettes sont sourcées. Abats de poulet seuls : FCR d'environ 1,3:1 déclaré, avec excès de graisse abdominale (Hecht 2013, p. 473).

### 0.8 Densité et capacité du bac

```
Densité_kg = B / V   ;   Densité_nb = N / V
Alerte si Densité_kg > D_max(système) ; proposer un dédoublement ou une vente partielle
```
| Système | Densité / production | Source |
|---|---|---|
| Alevins post-écloserie jusqu'à 4-5 g | environ 25 000/m³, environ 30 jours | Hecht 2013, p. 473 |
| 4-5 g → 11-12 g | environ 8 500/m³, environ 30 jours | Hecht 2013, p. 473 |
| Grossissement intensif en bacs (11-12 g → 420-850 g et plus) | 150 à 400 poissons/m³ ; 107 à 385 kg/m³ par cycle de 6 mois | Hecht 2013, p. 474 |
| Bac béton au Nigeria, 4 × 3 × 1,3 m (≈ 15,6 m³), renouvellement d'eau 1 à 2 fois/semaine | 400 alevins de 5-15 g, 6 mois, 300-600 kg/cycle | The Fish Site / FAO CASI (URL §0.5) |
| Bacs et étangs semi-intensifs | jusqu'à 10-15 poissons/m² | Aller Aqua, page West Africa (URL §0.5) |
| Écloseries du Wouri (Cameroun) | 2 500-5 000 individus/m³ | Fonkwa et al. 2026 (URL §0.6) |

Calculé pour le bac béton nigérian : 400/15,6 ≈ 26 poissons/m³ et 300-600 kg/15,6 ≈ 19-38 kg/m³ en fin de cycle.
`D_max` par défaut pour un bac sans aération ni circulation d'eau, renouvelé 1 à 2 fois par semaine : **40 kg/m³** (**HYPOTHÈSE**, confiance moyenne, haut de la fourchette du bac béton nigérian). Avec un renouvellement quotidien ou un RAS : jusqu'à 100-385 kg/m³ selon la gestion (Hecht 2013).
Exemple pour le premier client (300 poissons visés à 500 g) : B_finale ≈ 300 × 0,9 × 0,5 = 135 kg ; volume conseillé ≥ 135/40 ≈ 3,4 m³ d'eau (calculé, à partir de la **HYPOTHÈSE** D_max = 40).

### 0.9 Alertes eau (seuils)

| Paramètre | Optimal | Alerte | Critique | Source |
|---|---|---|---|---|
| Température | 26-28 °C (juvéniles et adultes) | < 24 ou > 30 °C (ration réduite, §0.3) | < 20 °C ou > 32 °C | Optimum : FAO AC182E, Table 3.II — https://www.fao.org/4/ac182e/AC182E03.htm — 2026-12-09. Seuils d'alerte : **HYPOTHÈSE** (confiance moyenne), déduits de la chute de ration dans la table FAO 9 |
| Oxygène dissous | ≥ 3 mg/L (alevins avancés 3-5 ; larves ≥ 5) | < 3 mg/L | < 0,5 mg/L : en étang, augmenter l'arrivée d'eau | FAO AC182E (URL ci-dessus) |
| pH | 6-9 | < 6,5 ou > 8,5 (**HYPOTHÈSE**, confiance moyenne) | < 6 ou > 9 | FAO AC182E ; cas de mortalité de 100 % dus à des pH extrêmes (Oladele 2025) |
| Ammoniac non ionisé NH₃-N | ≤ 0,1 mg/L | > 0,1 | tolérance 1,0 mg/L | FAO AC182E |
| Nitrite NO₂-N | ≤ 0,5 mg/L | > 0,5 | ≥ 1 mg/L (mortalités observées avec Aeromonas) | FAO AC182E ; Sokoto J. Vet. Sci. 2021, cas de nitrite à 1 mg/L (résultat de recherche, ajol.info) |
| Nitrate NO₃-N | ≤ 100 mg/L | > 100 | — | FAO AC182E |
| CO₂ | 6 mg/L | > 10 | 15 mg/L | FAO AC182E |
| Salinité | 10 ‰ | > 10 ‰ | 15-16 ‰ | FAO AC182E |
| Écloserie RAS (repère) | NH₃ < 3 mg/L ; NO₂ < 1 mg/L ; 28 °C ; pH 7 | — | — | The Fish Site / FAO CASI (URL §0.5) |

Note : les besoins en eau de *C. gariepinus* « are not fully known » ; la table FAO repose sur la pratique en écloserie (FAO AC182E). Le silure respire aussi l'air grâce à son organe arborescent, ses « faux poumons » (Areola et al. 2024, URL §4) : un poisson qui monte à la surface n'est pas forcément en détresse. L'alerte doit porter sur le changement de comportement (§3).

---

## 1. Cycle de production en bacs hors-sol

- Taille minimale à l'empoissonnement en étang de grossissement — « one gram fingerlings is the minimum size » — FAO, Handbook W3595E (résultat de recherche) — https://www.fao.org/4/W3595E/w3595e00.htm — 2026-12-09.
- Ne pas mettre en grossissement des poissons de moins de 10 cm (environ 6 g) ; préférer des alevins d'environ 15 g pour réduire la mortalité — Isyagi et al. 2009, cité par Hecht 2013, p. 472 — https://www.fao.org/fi/static-media/FI/CDrom/T583/root/17.pdf — 2026-12-09.
- Taille de transfert recommandée en filière extensive : plus de 10 g ; alevins à 5-7 g après 24-28 jours en étang de nurserie — The Fish Site / FAO CASI — https://thefishsite.com/articles/cultured-aquatic-species-north-african-catfish — 2026-12-09.
- Calendrier standard en bacs : alevins à environ 25 000/m³ pendant environ 30 jours jusqu'à 4-5 g ; tri en trois classes de taille, les plus petits étant éliminés ; remise en charge à environ 8 500/m³ jusqu'à 11-12 g en environ 30 jours ; puis 150-400/m³ jusqu'à 420 à plus de 850 g ; 12 → 850 g en environ 154 jours à 26-28 °C — Hecht 2013, p. 473-474 (URL ci-dessus).
- Écloserie RAS : alevins de 0,05-0,1 g pendant 14 jours ; alevins avancés de 0,1-1 g à 10 000/m³ pendant 26 jours ; juvéniles de 1-8 g à 400/m³ pendant 20 jours — The Fish Site / FAO CASI (URL ci-dessus).
- Calibres d'alevins vendus au Cameroun : 5 g et 10 g — Aquafarm Cameroun (Mfou) — https://aquafarmcameroun.cm/alevins.html — 2026-12-09.
- Courbes de croissance et durées jusqu'à 400 g, 500 g et 1 kg : §0.4.
- Densités : §0.8.
- Pas de courbe de croissance trouvée pour le Cameroun en bacs hors-sol ; c'est une lacune. **HYPOTHÈSE** (confiance moyenne) : en bâche ou béton non chauffé au Cameroun forestier (eau souvent sous 26 °C la nuit), la croissance sera plus proche de la courbe terrain que de la courbe Coppens.

## 2. Alimentation

- Table de ration FAO (poids × température) : §0.3.
- Table complète poids → ration → granulé → protéines : §0.3b.
- Table Coppens de grossissement, 10 g → 2000 g, % PV/j et granulés : §0.4.
- Protocole alevins Coppens : Artemia les jours 1-2, sevrage progressif sur l'aliment 0,2-0,3 mm entre les jours 3 et 11 ; 0,3-0,5 mm jusqu'à environ 0,5 g (jour 20) ; 0,5-0,8 mm jusqu'à environ 1,6 g (jour 31) ; 1,0 mm jusqu'à environ 4,8 g (jour 45) ; 1,5 mm jusqu'à 10 g (jour 57) ; 27-28 °C ; 6 repas par jour — Alltech Coppens 2022-2023 — https://www.alltechcoppens.com/uploads/EN-CATFISH-2023_2023-02-02-122952_fnjy.pdf?v=1675340992 — 2026-12-09.
- Repas par jour et horaires : §0.5.
- FCR attendu : §0.7.
- Besoins nutritionnels de 10 à 1000 g : protéines 40-43 % au minimum (35-38 % en logique de moindre coût) ; lipides 10-12 % au minimum ; glucides 15-35 % ; énergie digestible 14-16 kJ/g au minimum — Hecht 2013, Table 6, p. 471.
- Préférence des éleveurs : granulés flottants extrudés à 30-35 % de protéines — Hecht 2013, p. 463.
- Meilleure croissance et meilleur FCR en bacs avec 35-42 % de protéines brutes et 12 kJ/g — The Fish Site / FAO CASI.
- Plus de 90 % des aliments utilisés en Afrique subsaharienne sont faits à la ferme ou par de petits producteurs ; FCR d'environ 1,1:1 déclaré pour certains aliments faits à la ferme en Ouganda et au Kenya — Hecht 2013, p. 473.
- Restriction alimentaire : alterner 3 jours de ration d'entretien et 4 jours à satiété réduit le coût de l'aliment, mais la croissance compensatrice n'est que partielle (Ali 2001 ; Ali & Jauncey 2004) — Hecht 2013, p. 474.
- Faim et cannibalisme : « Hungry fish exhibit increased rates of cannibalism » — Jauncey et al. 2007, p. 14 — https://www.aquafeed.com/documents/15/1221089997_1.pdf — 2026-12-09.
- Un régime qui laisse les dominants défendre l'aliment augmente l'écart de tailles à la récolte — Jauncey et al. 2007, p. 13. **HYPOTHÈSE** (confiance moyenne) : en déduire de répartir l'aliment sur toute la surface du bac.
- Contrôle : peser un échantillon chaque semaine ou tous les 10 jours et ajuster la ration chaque jour selon l'intensité d'alimentation — Hecht 2013, p. 474.
- Signes de suralimentation : aliment restant après le repas d'environ 20 min, baisse de la réponse alimentaire (Jauncey 2007). **HYPOTHÈSE** (confiance moyenne) : eau trouble ou malodorante et mousse en surface en sont des signes secondaires.
- Mise en garde produit : l'aliment coulant classique Skretting « Catfish Pelletized » se donne à partir de 120 g, avec un FCR qualifié de « fair » et une croissance plus lente que les extrudés — https://skretting.com/en-gm/feed-and-services-for-aquaculture/catfish-pelletized-56568 — 2026-12-09.
- Gamme de granulés Aller Aqua (Afrique de l'Ouest) : 0,1 ; 0,2 ; 0,4 ; 0,5 ; 0,9 ; 1,3 ; 2 ; 3 ; 4,5 ; 6 ; 8 mm ; aliments typiques à 35-45 % de protéines et 6-12 % de lipides ; tolérance thermique de 22 à 32 °C — https://www.aller-aqua.com/species/african-catfish-west-africa/ — 2026-12-09.
- Ration fixe simple pour un étang de vulgarisation : 3-5 % de la biomasse — NAERLS 2002 — https://naerls.gov.ng/wp-content/uploads/2022/11/Feed-Formulation-and-Feeding-Practices-in-Nigeria-Fish-Culture.pdf — 2026-12-09.
- Jeûne avant la vente : §5.

## 3. Qualité de l'eau

- Seuils : §0.9 (table FAO AC182E).
- Renouvellement en bac béton au Nigeria : 1 à 2 fois par semaine — The Fish Site / FAO CASI — https://thefishsite.com/articles/cultured-aquatic-species-north-african-catfish — 2026-12-09.
- Étang à renouvellement : volume total renouvelé une fois tous les 4 jours, biomasse maximale de 40 t/ha — Hecht 2013, p. 472. Bacs géniteurs : environ 20 % du volume renouvelé par jour — FAO AC182E — https://www.fao.org/4/ac182e/AC182E03.htm — 2026-12-09.
- Les problèmes des fermes intensives nigérianes semblent liés à la qualité de l'eau — Hecht 2013, p. 474.
- Ne pas empoissonner dans des bacs en ciment neufs non « curés » (« uncured cement tanks ») — Oladele 2025 — https://soyexcellence.org/wp-content/uploads/2025/07/Catfish-Farming-1.pdf — 2026-12-09.
- Tester l'eau de la source avant d'acheter un terrain : cas de mortalité de 100 % dus à des pH extrêmes — Oladele 2025.
- Sources d'eau des écloseries du Wouri (Cameroun) : forage 65 %, Camwater 27,5 %, puits aménagé 7,5 % ; 72,5 % ne traitent pas l'eau avant usage ; 47,5 % analysent ses paramètres physico-chimiques — Fonkwa et al. 2026 — https://www.m.elewa.org/journals/wp-content/uploads/2026/08/8.Fonkwa.pdf — 2026-12-09.
- Recherche infructueuse : aucune source chiffrée n'a été trouvée pour le pourcentage et la fréquence de renouvellement en bac bâche statique. Une étude nigériane sur la fréquence de renouvellement en bacs béton (Orji & Esabi, ajol.info, *Heterobranchus*) existe, mais l'accès a été refusé (403).
- Pratiques sans appareil de mesure (toutes **HYPOTHÈSE** sauf mention) :
  - Thermomètre (peu coûteux) : relevé à 7 h et à 15 h (confiance élevée pour l'utilité ; les horaires sont un choix).
  - Kit colorimétrique d'aquariophilie pour le pH, NH₃/NH₄ et NO₂, une fois par semaine et en cas d'anomalie (confiance moyenne : disponibilité et prix au Cameroun non vérifiés).
  - Observations à saisir dans l'app : odeur (fraîche, moisie, putride), couleur (claire, verte, brune ou noire), mousse, aliment restant, poissons immobiles en surface ou en position verticale. Les poissons « hanging vertically at the surface » et « staying near the surface in vertical position » sont des signes de maladie bactérienne ou parasitaire — FAO AC378E, Appendix 4 — https://www.fao.org/4/AC378E/AC378E12.htm — 2026-12-09.
  - Règle d'app : odeur putride, eau noire ou mousse persistante → renouveler 30 à 50 % de l'eau et réduire la ration de moitié pour 24 h (confiance moyenne).
  - Coupures d'eau : garder une réserve d'eau (fût ou citerne) égale à au moins 30 % du volume des bacs (confiance faible à moyenne).

## 4. Santé

### 4.1 Maladies et signes observables

| Problème | Signes observables | Source |
|---|---|---|
| Aeromonas hydrophila (bactérie) | Ascite (ventre gonflé) ; mortalité en écloserie jusqu'à 100 % en 3-4 jours ; prolifère dans une eau très polluée | Areola et al. 2024, J. Aquac. Mar. Biol. Ecol., DOI 10.37722/JAMBE.2024203 — https://kosmospublishers.com/wp-content/uploads/2024/01/Managing-Fish-Diseases-of-Clarias-Gariepinus-in-Aquaculture-in-Nigeria.pdf — 2026-12-09 ; Oladele 2025 |
| Infection bactérienne chez des poissons stressés | Organe respiratoire et/ou ventre gonflés et enflammés | FAO AC378E — https://www.fao.org/4/AC378E/AC378E12.htm — 2026-12-09 |
| Myxobactéries / Flavobacterium columnare | Couleur plus claire ; barbillons tordus ou à bout renflé ; taches blanches autour de la bouche ; nageoires effilochées ; poissons verticaux en surface | FAO AC378E |
| Staphylococcus aureus | Poissons « jaunis » (jaunisse) | Oladele 2025 |
| Saprolegnia (champignon) | Touffes cotonneuses blanches, souvent sur la queue ; apparaît souvent après une pêche ou un échantillonnage ; dangereux sous 20 °C | FAO AC378E ; Oladele 2025 |
| Protozoaires (Trichodina, Costia, Chilodonella) et vers (Gyrodactylus, Dactylogyrus) | Corps gris-blanc ; poissons en surface en position verticale ; nageoires déchirées ; ralentissement de croissance | FAO AC378E ; Oladele 2025 ; The Fish Site / FAO CASI |
| « Broken head » / « cracked skull » (crâne fendu) | Fente sur le crâne chez les poissons de plus de 10 cm ; associé à un manque de vitamine C ; forte mortalité | The Fish Site / FAO CASI ; Oladele 2025 ; Areola et al. 2024 |
| Cannibalisme | Disparitions inexpliquées ; écarts de taille | §4.4 |

### 4.2 Traitements (doses sourcées)

| Traitement | Dose / durée | Usage | Source |
|---|---|---|---|
| Bain de sel (NaCl), adultes | 2 % (20 g/L), 60 min, 3 jours | Bactéries | Areola et al. 2024, Table 1 |
| Bain de sel, juvéniles à « jumbo » | 2 %, 30-40 min, 3 jours | Bactéries | Areola et al. 2024 |
| Bain de sel, alevins (fingerlings) | 1,5 % (15 g/L), 20-30 min, 3 jours | Bactéries ; prévention une fois tous les 3-4 jours | Areola et al. 2024 |
| Bain de sel, larves (fry) | 1,5 %, 2-5 min, 3 jours si malades | — | Areola et al. 2024 |
| Préparation | 1 kg de sel dans 50 L = 2 % ; 750 g dans 50 L = 1,5 % ; 500 g dans 50 L = 1 % | — | Areola et al. 2024 |
| Mise en garde | Les larves ou alevins consanguins ne supportent parfois pas 1 % : tester d'abord sur quelques poissons | — | Areola et al. 2024 |
| Sel contre protozoaires et vers externes | Solution à 1-3 %, bain court de 1 à 5 min | Parasites | FAO AC378E |
| Sel en prévention (écloserie) | 100 g/100 L par jour (1 g/L) | Prévention | FAO AC378E |
| Sel contre Columnaris | 1 % pendant 30 min | Désinfection de routine des larves et alevins | résultat de recherche, Academic Journals (JVMAH), « Antibiotic sensitivity and sodium chloride susceptibility patterns of Flavobacterium columnare… » ; non lu en entier |
| Toxicité du sel pour les très jeunes stades | CL50 sur 24 h d'environ 0,61-0,70 g/L pour les larves vésiculées et nageuses | — | résultat de recherche, ScienceDirect S0044848611005187 ; non lu en entier |
| Formol 40 % | Prévention : 1 mL/10 L ; parasites : 2 mL/L pendant 2 min ou 0,2 mL/L pendant 45 min | Parasites, bactéries externes | FAO AC378E |
| Formaldéhyde | 25-50 mg/L | Protozoaires, trématodes | The Fish Site / FAO CASI |

Antibiotiques et produits comme le vert de malachite, la furazolidone et le chloramphénicol : ils figurent dans les documents FAO anciens (AC378E, CASI) mais **ne doivent pas être recommandés par l'app**. **HYPOTHÈSE** réglementaire (confiance élevée) : ces molécules sont interdites chez les animaux destinés à la consommation dans de nombreux pays, dont l'UE. Le statut au Cameroun n'a pas été vérifié ; c'est une lacune. L'app doit renvoyer vers un vétérinaire au-delà du sel.

### 4.3 Mortalité normale par stade

| Stade | Repère | Source |
|---|---|---|
| Œufs | 3-5 % de mortalité dans les heures suivant l'incubation, plus 5-10 % autour de l'éclosion | FAO AC182E |
| Larves | 10-15 % de difformes ; survie de 70-80 % jusqu'à 1 g en écloserie | FAO AC182E |
| Nurserie en étang | 20-30 % de survie (25-35 % selon CASI) | FAO AC182E ; CASI |
| Écloseries du Wouri (Cameroun) | Mortalité de 18-35 % | Fonkwa et al. 2026 |
| Grossissement | 10 % prévus (Ouganda) ; 95 % de survie attendue (Nigeria) ; 30-50 % de survie en fossés (Népal) | Hecht 2013 ; Oladele 2025 ; CASI |

Seuils d'app proposés (**HYPOTHÈSE**, confiance moyenne) : grossissement normal < 0,1 %/jour de l'effectif ; alerte > 0,5 %/jour ou > 3 morts/jour sur 300 poissons ; crise > 2 %/jour.

### 4.4 Tri contre le cannibalisme

- Tri à 4-5 g en trois classes de taille, environ 30 jours après l'empoissonnement en bacs — Hecht 2013, p. 473 — https://www.fao.org/fi/static-media/FI/CDrom/T583/root/17.pdf — 2026-12-09.
- Fréquence : un tri toutes les 2 semaines (G2) donne la plus faible hétérogénéité de taille et le moins de mortalité par cannibalisme, devant un tri toutes les 4 semaines (G4) et l'absence de tri (G0). L'hétérogénéité augmente après le jour 42. Essai à 200 alevins par bac — Mwangi, Jumbe & Ngugi, Kenyatta University, résumé WAS — https://www.was.org/MeetingAbstracts/ShowAbstract/47140 — 2026-12-09. Chiffres de résultats absents du résumé.
- Chez les larves, l'hétérogénéité de taille initiale explique 80,3 % de la variation du cannibalisme ; la parenté joue un rôle secondaire — Baras & Fortune d'Almeida 2001, Aquat. Living Resour. 14(4) — https://agris.fao.org/search/en/records/647362f408fd68d54604ddc9 — 2026-12-09.
- Contre-avis : une étude de Wageningen conclut que la distribution des tailles n'affecte pas la croissance des juvéniles et propose de reconsidérer le tri — résultat de recherche, research.wur.nl (page refusée, 403).
- Le cannibalisme des poissons à croissance rapide (jusqu'à environ 10 g) fait baisser la survie si la récolte des alevins est retardée ; trier sur une table en groupes homogènes — FAO AC182E.
- Un abri synthétique améliore la survie des alevins de *Heterobranchus* en cage : 70,9-74 % contre 64 % ; cannibalisme de 17,3 % — Coulibaly et al. 2007, Belg. J. Zool. 137(2) — https://www.africamuseum.be/publication_docs/Coulibaly%20et%20al%202007%201.pdf — 2026-12-09.
- Règle d'app (**HYPOTHÈSE**, confiance moyenne) : rappel de tri toutes les 2 semaines jusqu'à 50 g, puis toutes les 4 semaines. Alerte si le plus gros poisson de l'échantillon pèse plus de 2 fois le poids moyen ou si le coefficient de variation (CV) dépasse 30 %. Le CV est calculé depuis les pesées individuelles ; une croissance est dite homogène sous 30 % de CV (Koffi 2007, thèse EISMV). Aucune source ne donne d'écart de taille seuil précis ; c'est une lacune.

## 5. Récolte et vente

- Jeûne : « a fasting period of not more than 48 hours prior to slaughter is recommended for C. gariepinus » ; la qualité de la chair baisse quand le jeûne s'allonge ; perte de biomasse maximale (190 g) à 72 h sur des poissons d'environ 2,98 kg (10 poissons pour 500 L) — Orisasona et al. 2018, Trop. Anim. Prod. Invest. 21(1) — https://journals.ui.edu.ng/index.php/tapi/article/download/1727/1388/4676 — 2026-12-09. Règle d'app : arrêter l'aliment 24 à 48 h avant la pêche.
- Pêche partielle : dans les étangs ougandais, il faut éclaircir régulièrement la population pour ne pas dépasser 40 t/ha — Hecht 2013, p. 472. Règle d'app : proposer une vente partielle des plus gros quand la densité approche D_max (§0.8).
- Poids commerciaux :
  - Cameroun, marchés villageois : silure de 400 g minimum à environ 1 500 XAF/kg ; marchés urbains de gros : 2 500 XAF/kg — Brummett & Pouomogne (WorldFish / IRAD), « Small-scale aquaculture business planning in Cameroon » — https://digitalarchive.worldfishcenter.org/bitstreams/bd8e1fcc-2fa7-4687-a1d8-62a27aa85d50/download — 2026-12-09. Le document n'est pas daté ; d'après sa bibliographie, il est d'environ 2006-2008 (**HYPOTHÈSE**, confiance moyenne).
  - Cameroun 2026 : poisson de table en calibre 500 g à 2 000 FCFA/kg — Aquafarm Cameroun — https://aquafarmcameroun.cm/silures.html — 2026-12-09.
  - Afrique centrale : poisson de 500 g vendu vivant 3,3-5,2 USD/kg — The Fish Site / FAO CASI.
  - Nigeria : objectifs de 1,05 à 1,2 kg ; prix bord ferme à Jos de ₦4 000/kg — Oladele 2025.
  - Récolte : de 420 g à plus de 850 g selon le marché — Hecht 2013, p. 474.
  - Grossissement de *Heterobranchus* : adultes de 400-500 g prêts à la vente — Koffi 2007.
- Rendement au fumage (perte de poids) :
  - Fumage au bois : 51,69 % de perte (4,45 kg → 2,15 kg) ; aux briquettes de coques de melon : 42,05 % (4,40 kg → 2,55 kg). Rendement calculé : 48 % et 58 % — résultat de recherche, « Sensory evaluation of African catfish smoked with melon shell briquettes and firewood » (ResearchGate 325552863 / ptcdn.com.ng) ; non lu en entier.
  - Yola (Nigeria), deux fours et un séchoir solaire : 1 kg → 0,3 kg (70 % de perte) ou 0,2 kg (80 %) — résultat de recherche, ResearchGate 322290854 ; non lu en entier.
  - Règle d'app (**HYPOTHÈSE**, confiance moyenne) : poisson fumé = 30 à 55 % du poids frais selon le degré de séchage ; valeur par défaut 40 %.
- Rendement en filet : hybride *H. longifilis* × *C. gariepinus* 43,9 % contre 38,9 % pour *C. gariepinus* — résultat de recherche, thèse Rhodes University (researchrepository.ru.ac.za, handle 4846) ; non lu en entier.
- Poisson braisé : aucune donnée de perte de poids trouvée ; c'est une lacune. **HYPOTHÈSE** (confiance faible) : 25-35 % de perte.

## 6. Cameroun

- Prix des alevins de silure : 60 FCFA pour 5 g, 80 FCFA pour 10 g ; ferme de Mfou (Centre) ; 270 000 alevins par cycle ; livraison en sacs oxygénés dans plus de 10 villes ; paiement Mobile Money — Aquafarm Cameroun — https://aquafarmcameroun.cm/alevins.html et https://aquafarmcameroun.cm/ — 2026-12-09. Survie annoncée de 95 % sur l'accueil, mais « 0 % » sur la page alevins (incohérence du site).
- Prix des alevins vers 2010 : 0,15-0,25 USD pièce au Cameroun ; au Nigeria, 0,1-0,2 USD — The Fish Site / FAO CASI — https://thefishsite.com/articles/cultured-aquatic-species-north-african-catfish — 2026-12-09.
- Ancien budget IRAD : alevin de silure à 125 XAF ; modèle d'étang de 500 m² avec 2 tilapias de 12 g et 1 silure de 7 g par m², cycle d'environ 300 jours — Brummett & Pouomogne (URL §5).
- Aliment, prix public calculé : appel d'offres MINEPIA (PULCCA) pour 10 755 sacs de 15 kg d'aliment extrudé flottant de 2, 3 et 4 mm, livrés à l'Est, en Adamaoua et dans l'Extrême-Nord ; coût prévisionnel HT de 244 590 030 FCFA — https://pridesoft.armp.cm/_lib/file/doc/0903/2024/11/25/CDPM/DAO%20PULCCA%20ALIMENTS.pdf — 2026-12-09. Calculé : 244 590 030 / 10 755 = **22 742 FCFA par sac de 15 kg, soit environ 1 516 FCFA/kg HT livré**. C'est une estimation administrative, pas un prix de marché. Le cahier des charges impose sur l'emballage la taille, le % de protéines, l'IC, les dates, la marque et l'origine, et une humidité de 11 %.
- Aliment, autres repères (non vérifiés) :
  - Annonce Loozap à Yaoundé : aliment local pour silure à 10 000 FCFA le sac de 15 kg ou 1 000 FCFA le kg ; annonce « il y a 2 ans ». Résultat de recherche ; la page n'a pas pu être relue.
  - COSTO Nutrition : sac de 50 kg à 18 000 FCFA (démarrage) et 17 000 FCFA (croissance). Résultat de recherche ; Facebook non lisible.
  - Aliment expérimental à base de larves de mouche soldat noire au Cameroun : 437 à 598 FCFA/kg (Springer s44338-024-00045-8 ; résultat de recherche).
  - Buea, 2025 : maïs à 200 FCFA/kg, farine de poisson à 500 FCFA/kg, prémix à 2 000 FCFA/kg ; poisson frais à 2 500 FCFA/kg (Open J. Anim. Sci. 2025, 15(3) ; résultat de recherche).
- Aliment importé : 100 % des 40 écloseries auditées dans le Wouri utilisent de l'aliment importé ; nourrissage 5 à 6 fois par jour (52,5 %) ou 7 à 14 fois (47,5 %) ; bacs de type « Fastank » (100 %) ; budget biosécurité de 9 à 181 USD — Fonkwa et al. 2026 — https://www.m.elewa.org/journals/wp-content/uploads/2026/08/8.Fonkwa.pdf — 2026-12-09.
- Des aliments spécifiques pour silure existent au Cameroun, au Kenya, au Nigeria, en Afrique du Sud et en Ouganda ; les extrudés flottants ne sont fabriqués qu'au Nigeria, en Afrique du Sud et en Ouganda (situation 2010) — Hecht 2013, p. 471.
- Producteur régional : Raanan Fish Feed West Africa, usine à Prampram (Ghana), aliments tilapia et silure ; aucun prix trouvé (résultat de recherche).
- Marques disponibles au Cameroun et leurs prix au sac : **non trouvés**. Coppens, Skretting, Aller Aqua et Raanan : aucun prix public. C'est une lacune majeure : il faudra des devis de distributeurs à Yaoundé et Douala.
- Problèmes typiques :
  - Contraintes dans le Centre : vol (60 %) et causes zootechniques (25 %) ; à Bertoua : mauvaise gestion de l'étang (45,31 %) — résultats de recherche (ajol.info, IJBCS) ; non lus en entier.
  - Importation d'alevins d'Asie et d'Europe et de provende — résultats de recherche (rapport JICA 2023 ; étude récente) ; non lus en entier.
  - Faible biosécurité : taux d'adoption de 61,19 %, d'observance de 65,95 % — Fonkwa et al. 2026.
- Coupures d'eau et d'électricité, saisonnalité des prix et des alevins : **aucune donnée chiffrée trouvée** ; c'est une lacune. **HYPOTHÈSE** (confiance moyenne) : la période des fêtes de fin d'année est une forte période de demande ; à vérifier auprès du client.
- Coûts : l'aliment représente 75-85 % des coûts en grossissement en bacs ; aliment et engrais : 54 % en étangs périurbains au Cameroun contre 22 % en rural — The Fish Site / FAO CASI.

## 7. Paramétrage multi-espèces

| Paramètre | *Clarias gariepinus* | *Oreochromis niloticus* (tilapia du Nil) | *Heterobranchus longifilis* | Hybride (*Heterobranchus* × *Clarias*, « heteroclarias ») |
|---|---|---|---|---|
| Ration % PV/j | Tables §0.3 et §0.3b | 20 % (<0,5 g) ; 11 % (1 g) ; 6,5 % (2-10 g) ; 4,6 % (15 g) ; 3,6 % (30 g) ; 3 % (60 g) ; 2,6 % (100 g) ; 2,2 % (175 g) ; 1,8 % (300 g) ; 1,5 % (400 g) — FAO Table 26b (Orachunwong et al. 2001) | Non trouvé. **HYPOTHÈSE** : utiliser la table *Clarias* (confiance faible à moyenne) | Non trouvé. **HYPOTHÈSE** : table *Clarias* (confiance moyenne) |
| Repas/jour | §0.5 | 6 (<2 g) ; 5 (2-15 g) ; 4 (30-100 g) ; 3 (≥175 g) — FAO Table 26b | **HYPOTHÈSE** : comme *Clarias* | **HYPOTHÈSE** : comme *Clarias* |
| Granulé | §0.3b | <0,6 mm (<0,5 g) ; 0,6-1,0 (0,5-1 g) ; 1,4-2,4 (2 g) ; 2,4 (10-15 g) ; 3,2 (30-60 g) ; 4,8 (100 g) ; 4,8-6,0 (175 g) ; 6-8 (300 g) ; 8-10 (400 g) — FAO Table 26b | — | — |
| Protéines | §0.3b | 24-34 % pour les extrudés en cage — The Fish Site, ongrowing | — | — |
| FCR | 1,1-1,6 en bacs (Hecht 2013) | Extrudé, cage : 1,2-1,5 (alevins) et 1-1,2 (grossissement) ; granulé : 1,5-2,5 (Égypte) ; 1,4-1,8 (cages, Thaïlande) | 3,57 (alevins en cage, aliment local, 90 j) — Coulibaly et al. 2007 | Non trouvé en grossissement ; 2,57 dans un essai d'additif sur alevins (résultat de recherche, Irabor et al. 2021) |
| Durée du cycle | §0.4 | Mâles : 400-500 g en 5 à 8 mois en étang selon la température | 0,1 g → 50 g en 2-3 mois ; grossissement de 3 à 6 mois d'âge jusqu'à 400-500 g — Koffi 2007 (citant Legendre 1991) | 7,5 g → 880 g en 24 semaines en étang, survie de 97,3 % (résultat de recherche, AJBS 520) |
| Température | 26-28 °C (FAO AC182E) | Préférence 31-36 °C ; létal à 11-12 °C et 42 °C (FAO, résultat de recherche) | — | — |
| Densités | §0.8 | Bacs : 200/m² (100-250 g) et 100/m² (>250 g) ; cages : 50-200/m³ (>250 g) — FAO Table 28 ; RAS : 60-120 kg/m³ — The Fish Site | Cage : 100/m³ est la meilleure densité pour les alevins (100 à 1 000 testés) — Coulibaly et al. 2007 | — |
| Taille commerciale | 400 g (Cameroun rural) à 1 kg et plus (Nigeria) | 150 g minimum au village (Cameroun) — Brummett & Pouomogne | 400-500 g — Koffi 2007 | — |
| Croissance relative | Référence | — | Moins rapide que *H. bidorsalis*, très cannibale — Koffi 2007 | Croissance des hybrides « nettement supérieure » à celle des parents (Legendre et al. 1992, cité par Koffi 2007) ; résultats contradictoires selon les études (résultats de recherche) |

Sources du tableau 7 :
- FAO, « Table 26. A simplified feeding guide for different size classes of Nile tilapia » — https://fao.org/fileadmin/user_upload/affris/img/Niletilapia_table/table_26.pdf — 2026-12-09.
- FAO, « Table 28. Feeding table for tilapia using formulated feed under intensive farming system » — https://www.fao.org/fileadmin/user_upload/affris/docs/tilapiaT28.pdf — 2026-12-09. Le PDF extrait est mal aligné ; seules les densités ont été reprises.
- El-Sayed 2013, « On-farm feed management practices for Nile tilapia in Egypt », FAO T583, p. 101-102 et suivantes — https://www.fao.org/fishery/docs/CDrom/T583/root/04.pdf — 2026-12-09.
- Bhujel 2013, « … Nile tilapia in Thailand », FAO T583 — https://www.fao.org/fishery/docs/CDrom/T583/root/06.pdf — 2026-12-09.
- The Fish Site, « A guide to farming tilapia: ongrowing techniques » — https://thefishsite.com/articles/a-guide-to-farming-tilapia-ongrowing-techniques — 2026-12-09.
- Koffi K. E. 2007, thèse EISMV n° 7, Dakar — https://beep.ird.fr/collect/eismv/index/assoc/TD07-7.dir/TD07-7.pdf — 2026-12-09.
- Coulibaly et al. 2007 — https://www.africamuseum.be/publication_docs/Coulibaly%20et%20al%202007%201.pdf — 2026-12-09.

Structure de données conseillée (**HYPOTHÈSE** de conception, confiance élevée) : une table `species_profile` contenant `ration_table[temp][weight_class]`, `feeding_frequency[weight_class]`, `pellet_size[weight_class]`, `protein[weight_class]`, `growth_curve_default[]`, `fcr_thresholds`, `water_thresholds` et `market_weights`. Le tilapia est la seule autre espèce à disposer d'une table sourcée complète. Pour *Heterobranchus* et l'hybride, l'app reprend la table *Clarias* et affiche « données provisoires ».

---

## 8. Liste des sources lues (≥ 12 distinctes)

1. FAO AFFRIS, Table 9, ration du silure — https://www.fao.org/fileadmin/user_upload/affris/docs/North_African_Catfish/English/table_9.htm
2. Hecht T. 2013, FAO Fisheries Technical Paper 583, p. 463-479 — https://www.fao.org/fi/static-media/FI/CDrom/T583/root/17.pdf
3. The Fish Site, reprise de la fiche FAO CASI « North African catfish » — https://thefishsite.com/articles/cultured-aquatic-species-north-african-catfish
4. Alltech Coppens, Catfish 2022-2023 (tables d'alimentation et analyses) — https://www.alltechcoppens.com/uploads/EN-CATFISH-2023_2023-02-02-122952_fnjy.pdf?v=1675340992
5. Oladele O. O. 2025, « Catfish farming: avoiding pitfalls » (Soy Excellence) — https://soyexcellence.org/wp-content/uploads/2025/07/Catfish-Farming-1.pdf
6. Jauncey, Sorensen & Areola 2007, « A short handbook — catfish feed for Nigeria » — https://www.aquafeed.com/documents/15/1221089997_1.pdf
7. NAERLS 2002, Extension Bulletin 152 — https://naerls.gov.ng/wp-content/uploads/2022/11/Feed-Formulation-and-Feeding-Practices-in-Nigeria-Fish-Culture.pdf
8. FAO AC182E, « Mass production of fry and fingerlings of the African catfish » — https://www.fao.org/4/ac182e/AC182E03.htm
9. FAO AC378E, Manual on seed production of African catfish, Appendix 4 — https://www.fao.org/4/AC378E/AC378E12.htm
10. Areola et al. 2024, « Managing fish diseases of Clarias gariepinus in aquaculture in Nigeria » — https://kosmospublishers.com/wp-content/uploads/2024/01/Managing-Fish-Diseases-of-Clarias-Gariepinus-in-Aquaculture-in-Nigeria.pdf
11. Aller Aqua, page « African catfish — West Africa » — https://www.aller-aqua.com/species/african-catfish-west-africa/
12. Aquafarm Cameroun (alevins, poissons de table) — https://aquafarmcameroun.cm/alevins.html ; https://aquafarmcameroun.cm/silures.html
13. MINEPIA / ARMP, appel d'offres PULCCA pour l'aliment poisson, 2024-2025 — https://pridesoft.armp.cm/_lib/file/doc/0903/2024/11/25/CDPM/DAO%20PULCCA%20ALIMENTS.pdf
14. Brummett & Pouomogne, WorldFish / IRAD — https://digitalarchive.worldfishcenter.org/bitstreams/bd8e1fcc-2fa7-4687-a1d8-62a27aa85d50/download
15. Fonkwa et al. 2026, J. Appl. Biosci. 222 — https://www.m.elewa.org/journals/wp-content/uploads/2026/08/8.Fonkwa.pdf
16. Orisasona et al. 2018, effet du jeûne — https://journals.ui.edu.ng/index.php/tapi/article/download/1727/1388/4676
17. Mwangi, Jumbe & Ngugi, résumé WAS sur la fréquence de tri — https://www.was.org/MeetingAbstracts/ShowAbstract/47140
18. Baras & Fortune d'Almeida 2001 (AGRIS) — https://agris.fao.org/search/en/records/647362f408fd68d54604ddc9
19. FAO, tables tilapia 26 et 28 — https://fao.org/fileadmin/user_upload/affris/img/Niletilapia_table/table_26.pdf ; https://www.fao.org/fileadmin/user_upload/affris/docs/tilapiaT28.pdf
20. El-Sayed 2013 et Bhujel 2013, FAO T583 — https://www.fao.org/fishery/docs/CDrom/T583/root/04.pdf ; https://www.fao.org/fishery/docs/CDrom/T583/root/06.pdf
21. The Fish Site, ongrowing du tilapia — https://thefishsite.com/articles/a-guide-to-farming-tilapia-ongrowing-techniques
22. Koffi 2007, thèse EISMV — https://beep.ird.fr/collect/eismv/index/assoc/TD07-7.dir/TD07-7.pdf
23. Coulibaly et al. 2007, Belg. J. Zool. — https://www.africamuseum.be/publication_docs/Coulibaly%20et%20al%202007%201.pdf
24. Skretting, Catfish Pelletized — https://skretting.com/en-gm/feed-and-services-for-aquaculture/catfish-pelletized-56568

Sources vues seulement dans des extraits de recherche, sans lecture complète (à vérifier avant usage en production) : études sur le fumage (ResearchGate 325552863 et 322290854), toxicité du sel pour les larves (ScienceDirect), sel contre Columnaris (Academic Journals), hybride en étang (AJBS 520), fillet yield de l'hybride (Rhodes University), contraintes au Centre et à Bertoua (IJBCS), annonces de prix Loozap et COSTO.

Recherches ou accès en échec : IRD Horizon (en maintenance) ; Kenyatta University (connexion refusée) ; Wageningen et AJOL Orji & Esabi (403) ; Facebook COSTO ; core.ac.uk sur le fumage (403) ; aucun prix public des marques Coppens, Skretting, Aller Aqua ou Raanan au Cameroun.
