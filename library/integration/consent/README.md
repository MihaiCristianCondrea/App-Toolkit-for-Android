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
  UMP 4.0.0 empty-error-body metrics-ping crash and report it as a non-fatal.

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
    UMP --> Previous{No other round trip, earlier UMP call answered?}
    Previous -->|not within 5 s| Result[Request completes or throws]
    Previous -->|yes| Refresh[UMP consent-info refresh, at most 30 s]
    Refresh --> Mode{showIfRequired?}
    Mode -->|false| Privacy[showPrivacyOptionsForm until dismissed]
    Mode -->|true| Callback{Consent status REQUIRED?}
    Callback -->|yes and host can show form| Load[Load consent form, at most 30 s]
    Load -->|host can still show form| Form[Show consent form until dismissed]
    Callback -->|no| Result
    Form --> Result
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
- `HOST_UNAVAILABLE` leaves consent unresolved. Automatic activity-resume callers should keep a
  breadcrumb and allow a later resume to retry, rather than recording the lifecycle interruption
  as a nonfatal or permanently marking the session complete. The sample's
  [`MainViewModel`](../../../sample/app/README.md#architectural-decisions) demonstrates this policy.
  Explicit privacy-form actions retain their own user-visible error handling.
- Persistence records the resolved choice, while UMP remains the authority for whether a form is
  currently available or required.

### Timeouts, cancellation and recovery

`UmpConsentRemoteDataSource` runs UMP's steps one at a time instead of through
`loadAndShowConsentFormIfRequired`, which loads and shows in one call and so cannot tell a form that
never loads from a person still reading it. It updates the consent information, then:

- with `showIfRequired = true`, loads and shows the consent form when the status is `REQUIRED`,
  which is what Google documents `loadAndShowConsentFormIfRequired` to do;
- with `showIfRequired = false`, the privacy options entry (Ads settings' personalized ads row),
  calls `UserMessagingPlatform.showPrivacyOptionsForm`, the form Google documents for a person
  changing their choices later. UMP preloads or loads it itself, and answers with an error, shown
  as `FORM_FAILED`, when no privacy options apply to this person.

- **Bounded steps.** Nobody interacts with the app during the update and the form load, so each
  fails after 30 seconds without an answer (`INFO_UPDATE_TIMEOUT_MS`, `FORM_LOAD_TIMEOUT_MS`):
  `REQUEST_FAILED` for the update, `FORM_FAILED` for the load.
- **Unbounded form.** A shown form waits as long as the person needs. When its activity is
  destroyed, rotation included, the caller stops waiting with `HOST_UNAVAILABLE`. Google does not
  document that this ends UMP's form operation, so it is not assumed: the call stays outstanding
  until UMP's dismissed listener runs.
- **Late and duplicate answers.** Each step takes UMP's first answer only. An answer that arrives
  after a timeout, a cancellation or the activity's destruction is ignored: it shows no form and
  completes no request.
- **No overlapping UMP work.** One round trip runs at a time inside the data source, even when it is
  called directly and concurrently rather than through the repository. Cancelling a coroutine does
  not cancel UMP, so until UMP answers a step a round trip stopped waiting for, a new round trip
  waits for it as well. Each wait lasts at most five seconds (`PREVIOUS_CALL_WAIT_MS`); then the
  new round trip fails with `REQUEST_FAILED` without calling UMP. The round-trip lock is released by
  whoever acquired it, even when the wait's timeout fires just as the lock is acquired, which
  `withTimeoutOrNull` allows, so no timing can leave it held.
- **The caller's own timeout.** A caller that wraps the request in its own `withTimeout` or
  cancels it gets a cancellation, as coroutines expect, never a `ConsentException`. Only the
  data source's own step timeouts become `REQUEST_FAILED` or `FORM_FAILED`.
- **Recovery.** A round trip ends on its own once its bounded steps time out or its form's activity
  is destroyed, so the recreated activity or a later resume can ask again as soon as UMP has
  answered. The repository keeps its single-flight and stale-host rules on top of this.
- **Never a grant.** A failure, a timeout or a cancellation leaves the stored and applied consent as
  it was.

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

If UMP never answers a step at all, consent requests fail fast with `REQUEST_FAILED` until it
does or the process restarts, rather than risk overlapping UMP work. The consent already stored
stays applied. Whether UMP calls a form's dismissed listener when its activity is destroyed is not
documented and needs checking on a device: if it does not, consent requests after a rotation
during a shown form fail this way until the process restarts. On an activity that is not a
`LifecycleOwner`, the destruction of a shown form's activity cannot be observed, so that form is
waited for until UMP dismisses it.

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
  again before loading a form and again before displaying it.
- Every starter or joining caller awaits completion or receives an exception. Cancelling one
  caller's wait does not cancel the shared round trip for other callers.
- UMP receives an AdMob application ID only when the host-manifest provider resolves a valid value;
  there is no library fallback ID.

`ConsentSdkCrashGuard` in `startup` wraps the process exception handler after Firebase has installed
Crashlytics. It reports the known UMP metrics failure as a non-fatal and delegates every other crash
to the existing handler. The Toolkit enables the guard by default. Hosts opt out with
`appToolkitModules(installConsentCrashGuard = false, ...)`.
