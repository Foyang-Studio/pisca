# Identité de Pisca

Phase 2, lot 1. Sources : `docs/00-origine/05-conception-produit.md` §10, `docs/01-spec/innovations.md`, skill `foyang-android` (02-identite).
Pièces jointes : [`identite/planche-icones.html`](identite/planche-icones.html) (épreuve des icônes), [`identite/logotype-splash.html`](identite/logotype-splash.html) (lockup et splash animé), [`identite/icones/`](identite/icones/) (SVG).
Pour les ouvrir : `python -m http.server 8791 --directory docs/02-design`, puis `http://localhost:8791/identite/planche-icones.html` (la planche charge les SVG par `fetch`, qui ne fonctionne pas en `file://`).

## 1. Le nom : Pisca

Du latin *piscis*. Deux syllabes, sans accent, se dit pareil en français, en anglais et en portugais, et se transmet de vive voix (« Pisca, P-I-S-C-A »).

**Ce qu'il veut dire ailleurs.** En portugais, *pisca* est une forme du verbe *piscar* (cligner, clignoter) ; *pisca-pisca* désigne les guirlandes lumineuses et le clignotant. Rien de fâcheux, et c'est sans effet au Cameroun, mais à savoir pour le Mozambique ou l'Angola.

**C'est une marque verbale assez faible** (racine descriptive) : la protection repose sur le lockup dessiné, monogramme compris (§3).

### Disponibilité vérifiée le 2026-12-09

