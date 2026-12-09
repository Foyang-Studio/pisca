# STATUS — Pisca
Mis à jour : 2026-12-09
Phase : 0-Versions
Jalon courant : M0 — Phases 0-3 (versions, spec, design system, architecture) — 15% — échéance 2026-12-23
Santé : vert — phase 0 terminée le jour même ; la phase 1 attend les chiffres d'Audrey (au plus tard le 2026-12-16)
Type : App
Cibles vérifiées : Android ❌ · iOS hors périmètre · Web ❌ (à partir de M6) · Desktop ❌
Service (SaaS) : sans objet (serveur de synchronisation à partir de M6)
Qualité (dernier jalon) : — — écarts restants : aucun jalon clos

## Fait depuis la dernière mise à jour
- 2026-12-09 : dossier `docs/00-origine/` lu en entier (recherches A à D, conception, brief, prototype).
- 2026-12-09 : versions revérifiées à la source primaire (Maven Central, Google Maven, Gradle, GitHub, kotlinlang.org, developer.android.com) → `docs/adr/ADR-001-versions-et-socle.md`.
  - Socle : Kotlin 2.5.0, Compose Multiplatform 1.13.0, Gradle 9.8.1, Room 3.0.3, KSP 2.3.15, Koin 4.2.2, Navigation3 1.2.0.
  - **Écart corrigé par rapport à la recherche D** : AGP **9.4.1** au lieu de 9.5.3. La table officielle limite KGP 2.5.0 à AGP 9.4.1 au plus.
  - L'ADR est accepté sous réserve d'un spike de compilation le premier jour de M1, avec un ordre de repli défini.
- 2026-12-09 : plan des phases 1 à 3 écrit (`docs/00-plan-phases-1-3.md`) ; questionnaire pour Audrey prêt (`docs/01-spec/recueil-audrey.md`).
- 2026-12-09 : dépôt git local initialisé.

## Prochaines étapes
- Phase 1 (du 2026-12-10 au 2026-12-16) : analyse du concept, PRD avec critères d'acceptation, exigences non fonctionnelles, plan de mesure, packs silure et Cameroun sourcés, catalogue des golden tests, vérification fiscale dans les textes officiels (IGS, SMT, frais MoMo et OM).
- Phase 2 (du 2026-12-15 au 2026-12-19) : identité, tokens, composants, maquettes avec tous leurs états.
- Phase 3 (du 2026-12-19 au 2026-12-23) : modules, ADR, `qualite.md`, tests, CI, plan des jalons M1-M7.
- Poste : installer `platforms;android-37.0` avant M1.

## Blocages / décisions attendues du fondateur
- **Action** : transmettre `docs/01-spec/recueil-audrey.md` à Audrey (appel de 20 min ou réponses vocales WhatsApp) et rapporter ses réponses **avant le 2026-12-16**. Sans elles, les valeurs par défaut restent celles de la recherche (aliment à 1 300 F/kg, 26 °C, délai fournisseur de 2-3 jours).
- [DEC] Où héberger le code et la CI ? — options : GitHub privé (Actions, runner Windows pour le MSI, macOS plus tard pour iOS) / GitLab privé / local seulement, sans CI — **recommandation : GitHub privé**, à créer avant M1 (2026-12-24). Le brief prévoit la CI et la restauration testée en CI.
- [DEC] Suivi des plantages et analytics ? — options : (a) rien de tiers avant M7 : journal de plantage local, joint à la sauvegarde et envoyable par l'utilisatrice ; Sentry (région UE), avec consentement explicite, à partir du lancement public / (b) Sentry UE avec consentement dès M2 / (c) Firebase Crashlytics et Analytics — **recommandation : (a)**. Avant M7, il y a une seule utilisatrice, avec qui on est en contact direct ; cela évite tout transfert de données et tout sujet RGPD. L'objectif de 99,5 % de sessions sans plantage se mesure à partir du lancement.
- [DEC] Essai gratuit du palier Ferme ? Le prototype affiche « Essayer 30 jours », le brief n'en parle pas — options : essai de 30 jours activé par un code gratuit / pas d'essai (le palier Découverte suffit) — **recommandation : essai de 30 jours par code**. C'est cohérent avec le paiement par code d'activation et cela n'engage rien avant M7. Échéance : 2026-12-16, pour le PRD.
- [DEC] Statut d'Audrey si elle a plus de 2 bacs (au-delà du palier gratuit) — options : licence Ferme offerte en tant que ferme pilote, contre son accord pour publier un cas chiffré / palier gratuit avec 2 bacs seulement — **recommandation : licence Ferme offerte, sans limite de durée**. Échéance : M7, sans effet sur le MVP.

## Métriques (si lancé)
- Non lancé.
