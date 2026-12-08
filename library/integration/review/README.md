# `:library:integration:review` Logic Graph

## Purpose

Encapsulates Google Play in-app review eligibility, prompting, and persisted request throttling.

## Owns

- Play Review SDK communication, availability preparation, single-use `ReviewInfo` handoff,
  activity availability validation, and main-thread flow launches in `ReviewRemoteDataSource` and
  `DefaultReviewRemoteDataSource` (`data/remote`).
- Persisted session count and prompt-history storage in `ReviewPreferencesDataSource` and
  `DefaultReviewPreferencesDataSource` (`data/local`).
- Coordination of persisted preferences, serialized automatic/forced requests, and remote review
  calls in `ReviewRepository` and `DefaultReviewRepository` (`data/repositories`).
- Normal and forced in-app review use cases (`RequestInAppReviewUseCase`,
  `ForceInAppReviewUseCase`) and domain models (`ReviewHost`, `ReviewOutcome`). The normal prompt
  waits for `ReviewEligibilityConstants.MIN_SESSIONS_FOR_REVIEW` sessions (`domain/constants`).
- The `in_app_review` analytics vocabulary in `ui/analytics` (`InAppReviewAnalytics`,
  `inAppReviewEvent`, `logInAppReview`): which trigger asked and how Play answered. An automatic
  request that was not eligible is not reported.
- The `ReviewHost(activity)` factory for the Play review flow, and the `Context` install source
  checks in `data/extensions` (`installingPackageNameOrNull`, `hasPlayStore`,
  `isInstalledFromPlayStore`) that decide whether to ask.

## Does not own

- UI decisions about when to ask for a review, owned by consuming features.
- The shared settings file and its migrations, owned by `:library:core:datastore`.

## Depends on

- [`:library:core:system`](../../core/system/README.md) for the Play Store package visibility check.
- [`:library:core:common`](../../core/common/README.md) for `DispatcherProvider`,
  `Activity.isAvailableAt`, and shared failure helpers.
- [`:library:core:datastore`](../../core/datastore/README.md) for prompt history and eligibility
  persistence.

## Used by

- `:library:apptoolkit`, which includes `reviewModule`.
- `:sample:app`, which requests a review once per app session with `RequestInAppReviewUseCase`.
- `:library:feature:faq`, whose review action calls `ForceInAppReviewUseCase`.

## Flow chart

```mermaid
flowchart TD
    Feature[Feature event] --> Choice{Forced request?}
    Choice -->|no| Normal[RequestInAppReviewUseCase]
    Choice -->|yes| Forced[ForceInAppReviewUseCase]
    Normal --> Lock[DefaultReviewRepository request lock]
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
    Outcome -->|normal successful launch records prompted flag| Store
    Normal -->|after every invocation| Increment[Increment session count]
    Increment --> Store
    Outcome --> Feature
    Unavailable --> Feature
    Skipped --> Feature
```

## Architectural decisions

- Play Review SDK communication, Play Store install checks, `ReviewInfo` preparation, and dialog
  launching live behind `ReviewRemoteDataSource` (`DefaultReviewRemoteDataSource`).
  `DefaultReviewRepository` coordinates `ReviewPreferencesDataSource` and `ReviewRemoteDataSource`
  without calling `ReviewManagerFactory` directly.
- `DefaultReviewRemoteDataSource` dispatches package visibility and `requestReviewFlow` calls on
  `dispatchers.io`, and launches `launchReviewFlow` on `dispatchers.main` regardless of the
  caller's dispatcher. It validates `activity.isAvailableAt(Lifecycle.State.RESUMED)` before
  requesting, after suspending on `requestReviewFlow`, and immediately before launching.
- Prepared single-use `ReviewInfo` instances are held in an `AtomicReference` and claimed with
  `getAndSet(null)` inside a launch mutex, so concurrent callers cannot reuse the same token.
  Play `Task` callbacks are guarded against duplicate completion and ignored after coroutine
  cancellation.
- `RequestInAppReviewUseCase` and `ForceInAppReviewUseCase` serialize full review requests through
  `DefaultReviewRepository`'s internal request mutex, preventing overlapping automatic and forced
  requests from racing on session count, prompt history, or prepared review tokens.
- Both use cases check availability before launching, so an eligible user on an install Play cannot
  serve gets `Unavailable` rather than `Failed`. Neither sets the prompt flag, so the user still
  gets their one prompt once Play can serve it.
- Activity access is represented by `ReviewHost`; the repository does not retain a feature screen
  or assume a global activity.
- Persisted review preference reads and writes translate storage failures to `StorageException`
  through `asStorageFlow` and `storageCall`, while leaving cancellation and programming errors
  unchanged.

## Public contracts

- `ReviewRepository`, `ReviewPreferencesDataSource`, `ReviewRemoteDataSource`,
  `RequestInAppReviewUseCase`, `ForceInAppReviewUseCase`, `ReviewHost`, `ReviewOutcome`, and
  `reviewModule`. Persisted preference reads and writes on `DefaultReviewRepository` report
  storage failures as `StorageException`.
- `ReviewHost(activity)`, which builds the host from the activity a page reads from
  `LocalActivity.current`. It replaced About's `GmsHostFactory`.

## Internal implementations

- `DefaultReviewPreferencesDataSource` (`data/local`): DataStore reads and writes for session
  count and prompted flag.
- `DefaultReviewRemoteDataSource` (`data/remote`): Play `ReviewManager` calls, activity
  availability validation, atomic single-use `ReviewInfo` handoff, main-thread launches, and
  cancellable single-resume task bridging.
- `DefaultReviewRepository` (`data/repositories`): coordinates local preferences and remote review
  calls with serialized automatic/forced request locking.

## Host checklist

`RequestInAppReviewUseCase` records a session on every invocation, so **call it once per app
session**. A host that sends the request from `onResume` sends it again on every return from another
activity, which counts resumes as sessions: the three-session threshold is then reached in the first
minute after install, and the in-flight flow is cancelled and restarted each time. Guard the request
where it survives configuration change (the ViewModel, not an Activity field), as `:sample` does.

## Current risks

Prompting still requires a valid `ReviewHost` and Google Play availability. Eligibility does not
guarantee that Play displays a prompt: Play applies its own quota and silently shows nothing when
it is spent, and the returned task completes successfully either way, so `Launched` means the flow
was handed to Play, not that a dialog appeared.
