# `:library:integration:update` Logic Graph

## Purpose

Encapsulates Google Play in-app update checks, update-flow launches, and reusable Compose lifecycle orchestration behind a repository and internal remote data source.

## Owns

- `di.updateModule` binds `InAppUpdateRemoteDataSource` and `InAppUpdateRepository` for the host graph.
- `InAppUpdateRemoteDataSource` and `DefaultInAppUpdateRemoteDataSource` (`data/remote`) for Play Core `AppUpdateManager` communication and immediate update launches.
- `InAppUpdateRepository`, `DefaultInAppUpdateRepository` (`data/repositories`), and `InAppUpdateHost` / `InAppUpdateResult` (`data/models`).
- The `in_app_update` analytics vocabulary in `ui/analytics` (`InAppUpdateAnalytics`, `inAppUpdateEvent`, `logInAppUpdate`), reported only when Play says an update exists.
- Composition-local binding in `ui/compositions/LocalInAppUpdateRepository.kt` (`LocalInAppUpdateRepository`, `ProvideInAppUpdateRepository`, `rememberInAppUpdateRepository`), mirroring `LocalTelemetry`.
- Reusable immediate update orchestration in `ui/effects/InAppUpdateEffect.kt` (`InAppUpdateEffect`, `rememberIsInAppUpdateActiveState`), which owns the `StartIntentSenderForResult` launcher, checks on `ON_RESUME`, recovers interrupted immediate updates, retains session settlement across configuration changes, and reports analytics and diagnostics through `LocalTelemetry`.

## Does not own

- Changelog retrieval or UI, owned by [`:library:feature:changelog`](../../feature/changelog/README.md).
- Host navigation and activity lifecycle beyond the explicit update-host contract.

## Depends on

- [`:library:core:common`](../../core/common/README.md) (`api`) for shared `Activity` availability checks (`Activity.isAvailable`, `Activity.isAvailableAt`) and `Context.findActivity`.
- [`:library:core:telemetry`](../../core/telemetry/README.md) (`api`) for analytics and diagnostic reporting contracts.
- [`:library:core:ui`](../../core/ui/README.md) (`api`) for `LocalTelemetry` and `ActivityLifecycleEffect`.
- `androidx.activity` (`api`) because `InAppUpdateHost` exposes `ActivityResultLauncher` and `IntentSenderRequest`.
- Google Play's app-update library (`implementation`).

## Used by

- `:library:apptoolkit`, which includes `updateModule` in its foundation modules and binds `LocalInAppUpdateRepository` inside `ProvideAppToolkit`.
- `:library:integration:review`, which observes `rememberIsInAppUpdateActiveState()` so automatic reviews do not compete with an active update flow.
- `:sample:app`, which composes `InAppUpdateEffect()` at its root UI boundary.

## Flow chart

```mermaid
flowchart TD
    Root[ProvideAppToolkit / ProvideInAppUpdateRepository] --> Local[LocalInAppUpdateRepository]
    HostUI[Host composition] --> Effect[InAppUpdateEffect]
    Local --> Effect
    Effect -->|ON_RESUME when session unsettled| Active[Mark update flow active in ViewModelStoreOwner session]
    Active --> Repo[DefaultInAppUpdateRepository]
    Repo --> PreCheck{Host activity available?}
    PreCheck -->|no| HostUnavailable[InAppUpdateResult.HostUnavailable]
    PreCheck -->|yes| Remote[DefaultInAppUpdateRemoteDataSource]
    Remote --> Manager[Play AppUpdateManager]
    Manager --> Info[Cancellable AppUpdateInfo query]
    Info --> PostCheck{Coroutine active and host available?}
    PostCheck -->|no| HostUnavailable
    PostCheck -->|yes| Available{Immediate update available or in progress?}
    Available -->|no| Outcome[NotAvailable or NotAllowed]
    Available -->|yes| LaunchCheck{Host available at RESUMED?}
    LaunchCheck -->|no| HostUnavailable
    LaunchCheck -->|yes| Launch[Remote launches immediate update flow]
    Launch --> LaunchResult[Started or Failed]
    HostUnavailable -->|session stays unsettled, flow inactive| Effect
    LaunchResult -->|Started keeps session unsettled and flow active| Effect
    LaunchResult -->|Failed settles session, flow inactive| Effect
    Outcome -->|settles session, flow inactive| Effect
```

