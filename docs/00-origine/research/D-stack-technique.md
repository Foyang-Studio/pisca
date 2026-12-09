# D — Stack technique Kotlin Multiplatform (vérifiée le 2026-12-09)

Contexte : application de gestion piscicole en Kotlin Multiplatform et Compose Multiplatform (CMP). Cibles prioritaires : Android, Desktop JVM (Windows) et Web. iOS viendra plus tard. Le poste de développement est sous Windows.

**Méthode.** Chaque version a été relevée le 2026-12-09 à l'une de ces sources :
- les fichiers `maven-metadata.xml` de Maven Central (`repo1.maven.org`) et de Google Maven (`dl.google.com/android/maven2`) ;
- les pages GitHub Releases, lues via l'API GitHub ;
- les pages officielles de kotlinlang.org et developer.android.com.

Quand la date vient du champ `lastUpdated` de Maven, elle est notée « (Maven) ». Elle correspond à la dernière publication de l'artefact. **NON VÉRIFIÉ** signale ce que je n'ai pas pu confirmer à une source primaire. Les avis et recommandations sont présentés comme tels.

Format : `élément — version / statut — date — URL`

---

## 1. Langage, UI, outillage de build

### 1.1 Versions

- **Kotlin** — **2.5.0** (stable, release de langage) — 2026-12-02 — https://kotlinlang.org/docs/releases.html, https://github.com/JetBrains/kotlin/releases
  - Les versions précédentes : 2.4.21 (2026-10-08) et 2.4.0 (2026-06-03). La 2.5.20 est prévue pour mars 2027.
  - **Kotlin/Wasm passe en Stable dans la 2.5.0** — https://kotlinlang.org/docs/whatsnew25.html
    - Restent en évolution : l'interop JS, le Component Model et `@WasmImport`/`@WasmExport`.
    - Webpack devient optionnel : `browser(bundler = KotlinBrowserBundler.NONE)` produit des modules ES.
    - Le DSL de tests navigateur basé sur Playwright fonctionne aussi pour `wasmJs`.
  - Compatibilité Gradle : complète de **8.14 à 9.8.1**. Les versions plus récentes fonctionnent, avec des avertissements de dépréciation.
  - AGP minimum : 8.8.2. **`kotlin-android` et `androidTarget` sont dépréciés** : il faut passer à AGP 9 et à son Kotlin intégré, et renommer `androidTarget` en `android`.
  - **JDK 17 minimum** pour faire tourner le compilateur.
  - Le changelog de la RC2 mentionnait une régression de performance Wasm (`cos` environ 47 % plus lent). Je n'ai pas vérifié si elle est corrigée dans la 2.5.0 finale (**NON VÉRIFIÉ**).
- **Compose Multiplatform** — **1.13.0** (stable) — 2026-12-01 (Maven et GitHub) — https://github.com/JetBrains/compose-multiplatform/releases, https://kotlinlang.org/docs/multiplatform/whats-new-compose-113.html
  - Il s'appuie sur Jetpack Compose 1.13.0 et Material3 1.5.0.
  - Versions JetBrains liées : Lifecycle 2.11.0, Navigation 2.10.0, Navigation3 1.2.0, Material3 Adaptive 1.4.0-alpha01.
  - Web : `ComposeViewport`, `ComposeViewportConfiguration` et l'API `preload*` deviennent stables. `skiko.wasm` passe de 8,6 Mo à 7,4 Mo.
  - Desktop : cache AppCDS/AOT ; JBR 25 est recommandé pour l'AOT.
  - Kotlin requis : 2.1.0 au minimum ; 2.2.20 recommandé pour le web. La dernière version de CMP est toujours compatible avec la dernière version de Kotlin. — https://kotlinlang.org/docs/multiplatform/compose-compatibility-and-versioning.html

### 1.2 Statut de Compose Multiplatform pour le Web (Wasm)

- **Bêta** — passé en bêta avec la 1.9.0 (septembre 2025) — https://blog.jetbrains.com/kotlin/2025/09/compose-multiplatform-1-9-0-compose-for-web-beta/
- La table de stabilité officielle indique toujours « Web based on Kotlin/Wasm : Beta » pour l'UI Compose. Cette page date du 2025-09-10. — https://kotlinlang.org/docs/multiplatform/supported-platforms.html
- **Je n'ai trouvé aucune annonce de passage en Stable de Compose for Web**, ni dans les notes de la 1.13.0 ni sur le blog JetBrains. Il ne faut pas confondre :
  - **Kotlin/Wasm**, le compilateur, est Stable depuis la 2.5.0 ;
  - **Compose for Web**, la bibliothèque d'UI, est en **Bêta**.
- **Navigateurs** (WasmGC et exception handling obligatoires) : Chrome et dérivés Chromium **119+**, Firefox **120+**, Safari **18.2+**. Il n'y a **pas de repli automatique** pour les navigateurs plus anciens. — https://kotlinlang.org/docs/wasm-faq.html (page du 2026-11-26)

### 1.3 Kotlin/JS comme alternative

- **Kotlin/JS** — Stable (cœur KMP) — même page de stabilité.
- Pour l'UI Compose sur cible `js`, la table de stabilité ne donne **aucun statut**.
- Certaines bibliothèques publient bien une variante `js` de leurs artefacts Compose (Vico 3.2.2 a « restauré » sa cible JS Compose). Cela laisse penser qu'une cible Compose `js` existe en pratique.
- **NON VÉRIFIÉ** : l'existence d'un mode de compatibilité officiel « Wasm avec repli JS » dans CMP 1.13.
- Avis : utiliser Kotlin/JS uniquement pour un repli sur vieux navigateurs, au prix d'un bundle plus lourd et d'un rendu plus lent. Viser Wasm en priorité.

