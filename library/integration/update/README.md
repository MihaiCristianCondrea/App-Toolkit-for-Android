# `:library:integration:update` Logic Graph

## Purpose

Encapsulates Google Play in-app update checks and update-flow launches behind a repository contract.

## Owns

- `di.updateModule` binds the Play update repository for the host graph.
- `InAppUpdateRepository`, its Play implementation, and host/result models.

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
    Feature["Host caller, such as the sample's MainViewModel"] -->|check for update| Repo[InAppUpdateRepository]
    Repo --> PreCheck{Host activity available?}
    PreCheck -->|no| Failed[InAppUpdateResult.Failed]
    PreCheck -->|yes| Manager[Play AppUpdateManager]
    Manager --> Info[Async AppUpdateInfo response]
    Info --> PostCheck{Coroutine active and host available?}
    PostCheck -->|no| Failed
    PostCheck -->|yes| Available{Immediate update available or in progress?}
    Available -->|no| Outcome[NotAvailable or NotAllowed]
    Available -->|yes| LaunchCheck{Host available at RESUMED?}
    LaunchCheck -->|no| Failed
    LaunchCheck -->|yes| Launch[Launch Play immediate update flow]
    Launch --> LaunchResult[Started or Failed]
    Failed --> Feature
    Outcome --> Feature
    LaunchResult --> Feature
```

## Architectural decisions

- Update availability and Play flow launch stay behind one repository so the host's UI does not
  import `AppUpdateManager`.
- The host boundary supplies only the lifecycle-capable activity needed by Play; navigation and
  changelog decisions remain with the caller.
- Results are explicit values, allowing callers to distinguish unavailable, not allowed, started,
  and failed outcomes without interpreting SDK callbacks.
- `DefaultInAppUpdateRepository` validates `host.activity.isAvailable` before calling Play Core
  and again when the asynchronous `appUpdateInfo` callback arrives (after checking coroutine
  cancellation), then validates `host.activity.isAvailableAt(Lifecycle.State.RESUMED)` immediately
  before calling `startUpdateFlowForResult`. This covers both new immediate updates and resuming
  `DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS`.
- When the host `Activity` is unavailable at any check point, the repository emits
  `InAppUpdateResult.Failed` and completes the flow without launching Play UI, retrying
  automatically, or substituting another `Activity`.

## Public contracts

- `InAppUpdateRepository`, `InAppUpdateHost`, and `InAppUpdateResult`.

## Internal implementations

- `DefaultInAppUpdateRepository` and Play update-manager interactions.

## Current risks

Update launch still depends on a valid host activity and Google Play availability.
