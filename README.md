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
│                               Gradle `:iosApp` (coquille Kotlin : produit le framework « Shared »).
│
├── app/                        « Application » : ce qui est transverse à toutes les features
│   ├── presentation/           Racine de composition, App(), thème, (futur) navigation.
│   ├── domain/                 Règles métier transverses à l'app.
│   └── data/                   Données transverses à l'app.
│
├── feature/
│   └── radiolive/              Une feature = un trio presentation / domain / data
│       ├── presentation/       Écrans Compose, ViewModel, UiState
│       ├── domain/             Modèles, interfaces de repository, use cases
│       └── data/               Implémentation des repositories, sources de données
│
├── core/
│   └── design_system/          Thème et composants UI réutilisables
│
└── build-logic/                Convention plugins Gradle (config KMP partagée)
```

Chemins Gradle : `:app:{presentation,domain,data}`, `:feature:radiolive:{presentation,domain,data}`,
`:core:design_system`, `:androidApp`, `:iosApp`.

## Choix d'architecture

### Clean Architecture par feature

Chaque feature est découpée en trois couches, chacune dans son module Gradle :

| Couche         | Rôle                                                        | Dépend de                  |
|----------------|-------------------------------------------------------------|----------------------------|
| `presentation` | UI Compose, ViewModel, état d'écran                         | `domain`, `core:*`         |
| `domain`       | Modèles, use cases, **interfaces** de repository            | rien (Kotlin pur)          |
| `data`         | **Implémentations** des repositories, réseau, base locale   | `domain`                   |

Des modules Gradle séparés (plutôt que de simples packages) permettent au compilateur de faire
respecter les règles de dépendance : `presentation` ne peut pas importer `data`, et `domain` ne
peut rien importer du tout. Un module = une raison de changer.

```
presentation ──▶ domain ◀── data
      │
      ▼
core:design_system
```

Règles à respecter :

- `domain` ne dépend d'aucun autre module du projet, ni d'Android, ni de Compose.
- `presentation` et `data` dépendent de `domain`, **jamais l'un de l'autre**.
- Une feature ne dépend jamais d'une autre feature. Ce qui est partagé monte dans `app:*` ou `core:*`.
- `core:*` ne dépend jamais d'une feature ni de `app:*`.
- Le contrat (`RadioLiveRepository`) vit dans `domain`, l'implémentation (`RadioLiveRepositoryImpl`)
  dans `data` : c'est l'inversion de dépendance.

### Le module `app` : la racine de composition

`app:presentation` est le seul module qui connaît à la fois les `presentation` et les `data`
des features : c'est là qu'on assemble les objets (`App.kt` construit pour l'instant le
`RadioListViewModel` à la main). Le framework iOS `Shared` est produit par le module `:iosApp`.
`app:domain` et `app:data` sont des emplacements prêts à l'emploi (vides pour l'instant)
pour tout ce qui est transverse (ex. préférences utilisateur, client HTTP partagé).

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

Pour éviter de dupliquer la configuration KMP dans 9 modules, `build-logic` fournit trois plugins :

| Plugin                  | Utilisé par                                           | Contenu                                              |
|-------------------------|-------------------------------------------------------|------------------------------------------------------|
| `radioapp.kmp.domain`   | tous les `domain`                                     | KMP pur (`jvm` + iOS), coroutines, kotlin-test       |
| `radioapp.kmp.library`  | les `data`                                            | KMP Android + iOS, namespace Android automatique     |
| `radioapp.kmp.compose`  | les `presentation`, `core:design_system`              | `library` + Compose Multiplatform + lifecycle        |

Un nouveau module n'a donc besoin que de `plugins { id("radioapp.kmp.…") }` et de ses dépendances.
Le namespace Android est dérivé du chemin Gradle (`:feature:radiolive:data` →
`com.example.radioapp.feature.radiolive.data`). Les versions sont centralisées dans
`gradle/libs.versions.toml`.

### Présentation : MVVM + état unique

Chaque écran expose un `UiState` immuable via un `StateFlow` depuis un `ViewModel`
(`androidx.lifecycle`, disponible en KMP) ; l'UI le collecte avec `collectAsStateWithLifecycle`.

### Design system

`core:design_system` expose `RadioTheme` et ré-exporte Material 3 (`api`), pour que les features
accèdent à `MaterialTheme` et aux composants via le design system, sans déclarer elles-mêmes
la dépendance.

## Ajouter une feature

1. Créer `feature/<nom>/{presentation,domain,data}` avec le même `build.gradle.kts` que `radiolive`
   (adapter les `project(":feature:radiolive:…")`).
2. Les déclarer dans `settings.gradle.kts`.
3. Ajouter les trois dépendances dans `app/presentation/build.gradle.kts` et assembler la
   feature dans `App.kt`.

## Lancer le projet

- Android : `./gradlew :androidApp:assembleDebug`, ou lancer `androidApp` depuis Android Studio.
- iOS : ouvrir [`iosApp/iosApp.xcodeproj`](./iosApp) dans Xcode et lancer l'app (Xcode complet requis,
  pas seulement les Command Line Tools). Le build Xcode appelle
  `:iosApp:embedAndSignAppleFrameworkForXcode` (module `:iosApp`, qui produit le framework `Shared`).

### Tests

- Domaine (JVM, rapide) : `./gradlew :feature:radiolive:domain:jvmTest`
- Domaine (iOS) : `./gradlew :feature:radiolive:domain:iosSimulatorArm64Test`
- Modules KMP côté Android : `./gradlew :feature:radiolive:data:testAndroidHostTest`

## Pistes pour la suite

- Injection de dépendances (Koin) pour remplacer l'assemblage manuel dans `App.kt`.
- Navigation (Navigation Compose multiplateforme) dans `app:presentation`.
- Réseau (Ktor) et persistance (Room KMP / SQLDelight) dans les modules `data`.
- Règles de dépendance vérifiées automatiquement (ex. Konsist) en plus de la structure Gradle.

---

Pour en savoir plus : [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html).
