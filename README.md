# RadioApp

Application Kotlin Multiplatform (Android + iOS) avec UI partagée en Compose Multiplatform,
organisée en **Clean Architecture modulaire**.

Le projet part du squelette généré par le *Kotlin Multiplatform Wizard* (`androidApp` + `iosApp`
comme points d'entrée natifs, AGP 9 avec le plugin `com.android.kotlin.multiplatform.library`),
auquel s'ajoutent un `build-logic` de convention plugins (approche *Now in Android*) et le
découpage en modules ci-dessous.

## Structure

```
RadioApp/
├── androidApp/                 Point d'entrée Android (Activity, manifest). Aucune logique.
├── iosApp/                     Point d'entrée iOS : projet Xcode (SwiftUI qui héberge la vue Compose) et module
│                               Gradle `:iosApp` (coquille Kotlin : démarre Koin, produit le framework « Shared »).
│
├── app/                        « Application » : ce qui est transverse à toutes les features
│   ├── presentation/           App(), thème, (futur) navigation.
│   ├── domain/                 Règles métier transverses à l'app.
│   └── data/                   Données transverses à l'app.
│
├── feature/
│   └── radiolive/              Une feature = un trio presentation / domain / data
│       ├── presentation/       Écrans Compose, ViewModel (MVI), UiState, Intent ; `auto/` : contenu vu depuis une voiture
│       ├── domain/             Modèles, interfaces de repository, use cases
│       └── data/               Implémentation des repositories, sources de données
│
├── core/
│   ├── design_system/          Thème, composants (`atom`) et dimensions (`token`) UI réutilisables
│   ├── player/                 Moteur de lecture audio partagé (Media3 / AVPlayer, expect/actual)
│   ├── screenshot_testing/     Tester Roborazzi partagé (nom des images de screenshot tests)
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
| `presentation` | UI Compose, ViewModel, état d'écran                         | `domain`, `core:design_system` (+ contrat voiture de `core:player`) |
| `domain`       | Modèles, use cases, **interfaces** de repository            | rien (Kotlin pur)          |
| `data`         | **Implémentations** des repositories, réseau, base locale   | `domain`, `core:player`    |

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
- Le contrat (`RadioRepository`) vit dans `domain`, l'implémentation (`RadioRepositoryDefault`)
  dans `data` : c'est l'inversion de dépendance. **Convention de nommage** : l'implémentation par défaut d'un repository
  porte le nom du contrat suivi de `Default` (`RadioRepository` → `RadioRepositoryDefault`, `RadioProgramRepositoryDefault`, `RadioPlayerRepositoryDefault`,
  `PlayerRepositoryDefault`).
- **Toute interface du `domain` est un repository** (nom en `…Repository`, package `repository`), y compris le lecteur de radio
  (`RadioPlayerRepository`, implémenté par `RadioPlayerRepositoryDefault`), sans exception. **Un use case ne prend dans son constructeur que
  des repositories.**
- **Un ViewModel ne dépend que de use cases**, jamais d'un repository ni de l'infrastructure : seuls les modules `data` voient le moteur
  de lecture (`AudioPlayer`, `core:player`). La barre de lecture passe donc, comme la liste des radios, par un repository du domaine
  (`PlayerRepository`, voir plus bas). Seule exception côté présentation : le contenu vu depuis une voiture (`feature:radiolive:presentation`,
  package `auto`) implémente le contrat voiture de `core:player` (`MediaLibraryProvider`, `PlayableMedia`), sans jamais toucher `AudioPlayer`.

### Le module `app` : les couches transverses

Chaque couche de `app` regroupe les modules Koin de la même couche des features : `app:domain` déclare
`RadioLiveDomainModule`, `app:data` déclare `RadioLiveDataModule`, `app:presentation` déclare
`RadioLivePresentationModule`. Un module `App*` n'inclut **que des modules de sa couche** (`AppDataModule` : `RadioLiveDataModule` et
`CarConnectionModule`, pas `CorePlayerModule`). Chaque plateforme assemble ensuite les trois modules `App*` et les modules `core`
(`CorePlayerModule`) dans son point d'entrée Koin (voir plus bas), qui vit dans `androidApp` et `iosApp`, au-dessus de ces couches.
`app:domain` et `app:data` accueillent aussi tout ce qui est transverse, quelle que soit la feature : le lecteur vu par la barre de
lecture (`PlayerRepository`, `PlayerRepositoryDefault`) et la connexion à une voiture (`CarConnectionRepository`).

### Modules `domain` : Kotlin pur

Comme demandé, les modules `domain` ne sont pas des modules « Android + iOS » : pas de plugin
Android, pas de Compose, tout le code est en `commonMain`. Ils déclarent toutefois les cibles
`jvm()`, `iosArm64()` et `iosSimulatorArm64()`.

> Pourquoi pas un module Kotlin/JVM classique ? Parce qu'un module JVM seul ne peut pas être
> consommé par un module KMP qui cible iOS : `data` et `presentation` ne compileraient plus pour
> iOS. Les cibles iOS sont donc le minimum nécessaire. `jvm()` donne des tests unitaires rapides
> (sans émulateur) et reste consommable par les modules Android.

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
définitions dans **un fichier `…di/<Nom>Module.kt`** (`RadioLiveDomainModule`, `RadioLiveDataModule`,
`RadioLivePresentationModule`, `AppDomainModule`…), annoté `@Module @ComponentScan`. Les classes sont
annotées (`@Factory`, `@Singleton`, `@KoinViewModel`). Chaque module `App*` inclut (`includes`) ceux des
features de sa couche. Koin est démarré en amont de l'UI, pas dans `App()`, par un `@KoinApplication` propre à
chaque plateforme qui liste les trois modules `App*` : la classe `RadioApplication` (`androidApp`, `onCreate()`)
sur Android, et `IosKoinApplication` + `initKoin()` (module `:iosApp`, `iosMain`) sur iOS, appelée depuis
`iOSApp.init` (`InitKoinKt.doInitKoin()`). La liste des modules est donc écrite deux fois : un module ajouté
doit l'être aux deux endroits. Le plugin vérifie le graphe complet à la compilation de chaque point d'entrée.
Le `domain` ne dépend que des annotations Koin (`koin-annotations`), jamais d'Android ni de Compose.

### Données : Ktor

Les modules `data` embarquent Ktor client (`core`, `content-negotiation`, `kotlinx-json`) avec le moteur
OkHttp sur Android et Darwin sur iOS.

`feature:radiolive:data` appelle l'API GraphQL de Radio France (`POST https://openapi.radiofrance.fr/v1/graphql`,
header `x-token`) : `RadioFranceApi` envoie la requête `BRANDS_QUERY` (`id`, `title`, `baseline`, `liveStream`
des `brands`, et `id`, `title`, `liveStream` de leurs `localRadios`). Deux DTO distincts (`remote/dto`) :
`BrandDto`, qui contient une liste de `RadioDto`. Côté domaine, la feature ne voit qu'une liste de `Radio`
(`remote/mapper`) : une marque qui a un `liveStream` donne une `Radio`, et chacune de ses `localRadios` en donne
une autre (ICI n'a pas de flux propre : seules ses radios locales sont retournées). `RadioRepositoryDefault` renvoie
un `Result<List<Radio>>`. Le `HttpClient` est déclaré dans `RadioLiveDataModule` (Koin). Les radios locales ne
demandent pas `baseline` (absent du type GraphQL des radios locales, à vérifier avec le schéma) : leur
`Radio.baseline` est `null`.

**Programme en cours.** L'API expose aussi `live(station: StationsEnum!)` (`Live { show, program, song }`) ; `station` est
l'`id` de la `Radio` (valeur de l'enum : `FRANCEINTER`, `FIP`, `FRANCEBLEU_ALSACE`…, radios locales comprises). `RadioFranceApi.getRadioLiveShow`
envoie `RADIO_LIVE_QUERY` (variable `$station`) et lit `show { start end … on DiffusionStep { diffusion { title show { title } } } }` (`start`/`end` :
secondes Unix). Le programme affiché est le nom de l'émission (`diffusion.show.title`, à défaut `diffusion.title`) ; il est absent pour FIP
(seulement un `song`) et pour certaines radios locales (`diffusion: null`). Côté domaine, `ProgramRepository.currentProgram(radioId)` renvoie un
`Result<RadioProgram?>` (`RadioProgram` : titre et temps restant) ; `RadioProgramRepositoryDefault` (`data`) l'implémente avec `getRadioLiveShow` : une erreur GraphQL
(identifiant inconnu) donne « pas de programme », une erreur réseau un échec. `RadioPlayerRepositoryDefault` s'en sert pour la radio qu'il joue (voir « Programme en cours »). L'API est limitée à 1000 requêtes par jour et par
clé : le programme n'est rechargé qu'à sa fin, pas à intervalle fixe.

