# `:library:integration:review` Logic Graph

## Purpose

Encapsulates Google Play in-app review eligibility, prompting, and persisted request throttling.

## Owns

- Review repository contract/implementation, review outcome/host models, and `data/local` review sources.
- Normal and forced in-app-review use cases.
- The `ReviewHost(activity)` factory for the Play review flow, and the `Context` install source
  checks in `data/extensions` (`installingPackageNameOrNull`, `hasPlayStore`,
  `isInstalledFromPlayStore`) that decide whether to ask.

## Does not own

- UI decisions about when to ask for a review, owned by consuming features.
- The shared settings file and its migrations, owned by `:library:core:datastore`.

## Depends on

- `:library:core:system` for the Play Store package visibility check.

- [`:library:core:common`](../../core/common/README.md) for shared contracts and results.
- [`:library:core:datastore`](../../core/datastore/README.md) for prompt history/eligibility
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
    Normal --> Repo[ReviewRepository]
    Forced --> Repo
    Repo --> Store[Review preference source]
    Store --> Eligible{Normal session / prompt eligibility met?}
    Normal --> Eligible
    Eligible -->|no| Skipped[ReviewOutcome.NotEligible]
    Eligible -->|yes| Manager[Play ReviewManager]
    Forced -->|availability check bypasses throttling| Manager
    Host[ReviewHost activity boundary] --> Manager
    Manager --> Outcome[ReviewOutcome]
    Outcome -->|normal successful launch records prompted flag| Store
    Normal -->|after every invocation| Increment[Increment session count]
    Increment --> Store
    Outcome --> Feature
    Skipped --> Feature
```

## Architectural decisions

- The normal use case owns the three-session/previous-prompt eligibility rule; the repository owns
  prompt-history persistence and Play Review calls, so every caller observes the same stored facts.
- Both use cases check availability before launching, so an eligible user on an install Play cannot
  serve gets `Unavailable` rather than `Failed`. The two mean different things to a caller: a device
  that was never going to show a dialog, versus a launch that should have worked. Neither sets the
  prompt flag, so the user still gets their one prompt once Play can serve it.
- The repository dispatches its own work rather than trusting callers to. `launchReviewFlow` puts a
  dialog in front of an activity, so it runs on the main thread whatever dispatcher it is called
  from; the availability check reads the package manager over binder, so it runs on IO. A caller
  wrapping the use case in its own `withContext(io)` no longer decides where the dialog is shown.
- Forced and normal use cases express different product intent while sharing one SDK/repository
  implementation.
- Activity access is represented by `ReviewHost`; the repository does not retain a feature screen
  or assume a global activity.
- Persisted review preference reads and writes translate storage failures to `StorageException`
  through `asStorageFlow` and `storageCall`, while leaving cancellation and programming errors
  unchanged.

## Public contracts

- `ReviewRepository`, review use cases, `ReviewHost`, and `ReviewOutcome`. Persisted preference
  reads and writes on `DefaultReviewRepository` report storage failures as `StorageException`.
- `ReviewHost(activity)`, which builds the host from the activity a page reads from
  `LocalActivity.current`. It replaced About's `GmsHostFactory`.

## Internal implementations

- Eligibility/throttling persistence and Play ReviewManager calls.

## Host checklist

`RequestInAppReviewUseCase` records a session on every invocation, so **call it once per app
session**. A host that sends the request from `onResume` sends it again on every return from another
activity, which counts resumes as sessions: the three-session threshold is then reached in the first
minute after install, and the in-flight flow is cancelled and restarted each time. Guard the request
where it survives configuration change (the ViewModel, not an Activity field), as `:sample` does.

## Current risks

Repository and use-case packages follow integration.review. Prompting still requires a valid ReviewHost and Google Play availability; eligibility does not guarantee that Play displays a prompt: Play applies its own quota and silently shows nothing when it is spent, and the returned task completes successfully either way, so `Launched` means the flow was handed to Play, not that a dialog appeared.
