# Plan de mesure — Pisca

**Principe (décision du fondateur du 2026-12-09, option a).** Aucun service tiers avant M7. Avant M7, les événements produit sont **journalisés localement** dans la base, en ajout seul, sans aucune donnée personnelle. Le fondateur les lit à partir de la sauvegarde d'Audrey (avec son accord) ou dans un écran de diagnostic caché. À partir de M6, ils peuvent remonter au serveur Pisca (hébergé dans l'UE), avec consentement. Sentry UE ne sert qu'aux plantages, et seulement à partir du lancement public.

**Contenu d'un événement** : nom, horodatage, version de l'app, plateforme, identifiant anonyme de ferme (UUID aléatoire, sans lien avec une identité), et propriétés. Ni nom de client, ni montant exact (montants arrondis en tranches), ni texte libre.

## 1. Objectifs → indicateurs → événements

| Objectif (PRD §1) | Indicateur | Événements |
|---|---|---|
| **Activation** : la reprise est faite et le premier aha est vu | % de fermes dont la reprise ou le premier lot est créé en ≤ 10 min ; délai jusqu'au premier « Nourri » | `onboarding_started`, `onboarding_completed {country, species, resumed:bool, duration_s}`, `batch_created {source: new|resume}`, `twin_viewed`, `first_feed_logged` |
| **O1, usage quotidien** | Jours avec un « Nourri » / jours du lot actif ; repas marqués / repas prévus | `feed_logged {on_time:bool, corrected:bool, delay_min}`, `meal_missed` (calculé le soir) |
| **O2, le cahier est remplacé** | Saisies par type et par semaine | `mortality_logged`, `sampling_logged`, `sale_logged {fields_used, duration_s, payment}`, `expense_logged`, `feed_purchase_logged` |
| **Rapidité (critères de réussite §9)** | Durée médiane d'une vente ; durée de la reprise | `sale_logged.duration_s`, `onboarding_completed.duration_s` |
| **O3, calculs justes** | Écart entre prévision et réel de l'aliment sur 14 jours ; écart entre l'effectif estimé et un comptage | `forecast_checked {abs_error_pct}`, `count_logged {gap_pct}` |
| **O5, conseiller crédible** | Taux de « pas pertinent » ; taux de « fait » par règle | `advice_shown {rule_id, stake_band}`, `advice_action {rule_id, action: done|later|irrelevant}` |
| **Reçus et crédit** | Reçus partagés / ventes ; relances envoyées / dettes échues | `receipt_shared {format: pdf|image}`, `reminder_prepared`, `debt_settled {days_band}` |
| **Rétention** | Fermes actives à J7, J30 et J90 ; jours actifs par semaine | `app_opened` (une fois par jour au plus) |
| **Sécurité des données** | Sauvegardes faites par mois ; restaurations réussies ou en échec | `backup_created`, `restore_completed {ok:bool, error_code}` |
| **Conversion (M7)** | Essais activés ; passage de l'essai au payant ; paywall vu → code saisi | `paywall_viewed {trigger}`, `trial_activated`, `license_activated {tier, period}`, `trial_expired` |

## 2. Signaux d'alerte calculés (analyse-concept §9)
- Plus de 2 jours sans `feed_logged` alors qu'un lot est actif.
- 3 `advice_action{irrelevant}` de suite sur une même règle → la règle est à revoir.
- `count_logged.gap_pct` > 20 %.
- Aucun `sale_logged` pendant 14 jours alors que la biomasse dépasse le poids de vente visé.

## 3. Mise en œuvre
- Une interface `Analytics` dans le domaine, avec une implémentation `LocalEventLog` (table Room en ajout seul) dès M2. L'implémentation qui remonte au serveur arrive en M6, derrière le consentement.
- Le catalogue des événements est une **énumération typée** : pas de chaînes libres, et un test vérifie qu'aucune propriété ne contient de texte libre.
- Audrey est prévenue que l'app compte ses usages sur son téléphone, et rien de plus. Ses données ne sont lues qu'avec son accord, dans le cadre du cas chiffré publié (décision du 2026-12-09).