### 1.4 Android Gradle Plugin, Gradle, Android Studio, JDK

- **Android Gradle Plugin (AGP)** — **9.5.3** (dernière stable) — 2026-11-25 (date du POM sur Google Maven) — https://developer.android.com/build/releases/agp-9-5-0-release-notes
  - Prérequis : Gradle **9.6.0 au minimum** ; JDK 17 au minimum et par défaut ; API 37 au maximum ; Build Tools 36.0.0.
  - La 9.6.0 est en préversion (9.6.0-alpha08 sur Maven, 2026-12-03). Elle exigera Gradle 9.8.2 au minimum, et son KGP par défaut est 2.4.20. — https://developer.android.com/build/releases/agp-preview
- **Gradle** — **9.9.3** (dernière stable) — 2026-11-27 — https://gradle.org/releases/
  - Attention : Kotlin 2.5.0 n'est testé formellement que jusqu'à Gradle **9.8.1**, et AGP 9.5 demande Gradle 9.6 ou plus.
  - Recommandation : **Gradle 9.8.1**, qui satisfait les deux sans avertissement. Gradle 9.9.3 fonctionne, avec des avertissements.
- **Android Studio** — la page des releases affiche « Rabbit 2 | 2026.2.2 Patch 3 ». Le contenu de la page était tronqué : version et date **NON VÉRIFIÉES**. — https://developer.android.com/studio/releases
- **Plugin Android KMP `com.android.kotlin.multiplatform.library`** — versionné avec AGP (9.5.3). Il est **obligatoire avec AGP 9+** pour les modules KMP partagés. — https://kotlinlang.org/docs/multiplatform/multiplatform-project-agp-9-migration.html (page du 2026-05-21)
  - AGP 9 interdit de combiner `com.android.application` ou `com.android.library` avec le plugin KMP. Le point d'entrée Android doit donc vivre dans un module séparé.
  - `debugImplementation` est remplacé par `androidRuntimeClasspath`.
  - Contournement temporaire : `android.enableLegacyVariantApi=true`. Les API legacy sont annoncées comme supprimées dans AGP 10.
- **JDK**
  - Minimum de 17 pour Kotlin 2.5 et AGP 9.5.
  - Le packaging desktop via `jpackage` exige aussi le JDK 17 ou plus.
  - JBR 25 est recommandé pour le cache AOT desktop de CMP 1.13.
  - Avis : JDK 21 pour Gradle et la CI, JBR 25 pour l'exécution et le packaging desktop. Il n'existe pas de « JDK recommandé » unique publié par JetBrains (**NON VÉRIFIÉ**).

### 1.5 Structure de projet recommandée par JetBrains

Source : https://kotlinlang.org/docs/multiplatform/multiplatform-project-recommended-structure.html (page du 2026-10-28)

Chaque point d'entrée a son propre module ; le code partagé est séparé.

| Module | Rôle | Plugins |
|---|---|---|
| `androidApp` | `MainActivity`, application Android | `com.android.application` + Kotlin intégré (AGP 9), compose, compose-compiler |
| `desktopApp` | `main()` JVM, packaging MSI | `kotlin("jvm")`, compose, compose-compiler |
| `webApp` | point d'entrée JS/Wasm | `kotlinMultiplatform`, compose, compose-compiler |
| `sharedLogic` | métier, données, sync (sans Compose) | `kotlinMultiplatform` + `com.android.kotlin.multiplatform.library` |
| `sharedUI` (ou `composeApp`) | UI Compose partagée | KMP + Android-KMP library + compose |
| `shared` | framework iOS (plus tard) | — |

Avis pour ce projet :

```
androidApp/  desktopApp/  webApp/
sharedLogic/ (core-model, data, sync)
sharedUI/    (designsystem, features)
server/      (Ktor)
core/        (DTO et validation partagés entre client et serveur)
```

Ce découpage `server` + `core` est lui aussi proposé par la page JetBrains.

---

## 2. Persistance multiplateforme, Web inclus

- **Room 3** (`androidx.room3`) — **3.0.3** (stable) — 2026-09-09 — https://developer.android.com/jetpack/androidx/releases/room3
  - Préversion : 3.1.0-alpha04 (2026-11-18). La 3.0.0 est sortie le 2026-07-01.
  - **Cibles : Android, JVM, iOS/natives, et JS et WasmJs** (ajoutées dans la 3.0). L'artefact `room3-runtime-wasm-js` existe sur Google Maven.
  - Changements cassants :
    - nouveau package `androidx.room3` ;
    - KSP seulement, génération de code Kotlin seulement ;
    - tout est coroutines ;
    - SupportSQLite supprimé (un wrapper optionnel reste disponible).
  - Web : le driver `WebWorkerSQLiteDriver` (artefact `androidx.sqlite:sqlite-web`) tourne dans un Web Worker et stocke la base dans l'**OPFS**.
    - **Aucun worker par défaut n'est fourni.** Il faut copier le `worker.js` d'exemple d'androidx, basé sur SQLite WASM.
    - Démo : https://github.com/danysantiago/room-web-demo
  - Depuis la 3.0.0-alpha04, les cibles web sont limitées à **une seule connexion**, pour éviter les erreurs « database locked » avec l'OPFS.
