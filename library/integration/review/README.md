# `:library:integration:review` Logic Graph

## Purpose

Encapsulates Google Play in-app review eligibility, prompting, persisted request throttling, and reusable Compose lifecycle orchestration.

## Owns

- Play Review SDK communication, availability preparation, single-use `ReviewInfo` handoff, activity availability validation, and main-thread flow launches in `ReviewRemoteDataSource` and `DefaultReviewRemoteDataSource` (`data/remote`).
- Persisted session count and prompt-history storage in `ReviewPreferencesDataSource` and `DefaultReviewPreferencesDataSource` (`data/local`).
- Coordination of persisted preferences, serialized automatic/forced requests, and remote review calls in `ReviewRepository` and `DefaultReviewRepository` (`data/repositories`).
- Normal and forced in-app review use cases (`RequestInAppReviewUseCase`, `ForceInAppReviewUseCase`) and domain models (`ReviewHost`, `ReviewOutcome`). The normal prompt waits for `ReviewEligibilityConstants.MIN_SESSIONS_FOR_REVIEW` sessions (`domain/constants`).
- The `in_app_review` analytics vocabulary in `ui/analytics` (`InAppReviewAnalytics`, `inAppReviewEvent`, `logInAppReview`): which trigger asked and how Play answered. An automatic request that was not eligible is not reported.
- Composition-local binding in `ui/compositions/LocalRequestInAppReview.kt` (`LocalRequestInAppReview`, `rememberRequestInAppReview`), mirroring `LocalTelemetry`.
- Reusable automatic review orchestration in `ui/effects/InAppReviewEffect.kt` (`InAppReviewEffect(shouldRequest = true)`), which coordinates with `InAppUpdateEffect`, manages the per-session guard across configuration changes, and reports analytics and diagnostics through `LocalTelemetry`.
- The `ReviewHost(activity)` factory for the Play review flow, and the `Context` install source checks in `data/extensions` (`installingPackageNameOrNull`, `hasPlayStore`, `isInstalledFromPlayStore`) that decide whether to ask.

## Does not own

- Application-specific decisions about when a contextual review prompt is appropriate, owned by the consuming application.
- The shared settings file and its migrations, owned by `:library:core:datastore`.

## Depends on

- [`:library:core:system`](../../core/system/README.md) for the Play Store package visibility check.
- [`:library:core:common`](../../core/common/README.md) for `DispatcherProvider`, `Activity.isAvailableAt`, `Context.findActivity`, and shared failure helpers.
- [`:library:core:datastore`](../../core/datastore/README.md) for prompt history and eligibility persistence.
- [`:library:core:telemetry`](../../core/telemetry/README.md) (`api`) for analytics and diagnostic reporting contracts.
- [`:library:core:ui`](../../core/ui/README.md) (`api`) for `LocalTelemetry`, `ActivityLifecycleEffect`, and `LifecycleEventsEffect`.
- [`:library:integration:update`](../update/README.md) (`implementation`) for `rememberIsInAppUpdateActiveState` so automatic reviews wait for active in-app update flows.

## Used by

- `:library:apptoolkit`, which includes `reviewModule` and binds `LocalRequestInAppReview` inside `ProvideAppToolkit`.
- `:sample:app`, which composes `InAppReviewEffect(shouldRequest = reviewReady)` at its root UI boundary.
- `:library:feature:faq`, whose explicit user review action calls `ForceInAppReviewUseCase`.

## Flow chart

