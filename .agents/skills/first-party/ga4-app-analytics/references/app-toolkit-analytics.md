# App Toolkit Analytics

## Purpose

This reference explains the analytics path used by App Toolkit host applications.

The host application should normally build on this system rather than creating a second Firebase Analytics path.

## Main flow

```text
Host feature or reusable Toolkit UI
        ↓
AnalyticsEvent or Ga4EventData
        ↓
TelemetryRepository
        ↓
FirebaseTelemetryRepository
        ↓
Firebase Analytics
```

`TelemetryRepository` lives in App Toolkit's `:library:core:telemetry` (`core.telemetry.data.repositories`). Host features depend on this contract instead of importing the Firebase Analytics SDK directly. It combines three narrower contracts, each with its own owner:

| Contract              | Covers                                    | Used by                          |
|-----------------------|-------------------------------------------|----------------------------------|
| `AnalyticsReporter`   | GA4 events, screen views, user properties | the UI layer only                |
| `DiagnosticsReporter` | breadcrumbs, ViewModel errors, non-fatals | any layer, repositories included |
| `TelemetryCollection` | consent and the collection switches       | the code that owns consent       |

`telemetryModule` binds all three to the app's one `TelemetryRepository`.

The Firebase integration provides the concrete implementation through dependency injection.

## Analytics models

App Toolkit uses a small set of value types for event parameters:

```kotlin
sealed interface AnalyticsValue {
    data class Str(val value: String) : AnalyticsValue
    data class LongVal(val value: Long) : AnalyticsValue
    data class DoubleVal(val value: Double) : AnalyticsValue
    data class Bool(val value: Boolean) : AnalyticsValue
}

data class AnalyticsEvent(
    val name: String,
    val params: Map<String, AnalyticsValue> = emptyMap(),
    val items: List<AnalyticsItem> = emptyList(),
)

data class AnalyticsItem(
    val itemId: String,
    val itemName: String = itemId,
    val itemCategory: String? = null,
    val itemCategory2: String? = null,
    val itemListId: String? = null,
    val itemListName: String? = null,
    val index: Int? = null,
)
```

`items` is sent as GA4's `items` array (at most 200), so GA4's item dimensions and the Items viewed in list and Items clicked in list metrics work without custom dimensions.

Host applications can define their own event contracts using these types.

## Telemetry responsibilities

`TelemetryRepository` provides the common path for:

- Analytics events.
- Screen views.
- User properties.
- Analytics enablement.
- Consent updates.
- Crashlytics breadcrumbs.
- ViewModel error reports.
- Non-fatal crash reports.
- Firebase Performance enablement.

Feature code should normally call the controller instead of directly accessing Firebase SDK classes.

## FirebaseTelemetryRepository behavior

The Firebase implementation validates and converts Toolkit events before sending them to Firebase Analytics.

Current protections include:

- Event name validation.
- Parameter name validation.
- Reserved prefix rejection.
- Maximum parameter count.
- String value trimming.
- User property name and value limits.
- Firebase Test Lab and Play pre-launch devices: recognised by the `firebase.test.lab` system setting, they send no events, screen views or user properties, and Analytics collection stays off. Crashlytics and DebugView are unaffected.

The name rules are in `AnalyticsNameValidator.kt` (`integration.firebase.data.validators`) and the limits in `AnalyticsLimitConstants` (`integration.firebase.data.constants`). The repository applies them: it drops an event or user property with an invalid name and skips an invalid parameter, leaving a breadcrumb for each.

Do not rely only on transport validation for analytics quality. A technically valid event can still be semantically wrong, noisy, unsafe, or useless.

## LoggedScreenViewModel

`LoggedScreenViewModel` provides standard operational telemetry for Crashlytics, not GA4: a breadcrumb when it is created and for each event, a `vm_op_start` breadcrumb when an operation starts, and on failure a `vm_op_error` breadcrumb and a non-fatal report.

None of these is a GA4 event. In production they were 38% of all GA4 events and answered no product question, so they left GA4. A lesson completion or cleanup completion needs its own product event when that behavior matters to the host app.

Tests read them through `FakeTelemetryRepository.startedOperations()` and `failedOperations()`.

