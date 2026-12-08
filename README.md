# App Toolkit for Android

<p>
  <img alt="Android" height="28" src="https://ziadoua.github.io/m3-Markdown-Badges/badges/Android/android1.svg"> <img alt="Kotlin" height="28" src="https://ziadoua.github.io/m3-Markdown-Badges/badges/Kotlin/kotlin1.svg"> <img alt="Android Studio" height="28" src="https://ziadoua.github.io/m3-Markdown-Badges/badges/AndroidStudio/androidstudio1.svg"> <img alt="GitHub" height="28" src="https://ziadoua.github.io/m3-Markdown-Badges/badges/Github/github1.svg"> <img alt="GPLv3 license" height="28" src="https://ziadoua.github.io/m3-Markdown-Badges/badges/LicenceGPLv3/licencegplv31.svg">
</p>

[![Android CI](https://github.com/MihaiCristianCondrea/App-Toolkit-for-Android/actions/workflows/android.yml/badge.svg)](https://github.com/MihaiCristianCondrea/App-Toolkit-for-Android/actions/workflows/android.yml) [![Release](https://jitpack.io/v/MihaiCristianCondrea/App-Toolkit-for-Android.svg)](https://jitpack.io/#MihaiCristianCondrea/App-Toolkit-for-Android)

App Toolkit for Android is a modular collection of reusable Android foundations, feature screens, integrations, and navigation components. The repository also includes an installable sample app that demonstrates the library in a real application.

## Repository structure

- [`library/apptoolkit`](library/apptoolkit/README.md) is the host-facing entry point. It exports the toolkit modules, assembles their Koin modules, and registers the Toolkit's pages with `toolkitGraph { }`.
- [`library/core`](library/core/README.md) contains shared models, data, design-system, networking, testing, and UI foundations.
- [`library/feature`](library/feature/README.md) contains reusable features: About, Advanced settings, Changelog, Developer options, Diagnostics, Display, Help, Issue Reporter, Licenses, Onboarding, Permissions, Privacy, Settings, Support, and Theme.
- [`library/integration`](library/integration/README.md) contains optional integrations for ads, billing, consent, Firebase, in-app review, and in-app updates.
- [`library/navigation`](library/navigation/README.md) is the navigation core of the one-activity shell: the graph an app describes, the navigator, the page and list-detail scenes, the transitions and predictive back, and the Toolkit's route keys.
- [`library/shell`](library/shell/README.md) hosts the graph in the app's one activity: the app bar, navigation bar, rail, drawers, overflow menu, banner and player.
- [`sample`](sample/README.md) documents the sample application and its user-facing features.

Each module has a README describing its responsibilities, dependencies, public contracts, and known risks.

## CI

The Android CI workflow runs the build and tests independently of CodeQL.

Advanced CodeQL analysis is optional while its Kotlin support catches up with the project's toolchain. Run the CodeQL workflow manually, or set the repository Actions variable `ENABLE_ADVANCED_CODEQL` to `true` to enable its automatic runs. Disable GitHub's default CodeQL setup before using advanced analysis, because GitHub rejects advanced analysis uploads while default setup is enabled. CodeQL failures remain non-blocking and do not change the Kotlin version.

## Use the library

App Toolkit is published through [JitPack](https://jitpack.io/#MihaiCristianCondrea/App-Toolkit-for-Android). Add JitPack to the dependency repositories in `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven(url = "https://jitpack.io")
    }
}
```

Add the toolkit artifact to the consuming module:

```kotlin
dependencies {
    implementation("com.github.MihaiCristianCondrea.App-Toolkit-for-Android:apptoolkit:3.0.0-rc1")
}
```

The published version is maintained as `PUBLISHING_VERSION` in [`gradle.properties`](gradle.properties). For host configuration, dependency-injection entry points, and navigation integration details, see the [`:library:apptoolkit` documentation](library/apptoolkit/README.md).

Upgrading from 2.x? The [3.0.0 migration guide](docs/migration/3.0.0.md) maps the removed navigation APIs to the shell that replaces them.

## Explore the sample

The sample app is both a component showcase and a collection of practical utilities. Its feature list, screenshots, Play Store link, and usage overview live in the [`sample` README](sample/README.md). Implementation details for its application composition root are in [`sample/app/README.md`](sample/app/README.md).


# Sample Architecture

App Toolkit uses a modular, layered architecture designed for scalability and maintainability.

The sample follows one dependency direction: `:sample:app` composes independent feature, core, integration, and widget modules. Reusable modules never depend back on the app.

| Module type | Path                      | Responsibility                                                                                                                 |
|-------------|---------------------------|--------------------------------------------------------------------------------------------------------------------------------|
| App         | `:sample:app`             | Android packaging, startup, the complete DI graph and Toolkit module order, navigation aggregation, and cross-feature bridges. |
| Core        | `:sample:core:*`          | Neutral contracts and capabilities reused by multiple features.                                                                |
| Core        | `:sample:core:catalog`    | The developer-app catalogue that the apps feature and the widget both read.                                                    |
| Core        | `:sample:core:navigation` | The sample's route keys and their persisted identities, read by the app's graph.                                               |
| Feature     | `:sample:feature:*`       | A user-facing vertical slice, including its routes, state, data ownership, and DI bindings.                                    |
| Integration | `:sample:integration:*`   | Host configuration for an external or reusable SDK boundary.                                                                   |
| Widget      | `:sample:widget`          | Home-screen widget UI, receiver, and widget-specific data access. It reads the catalogue from core.                            |

Each module has a local `README.md` that documents its ownership, dependencies, public contracts, important flows, and current risks. Package trees start at the module namespace. Feature modules organize implementation directly into the layers they actually use:

```text
feature/my-feature/src/main/kotlin/com/.../feature/myfeature/
├── data/       # repositories, data sources, data models, and data mappings
├── domain/     # optional domain models, mappings, and use cases
├── ui/         # screens, ViewModels, state, navigation, and UI components
└── di/         # dependency injection bindings
```

Do not add empty layers. Repository contracts stay beside their implementations in `data`, and a domain layer is added only when the feature has domain-specific models or reusable business logic. New feature modules use the `com.mihaicristiancondrea.android.apptoolkit.sample-module` convention plugin and depend only on the core, integration, and library modules they need. Features never depend on sibling features.

A feature owns and exports its screen and Koin module. Route keys and their route identifiers live in `:sample:core:navigation`, as the library's keys live in `:library:navigation`. A feature does not register itself. `:sample:app` declares the graph (tabs, pages, drawer and overflow entries), startup choices, and cross-feature adapters because it is the only module allowed to see the whole feature set. Route identifiers are declared once and referenced through their route constants.

The build enforces these boundaries:

- Core, integration and widget modules cannot depend on feature modules; only `:sample:app` does.
- Feature modules cannot depend on sibling features.
- Core, feature, integration and widget modules cannot depend on `:sample:app`.
- Kotlin packages cannot be split across sample modules.
- App composition packages cannot be imported from reusable sample modules.
- Core modules cannot import feature implementations.
- Analytics screen names come from `TrackedScreen` declarations, not inline literals. A screen one feature owns is declared in its `ui/analytics`; `AppScreenTracking` keeps the shared ones.
- A feature builds its analytics events only in its own `ui/analytics` package.

The library has rules of its own: shared library modules (core, integration, navigation and shell) cannot depend on features or on `:library:apptoolkit`, the library never depends on the sample, library packages are not split, and library features cannot depend on each other beyond the edges listed in `ModuleBoundariesPlugin`, which shrink as each feature moves to the shell graph.

Run `./gradlew checkModuleBoundaries` to execute the repository-wide source checks. In library and sample production sources, the task parses Kotlin declarations to check that:

- Compose previews sit in `*Preview.kt` files;
- screen, dialog and sheet entry point files hold only the entry point and its content;
- every repository class implements a repository interface;
- a Koin module without parameters is a `val`, not a function.

Run `./gradlew :declaration-checker:test` for the checker tests. Child ownership and single-use values still require code review.

The current modularization keeps runtime and tests on the same `sampleAppModules` DI declaration. Feature Android components are declared by their owning manifests, advertising configuration lives in `:sample:integration:ads`, and `:sample:core:analytics` keeps only the analytics vocabulary features share: the screen registry, with the GA4 recommended-event contract and its validator in its test fixtures for the features' tests. Each feature owns its own events, parameters and builders in its `ui/analytics` package, so the shared module does not grow with every feature; apps built on the Toolkit are encouraged to do the same. The app remains the intentional merge point for the final manifest, runtime graph, and complete destination set. This can produce conflicts when several destinations are added at once, and the shared sample convention still enables Compose for contract-only sample modules. Existing boundary checks reduce these risks but do not replace feature-specific tests.

## Build and test

This project uses the Gradle wrapper. From the repository root:

```bash
./gradlew build
```

Run the sample app with Android Studio or install a debug build on a connected device with:

```bash
./gradlew :sample:app:installDebug
```

Generate the published library API reference from the repository root.

```bash
./gradlew :dokkaGenerate
```

Serve `build/dokka/html` with a local HTTP server and open its index. The reference covers public declarations from the release variants of published library modules, including each module README. The documentation homepage uses this README. The `dokka-plugins:site` plugin generates the Markdown exports in the same Gradle run. Mermaid diagrams render in the browser using jsDelivr.

Android CI runs the same command and publishes the [documentation site](https://mihaicristiancondrea.github.io/App-Toolkit-for-Android/) on pushes to `master`, so it documents released code. A manual run of the workflow generates the reference on any branch and publishes it only from `master`. The docs job also uploads the `library-api-reference` artifact.

## Contributing

Please read the [Code of Conduct](CODE_OF_CONDUCT.md) and follow the existing module architecture and conventions when proposing changes. Security issues should be reported according to [SECURITY.md](SECURITY.md).

## License

This project is distributed under the GNU General Public License v3.0. See [LICENSE.md](LICENSE.md) for the complete terms.
