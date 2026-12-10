# Au-delà du prototype : innovations de design et de fonctions

**Consigne du fondateur (2026-12-09).**
- Le prototype n'est qu'un exemple incomplet : il faut s'en inspirer, l'améliorer, l'étendre et le faire évoluer.
- Pisca doit être **novateur en design autant qu'en fonctions**.
- Exemple donné : la barre de navigation du bas du prototype a un style ancien.

**Ce qui reste du prototype : ses promesses, pas ses formes.**
- Les parcours : accueil en 3 questions, reprise en cours de cycle, Aujourd'hui, vente avec reçu, aliment, argent, santé, abonnement.
- Le moment « aha » : effectif, valeur et coût du kg dès la reprise.
- Le paywall et ses paliers.
- L'identité : eau profonde, latérite, or de palme ; une « grande sœur qui sait compter ».

Tout le reste est à dépasser. Chaque écart est documenté ici comme une amélioration.

**Garde-fou** : aucune innovation ne retarde la première utilisation réelle d'Audrey (M2). Une innovation qui menace M2 passe au jalon suivant.

---

## 1. Directions de design (à explorer et trancher en phase 2)

La base reste Material 3 Expressive : `MaterialExpressiveTheme`, formes, mouvement à ressorts et composants expressifs. La disponibilité exacte de chaque composant dans Compose Multiplatform 1.13 / Material3 1.5.0 est **à vérifier au spike de M1** ; s'il manque un composant, on l'écrit dans `core:designsystem`.

### 1.1 Navigation : en finir avec la barre à 5 onglets

Constat sur le prototype :
- 5 onglets de même poids, toujours visibles, alors que 80 % de l'usage quotidien est **une saisie** (nourri, mort, vente, dépense) ;
- la barre mange de la hauteur utile ;
- l'action principale n'a pas de place dédiée.

Pistes à maquetter en phase 2 (2 ou 3 directions, puis critique et choix) :

