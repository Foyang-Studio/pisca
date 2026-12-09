# Conception produit : Pisca (nom de travail)

> « Le cahier de l'éleveur qui calcule, prévoit et conseille. »
> Premier client : Audrey Aqua Fish (Cameroun) : 300 silures en bacs hors-sol, premier cycle en cours, premières ventes faites.
> Ensuite : tout pisciculteur (silure, tilapia), d'abord en Afrique francophone puis anglophone, avec le pays, la devise et l'espèce en paramètres.
> Sources : `research/A` (zootechnie), `research/B` (marché), `research/C` (finances), `research/D` (stack). Tout chiffre non sourcé est une HYPOTHÈSE.

---

## 1. Le vrai métier (au-delà de « gérer l'entreprise »)

Une éleveuse de silures n'a pas besoin d'un logiciel de comptabilité. Elle a besoin de **répondre chaque jour, sans calculer, à sept questions** dont dépend sa survie économique :

| # | Question de l'éleveuse | Ce qui se passe aujourd'hui | Ce que l'app répond |
|---|---|---|---|
| 1 | Combien je donne à manger, à quel bac, à quelle heure, quel granulé ? | Au jugé, souvent trop. Or l'aliment = 69-85 % du coût (C §0, B §0) | La ration exacte de chaque repas en kg, ou en « boîtes » si l'éleveuse dose avec une boîte de mesure |
| 2 | Quand dois-je racheter de l'aliment, combien de sacs, et aurai-je l'argent ? | Rupture découverte le jour J ; achat au prix fort | Une date de commande, un nombre de sacs par taille de granulé, et un « il te manque X F » |
| 3 | Combien de poissons ai-je vraiment, et combien pèsent-ils ? | Inconnu, et cette ignorance cache le vol. Le vol est cité par 60 % des éleveurs comme contrainte dans le Centre du Cameroun (A §6) | Un jumeau du bac : effectif, poids moyen et biomasse estimés avec une fourchette, recalés à chaque pesée |
| 4 | Est-ce que je gagne de l'argent ? Combien me coûte un kg ? | Non su avant la fin du cycle. « I was shocked to make less than… » (B §6) | Coût de revient au kg **en direct**, marge prévue du lot, point mort |
| 5 | À quel prix vendre, à qui, et qui me doit de l'argent ? | Crédit oral, impayés. 40 % des vendeurs enquêtés au Nigeria subissent des impayés (B §6) | Prix plancher, reçus numérotés, carnet de crédit, relances WhatsApp préremplies |
| 6 | Mes poissons vont-ils bien ? Que faire s'ils meurent ? | Panique, produits interdits, voisins | Un guide signes → causes → gestes, des doses de sel calculées pour le volume du bac, et une alerte de mortalité chiffrée en FCFA |
| 7 | Comment ne jamais manquer d'argent et vendre chaque mois ? | 410 000 F sortent avant la première vente pour 300 poissons (C §1.6) | Une trésorerie prévisionnelle sur 12 mois et un plan d'empoissonnements décalés |

**Le constat central de la recherche :** aux prix camerounais courants, un cycle mal conduit est à l'équilibre ou en perte. Un cycle bien conduit gagne 16 à 21 % (C §1.3-1.4). L'écart entre les deux tient à trois leviers : **l'indice de consommation (IC), le prix d'achat de l'aliment et le prix de vente**. Pour 300 poissons, passer d'un IC de 1,6 à 1,2 rapporte environ 70 000 à 85 000 F par cycle, aliment à 1 300 F/kg (C §1.5). **L'app existe pour déplacer ces trois leviers.** Toute fonction qui ne les sert pas, directement ou en les mesurant, est secondaire.

## 2. Principes de conception (non négociables)

