# Phase 2 : identité et design system

| Livrable | Contenu |
|---|---|
| [`identite.md`](identite.md) | Nom et disponibilité vérifiée, palette, logotype, 3 concepts d'icône avec épreuve à 48 px, splash, typographie (licences et `tnum` vérifiés), ton de voix |
| [`tokens.md`](tokens.md) + [`tokens.json`](tokens.json) | Couleurs claires et sombres générées en OKLCH, typographie, espacements, formes, élévations, mouvement (Material 3 Expressive) |
| [`contrastes.md`](contrastes.md) | Les 92 paires de contraste calculées, 0 échec (généré) |
| [`composants.md`](composants.md) | Les 7 composants de base |
| [`directions/`](directions/) | 3 directions en maquettes interactives, et [`critique.md`](directions/critique.md) avec la recommandation |
| [`identite/`](identite/) | SVG des icônes, planche d'épreuve, logotype et splash |
| [`outils/`](outils/) | `tokens.py` (générateur et contrôle des contrastes), `base.json` (tokens fixes) |

Régénérer après toute modification d'une couleur clé ou de `outils/base.json` :

```
python docs/02-design/outils/tokens.py
```

Le script réécrit `tokens.json`, `contrastes.md` et `directions/commun/tokens.css`. Il sort en erreur si un contraste passe sous son seuil.

Voir les pages HTML (la planche d'icônes charge ses SVG par `fetch`, qui exige un serveur) :

```
python -m http.server 8791 --directory docs/02-design
```

puis `http://localhost:8791/directions/` et `http://localhost:8791/identite/planche-icones.html`.

Les écrans du MVP avec tous leurs états (`maquettes/`) viendront dans un lot suivant.