| Piste | Téléphone | Grand écran (tablette, desktop, web) |
|---|---|---|
| **A. Barre d'outils flottante et action de saisie** (recommandée a priori) | Barre d'outils flottante compacte (4 destinations : Aujourd'hui, Bacs, Ventes, Argent), qui se rétracte au défilement. Un **bouton de saisie qui se déploie en menu** (Nourri, Mort, Vente, Dépense, Pesée, Eau). « Plus » disparaît : l'aliment, la santé, les rapports et les paramètres passent dans l'en-tête ou dans une feuille | **Rail de navigation large** qui se replie ; **palette de commandes** (Ctrl+K) pour toute saisie et toute recherche ; vue Argent pleine largeur |
| B. Barre de navigation courte expressive | Barre basse plus fine, avec un indicateur en pilule animé et 4 destinations ; saisie par un bouton flottant | Rail étroit |
| C. Accueil-tableau sans navigation permanente | Aujourd'hui sert de tableau de bord et chaque carte ouvre son domaine (navigation par contenu) ; un geste de bord ouvre le menu | Panneaux liste et détail adaptatifs |

**Critères du choix** :
- nombre de gestes pour les 6 saisies du quotidien ;
- lisibilité pour une nourrisseuse peu lettrée ;
- confort à une main ;
- accessibilité au clavier et aux lecteurs d'écran ;
- cohérence entre téléphone et desktop.

### 1.2 Signature visuelle
- **Le jumeau vivant** : chaque bac est représenté par une illustration vectorielle. Le niveau d'eau traduit la densité par rapport au maximum ; une bande translucide montre la **fourchette** d'effectif et de poids. Elle se resserre visuellement après une pesée, ce qui rend l'incertitude honnête et compréhensible d'un coup d'œil.
- **La journée en ruban** : en tête d'Aujourd'hui, une frise horizontale de la journée porte les repas, le changement d'eau et les rappels. Le moment présent est marqué ; une tâche faite **change de forme** (forme qui se transforme en « coche », et retour haptique).
- **L'argent en grands chiffres** à chiffres tabulaires, avec la variation animée quand un montant change, par exemple « −1 450 F » qui glisse quand on saisit un mort.
- **La météo de la trésorerie** : les 12 mois sous forme de bandeau ensoleillé, nuageux ou orageux, en plus de la courbe. Lisible sans savoir lire un graphique.
- **Un thème sombre pensé pour la nuit** : les repas tardifs (20 h à 23 h) se font souvent dans le noir. Il faut un sombre à fort contraste, sans éblouissement.
- **Du mouvement porteur de sens** : le mouvement confirme les saisies et l'animation des chiffres (ressorts) ; aucune animation décorative. Les réglages « réduire les animations » sont respectés.

## 2. Innovations de fonctions

Notation : **V** = valeur pour Audrey (1 à 3) ; **E** = effort (1 à 3) ; **Jalon** proposé. Celles marquées **→ PRD** sont intégrées au PRD (§3, US-27 et suivantes).

| # | Innovation | Pourquoi c'est neuf | V | E | Jalon |
|---|---|---|---|---|---|
| I1 | **« Nourri » depuis la notification du repas**, sans ouvrir l'app (bouton d'action de la notification) → PRD | Le geste unique devient un geste **à zéro écran** : c'est le meilleur levier contre l'abandon de la saisie | 3 | 1 | M2 |
| I2 | **Raccourcis de l'icône** (appui long : Nourri, Mort, Vente) → PRD | Saisie en 2 gestes depuis l'écran d'accueil du téléphone | 2 | 1 | M2 |
| I3 | **Widget d'écran d'accueil** « prochain repas », avec le bouton Nourri et l'état du stock d'aliment → PRD | L'état de la ferme est visible sans ouvrir l'app | 3 | 2 | M5 |
| I4 | **Affiche « poissons disponibles » générée** (image prête pour le statut WhatsApp : tailles, prix, date de pêche, contact) → PRD | Vendre **avant** la récolte, au lieu de chercher des acheteurs après. Avancé de 1+ à M3 en Should | 3 | 2 | M3 |
| I5 | **Reçu à QR de vérification** : numéro, montant et empreinte signée ; vérifiable en ligne à partir de M6 → PRD | Un reçu infalsifiable crédibilise la ferme auprès des clients et des prêteurs (dossier de crédit) | 2 | 2 | M3 (QR), M6 (vérification) |
| I6 | **Lecture du SMS mobile money collé** → paiement prérempli (montant, référence, payeur), analysé sur l'appareil | Déjà prévu en 05 (V1) ; confirmé en M3 | 3 | 2 | M3 |
| I7 | **Photo de l'étiquette du sac** → produit d'aliment prérempli (marque, mm, protéines, poids), par reconnaissance de texte sur l'appareil, sans réseau | Supprime la saisie la plus fastidieuse. Android d'abord ; faisabilité à éprouver | 2 | 2 | M4 (Should) |
| I8 | **« Et si » directement sur le jumeau** : glisser le poids de vente ou la date de récolte et voir en direct la marge, l'aliment restant et la trésorerie | Le simulateur devient un geste, plus un formulaire | 3 | 2 | M4 |
| I9 | **Bilan du dimanche en carte partageable** (image « ma semaine » : IC, morts, ventes, conseil) | Gratifie et motive ; il se partage à la famille ou au technicien | 2 | 1 | M5 |
| I10 | **Ration qui apprend la ferme** : le facteur d'appétit et la courbe se calent sur l'historique de chaque bac ; l'app dit « ton bac A grossit 6 % plus vite que la courbe » | Le conseil devient personnel, et cette donnée ne s'improvise pas | 3 | 2 | M5 |
| I11 | **Palette de commandes** sur desktop et web (Ctrl+K : « vente Mme Ngo 3 pièces 1 500 ») | Saisie au clavier ultra-rapide pour le fondateur ou un comptable | 1 | 2 | M3 (desktop) |
| I12 | **Saisie vocale hors ligne** (« trois morts au bac A ») | Pour les mains mouillées. La reconnaissance hors ligne en français n'est pas garantie sur tous les Android : spike en M5 avant de s'engager | 2 | 3 | Exploration (M5), sinon V2 |
| I13 | **Mode « marché »** : vente en série rapide au bord du bac (le client suivant pré-ouvert, le total du jour en direct) | Les jours de pêche, Audrey enchaîne les ventes | 2 | 2 | M3 (Should) |
| I14 | **Score de la ferme** et **comparaison anonymisée** (« ta ferme contre la moyenne ») | Rétention et effet de réseau. Exige le serveur | 2 | 3 | M5 (score), M7+ (comparaison) |

**Écartées pour l'instant** (avec la raison) :
- pesée et comptage par photo : il faut un jeu d'images annotées (D §6), donc V2 ;
- conseiller en langage naturel : serveur et coût, donc V2 ;
- sondes connectées : hors du marché visé.

## 3. Conséquences sur le plan
- **Phase 2** : maquettes de 2 ou 3 directions de navigation et de la signature visuelle, avec une critique design (skill `design:design-critique`) et un choix documenté par ADR. Les maquettes sont des pages HTML interactives, téléphone et desktop, publiées pour relecture.
- **PRD** : I1, I2, I3, I4, I5 et I8 y sont ajoutés comme récits avec critères d'acceptation. I6 y était déjà. **Classement unique** (repris par le PRD §2 et §3) : I1, I2, I3, I6, I8, I9 et I10 sont Must à leur jalon ; I4 et I5 sont **Should en M3** (US-54, CA-51.6) ; I7, I11 et I13 entrent en Should ; I12 et I14 restent en exploration ou au-delà de M5.
- **M2** garde son périmètre et sa date. I1 et I2 y entrent parce qu'ils coûtent peu et servent directement l'objectif O1.
