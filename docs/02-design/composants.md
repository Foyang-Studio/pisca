# Composants de base

Phase 2, lot 1. Les huit composants qui portent l'identité de Pisca (le huitième, la pastille de couleurs, ajouté le 2026-12-10). Chacun est spécifié par ses **tokens** (`tokens.md`), ses **états**, son **comportement** et son **accessibilité**. Ils sont rendus, en état de marche, dans les trois maquettes de [`directions/`](directions/) ; en M1 ils entrent dans `core:designsystem` avec leurs previews et leurs tests d'image (R9), en clair, en sombre et à 200 % de police.

Règles communes :
- aucun littéral de couleur, de dimension ou de durée : tout vient des tokens (R4) ;
- aucun texte en dur (R2) ; les exemples ci-dessous sont des valeurs d'illustration ;
- les montants sont des `Long` en unités mineures avec leur code ISO 4217 (R1) ; le composant reçoit un montant déjà typé, il ne calcule rien (R5) ;
- la couleur ne porte jamais seule l'information : icône + mot (ENF-5.6).

---

## 1. Montant FCFA (`MoneyText`)

Le plus petit composant, et le plus utilisé.

| | |
|---|---|
| Entrées | `amount: Money` (Long + devise), `style: moneyHero / moneyLarge / moneyMedium / moneySmall`, `tone: neutral / gain / loss`, `showSign: Boolean` |
| Rendu | Chiffres **tabulaires** ; séparateur de milliers = espace fine insécable ; symbole `F` ou `FCFA` selon le pack pays, posé par le formateur avec une espace insécable (ENF-6.3) |
| Couleur | `onSurface` par défaut, **toujours** pour `moneyHero` (≥ 13:1). `gain` : `success.color` + flèche ↑ ; `loss` : `error` + flèche ↓. L'or (`money.*`) marque l'argent par une pastille ou un conteneur, pas par le chiffre |
| Variation | Quand la valeur change, l'ancienne glisse vers le haut et s'efface, la nouvelle monte (M2, `defaultEffects`). Sous la valeur, une puce éphémère « −1 450 F » reste 2 s |
| 200 % | `moneyHero` passe sur deux lignes, jamais réduit ni tronqué |
| TalkBack | Lu en toutes lettres : « cent quatre-vingt-quatorze mille francs CFA » ; un montant négatif : « moins mille quatre cent cinquante francs CFA » |

À ne pas faire : concaténer `"$n F"` ; arrondir dans le composant ; colorer en or un chiffre de 48 sp.

## 2. Chiffre avec fourchette (`RangeFigure`)

Dit honnêtement ce qu'on sait et ce qu'on ne sait pas (« entre 230 et 241 »).

