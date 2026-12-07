# `:library:core:testing` Logic Graph

## Purpose

Provides reusable JVM test fixtures for toolkit and sample modules without placing test-only APIs
on production runtime classpaths.

## Owns

- `FakePreferencesDataStore`, an in-memory Preferences DataStore for testing the preference data
  sources each module keeps over the shared settings file. Set `readFailure` or `writeFailure` to
  make it fail like a disk error.
- `collectInBackground`, which collects a flow for the rest of a test, as a screen collects a
  ViewModel's state.
- `TestDispatchers`, which maps every `DispatcherProvider` lane to one test dispatcher.
- JUnit 5 extensions for installing standard or unconfined test dispatchers as `Dispatchers.Main`.
- `FakeTelemetryRepository`, which records events, screen views, user properties, breadcrumbs,
  non-fatal reports and collection switches. `startedOperations()` and `failedOperations()` read a
  `LoggedScreenViewModel`'s `vm_op_start` and `vm_op_error` breadcrumbs. It stands in for any of
  the telemetry contracts.

## Does not own

- Test execution configuration and dependency bundles, owned by the `unit-test` convention plugin.
- Feature-specific fakes, fixtures, and assertions, which stay in the module that uses them.
- Production dispatcher or Firebase implementations.

## Depends on

- [`:library:core:common`](../common/README.md) for `DispatcherProvider` and
  `TelemetryRepository`.
- AndroidX DataStore Preferences, for `FakePreferencesDataStore`.
- Coroutine-test and JUnit 5 APIs, exposed because consumers compile against these fixtures.

## Used by

Production modules add this module through `testImplementation`; it is intentionally absent from
`:library:apptoolkit`'s runtime dependencies.

## Flow chart

```mermaid
flowchart LR
    Test[Test class] --> Extension["StandardDispatcherExtension or UnconfinedDispatcherExtension"]
    Extension -->|beforeEach| Main["Dispatchers.Main = test dispatcher"]
    Test --> Dispatchers[TestDispatchers]
    Dispatchers --> Contract[DispatcherProvider]
    Test --> Telemetry[FakeTelemetryRepository]
    Telemetry --> TelemetryContract[TelemetryRepository]
    Extension -->|afterEach| Reset[Dispatchers.resetMain]
```

## Architectural decisions

- Fixtures live in `src/main` because another module cannot consume this module's `src/test`; the
  dependency configuration, not the source-set name, keeps them test-only for callers.
- `FakePreferencesDataStore.updateData` serializes transforms, including suspension, and publishes
  only successful results. Concurrent test writers cannot overwrite each other's updates.
- Standard and unconfined dispatcher extensions are separate to make eager execution an explicit
  per-test choice.
- One dispatcher backs all `DispatcherProvider` properties so virtual-time advancement is
  deterministic across main, IO, and default work.

## Public contracts

- `FakePreferencesDataStore`, `collectInBackground`, `TestDispatchers`,
  `StandardDispatcherExtension`, `UnconfinedDispatcherExtension`, and `FakeTelemetryRepository`.

## Internal implementations

- JUnit lifecycle callbacks that install and reset the main dispatcher.

## Current risks

Forgetting to register an extension leaves code using `Dispatchers.Main` outside the test scheduler.
The extensions reset global state after every test, so custom lifecycle changes must preserve that
cleanup.
