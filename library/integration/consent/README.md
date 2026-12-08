# `:library:integration:consent` Logic Graph

## Purpose

Coordinates user consent state between persisted toolkit preferences and Google's User Messaging
Platform (UMP).

## Owns

- `di.consentModule` binds the stored choices, the consent repository and the UMP remote source;
  foundation providers and the `settings` DataStore are supplied by the composing host graph.
- Consent models in `data/models` and the repository contract covering apply/request.
- `DefaultConsentRepository` and the UMP remote data source abstraction/implementation.
- Storage of the consent and usage-and-diagnostics choices:
  `DefaultUsageAndDiagnosticsPreferencesDataSource` implements `ConsentPreferencesDataSource` and
  `UsageAndDiagnosticsPreferencesDataSource` over the shared `settings` Preferences DataStore, under
  the keys in `data/constants/ConsentPreferenceKeys`.
- Mapping host availability into consent behavior.
- `startup.ConsentSdkCrashGuard`, which wraps the process exception handler to swallow the known
  UMP 4.0.0 empty-error-body metrics-ping crash and report it as a non-fatal. It recognises the
  crash by the stack frames named in `data/constants/ConsentSdkConstants`.
- `startup.ConsentSessionStartup`, which asks UMP for the session's consent update from the first
  activity that resumes, as Google recommends on every launch. `appToolkitModules` installs it
  after Firebase, so hosts no longer request consent themselves.
- `ConsentRepository.canRequestAds` and `isPrivacyOptionsRequired`, UMP's `canRequestAds()` and
  privacy options requirement, read right after the update is asked for (which reflects consent
  from an earlier session) and again when the update and any form end. The ads integration
  initializes the Mobile Ads SDK only once `canRequestAds` is true.

## Does not own

- Ads loading/presentation, owned by `:library:integration:ads`.
- Diagnostics screen UI, owned by `:library:feature:diagnostics`.
- The `settings` Preferences DataStore instance, provided by `:library:core:datastore`.

## Depends on

- [`:library:core:common`](../../core/common/README.md) for dispatchers, build info, telemetry
  contracts, and shared `Activity` availability checks (`Activity.isAvailable`,
  `Activity.isAvailableAt`).
- [`:library:core:datastore`](../../core/datastore/README.md) for the shared `settings` DataStore
  that holds the stored choices.

## Used by

- `:library:apptoolkit`, which includes `consentModule`, and `:sample:app`, which requests consent
  on resume.
- `:library:feature:diagnostics`, which reads and writes the stored choices and applies them.
- `:library:feature:onboarding` and `:library:feature:startup`, which request consent with a
  `ConsentHost`.
- `:library:integration:ads`, whose ads settings page requests consent from a `ConsentHost`.

## Flow chart

```mermaid
flowchart TD
    UI[Onboarding, privacy, or diagnostics UI] -->|requestConsent| Repo[ConsentRepository]
    UI -->|applyInitialConsent / applyConsentSettings| Repo
    Repo -->|read persisted choices| Store[ConsentPreferencesDataSource]
    Repo -->|apply toggles| Collection[TelemetryCollection]
    Host[ConsentHost] --> Availability{Host alive?}
    Availability -->|no| Rejected[ConsentException: host unavailable]
    Availability -->|yes| Flight{Matching request in flight?}
    Repo --> Flight
    Flight -->|yes| Join[Await the shared round trip]
    Flight -->|no| UMP[UmpConsentRemoteDataSource]
    UMP --> Refresh[UMP consent-info update]
    Refresh -->|host can still show a form| Mode{showIfRequired?}
    Mode -->|true| Form[loadAndShowConsentFormIfRequired]
    Mode -->|false| Privacy[showPrivacyOptionsForm]
    Form --> Result[Request completes or throws]
    Privacy --> Result
```

## Architectural decisions

- `ConsentPreferencesDataSource.settings(default)` reads every choice from one Preferences
  emission. Diagnostics uses the same snapshot contract, and bulk writes must be atomic.