| | |
|---|---|
| Entrées | `estimate`, `low`, `high`, `unit`, `basis` (« d'après la pesée du 2 déc. »), `confidence: tight / wide` |
| Anatomie | Valeur centrale en `moneyLarge` (ou `titleLarge` pour un effectif) ; dessous, une **règle** horizontale avec la bande `water.band` à 28 % d'opacité entre `low` et `high` et un trait plein `water.deep` à l'estimation ; les bornes en `figureRange` ; la base en `bodySmall onSurfaceVariant` |
| États | `tight` : bande étroite, bornes seules. `wide` : bande large + puce « Pèse pour préciser » (latérite, action) |
| Mouvement | Après une pesée, la bande se resserre (M3, `slowSpatial`) |
| TalkBack | « Environ 235 poissons, entre 230 et 241, d'après la pesée du 2 décembre » |

Règle : on n'affiche **jamais** une estimation sans sa fourchette si l'écart dépasse 2 %. Une fourchette de largeur nulle s'affiche comme un chiffre simple.

## 3. Bouton « Nourri » (`FeedButton`)

Le geste le plus fréquent de l'app ; l'objectif O1 en dépend.

| | |
|---|---|
| Taille | **56 dp** de haut minimum (ENF-5.2), 120 dp de large minimum ; zone tactile étendue à toute la ligne de tâche sur téléphone |
| Formes | Repos : pilule (`full`) en `primary`/`onPrimary`. Pressé : carré arrondi (`medium`). Fait : `extraLarge` en `success.container` avec coche et « Nourri ✓ » |
| États | `due` (à l'heure : plein), `upcoming` (plus tard : bouton **icône** tonal de 56 × 56 en `secondaryContainer` ; l'heure est déjà dans la colonne de gauche, la répéter écrasait le titre), `late` (en retard : plein + liseré latérite + « en retard de 40 min »), `done`, `disabled` (aucun bac actif) |
| Comportement | Un appui = enregistré tout de suite, **sans dialogue**. Un message éphémère « 2,2 kg enregistrés · stock : 18,8 kg » propose **Annuler** pendant 8 s ; après, la correction passe par l'historique (écriture inverse). Appui long : « Nourri autrement » (quantité réelle, appétit) |
| Mouvement | M1 : pilule → carré → carte, `fastSpatial` ; retour haptique `CONFIRM` |
| TalkBack | « Nourri, bac A, 2,2 kilos, repas de 8 heures, bouton ». Après : « Nourri enregistré. Annuler, bouton » |
| Hors de l'app | Même action depuis la notification du repas (I1) et le raccourci d'icône (I2) |

## 4. Tâche à l'heure (`TaskRow`)

| | |
|---|---|
| Anatomie | Colonne heure (56 dp, `clock`) · titre (`titleMedium`) · détail (`bodyMedium onSurfaceVariant` : « 2,2 kg de granulé 6 mm · 12 boîtes ») · action à droite (bouton Nourri, ou « Fait » pour l'eau) |
| Hauteur | 72 dp minimum ; la ligne entière est la cible |
| États | `past-done` (atténuée, coche), `now` (fond `surfaceContainerHighest` + repère latérite de 4 dp à gauche : « à toi de jouer ». Un fond `tertiaryContainer` plein a été essayé : en sombre il crie, et une ligne qui crie toute la matinée n'alerte plus), `late`, `upcoming`, `skipped` (barrée + motif) |
| Regroupement | Les tâches se rangent sous le **ruban de la journée** (direction A) ou dans la liste du jour ; la tâche « maintenant » est toujours visible sans défiler |
| TalkBack | « 8 heures, nourrir le bac A, 2,2 kilos de granulé 6 millimètres, 12 boîtes, à faire maintenant » |

La « boîte » est l'unité de mesure d'Audrey (une boîte de conserve) : on l'affiche **à côté** des kg, pas à la place.

## 5. Carte du conseiller (`AdvisorCard`)

Chaque conseil chiffre sa décision en FCFA ; c'est le cœur du produit.

| | |
|---|---|
| Anatomie | Barre d'accent 4 dp à gauche (couleur du niveau) · icône du niveau · **titre-verdict** (`titleMedium`, une phrase) · **le chiffre** (`moneyLarge` : ce que la décision rapporte ou évite) · le raisonnement (`bodyMedium`, 2 lignes, dépliable) · 1 action principale + « Pas pertinent » |
| Niveaux | `info` (eau, icône ampoule), `opportunity` (or, icône pièce), `attention` (latérite, icône horloge), `risk` (framboise, icône triangle). Le niveau est dit par l'icône **et** un mot en `labelSmall` |
| Forme | `extraLarge`, fond `surfaceContainerHigh` ; pas de conteneur coloré plein (trop de cartes colorées = plus rien ne signale) |
| Exemple (règle R2 du pack, « Stock d'aliment bas » ; valeurs d'illustration) | « Commande ton aliment 6 mm avant jeudi » · **34 000 F** à prévoir · « Il te reste 6 jours d'aliment et ton fournisseur livre en 4 jours. » · [Préparer la commande] [Pas pertinent] |
| Sources | Le pied cite la règle et la donnée : « Règle R2 · stock du 9 déc. ». Aucun conseil sans chiffre ni source (ENF-8) |
| Mesure | « Pas pertinent » alimente la mesure O5 (≤ 10 %) |
| TalkBack | Titre, chiffre, niveau, puis actions ; le raisonnement replié est annoncé « plus de détails, bouton » |

## 6. Jauge de coût (`CostGauge`)

Montre le coût de revient du kg face au prix de vente, sans graphique à lire.

| | |
|---|---|
| Anatomie | Barre horizontale de 12 dp (`full`) de 0 au prix de vente du marché ; segment rempli = coût de revient actuel ; un repère vertical 3 dp = prix de vente ; au-dessus, « 1 080 F/kg » (`moneyMedium`) ; dessous, la marge « marge 920 F/kg » |
| Couleurs | Rempli `primary` tant que coût < 85 % du prix ; `attention` (latérite) de 85 % à 100 % ; `error` au-delà, avec icône et « tu vends à perte ». Le fond de piste est `surfaceContainerHighest`, contour `outline` (3:1) |
| Échelle | Part de zéro (une base tronquée exagère) ; plafond = max(prix, coût) arrondi à 1, 2 ou 5 × 10ⁿ |
| Décomposition | Appui : la barre se déplie en segments (aliment, alevins, autres) ; **une seule forme arrondie** remplie de segments à angles droits |
| TalkBack | « Coût de revient 1 080 francs le kilo, prix de vente 2 000, marge 920 francs le kilo, 54 % du prix » |

## 7. Saisie rapide (`QuickEntry`)

Les six saisies du quotidien en deux gestes : Nourri, Mort, Vente, Dépense, Pesée, Eau.

| | |
|---|---|
| Téléphone | Un bouton de 80 dp (`primaryContainer`, icône +), à droite de la barre d'outils flottante. Appui : il **s'étire en menu** (M4) vers le haut, six entrées de 56 dp en pilule, chacune icône + verbe. Fermeture : retour, appui hors du menu, ou le bouton (devenu ×) |
| Grand écran | La **palette de commandes** (Ctrl+K) : champ de saisie libre (« vente Mme Ngo 3 pièces 1 500 ») avec suggestions ; les six saisies y figurent en tête avec leur raccourci (N, M, V, D, P, E) |
| Feuilles | Chaque saisie ouvre une feuille courte (≤ 4 champs, US-50 et US-56) avec un clavier numérique et des **puces de valeurs fréquentes** (« 1 », « 2 », « 3 » morts ; derniers clients). Le bouton de validation dit le résultat : « Enregistrer 2 morts (−2 900 F) » |
| Retour | Après validation : message éphémère avec **Annuler** ; la valeur du lot bouge (M2) |
| TalkBack | « Saisie rapide, bouton, réduit » / « développé, 6 options » ; chaque entrée annonce son verbe |
| Clavier | Desktop : Ctrl+K ouvre ; ↑↓ choisit ; Entrée valide ; Échap ferme. Ordre de focus logique (ENF-5.5) |

---

## 8. Pastille de choix des couleurs (`PaletteSwatch`)

Le réglage **Paramètres → Couleurs** : cinq pastilles en groupe de boutons radio (Eau profonde, Lagune, Basalte, Argile, Dynamique). Le détail des palettes est dans `tokens.md` §2.4.

| | |
|---|---|
| Tokens | `comp.paletteSwatch` : `size` 52, `ring` 3, `selectedShape` large, `check` 28, `minHeight` 96 |
| Anatomie | Disque de 52 dp, coupé en trois : la moitié haute en `primary`, le quart bas gauche en `primaryContainer`, le quart bas droit en `secondary`. **Chaque pastille est peinte avec les tokens de la palette qu'elle montre**, pas avec ceux du thème courant, et suit le mode clair ou sombre en cours. Libellé dessous (`labelMedium`, 2 lignes au plus). La pastille Dynamique porte en plus un petit carré « fond d'écran » |
| Cible | Toute la colonne (pastille et libellé), au moins 52 × 96 dp, au-dessus du minimum de 48 dp. Les cinq tiennent sur une ligne d'un téléphone de 360 dp de large |
| Sélection | Le disque **se transforme en carré arrondi** (`shape.full` → `shape.large`, ressort `fastSpatial`), avec un anneau de 3 dp en `primary`, et une coche apparaît au centre (`fastEffects`). Le libellé passe en gras. La forme et la coche disent la sélection : pas la couleur seule (ENF-5.6) |
| Application | Immédiate, sans redémarrage : toute l'interface passe à la nouvelle palette par un fondu de `defaultEffects`. Dans les maquettes, c'est le fondu de l'API View Transitions. Préférence enregistrée par appareil (`tokens.md` §2.4) |
| Indisponible | « Dynamique » sur Android 11 et moins, desktop et web : pastille à 38 % d'opacité, libellé en `onSurfaceVariant`, `aria-disabled`. Une note sous le groupe explique : « les couleurs du fond d'écran existent sur Android 12 et plus ; Pisca affiche Eau profonde ». Un appui montre le même message ; rien ne change |
| Sous le groupe | Le nom et le terrain de la palette choisie, puis la phrase fixe : « L'argent, les alertes, la réussite et l'eau gardent toujours leurs couleurs ». Elle explique les invariants sans jargon |
| TalkBack | « Couleurs, groupe de boutons radio. Lagune, bouton radio, sélectionné, 2 sur 5 ». Dynamique indisponible : « …, désactivé, disponible sur Android 12 et plus » |
| Clavier | Les flèches parcourent le groupe ; Espace ou Entrée choisit ; la pastille indisponible est sautée |

---

## Non vérifié à ce stade

- Disponibilité dans Material3 1.5.0 (Compose Multiplatform 1.13) de `FloatingToolbar`, `FloatingActionButtonMenu`, `ButtonGroup` et `MaterialShapes` : **à vérifier au spike M1**. S'il en manque, ils s'écrivent dans `core:designsystem` d'après cette spécification.
- Lecture en toutes lettres des montants par TalkBack en français : dépend du moteur de synthèse ; un `contentDescription` explicite est prévu, son rendu sur un téléphone d'Audrey n'est pas testé.
- Cibles de 56 dp avec des mains mouillées : à observer chez Audrey (M2).
- `PaletteSwatch` : la Dynamique n'est vue qu'en **aperçu simulé** (fond d'écran d'exemple `#6E5A8A`). La lecture des rampes `system_accent1` et `system_neutral1`, puis leur régénération en Kotlin, sont à éprouver sur un vrai Android 12+ en M1. Le fondu global au changement de palette n'est pas mesuré sur un téléphone d'entrée de gamme.
- La navigation au clavier par flèches dans le groupe de pastilles n'est pas encore jouée dans les maquettes HTML (seulement Tab, puis Entrée).
