# Phase 2 : identité et design system

| Livrable | Contenu |
|---|---|
| [`identite.md`](identite.md) | Nom et disponibilité vérifiée, palette, logotype, 3 concepts d'icône avec épreuve à 48 px, splash, typographie (licences et `tnum` vérifiés), ton de voix |
| [`tokens.md`](tokens.md) + [`tokens.json`](tokens.json) | Cinq palettes au choix (quatre statiques, plus la Dynamique), claires et sombres, générées en OKLCH ; typographie, espacements, formes, élévations, mouvement (Material 3 Expressive) |
| [`contrastes.md`](contrastes.md) | 92 paires par palette (368 au total), plus 4 416 paires simulées pour la Dynamique ; différences entre palettes ; 0 échec (généré) |
| [`composants.md`](composants.md) | Les 8 composants de base, dont la pastille de couleurs |
| [`directions/`](directions/) | 3 directions en maquettes interactives, et [`critique.md`](directions/critique.md) avec la recommandation |
| [`identite/`](identite/) | SVG des icônes, planche d'épreuve, logotype et splash |
| [`outils/`](outils/) | `tokens.py` (générateur et contrôle des contrastes), `base.json` (tokens fixes) |

Régénérer après toute modification d'une couleur clé ou de `outils/base.json` :

```
python docs/02-design/outils/tokens.py
```

Le script réécrit `tokens.json`, `contrastes.md`, `directions/commun/tokens.css` et `directions/commun/palettes.js`. Il sort en erreur si un contraste passe sous son seuil, si deux palettes sont trop proches, ou si les tokens de domaine diffèrent d'une palette à l'autre.

Voir les pages HTML (la planche d'icônes charge ses SVG par `fetch`, qui exige un serveur) :

```
python -m http.server 8791 --directory docs/02-design
```

puis `http://localhost:8791/directions/` et `http://localhost:8791/identite/planche-icones.html`.

Les écrans du MVP avec tous leurs états (`maquettes/`) viendront dans un lot suivant.