**Token de l'API.** Il n'est jamais dans le code ni dans Git. Ajouter dans `local.properties` (non versionné) :

```properties
radiofrance.apiToken=<votre token>
```

ou définir la variable d'environnement `RADIOFRANCE_API_TOKEN` (CI). Le plugin BuildKonfig en fait une constante
Kotlin commune (`BuildKonfig.RADIO_FRANCE_TOKEN`) lue par Android et iOS ; sans token, le build passe avec un
avertissement et l'API refuse les appels. Une clé embarquée dans une application reste extractible du binaire.

### Tests : screenshots (Roborazzi) et architecture (ArchUnit)

Les modules `presentation` et `core:design_system` (convention `radioapp.screenshots`) ont Roborazzi + Robolectric
dans `androidHostTest` : les screenshot tests
sont **générés automatiquement** à partir des `@Preview` du module (un `@Preview` = un test ; on le place dans le
même fichier que l'écran, voir `RadioListScreen.kt`) et tournent sur la JVM, sans appareil
(`recordRoborazziAndroidHostTest`, `verifyRoborazziAndroidHostTest`). Un `@Preview` doit être public pour être
testé. Chaque preview utilise `@LightDarkPreview` (`core:ui:utils`, package `preview`) à la place de
`@Preview` : elle produit une variante claire et une sombre (avec le fond du thème, que `RadioTheme` ne peint pas),
soit deux screenshots par fonction. Chaque image est nommée d'après sa fonction preview et la variante
(`RadioListScreenPreview_Light.png`, `DSCardPreview_Dark.png`) grâce à `core:screenshot_testing` : deux previews
de même nom dans un module se partageraient donc la même image. Les images sont rangées dans `src/androidScreenshots/` selon le
package du preview : `atoms/` et `molecules/` pour le design system, `screens/` et `components/` pour les features (ex.
`screens/RadioListScreenPreview_Light.png`, `atoms/DSCardPreview_Dark.png`) ; un preview hors de ces packages reste à la racine. Un écran complet se prévisualise dans un `Surface`
(comme dans `App`), sinon le texte garde la couleur noire par défaut en mode sombre.
L'outil officiel de Google (AGP test suites) n'est pas supporté par `com.android.kotlin.multiplatform.library`.
`app:presentation` ajoute ArchUnit à `androidHostTest` : il voit les classes de tous les modules.

### Présentation : MVI (état unique + intents)

Chaque écran suit le motif **MVI**, avec un flux unidirectionnel : le composable envoie un *intent* au `ViewModel`
(`androidx.lifecycle`, disponible en KMP), qui met à jour un `UiState` immuable exposé en `StateFlow` ; l'UI collecte cet
état avec `collectAsStateWithLifecycle` et se redessine.

**Règle pour tout ViewModel** : il n'expose que deux membres publics, `uiState` et **une seule méthode,
`onHandleIntent(intent)`**. Les intents d'un ViewModel sont une `sealed interface` qui lui est propre (`…Intent`, dans le
package du ViewModel) : des `data object` pour les intents sans donnée, des classes pour ceux qui en portent. Nommés comme des
commandes (`LoadRadios`, `TogglePlayPause`), ils sont traités par un `when` **exhaustif** (sans `else` : ajouter un intent
sans le traiter ne compile plus) qui appelle des fonctions **privées**. Un composable qui agit sur un ViewModel passe donc
forcément par `onHandleIntent`. Une `enum class` ne pourrait pas porter de données (la radio touchée, par exemple) : d'où la
`sealed interface`.

