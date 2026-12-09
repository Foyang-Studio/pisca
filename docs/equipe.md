# Méthode de travail : trois sessions

Décidée par le fondateur le 2026-12-09. Toutes les sessions sont **locales** (aucune session distante) et rangées dans la section « PISCA · équipe » de la barre latérale.

| Rôle | Session | Modèle | Ce qu'elle fait | Ce qu'elle ne fait pas |
|---|---|---|---|---|
| **Coordination** | Pisca · Coordination | Opus 5.5, medium | Découpe le travail en lots, écrit les briefs, tient `STATUS.md` et `docs/` de pilotage, relaie au fondateur, **fusionne** une PR quand la Revue l'a approuvée et que la CI est verte | Ne code pas les livrables ; ne fusionne jamais une PR bloquée |
| **Dev** | Pisca · Dev | Opus 5.5, medium | Produit les livrables (documents de phase, maquettes, code) dans **son propre worktree**, une branche et une PR par lot | Ne pousse jamais sur `main` ; ne fusionne pas |
| **Revue** (garde-fou) | Pisca · Revue | Fable 5.2, medium | Relit chaque PR contre les règles R1-R12, l'ADR et les spécifications ; vérifie les chiffres ; rend un verdict | Ne corrige pas le code elle-même ; n'écrit pas sur les branches de Dev |

## Le cycle d'un lot
1. La Coordination envoie un brief à Dev (périmètre, fichiers, définition de « fini »).
2. Dev travaille sur `lot/<nom>`, ouvre une PR vers `main` et prévient la Coordination.
3. La Coordination transmet la PR à la Revue.
4. La Revue commente la PR et pose **un label** : `revue:ok` ou `revue:bloque` (GitHub interdit d'approuver sa propre PR, et les trois sessions utilisent le même compte : le label tient lieu d'approbation).
5. Bloquée : Dev corrige sur la même branche, la Revue relit. Approuvée et CI verte : la Coordination fusionne (squash), puis met `STATUS.md` à jour.

## Règles communes
- Auteur des commits : **Foyang Studio** ; seul co-auteur autorisé : Cyrille Foyang. Aucune mention d'outil (R11).
- Toute question qui appartient au fondateur passe par la Coordination.
- Les sessions communiquent par message direct. Chacune tient à jour **son fichier d'état** `.team/status/<rôle>.json` (non versionné), lu par le cockpit.

## Fichier d'état d'une session (`.team/status/<rôle>.json`)
```json
{
  "role": "dev",
  "sessionId": "local_…",
  "updated": "2026-12-09T22:30:00Z",
  "state": "working | waiting | blocked | idle",
  "doing": "Phase 2 : directions de navigation, maquette B",
  "next": "Ouvrir la PR lot/phase2-directions",
  "waitingOn": null,
  "pr": 3,
  "progress": 0.4
}
```
Mettre à jour à chaque changement de tâche, d'attente ou de PR : c'est ce que le fondateur voit dans le cockpit.
