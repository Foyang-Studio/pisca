# Packs de données — format et règles

Toute valeur métier de Pisca (ration, seuil, dose, taux, barème, mention de reçu) vit dans un pack JSON versionné. Aucune constante métier dans le code (annexe §3.1, règle R10 de la méthode).

| Pack | Fichier (phase 1) | Contenu |
|---|---|---|
| `SpeciesPack` | `species/clarias-gariepinus.json` | Tables de ration et de température, repas, granulés, protéines, courbes de croissance, IC, densité, eau, mortalité, santé et doses, tri, récolte |
| `CountryPack` | `country/CM.json` | Devise, langue, fiscalité (IGS), mentions de reçu, moyens de paiement et frais, prix de marché par défaut, catégories de dépenses |
| `RulePack` | `rules/advisor-rules.json` | Les règles du conseiller (C §8 et A) : déclencheur, calcul, message, action, source, paramètres |

En M1, ces fichiers deviennent des ressources du module `core:packs`. Les fichiers de ce dossier sont la **source** relue en phase 1. Le module de M1 les copie ; un test vérifie que les deux copies sont identiques.

## Enveloppe commune

```json
{
  "packType": "SpeciesPack",
  "id": "clarias-gariepinus",
  "version": "1.0.0",
  "schemaVersion": 1,
  "updated": "2026-12-09",
  "status": "complete | provisional",
  "sources": { "<cléSource>": { "title": "...", "url": "...", "consulted": "2026-12-09" } },
  "...": "contenu propre au type"
}
```

## Une valeur

Toute valeur scalaire qu'un utilisateur ou un conseiller pourrait contester est écrite sous la forme d'un **objet valeur** :

```json
{ "value": 40, "unit": "kg/m3", "source": "A§0.8", "status": "HYPOTHESIS", "confidence": "medium", "editable": true }
```

- `status` : `SOURCED` (citée), `CALCULATED` (calculée à partir d'une source citée ; le calcul est dans `note`), `HYPOTHESIS` ou `TO_CONFIRM` (source secondaire, à confirmer dans le texte officiel).
- `confidence` : `low`, `medium` ou `high`, pour les HYPOTHÈSES.
- `editable` : `true` si la valeur est modifiable dans les paramètres avancés. **Toute HYPOTHÈSE est modifiable** (annexe §3.1) et l'interface la signale comme telle.
- `source` : une clé de `sources`, éventuellement suivie d'une précision (« A§0.8 », « hecht2013:p474 »).
- Les grandes tables (ration, courbes) portent `source` et `status` au niveau de la table, pas à chaque cellule.

## Versionnement
- `version` suit SemVer : **majeure** quand le schéma ou le sens d'une valeur change ; **mineure** pour de nouvelles valeurs ; **corrective** pour la correction d'une valeur.
- Une ferme enregistre la version du pack avec chaque calcul figé (par exemple, la ration conseillée enregistrée dans `FeedingEvent`). Un changement de pack ne réécrit pas l'historique.
- Les surcharges de l'utilisateur sont stockées à part (`PackOverride` : clé, valeur, date). Elles survivent aux mises à jour de pack.

## Validation
- Schéma JSON par type de pack (`*.schema.json`, écrits en phase 3), vérifié en CI.
- Tests de cohérence : chaque `source` existe dans `sources` ; les tables sont monotones quand elles doivent l'être (la courbe de croissance croît) ; aucune valeur `HYPOTHESIS` n'est marquée `editable: false`.