- **androidx.sqlite `sqlite-web`** — 2.7.1 (stable ; 2.8.0-alpha04 en préversion) — date **NON VÉRIFIÉE** — Google Maven `androidx/sqlite/sqlite-web`
- **Room 2.x** (`androidx.room`) — 2.8.5 — 2026-09-09 — https://developer.android.com/jetpack/androidx/releases/room
  - Pas de cible web. Branche à réserver à l'existant.
- **SQLDelight** — **2.4.1** — 2026-10-06 — https://github.com/sqldelight/sqldelight/blob/master/CHANGELOG.md
  - `web-worker-driver` gère wasmJs depuis la 2.1.0 (2025-05-16).
  - Sur le web, il faut générer des requêtes **asynchrones** (`generateAsync`), ce qui rend toute l'API suspend.
  - Le changelog ne mentionne pas l'OPFS : le support de l'OPFS dépend du worker choisi (**NON VÉRIFIÉ**).
- **sqlite-wasm** (officiel SQLite) — référence SQLite 3.54 — https://sqlite.org/wasm/doc/trunk/persistence.md
  - VFS `opfs` : uniquement dans un Worker, et exige les en-têtes **COOP/COEP** (pour `SharedArrayBuffer`).
  - VFS `opfs-sahpool` : sans COOP/COEP, le plus rapide, mais **pas de connexions concurrentes**. Le multi-onglet doit être géré par l'application.
  - VFS `kvvfs` : localStorage, environ 5 Mo.
- **KStore** — 1.1.0 — 2026-06-27 (Maven) — https://github.com/xxfast/KStore
  - Fichiers JSON et stockage navigateur. Convient pour les préférences et les petits objets, pas pour des données relationnelles.
- **Kottage** — 1.11.0 — 2026-02-09 (Maven) — https://github.com/irgaly/kottage
  - Clé-valeur multiplateforme. Cibles exactes **NON VÉRIFIÉES**.
- **DataStore** (`androidx.datastore`) — **1.3.0** (stable) — date **NON VÉRIFIÉE** — Google Maven
  - L'artefact `datastore-core-wasm-js` 1.3.0 existe, donc il y a une cible wasm.

**Laquelle couvre Android + JVM + Wasm en stable aujourd'hui ?**
- **Room 3.0.3** : la bibliothèque est stable sur ces trois cibles. Mais le web impose d'**héberger soi-même le worker** et de vivre avec une connexion unique en OPFS. Et l'UI Compose Web reste, elle, en Bêta.
- **SQLDelight 2.4.1** : couvre aussi les trois cibles, au prix de requêtes entièrement asynchrones.
- Avis : **Room 3**. API Jetpack familière, intégration PowerSync (cf. § 3), et c'est le chemin maintenu par Google.

---

## 3. Synchronisation hors ligne