## Usage

Wrap the host composition in `ProvideAppToolkit` (from `:library:apptoolkit`) and call `InAppUpdateEffect()` at the root UI boundary:

```kotlin
ProvideAppToolkit {
    AppTheme {
        InAppUpdateEffect()
        InAppReviewEffect()
        ShellHost(graph = graph)
    }
}
```

If `LocalInAppUpdateRepository.current` is null, such as in Compose previews or hosts without the update integration installed, `InAppUpdateEffect` returns without side effects.

## Architectural decisions

- Activity-dependent Play Core update UI orchestration executes at the UI boundary inside `InAppUpdateEffect`. ViewModels do not receive `Activity` references or `ActivityResultLauncher` instances when a lifecycle-bound UI effect can own the operation.
- `InAppUpdateEffect` owns its `ActivityResultContracts.StartIntentSenderForResult()` launcher and checks for updates through `ActivityLifecycleEffect(Lifecycle.Event.ON_RESUME)`. Session settlement and active-flow coordination state live in an internal `ViewModel` scoped to `LocalViewModelStoreOwner.current`, so configuration changes preserve session state without retaining any `Activity` or launcher reference.
- `InAppUpdateResult.Started` and `InAppUpdateResult.HostUnavailable` leave the session unsettled so interrupted immediate updates and temporarily unavailable hosts are checked again on the next resume. `InAppUpdateResult.NotAvailable`, `InAppUpdateResult.NotAllowed`, `InAppUpdateResult.Failed`, and unexpected errors settle the session.
- Obsolete in-flight queries are cancelled on `ON_PAUSE` or disposal, and duplicate overlapping requests are prevented while an active query is running.
- Play Core `AppUpdateManager` creation, `appUpdateInfo` task awaiting, and `startUpdateFlowForResult` calls live behind internal `InAppUpdateRemoteDataSource` (`DefaultInAppUpdateRemoteDataSource`) without introducing wrapper models. `DefaultInAppUpdateRepository` owns activity availability checks, update eligibility, immediate update recovery, and outcome mapping.
- Play Core task listeners cannot be removed, so `DefaultInAppUpdateRemoteDataSource` guards each `appUpdateInfo` query with an `AtomicBoolean` single-resume continuation. Obsolete callbacks arriving after collector cancellation are ignored and cannot initiate an update.
- The host boundary supplies only the lifecycle-capable activity and launcher needed by Play; navigation and changelog decisions remain with the caller.
- Results are explicit values, allowing callers to distinguish unavailable, not allowed, started, host-unavailable, and failed outcomes without interpreting SDK callbacks.
- `DefaultInAppUpdateRepository` validates `host.activity.isAvailable` before calling Play Core and again after the asynchronous `requestUpdateInfo` call returns (after checking coroutine cancellation), then validates `host.activity.isAvailableAt(Lifecycle.State.RESUMED)` immediately before starting or resuming an immediate update flow (`UPDATE_AVAILABLE` and `DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS`).
- When the host `Activity` is unavailable at any check point, the repository emits `InAppUpdateResult.HostUnavailable` and completes the flow without launching Play UI, retrying automatically, or substituting another `Activity`. Genuine Play Core and launch failures emit `InAppUpdateResult.Failed`.

## Public contracts

- `InAppUpdateEffect()` and `rememberIsInAppUpdateActiveState()` (`ui/effects`).
- `LocalInAppUpdateRepository`, `ProvideInAppUpdateRepository`, and `rememberInAppUpdateRepository()` (`ui/compositions`).
- `InAppUpdateRepository`, `InAppUpdateHost`, `InAppUpdateResult`, and `updateModule`.

## Internal implementations

- `InAppUpdateRemoteDataSource` and `DefaultInAppUpdateRemoteDataSource` (`data/remote`): Play Core `AppUpdateManager` queries and immediate update launches with cancellation and duplicate callback protection.
- `DefaultInAppUpdateRepository` (`data/repositories`): activity availability validation, eligibility and recovery coordination, and `InAppUpdateResult` mapping.

## Current risks

Update launch still depends on a valid host activity and Google Play availability.
