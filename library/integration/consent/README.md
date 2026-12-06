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
    UMP --> Refresh[UMP consent-info refresh]
    Refresh --> Callback{Form required or explicitly requested?}
    Callback -->|yes and host can show form| Form[Show consent form]
    Callback -->|no| Result[Request completes or throws]
    Form --> Result
```

## Architectural decisions

- `ConsentPreferencesDataSource.settings(default)` reads every choice from one Preferences
  emission. Diagnostics uses the same snapshot contract, and bulk writes must be atomic.
- Matching callers await the same consent round trip. `requestConsent()` completes after the
  request succeeds or throws its failure, without emitting loading or result states.
- `showIfRequired` is part of the in-flight key because an explicit privacy-form request cannot be
  satisfied by a weaker conditional request.
- Host validity (`host.activity.isAvailable`, checking finishing, destroyed, and configuration
  changes) is verified before SDK work and after reading the AdMob app id;
  `host.activity.isAvailableAt(Lifecycle.State.STARTED)` is checked again after async UMP responses
  and immediately before form display. Asynchronous callbacks complete at most once via an atomic
  guard and must not retain permission to use a destroyed activity.
- `InFlightConsentRequest` tracks the active host through a `WeakReference`, and `consentModule`
  registers `onClose` so Koin teardown cancels the repository's owned round-trip scope.
- `HOST_UNAVAILABLE` leaves consent unresolved. Automatic activity-resume callers should keep a
  breadcrumb and allow a later resume to retry, rather than recording the lifecycle interruption
  as a nonfatal or permanently marking the session complete. The sample's
  [`MainViewModel`](../../../sample/app/README.md#architectural-decisions) demonstrates this policy.
  Explicit privacy-form actions retain their own user-visible error handling.
- Persistence records the resolved choice, while UMP remains the authority for whether a form is
  currently available or required.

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
  again in the asynchronous callback before displaying a form.
- Every starter or joining caller awaits completion or receives an exception. Cancelling one
  caller's wait does not cancel the shared round trip for other callers.
- UMP receives an AdMob application ID only when the host-manifest provider resolves a valid value;
  there is no library fallback ID.

`ConsentSdkCrashGuard` in `startup` wraps the process exception handler after Firebase has installed
Crashlytics. It reports the known UMP metrics failure as a non-fatal and delegates every other crash
to the existing handler. The Toolkit enables the guard by default. Hosts opt out with
`appToolkitModules(installConsentCrashGuard = false, ...)`.
