# Phase 2 : identité et design system

| Livrable | Contenu |
|---|---|
| [`identite.md`](identite.md) | Nom et disponibilité vérifiée, palette, logotype, 3 concepts d'icône avec épreuve à 48 px, écran d'ouverture (§5, ADR-004), typographie et ses quatre accords au choix, taille du texte, ton de voix |
| [`tokens.md`](tokens.md) + [`tokens.json`](tokens.json) | Cinq palettes au choix (quatre statiques, plus la Dynamique), claires et sombres, générées en OKLCH ; typographie, espacements, formes, élévations, mouvement (Material 3 Expressive) |
| [`contrastes.md`](contrastes.md) | 92 paires par palette (368 au total), plus 4 416 paires simulées pour la Dynamique ; différences entre palettes ; 0 échec (généré) |
| [`composants.md`](composants.md) | Les 8 composants de base, dont la pastille de couleurs ; recherche unique, aide et rubrique Apparence (§9 à §12) |
| [`mouvement.md`](mouvement.md) + [`mouvement.html`](mouvement.html) | Charte du mouvement : principes, version réduite, catalogue M1 à M22, haptique, parcours Macrobenchmark ; démonstration jouable |
| [`directions/`](directions/) | 3 directions en maquettes interactives, et [`critique.md`](directions/critique.md) avec la recommandation |
| [`identite/`](identite/) | SVG des icônes, planche d'épreuve, logotype, et [`splash.html`](identite/splash.html) : l'écran d'ouverture en trois concepts jouables |
| [`outils/`](outils/) | `tokens.py` (générateur et contrôle des contrastes), `base.json` (tokens fixes) |

Régénérer après toute modification d'une couleur clé ou de `outils/base.json` :

```
python docs/02-design/outils/tokens.py
```

Le script réécrit `tokens.json`, `contrastes.md`, `directions/commun/tokens.css`, `directions/commun/palettes.js` (palettes et accords typographiques) et `directions/commun/motion.js` (ressorts, chorégraphie, écran d'ouverture). Il sort en erreur si un contraste passe sous son seuil, si deux palettes sont trop proches, ou si les tokens de domaine diffèrent d'une palette à l'autre.

Voir les pages HTML (la planche d'icônes charge ses SVG par `fetch`, qui exige un serveur) :

```
python -m http.server 8791 --directory docs/02-design
```

puis `http://localhost:8791/directions/`, `http://localhost:8791/identite/splash.html`, `http://localhost:8791/mouvement.html` et `http://localhost:8791/identite/planche-icones.html`.

Les écrans du socle (M1-M5) avec tous leurs états (`maquettes/`) viendront dans un lot suivant.