- `BuildInfo.grantsUnsetConsent` (`data/extensions`) is the one place the default is decided: a
  choice the person has not made counts as granted in release builds and refused in debug builds.
  The repository applies it at startup and the diagnostics settings show and save it, so the two
  cannot disagree.
- Matching callers await the same consent round trip. `requestConsent()` completes after the
  request succeeds or throws its failure, without emitting loading or result states.
- `showIfRequired` is part of the in-flight key because a privacy options form request cannot be
  satisfied by a weaker conditional request.
- Host validity (`host.activity.isAvailable`, checking finishing, destroyed, and configuration
  changes) is verified before SDK work and after reading the AdMob app id;
  `host.activity.isAvailableAt(Lifecycle.State.STARTED)` is checked again after async UMP responses
  and immediately before form display. Each UMP step takes its first answer only, and a late answer
  has no effect, so it never displays a form on an obsolete or destroyed activity.
- `InFlightConsentRequest` tracks the active host through a `WeakReference`, and `consentModule`
  registers `onClose` so Koin teardown cancels the repository's owned round-trip scope.
- `HOST_UNAVAILABLE` leaves consent unresolved. `ConsentSessionStartup` records a breadcrumb and
  retries on the next activity resume, rather than reporting the lifecycle interruption as a
  non-fatal; any other failure is not retried that session, and UMP keeps the earlier session's
  consent. Explicit privacy-form actions retain their own user-visible error handling.
- Persistence records the resolved choice, while UMP remains the authority for whether a form is
  currently available or required.

### Cancellation and recovery

`UmpConsentRemoteDataSource` integrates UMP rather than wrapping it. It runs UMP's two steps in order
on the main thread: `requestConsentInfoUpdate`, then `loadAndShowConsentFormIfRequired` (which shows
the form only when UMP requires consent) or, from the privacy options row, `showPrivacyOptionsForm`.
UMP answers each step through one callback, also when no form is needed or a form fails.

