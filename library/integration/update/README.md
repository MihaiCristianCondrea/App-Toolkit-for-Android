# `:library:integration:update` Logic Graph

## Purpose

Encapsulates Google Play in-app update checks and update-flow launches behind a repository and
internal remote data source.

## Owns

- `di.updateModule` binds `InAppUpdateRemoteDataSource` and `InAppUpdateRepository` for the host
  graph.
- `InAppUpdateRemoteDataSource` and `DefaultInAppUpdateRemoteDataSource` (`data/remote`) for Play
  Core `AppUpdateManager` communication and immediate update launches.
- `InAppUpdateRepository`, `DefaultInAppUpdateRepository` (`data/repositories`), and
  `InAppUpdateHost` / `InAppUpdateResult` (`data/models`).
- The `in_app_update` analytics vocabulary in `ui/analytics` (`InAppUpdateAnalytics`,
  `inAppUpdateEvent`, `logInAppUpdate`), reported only when Play says an update exists.

## Does not own

- Changelog retrieval or UI, owned by [`:library:feature:changelog`](../../feature/changelog/README.md).
- Host navigation and activity lifecycle beyond the explicit update-host contract.

## Depends on

- [`:library:core:common`](../../core/common/README.md) (`api`) for shared `Activity`
  availability checks (`Activity.isAvailable`, `Activity.isAvailableAt`).
- `androidx.activity` (`api`) because `InAppUpdateHost` exposes `ActivityResultLauncher` and
  `IntentSenderRequest`.
- Google Play's app-update library (`implementation`).

## Used by

- `:library:apptoolkit`, which includes `updateModule` in its foundation modules.
- `:sample:app`, whose `MainViewModel` checks for an update with the `InAppUpdateHost` that
  `MainActivity` builds.

## Flow chart

```mermaid
flowchart TD
    Feature["Host caller, such as the sample's MainViewModel"] -->|check for update| Repo[DefaultInAppUpdateRepository]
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
    HostUnavailable --> Feature
    Outcome --> Feature
    LaunchResult --> Feature
```

## Architectural decisions

- Play Core `AppUpdateManager` creation, `appUpdateInfo` task awaiting, and
  `startUpdateFlowForResult` calls live behind internal `InAppUpdateRemoteDataSource`
  (`DefaultInAppUpdateRemoteDataSource`) without introducing wrapper models.
  `DefaultInAppUpdateRepository` owns activity availability checks, update eligibility, immediate
  update recovery, and outcome mapping.
- Play Core task listeners cannot be removed, so `DefaultInAppUpdateRemoteDataSource` guards each
  `appUpdateInfo` query with an `AtomicBoolean` single-resume continuation. Obsolete callbacks
  arriving after collector cancellation are ignored and cannot initiate an update.
- The host boundary supplies only the lifecycle-capable activity and launcher needed by Play;
  navigation and changelog decisions remain with the caller.
- Results are explicit values, allowing callers to distinguish unavailable, not allowed, started,
  host-unavailable, and failed outcomes without interpreting SDK callbacks.
- `DefaultInAppUpdateRepository` validates `host.activity.isAvailable` before calling Play Core
  and again after the asynchronous `requestUpdateInfo` call returns (after checking coroutine
  cancellation), then validates `host.activity.isAvailableAt(Lifecycle.State.RESUMED)` immediately
  before starting or resuming an immediate update flow (`UPDATE_AVAILABLE` and
  `DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS`).
- When the host `Activity` is unavailable at any check point, the repository emits
  `InAppUpdateResult.HostUnavailable` and completes the flow without launching Play UI, retrying
  automatically, or substituting another `Activity`. Genuine Play Core and launch failures emit
  `InAppUpdateResult.Failed`. Callers can leave `HostUnavailable` unsettled so the next normal
  activity resume checks again.

## Public contracts

- `InAppUpdateRepository`, `InAppUpdateHost`, `InAppUpdateResult`, and `updateModule`.

## Internal implementations

- `InAppUpdateRemoteDataSource` and `DefaultInAppUpdateRemoteDataSource` (`data/remote`): Play
  Core `AppUpdateManager` queries and immediate update launches with cancellation and duplicate
  callback protection.
- `DefaultInAppUpdateRepository` (`data/repositories`): activity availability validation,
  eligibility and recovery coordination, and `InAppUpdateResult` mapping.

## Current risks

Update launch still depends on a valid host activity and Google Play availability.
