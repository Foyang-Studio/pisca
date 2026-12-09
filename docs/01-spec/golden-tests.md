# Catalogue des golden tests

Les exemples chiffrés des sources deviennent des tests de référence des moteurs (`core:domain`, 100 % de couverture, annexe §3.2).
**Règle** : si un test diverge, le calcul est faux ou la source a été mal lue. **On enquête avant de modifier le test.**

Le 2026-12-09, chaque cas ci-dessous a été **recalculé** à partir des formules et des hypothèses de la source (script Python en phase 1). Les écarts trouvés sont signalés.

## Conventions
- Montants en entiers XAF (unités mineures, 0 décimale). Arrondi **au franc le plus proche, une seule fois, sur le résultat final** de chaque poste. Les grilles de sensibilité de C §1.5 montrent des écarts de ±1 F dus à des arrondis intermédiaires : la tolérance est de **±1 F** sur ces cellules, et de 0 F partout ailleurs.
- Poids en grammes (`Long` ou `Double` borné : ce ne sont pas des montants) ; biomasse en kg, arrondie à 0,1 kg à l'affichage seulement.
- Les tests ne lisent jamais l'horloge réelle : la date est injectée.

## G1 — RationEngine : table FAO (A §0.3)
| # | Entrée | Attendu | Note |
|---|---|---|---|
| G1.1 | Pour chaque température (16 à 32 °C) et chaque point d'appui de poids (5,5 ; 17,5 ; 37,5 ; 75 ; 200 ; 550 g) | La valeur exacte de la table (54 cas) | Points d'appui |
| G1.2 | W = 200 g, T = 28 °C | 3,5 % | Exemple de 05 §6 : « 1 000 poissons de 100-300 g à 28 °C → 3,5 % » |
| G1.3 | W = 375 g (milieu de 200 et 550), T = 28 °C | Interpolation linéaire en poids entre 3,5 et 3,1 → 3,3 % | Choix d'interpolation : à figer par ADR (linéaire ou en log du poids) ; le test suit l'ADR |
| G1.4 | W = 200 g, T = 27 °C | Milieu de 3,2 et 3,5 → 3,35 % | Interpolation en température |
| G1.5 | W = 600 g, T = 28 °C | 3,1 % (bord de table jusqu'à 800 g) | — |
| G1.6 | W = 900 g | 1,5 % (milieu de 1,4-1,6, table Oladele) | Au-delà de 800 g |
| G1.7 | T = 34 °C | Ligne 32 °C, plus l'alerte température | Hors bornes |
| G1.8 | T = 15 °C | Ligne 16 °C, plus « alimentation très réduite » | Hors bornes |
| G1.9 | **Exemple de 05 §8** : N = 238, W = 600 g, T = 28 °C, k = 1, 2 repas | Biomasse 142,8 kg ; 4,43 kg/j ; **2,2 kg par repas** (arrondi d'affichage) ; granulé 6 mm | Recalculé : 142,8 × 3,1 % = 4,427 kg |
| G1.10 | Même cas, mode économie (k = 0,75) | 3,32 kg/j | — |
| G1.11 | Boîte de 180 g, repas de 2,21 kg | 12,3 boîtes → affichage « 12 boîtes » (arrondi à la demi-boîte : 12,5 ? à figer) | 05 §8 affiche « 12 boîtes ». La règle d'arrondi sera fixée en phase 2 (lisibilité) |

## G2 — FcrCalculator (A §0.6-0.7)
| # | Entrée | Attendu |
|---|---|---|
| G2.1 | **Oladele** : 500 juvéniles à 6 g (3 kg), 551,07 kg d'aliment, 498,75 kg produits | IC = 551,07 / 495,75 = **1,1116** (≈ 1,11) |
| G2.2 | IC = 1,2 / 1,4 / 1,7 | Classes bon / moyen / mauvais (seuils 1,2 et 1,6 du pack) |
| G2.3 | Période avec morts retirés et ventes | Le dénominateur inclut B_morts et B_vendue |

## G3 — GrowthModel (A §0.4)
| # | Entrée | Attendu |
|---|---|---|
| G3.1 | Courbe terrain, jours 0, 14, 28… 168 | Les 13 points exacts de la source |
| G3.2 | Courbe terrain, jour 7 | 6 × exp(ln(22/6)/2) = **11,49 g** (interpolation par taux de croissance spécifique) |
| G3.3 | Poids visé 500 g, courbe terrain | Atteint entre le jour 98 (425 g) et le jour 112 (513 g) : jour ≈ 110,1 |
| G3.4 | Courbe optimale, poids visé 500 g | Jour ≈ 76 (A §0.4 : « environ 76 jours ») |
| G3.5 | Pesée à 700 g au jour 126 (courbe : 605 g) | Recalage : la suite part de 700 g ; date du poids cible avancée |

## G4 — StockEstimator (A §0.1, 05 §8)
| # | Entrée | Attendu |
|---|---|---|
| G4.1 | **Reprise de 05 §8** : N0 = 300, morts 22, vendus 40 | N = **238** ; la fourchette contient 238 |
| G4.2 | Même cas, sans comptage depuis le départ | Fourchette plus large que G4.3 |
| G4.3 | Même cas, avec un comptage total de 236 il y a 2 jours | N = 236 ; fourchette resserrée |
| G4.4 | Morts + vendus > N0 | Refus (erreur de validation) |
| G4.5 | Mortalité par défaut sur 200 jours | Survie = (1 − 0,0005)^200 ≈ 0,905 |

Le modèle d'incertitude (largeur de la fourchette selon les jours écoulés depuis le dernier comptage ou la dernière pesée) est fixé par ADR en phase 3. G4.2 et G4.3 testent l'ordre (plus large, plus étroite) ; les valeurs exactes seront ajoutées avec l'ADR.

## G5 — Densité (A §0.8)
| # | Entrée | Attendu |
|---|---|---|
| G5.1 | 300 poissons, survie 0,9, 500 g visés, D_max 40 kg/m³ | Biomasse finale 135 kg ; volume conseillé **3,375 → « 3,4 m³ »** |
| G5.2 | Bac de 4 m³, 142,8 kg | 35,7 kg/m³ (le prototype affiche « 36 / 40 ») |

## G6 — FeedForecaster (A §0.6)
| # | Entrée | Attendu |
|---|---|---|
| G6.1 | Oladele : 500 poissons depuis 6 g, courbe terrain, 24 semaines, survie 95 % | Ordre de grandeur de **551 kg** ; tolérance à fixer en phase 3 après le premier calcul (la ration FAO et la table Oladele diffèrent) |
| G6.2 | Stock 21 kg de 6 mm, consommation 4,4 → 4,9 kg/j, délai fournisseur 2 j, marge 1 j (exemple du prototype) | Rupture le 14 décembre, commande avant le 11 décembre ; besoin de 62 kg jusqu'au 22 décembre → 41 kg → **3 sacs de 15 kg** |
| G6.3 | Sacs = ceil((besoin − stock) / poids du sac) | Arrondi supérieur à chaque granulé |

## G7 — CostEngine et TaxEngine (C §1.2-1.5) — le cas central

Hypothèses de C §1.2 :
- kg vendus = N × 0,9 × 0,8 ;
- kg d'aliment = (kg vendus − N × 0,01) × IC ;
- divers = 3 % de la somme des charges hors IGS ;
- **IGS = barème annuel appliqué au chiffre d'affaires × 2 cycles, divisé par 2**.

| # | Cas | CA | Charges | Résultat | Coût de revient / kg | IGS du cycle |
|---|---|---|---|---|---|---|
| G7.1 | **300 poissons, base** (IC 1,3 ; aliment 1 300 F ; vente 2 300 F) | 496 800 | 488 426 | **+8 374** | **2 261** | 15 000 (classe 2) |
| G7.2 | 1 000 poissons, base | 1 656 000 | 1 759 634 | −103 634 | 2 444 | 75 000 (classe 6) |
| G7.3 | 5 000 poissons, base | 8 280 000 | 8 350 435 | −70 435 | 2 320 | 250 000 (classe 8) |
| G7.4 | **300 poissons, bien géré** (IC 1,15 ; 1 200 F ; 2 500 F) | 540 000 | 425 415 | **+114 585** | **1 970** | 20 000 (classe 3) |
| G7.5 | 1 000 poissons, bien géré | 1 800 000 | 1 532 931 | +267 069 | 2 129 | 75 000 (classe 6) |
| G7.6 | 5 000 poissons, bien géré | 9 000 000 | 7 216 920 | +1 783 080 | 2 005 | 250 000 (classe 8) |

**Barème** : celui du `CountryPack` CM 1.0.0 (barème officiel 2025-2026, `conformite-cameroun.md` §1.2), sans CGA. Le test lit le barème dans le pack et enregistre sa version.

**Contrôle de cohérence avec la source** : avec le barème de la recherche C (IGS 10 000 ; 62 500 ; 350 000), le même modèle retrouve **exactement** les six lignes de C §1.3-1.4 (483 426 ; 1 747 134 ; 8 450 435 ; 425 415 ; 1 520 431 ; 7 316 920). Le modèle de calcul est donc validé ; seules changent les valeurs d'IGS. Ce cas « barème C » est gardé comme test de non-régression du modèle, avec un pack de test.

**Grille de sensibilité, 300 poissons** (résultat du cycle en F ; IGS 15 000, classe 2, constant sur la grille). Tolérance ±1 F (voir Conventions).

| IC \ prix de l'aliment | 700 | 1 000 | 1 300 | 1 600 |
|---|---:|---:|---:|---:|
| 1,1 | +210 213 | +137 814 | +65 415 | −6 983 |
| 1,3 | +179 498 | +93 936 | +8 374 | −77 188 |
| 1,6 | +133 426 | +28 119 | −77 188 | −182 495 |
| 2,0 | +71 997 | −59 637 | −191 271 | −322 905 |

**Effet du prix de vente** (scénario de base ; l'IGS est recalculé, car la classe change avec le CA) :

| Prix de vente | 300 | 1 000 | 5 000 |
|---|---|---|---|
| 2 000 F/kg | −56 426 (IGS 15 000) | −319 634 (75 000) | −1 150 435 (250 000) |
| 2 500 F/kg | +46 574 (20 000) | +40 366 (75 000) | +649 565 (250 000) |
| 2 800 F/kg | +111 374 (20 000) | +256 366 (75 000) | +1 479 565 (500 000) |

**Conséquence** : G7 est un **test d'intégration CostEngine + TaxEngine**. Un cas de franchissement de classe est obligatoire (300 poissons de 2 300 à 2 500 F/kg : classe 2 → 3).

**Survie de 70 %** (C §1.5) : la source donne 2 352 F/kg ; le modèle donne 2 380 avec l'IGS de C, **2 410** avec le barème officiel (IGS 15 000). L'écart avec la source reste **non expliqué** (avec un IGS nul, on obtient 2 350, proche mais pas exact). Cas `pending` : le test retiendra 2 410 une fois l'hypothèse de C sur les kg d'aliment clarifiée en phase 3.

## G8 — CashflowForecaster (C §1.6)
| # | Entrée | Attendu |
|---|---|---|
| G8.1 | 300 poissons, base, courbe 10 → 40 → 110 → 230 → 400 → 600 → 800 g | Cumul fin de mois : −29 000 ; −47 705 ; −85 508 ; −146 210 ; −228 543 ; −321 947 ; **−411 970** ; après la vente +74 830 |
| G8.2 | Sacs de 15 kg par mois | 0,8 ; 1,7 ; 2,9 ; 4,0 ; 4,6 ; 4,4 |
| G8.3 | Mois le plus tendu | Mois 6 |

La répartition mensuelle exacte des charges fixes dans C §1.6 doit être reconstituée en phase 3 (premier calcul) ; le test d'arrivée (−411 970) fait foi.

## G9 — Santé (A §4.2, 05 §4.F)
| # | Entrée | Attendu |
|---|---|---|
| G9.1 | Bain à 2 %, 200 L | **4 kg** de sel, 60 min, 3 jours (adultes) |
| G9.2 | Bain à 2 %, bac de 3 200 L | 64 kg (et suggestion du fût) |
| G9.3 | Alevins, 50 L | 750 g (1,5 %), 20 à 30 min |
| G9.4 | Tous les textes affichés (FR et EN) | Aucun terme de la liste noire du pack |

## G10 — Mortalité (A §4.3)
| # | Entrée | Attendu |
|---|---|---|
| G10.1 | 300 poissons, 4 morts en un jour | Alerte (> 3 morts/jour pour 300 ; > 0,5 %/jour) |
| G10.2 | 300 poissons, 7 morts en un jour | Crise (> 2 %/jour) |
| G10.3 | Coût d'un mort au jour 142 (05 §2 : « −1 450 F ») | Alevin + aliment consommé par poisson à date. La valeur exacte dépend des données ; on teste la formule |

## G11 — Ferme d'Audrey (après le recueil)
Ses chiffres réels (questionnaire `recueil-audrey.md`) deviennent un scénario complet de bout en bout : reprise → jumeau → ration → coût. Ce test part d'une **base vide sans doublure**, avec les vrais dépôts et les vrais cas d'usage (méthode FOYANG). Ajouté dès réception, au plus tard en M2.
