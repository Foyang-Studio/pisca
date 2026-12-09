# Synthèse de décision : Pisca (App · KMP Android, Desktop, Web)

**L'idée.** Une app hors ligne qui remplace le cahier du pisciculteur. Elle dit chaque jour combien nourrir chaque bac, quand acheter l'aliment, à quel prix vendre et qui doit de l'argent, et elle chiffre chaque décision en FCFA. Elle est construite d'abord pour Audrey Aqua Fish (300 silures en bacs hors-sol au Cameroun), puis vendue aux autres éleveurs, avec le pays, la devise et l'espèce en paramètres.

**Note : 67/100**, confiance moyenne. **Sous le seuil** sur la grille commerciale, à cause de la disposition à payer (7/15). Rien n'a été gonflé. La douleur (13/15) et l'écart concurrentiel (9/10) sont forts.

## Les 3 preuves les plus fortes
1. **L'aliment fait la rentabilité.** Il représente 69 à 85 % du coût (FAO, Nigeria). Sur un cycle de 300 poissons, l'écart entre une ferme mal conduite et une ferme bien conduite est d'environ **+100 000 F** (IC 1,3 → 1,15, aliment acheté moins cher, vente en circuit court). L'app se paie dès le premier cycle d'Audrey.
2. **Le vol et les impayés sont massifs et invisibles.** Le vol est cité par 60 % des pisciculteurs du Centre du Cameroun. 40 % des vendeurs enquêtés au Nigeria subissent des impayés. Aucune app ne rapproche les poissons attendus des poissons comptés, ni les ventes des créances.
3. **Le terrain est libre.** Aucune app de gestion piscicole en français, aucune au Cameroun ; sur le Play Store, aucune ne dépasse 5 000 téléchargements. Le Cameroun manque de poisson congelé jusqu'en mars 2027.

## Chemin vers 10 k€/mois
- **1 k€/mois** : 260 fermes à 2 500 F/mois, ou 2 conventions de programme (500 fermes). Horizon : 12 à 18 mois.
- **10 k€/mois** : impossible avec le poisson seul en francophonie. Il faut le Nigeria et l'anglais, plus le multi-élevage (volaille, porc, sur le même moteur), plus les licences de programmes. Horizon : plus de 24 mois (HYPOTHÈSE).

## 3 risques majeurs
1. **Faible disposition à payer.** Parade : palier gratuit, licences payées par les programmes, gains chiffrés affichés dans l'app.
2. **Saisie abandonnée.** Parade : un geste par action, tâches à l'heure, mode nourrisseur.
3. **Calculs faux.** Parade : moteurs purs couverts par des tests de référence issus des sources, fourchettes affichées.

## Ce qui est prêt
- Recherche sourcée en 4 volets (130+ sources).
- Carte fonctionnelle complète : 14 domaines, 10 moteurs de calcul, 30 règles du conseiller.
- Plan en 7 jalons : **Audrey utilise l'app à ≈ 5,5 semaines et dispose du MVP complet à ≈ 9 semaines**.
- Brief projet reformulé.
- Prototype cliquable : voir le lien dans `STUDIO.md` › idées, ou ci-dessous.

**Prototype** : `prototype/index.html` (Artifact privé ; lien dans `portfolio.json`).

## Recommandation du Cockpit
**Valider → conception**, en lançant en parallèle l'expérience de validation (10 éleveurs, une semaine). La note est sous 75, mais ce projet a ce qu'aucune idée précédente n'avait : une utilisatrice réelle, un gain chiffré dès le premier cycle, et un moteur réutilisable pour des marchés dix fois plus grands. L'expérience ne conditionne que les jalons commerciaux (M6-M7), pas le MVP d'Audrey.

## Ce que tu dois décider
1. **Valider, tester d'abord, mettre en attente ou rejeter.**
2. Si tu valides : le **nom du projet** (Pisca recommandé ; Nasse, Clario) et les **cibles** (Android + Desktop dès M1, Web en M6 recommandé).