## Screen tracking

`ScreenHost(screen, status, viewModel) { content }` is App Toolkit's screen boundary. It sends a screen view through `logScreenView()` for each visit, once the destination is visible and active, and shows the ViewModel's messages. `screen` is a `TrackedScreen` from `core.telemetry.models`, with a stable name and class.

Use it at meaningful destinations, and around a sheet or dialog that is a screen of its own.

Its `status` additionally sends `screen_state` for `error` and `no_data` only, once per visit until the state changes. `loading` and `success` are not sent. A feature's own `TrackedStatus` opts a label in by overriding `isReported`.

## What people see: item exposure

`rememberItemListExposure(itemListId, itemListName)` and `Modifier.trackExposure(exposure, item)` report the items of a list people actually saw, as the recommended `view_item_list` with `items`:

- An item counts once at least half of it has stayed on screen for one second.
- Items that appear together go in one event.
- Each item counts once per visit of the `ScreenHost` around it. Recomposition, scrolling back, rotation and the entrance animation never report it again; a new visit does.

Use it for cards, carousels and catalogues where "was it seen" matters. Do not report a list as viewed just because it loaded.

## Toolkit-wide vocabulary

| Event                | Parameters                              | Reported by                                                         |
|----------------------|-----------------------------------------|---------------------------------------------------------------------|
| `settings_change`    | `screen`, `setting`, `setting_value`    | Every stored setting, after the write succeeds (`logSettingChange`) |
| `external_link_open` | `screen`, `link` (a key, never the URL) | Links out of the app (`logExternalLink`, `externalLinkEvent`)       |
| `app_entry`          | `entry_point`                           | The shell, for intents whose origin is certain                      |
| `permission_request` | `screen`, `permission`, `result`        | Startup                                                             |
| `in_app_review`      | `trigger`, `outcome`                    | `logInAppReview`                                                    |
| `in_app_update`      | `outcome`                               | `logInAppUpdate`                                                    |
| `issue_report_send`  | `result`                                | The issue reporter                                                  |

User properties set by the shell: `theme_mode`, `dynamic_color`, `amoled_mode`, `palette`, `app_language`. A host keeps its own under other names.

Not reported: taps that open another page (its `screen_view` counts the visit), consent choices, typed text, and what Firebase or AdMob already collect (`in_app_purchase`, `ad_impression`, `app_update`, `notification_*`).

The complete catalogue, with the GA4 and BigQuery setup, is in App Toolkit's `docs/analytics/`.

## Reusable UI analytics

App Toolkit supports `Ga4EventData` for reusable UI components.

A reusable component receives a `ga4Event` and logs it at the exact interaction point, through `LocalTelemetry`, which `ShellHost` provides. It takes no telemetry parameter.

Before adding a manual event around a Toolkit button, preference, chip, field, or FAB, inspect whether the component already supports GA4 logging. Duplicate click events can otherwise be emitted from both the component and the caller.

## Host ownership

The host application should own:

- Product-specific event names.
- Product-specific parameters.
- Required event schemas.
- Stable screen identifiers for host-owned screens.
- Product-specific analytics tests.

App Toolkit should own:

- Firebase transport.
- Generic Toolkit tracking helpers.
- Toolkit-owned event vocabularies for Toolkit behavior: settings, links, entry, permissions, reviews, updates, onboarding, help, support and seasonal themes.
- Consent application.
- Shared analytics value models.

## Consent

App Toolkit applies analytics and advertising consent centrally.

Features should not normally wrap every event in their own consent check.

The central consent system controls:

- Analytics storage consent.
- Ad storage consent.
- Ad user data consent.
- Ad personalization consent.
- Analytics collection enablement.
- Crashlytics collection enablement.
- Firebase Performance collection enablement.

Keep product instrumentation separate from consent policy.

## Practical rule

When reviewing an App Toolkit host app, first ask:

1. Does the Toolkit already track this behavior? Check `docs/analytics/app-toolkit-analytics.md`.
2. Does a reusable component already emit the interaction event?
3. Is this operational telemetry or product analytics?
4. Does the host already have an analytics contract for this product behavior?
5. Can the existing architecture express the new event without introducing another analytics layer?