- **One answer per step.** The first callback resumes the request and later ones are ignored, since
  resuming twice throws (as in billing's "Already resumed" crash).
- **Cancellation.** The steps run in one coroutine. Cancelling it stops the round trip at its
  current step, so an answer that arrives afterwards shows no form. A caller's own `withTimeout`
  reaches it as cancellation. UMP itself is not cancelled.
- **No overlapping UMP work.** `DefaultConsentRepository` runs the round trip in its own scope, so
  a caller that is cancelled stops waiting while the round trip stays tracked until UMP answers.
  The next request joins it, or waits for it, instead of starting a second UMP request.
- **Activity recreation.** The host is checked before the update and before a form. An activity
  rotating or finishing at those points gets `HOST_UNAVAILABLE` and no form, and a later resume
  asks again. A recreated activity whose previous round trip is still running waits up to five
  seconds for it (`STALE_REQUEST_WAIT_MS`), then starts afresh once it ends.
- **No time limits inside UMP's steps.** UMP answers each step, and a shown form waits for the
  person. A caller that cannot wait, such as the startup screen, sets its own timeout.
- **Never a grant.** A failure or a cancellation leaves the stored and applied consent as it was.

## Public contracts

- `ConsentRepository`, `ConsentSettings`, `ConsentHost`, and `ConsentSdkCrashGuard`.
- `ConsentHost(activity)`, which builds the host from the activity a page reads from
  `LocalActivity.current`. It replaced About's `GmsHostFactory`.

## Internal implementations

- `DefaultConsentRepository` and `UmpConsentRemoteDataSource`.

## Current risks

Consent behavior spans persistence, host callbacks, UMP state, Firebase toggles, and ads consumers;
changes require coordinated validation across those boundaries.

Requests with different `showIfRequired` values wait for the current round trip before starting
another. A stale-host wait is limited to five seconds; a timeout fails the waiting caller without
starting overlapping SDK work. The active operation stays tracked until it answers.

Google does not document what UMP does with a form whose activity is destroyed while it shows, or
whether it can fail to answer a step. If UMP never answered, that round trip would stay tracked:
callers on the same activity would keep waiting for it, and a new activity would fail with
`REQUEST_FAILED` after its five-second wait, without starting overlapping UMP work. Device testing
should confirm UMP answers after a rotation during a shown form.

### Open policy risk: unset Firebase consent choices

**Status:** Open; deferred during the 3.0.0-rc2 consent and ads refactor (2026-12-08).
This is a privacy and consent-policy review item, not a crash report or a confirmed policy violation.

`BuildInfo.grantsUnsetConsent` treats missing preferences as granted in release builds and
denied in debug builds. `DefaultUsageAndDiagnosticsPreferencesDataSource.settings(default)`
uses that default for analytics storage, ad storage, ad user data, ad personalization, and
usage and diagnostics. `DefaultConsentRepository.applyInitialConsent()` reads that snapshot
and forwards the four consent flags through `TelemetryCollection.updateConsent()`, as well
as applying the separate collection switches.

On a clean release installation, the local preferences can therefore produce granted Firebase
consent signals without a recorded user choice. Where affirmative consent is required, this
may misrepresent the user's decision. The UMP ads eligibility gate introduced in
[`cddac3321`](https://github.com/MihaiCristianCondrea/App-Toolkit-for-Android/commit/cddac3321)
does not by itself resolve this: permission to request ads is not permission for all Firebase
consent purposes. UMP can also interpret consent choices for Firebase consent mode, so the
ordering and interaction with the toolkit's explicit updates need verification.

Follow-up review:

- Establish the intended consent defaults and policy requirements for applicable regions and
  distinguish unset, explicitly denied, and explicitly granted choices.
- Verify Firebase manifest defaults, startup ordering, UMP consent-mode integration, and whether
  toolkit updates can overwrite consent signals derived from UMP.
- Preserve explicit stored choices and verify withdrawal and subsequent launches; avoid silently
  treating missing consent as an affirmative choice where consent is required.
- Test clean release installs, existing users, denial, grant, withdrawal, and UMP failure, including
  real-device Firebase consent logs. Keep ad eligibility separate from personalization and
  analytics consent, with consent coordination owned by the library.

References: [Google consent mode for Android apps](https://developers.google.com/tag-platform/security/guides/app-consent?platform=android),
[UMP consent mode integration](https://developers.google.com/admob/android/privacy/consent-mode),
and [Firebase Analytics collection controls](https://firebase.google.com/docs/analytics/android/configure-data-collection).

No runtime behavior is changed by this note. Review this separately from SDK crash prevention.

## Migration notes

### Fixed: UMP 4.0.0 empty-error-body process crash

Reported as `NoSuchElementException` from `Scanner.next()` on a UMP `ThreadPoolExecutor` thread,
with no toolkit frame in the stack.

The toolkit previously encountered a process-killing failure after a consent request failed. UMP
4.0.0 performs a metrics request on its own executor and reads a non-success response body with
`Scanner.next()`. An empty body throws `NoSuchElementException` on that executor thread. Because the
throw happens outside the toolkit coroutine/callback path, catches in the remote source or the
repository cannot intercept it.

Keep these host checks, request-mode distinctions, and shared-result behaviors when changing UMP
coordination:

- `DefaultConsentRepository` shares a round trip between matching callers.
- The in-flight request is keyed by `showIfRequired`; an explicit form request must not join a
  request that only shows a form when required.
- A host that is finishing, destroyed, or changing configurations is rejected before UMP is called.
- `UmpConsentRemoteDataSource` checks `host.activity.isAvailableAt(Lifecycle.State.STARTED)`
  again after the consent update, before asking UMP for a form.
- Every starter or joining caller awaits completion or receives an exception. Cancelling one
  caller's wait does not cancel the shared round trip for other callers.
- UMP receives an AdMob application ID only when the host-manifest provider resolves a valid value;
  there is no library fallback ID.

`ConsentSdkCrashGuard` in `startup` wraps the process exception handler after Firebase has installed
Crashlytics. It reports the known UMP metrics failure as a non-fatal and delegates every other crash
to the existing handler. The Toolkit enables the guard by default. Hosts opt out with
`appToolkitModules(installConsentCrashGuard = false, ...)`.