- **PowerSync**
  - SDK Kotlin **1.16.3** — 2026-12-08 — https://github.com/powersync-ja/powersync-kotlin/releases, https://docs.powersync.com/client-sdk-references/kotlin-multiplatform
  - Cibles :
    - Android ;
    - JVM : Windows x64, macOS, Linux ;
    - Apple ;
    - **Web JS/Wasm « experimental, not ready for production »**, multi-onglet cassé.
  - Intégrations : **Room 3 (bêta)** depuis la 1.14.0, et SQLDelight. Connecteur Supabase (`SupabaseAuthenticator`, `SupabaseUploader`).
  - Sources serveur prises en charge (Open Edition) : Postgres, MongoDB, MySQL, SQL Server.
  - **Prix** (https://www.powersync.com/pricing) :
    - Free 0 $ : 2 Go synchronisés, 50 clients simultanés. **Le projet est désactivé après 1 semaine d'inactivité** ; la page dit aussi 2 semaines, elle est incohérente.
    - Pro à partir de 49 $/mois.
    - Team à partir de 599 $/mois.
    - Self-hosted Open Edition gratuit.
  - Avantages : sync bidirectionnelle prête à l'emploi, règles de sync partielles, file de mutations déjà écrite.
  - Limites : web pas prêt pour la production, service supplémentaire à héberger ou à payer, résolution des conflits à écrire côté backend (upload).
- **Supabase-kt** — **3.9.0** — 2026-11-03 (Maven) — https://github.com/supabase-community/supabase-kt
  - Artefacts `-wasm-js` présents. Une 4.0.0-alpha-1 annonce un nouveau namespace et le statut de SDK officiel.
  - **Aucune capacité hors ligne intégrée** : c'est un client en ligne (Postgrest, Auth, Realtime, Storage).
  - Utile comme backend : Postgres, auth, stockage des photos. On l'associe à PowerSync ou à une file d'attente maison.
- **Firebase via GitLive** (`dev.gitlive`) — **3.0.0** — 2026-12-07 (Maven) — https://github.com/GitLiveApp/firebase-kotlin-sdk
  - Cibles : Android, iOS, **JVM** (via le Firebase Java SDK, avec une configuration manuelle), JS et **wasmJs**.
  - Crashlytics n'a pas d'équivalent sur JS/Wasm.
  - La persistance hors ligne de Firestore sur JVM et Web n'est pas documentée (**NON VÉRIFIÉ**).
  - Avantage : rien à héberger.
  - Limites : verrouillage chez Google, coût à la lecture et à l'écriture, hors ligne garanti seulement sur mobile, modèle NoSQL peu adapté à la comptabilité.
- **ElectricSQL**
  - Aujourd'hui, c'est uniquement une **sync en lecture** depuis Postgres. Les écritures restent à la charge de l'application. — https://electric-sql.com/docs/guides/writes
  - Selon des sources secondaires non confirmées à la source primaire, l'équipe a rejoint Databricks et **Electric Cloud a fermé en septembre 2026** ; seul l'auto-hébergement reste possible (**NON VÉRIFIÉ**). — https://rxdb.info/articles/alternatives/electricsql-alternative.html
  - **Pas de SDK Kotlin.** À écarter.
- **CRDT** (Automerge, Yjs…) : pas de bibliothèque KMP mûre identifiée pendant cette recherche (**NON VÉRIFIÉ**).
  - Avis : c'est trop complexe pour des données tabulaires de gestion. Le LWW par champ, avec des événements en ajout seul, suffit.
- **Serveur Ktor maison avec journal d'opérations**
  - Côté serveur : Ktor 3.6.2 (cf. § 4) et Postgres.
  - Côté client : une table `outbox` dans Room.
  - Avantages :
    - stable sur les trois cibles, puisqu'il n'utilise que Room 3 et Ktor ;
    - pas de coût d'éditeur, ce qui compte pour la tarification en Afrique ;
    - contrôle total sur les rôles (gérante, nourrisseur, comptable).
  - Limites : 2 à 4 semaines de développement et de tests (estimation), et la maintenance des cas limites (horloges, renvois, migrations de schéma).

---

## 4. Bibliothèques

La colonne « wasmJs » indique si un artefact `-wasm-js` est publié sur Maven (vérifié pour chaque ligne marquée ✅).

| Élément | Version stable | Date | wasmJs | URL / note |
|---|---|---|---|---|
| Navigation 3 (JetBrains) `org.jetbrains.androidx.navigation3:navigation3-ui` | **1.2.0** | 2026-10-23 (Maven) | Web annoncé depuis CMP 1.10 ; historique navigateur seulement via une PoC (`terrakok/navigation3-browser`) | https://kotlinlang.org/docs/multiplatform/compose-navigation-3.html |
| navigation-compose (JetBrains) | 2.10.0 | 2026-10-23 (Maven) | oui (**NON VÉRIFIÉ** sur artefact) | — |
| Lifecycle / ViewModel (JetBrains) | 2.11.0 | 2026-07-14 (Maven) | ✅ via CMP | androidx 2.12.0-alpha07 en préversion |
| Koin | **4.2.2** (4.3.0-Beta1 en préversion) | 2026-06-15 | ✅ | https://github.com/InsertKoinIO/koin/releases |
| Metro (DI à la compilation) | **1.6.1** | 2026-12-02 | ✅ | https://github.com/ZacSweers/metro/releases |
| kotlin-inject | 0.9.0 | 2026-01-07 (Maven) | **NON VÉRIFIÉ** | — |
| Ktor client | **3.6.2** | 2026-11-25 | oui (**NON VÉRIFIÉ** sur artefact) | https://github.com/ktorio/ktor/releases |
| kotlinx.serialization | **1.13.0** | 2026-11-11 (Maven) | oui | — |
| kotlinx-datetime | **0.8.0** | 2026-05 (Maven, approximatif) | oui | — |
| kotlinx-coroutines | 1.11.0 | 2026-05-08 (Maven) | oui | — |
| kotlinx-io | 0.9.3 | 2026-11-13 (Maven) | oui | — |
| Coil 3 | **3.7.0** | 2026-12-08 | ✅ | https://github.com/coil-kt/coil/releases |
| DataStore | 1.3.0 | **NON VÉRIFIÉ** | ✅ | Google Maven |
| Material 3 (CMP) `org.jetbrains.compose.material3` | **1.13.0** (basé sur Jetpack M3 1.5.0) | 2026-12-01 | ✅ | — |
| Material 3 Expressive | Jetpack M3 **1.5.0** (2026-11-18) : **thème Expressive « graduated »** et la plupart des composants Expressive sont stables. Restent expérimentaux : `LoadingIndicator`, `MaterialShapes`, `AppBarWithSearch`, etc. | — | — | https://developer.android.com/jetpack/androidx/releases/compose-material3 — dans CMP, `MaterialExpressiveTheme` est en `common` mais était `@ExperimentalMaterial3ExpressiveApi` (doc 1.10). Statut exact dans CMP 1.13 **NON VÉRIFIÉ** |
| Material3 Adaptive (CMP) | 1.3.0 stable ; 1.4.0-alpha01 livrée avec CMP 1.13 | 2026-10-23 (Maven) | — | — |
| Vico (graphiques) | **3.4.0** (`com.patrykandpatrick.vico:compose-m3`) | 2026-11-28 | ✅ (`compose-wasm-js`) | https://github.com/patrykandpatrick/vico/releases — minSdk 24 |
| Koalaplot | 0.13.0 | 2026-12-07 (Maven) | ✅ | https://github.com/KoalaPlot/koalaplot-core |
| compose-charts (ehsannarmani) | 1.0.0 | 2026-07-21 (Maven) | ✅ | — |
| PDF : PdfKmp `io.github.conamobiledev:pdfkmp` | 1.2.0 | **NON VÉRIFIÉ** | contradictoire | https://kotlinlang.org/docs/multiplatform/compose-pdf.html |
| PDF : KmPDF `io.github.big-jared:kmpdf` | 1.0.0 | 2025-11 (secondaire) | annoncé | — |
| PDF : multiplatform-pdf-export `de.charlex.compose` | 1.0.0-rc01 | — | non | — |
| FileKit | **0.17.1** | 2026-11-17 (Maven) | ✅ (sur le web, pas de dialogue d'enregistrement : `FileKit.download`) | https://github.com/vinceglb/FileKit |
| Permissions : Calf | 0.14.0 | 2026-09-13 (Maven) | ✅ | https://github.com/MohamedRejeb/Calf |
| Permissions : moko-permissions | 0.20.1 | 2025-08-28 (Maven) | ❌ | — |
| Notifications locales : Alarmee | **2.8.0** | 2026-12-03 (Maven) | ✅ | https://github.com/Tweener/alarmee |
| Notifications push : KMPNotifier | 2.0.0 | 2026-06-13 (Maven) | ✅ | https://github.com/mirzemehdi/KMPNotifier |
| Kermit (journalisation) | **2.2.1** | 2026-12-09 (Maven) | ✅ | https://github.com/touchlab/Kermit |
| Sentry KMP | **0.30.0** | 2026-11-17 (Maven) | ❌ (pas d'artefact wasm-js) | https://github.com/getsentry/sentry-kotlin-multiplatform |
| Crashlytics : GitLive | 3.0.0 | 2026-12-07 (Maven) | API non prise en charge sur JS/Wasm | — |
| Crashlytics : CrashKiOS | 1.0.0-beta1 | 2026-12-01 (Maven) | — | — |
| kotlin-test | = Kotlin 2.5.0 | 2026-12-02 | ✅ | — |
| Turbine | 1.2.1 | 2025-06-11 (Maven) | oui | — |
| Kotest | **6.2.7** | 2026-11-11 (Maven) | **NON VÉRIFIÉ** | — |
| Roborazzi (captures d'écran) | **1.81.0** | 2026-12-02 (Maven) | — (Android, JVM desktop) | https://github.com/takahirom/roborazzi |
| Paparazzi | 1.3.5 stable / 2.0.0-alpha05 | 2026-09-28 (alpha) | Android seulement | — |
| Compose Hot Reload | **1.3.0** (desktop JVM ; 1.4.0-alpha01 ajoute Android en expérimental) | 2026-11-20 | — | https://github.com/JetBrains/compose-hot-reload/releases |
| Ressources | `compose.components.resources`, versionné avec CMP 1.13.0 (strings, pluriels, qualificatifs de langue) | 2026-12-01 | ✅ | — |
| Lyricist (i18n typée) | 1.9.0 | 2026-07-21 (Maven) | **NON VÉRIFIÉ** | — |
| KSP | **2.3.15** | 2026-12-03 | — | https://github.com/google/ksp/releases — compatibilité explicite avec Kotlin 2.5.0 **NON VÉRIFIÉE** |
| Compottie (Lottie) | 2.4.0 | 2026-12-02 (Maven) | ✅ | animations « premium » |
| Export Excel : Kexcel / CellarKt | expérimental | — | non confirmé | https://klibs.io/project/ShreyashKore/kexcel |
| Impression thermique Bluetooth : DantSu ESCPOS-ThermalPrinter-Android | 3.3.0 (Java, JitPack, dernier push 2024-05) | — | Android seulement | https://github.com/DantSu/ESCPOS-ThermalPrinter-Android |
| Impression thermique : escpos4k | KMP, statut **NON VÉRIFIÉ** | — | — | https://github.com/okarmazin/escpos4k |

**Partage WhatsApp.** Il n'existe pas de bibliothèque KMP dédiée. On passe par un `expect/actual` :
- Android : `Intent.ACTION_SEND` avec `FileProvider` et le package `com.whatsapp`, ou un lien `wa.me` ;
- Desktop et Web : lien `https://wa.me/?text=` ;
- Web : la Web Share API, si elle est disponible.

C'est un avis d'implémentation, pas une version.

**PDF, avis.** Aucune bibliothèque KMP mûre ne couvre Android, JVM et Wasm de façon vérifiée. Recommandation : un `expect/actual` par plateforme.
- Android : `android.graphics.pdf.PdfDocument`.
- JVM : Apache PDFBox (version **NON VÉRIFIÉE**).
- Web : impression navigateur, ou **génération côté serveur Ktor**, qui est aussi utile pour envoyer les factures.

**Export Excel/CSV, avis.** Faire du CSV en code commun, en UTF-8 avec BOM pour Excel. Ajouter le XLSX dans un second temps : Apache POI côté JVM/Android, ou génération côté serveur.

---

## 5. Qualité et CI

- **detekt** — 1.23.8 (stable) — 2025-02-21 (Maven) ; **2.0.0-alpha.7** (préversion) — 2026-11-29 — https://github.com/detekt/detekt/releases
  - La 1.23.x est compilée contre un Kotlin ancien. Sa compatibilité avec Kotlin 2.5 est **NON VÉRIFIÉE** et probablement problématique.
  - La 2.0 n'est pas stable. Avis : l'essayer en non bloquant en CI.
- **ktlint** — 1.8.0 — 2025-12-15 (Maven) — https://github.com/pinterest/ktlint
  - Compatibilité avec la syntaxe Kotlin 2.5 (companion extensions) **NON VÉRIFIÉE**.
- **Spotless** (plugin Gradle) — **8.12.0** — 2026-11-21 (Maven) — https://github.com/diffplug/spotless
  - Il pilote ktlint et ktfmt. Avis : passer par Spotless avec ktlint 1.8.0.
- **Kover** — **0.9.11** — 2026-09-29 — https://github.com/Kotlin/kotlinx-kover/releases
  - Compatibilité Kotlin 2.5 et AGP 9.5 **NON VÉRIFIÉE** (Kover 0.9.11 est antérieur à ces deux versions).
- **GitHub Actions**
  - `actions/checkout` **v7.0.1** (2026-07-20) — https://github.com/actions/checkout/releases
  - `actions/setup-java` **v6.3.0** (2026-11-14) — https://github.com/actions/setup-java/releases
  - `gradle/actions/setup-gradle` **v6.4.1** (2026-10-28) — https://github.com/gradle/actions/releases
- **Pipeline proposé** (avis) :
  1. `ubuntu-latest` : `spotlessCheck`, `detekt`, `testDebugUnitTest`, `jvmTest`, `wasmJsBrowserTest`. Les tests navigateur passent par le nouveau DSL Playwright de Kotlin 2.5.
  2. `koverXmlReport`.
  3. `assembleRelease` pour Android.
  4. `wasmJsBrowserDistribution`, publiée sur GitHub Pages ou Cloudflare.
  5. Job `windows-latest` dédié pour `packageMsi` : **la compilation croisée est impossible**.
  6. Vérification Roborazzi sur JVM.

---

## 6. IA embarquée et vision

| Élément | Version | Date | URL |
|---|---|---|---|
| ML Kit Object Detection | 17.0.2 | 2024-08 (Maven) | https://developers.google.com/ml-kit/vision/object-detection |
| ML Kit GenAI Prompt API (`com.google.mlkit:genai-prompt`) | **1.0.0** | 2026-12-07 (Maven) | https://developers.google.com/ml-kit/genai |
| LiteRT (ex-TensorFlow Lite) `com.google.ai.edge.litert:litert` | **2.4.1** | 2026-11-26 (Maven) | https://ai.google.dev/edge/litert |
| MediaPipe Tasks Vision | **1.3.0** | 2026-12-03 (Maven) | https://ai.google.dev/edge/mediapipe |
| MediaPipe Tasks GenAI | 0.10.35 | 2026-04-27 (Maven) | — |
| Firebase AI Logic (`firebase-ai`) | 18.3.0 | **NON VÉRIFIÉ** | — |

**ML Kit GenAI** :
- Gemini Nano, via AICore, sur les appareils Gemini Nano 2/3/4 : Pixel, Galaxy, Xiaomi, OPPO récents.
- API proposées : accès direct au modèle avec prompts multimodaux, description d'image, résumé, embeddings.
- La disponibilité dépend de la RAM, de la version de l'OS et d'AICore.
- Langue française **NON VÉRIFIÉE**.
- **Peu disponible sur les téléphones d'entrée de gamme majoritaires en Afrique** : c'est une fonction bonus, pas un pilier.

**Comptage et estimation du poids par photo, faisabilité (analyse, pas une version)** :
- **Compter** des alevins ou des poissons sur une photo prise d'en haut, dans un bac clair, est faisable avec un détecteur personnalisé.
  - Pipeline : YOLO ou EfficientDet entraîné, converti en LiteRT, ou MediaPipe Object Detector avec un modèle personnalisé.
  - Il faut un **jeu de données annoté local** : quelques centaines à milliers d'images. Estimation : 3 à 6 semaines.
  - La précision chute avec l'eau trouble et le chevauchement des poissons.
- **Poids** : estimer la longueur à partir de la boîte englobante, avec un objet de référence ou une règle sur la photo. On applique ensuite la relation longueur-poids W = a·L^b, avec des coefficients par espèce (tilapia, clarias), à calibrer.
  - Précision attendue de ±10 à 20 % par individu, meilleure en moyenne de lot (estimation).
  - Maturité : niveau recherche et prototype. À présenter comme « estimation indicative ».
- ML Kit Object Detection générique ne sait pas reconnaître les poissons sans modèle personnalisé.

**Conseiller par LLM distant.** Toujours appeler via **le serveur Ktor**, jamais avec une clé embarquée dans l'app. On y ajoute un cache et des quotas par abonnement.
- Gemini API (page lue le 2026-12-09) — https://aistudio.google.com/docs/pricing
  - Gemini 3.1 Flash-Lite : 0,25 $ en entrée et 1,50 $ en sortie par million de tokens.
  - Gemini 3.8 Flash : 0,75 $ et 3,75 $ jusqu'au 2026-12-31, **doublés à partir du 2027-01-01**.
  - Gemini 2.5 Flash-Lite : 0,10 $ et 0,40 $.
  - Niveau gratuit disponible sur les modèles Flash.
- Claude API (table de prix de la documentation Anthropic, mise en cache le 2026-11-03) — https://platform.claude.com/docs/en/about-claude/pricing
  - Claude Haiku 5.5 : 0,10 $ en entrée et 0,50 $ en sortie par million de tokens.
  - Claude Sonnet 5.5 : 2 $ et 10 $.
  - Claude Opus 5.5 : 4 $ et 20 $.
- Coût estimé : environ 1 000 tokens par question. Avec un modèle économique, cela fait de l'ordre de **0,001 $ par question**, négligeable face à un abonnement mobile money. Il faut néanmoins un quota.

---

## 7. Pièges connus

1. **Écarts de versions Gradle.** Kotlin 2.5.0 est testé jusqu'à Gradle 9.8.1, AGP 9.5.3 exige Gradle 9.6 ou plus, et la dernière version de Gradle est la 9.9.3. → Fixer **Gradle 9.8.1**.
2. **AGP 9 casse l'ancien template KMP.** Plus de `androidTarget` ni de `kotlin-android` ; il faut le plugin `com.android.kotlin.multiplatform.library` et un module `androidApp` séparé. Beaucoup de tutoriels et de templates de 2025 sont périmés.
3. **Compose Web en Bêta alors que Kotlin/Wasm est Stable.** Il faut s'attendre à des changements d'API et à des bugs de rendu. Les notes de la 1.13.0-alpha01 signalaient une erreur « memory access out of bounds », contournée par `ComposeUiFlags.useSnapshotCache = false` ; je n'ai pas pu confirmer sa correction en 1.13.0.
4. **Taille du bundle Wasm.** `skiko.wasm` pèse à lui seul 7,4 Mo, avant le code de l'application et les polices. C'est lourd en 3G : il faut une page de chargement, un cache Service Worker et la compression Brotli.
   - Les polices de repli sont téléchargées depuis Google Fonts par défaut. Pour un mode hors ligne, configurer `fontFallbackUrl`.
5. **SEO nul.** L'UI est rendue dans un canvas. Il faut une page vitrine HTML séparée.
6. **Navigateurs.** Safari 18.2 ou plus est requis (iOS 18.2) : les vieux iPhone et Android WebView sont exclus. Il n'y a pas de repli.
7. **OPFS et IndexedDB.**
   - Le stockage peut être évincé par le navigateur : appeler `navigator.storage.persist()`. Ceci vient de mes connaissances générales, **NON VÉRIFIÉ** dans cette recherche.
   - L'OPFS n'est accessible qu'en Worker pour SQLite.
   - Le VFS `opfs` exige COOP/COEP, qui peuvent casser des scripts tiers ; `opfs-sahpool` ne gère pas la concurrence.
   - **Le multi-onglet est à proscrire** : Room web est limité à une connexion, et le multi-onglet de PowerSync web est cassé.
8. **Room 3 sur le web.** Il faut fournir et maintenir son propre `worker.js` (dépendance npm locale). Room 3 est un nouveau package avec des changements cassants par rapport à 2.x : partir directement sur `androidx.room3`.
9. **KSP et Kotlin 2.5.** Vérifier la compatibilité de KSP 2.3.15 avec Room 3 et Metro dès le premier build : c'est le point le plus fréquent de casse à chaque version de Kotlin.
10. **Lint et formatage.** detekt 1.23 n'est pas aligné sur Kotlin 2.5 et detekt 2.0 est en alpha. Il faut s'attendre à des faux positifs ou à des plantages du parseur.
11. **Desktop Windows.**
    - Le MSI et l'EXE ne se construisent que **sous Windows**, avec `jpackage` et le JDK 17 ou plus. Version de MAJOR.MINOR.BUILD, MAJOR ≤ 255. Prévoir un `upgradeUuid` fixe.
    - Le besoin de WiX et sa version sont **NON VÉRIFIÉS** dans la doc actuelle.
    - Pas d'auto-update intégré, pas de doc sur la signature Windows : prévoir SmartScreen et un certificat de signature de code.
    - **Conveyor** (Hydraulic) ajoute la mise à jour automatique : gratuit pour l'open source, **45 $/mois** en Standard pour 3 applications. Version actuelle **NON VÉRIFIÉE**. — https://hydraulic.dev/pricing.html
    - CMP 1.13 retire par défaut les polices du JRE embarqué (`stripJreFonts`) : vérifier le rendu des caractères spéciaux (FCFA, ₦, accents).
12. **Sentry KMP n'a pas de cible wasm.** Côté web, il faut le SDK Sentry JavaScript séparé, ou se contenter de Kermit avec une remontée serveur.
13. **Paparazzi 2.0 est en alpha.** Préférer Roborazzi, qui couvre aussi le desktop.
14. **moko-permissions n'a pas de cible wasm.** Utiliser Calf.
15. **Material Expressive.** Le thème est stable dans Jetpack M3 1.5.0, mais la nomenclature exacte dans CMP doit être vérifiée au premier build (ancienne annotation `@ExperimentalMaterial3ExpressiveApi`). Certains composants restent expérimentaux.

---

## Stack recommandée

| Bibliothèque | Version | Raison |
|---|---|---|
| Kotlin | 2.5.0 | Dernière stable ; Kotlin/Wasm stable |
| Compose Multiplatform | 1.13.0 | Dernière stable ; Material3 1.5.0 et Nav3 1.2.0 inclus |
| Gradle | 9.8.1 | Plus haute version formellement compatible avec Kotlin 2.5.0, et ≥ 9.6 pour AGP 9.5 |
| AGP + `com.android.kotlin.multiplatform.library` | 9.5.3 | Dernière stable ; obligatoire pour la nouvelle structure |
| JDK | 17 minimum (21 pour Gradle, JBR 25 pour le desktop) | Minimum Kotlin/AGP ; AOT desktop |
| KSP | 2.3.15 | Room 3, Metro |
| Room 3 + `androidx.sqlite:sqlite-web` | 3.0.3 / 2.7.1 | Seul ORM SQLite stable couvrant Android, JVM et Wasm, avec une API Jetpack |
| DataStore | 1.3.0 | Préférences, wasm compris |
| Navigation 3 (JetBrains) | 1.2.0 | Navigation recommandée, pile d'écrans typée, web pris en charge |
| Lifecycle / ViewModel (JetBrains) | 2.11.0 | Aligné sur CMP 1.13 |
| Koin | 4.2.2 | DI simple, wasm compris, courbe d'apprentissage faible (Metro 1.6.1 si l'on veut une vérification à la compilation) |
| Ktor client (et serveur) | 3.6.2 | Réseau KMP et backend de sync en Kotlin |
| kotlinx.serialization | 1.13.0 | DTO partagés avec le serveur |
| kotlinx-datetime | 0.8.0 | Dates et rappels |
| Coil 3 | 3.7.0 | Photos, wasm compris |
| FileKit | 0.17.1 | Sélection et sauvegarde de fichiers, photos |
| Calf (permissions) | 0.14.0 | Gère wasm, contrairement à moko |
| Alarmee | 2.8.0 | Rappels de repas et d'achats en notifications locales, Android, desktop et web |
| Vico | 3.4.0 | Graphiques Compose M3, wasm compris |
| Compose Resources | intégré à CMP 1.13.0 | i18n FR/EN, pluriels |
| Kermit | 2.2.1 | Logs multiplateformes |
| Sentry KMP | 0.30.0 | Plantages Android et desktop (SDK JS séparé pour le web) |
| kotlin-test + Turbine + Roborazzi | 2.5.0 / 1.2.1 / 1.81.0 | Tests unitaires, Flow, captures d'écran |
| Compose Hot Reload | 1.3.0 | Itération UI rapide sur le desktop Windows |
| Spotless (ktlint 1.8.0) + detekt 2.0.0-alpha.7 (non bloquant) + Kover 0.9.11 | — | Qualité ; compatibilité avec Kotlin 2.5 à valider au démarrage |
| PDF | `expect/actual` : `PdfDocument` (Android) / PDFBox (JVM) / génération serveur (Web) | Aucune bibliothèque KMP mûre vérifiée sur Wasm |
| Impression thermique | DantSu ESCPOS 3.3.0 dans `androidApp` | Android seulement, éprouvé ; maintenance faible |
| Vision | LiteRT 2.4.1 ou MediaPipe Vision 1.3.0 (Android) | Comptage de poissons avec un modèle personnalisé (phase 2) |
| Conseiller LLM | via le serveur Ktor : modèle de classe Flash-Lite ou Haiku | Coût d'environ 0,001 $ par question ; clé jamais embarquée |

### Architecture de synchronisation recommandée

**Recommandation : Room 3 en local et une sync maison « outbox et journal d'opérations » vers un serveur Ktor avec Postgres.**

```
[UI Compose] → [ViewModel] → [Repository] → Room 3 (source de vérité locale)
                                    │  écriture locale + insertion dans `outbox` (même transaction)
                                    ▼
                         SyncEngine (sharedLogic, interface)
       push : POST /sync/push  [ops {opId UUIDv7, entity, entityId, champs, hlc, deviceId, userId}]
       pull : GET  /sync/pull?since=<cursor serveur>  → changements + nouveau curseur
                                    ▼
          Ktor 3.6.2 + Postgres : table `ops` en ajout seul (idempotente sur opId),
          tables projetées, contrôle des rôles (gérante / nourrisseur / comptable),
          LWW par champ (horloge logique hybride), événements métier en ajout seul
          (repas, ventes, mortalités, achats) donc sans conflit réel
```

**Règles :**
- identifiants **UUIDv7** générés côté client ;
- `deletedAt` (pierre tombale) au lieu d'une suppression ;
- curseur monotone côté serveur ;
- reprise idempotente ;
- déclenchement de la sync au retour du réseau, à intervalle (WorkManager sur Android) et manuellement ;
- photos téléversées à part (stockage objet, URL signée) avec une file dédiée ;
- montants stockés en **entiers dans l'unité mineure de la devise**, avec un code devise ISO 4217.

**Pourquoi :**
- stable sur les trois cibles ;
- pas de coût d'abonnement tiers ;
- le domaine est surtout fait d'événements en ajout seul, donc les conflits sont rares ;
- le serveur Ktor sert aussi au PDF, au LLM et plus tard aux webhooks de paiement mobile money.

**Alternatives :**
1. **PowerSync 1.16.3 + Postgres/Supabase, avec l'intégration Room 3 (bêta).** Le plus rapide à mettre en œuvre sur Android et desktop. Mais :
   - le web est expérimental, le multi-onglet cassé ;
   - Pro coûte 49 $/mois, ou bien il faut auto-héberger l'Open Edition ;
   - le niveau gratuit se met en veille après inactivité.

   À retenir si l'équipe préfère acheter la sync. Garder l'interface `SyncEngine` permet de basculer.
2. **Supabase-kt 3.9.0 seul**, avec une file locale maison : même travail que la recommandation, plus le verrouillage Supabase. Utile si l'on veut l'auth et le stockage gérés sans écrire de backend.
3. **Firebase via GitLive 3.0.0.** Rien à héberger. Mais le hors ligne sur JVM et Web n'est pas garanti, le coût dépend du volume, et le modèle NoSQL est peu adapté à la comptabilité. Déconseillé.
4. **ElectricSQL ou CRDT** : écartés. Electric ne fait que la lecture et n'a pas de SDK Kotlin ; les CRDT sont trop complexes pour ce besoin.
