# ADR-004 — Écran d'ouverture : splash système puis ouverture Compose, sur l'horloge du processus

- **Statut** : **accepté le 2026-12-10** : le fondateur retient le concept **A « Goutte »**. Les concepts B et C restent dans la maquette pour mémoire.
- **Exigences** : US-00 (CA-00.1 à 00.5), ENF-3.1, ENF-3.6.
- **Spécification** : `docs/02-design/identite.md` §5.
- **Maquette** : `docs/02-design/identite/splash.html`.

## Contexte

Le fondateur veut une ouverture « futuriste, waouh », signée de l'éditeur, qui porte la version et le nom de la ferme. Trois contraintes la bornent :
1. Depuis Android 12, le système affiche lui-même un splash. L'API `SplashScreen` n'y permet qu'une icône, éventuellement animée, sur un fond uni, plus une image de marque en bas.
2. ENF-3.1 accorde 1,5 s jusqu'à Aujourd'hui, et CA-00.2 interdit que l'animation allonge le démarrage.
3. Le parc visé est d'entrée de gamme. CA-00.5 exige donc une mesure du coût, pas une impression.

## Options

| Option | Pour | Contre |
|---|---|---|
| 1. Tout dans l'icône animée du splash système (AVD) | aucun écran de plus | une icône seulement, et ni texte ni nom de ferme possibles ; durée plafonnée par le système ; pas d'équivalent sur ordinateur |
| 2. Splash système, puis écran d'ouverture Compose à **durée fixe** | simple | allonge le démarrage sur les appareils rapides et décale l'animation sur les lents : viole CA-00.2 |
| 3. **Splash système, puis écran d'ouverture Compose sur l'horloge du processus** | le « waouh » complet, sans jamais allonger ; même déroulé sur ordinateur | il faut que la première image Compose soit identique au pixel près à la dernière image système, et cela se vérifie |

## Décision

**Option 3.**
- La première image Compose reproduit le splash système : même fond `sys.brand.deepWater`, même monogramme au même centre et au même diamètre (160 dp). La vue système est retirée sans animation de sortie.
- Les échéances se lisent sur l'horloge du processus (`Process.getStartUptimeMillis()`). Le concept est joué en entier dans le temps qui reste avant le plafond : version longue 1 400 ms, courte 700 ms, dévoilement compris. Un appareil lent voit une animation comprimée, jamais une animation décalée.
- Le dévoilement part à `max(plafond − 220 ms, données prêtes)`, ou au toucher. Aujourd'hui, composé dessous dès le départ, est **interactif dès le début du dévoilement**.
- Si les données sont en retard, l'écran tient sa composition finale avec une attente vivante (un sonar), sans ajouter de séquence.
- Ouverture depuis une notification, un raccourci ou un lien profond : pas d'écran d'ouverture. Le splash système reste jusqu'aux données (`setKeepOnScreenCondition`).
- Réduction des animations : composition statique d'un coup, puis un fondu.
- Rendu : Canvas Compose avec des pinceaux mis en cache. Les caustiques passent par AGSL (`RuntimeShader`) sur Android 13+, avec un repli dessiné en basse résolution. Aucun dégradé plein écran n'est recalculé à chaque image.
- Tous les paramètres sont des tokens : `sys.motion.splash`, `sys.motion.spring`, `sys.brand`.

**Concept** : trois concepts sont maquettés, A « Goutte », B « Banc » et C « Profondeur ». La recommandation est **A**. C'est le seul dont la fin justifie le début (la goutte d'or devient le point du i), dont la version courte reste lisible et dont le coût est faible. B défait la marque et coûte 600 traits par image. C assombrit l'écran au moment de l'attente, et son flou n'a pas de repli avant Android 12. La critique complète est dans `identite.md` §5.4.

## Conséquences

- Un composant `OpeningScreen` dans `:core:designsystem`, piloté par un état `OpeningState(relaisMs, donneesPretes, situation, reduit)` et testé sur la JVM avec une horloge injectée (R7). Ses captures Roborazzi : image système, mi-parcours, composition finale et version statique.
- La version longue est jouée **une fois** par `versionCode`. Le dernier `versionCode` vu est rangé dans DataStore.
- Mesures obligatoires (ENF-3.6), dans `mouvement.md` §6 : `StartupTimingMetric` et `FrameTimingMetric` sur l'ouverture froide, en version longue, courte et statique.
- Ce qui n'est pas vérifié est écrit dans `identite.md` §5.7 : le rendu sur matériel, l'image de marque sur Android 12 à 16, et l'identité au pixel entre la dernière image système et la première image Compose.
