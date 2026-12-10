# Directions de navigation et de signature : critique comparée

Phase 2, lot 1. Trois maquettes interactives, téléphone et desktop, clair et sombre, construites sur les mêmes composants (`composants.md`) et les mêmes tokens (`tokens.json`) : seules changent la navigation et la signature. Point de départ : `docs/01-spec/innovations.md` §1.

| | Fichier | Navigation téléphone | Saisie | Grand écran | Signature |
|---|---|---|---|---|---|
| **A · Flottante** | [`a-flottante.html`](a-flottante.html) | Barre d'outils flottante, 4 destinations en icônes, qui se rétracte au défilement | Bouton + de 80 dp qui se déploie en menu de 6 pilules | Rail large repliable, champ « Saisir ou chercher », palette Ctrl+K | Ruban de la journée |
| **B · Barre courte et jumeau** | [`b-barre-courte.html`](b-barre-courte.html) | Barre basse de 72 dp, icône + libellé, pilule qui glisse | Bouton « Saisir » étendu → grille de 6 tuiles | Rail étroit, bouton de saisie en tête, Ctrl+K | Jumeau vivant du bac en tête d'Aujourd'hui |
| **C · Tableau** | [`c-tableau.html`](c-tableau.html) | Aucune barre : Aujourd'hui est un tableau, chaque tuile ouvre son domaine (transition de conteneur), menu ≡ | « Saisir » centré en bas → grille de 6 tuiles | Liste (les tuiles) + détail, Ctrl+K | Météo de trésorerie |

Pour les ouvrir : `python -m http.server 8791 --directory docs/02-design`, puis `http://localhost:8791/directions/`. Les pages n'utilisent ni `fetch` ni module JavaScript et devraient aussi s'ouvrir par double-clic (`file://`), mais **seule l'ouverture par serveur local a été vérifiée**. Les polices viennent de Google Fonts (réseau requis).

## 1. Mesures sur les maquettes

Comptées en manipulant les maquettes, depuis Aujourd'hui, avec les valeurs proposées par défaut. **Ce ne sont pas des mesures sur utilisatrices.**