```mermaid
flowchart TD
    Root[ProvideAppToolkit] --> Local[LocalRequestInAppReview]
    HostUI[Host composition] --> Effect[InAppReviewEffect]
    Local --> Effect
    UpdateState[rememberIsInAppUpdateActiveState] --> Effect
    Effect -->|shouldRequest true, RESUMED, no active update, once per session| Normal[RequestInAppReviewUseCase]
    Explicit[Explicit user action, such as Help] --> Forced[ForceInAppReviewUseCase]
    Normal --> Lock[ReviewRepository.withRequestLock]
    Forced --> Lock
    Lock --> Store[ReviewPreferencesDataSource]
    Store --> Eligible{Normal session / prompt eligibility met?}
    Normal --> Eligible
    Eligible -->|no| Skipped[ReviewOutcome.NotEligible]
    Eligible -->|yes| Remote[ReviewRemoteDataSource]
    Forced -->|availability check bypasses throttling| Remote
    Host[ReviewHost activity boundary] --> Remote
    Remote --> Available{Activity RESUMED and Play available?}
    Available -->|no| Unavailable[ReviewOutcome.Unavailable]
    Available -->|yes| Launch[Single-use ReviewInfo launch on main]
    Launch --> Outcome[ReviewOutcome]
    Outcome -->|normal successful launch persists prompted flag and session count under NonCancellable| Store
    Normal -->|when still active after non-launched outcome| Increment[Increment session count]
    Increment --> Store
    Outcome --> Effect
    Unavailable --> Effect
    Skipped --> Effect
```

## Usage

Wrap the host composition in `ProvideAppToolkit` (from `:library:apptoolkit`) and place `InAppReviewEffect` alongside `InAppUpdateEffect`.

Default automatic review (preserves session-based launch eligibility):

```kotlin
ProvideAppToolkit {
    AppTheme {
        InAppUpdateEffect()
        InAppReviewEffect()
        ShellHost(graph = graph)
    }
}
```

Contextual review timing (requests only after meaningful app usage at a non-disruptive moment):

```kotlin
ProvideAppToolkit {
    AppTheme {
        InAppUpdateEffect()
        InAppReviewEffect(shouldRequest = reviewReady)
        ShellHost(graph = graph)
    }
}
```

When using contextual timing (`shouldRequest = reviewReady`), `RequestInAppReviewUseCase` counts meaningful-use sessions rather than ordinary application launches because the use case is only invoked once `shouldRequest` becomes true in a resumed session. The existing session threshold (`ReviewEligibilityConstants.MIN_SESSIONS_FOR_REVIEW`) and persisted prompt history are unchanged.

If `LocalRequestInAppReview.current` is null, such as in Compose previews or hosts without the review integration installed, `InAppReviewEffect` returns without side effects.

## Architectural decisions

