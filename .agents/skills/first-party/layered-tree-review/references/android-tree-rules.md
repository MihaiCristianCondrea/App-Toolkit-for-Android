# Android Project Tree Rules

File, package, module placement and naming only. Behavior belongs to `android-data-layer`, `android-domain-layer` and `android-ui-layer`; do not restate their rules here.

Rules marked **checked** are objective and enforced by App Toolkit's `checkModuleBoundaries`. New responsibility categories below are required by this skill's placement convention, but are not yet enforced automatically by App Toolkit's `checkModuleBoundaries`. Inspect the project's actual architecture and existing contracts before moving files.

## Module structure

A feature module may contain:

```text
feature-name/
├── data/       # optional: a feature served by shared repositories has none
├── domain/     # optional: only when it holds a use case
├── di/         # optional: the module's bindings
├── workers/    # optional: WorkManager workers the module schedules
├── services/   # optional: services, tiles and AppFunctions the system starts
├── receivers/  # optional: broadcast receivers
└── ui/
```

`workers/`, `services/` and `receivers/` hold Android component entry points: classes the system creates and calls, the way it opens a screen. An entry point receives the callback and delegates. It asks the data and domain layers for the work through injected repositories or use cases, publishes the result through its component's own API (a tile's state, a notification, a widget update, a `Result`), and may report what came of it, product analytics included. It holds no business logic, storage, network or database access of its own, and builds no repository or client. Callback plumbing shared by entry points of one kind, such as a base tile service, stays beside them. A class that only wraps a platform API for a repository, such as a WorkManager scheduler or a cleanup engine, is a data source and stays in `data/`. The same rules hold for a Quick Settings tile, a messaging service such as `FirebaseMessagingService`, a WorkManager worker and a broadcast receiver.

A core or integration module uses the same layer packages when it has layers. In App Toolkit, `:library:core:system` holds shared Android system service sources in `data/local/` and their repository contracts and implementations in `data/repositories/`. Keep device models free of host build data and map system data into a presentation value before it enters a state class or composable. A module that only holds a shared vocabulary, such as analytics event names, may keep flat `models/` and `contracts/` packages without a layer above them.

A shared analytics module holds only the vocabulary several features use: common parameter names, the app-wide action event, transport-agnostic helpers. A feature's own events, parameters, builders and GA4 contracts live in that feature's `ui/analytics/`, so the shared module does not grow with every feature. A name in the shared module that only one feature uses moves to that feature. The app's screen identifiers (`TrackedScreen`s) may stay together in one registry there, with a test that keeps their names unique: GA4 screen names share one namespace across the app.

Create a responsibility's package as soon as it has a real file, even if the implementation is small. Do not create empty folders or placeholder code. Resource-only modules need no placeholder Kotlin file.

### Modules with several independent surfaces

A module that holds several independent surfaces of the same kind, such as home screen widgets, groups code by surface first and by layer inside each surface. Infrastructure that every surface relies on goes in `shared/`:

```text
widget/
├── <widget-name>/
│   ├── data/       # optional
│   ├── domain/     # optional: only when it holds a use case
│   ├── di/         # optional
│   ├── receivers/  # optional: the surface's Android entry points
│   └── ui/
└── shared/
    ├── data/       # optional
    ├── domain/     # optional
    └── ui/
```

The layers are permitted, not required: add one when a file has that responsibility, and leave the rest out. A surface owns what only it uses, its data sources, repositories, rendering, state, actions, constants and bindings, even when another surface has a file of the same kind. `shared/` holds only what applies across surfaces or to the whole app, such as a guard around a framework component every surface goes through. Surfaces may depend on `shared/`; `shared/` never depends on a surface, and surfaces never depend on each other. App Toolkit's `:sample:widget` follows this with `appicons/`, `paintchips/` and `shared/`.

### Shipped component names

An Android component's fully qualified class name is part of what a released app has installed, so a package move must not change it. Android binds placed widgets to their provider's component name, launcher shortcuts and other apps' intents to activity names, and Glance stores an action callback's class name in the `PendingIntent`s it has already rendered. Before moving or renaming a receiver, service, activity, provider or persisted callback, check whether a release shipped it. If one did, leave the class at its released name, outside the target package if need be, or keep a minimal entry point at that name that delegates to the moved class, and document why it stays. An activity can keep its name through an `activity-alias`; a receiver, service or callback cannot. A component that has not been released can move freely.

## Package vocabulary

Package names are lowercase plurals from this list. **Checked** for the singular forms and the banned names below.

