# ADR-008 — Plateforme : PDF, partage, notifications, fichiers, haptique

- **Statut** : proposé le 2026-12-10
- **Décideur** : ingénieur principal
- **Exigences** : ENF-9.2 (`expect/actual` limité aux vrais besoins, derrière des interfaces), ENF-7.7 (l'app prépare, l'utilisatrice envoie), CA-51.3, I1 (Nourri depuis la notification)

## Décision

Toute capacité de plateforme passe par une **interface déclarée dans `core:platform`**. L'implémentation est choisie par Koin dans le module d'entrée, et le domaine ne voit que l'interface. `expect/actual` ne sert qu'à fournir ces implémentations, jamais dans `core:domain`.

| Interface | Rôle | Android | Desktop (JVM) | Web (M6) |
|---|---|---|---|---|
| `ReceiptRenderer` | Reçu, avoir et bilan en PDF et en image (PNG), depuis un `ReceiptDocument` neutre (texte, lignes, totaux, QR) | `android.graphics.pdf.PdfDocument` ; image par `Canvas` | Apache PDFBox 3.0.8 ; image par Skia (Compose `ImageBitmap`) | Génération côté serveur (M6) ; en attendant, image seule par Skia Wasm |
| `ShareSheet` | Partager un fichier ou un texte, avec un message prérempli | `Intent.ACTION_SEND` + `FileProvider` ; WhatsApp ciblé si installé, sinon sélecteur | Lien `https://wa.me/?text=` ouvert dans le navigateur, et fichier enregistré à côté | `navigator.share` si présent, sinon `wa.me` |
| `Notifier` | Rappels de repas, de pesée, de sauvegarde, d'achat ; **action « Nourri »** dans la notification (I1) | Alarmee 2.8.0 ; action par `BroadcastReceiver` qui écrit l'événement par le même cas d'usage que l'écran | Alarmee (notification système Windows), sans action | Alarmee (Web Notifications), sans action |
| `FileStore` | Choisir, enregistrer, lire un fichier (sauvegarde, restauration, export CSV) | FileKit 0.17.1 (SAF) | FileKit (boîte de dialogue système) | FileKit (téléchargement, sélection) |
| `Haptics` | Retours haptiques nommés : `confirm`, `reject`, `tick`, `longPress` (tokens `haptics`, `mouvement.md` §5) | `HapticFeedbackConstants` ; repli décrit dans `mouvement.md` | Aucun (no-op) | `navigator.vibrate`, si l'utilisatrice a touché la page |
| `PermissionGate` | Permission de notification (Android 13 et plus) | Calf 0.14.0 | Toujours accordée | API Notifications |

**Contrats communs :**
- **Une action de plateforme ne vaut jamais confirmation métier.** Une vente est enregistrée avant le partage du reçu, et un partage annulé ne l'annule pas.
- **Aucune lecture des contacts** sans geste explicite : le sélecteur système seulement (ENF-7.7).
- **Action « Nourri » depuis la notification.** Elle appelle `RecordMeal`, le cas d'usage du bouton. La garantie transactionnelle est donc la même (ADR-006). Le retour se fait par une notification mise à jour : « Bac A nourri, annuler pendant 10 s ».
- **Fichiers temporaires de partage :** ils sont écrits dans le cache de l'app et effacés au démarrage suivant.

## Options écartées

- **Une bibliothèque PDF multiplateforme.** Aucune n'a été vérifiée mûre sur les trois cibles (ADR-001 §3.2).
- **L'API WhatsApp Business.** Il faudrait un compte, et l'app enverrait à la place de l'utilisatrice, ce qui est contraire à ENF-7.7.

## Conséquences

- **Doublures :** chaque interface a sa doublure dans `core:testing`. Le domaine et les ViewModels se testent sur la JVM.
- **Test d'image :** le rendu du reçu en image a un test Roborazzi sur la JVM. Le PDF a un test d'extraction de texte (PDFBox sur la JVM) qui vérifie les mentions obligatoires et l'**absence** des formules interdites (`receipt.forbiddenClaims`).
- **Non vérifié :**
  - l'action dans la notification sur Android 14 et plus, avec l'appli tuée : test d'instrumentation en M2 ;
  - `wa.me` avec un texte long sur Windows : essai manuel en M3.