| Critère (`innovations.md` §1.1) | A | B | C |
|---|---|---|---|
| « Nourri » du repas dû | **1 appui** (ligne de tâche, ou pastille du ruban) | **1 appui** (carte « Prochain repas ») | **1 appui** (tuile héros) |
| Mort, Vente, Dépense, Pesée, Eau | 3 appuis (+, entrée, Enregistrer) + valeurs hors défaut | 3 appuis | 3 appuis |
| Nourri hors du repas dû | 3 appuis | 3 appuis | 3 appuis |
| Aller à un domaine | 1 appui, depuis partout | 1 appui, depuis partout | 1 depuis Aujourd'hui, 2 depuis un autre domaine (retour + tuile) |
| Hauteur de contenu, écran de 800 px (mesurée dans la maquette ; barre d'état et barre de titre = 104 px) | Zone de 706 px, dont 626 dégagés au-dessus de la barre ; **706 barre rétractée** (seul le + reste, dans un coin) | 634 px (barre de 72 px) ; le bouton « Saisir » recouvre encore un coin | 706 px, dont 622 dégagés au-dessus de « Saisir » (pilule centrée) |
| Libellés visibles de la navigation | **Non** : icônes seules, sauf la destination active | **Oui** : icône + mot | **Oui** : tuiles titrées, avec un chiffre |
| Zone du pouce (main droite) | Tout en bas : barre et + | Tout en bas | « Saisir » en bas ; le menu ≡ en haut à gauche, hors de portée |
| Clavier, desktop | Ctrl+K, touches N M V D P E, rail au Tab | Idem | Idem ; la liste de gauche sert de navigation |
| Lecteur d'écran | `nav` + `aria-current` ; menu `menu`/`menuitem` ; le menu fermé sort de l'ordre de focus | `nav` + `aria-current` ; grille dans une boîte de dialogue | Tuiles = boutons avec libellé complet ; la mini-météo de la tuile est muette (`aria-hidden`), le détail la dit |

Le résultat le plus net : **le nombre de gestes ne départage pas**. Les trois atteignent 1 appui pour le geste qui compte (O1, Nourri) et 3 pour les autres saisies, parce qu'elles partagent les composants. Ce qui les sépare : la place laissée au contenu, la lisibilité de la navigation et la cohérence entre téléphone et desktop.

## 2. Critique

### A · Flottante
**Ce qui marche.**
- La saisie a sa place, au pouce, et le menu dit tout en mots (« Mort », « Vente »).
- La barre qui se rétracte rend presque tout l'écran au contenu.
- Le ruban montre la journée d'un coup d'œil : passé grisé, maintenant en latérite, fait en vert carré. C'est la signature la plus quotidienne des trois.
- Sur desktop, rail large + Ctrl+K est la combinaison la plus rapide : « mort 2 bac b », Entrée, la saisie s'ouvre préremplie.
- Le même modèle mental vaut sur les deux formats : quatre lieux, une action « saisir ».

**Ce qui ne marche pas encore.**
- **Navigation en icônes seules sur téléphone.** C'est le risque principal pour une nourrisseuse peu lettrée : le bac et la pièce se devinent, le prix (étiquette) moins. Il n'y a pas la place d'afficher quatre libellés à côté d'un bouton de 80 dp sur 360 dp.
- Deux couches flottantes (barre et bouton) recouvrent le bas du contenu. Il faut une marge de 120 dp en pied de chaque écran.
- Le ruban se chargera vite : il faut deux couloirs dès qu'il y a moins de 70 min entre deux tâches (17:30, 17:45, 19:00). Avec quatre bacs, il faudra regrouper par heure.

### B · Barre courte et jumeau
**Ce qui marche.**
- C'est la plus lisible : chaque destination a son mot.
- Le jumeau en tête d'Aujourd'hui est la signature la plus forte émotionnellement : on voit son bac. Après une pesée, la bande de fourchette se resserre sous les yeux.
- La grille de saisie offre de grandes cibles de 96 dp.

**Ce qui ne marche pas.**
- C'est la barre à onglets du prototype, en plus fine. La consigne du fondateur la juge datée, et la maquette le confirme : 72 dp toujours présents, plus un bouton qui masque le contenu.
- Le jumeau en tête **pousse la tâche due sous la ligne de flottaison** : le geste qui compte passe derrière une illustration.
- Le jumeau ne parle vraiment qu'avec la biomasse. Sur l'effectif seul, la bande faisait 5 px sur 120 : la maquette a dû passer à la biomasse (effectif × poids) pour que l'incertitude se voie.
- Le rail étroit sur desktop gaspille la largeur.

### C · Tableau
**Ce qui marche.**
- C'est la plus « contenu d'abord » : chaque tuile est un chiffre et un mot, et se lit sans rien savoir de l'app.
- La liste-détail sur desktop est excellente : les tuiles deviennent la navigation, et le détail remplit la largeur.
- La météo de trésorerie se lit sans savoir lire un graphique.

**Ce qui ne marche pas.**
- Sans navigation permanente, **on se perd dès qu'on quitte Aujourd'hui** : passer de Bacs à Argent demande un retour puis une tuile, ou le menu ≡ hors de portée du pouce.
- Le tableau grossit avec la ferme : deux bacs et six tuiles tiennent, dix bacs non.
- La transition de conteneur repose sur l'API View Transitions dans la maquette. En Compose, il faut un `SharedTransitionLayout` à vérifier sur Compose Multiplatform 1.13 au spike M1.

## 3. Recommandation

**Retenir A comme structure**, et lui greffer deux éléments des autres directions :
1. **la tuile héros « Prochain repas » de C**, en tête d'Aujourd'hui au-dessus du ruban, avec son bouton Nourri : le geste qui compte devient le premier objet de l'écran, quoi qu'il arrive au ruban ;
2. **le jumeau de B comme signature de l'écran Bacs**, et non d'Aujourd'hui : il y a la place de montrer la biomasse, sa fourchette et le geste « et si » (I8, M4).

La **météo de trésorerie** (C) reste la signature d'Argent dans toutes les directions.

**La réserve sur A** (icônes seules) se traite par trois mesures, pas par un retour à la barre à onglets :
- la destination active affiche toujours son libellé ;
- un appui long sur une icône dit son nom (infobulle et TalkBack) ;
- **un test de 10 minutes avec Audrey et sa nourrisseuse** sur la maquette A au téléphone, avant l'ADR. La question à poser : « Montre-moi où tu vois tes ventes », sans aide. Si plus d'une icône sur quatre n'est pas trouvée, on passe à des libellés sous les icônes et un bouton de saisie de 56 dp (A′), ce que la largeur permet.

Le choix final se fait par **ADR** (`docs/adr/`), après ce test. Il appartient au fondateur, par la Coordination.

## 4. Non vérifié à ce stade

- **Aucun test avec des utilisatrices.** Les nombres de gestes sont comptés sur les maquettes, pas observés.
- Les maquettes sont du HTML. La disponibilité de `FloatingToolbar`, `FloatingActionButtonMenu` et des formes expressives dans Material3 1.5.0 sous Compose Multiplatform 1.13 est **à vérifier au spike M1**.
- La transition de conteneur de C et l'animation de la pilule de B n'ont pas d'équivalent vérifié en Compose Multiplatform.
- Les maquettes ont été ouvertes dans Chromium (le navigateur intégré à l'environnement de travail), en clair et en sombre, en téléphone et en desktop. **Firefox et Safari n'ont pas été essayés** : les courbes de ressort utilisent `linear()` (CSS Easing 2) et la transition de C l'API View Transitions.
- Le réglage « réduire les animations » coupe toutes les transitions dans les maquettes. Il n'imite pas encore le repli prévu dans `tokens.md` §7 (ressorts sans rebond).
- Le rendu à 200 % de police (ENF-5.4) n'a pas été maquetté.