| ViewModel | Intents |
|-----------|---------|
| `RadioListViewModel` (`feature:radiolive:presentation`, interne) | `RadioListIntent.LoadRadios`, `RadioListIntent.PlayRadio(radio, artwork)` |
| `PlayerBarViewModel` (`app:presentation`) | `PlayerBarIntent.TogglePlayPause`, `PlayerBarIntent.ToggleExpanded`, `PlayerBarIntent.Close` |

Exemple : `RadioListViewModel` (`@KoinViewModel`) reçoit ses use cases et expose
`uiState: StateFlow<RadioListUiState>` (la liste des `Radio`, le chargement, l'erreur, la radio en cours). `RadioListScreen`
obtient le ViewModel avec `koinViewModel()`, envoie `onHandleIntent(LoadRadios)` dans un `LaunchedEffect(Unit)` au premier
affichage, collecte l'état et le passe à `RadioListContent`, qui affiche les radios : il est sans état et reçoit des
callbacks (`onRadioClick`, `onRetryClick`) que `RadioListScreen` traduit en intents (`PlayRadio(radio, artwork)`, `LoadRadios`).
Le `@Preview` utilise `RadioListContent` directement : il n'a pas besoin de Koin, ce qui permet aux screenshot tests de tourner.
En cas d'échec de l'appel, `RadioListUiState.hasError` passe à vrai : si aucune radio n'est affichée, un message
d'erreur centré et un bouton « Réessayer » (`DSButton`, qui envoie de nouveau `LoadRadios`) remplacent la liste ; si une liste
est déjà chargée, elle reste affichée. L'erreur est effacée au chargement suivant.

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

`RadioListScreen` lit `rememberIsLargeScreen()` (`core:ui:utils`, `adaptive`) : la classe de largeur de la fenêtre
(`material3-window-size-class`, calculée depuis `LocalWindowInfo` avec `WindowSizeClass.calculateFromSize` car
`calculateWindowSizeClass()` n'existe pas en code commun sur Android) est « large » dès Medium (≥ 600dp : tablettes,
pliables ouverts, paysage large). `RadioListContent` affiche alors une **grille défilante à deux colonnes** à la place
de la liste simple (`RadioListScreenGridPreview`). Toutes les cartes (`DSCard`) ont la même hauteur : titre sur
une ligne, deux lignes réservées à la description.

La barre de lecture ne s'adapte pas : c'est la même que sur téléphone en portrait (réduite, flottante en bas, qui
se déplie au clic), quelle que soit la taille de l'écran.

### Lecture audio : moteur partagé `core:player`

Toucher une `DSCard` joue le flux de la radio (`Radio.liveStream`). L'application a **un seul moteur de lecture**,
partagé par toutes les features, dans le module `core:player` :

- `AudioPlayer` (`play(PlayableMedia)`, `stop()`) : une nouvelle lecture remplace la précédente, une seule source joue à
  la fois et la lecture continue en arrière-plan ;
- `CorePlayerModule` est un module Koin `expect`/`actual` : chaque plateforme fournit son implémentation ;
  - **Android** (`androidMain`) : `Media3AudioPlayer` pilote, via un `MediaController`, le `PlaybackService`
    (`MediaLibraryService` Media3 avec ExoPlayer, voir « Voiture » plus bas, service de premier plan `mediaPlayback`, notification de lecture ;
    balayer la notification ne coupe pas le son, fermer l'app depuis les applications récentes arrête la lecture,
    retire la notification et arrête le service).
    Le service et ses permissions (`WAKE_LOCK`, `FOREGROUND_SERVICE(_MEDIA_PLAYBACK)`, `POST_NOTIFICATIONS`) sont déclarés
    dans `core/player/src/androidMain/AndroidManifest.xml` et fusionnés dans l'application. Le `Context` vient de
    `androidContext(...)` (`RadioApplication`) ; `MainActivity` demande la permission de notification sur Android 13+ ;
  - **iOS** (`iosMain`) : `AvAudioPlayer` (AVPlayer) avec une `AVAudioSession` en catégorie `Playback` ; le mode
    d'arrière-plan `audio` est déclaré dans l'`Info.plist` de l'app. Comme le recommande Apple, la lecture apparaît
    dans « À l'écoute » (écran verrouillé, Centre de contrôle, Dynamic Island) : un `MPNowPlayingSession` relié à
    l'`AVPlayer` publie l'état de lecture, le titre et la baseline (marqué « en direct ») sont posés sur l'`AVPlayerItem`,
    les boutons lecture/pause sur le `remoteCommandCenter` de la session (commandes de piste désactivées). C'est l'équivalent iOS de la notification Android.

**Flux inaccessible et reprise automatique.** Si le player démarre mais ne peut pas récupérer les données (réseau coupé,
serveur en panne), `PlaybackState.isBuffering` (`Player.isBuffering` côté domaine) reste vrai : la barre de lecture garde le loader à la place du bouton
lecture/pause et ses barres restent figées, jusqu'au retour du flux. La lecture reprend alors d'elle-même :
- **Android** : ExoPlayer abandonne après quelques essais et passe en erreur ; `PlaybackService` relance alors le
  chargement toutes les 3 s (`prepare()`) tant qu'on veut jouer. Seules les erreurs récupérables sont retentées
  (`PlaybackException.isRecoverable()` : réseau, délai dépassé, statut HTTP, fenêtre du direct) ; `Media3AudioPlayer` les
  publie comme de la mise en mémoire tampon ;
- **iOS** : l'`AVPlayer` gère seul une coupure en cours de lecture (mise en mémoire tampon puis reprise) ; si
  l'`AVPlayerItem` échoue pour de bon (flux inaccessible au démarrage, longue coupure), `AvAudioPlayer` le recrée toutes
  les 3 s tant qu'on veut jouer (`wantsToPlay`, faux après une pause de l'utilisateur). Limite : app en arrière-plan sans
  son, iOS peut suspendre l'app et donc les tentatives jusqu'au retour au premier plan.

