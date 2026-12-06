# Architecture and placement

The reusable Toolkit is organized into core, features, integrations, navigation, shell, and the
host-facing assembly module. The sample is a host with its own composition root. A consumer or standalone app
can use the same ownership model with fewer modules. Apply dependency boundaries to the modules
it already has.

- Core owns shared infrastructure and contracts. Core, integrations, navigation and shell stay
  independent of concrete Toolkit features and the assembled Toolkit module.
- `:library:core:system` owns shared Android device information, installed packages, package
  metadata, clipboard access, and installed app launching. Features and hosts depend on system,
  which depends on common. Common must never depend on system. Host build configuration stays in
  common, and feature-specific metadata stays with its feature.
- Features own their screens and feature behavior. Keep sibling features independent. Use shared
  route keys for navigation and an existing shared contract for cross-feature capabilities. The
  assembly layer connects the implementations.
- A feature may depend explicitly on a shared feature capability, a feature whose contracts other
  features implement. In App Toolkit, `:library:feature:settings` is one: a settings page binds
  its searchable rows as a `SettingsSearchDataSource` in `data/local/`. Depend on a capability
  only from sources that use it. A capability depends on no feature, so no cycle forms.
  `checkModuleBoundaries` enforces both rules and flags a capability dependency no source uses.
- The app module assembles the consumer's dependencies, graph and host providers. Reusable Toolkit
  code stays independent of sample and product code. Give each Kotlin package one module owner.

Start with the [canonical feature template](feature-template.md). The tree and declaration
tables in `layered-tree-review` define the available responsibilities. Create only packages and
files the feature uses.

Keep a feature's primary screen and ViewModel under `ui/`. Place events in `ui/contracts/`,
state in `ui/states/` and screen-specific models in `ui/models/`. Apply the
[placement rules](../../layered-tree-review/references/android-tree-rules.md#placement-table)
to child composables and presentation helpers. Use `ui/features/<name>/` for a distinct
parent-owned destination or independently stateful surface. Local state copies stay with the
operation. Stable operation names belong under `ui/constants/` and GA4 contracts under
`ui/analytics/`.

Repositories are the data layer entry points. Put repositories in `data/repositories/`, actual
local or remote sources in `data/local/` or `data/remote/`, and data models in `data/models/`
when the feature has no domain layer. Add `domain/usecases/` for meaningful business logic,
coordination or reuse. A ViewModel can call a repository directly. A forwarding use case or a
reducer that just wraps a state copy adds indirection.

Data APIs must be main-safe. The owner of a blocking call switches only that work to the
appropriate injected dispatcher. Suspend DataStore, Room and network calls that are already
main-safe need no switch. Keep product analytics in UI or at the relevant product boundary.
Repositories use diagnostics for operational failures. Put shared Android service reads in system
local data sources and give features a repository contract. The ViewModel or a presentation mapper
turns the returned values into UI models before exposing them through state or composable inputs.
Launch intents are resolved by the installed-app repository and started at the UI boundary.

## Example: a genuinely new feature

Suppose the app needs a catalog absent from the host and the resolved Toolkit API. Use
`android-ui-layer` for the screen contract and `android-data-layer` for fetching. Read the
placement reference before drafting files. A typical remote catalog has `ui/CatalogViewModel.kt`,
`ui/contracts/CatalogEvent.kt`, `ui/states/CatalogUiState.kt` and a repository under
`data/repositories/`. Put wire DTOs and DTO-to-model mapping under `data/remote/` in their
designated packages. The ViewModel can call the repository directly unless a domain operation
adds meaningful policy or coordinates distinct data sources through repositories. Plan tests for
load, failure and recovery with the project's existing tooling.

For new Toolkit destinations, use screen names for graph registration and keys, such as
`ShellGraphBuilder.catalogScreen()` and `CatalogScreen : AppToolkitNavKey`. Keep reusable
Toolkit keys in the navigation module and feature graph registration in the feature's
`ui/navigation/`. The key and composable can share a name in their respective packages; Kotlin
resolves `pageIfAbsent<CatalogScreen>` to the key and `CatalogScreen()` to the composable, so both
imports sit together without an alias. Consumers define their own keys using the contract their
graph supports. Preserve existing public or serialized names unless a migration is in scope.