| Package                   | Holds                                                                    |
|---------------------------|--------------------------------------------------------------------------|
| `data/repositories/`      | repository interfaces and their implementations, side by side            |
| `data/contracts/`         | data-layer contracts shared by independent data responsibilities         |
| `data/models/`            | application models the repositories return                               |
| `data/mappers/`           | mappings shared by several data sources                                  |
| `data/exceptions/`        | the module's own failures                                                |
| `data/local/`             | local data sources: DataStore, Room, files, platform APIs, resources     |
| `data/local/sensors/`     | local sensor access and the detection algorithms that read it            |
| `data/local/models/`      | entities and stored representations                                      |
| `data/local/mappers/`     | entity to application model                                              |
| `data/remote/`            | remote data sources: Ktor, Retrofit, SDK clients                         |
| `data/remote/models/`     | DTOs and wire representations                                            |
| `data/remote/mappers/`    | DTO to application model                                                 |
| `data/local/converters/`  | Room type converters and storage encodings                               |
| `data/remote/converters/` | wire/API encoding and decoding when not a model mapper                   |
| `data/reducers/`          | pure data-owned state transitions                                        |
| `data/transformers/`      | shared data streams and representation combinations                      |
| `data/validators/`        | external data, storage, URL and API response validation                  |
| `data/formatters/`        | data-owned export or serialization text, not UI copy                     |
| `data/adapters/`          | data-layer API or legacy interface bridges                               |
| `data/extensions/`        | data-layer extensions that are not mappers, formatters, etc.             |
| `data/constants/`         | data-layer internal constants and keys                                   |
| `data/migrations/`        | DataStore and Room migrations of stored data                             |
| `domain/usecases/`        | use cases                                                                |
| `domain/models/`          | models only a use case produces, next to that use case                   |
| `domain/mappers/`         | domain to domain mappings                                                |
| `domain/reducers/`        | business-state transitions, when a domain layer already exists           |
| `domain/transformers/`    | domain-owned derivations for use cases                                   |
| `domain/validators/`      | business rules and invariants that use cases share                       |
| `domain/formatters/`      | domain-owned representations, not UI display text                        |
| `domain/adapters/`        | domain boundary adapters only when justified                             |
| `domain/extensions/`      | domain-only extensions supporting use cases                              |
| `domain/constants/`       | business constants belonging to existing use cases                       |
| `di/`                     | Koin, Hilt or provider bindings                                          |
| `di/modules/`             | module values, when `di/` also holds models or constants                 |
| `di/constants/`           | qualifier names and other binding identifiers                            |
| `ui/`                     | screens and ViewModels, flat                                             |
| `ui/contracts/`           | `XEvent` sealed interfaces                                               |
| `ui/states/`              | `XUiState` classes and the status or phase types they hold               |
| `ui/models/`              | render models                                                            |
| `ui/mappers/`             | application model to UI model, failures to UI text                       |
| `ui/reducers/`            | pure `UiState` + action to next `UiState` operations                     |
| `ui/transformers/`        | combined UI streams and derived presentation data                        |
| `ui/validators/`          | input validation, presentation constraints and eligibility rules         |
| `ui/formatters/`          | display-ready dates, sizes, labels, and other UI text                    |
| `ui/adapters/`            | genuine bridges between incompatible UI APIs or interfaces only          |
| `ui/extensions/`          | UI-layer extensions that are not mappers, formatters, etc.               |
| `ui/constants/`           | UI-only constants such as presentation thresholds                        |
| `ui/analytics/`           | feature analytics identifiers and event builders                         |
| `ui/parsers/`             | encoded presentation content to structured UI content                    |
| `ui/navigation/`          | keys and page registration                                               |
| `ui/launchers/`           | opening UI from outside an existing composition, **checked**             |
| `ui/views/`               | child rendering composables                                              |
| `ui/views/screens/`       | reusable screen implementations, such as loading and empty states        |
| `ui/views/slots/`         | injectable or replaceable composable content contracts                   |
| `ui/views/sheets/`        | bottom sheet components and their rendering contracts                    |
| `ui/styles/`              | independent UI style and defaults declarations                           |
| `ui/compositions/`        | Compose `CompositionLocal` bindings (`Local*.kt`) and root providers     |
| `ui/effects/`             | UI side effects and lifecycle operations, such as main-thread posting    |
| `ui/features/<name>/`     | a parent-owned destination or independently stateful surface (see below) |
| `workers/`                | WorkManager workers: entry points that delegate to data or domain        |
| `services/`               | Android service components that delegate, **checked** (`*Service.kt`)    |
| `receivers/`              | broadcast receivers: entry points that delegate to data or domain        |

Never use, **checked**:

| Name                                                                    | Use instead                                                                                                |
|-------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------|
| `presentation`                                                          | `ui`                                                                                                       |
| `datasource`, `datasources`                                             | the data source directly in `data/local` or `data/remote`                                                  |
| `ui/search`                                                             | a `data/local/` settings search data source; the search UI is the settings feature's `ui/features/search/` |
| `base`                                                                  | the shared screen parts of the UI layer                                                                    |
| `helper`, `helpers`, `util`, `utils`                                    | the package named for the declaration's responsibility                                                     |
| `providers`                                                             | the package named for what it holds, such as `ui/views/slots/`; only an Android `ContentProvider` stays    |
| `usecase`, `repository`, `mapper`, `model`, `state`, `view`, `contract` | the plural                                                                                                 |

### Responsibility names