1. **Un geste par saisie.** « Nourri ✓ » : un tap, qui enregistre la ration conseillée. Pour un mort : un tap, puis une cause facultative. Pour une vente : 4 champs au plus. La concurrence est critiquée pour ses « too many clicks » (B §1.2).
2. **Tout se traduit en FCFA.** Un poisson mort affiche « −1 450 F » : son alevin plus l'aliment déjà mangé. Un repas trop copieux affiche ce qu'il a coûté. L'argent est la langue commune de l'éleveuse et du comptable.
3. **Hors ligne d'abord, données à soi.** L'app est entièrement fonctionnelle sans réseau. Elle offre l'export complet et la sauvegarde locale à tout moment. Après la fermeture de Kippa, qui a fait perdre leurs données aux utilisateurs, c'est un argument de vente (B §2).
4. **Chaque alerte dit quoi faire, quand, combien et pourquoi**, avec la source du conseil. Jamais d'alerte sans action.
5. **Honnête sur l'incertitude.** Les estimations (poids, effectif, marge) s'affichent avec une fourchette qui se resserre quand on pèse et compte. Pas de promesse de « 1 kg en 4 mois » (A §0.4).
6. **Paramétrable sans code.** Pays, devise, langue, espèce, régime fiscal, mentions des reçus, tables de ration, seuils : tout est **donnée** (packs JSON versionnés), rien n'est en dur.
7. **Deux niveaux de lecture.** Une vue « Aujourd'hui » pour agir en 30 secondes, des vues « Argent » et « Bacs » pour comprendre. L'employé ne voit que la première.

## 3. Personas

| Persona | Rôle | Besoin dominant | Appareil |
|---|---|---|---|
| **Audrey, gérante** (acheteuse et utilisatrice) | Décide, vend, achète, encaisse | Savoir si elle gagne, ne jamais manquer d'aliment ni d'argent, être payée | Android milieu de gamme, réseau intermittent |
| **Le nourrisseur** (employé ou membre de la famille) | Nourrit, renouvelle l'eau, signale les morts | Savoir quoi faire maintenant, sans lire de chiffres | Android d'entrée de gamme, parfois partagé |
| **Le fondateur, ou un comptable ou conseiller** | Suit, analyse, prépare les dossiers | Comptes par lot, exports, dossier de crédit | Desktop Windows ou navigateur |
| Plus tard : **le technicien d'un programme** (PD-CVEP, PEA-Jeunes, coopérative) | Suit 20 à 500 fermes | Indicateurs comparés, alertes | Web |

## 4. Carte fonctionnelle complète

Légende de la colonne **V** : **1** = MVP (Audrey), **1+** = version commerciale, **2** = après lancement.

