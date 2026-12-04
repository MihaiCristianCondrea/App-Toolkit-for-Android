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

- Google Play's app-update library, exposed as `api`.
- The build file also declares [`:library:core:common`](../../core/common/README.md) as `api`, but
  no source in this module uses it.

## Used by

- `:library:apptoolkit`, which includes `updateModule` in its foundation modules.
- `:sample:app`, whose `MainViewModel` checks for an update with the `InAppUpdateHost` that
  `MainActivity` builds.

## Flow chart

```mermaid
flowchart TD
    Feature["Host caller, such as the sample's MainViewModel"] -->|check for update| Repo[InAppUpdateRepository]
    Repo --> Manager[Play AppUpdateManager]
    Manager --> Info[AppUpdateInfo]
    Info --> Available{Allowed update available?}
    Available -->|no| Result[InAppUpdateResult]
    Available -->|yes| Host[InAppUpdateHost activity boundary]
    Host --> Launch[Launch Play update flow]
    Launch --> Result
    Result --> Feature
```

## Architectural decisions

- Update availability and Play flow launch stay behind one repository so the host's UI does not
  import `AppUpdateManager`.
- The host boundary supplies only the lifecycle-capable activity needed by Play; navigation and
  changelog decisions remain with the caller.
- Results are explicit values, allowing callers to distinguish unavailable, not allowed, started,
  and failed outcomes without interpreting SDK callbacks.

## Public contracts

- `InAppUpdateRepository`, `InAppUpdateHost`, and `InAppUpdateResult`.

## Internal implementations

- `DefaultInAppUpdateRepository` and Play update-manager interactions.

## Current risks

Update launch still depends on a valid host activity and Google Play availability.