Name packages and files for the responsibility they own. A generic word names a mechanism, so the reader still has to open the file to learn its job. File names follow the package rule: no `XUtils.kt`, `XUtil.kt`, `XHelper.kt` or `XHelpers.kt`, **checked**.

- **`providers/`:** say what is provided. A composable a host or screen can replace is a slot in `ui/views/slots/`, a value a host supplies is a model, and data a host replaces is a data source.
- **`adapters/`:** only a genuine bridge between incompatible APIs or interfaces, such as a callback SDK wrapped for a repository. Code that opens UI is a launcher in `ui/launchers/`, code that reads a sensor is a sensor source in `data/local/sensors/`, and code that posts work to the main thread is a UI effect in `ui/effects/`.
- **`utils/`, `helpers/`:** never, for packages or files.
- **Legitimate terms stay.** Framework terminology (`ContentProvider`, `TileService`, `AppWidgetProvider`), dependency injection and testing contracts such as App Toolkit's `DispatcherProvider`, and private implementation details inside a file keep their names. Do not rename a declaration only because its name contains one of these words when the word describes what it does.

App Toolkit examples: `NoDataAdContent` in `core.ui.views.slots`, `NoDataScreen` and `LoadingScreen` in `core.ui.views.screens`, `IssueReporterSheet` in `core.ui.views.sheets`, `IssueReporterLauncher` in `feature.issuereporter.ui.launchers`, `ShakeDetector` in `feature.issuereporter.data.local.sensors`, and the native ad `mainThreadPoster` in `integration.ads.ui.effects`. The sample keeps its own `BellShakeDetector` beside the bell's sensor data source; two detectors with different gestures stay separate.

Typed configuration a host supplies or overrides is a model: an immutable value bound once (in App Toolkit, a Koin binding loaded after the Toolkit modules), with no I/O, no behaviour and no state. Place it in the `models` package of the layer that reads it, not in a `config` package:

- `data/models/`: values the data layer reads, or several layers read, such as App Toolkit's `core.common.data.models.BuildInfo` (version and debug flag) or `feature.startup.data.models.StartupPermissions`.
- `ui/models/`: values only the UI reads, such as App Toolkit's `core.ui.models.LegalLinks`.

Fixed endpoints, timeouts and cache lifetimes the module owns are constants in `data/constants/`. A function, a mapper or a value the app loads or changes at runtime belongs in its own responsibility's package; data that a source loads stays behind a data source and repository. When a host should replace where values come from, rather than the values, use a data source instead of a bound value.

A data source sits directly in `data/local/` or `data/remote/`. Several data sources for distinct platform sources may each get a subfolder named after the source, such as `data/local/torch/` and `data/local/sensors/`.

## Placement table

Classify by responsibility first and Kotlin syntax second.