### A. Accueil et paramètres
| Fonction | V | Détail |
|---|---|---|
| Accueil en 2 minutes | 1 | Pays → devise, langue et régime fiscal proposés automatiquement ; espèce ; bacs (forme et dimensions → volume d'eau calculé) |
| **Reprise en cours de cycle** | 1 | Pour Audrey : date d'empoissonnement, nombre de départ, morts et ventes connus, poids estimé aujourd'hui, dépenses déjà faites (aliment, alevins). L'app reconstitue le lot et ses coûts sans exiger l'historique complet |
| Packs pays | 1 | Cameroun (XAF, IGS, MoMo et OM) fourni ; packs Côte d'Ivoire, Sénégal, Bénin, Nigeria et Kenya en 1+ |
| Packs espèce | 1 | *Clarias gariepinus* complet ; tilapia du Nil en 1+ ; hybride et *Heterobranchus* marqués « données provisoires » (A §7) |
| Unités | 1 | kg ou sacs, g, m³ ou litres ; boîte de mesure étalonnée (« 1 boîte = 180 g ») |

### B. Bacs et lots (le jumeau)
| Fonction | V | Détail |
|---|---|---|
| Fiche bac | 1 | Volume, type (béton, bâche, plastique, étang, cage), lot en cours, densité en kg/m³ comparée au maximum conseillé (40 kg/m³ en bac statique, HYPOTHÈSE de A §0.8) |
| Lot (cycle) | 1 | Effectif vivant `N0 − morts − vendus`, poids moyen (dernière pesée, sinon courbe recalée), biomasse avec fourchette, jour du cycle, date de récolte prévue au poids cible |
| Courbe de croissance | 1 | Courbe prévue (terrain ou optimale, A §0.4) contre pesées réelles, recalée par le taux de croissance spécifique |
| Valeur sur pied | 1 | Biomasse × prix de vente moyen, comparée au coût engagé |
| Tri et dédoublement | 1+ | Diviser un lot en sous-lots par taille et transférer entre bacs ; coûts répartis au prorata |
| Plusieurs lots par bac | 2 | Polyculture tilapia et silure |

### C. Alimentation
| Fonction | V | Détail |
|---|---|---|
| Plan de repas du jour | 1 | Pour chaque bac : heure, ration en kg (et en boîtes), granulé (mm). Calcul : `biomasse × %ration(poids, T°) × k_appétit / nb_repas` (A §0.2-0.5) |
| « Nourri » en un geste | 1 | Enregistre la ration conseillée ; appui long pour corriger la quantité |
| Appétit observé | 1 | 3 boutons : tout mangé vite, reste d'aliment, refus. Ajuste `k_appétit` (±10 %) ; un refus déclenche une alerte eau ou santé (A §0.2) |
| Mode « économie d'aliment » | 1 | `k = 0,75` de la satiété, le meilleur IC selon Jauncey (A §0.2) |
| Jeûne avant récolte | 1 | Arrêt automatique de la ration 24 à 48 h avant la pêche (A §5) |
| Rappels de repas | 1 | Notifications locales aux heures du plan |
| IC en continu | 1 | IC de la période entre deux pesées, comparé aux repères bon ≤ 1,2 et mauvais > 1,6 (A §0.7) |

### D. Stock d'aliment et achats
| Fonction | V | Détail |
|---|---|---|
| Stock par produit | 1 | Marque, granulé (mm), protéines (%), poids du sac, prix ; entrées par achat, sorties par repas |
| **Jours d'autonomie** | 1 | `stock / consommation prévue`, par taille de granulé, puisque la taille change avec la croissance |
| **Plan d'achat** | 1 | Prévision jusqu'à la récolte (somme des rations sur la courbe, A §0.6), ventilée par granulé → nombre de sacs, date limite de commande = rupture − délai fournisseur − 7 j |
| Lien avec la trésorerie | 1 | « Il te faudra 13 sacs (≈ 253 000 F) d'ici le 20 janvier ; tu as 180 000 F → il manque 73 000 F » (règle R1-R3, C §8) |
| Comparateur de fournisseurs | 1+ | Prix au kg, prix au kg de protéine, IC observé par marque, donc **coût d'aliment par kg de poisson produit** par marque |
| Fraîcheur | 1+ | Date de péremption, alerte au-delà de 14 jours de stockage (A §0.6) |

### E. Eau
| Fonction | V | Détail |
|---|---|---|
| Relevé en 10 secondes | 1 | Pictogrammes : odeur, couleur, mousse, comportement en surface ; mesures facultatives (T°, pH, NH₃, NO₂, O₂) |
| Seuils et alertes | 1 | Table FAO (A §0.9) ; une odeur putride ou une eau noire → renouveler 30-50 % et réduire la ration de moitié pendant 24 h |
| Plan de renouvellement | 1 | Fréquence par bac, rappel, journal des renouvellements |
| Coupure d'eau | 1+ | Réserve conseillée ≥ 30 % du volume des bacs (A §3, HYPOTHÈSE) ; mode « crise » : ration réduite, ordre des priorités |
| Sonde connectée | 2 | Lecture d'une sonde bon marché (Bluetooth) si le marché la justifie (B §7) |

### F. Santé et mortalité
| Fonction | V | Détail |
|---|---|---|
| Mort en un geste | 1 | Nombre et cause facultative ; le coût perdu s'affiche en FCFA |
| Alertes de mortalité | 1 | Normal < 0,1 %/j ; alerte > 0,5 %/j ou > 3 morts/j sur 300 ; crise > 2 %/j (A §4.3, HYPOTHÈSE) |
| **Guide signes → causes → gestes** | 1 | Arbre visuel hors ligne : ventre gonflé, taches blanches, touffes cotonneuses, crâne fendu, poissons verticaux en surface… (A §4.1) → gestes |
| **Doses calculées** | 1 | Bain de sel à 2 % : « pour ton bac de 3 200 L : 64 kg de sel… ou plutôt un bain dans un fût de 200 L : 4 kg, 60 min, 3 jours » (A §4.2). Aucune molécule interdite proposée, un renvoi vers un vétérinaire au-delà du sel |
| Journal des traitements | 1 | Produit, dose, durée, coût affecté au lot |
| Tri contre le cannibalisme | 1+ | Rappel de tri toutes les 2 semaines jusqu'à 50 g, puis toutes les 4 ; alerte si le coefficient de variation des pesées individuelles dépasse 30 % ou si le plus gros pèse plus de 2 fois la moyenne (A §4.4) |

### G. Pesées et comptages
| Fonction | V | Détail |
|---|---|---|
| Pesée d'échantillon | 1 | 10 poissons : poids total ou individuel. Recale la courbe et calcule l'IC et le coefficient de variation |
| Rappel de pesée | 1 | Tous les 7 à 10 jours (A §0.4, C R10) |
| **Comptage et anti-vol** | 1+ | Comptage partiel ou total à la pêche ou au tri ; écart avec l'effectif théorique, exprimé en poissons et en FCFA, avec l'historique des écarts. Répond à « I don't know whether someone stole from the pond » (B §6) |
| Pesée par photo (IA) | 2 | Prototype LiteRT sur Android ; nécessite un jeu d'images annotées (D §6) |

### H. Ventes et clients
| Fonction | V | Détail |
|---|---|---|
| Vente rapide | 1 | Client, kg ou pièces, produit (vivant, frais, fumé, braisé), prix, paiement. Lot d'origine choisi automatiquement |
| **Prix conseillé et plancher** | 1 | Prix habituel du canal ; alerte sous le coût de revient prévu ; conversion pièce → kg (R12-R14) |
| Paiement | 1 | Espèces, MTN MoMo, Orange Money, mixte ou crédit ; la référence de transaction peut être collée depuis le SMS de l'opérateur et lue localement |
| **Reçu numéroté** | 1 | Numérotation continue, jamais supprimé (annulation par avoir), mentions du pack pays (« TVA non applicable – IGS » au Cameroun, C §4.2) ; PDF et image partagés par WhatsApp |
| Carnet de crédit | 1 | Reste dû par client, ancienneté, plafond conseillé, relances WhatsApp ou SMS préremplies, envoyées par l'éleveuse (R15-R17) |
| Réservations | 1 | Commandes à date contre biomasse disponible ; alerte si plus de 90 % est déjà réservé (R22) |
| **Affiche « Poissons disponibles »** | 1+ | Image prête pour le statut WhatsApp : tailles, prix, date de pêche, contact. Vendre avant la récolte au lieu de chercher des acheteurs après |
| Canaux | 1+ | Bord du bac, revendeuse, braiseur, restaurant, hôtel, événement ; prix et crédit propres à chaque canal (C §3.2) |
| Encaissement par API mobile money | 2 | MoMo Collections ou agrégateur, réservé aux clients réguliers (C §5.2) |

### I. Caisses et dépenses
| Fonction | V | Détail |
|---|---|---|
| Caisses | 1 | Espèces, MoMo pro, OM pro, banque ; transferts entre caisses |
| Dépense en 3 champs | 1 | Montant, catégorie (aliment, alevins, eau, électricité, main-d'œuvre, transport, santé, équipement, impôts, autre), lot (proposé automatiquement) |
| Perso ou pro | 1 | Signalement des sorties personnelles ; salaire fixe de l'exploitante conseillé (R4-R5) |
| Rapprochement hebdomadaire | 1+ | « Solde MoMo affiché ? » comparé au solde théorique, frais compris (0,2 % + 4 F, retrait 1 %), avec l'écart (R18) |
| Investissements | 1+ | Bacs, pompe, balance ; amortissement sur N cycles, inclus dans le coût de revient |

### J. Argent (pilotage)
| Fonction | V | Détail |
|---|---|---|
| Compte du lot | 1 | Chiffre d'affaires, charges par poste, marge, **coût de revient au kg en direct**, part de l'aliment |
| Coût d'un poisson | 1 | Alevin + aliment consommé + part des charges, à la date du jour |
| Trésorerie prévisionnelle | 1 | 12 mois : sorties prévues (aliment selon la courbe, charges fixes) et entrées prévues (récoltes × prix) ; repère le mois le plus tendu (C §1.6) |
| **Simulateur « et si »** | 1 | Curseurs : IC, prix de l'aliment, prix de vente, survie, poids de vente → résultat du cycle en direct (C §1.5) |
| Bilan de fin de cycle | 1 | Kg vendus, coût de revient au kg, IC, survie, marge, rendement au m³, comparés au lot précédent (R25) |
| Point mort | 1+ | Kg à vendre pour couvrir les charges |
| Score de la ferme | 1+ | 0-100, agrégeant IC, survie, trésorerie, créances et régularité des saisies ; un seul chiffre à faire progresser |

### K. Conseiller (le « comptable qui dit quoi faire »)
| Fonction | V | Détail |
|---|---|---|
| Moteur de règles | 1 | Les 30 règles de C §8 et les règles zootechniques de A (eau, mortalité, tri, densité, jeûne) ; chaque règle = déclencheur + calcul + message + action + source |
| Fil priorisé | 1 | Classement par **enjeu en FCFA × urgence** ; 3 cartes au plus en tête de « Aujourd'hui » ; « fait », « plus tard » ou « pas pertinent » |
| Bilan du dimanche | 1 | La semaine en 6 lignes : ventes, dépenses, IC, morts, créances, et l'action n° 1 de la semaine suivante |
| Échéances fiscales | 1+ | Provision IGS trimestrielle, rappel du 15 avril (R26-R28), selon le pack pays |
| Conseiller en langage naturel | 2 | Questions libres en français ou en anglais, répondues à partir des données de la ferme et de la base de connaissances, via le serveur (la clé n'est jamais embarquée, D §6) |

### L. Planification
| Fonction | V | Détail |
|---|---|---|
| Calendrier des récoltes | 1+ | Dates prévues par lot, superposées aux saisons hautes (fêtes de fin d'année, pénurie de congelé 2026-2027, C §1.1) |
| **Empoissonnements décalés** | 1+ | « Pour vendre chaque mois avec 3 bacs : mets 100 alevins tous les 2 mois aux dates suivantes… », en tenant compte de la capacité des bacs et de la trésorerie (R20) |
| Capacité | 1+ | Bacs libres et date de libération |

### M. Équipe, contrôle, données
| Fonction | V | Détail |
|---|---|---|
| Rôles | 1+ | Gérante (tout) ; nourrisseur (Aujourd'hui, repas, morts, eau, sans montants) ; observateur ou comptable (lecture et exports) |
| Mode nourrisseur | 1+ | Gros boutons et pictogrammes, très peu de texte |
| Journal d'audit | 1+ | Qui a saisi quoi et quand ; aucune suppression silencieuse |
| Synchronisation multi-appareils | 1+ | Téléphone d'Audrey, téléphone du nourrisseur, desktop ou web du fondateur |
| Sauvegarde et export | 1 | Fichier de sauvegarde complet, CSV ; restauration testée |

### N. Rapports
| Fonction | V | Détail |
|---|---|---|
| Journal des recettes et des dépenses | 1 | Format du système minimal de trésorerie SYSCOHADA ; état annuel (C §4.2) |
| **Dossier de crédit ou de subvention** | 1+ | Historique certifié par l'app, compte prévisionnel, plan de trésorerie, besoin, ratios, en PDF (C §7.2). Pour PEA-Jeunes, PPEA, microfinance |
| Exports | 1 | CSV et Excel ; PDF des reçus et des bilans |

## 5. Ce qui rend Pisca irremplaçable

1. **Le jumeau de chaque bac.** L'app sait à tout moment combien de poissons il y a, ce qu'ils pèsent et ce qu'ils valent, avec une fourchette honnête. C'est la base de tout le reste : ration, achats, ventes, vol.
2. **Le prix de chaque geste.** Chaque poisson mort, chaque repas, chaque remise accordée est chiffré en FCFA. On gère ce que l'on voit.
3. **Le plan d'achat d'aliment relié à la trésorerie.** Aucun concurrent trouvé ne relie la courbe de croissance, le stock par taille de granulé, le délai du fournisseur et l'argent disponible (B §8).
4. **Le conseiller qui chiffre l'enjeu.** « Diminue la ration : tu gaspilles environ 2 300 F par semaine » plutôt que « IC élevé ».
5. **Des doses de traitement calculées pour ce bac précis.** Elles évitent l'erreur dangereuse, et l'app refuse les molécules interdites.
6. **WhatsApp comme canal de vente** : reçus, relances et affiche « poissons disponibles ». L'app s'insère dans les usages existants : 80 % des vendeurs passent par le téléphone et WhatsApp (C §3).
7. **La reprise en cours de cycle.** Utile dès aujourd'hui, sans avoir tout noté depuis le début.
8. **Les données de la ferme, qu'elle peut emporter** : hors ligne, export complet, dossier de crédit. Les données deviennent un actif financier.

## 6. Moteurs de calcul (cœur `core:domain`, Kotlin pur, testés à 100 %)

| Moteur | Entrées | Sorties | Référence |
|---|---|---|---|
| `StockEstimator` | Lot, morts, ventes, comptages | N(t) avec fourchette | A §0.1 |
| `GrowthModel` | Courbe de référence, pesées | W(t) recalé (interpolation par taux de croissance spécifique), date du poids cible | A §0.4 |
| `RationEngine` | W, T°, N, k_appétit, mode | % ration, kg par jour et par repas, granulé, nb repas, horaires | A §0.2-0.5 |
| `FeedForecaster` | Lots, courbes, stocks, délais | Besoin par granulé jusqu'à la récolte, date de rupture, plan d'achat | A §0.6 |
| `FcrCalculator` | Aliment distribué, biomasses, morts, ventes | IC de la période et du cycle, avec classement | A §0.7 |
| `CostEngine` | Dépenses affectées, amortissements, aliment consommé | Coût de revient au kg, coût d'un poisson, marge du lot | C §1-2 |
| `CashflowForecaster` | Caisses, prévisions d'aliment, récoltes, charges fixes | Solde mensuel sur 12 mois, mois le plus tendu | C §1.6 |
| `Simulator` | Paramètres du lot + curseurs | Résultat du cycle, sensibilité | C §1.5 |
| `AdvisorEngine` | Instantané de la ferme, règles (données), date | Cartes de conseil priorisées | C §8 + A |
| `TaxEngine` | Chiffre d'affaires glissant, pack pays | Classe, montant, provisions, échéances | C §4 |

**Golden tests** : les exemples chiffrés de la recherche deviennent des tests. Exemples : 1 000 poissons de 100-300 g à 28 °C → 3,5 % ; Oladele, 500 juvéniles → 551 kg d'aliment en 24 semaines, IC ≈ 1,11 ; compte type de 300 poissons → coût de revient de 2 238 F/kg (C §1.3). Si un test diverge, le calcul est faux ou la source mal lue : on enquête avant de modifier le test.

## 7. Modèle de données (extrait)

- `Farm` (pays, devise ISO 4217, langue, pack fiscal, fuseau)
- `Tank` (forme, dimensions, volume, type)
- `Batch` (bac, espèce, date, N0, W0, coût des alevins, poids cible, statut)
- Événements **en ajout seul** :
  - `FeedingEvent` (lot, produit, kg, heure, appétit)
  - `MortalityEvent` (n, cause)
  - `SamplingEvent` (poids[])
  - `WaterLog`
  - `Treatment`
  - `CountAudit`
  - `Transfer` et `Split`
- Aliment :
  - `FeedProduct` (marque, mm, protéines, poids du sac)
  - `FeedPurchase`
  - `FeedStockMovement`
  - `Supplier` (délai)
- Ventes :
  - `Customer` (canal, plafond)
  - `Sale` (lignes, lot, unité, prix, n° de reçu immuable)
  - `Payment` (mode, référence)
  - `Reservation`
  - `CreditNote`
- Argent :
  - `Wallet`
  - `WalletTransfer`
  - `Expense` (catégorie, lot, caisse, perso ou pro)
  - `Asset` (amortissement)
  - `Reconciliation`
- Conseil :
  - `AdviceCard` (règle, enjeu, statut)
  - `Task`
- Équipe :
  - `User`
  - `Role`
  - `AuditEntry`
- Données de référence (packs) :
  - `SpeciesPack` (tables de ration et de température, granulés, repas, courbes, seuils d'eau et de mortalité, doses)
  - `CountryPack` (devise, fiscalité, mentions de reçu, moyens de paiement, frais)
  - `RulePack`

Montants : entiers en unité mineure de la devise (XAF n'a pas de décimale) avec le code devise. Identifiants : UUIDv7. Suppression logique (`deletedAt`). Toutes les dates en heure locale de la ferme.

## 8. Parcours clés (le moment « aha »)

1. **Premier lancement, reprise en cours de cycle (5 minutes).**
   - Pays : Cameroun → FCFA, français, IGS. Espèce : silure. Un bac de 4 m³, 300 alevins le 20 juillet, 22 morts et 40 vendus connus, poids estimé aujourd'hui 600 g, 9 sacs d'aliment déjà achetés à 19 500 F.
   - **Aha n° 1** : « Tu as environ 238 poissons, soit environ 143 kg. Ils valent environ 329 000 F au prix de 2 300 F/kg. Tu as dépensé 239 000 F. Chaque kg produit t'a coûté 1 470 F jusqu'ici ; avec l'aliment qui reste à donner, il te coûtera environ 1 940 F à la récolte. »
2. **Matin, écran Aujourd'hui.**
   - « 8 h — Bac A — 2,2 kg de granulé 6 mm (12 boîtes) », soit 143 kg × 3,1 % ÷ 2 repas → **Nourri ✓**.
   - Carte du conseiller : « Stock pour 6 jours : commande 5 sacs avant le 13 décembre (≈ 97 500 F). »
3. **Une cliente achète 3 poissons.**
   - Vente rapide → 3 pièces de 600 g à 1 500 F.
   - **Aha n° 2** : « Tu vends à 2 500 F/kg, ton coût prévu est de 1 940 F/kg : marge de 1 010 F sur 1,8 kg. » Reçu n° 0042 partagé sur WhatsApp, moitié payée, reste dû 2 250 F, relance programmée.
4. **Dimanche.**
   - Bilan de la semaine, rapprochement MoMo.
   - **Aha n° 3** : « Ton IC cette semaine : 1,5. À 1,2, tu aurais utilisé 6 kg d'aliment de moins, soit environ 8 000 F d'économie. Passe en mode économie d'aliment ? »

## 9. Écrans (navigation)

- **Barre du bas (téléphone)** : Aujourd'hui · Bacs · Ventes · Argent · Plus.
- **Rail latéral (desktop et web)**, mêmes destinations, avec une vue « Argent » en tableau de bord pleine largeur.

| Onglet | Écrans |
|---|---|
| Aujourd'hui | Tâches à l'heure, cartes du conseiller, saisies rapides (nourri, mort, vente, dépense) |
| Bacs | Liste des bacs → fiche bac (jumeau, courbe, repas, eau, santé, historique) |
| Ventes | Vente rapide, clients et crédits, réservations, reçus |
| Argent | Caisses, dépenses, compte du lot, trésorerie, simulateur, bilans |
| Plus | Aliment (stock et plan d'achat), santé (guide), planification, équipe, rapports, paramètres, abonnement |

## 10. Identité (proposition, à finaliser en phase 2)

- **Nom de travail : Pisca**, du latin *piscis* : court, prononçable en français, anglais et portugais, et neutre vis-à-vis de l'espèce. Alternatives : **Nasse**, **Clario**. Disponibilité (stores, domaines, marques) **à vérifier**.
- **Couleurs** : « eau profonde » (sarcelle sombre) en dominante, « latérite » (terre rouge des bacs et des routes) en accent, « or de palme » pour l'argent. Neutres légèrement verdis. Thème clair et sombre.
- **Ton** : tutoiement, phrases courtes, verbes d'action, chiffres en FCFA. Le ton d'une grande sœur qui connaît la comptabilité, pas d'un logiciel.
- **Base** : Material 3 Expressive (stable dans Compose Multiplatform 1.13 via Material3 1.5, D §1). Formes généreuses, chiffres en gros, mouvements doux sur les validations (« Nourri ✓ »), avec retour haptique.

## 11. Modèle économique (pour la commercialisation)

| Palier | Prix (HYPOTHÈSE) | Contenu |
|---|---|---|
| **Découverte** | Gratuit | 1 ferme, jusqu'à 2 bacs, 1 utilisateur, toutes les fonctions du MVP, export. Audrey et les micro-fermes |
| **Ferme** | 2 500 F/mois ou 25 000 F/an (≈ 3,8 €) ; Nigeria : ≈ 3 000 NGN | Bacs illimités, 3 utilisateurs avec rôles, synchronisation, conseiller complet, planification, dossier de crédit, rapprochement |
| **Programme ou coopérative** | Licence de 12 000 F par ferme et par an, payée par le bailleur, plus un tableau de bord de suivi | Pour PD-CVEP, PEA-Jeunes, PROFIP, FISH4ACP et les coopératives (B §5) |

Paiement des abonnements :
- V1 : code d'activation vendu contre un paiement MoMo ou OM (manuel, puis automatisé).
- V2 : API d'agrégateur (Campay, NotchPay).
- Le Play Store n'est pas obligatoire pour un abonnement B2B vendu hors de l'app ; **ce point est à vérifier** au regard des règles Google Play en vigueur.

Relais de croissance, sans lesquels 10 k€/mois reste hors d'atteinte (B §0, §8.10) :
1. **Multi-élevage** (poulets de chair, pondeuses, porcs) sur le même moteur : lots, aliment, mortalité, ventes, coûts. Bivatec dépasse 100 000 téléchargements en volaille contre une app poisson marginale (B §1).
2. **Licences B2B2C** auprès des programmes et des vendeurs d'aliment.
3. **Marché anglophone** (Nigeria : environ 285 000 à 300 000 producteurs de catfish, B §3).
4. **Plus tard, intermédiation d'intrants** (aliment, alevins) avec commission, sans porter de risque de crédit : c'est la leçon d'eFishery (B §7).
