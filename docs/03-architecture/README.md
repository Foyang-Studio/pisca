# Phase 3 : architecture

| Livrable | Contenu |
|---|---|
| [`modules.md`](modules.md) | Graphe de modules, règle R3 outillée, plugins de convention, catalogue de versions, emplacement de l'aide, de l'index de recherche et du mouvement |
| [`qualite.md`](qualite.md) | Cibles chiffrées Q1 à Q15 (démarrage, images, taille de l'APK, plantages, couverture, accessibilité), appareil de référence, porte de qualité |
| [`tests.md`](tests.md) | Pyramide, test de chaîne sans doublure, garde de l'aide (CA-05.3), restauration en CI, gardes de règles et preuve qu'elles mordent, golden tests sur les packs, Macrobenchmark |
| [`ci.md`](ci.md) + [`.github/workflows/`](../../.github/workflows/) | Les quatre jobs, secrets, budget ; **protection de `main` impossible sur l'offre gratuite** (décision à prendre) |
| [`jalons.md`](jalons.md) | M1 à M7 : périmètre, porte commune, porte de chaque jalon |
| [`spike-m1.md`](spike-m1.md) | Le spike de compilation du jour 1 de M1 : S1 à S11, ordre de repli |

ADR de la phase 3 : ADR-005 à ADR-014 (`docs/adr/README.md`). Ils sont tous au statut « proposé ».

Les packs sont vérifiés dès ce lot, en local comme en CI :

```
python docs/01-spec/packs/outils/verifier.py --strict
```

Le script exige `jsonschema` avec `--strict`. Il contrôle les schémas de `docs/01-spec/packs/schema/` et la cohérence : objets valeur, sources, invariants, tables et références entre packs.