| Kind                | Lives in                                                         | Rule                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
|---------------------|------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| DTO                 | `data/remote/models/`                                            | **checked** (`*Dto.kt`)                                                                                                                                                                                                                                                                                                                                                                                                                                                         |
| Entity              | `data/local/models/`                                             |                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 |
| Application model   | `data/models/`                                                   | never `domain/models/` without a use case                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| Repository          | `data/repositories/`                                             | **checked** (`*Repository.kt`), interface and implementation. The checker recognizes direct supertype names ending in `Repository`. It cannot verify that the supertype is an interface. App Toolkit's `TelemetryRepository` is in `core.telemetry.data.repositories` of `:library:core:telemetry`, and its narrow contracts (`AnalyticsReporter`, `DiagnosticsReporter`, `TelemetryCollection`) in `core.telemetry.contracts`: a cross-cutting contract the UI reports through |
| Data source         | `data/local/` or `data/remote/`                                  | no `datasource` package, **checked**; a declaration named `*DataSource` outside them is **checked**. Root settings and settings search rows are local data sources                                                                                                                                                                                                                                                                                                              |
| Use case            | `domain/usecases/`                                               | **checked** (`*UseCase.kt`)                                                                                                                                                                                                                                                                                                                                                                                                                                                     |
| Domain package      | `domain/`                                                        | exists only with a use case, **checked**                                                                                                                                                                                                                                                                                                                                                                                                                                        |
| Mapper              | `mappers/` next to the boundary                                  | see the mapper table                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| Reducer             | `ui/reducers/`, `data/reducers/`, or existing `domain/reducers/` | independently defined pure state transition                                                                                                                                                                                                                                                                                                                                                                                                                                     |
| Transformer         | owning layer's `transformers/`                                   | separate any transformation responsibility; size is irrelevant                                                                                                                                                                                                                                                                                                                                                                                                                  |
| Validator           | owning layer's `validators/`                                     | classify by what the rule protects, never `extensions/`; see [Validators](#validators)                                                                                                                                                                                                                                                                                                                                                                                          |
| Formatter           | `ui/formatters/` for display text                                | data/domain only when the text is their own contract                                                                                                                                                                                                                                                                                                                                                                                                                            |
| Converter           | `data/local/converters/` or `data/remote/converters/`            | persistence/API encoding, not DTO-to-model mapping                                                                                                                                                                                                                                                                                                                                                                                                                              |
| Adapter             | owning layer's `adapters/`                                       | bridges genuinely incompatible APIs or contracts                                                                                                                                                                                                                                                                                                                                                                                                                                |
| Layer extension     | owning layer's `extensions/`                                     | separate every extension that owns this responsibility                                                                                                                                                                                                                                                                                                                                                                                                                          |
| Layer constant      | owning layer's `constants/`                                      | shared layer-owned constants by concern                                                                                                                                                                                                                                                                                                                                                                                                                                         |
| UI model            | `ui/models/`                                                     |                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 |
| UI state            | `ui/states/`                                                     | **checked** (`*UiState.kt`)                                                                                                                                                                                                                                                                                                                                                                                                                                                     |
| Event               | `ui/contracts/`                                                  |                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 |
| ViewModel           | `ui/`, or `ui/features/<name>/`                                  | **checked** (`*ViewModel.kt` directly in `ui` or in `ui/features/<name>`; never a `viewmodels` package)                                                                                                                                                                                                                                                                                                                                                                         |
| Screen              | `ui/`, with its content in one file                              | see `app-toolkit` for Toolkit screen contracts                                                                                                                                                                                                                                                                                                                                                                                                                                  |
| Child rendering     | `ui/views/`                                                      | named list, section, card, row, control or other child composable                                                                                                                                                                                                                                                                                                                                                                                                               |
| Reusable screen     | `ui/views/screens/`                                              | a screen implementation other screens draw, such as a loading or empty state                                                                                                                                                                                                                                                                                                                                                                                                    |
| Slot                | `ui/views/slots/`                                                | a replaceable or injected composable content contract                                                                                                                                                                                                                                                                                                                                                                                                                           |
| Sheet               | `ui/views/sheets/`                                               | a bottom sheet component and its rendering contract                                                                                                                                                                                                                                                                                                                                                                                                                             |
| Launcher            | `ui/launchers/`                                                  | **checked** (`*Launcher.kt`); opens UI from outside an existing composition                                                                                                                                                                                                                                                                                                                                                                                                     |
| Sensor source       | `data/local/sensors/`                                            | sensor registration and the detection algorithm that reads it                                                                                                                                                                                                                                                                                                                                                                                                                   |
| Style or effect     | `ui/styles/` or `ui/effects/`                                    | dedicated file named after the style or effect                                                                                                                                                                                                                                                                                                                                                                                                                                  |
| CompositionLocal    | `ui/compositions/`                                               | **checked** (`Local*.kt` declaring a top-level `val Local*` initialized via `compositionLocalOf`, `staticCompositionLocalOf`, or `compositionLocalWithComputedDefaultOf`, and no placed type declarations such as `Repository`, `DataSource`, `UseCase`, `ViewModel`, `UiState`, `Dto`, `Launcher`, or `Service`)                                                                                                                                                               |
| Preview             | sibling `XPreview.kt`                                            | name the file after the destination or view that owns the preview                                                                                                                                                                                                                                                                                                                                                                                                               |
| DI bindings         | `di/`                                                            | a `val xModule: Module`. The checker flags non-deprecated functions in `di` that lack a receiver or parameters and explicitly spell the return type `Module`.                                                                                                                                                                                                                                                                                                                   |
| Worker              | `workers/`                                                       | an entry point that delegates to repositories or use cases; may report analytics on its outcome                                                                                                                                                                                                                                                                                                                                                                                 |
| Service or receiver | `services/` or `receivers/`                                      | an entry point that delegates to repositories or use cases; may report analytics on its outcome. **checked** (`*Service.kt` in `services/`)                                                                                                                                                                                                                                                                                                                                     |
| Feature resources   | the feature's `src/main/res`                                     | shared modules only for genuinely shared text                                                                                                                                                                                                                                                                                                                                                                                                                                   |

A destination file named `XScreen.kt` contains the entry point and its `XScreenContent`. Use the same pairing for dialog and sheet entry points and their content. Move named child rendering composables into `ui/views/` even when they are private, short or called once. A private implementation helper can stay with its component when it only serves that component and owns no independent responsibility. Keep one-off effects such as a `LaunchedEffect` at their use site. Give independent effects their own files in `ui/effects/`. Subfolders of `ui/views/`, such as `dialogs/` or `lists/`, group child renderers by kind and do not hold effects.

## Mappers

Place a mapper by the boundary it crosses:

```text
data/remote/mappers/   DTO to application model
data/local/mappers/    entity or stored form to application model, and back
data/mappers/          mappings shared by several data sources
domain/mappers/        domain to domain
ui/mappers/            application or domain model to UI model, failures to UI text
```

Name a mapper after the type it returns, never after a layer. **Checked**: `toDomain()`, `toModel()`, `toData()`, `toUi()`, `toEntity()` and `toDto()` are rejected.

