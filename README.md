# RadioApp

Application Kotlin Multiplatform (Android + iOS) avec UI partagée en Compose Multiplatform,
organisée en **Clean Architecture modulaire**.

Le projet part du squelette généré par le *Kotlin Multiplatform Wizard* (`androidApp` + `iosApp`
comme points d'entrée natifs, AGP 9 avec le plugin `com.android.kotlin.multiplatform.library`),
auquel s'ajoutent un `build-logic` de convention plugins (approche *Now in Android*) et le
découpage en modules ci-dessous.

## Notes personnelles

L’app est déclinée en deux versions mobiles : une version Android et une version iOS.

Pour la consommation de l’api je suis parti sur la récupération des différentes radios RadioFrance (Brand) et j’ai rajouté les radios locales pour avoir une liste assez conséquente d’items dans ma liste. Je n’ai pas trouvé de visuels fournis par l’api j’ai donc rajouté quelques ressources moi-même.

L’application gère l’affichage sur différentes tailles d'écrans (tablette + lanscape)
Je me suis dit que ça serait intéressant de rajouter une composante Android Auto : (l’app ne fait que se connecter et délivrer des infos à Android Auto donc pas de nouvel écran créé)

J’ai profité de cet atelier pour utiliser une nouvelle bibliothèque de screenshot que je ne connaissais pas : Roborazzi

J’ai utilisé Claude Code pour accélérer l’écriture de code.

Il m’est arrivé de changer d’approche en cours de développement. J’ai pris le parti de garder tous les commits dans l'historique git.

Bonne lecture !

## Screenshots

Images de référence des screenshot tests (Roborazzi), générées depuis les `@Preview`. ([toutes les images](SCREENSHOTS.md)) :

- **`core:design_system`**
  - atoms
    - [Cover](SCREENSHOTS.md#cover)
    - [DSButtonDisabled](SCREENSHOTS.md#dsbuttondisabled)
    - [DSButton](SCREENSHOTS.md#dsbutton)
    - [DSCard](SCREENSHOTS.md#dscard)
    - [DSCardSelected](SCREENSHOTS.md#dscardselected)
    - [DSCardWithTrailing](SCREENSHOTS.md#dscardwithtrailing)
    - [DSCardWithoutDescription](SCREENSHOTS.md#dscardwithoutdescription)
    - [DSProgressBarEmpty](SCREENSHOTS.md#dsprogressbarempty)
    - [DSProgressBar](SCREENSHOTS.md#dsprogressbar)
    - [PlayingIndicatorPaused](SCREENSHOTS.md#playingindicatorpaused)
    - [PlayingIndicatorPlaying](SCREENSHOTS.md#playingindicatorplaying)
  - molecules
    - [PlayerBarCarConnected](SCREENSHOTS.md#playerbarcarconnected)
    - [PlayerBarExpandedLongDescription](SCREENSHOTS.md#playerbarexpandedlongdescription)
    - [PlayerBarExpanded](SCREENSHOTS.md#playerbarexpanded)
    - [PlayerBarExpandedWithProgram](SCREENSHOTS.md#playerbarexpandedwithprogram)
    - [PlayerBarLoading](SCREENSHOTS.md#playerbarloading)
    - [PlayerBarPaused](SCREENSHOTS.md#playerbarpaused)
    - [PlayerBarPlaying](SCREENSHOTS.md#playerbarplaying)
    - [PlayerBarTablet](SCREENSHOTS.md#playerbartablet)
    - [PlayerBarWithProgram](SCREENSHOTS.md#playerbarwithprogram)
    - [PlayerBarWithoutDescription](SCREENSHOTS.md#playerbarwithoutdescription)
- **`feature:radiolive:presentation`**
  - components
    - [RadioListError](SCREENSHOTS.md#radiolisterror)
    - [RadioItemPaused](SCREENSHOTS.md#radioitempaused)
    - [RadioItemPlaying](SCREENSHOTS.md#radioitemplaying)
    - [RadioItem](SCREENSHOTS.md#radioitem)
    - [RadioItemWithoutBaseline](SCREENSHOTS.md#radioitemwithoutbaseline)
  - screens
    - [RadioListScreenError](SCREENSHOTS.md#radiolistscreenerror)
    - [RadioListScreenGrid](SCREENSHOTS.md#radiolistscreengrid)
    - [RadioListScreenLoading](SCREENSHOTS.md#radiolistscreenloading)
    - [RadioListScreenPlaying](SCREENSHOTS.md#radiolistscreenplaying)
    - [RadioListScreen](SCREENSHOTS.md#radiolistscreen)

## Structure

```
RadioApp/
├── androidApp/                 Point d'entrée Android (Activity, manifest).
├── iosApp/                     Point d'entrée iOS : projet Xcode (SwiftUI qui héberge la vue Compose) et module
│                               Gradle `:iosApp` (coquille Kotlin : démarre Koin, produit le framework « Shared »).
│
├── app/                        « Application » : Commun aux deux apps Android et iOS.
│   ├── presentation/           App(), thème, (futur) navigation.
│   ├── domain/                 Règles métier transverses à l'app.
│   └── data/                   Données transverses à l'app.
│
├── feature/
│   └── radiolive/              Une feature = un trio presentation / domain / data
│       ├── presentation/       Écrans Compose, ViewModel (MVI), UiState; `auto/` : contenu vu depuis une voiture
│       ├── domain/             Modèles, interfaces de repository, use cases
│       └── data/               Implémentation des repositories, sources de données
│
├── core/
│   ├── design_system/          Thème, composants (`atom`) et dimensions (`token`) UI réutilisables
│   ├── player/                 Moteur de lecture audio partagé (Media3 / AVPlayer, expect/actual)
│   ├── screenshot_testing/     Testeur Roborazzi partagé (nom des images de screenshot tests)
│   └── ui/utils/               Outils UI sans design : annotations de preview (`preview`), taille de fenêtre (`adaptive`)
│
└── build-logic/                Convention plugins Gradle (config KMP partagée)
```

Chemins Gradle : `:app:{presentation,domain,data}`, `:feature:radiolive:{presentation,domain,data}`,
`:core:{design_system,player,screenshot_testing,ui:utils}`, `:androidApp`, `:iosApp`.

## Choix d'architecture

### Clean Architecture par feature

Chaque feature est découpée en trois couches, chacune dans son module Gradle :

| Couche         | Rôle                                                        | Dépend de                  |
|----------------|-------------------------------------------------------------|----------------------------|
| `presentation` | UI Compose, ViewModel, état d'écran                         | `domain`, `core:design_system` (+ `core:*`) |
| `domain`       | Modèles, use cases, **interfaces** de repository            | rien (Kotlin pur)          |
| `data`         | **Implémentations** des repositories, réseau, base locale   | `domain`, `core:*`    |

Des modules Gradle séparés (plutôt que de simples packages) permettent au compilateur de faire
respecter les règles de dépendance : `presentation` ne peut pas importer `data`, et `domain` ne
peut rien importer du tout. Un module = une raison de changer.

```
presentation ──▶ domain ◀── data
      │                      │
      ▼                      ▼
core:design_system      core:player
```

Règles à respecter :

- `domain` ne dépend d'aucun autre module du projet, ni d'Android, ni de Compose.
- `presentation` et `data` dépendent de `domain`, **jamais l'un de l'autre**.
- Une feature ne dépend jamais d'une autre feature. Ce qui est partagé monte dans `app:*` ou `core:*`.
- `core:*` ne dépend jamais d'une feature ni de `app:*`.
- Le contrat (ex : `RadioRepository`) vit dans `domain`, l'implémentation (ex : `RadioRepositoryDefault`)
  dans `data`. **Convention de nommage** : l'implémentation par défaut d'un repository
  porte le nom du contrat suivi de `Default` (`RadioRepository` → `RadioRepositoryDefault`, `RadioProgramRepositoryDefault`, `RadioPlayerRepositoryDefault`,
  `PlayerRepositoryDefault`).
- **Toute interface du `domain` est un repository** (nom en `…Repository`, package `repository`), y compris le lecteur de radio
  (`RadioPlayerRepository`, implémenté par `RadioPlayerRepositoryDefault`), sans exception. **Un use case ne prend dans son constructeur que
  des repositories.**
- **Un ViewModel ne dépend que de Use cases**, jamais d'un repository ni de l'infrastructure : seuls les modules `data` voient le moteur
  de lecture (`AudioPlayer`, `core:player`). La barre de lecture passe donc, comme la liste des radios, par un repository du domaine
  (`PlayerRepository`, voir plus bas). Seule exception côté présentation : le contenu vu depuis une voiture (`feature:radiolive:presentation`,
  package `auto`) implémente le contrat voiture de `core:player` (`MediaLibraryProvider`, `PlayableMedia`), sans jamais toucher `AudioPlayer`.

### Le module `app` : les couches transverses

Chaque couche de `app` regroupe les modules Koin de la même couche des features : par exemple `app:domain` déclare
`RadioLiveDomainModule`, `app:data` déclare `RadioLiveDataModule`, `app:presentation` déclare
`RadioLivePresentationModule`etc... Un module `App*` n'inclut **que des modules de sa couche** (par ex :`AppDataModule` inclut `RadioLiveDataModule` mais pas `CorePlayerModule`).
Chaque plateforme assemble ensuite les trois modules `App*` et les modules `core`

### Modules `domain` : Kotlin pur

Les modules `domain` ne sont pas des modules « Android + iOS » : pas de plugin
Android, pas de Compose, tout le code est en `commonMain`. Ils déclarent toutefois les cibles
`jvm()`, `iosArm64()` et `iosSimulatorArm64()`.


### Modules KMP (`presentation`, `data`, `core:design_system`)

Tous ciblent Android (`com.android.kotlin.multiplatform.library`) et iOS
(`iosArm64`, `iosSimulatorArm64`). Les modules `presentation` et `design_system` utilisent en plus
Compose Multiplatform, ce qui permet de partager l'UI entre les deux plateformes.

### Convention plugins (`build-logic`)

Pour éviter de dupliquer la configuration KMP dans 9 modules, `build-logic` fournit ces plugins :

| Plugin                  | Utilisé par                                           | Contenu                                              |
|-------------------------|-------------------------------------------------------|------------------------------------------------------|
| `radioapp.koin`             | `domain`, `data`, `presentation`                  | Koin Compiler Plugin, `koin-core`, `koin-annotations` |
| `radioapp.kmp.domain`       | tous les `domain`                                 | KMP pur (`jvm` + iOS), coroutines, kotlin-test + Koin |
| `radioapp.kmp.library`      | base de `data` et `compose`                       | KMP Android + iOS, namespace Android automatique      |
| `radioapp.kmp.data`         | les `data`                                        | `library` + Koin + Ktor (OkHttp / Darwin) + JSON      |
| `radioapp.kmp.compose`      | `core:design_system`, base de `presentation`      | `library` + Compose Multiplatform + lifecycle         |
| `radioapp.screenshots`      | `presentation`, `core:design_system`              | Screenshot tests Roborazzi générés depuis les `@Preview` |
| `radioapp.kmp.presentation` | les `presentation`                                | `compose` + `screenshots` + Koin Compose + Navigation 3 |

Un nouveau module n'a donc besoin que de `plugins { id("radioapp.kmp.…") }` et de ses dépendances.
Le namespace Android est dérivé du chemin Gradle (`:feature:radiolive:data` →
`com.example.radioapp.feature.radiolive.data`). Les versions sont centralisées dans
`gradle/libs.versions.toml`.

### Injection de dépendances : Koin Compiler Plugin

Chaque module Gradle (`domain`, `data`, `presentation`, côté `app` et côté features) déclare ses
définitions dans **un fichier `…di/<Nom>Module.kt`** (par ex : `RadioLiveDomainModule`, `RadioLiveDataModule`,
`RadioLivePresentationModule`, `AppDomainModule`…), annoté `@Module @ComponentScan`. Les classes sont
annotées (`@Factory`, `@Singleton`, `@KoinViewModel`). Chaque module `App*` inclut (`includes`) ceux des
features de sa couche. Koin est démarré en amont de l'UI, pas dans `App()`, par un `@KoinApplication` propre à
chaque plateforme qui liste les trois modules `App*` : la classe `RadioApplication` (`androidApp`, `onCreate()`)
sur Android, et `IosKoinApplication` + `initKoin()` (module `:iosApp`, `iosMain`) sur iOS, appelée depuis
`iOSApp.init` (`InitKoinKt.doInitKoin()`). 

### Données : Ktor

Les modules `data` embarquent Ktor client (`core`, `content-negotiation`, `kotlinx-json`) avec le moteur
OkHttp sur Android et Darwin sur iOS.


**Token de l'API.** Il n'est jamais dans le code ni dans Git. Ajouter dans `local.properties` (non versionné) :

```properties
radiofrance.apiToken=<votre token>
```

ou définir la variable d'environnement `RADIOFRANCE_API_TOKEN` (CI). Le plugin BuildKonfig en fait une constante
Kotlin commune (`BuildKonfig.RADIO_FRANCE_TOKEN`) lue par Android et iOS ; sans token, le build passe avec un
avertissement et l'API refuse les appels. Une clé embarquée dans une application reste extractible du binaire.

### Tests : screenshots (Roborazzi) et architecture (ArchUnit)

Les modules `presentation` et `core:design_system` (convention `radioapp.screenshots`) ont Roborazzi + Robolectric
dans `androidHostTest` : les screenshot tests sont **générés automatiquement** à partir des `@Preview` du module (un `@Preview` = un test ; on le place dans le
même fichier que l'écran, voir `RadioListScreen.kt`) et tournent sur la JVM, sans appareil
(`recordRoborazziAndroidHostTest`, `verifyRoborazziAndroidHostTest`). Un `@Preview` doit être public pour être
testé. Chaque preview utilise `@LightDarkPreview` (`core:ui:utils`, package `preview`) à la place de
`@Preview` : elle produit une variante claire et une sombre.

### Présentation : MVI (état unique + intents)

Chaque écran suit le pattern **MVI**, avec un flux unidirectionnel : le composable envoie un *intent* au `ViewModel`
(`androidx.lifecycle`, disponible en KMP), qui met à jour un `UiState` immuable exposé en `StateFlow` ; l'UI collecte cet
état avec `collectAsStateWithLifecycle` et se redessine.

**Règle pour tout ViewModel** : il n'expose que deux membres publics, `uiState` et **une seule méthode,
`onHandleIntent(intent)`**. Les intents d'un ViewModel sont une `sealed interface` qui lui est propre (`…Intent`, dans le
package du ViewModel) : des `data object` pour les intents sans donnée, des classes pour ceux qui en portent. Nommés comme des
commandes (`LoadRadios`, `TogglePlayPause`), ils sont traités par un `when` **exhaustif** (sans `else` : ajouter un intent
sans le traiter ne compile plus) qui appelle des fonctions **privées**. Un composable qui agit sur un ViewModel passe donc
forcément par `onHandleIntent`. Une `enum class` ne pourrait pas porter de données (la radio touchée, par exemple) : d'où la
`sealed interface`.

**Organisation d'un module `presentation`** (exemple : `feature:radiolive:presentation`, package `…radiolive.presentation`) :
- à la racine du package : le ViewModel (`RadioListViewModel`), son état (`RadioListUiState`, un fichier à part) et ses intents (`RadioListIntent`) ;
- `screen/` : les **écrans** (`RadioListScreen` : l'écran relié au ViewModel, `RadioListContent` : son contenu sans état, et les `@Preview` de l'écran) ;
- `component/` : les **composables des écrans** (`RadioItem`, `RadioListError`), un par fichier, `internal` et sans état ;
- `navigation/` (routes et entry provider), `di/` (module Koin).
`RadioLiveCover.kt` (visuel et pochette de la feature) reste à la racine. `app:presentation` suit la même idée pour `PlayerBarUiState` et ses composables.

### Navigation : Navigation 3

La navigation utilise Navigation 3 (`org.jetbrains.androidx.navigation3`, multiplateforme). `App()`
(`app:presentation`) contient le `NavDisplay` et la pile (`rememberNavBackStack`). Chaque feature expose :

- ses **routes**, des objets `@Serializable` qui étendent `NavKey` (ex. `RadioListRoute`), et un `SerializersModule`
  qui les déclare (`RadioLiveRoutesSerializersModule`). La sérialisation polymorphe est obligatoire sur iOS, où la
  sérialisation par réflexion n'existe pas ;
- son **entry provider** : `fun EntryProviderScope<NavKey>.entryRadioLive()` associe chaque route à son écran
  (`entry<RadioListRoute> { RadioListScreen() }`).

`App.kt` liste explicitement les features : il additionne leurs `SerializersModule` dans la configuration de la pile
et appelle chaque `entryXxx()` dans `entryProvider { … }`. Ajouter une feature = ajouter ces deux lignes dans `App.kt`.
Les `ViewModel` sont rattachés à chaque entrée de la pile (`rememberViewModelStoreNavEntryDecorator`).

### Mise en page adaptative (window size classes)

L'application est compatible landscape et tablette (**adaptive UI**)


### Lecture audio : moteur partagé `core:player`

Toucher une `DSCard` joue le flux de la radio (`Radio.liveStream`). L'application a **un seul moteur de lecture**,
partagé par toutes les features, dans le module `core:player` :

Chaque feature garde son propre port et l'adapte au moteur. Par exemple la feature radiolive déclare `RadioPlayerRepository` dans son domaine
(utilisé par `PlayRadioUseCase`, lui-même appelé par `RadioListViewModel` pour l'intent `PlayRadio`) ; `feature:radiolive:data` l'implémente avec
`RadioPlayerRepositoryDefault`, qui convertit une `Radio` en `PlayableMedia` et l'état du moteur en `RadioPlayer`. Une future feature (podcasts…) fera de même : sa
lecture remplacera automatiquement la radio. `CorePlayerModule` est ajouté au plus haut niveau, par le point d'entrée Koin de chaque plateforme
(`RadioApplication`, `IosKoinApplication`) : `AppDataModule` n'inclut que des modules `data`.

### Voiture : Android Auto (fait), Android Automotive et CarPlay

Le moteur de lecture est le même dans la voiture et sur le téléphone : l'écran de la voiture ne fait que **parcourir et
piloter** le `PlaybackService`, donc la barre de lecture du téléphone suit ce qui se joue depuis la voiture.

**Android Auto** (`core:player`, `androidMain`)
- `PlaybackService` est un `MediaLibraryService` : au branchement sur une unité Android Auto, le système le démarre (à froid
  si l'app est fermée ; `RadioApplication` a alors déjà démarré Koin). Il déclare les actions `MediaLibraryService` et
  `android.media.browse.MediaBrowserService` dans le manifeste de `core:player`.
- `LibraryCallback` sert la `MediaLibrary` : `onGetLibraryRoot`, `onGetChildren` (racine → dossiers, dossier → radios ;
  pagination ; coupure réseau → `ERROR_IO`), `onGetItem`, et `onAddMediaItems` qui remplace le `mediaId` envoyé par Android Auto par
  le média complet (URI et métadonnées). Les providers sont lus avec `KoinPlatform.getKoin().getAll()`.
- `androidApp` ne porte que la déclaration de l'app média : `<meta-data com.google.android.gms.car.application>` vers
  `res/xml/automotive_app_desc.xml` (`<uses name="media"/>`).

**Android Automotive (AAOS à faire)** 

**CarPlay (à faire, non codé)**

### Design system modulaire

`core:design_system` expose `RadioTheme` et ré-exporte Material 3 (`api`), pour que les features
accèdent à `MaterialTheme` et aux composants via le design system, sans déclarer elles-mêmes
la dépendance.

Il est organisé en packages (`com.example.radioapp.core.designsystem`) : `atom/`, `molecule/` et token/`


## Ajouter une feature

1. Créer `feature/<nom>/{presentation,domain,data}` avec le même `build.gradle.kts` que `radiolive`
   (adapter les `project(":feature:radiolive:…")`).
2. Les déclarer dans `settings.gradle.kts`.
3. Ajouter chaque module de la feature comme dépendance de son équivalent dans `app/` (`domain` dans
   `app/domain`, `data` dans `app/data`, `presentation` dans `app/presentation`), puis inclure son module Koin
   dans `AppDomainModule`, `AppDataModule` et `AppPresentationModule` (`@Module(includes = [...])`).

## Lancer le projet

- Android : `./gradlew :androidApp:assembleDebug`, ou lancer `androidApp` depuis Android Studio.
- iOS : ouvrir [`iosApp/iosApp.xcodeproj`](./iosApp) dans Xcode et lancer l'app (Xcode complet requis,
  pas seulement les Command Line Tools). Le build Xcode appelle
  `:iosApp:embedAndSignAppleFrameworkForXcode` (module `:iosApp`, qui produit le framework `Shared`).

### Tests

- Domaine (JVM, rapide) : `./gradlew :feature:radiolive:domain:jvmTest`
- Domaine (iOS) : `./gradlew :feature:radiolive:domain:iosSimulatorArm64Test`
- Modules KMP côté Android : `./gradlew :feature:radiolive:data:testAndroidHostTest`
- Screenshot tests (Roborazzi) : `./gradlew :feature:radiolive:presentation:verifyRoborazziAndroidHostTest` et
  `:core:design_system:verifyRoborazziAndroidHostTest` ;
  régénérer les images de référence (`src/androidScreenshots/`) avec `recordRoborazziAndroidHostTest`.

## Pistes pour la suite

- Enrichir l'affichage des radios et ajouter la persistance (Room KMP / SQLDelight) dans les modules `data`.
- Écrire les règles ArchUnit (dépendances entre couches) dans `app:presentation` (`androidHostTest`).
- Integrer Apollo et le système Automatic Persisted Query.
- Optimiser le lancement de l'application avec StartupAPI.
- Ajouter Spotless.

---

Pour en savoir plus : [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html).