- Activity-dependent Play Review UI orchestration executes at the UI boundary inside `InAppReviewEffect`. ViewModels do not receive `Activity` references or `ReviewHost` instances when a lifecycle-bound UI effect can own the operation.
- `InAppReviewEffect` keeps its per-session request guard in a `ViewModel` scoped to `LocalViewModelStoreOwner.current` without retaining any `Activity` reference. It reacts immediately when `shouldRequest` changes from false to true while the Activity is already resumed.
- `InAppReviewEffect` yields once before launching so sibling lifecycle effects (such as `InAppUpdateEffect`) finish marking active update state on the same frame regardless of sibling order. While an in-app update check or immediate update flow is active, review requests wait until the update flow finishes or settles.
- `:library:integration:review` retains an `implementation` dependency on `:library:integration:update` so `InAppReviewEffect` can read `rememberIsInAppUpdateActiveState()` automatically in both assembled Toolkit hosts and standalone installations. `:library:integration:update` is a leaf integration that does not depend on review, so no reverse or circular dependency exists, no dedicated coordination module or extra host configuration is needed, and update responsibilities stay out of `:library:core:ui`. When `InAppUpdateEffect` is not composed or `updateModule` is absent from Koin, `rememberIsInAppUpdateActiveState()` returns false without activating update checks.
- Opening the Play review overlay triggers `ON_PAUSE` on the host Activity, so `InAppReviewEffect` keeps an in-flight review running across `ON_PAUSE` and cancels it only on `ON_STOP` or disposal. If cancelled before completion, the session guard resets so a later resumed moment can retry.
- `RequestInAppReviewUseCase` wraps post-launch persistence (`setHasPromptedReview(true)` and `incrementSessionCount()`) in `NonCancellable` once `launchReview` succeeds, preventing a concurrent cancellation from dropping prompt history. If cancelled before Play returns a non-launched outcome, `incrementSessionCount()` is skipped so interrupted requests do not consume sessions.
- Play Review SDK communication, Play Store install checks, `ReviewInfo` preparation, and dialog launching live behind `ReviewRemoteDataSource` (`DefaultReviewRemoteDataSource`). `DefaultReviewRepository` coordinates `ReviewPreferencesDataSource` and `ReviewRemoteDataSource` without calling `ReviewManagerFactory` directly.
- `DefaultReviewRemoteDataSource` dispatches package visibility and `requestReviewFlow` calls on `dispatchers.io`, and launches `launchReviewFlow` on `dispatchers.main` regardless of the caller's dispatcher. It validates `activity.isAvailableAt(Lifecycle.State.RESUMED)` before requesting, after suspending on `requestReviewFlow`, and immediately before launching.
- Prepared single-use `ReviewInfo` instances are held in an `AtomicReference` and claimed with `getAndSet(null)` inside a launch mutex, so concurrent callers cannot reuse the same token. Play `Task` callbacks are guarded against duplicate completion and ignored after coroutine cancellation.
- `RequestInAppReviewUseCase` and `ForceInAppReviewUseCase` serialize full review requests through `ReviewRepository.withRequestLock`, so overlapping automatic and forced requests do not race on the session count, the prompt history or a prepared review token. `DefaultReviewRepository` holds one `Mutex` for it; a host that binds its own `ReviewRepository` provides its own lock.
- Both use cases check availability before launching, so an eligible user on an install Play cannot serve gets `Unavailable` rather than `Failed`. Neither sets the prompt flag, so the user still gets their one prompt once Play can serve it.
- Activity access is represented by `ReviewHost`; the repository does not retain a feature screen or assume a global activity.
- Persisted review preference reads and writes translate storage failures to `StorageException` through `asStorageFlow` and `storageCall`, while leaving cancellation and programming errors unchanged.

## Public contracts

- `InAppReviewEffect(shouldRequest: Boolean = true)` (`ui/effects`).
- `LocalRequestInAppReview` and `rememberRequestInAppReview()` (`ui/compositions`).
- `ReviewRepository`, `ReviewPreferencesDataSource`, `ReviewRemoteDataSource`, `RequestInAppReviewUseCase`, `ForceInAppReviewUseCase`, `ReviewHost`, `ReviewOutcome`, and `reviewModule`. Persisted preference reads and writes on `DefaultReviewRepository` report storage failures as `StorageException`.
- `ReviewHost(activity)`, which builds the host from the activity a page reads from `LocalActivity.current`.

## Internal implementations

- `DefaultReviewPreferencesDataSource` (`data/local`): DataStore reads and writes for session count and prompted flag.
- `DefaultReviewRemoteDataSource` (`data/remote`): Play `ReviewManager` calls, activity availability validation, atomic single-use `ReviewInfo` handoff, main-thread launches, and cancellable single-resume task bridging.
- `DefaultReviewRepository` (`data/repositories`): coordinates local preferences and remote review calls with serialized automatic/forced request locking.

## Host checklist

Prefer `InAppReviewEffect()` (or `InAppReviewEffect(shouldRequest = reviewReady)`) inside `ProvideAppToolkit` over calling `RequestInAppReviewUseCase` manually. If a host calls `RequestInAppReviewUseCase` directly, remember that it records a session on every completed invocation and must be guarded once per session across configuration changes.

## Current risks

Prompting still requires a valid `ReviewHost` and Google Play availability. Eligibility does not guarantee that Play displays a prompt: Play applies its own quota and silently shows nothing when it is spent, and the returned task completes successfully either way, so `Launched` means the flow was handed to Play, not that a dialog appeared.