```kotlin
internal fun ArticleDto.toArticle(): Article
internal fun Iterable<ArticleDto>.toArticles(): List<Article>
internal fun Article.toArticleUiModel(): ArticleUiModel
internal fun Article.toArticleEntity(): ArticleEntity
```

A mapper is deterministic. It does not perform I/O, read preferences, or silently drop a field the destination requires. Keep mappers `internal` unless another module needs them.

## Reducers, transformations, validators and related responsibilities

The category describes the **operation's contract**, not whether it is a Kotlin extension, function, class, or Flow operator. Use only the category that clarifies actual ownership.

| Kind                  | Responsibility                                                               | Example                                          | Preferred package                                                                                                     |
|-----------------------|------------------------------------------------------------------------------|--------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------|
| Reducer               | Calculates next state from current state and an action, without side effects | `reduce(state, action)`                          | `ui/reducers/` for UI state; data/domain equivalent only if it owns the state                                         |
| Mapper                | Maps one model across a representation boundary                              | `ArticleDto.toArticle()`                         | the boundary's `mappers/` (see above)                                                                                 |
| Extension             | Adds useful operations to a type; placement follows the operation's meaning  | `Context.isDarkMode()`                           | `ui/extensions/` if UI-only, otherwise owning layer's `extensions/`                                                   |
| Parser                | Reads encoded content into a structured form                                 | `MarkdownReleaseParser.parse(markdown)`          | `ui/parsers/` when the result is presentation-owned; otherwise the data source owns the format                        |
| Transformer           | Derives or combines information into a representation or stream              | combining `Flow<Article>` streams for a UI model | owning layer's `transformers/`                                                                                        |
| Validator             | Checks a rule and returns an outcome, a violation, a sanitized value or null | `String.isValidPackageName()`                    | `data/validators/`, `domain/validators/` or `ui/validators/` by what the rule protects; see [Validators](#validators) |
| Formatter             | Produces display-ready text                                                  | `date.formatForDisplay()`                        | `ui/formatters/` for user-visible formatting                                                                          |
| Converter             | Encodes/decodes storage or wire representations                              | Room `@TypeConverter`                            | `data/local/converters/`; `data/remote/converters/` for wire formats                                                  |
| Adapter               | Bridges incompatible APIs or interfaces                                      | `LegacyApiAdapter`                               | `data/adapters/` for data integrations; another layer only if it owns the bridge                                      |
| Use case / interactor | Encapsulates a meaningful, reusable business operation                       | `GetArticlesUseCase`                             | `domain/usecases/` only when the optional domain layer is warranted                                                   |

- **Reducers:** a UI reducer computes the next `UiState` from state and action without performing repository calls, navigation, GA4 logging, or persistence. The ViewModel or appropriate effect owner handles side effects. Always place a reducer in its own `reducers/` file, including a short reducer with a distinct contract. A local `setState { copy(...) }` or `MutableStateFlow.update { it.copy(...) }` does not require a reducer.
- **Transformers:** classify the operation by responsibility, not syntax. Place a named transformation with its own contract in `transformers/`. Keep a local Flow composition with its caller when it only assembles that operation's inputs. A DTO-to-model mapping inside a Flow still belongs to `mappers/`. Do not mix transformation and reduction responsibilities in one file. Normalizing or decoding a value for the layer's own use, such as localized number input before `toBigDecimalOrNull()` or a Base64 host token, is a transformation in that layer's `transformers/`. It is not a reason for a new `parsers/` or `converters/` package: `ui/parsers/` reads encoded presentation content into structures, and converters stay storage or wire encodings under `data/local/converters/` or `data/remote/converters/`. Do not add a package whenever a declaration could technically fit a new category; extend the established one.
- **Validators:** see [Validators](#validators) below.
- **Formatters vs converters:** user-facing dates/sizes are UI formatters. `@TypeConverter` and wire encoding belong in data. Do not label unit-conversion business logic a Room converter.
- **Adapters:** bridge an actual API mismatch, not a routine model transformation. Do not wrap an existing compatible interface without a reason. See [Responsibility names](#responsibility-names) for what an adapter is not.

**Mandatory placement:** a distinct responsibility belongs in a descriptively named file in its owning package. Size and reuse are not exemptions from placement. Use a separate operation when there is an independent responsibility to name. A file may contain private implementation details of its own responsibility, but cannot also own a distinct reducer, mapper, validator, formatter, converter, transformer, adapter, or extension responsibility. Do not create catch-all `Utils.kt`, `Extensions.kt`, or `Reducers.kt` files. Do not create artificial operations merely to populate these folders.

For example, `CatalogItemDto.toCatalogItem()` crosses the wire-to-application boundary and belongs in `data/remote/mappers/` even if the body is short. A local query update in `setState { copy(...) }` stays in the ViewModel. A named operation that derives matching rows is a transformer if it has an independent contract. Checking whether a query is valid is validation, formatting a result label is formatting, and extension syntax changes none of those responsibilities.

### Validators

A validator checks a rule and reports the outcome: a `Boolean`, a violation or result type, the sanitized value or `null`, or a typed failure it throws. Classify it by the rule it protects, not by its syntax. `String.isValidPackageName()` is a validator even though it is an extension, so it belongs in `validators/`, not `extensions/`.

| Package              | Rules it holds                                                                                             | App Toolkit examples                                                                                                                                                           |
|----------------------|------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `data/validators/`   | external data, storage, URLs and API responses: formats and limits that the source or the platform defines | `sanitizeUrlOrNull` in `core.common`, `isValidPackageName` in `core.system`, the GA4 name rules in `integration.firebase`, `HttpResponse.requireSuccess` in the sample catalog |
| `domain/validators/` | business rules and invariants that several use cases share                                                 | none yet                                                                                                                                                                       |
| `ui/validators/`     | input validation, presentation constraints and eligibility rules                                           | `isAmoledAllowed` in `core.ui`, `randomNumberRangeOrNull` in the sample's random number tool                                                                                   |

- **Keep validators pure.** A validator reads its inputs and returns its outcome, or throws it as a typed failure. It does not update state, log or perform I/O: the ViewModel, repository or data source that calls it does that with the outcome. A private `validateRange()` that parses inputs and calls `setState` becomes a pure validator plus a short private function in the ViewModel that applies its result.
- **No domain layer for validation alone.** Without a use case, input rules go to `ui/validators/` and source rules to `data/validators/`. A validation use case that runs meaningful rules, such as `ValidateIssueReportUseCase` in `:library:feature:issuereporter`, stays in `domain/usecases/`. Add `domain/validators/` only when use cases share a rule.
- **Extract rules, not expressions.** A named declaration whose job is to check a rule is a validator, even when it is private, short or has one caller. An inline guard such as `if (input.length > 20) return`, or a computed property that reads only its own state class, such as `val valid: Boolean get() = choices.size in 2..12` on a `UiState`, stays where it is. Do not add a validator to wrap one comparison.
- **Not every Boolean is a validator.** Platform and capability queries (`Context.hasPlayStore()`, `AppWidgetManager.isRequestPinAppWidgetSupported`), lifecycle and state queries (`Activity.isAvailable`), default policies (`BuildInfo.grantsUnsetConsent`) and date classifications (`LocalDate.isChristmasSeason`) answer a question about the world rather than check a value against a rule. They stay in `extensions/` or with their owner.
- **Name and file.** Put a validator in `XValidator.kt`, named for the rule or the value it checks, such as `PackageNameValidator.kt` or `AnalyticsNameValidator.kt`. Name functions `isValidX()`, `xOrNull()` for a sanitizing check, or `requireX()` for one that throws. Keep them `internal` unless another module calls them, and keep the constants they read in the layer's `constants/`.

## Extensions and constants

- Classify an extension by what it does, not its `Receiver.method()` syntax. An extension that converts representations is a mapper; one that produces display text is a formatter; one that performs a state transition is a reducer. Use those packages instead of `extensions/`.
- An extension that checks a value against a rule is a validator and goes to `validators/`. One that queries the platform or a state, such as `Context.hasPlayStore()`, stays an extension.
- Every extension whose responsibility is not already classified as a mapper, formatter, reducer, validator, or other category gets its own descriptive file in `data/extensions/`, `domain/extensions/` (when domain exists), or `ui/extensions/`. This applies even if it has one caller. More specialized source ownership can justify a narrower package.
- When an operation crosses layers, first identify its owner. Platform queries and source transformations belong to data. Display formatting and effects belong to UI. Navigation, telemetry, startup, and dispatcher contracts belong to their existing responsibility packages. Put a genuinely shared operation in a core module only when independent modules need it.
### Single-use values

Write dimensions at the call site, however often they appear. For example, use `Modifier.widthIn(max = 640.dp)` directly. A `dp` or `sp` size is never a constant, and a one-line shape or size never gets a name first. Explain a value that needs context in the KDoc of the declaration that uses it. Do not add a `Defaults` object that only wraps sizes or shapes. The rule covers declarations made for one use. It does not replace an existing theme token, such as `MaterialTheme.spacing.large`, or a pre-built spacer with a literal: reuse those where their role fits.

Keep named values for shared contracts, stable identifiers, public configuration, algorithms, gestures, physics and simulations. Every named constant goes in an `internal object` in an `XConstants.kt` file in the owning layer's `constants/` package, even when one class reads it. This includes the tuning values of an algorithm, gesture or simulation, saved state keys, log tags and patterns. Do not leave one in a companion object or at the top of the file that reads it. When multiple layers use the same value, keep it with its owning contract or operation and preserve the dependency direction.

Values that describe an SDK, the platform or another integration go in the owning layer's `constants/` package, in an `internal object` in an `XConstants.kt` file named for the responsibility, such as `AdLoadErrorConstants` or `TestLabConstants`. This applies even when one class reads the value. It covers:

- named SDK and platform identifiers: error code names, intent extras, system setting names, package and class names;
- lifecycle durations: ad lifetimes, expiry windows, timeouts, cache lifetimes;
- integration configuration: SDK collection limits and eligibility thresholds.

Do not leave them in a companion object, a private top-level value or the implementation class. The value belongs to the external system, not to the class that reads it, and reviewers look for it in `constants/`. The single-use rule above covers presentation values such as dimensions; it never makes one of these a call-site literal. Keep each constant `internal` unless a host needs it, and avoid catch-all files such as `Constants.kt` or `AdsConstants.kt` that mix responsibilities.

Keep each DataStore filename and typed preference key in its owning module's data layer, in `data/constants/` or beside its source. Share a definition when a source and its migration use the same key. UI and domain code use semantic values and repository contracts. App Toolkit checks imports of storage keys and values in UI and domain packages.

Shared blend fractions or other algorithm inputs belong in their owning layer's constants. A color-to-color transformation, such as darkening a color, belongs in a transformer (`ui/transformers/`); a mapper converts one type to another, such as a palette id to its palette. A reducer takes previous state and an action and returns new state.

Keep ViewModel operation names in `ui/constants/`, GA4 names and builders in `ui/analytics/` or their shared contract, navigation keys in navigation, and public product IDs in their owning module. Do not move a stable identifier only to centralize it.

## Canonical feature structure

This tree shows available responsibilities. Use the placement table for specialized packages such as `data/remote/models/` and `data/remote/mappers/`. Add a package when its first file needs it.

```text
feature/
├── data/
│   ├── constants/
│   ├── contracts/
│   ├── exceptions/
│   ├── local/
│   │   └── sensors/
│   ├── remote/
│   ├── models/
│   ├── mappers/
│   ├── transformers/
│   ├── repositories/
│   ├── validators/
│   └── extensions/
├── domain/
│   ├── models/
│   ├── usecases/
│   └── validators/
├── di/
│   └── XModule.kt
├── services/
└── ui/
    ├── XScreen.kt
    ├── XScreenPreview.kt
    ├── XViewModel.kt
    ├── analytics/
    ├── constants/
    ├── contracts/
    ├── effects/
    ├── extensions/
    ├── features/
    ├── formatters/
    ├── launchers/
    ├── mappers/
    ├── models/
    ├── navigation/
    ├── parsers/
    ├── reducers/
    ├── states/
    ├── transformers/
    ├── validators/
    └── views/
        ├── screens/
        ├── sheets/
        └── slots/
```

## Kotlin declaration defaults

| Responsibility               | Filename                                  | Declaration                                            |
|------------------------------|-------------------------------------------|--------------------------------------------------------|
| Screen and stateless content | `XScreen.kt`                              | Composable functions                                   |
| Preview                      | `XScreenPreview.kt` or `XViewPreview.kt`  | Private composable functions                           |
| ViewModel                    | `XViewModel.kt`                           | Class                                                  |
| UI state                     | `XUiState.kt`                             | Immutable data class                                   |
| Events                       | `XEvent.kt`                               | Sealed interface                                       |
| Shared constants             | `XConstants.kt`                           | Related values with shared ownership                   |
| Operation names              | `XOperationNames.kt`                      | Object with stable operation identifiers               |
| Log tags                     | `XLogTags.kt`                             | Object with named log tag constants                    |
| Preference analytics keys    | `XPreferenceKeys.kt`                      | Object in `ui/analytics/`                              |
| Repository                   | `XRepository.kt`                          | Interface                                              |
| Repository implementation    | `DefaultXRepository.kt`                   | Class                                                  |
| Mapper                       | `XMappers.kt`                             | Functions                                              |
| Reducer                      | `XReducer.kt`                             | Pure functions                                         |
| Transformer                  | `XTransformer.kt`                         | Functions                                              |
| Formatter                    | `XFormatter.kt`                           | Functions                                              |
| Parser                       | `XParser.kt`                              | Functions or a stateful class when parsing needs state |
| Validator                    | `XValidator.kt`                           | Pure functions returning a validation outcome          |
| Launcher                     | `XLauncher.kt`                            | Object or class that opens the UI from an `Activity`   |
| Slot                         | `XContent.kt`                             | `fun interface` with one composable member             |
| Sensor detector              | `XDetector.kt`                            | Class owning registration and the detection algorithm  |
| Settings search rows         | `data/local/XSettingsSearchDataSource.kt` | Class implementing `SettingsSearchDataSource`          |
| Navigation registration      | `XNavigation.kt`                          | Graph builder extension functions                      |
| DI                           | `XModule.kt`                              | Typed module property                                  |
| Use case                     | `XUseCase.kt`                             | Class                                                  |

These defaults apply unless the responsibility requires a different declaration. Group related constants in a named object. Keep independent mappers, formatters and extensions as functions.

## Naming

- For Compose previews, place the preview in a sibling file named after the composable followed by `Preview.kt`. For example, `ui/CatalogScreenPreview.kt` sits beside `ui/CatalogScreen.kt`, and `ui/views/CatalogRowPreview.kt` sits beside `ui/views/CatalogRow.kt`. The preview normally renders the stateless content.
- Keep a feature's endpoint configuration in its owning data package, and feature-specific extensions in the layer that uses them. Put shared declarations with the contract or operation that owns them. Use names that identify what the values or functions do.

- Give each independent class, interface, object, property, function or composable a file named after it or the responsibility it owns. Keep overloads and closely related declarations that implement one contract together. Give defaults their own file when other components consume them independently. Apply the placement table to private declarations as well.
- An interface and its implementation are two files side by side. Name the implementation after how it differs, such as `OfflineFirstNewsRepository` or `AndroidTorchDataSource`, or `Default` when nothing differs.
- Data sources are named `<Thing><Local|Remote>DataSource`, or after the platform source they wrap.
- Screens, ViewModels, states and events follow `android-ui-layer`: `XScreen`, `XViewModel`, `XUiState`, `XEvent`.
- Use descriptive responsibility names for each file from the start, such as `ArticleUiReducer.kt`, `DateDisplayFormatter.kt`, `EmailValidator.kt`, or `RoomConverters.kt`. Do not combine unrelated responsibilities in a generic `Extensions.kt` file. These file-placement conventions are not yet automatically enforced by `checkModuleBoundaries`.

## Nested UI features

Prefer a standalone feature module when the functionality is reusable, is a distinct product capability, has or could have its own navigation destination, owns data or integrations beyond its parent, or would remain meaningful without the parent screen.

Use `ui/features/<name>/` only when all of these are true:

1. The parent feature exclusively owns the UI.
2. It is a registered destination or has its own ViewModel, lifecycle, or equivalent state holder.
3. It is not useful enough to justify a standalone module.
4. A separate module would add dependency or module overhead for nothing.

App Toolkit's settings search is one such subfeature: `ui/features/search/` in `:library:feature:settings` holds the search index, its mappers, models and text transformer. The index is its own state holder, built on the first search and rebuilt when the locale changes, although `SettingsViewModel` drives it. The rows it searches come from data sources, not from the search UI.

Keep a nested destination's entry point and screen content in the same file. Put its destination-only analytics in its own `analytics/` package and its child composables in `views/`. Stateful UI driven by the main screen's ViewModel stays in the main `ui/` structure. Size or visual complexity alone never justifies `ui/features/`.

## Placement decision

1. Is it reusable or independently meaningful? Prefer a dedicated feature or core module.
2. Which layer owns its responsibility? Use the placement table.
3. Is it a mapper, reducer, transformer, validator, formatter, converter, adapter, extension, or layer-owned constant with independent ownership? Apply its package and file rule. Keep local implementation details with their owner.
4. Is it a parent-owned destination or independently stateful surface? `ui/features/<name>/` may fit.
5. Is ownership still unclear? Leave it in place and defer to the relevant architecture skill.

## Review

List all top-level declarations in every reviewed file, including private declarations. Check the placement and ownership of each one. Report the file, declaration, rule and smallest fix.

1. Multiple independent responsibilities in one file, or a declaration in the wrong package or module.
2. Screen children in the entry-point file or outside `ui/views/`.
3. Preview declarations outside their dedicated `*Preview.kt` files.
4. Named `dp` or `sp` sizes, named one-line shapes and `Defaults` objects that only wrap them, or the reverse: a constant in an implementation class, its companion object or a top-level value outside `constants/`.
5. A `domain/` package without a use case or packages outside the vocabulary.
6. Mappers away from their boundary, reducers that mix state transitions with I/O, and misplaced transformers, validators, formatters or converters. A rule check in `extensions/`, a validator that updates state or performs I/O, or a `domain/` package that exists only to validate.
7. Extensions, log tags or shared constants outside their owning responsibility. A generic package or file name (`providers`, `utils`, `helpers`, `*Utils.kt`), or an `adapters/` package that holds launchers, sensor sources or effects.
8. Implementation types that leak across modules or nested features that warrant their own module.
9. Folders with no real responsibility.
10. A moved or renamed Android component, or persisted callback class, whose released name is no longer registered.

Prefer moving or renaming over rewriting behavior. Do not exempt a misplaced responsibility because it is small, private, or currently has one caller. A move of a published package is a breaking change: record it in the project's migration notes.

## Data access and shared telemetry

Place `XRepository` beside `DefaultXRepository` in `data/repositories`. Reserve descriptive prefixes for genuine alternatives such as `NoOp` or test fakes. A repository exposes application operations and owns coordination, consistency and caching. Extract platform calls, persistence formats and client access into injected sources. Reuse an existing source when it already owns the operation.

- Use `data/local` for Android services, DataStore, databases and filesystem access.
- Use `data/remote` for external services and their SDK clients.
- Use `data/shared` only for implementation shared by independent sources, such as a mutation lock shared by deletion and restoration. Keep models, constants, transformations and validators in their own packages.

Use `:core:telemetry` for shared reporting contracts and on-device learning. Keep feature ranking, recommendation policy and scheduling with the features. Product event builders belong in UI analytics. Keep reporting SDKs out of local learning.