| Canal | Résultat | Méthode |
|---|---|---|
| Google Play | **Aucune app de gestion piscicole nommée Pisca.** Une homonyme existe : « Pisca Pisca: Desafio de Natal » (jeu, éditeur FDantas). Les autres résultats sont des lampes torches « pisca-pisca » | Recherche `pisca` sur play.google.com, magasin Cameroun, en français |
| `pisca.com` | Pris (enregistré en 2003, expire en 2027-02) | RDAP rdap.org |
| `pisca.app` | Pris (enregistré le 2025-12-14, **expire le 2026-12-14**) : à surveiller, il peut se libérer dans les semaines qui suivent l'expiration | RDAP |
| `pisca.cm` | Aucun enregistrement trouvé par RDAP | RDAP (le registre .cm n'est pas garanti complet en RDAP : **à confirmer auprès d'un bureau d'enregistrement .cm**) |
| `pisca.farm`, `pisca.fish` | Aucun enregistrement (« Object not found ») | RDAP du registre |
| `piscaapp.com`, `getpisca.com` | Aucun enregistrement (404 RDAP Verisign) | RDAP Verisign |
| `pisca.io`, `pisca.co`, `pisca.africa` | **Non vérifié** : pas de service RDAP joignable pour ces extensions | — |
| Marque à l'OAPI (classes 9 et 42) | **Non vérifié.** La base mondiale des marques de l'OMPI demande une vérification anti-robot que je n'ai pas à franchir, et l'OAPI n'a pas de recherche publique gratuite fiable. Il faut une **recherche d'antériorité** faite par le fondateur ou un conseil en propriété industrielle | — |

**Recommandation** : réserver `pisca.cm` et `piscaapp.com` (coût faible) dès la décision ; lancer la recherche OAPI avant tout dépôt. Les noms de repli du §10 (Nasse, Clario) n'ont pas été vérifiés.

## 2. La palette « eau profonde, latérite, or de palme »

Ancrage : les bacs hors-sol d'Audrey. L'eau sombre et verte, la latérite rouge des routes et des murs, l'huile de palme des marchés. Toutes les couleurs sont **générées en OKLCH** par [`outils/tokens.py`](outils/tokens.py) ; le détail des rôles est dans [`tokens.md`](tokens.md).

| Rôle | Couleur clé | Clair | Sombre | Ce qu'elle porte |
|---|---|---|---|---|
| Eau profonde (primaire) | `#0E5A57` | `#1B6C67` | `#89D7D6` | La marque, la navigation, l'eau du jumeau |
| Latérite (tertiaire) | `#B9482A` | `#A13419` | `#F8B49D` | **Ce qui demande ton geste maintenant** : l'heure présente du ruban, les tâches dues, l'attention |
| Or de palme (domaine `money`) | `#C79A1E` | `#664F0A` (texte), `#FCDEAB` (conteneur) | `#F4BD48` | L'argent : soldes, marges, le point du *i* |
| Framboise (erreur) | `#A8125E` | `#9F295E` | `#F8AEC6` | Pertes, mortalité anormale, erreurs |
| Neutres teintés d'eau | `#1E3431` | surface `#F6FBFA` | surface `#0D1514` | Fonds : une crème d'eau en clair, une laque verte en sombre |

Deux décisions mesurées, pas de goût :
- **L'erreur n'est pas rouge pur.** Un rouge `#B3203F` tombait à ΔE_ok 0,05 de la latérite en clair, 0,03 en sombre : les deux se confondaient. Tirée vers la framboise, la distance double (0,10 et 0,06).
- **Il n'y a pas d'ambre « attention ».** Une quatrième teinte chaude se perdait entre latérite et or (ΔE_ok 0,03 en sombre). « Attention » prend la latérite, ce qui donne une règle simple : **latérite = à toi de jouer**.

### 2.1 Cinq palettes au choix (demande du fondateur, 2026-12-10)

L'utilisatrice choisit ses couleurs dans **Paramètres → Couleurs**. Une palette ne change que l'**habit** de l'app : la primaire, la secondaire et la teinte des neutres. Le **sens** ne bouge jamais :
- la latérite (tertiaire : la saisie, le « maintenant ») et la framboise (erreur) ;
- les tokens de domaine `money`, `success`, `attention` et `water` ;
- la typographie, les formes et le mouvement.

Un « payé » reste vert, une perte reste framboise et l'eau du jumeau reste de l'eau, quelle que soit la palette.

| Palette | Terrain | Clé | Primaire claire | Primaire sombre | Écart minimal avec une teinte de sens (ΔE_ok) |
|---|---|---|---|---|---|
| **Eau profonde** (par défaut) | L'eau sombre et verte des bacs hors-sol | `#0E5A57` | `#1B6C67` | `#89D7D6` | 0,058 (succès, déjà le cas au lot 1) |
| **Lagune** | Le bleu profond des lagunes de la côte, de Kribi à Ebodjé | `#1F4F9A` | `#195AB6` | `#ABC7FA` | 0,126 |
| **Basalte** | La roche volcanique du mont Cameroun, violette au couchant | `#653A8A` | `#7342A0` | `#DAB4FA` | 0,082 |
| **Argile** | La terre grise des potières : presque sans couleur, pour qui veut la sobriété | `#6B645C` | `#635D57` | `#CAC6C0` | 0,079 |
| **Dynamique** | Les couleurs du fond d'écran (Android 12 et plus) | celle du système | — | — | variable (voir `tokens.md` §2.4) |

**De vraies différences, en clair comme en sombre** (exigence du fondateur, 2026-12-10). Une palette qui ne changerait que la teinte de la primaire se confondrait avec sa voisine. Chaque palette a donc quatre leviers :
- **une teinte de primaire écartée** des autres : eau 190°, outremer 259°, violet 307°, et un graphite presque neutre ;
- **de la chroma jusque dans les tons clairs**, pour que les conteneurs et la primaire sombre gardent leur couleur ;
- **des neutres franchement teintés**, pour que les fonds et les cartes changent aussi : crème d'eau / noir-vert, bleu glacier / marine, lilas / aubergine, blanc cassé / noir tiède ;
- **une secondaire de la même famille**, qui colore l'indicateur de navigation et les puces.

Le générateur vérifie, pour **chaque paire de palettes et chaque mode**, un écart d'au moins 0,075 sur la primaire et de 0,015 sur `surfaceContainerHighest` (ΔE_ok). S'il n'est pas tenu, le script échoue. On a vérifié qu'il échoue bien en relevant le seuil. La matrice complète est dans `contrastes.md`, section « Différences entre palettes ».

Abandonnés en cours de route, après mesure :
- « Brume », une ardoise bleutée, trop proche de Lagune en sombre (0,062) ;
- une secondaire « sable » pour Lagune, à 0,031 du conteneur de l'argent et à 0,027 de celui de l'attention ;
- une Argile brun-gris, qui se lisait comme la latérite.

**Pourquoi pas forêt, latérite, cacao ou or de palme ?** Ces terrains étaient les candidats naturels. Mesurés à la primaire (ton 40, clair), ils tombent sur une teinte qui porte déjà un sens :

| Candidate | Collision mesurée (ΔE_ok, clair / sombre) |
|---|---|
| forêt `#3E6B2F` | succès 0,04 / 0,02 |
| mousse `#55693A` | succès 0,05 / 0,04 |
| savane `#7A7A2A` | argent 0,03 / 0,08 |
| cacao `#6B4A33` | latérite 0,06 / 0,03 ; argent 0,06 / 0,07 |
| mauve `#6A3F7A` | erreur 0,11 / 0,06 |

Une primaire vert forêt ferait lire chaque bouton comme un « réussi » ; une primaire latérite, comme une alerte. Les trois palettes retenues occupent donc l'arc libre du cercle (outremer, violet) et un graphite presque neutre.

Les quatre palettes statiques passent les **92 paires de contraste** chacune (`contrastes.md`, un tableau par palette, généré). Toutes sont générées en OKLCH par `outils/tokens.py` depuis leurs couleurs clés ; aucune n'est écrite à la main.

## 3. Logotype et monogramme

- **Logotype** : « pisca » en Sora 700, bas de casse, approche −2 % ; eau profonde sur clair, `#89D7D6` sur sombre. Le point du *i* est une **goutte d'or de palme**, seule touche d'or du lockup.
- **Monogramme** : le *p* du concept B (§4), utilisable seul : icône, favicon, filigrane des reçus, états vides.
- **Espace de protection** : la hauteur du *p* (corps de la panse) sur les quatre côtés.
- **Taille minimale** : 24 px de hauteur pour le logotype ; en dessous, le monogramme seul.
- **Interdits** : déformer, incliner, contourer, ombrer, recolorer hors palette, remplacer la goutte par un point rond.

Le logotype est composé avec la police ; en M1 il sera **vectorisé** (contours) pour ne pas dépendre de la police au rendu du splash.

## 4. Icône de lanceur : trois concepts

Contraintes : canevas 108 × 108, zone sûre ⌀ 66, couches `background`, `foreground`, `monochrome`, aucun texte, aucun dégradé. **Les trois concepts passent le contrôle automatique de la zone sûre** (0 pixel du premier plan hors du cercle, rendu à 432 px dans la planche).

| | A · Barbillons | B · Monogramme p | C · Le niveau |
|---|---|---|---|
| Fichiers | `a-barbillons.svg`, `-mono.svg` | `b-monogramme.svg`, `-mono.svg` | `c-niveau.svg`, `-mono.svg` |
| Récit | Le silure, reconnaissable à ses barbillons ; ce n'est pas « un poisson », c'est **le** poisson d'Audrey | Un *p* dont la panse est une tête de poisson : l'œil fait le contre-poinçon, la nageoire d'or fait la queue | Le bac vu en coupe : l'eau, la bande de la fourchette, et la pièce d'or qui se lève. Le jumeau vivant en une image |
| Exécution | Fond eau profonde `#16514C` ; corps crème ; barbillons or, trait 4,5 | Fond latérite `#A13419` ; *p* crème `#FEF9EF` ; queue or | Fond laque `#0D1514` ; bac trait 5 ; eau `#208883` ; bande `#89D7D6` ; pièce or |
| Contraste premier plan / fond | corps 8,7:1 ; barbillons 5,3:1 | *p* 6,6:1 ; queue 4,1:1 | bac 14,4:1 ; eau 4,3:1 ; pièce 10,8:1 |
| Force | Le plus parlant pour un éleveur ; ancrage espèce | **Le plus distinctif à 48 px**, porte la marque, se décline en monogramme | Raconte la promesse (l'eau qui compte) ; se prête au mouvement |
| **Risque** | À 48 px en gris, les barbillons disparaissent et il reste « un poisson » générique, comme dans cent apps de pêche ; lie la marque au silure alors que le pack espèce est neutre (tilapia, multi-élevage en V2) | Le fond latérite peut se lire « rouge = alerte » sur l'écran d'accueil ; la queue d'or se perd en gris (sans dommage : le *p* porte seul) | Fond sombre comme l'horloge voisine ; l'eau à 4,3:1 se tasse en gris ; peut évoquer une app météo ou de bain |

### Épreuve à 48 px, niveaux de gris, entre six icônes courantes

Observée dans la planche (fond photo et fond clair) le 2026-12-09 :
- **B** se repère immédiatement : un glyphe clair et fermé que n'ont pas les six voisines.
- **A** se repère comme « un poisson », mais les barbillons ne se distinguent plus.
- **C** se confond en partie avec l'horloge (même fond sombre, même trait clair).

**Recommandation : B pour l'icône et le monogramme ; A devient le motif d'accompagnement** (états vides, illustration d'accueil, filigrane de l'affiche « poissons disponibles ») ; **C devient le langage graphique du jumeau vivant** dans l'app. Rien n'oblige l'icône et l'univers à porter le même objet.

Non vérifié : le rendu sur des masques réels de constructeurs (Samsung One UI, Tecno HiOS, Infinix XOS, très présents au Cameroun) et sur un vrai lanceur ; à faire au M1 sur émulateur et sur un téléphone d'Audrey.

## 5. Splash

Chaîne continue, plafonnée à **900 ms et coupée dès que les données sont prêtes** (aucune attente artificielle) :
1. splash système : l'icône adaptative sur la surface du thème ;
2. le premier écran reprend l'icône à la même place ;
3. le logotype monte (ressort `fastSpatial`, 0,6 / 800) ;
4. la signature apparaît en fondu, en dernier ;
5. dissolution vers Aujourd'hui.

**Signature d'éditeur**, ancrée en bas, centrée, au-dessus de l'encart système : « Foyang Studio » en `labelSmall`, puis « UN STUDIO DE FOYANG TECH » en `labelLarge`, capitales, chasse +3 sp, couleur `onSurfaceVariant`. Deux emplacements seulement : le pied du splash et l'écran « À propos ». Jamais sur un reçu.

Réduction des animations : tout s'affiche d'un coup, sans mouvement. Le fond reste uni (pas de dégradé animé : sur l'entrée de gamme visée, il coûte des images sans rien dire).

## 6. Typographie

| Usage | Famille | Licence (lue à la source) | Fichier | Taille du fichier variable | `tnum` | Zéro barré |
|---|---|---|---|---|---|---|
| Titres, **tous les montants et chiffres** | **Sora** (Jonathan Barnbrook, Julián Moncada) | SIL Open Font License 1.1, `ofl/sora/OFL.txt` du dépôt google/fonts | `Sora[wght].ttf`, axe 100-800 | 111 Ko | **oui** | non |
| Texte, libellés, saisie | **Figtree** (Erik Kennedy) | SIL Open Font License 1.1, `ofl/figtree/OFL.txt` | `Figtree[wght].ttf`, axe 300-900 | 63 Ko | **oui** | non |

Vérification faite le 2026-12-09 : fichiers `OFL.txt` et `METADATA.pb` lus dans le dépôt `google/fonts` ; table GSUB de chaque `.ttf` lue par script (fonctions présentes : Sora `tnum case frac ss01 salt…`, Figtree `tnum pnum case frac ss01 ss02…`). **Mesure dans le navigateur** (Chrome, 40 px, graisse 600) : avec `tnum`, « 111111 », « 000000 » et « 888888 » ont la même largeur, 162,25 px en Sora et 150,73 px en Figtree ; sans `tnum`, « 111111 » fait 102 px et « 000000 » 182 px en Sora. Les colonnes de montants ne dansent donc pas. L'OFL autorise l'embarquement dans une application commerciale ; elle interdit seulement de vendre la police seule et d'utiliser le nom réservé pour une version modifiée.

À faire en M1 et **non mesuré ici** : sous-ensemble latin + symboles (`F`, `–`, `±`, `≈`) avec `pyftsubset`, et mesure du gain sur l'APK (budget de taille de la phase 3). Aucune des deux polices n'a de zéro barré : la confusion 0/O est traitée autrement (les champs numériques n'acceptent que des chiffres, clavier numérique ; les références alphanumériques de reçu évitent la lettre O).

## 7. Ton de voix : une grande sœur qui sait compter

Tutoiement, phrases courtes, verbes d'action, le chiffre en FCFA avant l'adjectif. Elle connaît le métier et la comptabilité ; elle ne fait pas la leçon et ne félicite pas pour rien.

| Registre | C'est | Ce n'est pas |
|---|---|---|
| Direct | « Nourris le bac A : 2,2 kg » | « Il est recommandé de procéder au nourrissage » |
| Chiffré | « Ce mort te coûte 1 450 F » | « Une perte a été enregistrée » |
| Honnête | « Entre 230 et 241 poissons, d'après ta dernière pesée » | « 235 poissons » (quand on ne le sait pas) |
| Sobre | « Enregistré » | « Bravo ! 🎉 » |
| Utile dans l'erreur | « 3 kg, c'est plus que ton stock (2,4 kg). Tu as reçu un sac ? » | « Valeur invalide » |
| Respectueux du temps | « 2 ventes à encaisser : 9 000 F » | Un paragraphe d'explication |
| Grande sœur | « Le kg te revient à 1 080 F. Sous 1 200 F, tu vends à perte » | « Attention ! Prix trop bas ! » |

Règles :
- **Le verbe d'abord**, sur les boutons : « Nourri », « Vendre », « Encaisser », « Envoyer le reçu ».
- **Un montant se lit en toutes lettres** pour TalkBack (« mille quatre cent cinquante francs CFA ») et une fourchette « entre 230 et 241 » (ENF-5.3).
- **Une icône et un mot** accompagnent toujours une couleur d'état (ENF-5.6).
- **Jamais de jargon** (« IC » s'écrit « aliment par kg de poisson » à la première occurrence, avec « IC » entre parenthèses).
- L'anglais (M7) sera **réécrit**, pas traduit ; le registre y est « a friend who's good with numbers ».