**Programme en cours dans la barre de lecture.** C'est la feature qui lance la lecture qui fournit le programme de son média, sous la
forme d'un callback qui accompagne le média, créé par sa couche `data` : `PlayableMedia.programSource` (`core:player`), une simple fonction `suspend () -> Result<Program?>`
(`success(null)` = pas de programme). `PlayerBarViewModel` (`app:presentation`) ne dépend d'aucune feature, ni de
`core:player` : il passe par les use cases de `app:domain` (`ObservePlayerUseCase`, `TogglePlayPauseUseCase`, `StopPlayerUseCase`,
`GetPlayerProgramUseCase`), qui ne prennent que `PlayerRepository`. Ce repository expose le lecteur (`player: Flow<Player>`, le média chargé
`PlayerMedia` et son état) et ses commandes ; `PlayerRepositoryDefault` (`app:data`) fait le lien avec `AudioPlayer` : il convertit
`AudioPlayer.state` en `Player` (`PlayerMedia.hasProgram` = le média a une source) et appelle, pour `currentProgram(mediaId)`, la source du
média chargé (seulement si c'est toujours lui), convertie en `Program` du domaine. À chaque
changement de média, le ViewModel demande le programme (sans source, pas de programme et aucun appel), puis recharge à la fin du
programme (30 s – 10 min), toutes les 5 min s'il n'y en a pas, 60 s après un échec (le dernier programme connu est gardé). L'état
`PlayerBarUiState.program` repart de `null` à chaque changement de radio. `PlayerBarViewModel` part d'un `PlayerBarUiState()` par défaut
(`isVisible = false` : barre masquée) et lance dans son `init` la combinaison lecteur + programme + voiture, collectée tant que le ViewModel
vit (le programme peut donc être relu app en arrière-plan, au rythme ci-dessus) ; l'arrêt du lecteur masque la barre en gardant son
contenu (`isVisible = false`), affiché pendant l'animation de sortie sans rien mémoriser côté UI ; la radio suivante démarre en mode réduit. `PlayerBar` (paramètre `program`) l'affiche, quand elle est réduite, comme seule ligne sous le titre : la description de la radio n'est
jamais montrée en mode réduit (sans programme, il n'y a que le titre). La card étendue montre la description puis une ligne « À l'antenne : … ».
La barre s'étire jusqu'à `Sizing.maxContentWidth` (600 dp) puis cesse de grandir : sur tablette elle reste centrée au lieu de prendre toute
la largeur (`PlayerBarTabletPreview`, `@LightDarkTabletPreview`).

**Barre d'avancement du programme.** `Program` porte le temps déjà écoulé (`elapsedMillis`, depuis `show.start`) et le temps restant
(`endsInMillis`, jusqu'à `show.end`), mesurés au moment où la source répond. `PlayerBarViewModel` compte le temps par pas d'une seconde
(sans horloge : les tests utilisent le temps virtuel) et en déduit `PlayerBarUiState.programProgress`
(`(écoulé + âge) / (écoulé + restant)`, entre 0 et 1, au millième) ; le rechargement du programme la corrige, un échec de rechargement
laisse le programme avancer sans la faire reculer, et sans durée connue il n'y a pas de barre. `PlayerBar` (paramètre `programProgress`)
la trace avec `DSProgressBar` (atom du design system : fin trait de la couleur de la marque, extrémités arrondies) sous les boutons : en barre réduite avec le même espace
(8 dp) entre les boutons et le trait qu'entre le trait et le bas ; en card étendue juste sous les boutons. Elle lisse chaque nouvelle
valeur sur une seconde pour que le trait avance sans à-coups. Les boutons (lecture/pause, fermer) sont compacts (`Sizing.iconButton`, 36 dp),
rapprochés (4 dp) et, en barre réduite, centrés verticalement avec le groupe de texte (titre et programme). La card étendue est entièrement centrée
horizontalement : titre, description, visuel rond (`Cover`, un disque qui rogne la ressource drawable donnée par la feature : `PlayerBar(cover = …)`), programme, puis la ligne
de boutons, puis le trait d'avancement. La barre réduite n'a pas de visuel. L'icône « album » (`ic_album`) appartient à la feature radiolive (`feature:radiolive:presentation`, ressources privées) ; son module l'expose par `RadioLiveCoverImage` et `AppPlayerBar` la passe à la barre (la feature radiolive étant la seule, elle sert à tous les médias ; des visuels par média viendront avec d'autres features).

**Pochette et notification.** Chaque radio lancée emmène une pochette (`PlayableMedia.artwork`, les octets d'une image) que le système affiche : icône
large de la notification Android (`MediaMetadata.artworkData`), écran verrouillé, Android Auto, et « À l'écoute » iOS (`MPMediaItemPropertyArtwork` dans le
`nowPlayingInfo` de l'item). Un vector drawable ne peut pas y être dessiné : la pochette est `album_artwork.png` (`feature:radiolive:presentation`,
ressource `files/`), un PNG 512 × 512 tiré de `ic_album` (icône blanche sur le vert de la marque). `RadioListScreen` le lit une fois (`readRadioLiveArtwork`) et
le donne au ViewModel par l'intent `RadioListIntent.PlayRadio(radio, artwork)`, qui le transmet par `PlayRadioUseCase` et `RadioPlayerRepository.play(radio, programSource, artwork)` jusqu'au
moteur (le ViewModel ne lit aucune ressource). Côté Android, la notification de lecture est celle de Media3 par défaut : la pochette en est l'icône large, et, depuis Android 13, le
système en teinte le lecteur d'après la pochette (verte, donc le lecteur l'est aussi) ; il n'y a pas de couleur de notification forcée, Media3 n'en offre pas
l'option. **Limites** : iOS n'a pas de couleur configurable ; les radios vues depuis Android Auto reçoivent leur pochette de `RadioLiveMediaLibraryProvider` (voir ci-dessous).

**Pochette dans Android Auto.** Les lignes de la liste et l'écran de lecture d'Android Auto viennent de `MediaLibrary`, pas de l'app : `RadioLiveMediaLibraryProvider`
(`feature:radiolive:presentation`, package `auto`) met donc lui-même la pochette dans chaque `PlayableMedia` (`PlayableMedia.artwork`, convertie en `artworkData` par `MediaItems.kt`, y
compris pour le média que l'utilisateur lance depuis la voiture, résolu par `MediaLibrary.find`). C'est `album_artwork_car.png`, en **256 × 256** (tirée
de `ic_album`) : Android Auto décode une image par ligne, donc plus petite que celle de l'app (`album_artwork.png`, 512 × 512, même module). Elle est lue une fois et la même
instance sert toutes les radios. Si le fichier ne se lit pas, les radios restent jouables sans pochette.

**Radio en cours sur la liste.** La carte (`DSCard`) de la radio chargée dans le lecteur a un contour vert (`isSelected`) et affiche à sa droite l'icône de lecture
(`PlayingIndicator`, passée dans le slot `trailing` de `DSCard`), animée quand le son sort et figée en pause ou pendant le chargement, comme dans la barre
de lecture. `RadioPlayerRepository.player` (domaine : le modèle `RadioPlayer(radioId, isPlaying)`, ce que fait le lecteur) est fourni par `RadioPlayerRepositoryDefault`
(`data`), qui fait le lien avec `AudioPlayer` : il convertit `AudioPlayer.state` en `RadioPlayer` (et traduit les commandes `play`/`stop`) ;
`ObserveRadioPlayerUseCase` (qui ne dépend que de ce repository) l'expose à `RadioListViewModel`, qui alimente `RadioListUiState.playingRadioId` et `isPlaying`. La liste suit donc le
lecteur quelle que soit l'origine de la commande (carte, barre de lecture, notification, Android Auto).

Pour la feature radiolive : le traitement de l'intent `PlayRadio` dans `RadioListViewModel` appelle `PlayRadioUseCase(radio, artwork)` ;
`RadioPlayerRepository.play(radio, artwork)` ne parle pas de programme : c'est `RadioPlayerRepositoryDefault` (`data`) qui met dans le `PlayableMedia`
une source de programme (lambda `suspend`) lisant `ProgramRepository.currentProgram(radio.id)` (appelée seulement quand la barre la demande). Le domaine
n'a donc aucun callback à faire circuler. Une autre feature fait pareil : son repository de lecture (`data`) fournit la source de ses médias,
sans rien changer à la barre. Côté Android, l'état est reconstruit depuis le
`MediaItem` du service, qui ne transporte pas de lambda : `Media3AudioPlayer` garde la source du dernier `play()` et la rattache au média publié
tant que c'est le même. **Limite** : un média lancé sans passer par l'app (Android Auto) n'a pas de source, la barre garde alors la description.

Chaque feature garde son propre port et l'adapte au moteur. La feature radiolive déclare `RadioPlayerRepository` dans son domaine
(utilisé par `PlayRadioUseCase`, lui-même appelé par `RadioListViewModel` pour l'intent `PlayRadio`) ; `feature:radiolive:data` l'implémente avec
`RadioPlayerRepositoryDefault`, qui convertit une `Radio` en `PlayableMedia` et l'état du moteur en `RadioPlayer`. Une future feature (podcasts…) fera de même : sa
lecture remplacera automatiquement la radio. `CorePlayerModule` est ajouté au plus haut niveau, par le point d'entrée Koin de chaque plateforme
(`RadioApplication`, `IosKoinApplication`) : `AppDataModule` n'inclut que des modules `data`.

### Voiture : Android Auto (fait), Android Automotive et CarPlay

Le moteur de lecture est le même dans la voiture et sur le téléphone : l'écran de la voiture ne fait que **parcourir et
piloter** le `PlaybackService`, donc la barre de lecture du téléphone suit ce qui se joue depuis la voiture.

**Contrat commun (`core:player`, `commonMain`, sans dépendance de plateforme)**
- `MediaLibraryProvider` : ce qu'une feature expose (un `id` de dossier, son `title()` localisé, ses médias jouables
  `items()`), déclaré dans Koin avec `@Singleton(binds = [MediaLibraryProvider::class])`.
- `MediaLibrary(providers)` : l'arbre que voit la voiture : une racine, un dossier par provider, les médias dans les
  dossiers (`folders()`, `items(id)`, `find(mediaId)`, testé en `commonTest`).
- La feature radiolive l'implémente dans **`:feature:radiolive:presentation`**, package `auto` (`RadioLiveMediaLibraryProvider` : `GetRadiosUseCase`
  → dossier « La radio en direct » → radios jouables). C'est de la présentation : comme un ViewModel, il met en forme le résultat d'un
  use case pour un écran (celui de la voiture), avec un texte localisé et une pochette ; sans UI Compose ni code de plateforme, une app
  Android Automotive ou CarPlay le réutilise tel quel. `RadioLivePresentationModule` le déclare (scan du package presentation) : rien à
  ajouter aux modules Koin de l'app.

**Android Auto** (`core:player`, `androidMain`)
- `PlaybackService` est un `MediaLibraryService` : au branchement sur une unité Android Auto, le système le démarre (à froid
  si l'app est fermée ; `RadioApplication` a alors déjà démarré Koin). Il déclare les actions `MediaLibraryService` et
  `android.media.browse.MediaBrowserService` dans le manifeste de `core:player`.
- `LibraryCallback` sert la `MediaLibrary` : `onGetLibraryRoot`, `onGetChildren` (racine → dossiers, dossier → radios ;
  pagination ; coupure réseau → `ERROR_IO`), `onGetItem`, et `onAddMediaItems` qui remplace le `mediaId` envoyé par Android Auto par
  le média complet (URI et métadonnées). Les providers sont lus avec `KoinPlatform.getKoin().getAll()`.
- `androidApp` ne porte que la déclaration de l'app média : `<meta-data com.google.android.gms.car.application>` vers
  `res/xml/automotive_app_desc.xml` (`<uses name="media"/>`).
- **Tester** : installer *Android Auto Desktop Head Unit* (SDK Manager → SDK Tools), activer le mode développeur dans l'app
  Android Auto du téléphone (taper 10 fois sur la version), « Démarrer le serveur d'unité principale » et cocher « Sources
  inconnues » (l'app n'est pas installée depuis Google Play), puis lancer `adb forward tcp:5277 tcp:5277` et
  `desktop-head-unit`. L'app apparaît dans la liste des applications média.

**Android Automotive (AAOS)** : ajouter un module `automotiveApp` avec son manifeste (`<uses-feature
android:name="android.hardware.type.automotive" android:required="true"/>`, même `automotive_app_desc.xml`), qui dépend de
`core:player`, `feature:radiolive:{domain,data,presentation}` et démarre Koin comme `RadioApplication`. Aucun code à réécrire : le
service et le contenu sont ceux d'Android Auto.

**CarPlay (à faire, non codé)**
1. Demander à Apple l'entitlement *CarPlay Audio* (`com.apple.developer.carplay-audio`, formulaire sur developer.apple.com),
   l'ajouter à un fichier `.entitlements` de `iosApp` et au profil de provisioning.
2. Déclarer une scène CarPlay dans `UIApplicationSceneManifest` (rôle `CPTemplateApplicationSceneSessionRoleApplication`, classe
   `CarPlaySceneDelegate`). L'app SwiftUI doit fournir cette configuration via un `UIApplicationDelegateAdaptor`
   (`application(_:configurationForConnecting:options:)`), en gardant la scène fenêtre de SwiftUI pour l'écran du téléphone.
3. `CarPlaySceneDelegate` (Swift, `CPTemplateApplicationSceneDelegate`) : à la connexion, construire un `CPListTemplate` avec
   un `CPListItem` par média de la `MediaLibrary` (providers lus depuis Koin, déjà déclarés par
   `RadioLivePresentationModule`), lancer la lecture par `AudioPlayer.play` au toucher, puis afficher `CPNowPlayingTemplate`.
   `MPNowPlayingInfoCenter`/`MPNowPlayingSession` sont déjà alimentés par `AvAudioPlayer` : le « À l'écoute » de CarPlay marche
   sans travail de plus.
4. Tester avec le simulateur CarPlay (iOS Simulator → I/O → External Displays → CarPlay), qui n'exige pas le profil Apple.

**Icône de voiture dans la barre de lecture.** Quand le téléphone est branché à Android Auto, la `PlayerBar` affiche une petite icône de voiture
tout à droite de la ligne de boutons et d'icônes, après l'égaliseur (mini et étendue), qui apparaît en grossissant et disparaît dès le débranchement. La détection suit le schéma de l'app :
`CarConnectionRepository.isConnected` (`app:domain`) est exposé par `ObserveCarConnectionUseCase` à `PlayerBarViewModel`
(`PlayerBarUiState.isCarConnected`). `app:data` fournit l'implémentation par plateforme avec `CarConnectionModule` (`expect`/`actual`, comme `CorePlayerModule`) :
sur Android, `CarConnection` de `androidx.car.app` (la bibliothèque déclare le `<queries>` du fournisseur Android Auto, vérifié dans le manifeste
fusionné) ; « connecté » = projection sur une voiture (`CONNECTION_TYPE_PROJECTION`) ; sur une voiture Android Automotive, l'app tourne dans la voiture :
ce n'est pas un téléphone branché, donc pas d'icône. Sur iOS, il n'y a pas encore de détection de CarPlay : le repository renvoie toujours « non connecté ».
Seule la logique est testée (use case, ViewModel) ; la détection elle-même demande un téléphone et une unité Android Auto (ou le Desktop Head Unit).

### Design system

`core:design_system` expose `RadioTheme` et ré-exporte Material 3 (`api`), pour que les features
accèdent à `MaterialTheme` et aux composants via le design system, sans déclarer elles-mêmes
la dépendance.

Il est organisé en packages (`com.example.radioapp.core.designsystem`) :

- `atom/` : composants de base réutilisables, par exemple `DSButton` (le bouton de base : texte sur fond de la couleur
  de la marque, texte foncé `Colors.onBrand`), `Cover` (visuel rond : une ressource drawable rognée dans un disque), `DSProgressBar` (la barre de progression de base : fin trait de la couleur de la marque, extrémités arrondies,
  valeur lissée ; `color` et `trackColor` modifiables), `PlayingIndicator` (l'égaliseur animé : des barres centrées verticalement qui s'allongent et se raccourcissent, donc alignées avec les autres icônes) et `DSCard` (carte cliquable avec effet ripple, un titre et une
  description facultative en plus petit) ;
- `molecule/` : composants qui assemblent des atoms, par exemple `PlayerBar` (titre, programme, boutons, égaliseur `PlayingIndicator` et
  avancement `DSProgressBar`), sur un fond uni de la couleur de la marque avec tout son contenu en blanc (textes, icônes, loader, égaliseur,
  trait d'avancement sur une piste blanche translucide), dans les deux thèmes ;
- `token/` : les valeurs de design, pour ne pas écrire de valeurs en dur dans les composants ni dans les écrans.
  `token/dimensions/` regroupe les échelles partagées par tous les composants (`Spacing`, `Radius`, `Elevation`, `Sizing`, `Stroke`) ;
  `token/colors/` les couleurs de la marque (`Colors`) et celles qui suivent le thème (`ThemeColors` : fond des cartes, blanc en clair ; fond d'écran) avec
  `Modifier.screenBackground()`, un très léger dégradé radial blanc → vert pâle vers le centre (appliqué par `App` sous un `Surface` transparent, donc
  aussi sous les barres système) ; `token/typography/` les styles de texte (`Typographies` : `headline` = titre d'écran
  en gras, au-dessus de `title` = grand titre Material en gras, `description`, `normal`), lus dans `MaterialTheme.typography` ; la card étendue de `PlayerBar` en utilise trois (titre de la radio,
  description, titre du programme) et `RadioListScreen` le titre d'écran. Pas de fichier de tokens par composant.

`RadioListScreen` affiche les radios dans une `LazyColumn` de `DSCard`, espacées avec `Spacing`. Le sous-titre
d'une carte est la `baseline` de la radio quand elle existe.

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

---

Pour en savoir plus : [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html).
