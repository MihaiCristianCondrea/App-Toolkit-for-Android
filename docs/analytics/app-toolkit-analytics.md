# App Toolkit analytics

This is the reference for everything App Toolkit reports to Google Analytics 4 on its own: the events, their parameters, the user properties, and the rules that decide what is sent and what is not. Every app built on the Toolkit gets these without writing any analytics code. An app adds its own events on top; the sample app's are in [sample-analytics.md](sample-analytics.md).

To configure a GA4 property and the BigQuery export for these events, follow [ga4-bigquery-setup.md](ga4-bigquery-setup.md). What changed since the production release `26.11.04` is in [production-comparison.md](production-comparison.md).

## Principles

Every event answers a question about the app. When nobody could act on the answer, the event does not exist. The rules below follow from that.

- **No personal data, no typed text.** Parameters carry stable identifiers only: a setting key, a screen name, a package name, a tool ID. Search queries, issue reports, email addresses, URLs and anything else a person types never leave the device.
- **No duplicates of what Firebase, GA4 or AdMob already collect.** `first_open`, `session_start`, `screen_view` (from `ScreenHost`), `app_update`, `in_app_purchase`, `ad_impression`, `ad_click` and the `notification_*` events come from the SDKs. The Toolkit reports the steps around them that the SDKs cannot see, such as a donation being started.
- **Report outcomes, not taps.** A setting is reported once its new value is stored, a permission once Android has answered, a review request once Play has answered. A tap that leads to another page is not reported, because that page's own `screen_view` already counts the visit.
- **Once per meaningful moment.** Recomposition, scrolling back, rotation and the screen animating never send an event again. A new visit to a screen counts afresh, as `screen_view` does.
- **Only what is certain.** An entry point or a user property is reported only when the app can read it reliably. When it cannot, nothing is sent rather than a guess.
- **Consent is applied centrally.** Features never check consent themselves. With usage and diagnostics turned off, nothing is collected. Turning analytics off is not reported, since that would send one more event against the person's choice.

## How events reach GA4

```text
Feature UI or ViewModel
        ↓  AnalyticsEvent (name, params, items)
TelemetryRepository            :library:core:telemetry
        ↓
FirebaseTelemetryRepository    :library:integration:firebase
        ↓  validates names, limits and values; drops everything on Firebase Test Lab
Firebase Analytics → GA4 → BigQuery export
```

`AnalyticsEvent` holds a name, parameters as `AnalyticsValue`s (`Str`, `LongVal`, `DoubleVal`, `Bool`) and an optional list of `AnalyticsItem`s. Items are sent as GA4's `items` array, so GA4's built-in item dimensions (Item ID, Item name, Item category, Item category 2, Item list ID, Item list name) and metrics (Items viewed in list, Items clicked in list) work with no setup. An event carries at most 200 items.

`FirebaseTelemetryRepository` rejects names that break GA4's rules, trims values to GA4's limits and never forwards an event with a reserved prefix (`firebase_`, `google_`, `ga_`).

### Firebase Test Lab and Play pre-launch reports

Google Play runs every release on Test Lab devices for its pre-launch report. Those robots open screens, tap buttons and change settings, and their sessions used to reach GA4 as real users. Since this release the Toolkit recognises Test Lab and sends no analytics from it:

- `SettingsTestLabLocalDataSource` reads the system setting `firebase.test.lab`, which Test Lab sets to `"true"` on its devices. A failure to read it counts as not Test Lab.
- `FirebaseStartup` turns Analytics collection off on Test Lab before the first event.
- `FirebaseTelemetryRepository` keeps it off whatever the consent says, and drops events, screen views and user properties there.

Crashlytics, Performance and DebugView are untouched. A crash on a pre-launch device still reaches Crashlytics, and a debug device that is not a Test Lab device still shows in DebugView.

### Operations are diagnostics, not analytics

`LoggedScreenViewModel` records each ViewModel operation as a Crashlytics breadcrumb (`vm_op_start`) and each failure as a breadcrumb (`vm_op_error`) plus a non-fatal report carrying the ViewModel and action. These used to be GA4 events too. In production they were 38% of all events and answered no product question, so they now go to Crashlytics only. A failure is still visible in GA4 when a screen shows it, through `screen_state`.

## Screens

### `screen_view`

Sent by `ScreenHost` for each visit, once the destination is resumed. A configuration change, an overlay or a cancelled back gesture does not start a new visit. Leaving the screen, putting the app in the background or process death does.

| Parameter      | Value                                                    |
|----------------|----------------------------------------------------------|
| `screen_name`  | The `TrackedScreen` name, such as `Settings`             |
| `screen_class` | The `TrackedScreen` class name, such as `SettingsScreen` |

Firebase adds `firebase_previous_screen` and `firebase_previous_class`, which is how navigation paths between screens are read (see the path exploration in the setup guide).

Toolkit screens report under these names:

| Screen name           | Screen class                | Feature                                |
|-----------------------|-----------------------------|----------------------------------------|
| `Startup`             | `StartupScreen`             | startup                                |
| `Onboarding`          | `OnboardingScreen`          | onboarding                             |
| `Settings`            | `SettingsScreen`            | settings                               |
| `Theme`               | `ThemeSettingsScreen`       | theme                                  |
| `DisplaySettings`     | `DisplaySettingsScreen`     | display                                |
| `AdsSettings`         | `AdsSettingsScreen`         | ads                                    |
| `Privacy`             | `PrivacyScreen`             | privacy                                |
| `UsageAndDiagnostics` | `UsageAndDiagnosticsScreen` | diagnostics                            |
| `Permissions`         | `PermissionsScreen`         | permissions                            |
| `AdvancedSettings`    | `AdvancedSettingsScreen`    | advanced                               |
| `DeveloperOptions`    | `DeveloperOptionsScreen`    | developer                              |
| `About`               | `AboutScreen`               | about                                  |
| `Licenses`            | `LicensesScreen`            | licenses                               |
| `Changelog`           | `ChangelogDialog`           | changelog                              |
| `Help`                | `FaqScreen`                 | faq (kept under its earlier name)      |
| `IssueReporter`       | `IssueReporterContent`      | issue reporter                         |
| `Support`             | `SupportComposable`         | support (kept under its earlier class) |

### `screen_state`

Sent when a screen shows an error or has nothing to show. Loading and showing content are not reported: every visit loads, and a visit that shows content is the `screen_view` itself.

| Parameter | Value                    |
|-----------|--------------------------|
| `screen`  | The `TrackedScreen` name |
| `state`   | `error` or `no_data`     |

Each visit reports a state once, and again only after it changed in between, so an error that comes back after a recovery counts again. A custom `TrackedStatus` can report a state of its own by overriding `isReported`.

## Entering the app

### `app_entry`

Sent by `ShellHost` when the app is opened by an intent whose origin is certain: on a cold start and for each new intent that reaches the running app. Opening the app from Recents or returning from the background opens nothing new and is not reported; `session_start` counts those.

| Parameter     | Value                                                                                      |
|---------------|--------------------------------------------------------------------------------------------|
| `entry_point` | `launcher`, `notification`, `deep_link`, or the entry point the app gave its own deep link |

- `notification`: the intent carries the `google.message_id` extra that Firebase Cloud Messaging puts on a notification tap.
- An app's deep link: `DeepLinkBuilder.action(action, entryPoint = "…")` names it. The Toolkit's own App info shortcut to the app preferences reports `app_settings`. A deep link without a name of its own reports `deep_link`.
- `launcher`: `ACTION_MAIN` with `CATEGORY_LAUNCHER`.
- Anything else, such as a widget the app did not map, sends nothing.

### `permission_request`

Sent from the startup screen when Android answers its permission prompt, once per permission asked.

| Parameter    | Value                                                                              |
|--------------|------------------------------------------------------------------------------------|
| `screen`     | `Startup`                                                                          |
| `permission` | The permission's name after its last dot, lower case, such as `post_notifications` |
| `result`     | `granted` or `denied`                                                              |

## Onboarding

| Event                  | When                             | Parameters                                                                                   |
|------------------------|----------------------------------|----------------------------------------------------------------------------------------------|
| `tutorial_begin`       | Onboarding starts                | `screen` = `Onboarding`                                                                      |
| `onboarding_step_view` | A page is shown                  | `screen`, `step_index` (0-based), `page_key`, `direction` (`initial`, `forward`, `backward`) |
| `tutorial_complete`    | Onboarding finishes              | `screen`, `method` (`done` or `skip`), `step_index` and `page_key` of the page it ended on   |
| `settings_change`      | A theme choice on the theme page | see [Settings](#settings-and-customization), with `screen` = `Onboarding`                    |

`tutorial_begin` and `tutorial_complete` are GA4 recommended events, so the onboarding funnel works in GA4's funnel exploration with no setup. `method` is a built-in dimension.

## Settings and customization

One event covers every stored setting the Toolkit owns, so a single set of custom dimensions describes all of them and they can be compared across screens.

### `settings_change`

Sent once the new value is stored. A failed write sends nothing and shows an error instead.

| Parameter       | Value                                                                                   |
|-----------------|-----------------------------------------------------------------------------------------|
| `screen`        | The screen the change was made on                                                       |
| `setting`       | A stable key, from the table below                                                      |
| `setting_value` | `true` or `false` for a switch, otherwise a stable identifier; never a translated label |

`setting_value` is not called `value` because GA4 reads `value` as an amount of money.

| `setting`                                   | `setting_value`                                                           | Screens                                  |
|---------------------------------------------|---------------------------------------------------------------------------|------------------------------------------|
| `theme_mode`                                | `follow_system`, `light`, `dark`                                          | `Theme`, `Onboarding`, `DisplaySettings` |
| `amoled_mode`                               | `true`, `false`                                                           | `Theme`, `Onboarding`                    |
| `palette`                                   | a static palette ID such as `blue` or `christmas`, or `dynamic_<variant>` | `Theme`, `Onboarding`                    |
| `weather_effect`                            | the effect's name in lower case, such as `snowfall`                       | `Theme`                                  |
| `dynamic_color`                             | `true`, `false`                                                           | `DisplaySettings`                        |
| `bouncy_buttons`                            | `true`, `false`                                                           | `DisplaySettings`                        |
| `bottom_bar_labels`                         | `true`, `false`                                                           | `DisplaySettings`                        |
| `app_language`                              | a BCP 47 language tag from the app's list, such as `de`                   | `DisplaySettings`                        |
| `startup_page`                              | the route ID the app gave the page                                        | `DisplaySettings`                        |
| `display_ads`                               | `true`, `false`                                                           | `AdsSettings`                            |
| `reduce_ads`                                | `true`, `false`                                                           | `AdsSettings`                            |
| `usage_and_diagnostics`                     | `true` (turning it off is not reported)                                   | `UsageAndDiagnostics`                    |
| a developer option, such as `top_bar_style` | the enum value in lower case, `true`/`false`, a number, or `custom`       | `DeveloperOptions`                       |
| `developer_options`                         | `reset`                                                                   | `DeveloperOptions`                       |

The consent switches (analytics storage, ad storage, ad user data, ad personalization) report nothing. Neither does opening the ads privacy form.

An app reports its own settings through `logSettingChange(screen, setting, value)` and the shared keys in `SettingsAnalytics.Settings`.

### `external_link_open`

Sent when a person leaves the app for a link.

| Parameter | Value                                      |
|-----------|--------------------------------------------|
| `screen`  | The screen the link is on                  |
| `link`    | A stable key; the URL itself is never sent |

| `link`                                                                              | Screen        |
|-------------------------------------------------------------------------------------|---------------|
| `privacy_policy`, `terms_of_service`, `code_of_conduct`, `legal_notices`, `license` | `Privacy`     |
| `play_store`, `beta_program`, `privacy_policy`, `terms_of_service`                  | `Help` (menu) |
| `web_ad`                                                                            | `Support`     |
| `learn_more`                                                                        | `AdsSettings` |

An app reports its own through `logExternalLink(screen, link)`, or `externalLinkEvent(screen, link)` as a component's `ga4Event`.

### Theme user properties

Set by `ShellHost` when the app starts and whenever the appearance changes, so every event can be split by the look the person uses.

| User property   | Value                                                                              |
|-----------------|------------------------------------------------------------------------------------|
| `theme_mode`    | `follow_system`, `light`, `dark`                                                   |
| `dynamic_color` | `true`, `false`; `unsupported` below Android 12                                    |
| `amoled_mode`   | `true`, `false`                                                                    |
| `palette`       | `dynamic_<variant>` when wallpaper colours are on, otherwise the static palette ID |
| `app_language`  | the app's own language as a BCP 47 tag, or `system` when it follows Android        |

An app keeps its own user properties under other names. GA4 allows 25 user-scoped custom dimensions; the Toolkit uses five.

### Seasonal themes

| Event                       | When                                                            | Parameters                                                                             |
|-----------------------------|-----------------------------------------------------------------|----------------------------------------------------------------------------------------|
| `holiday_greeting_answered` | The person answers the holiday greeting                         | `season` (such as `christmas`), `choice` (`use_holiday_theme` or `keep_current_theme`) |
| `unlock_achievement`        | The version-tap easter egg on About is found for the first time | `achievement_id` = `seasonal_themes`                                                   |

## Help, feedback and support

### Help (`select_content`)

| `content_type`    | `item_id`                           | Extra parameters                            | When                                             |
|-------------------|-------------------------------------|---------------------------------------------|--------------------------------------------------|
| `faq_item`        | the question's ID                   | `faq_position` (0-based), `screen` = `Help` | A question is opened; closing it is not reported |
| `feedback_option` | `request_feature` or `leave_review` | `screen`                                    | An option of the feedback sheet is chosen        |
| `support`         | `contact_us`                        | `screen`                                    | The contact card is chosen                       |

### `in_app_review`

Sent when Google Play answers a request for its in-app review.

| Parameter | Value                                                                                  |
|-----------|----------------------------------------------------------------------------------------|
| `trigger` | `automatic` (the app asked on its own) or `user` (the person asked, such as from Help) |
| `outcome` | `launched`, `not_eligible`, `unavailable`, `failed`                                    |

Play does not say whether its sheet was shown or what the person did, so `launched` means the flow was handed to Play. An automatic request that was not eligible is not reported: apps check on every session, so those would only count sessions. Apps report through `logInAppReview(trigger, outcome)`.

### `issue_report_send`

Sent when a tap on Send in the issue reporter ends.

| Parameter | Value                                                                                                                                               |
|-----------|-----------------------------------------------------------------------------------------------------------------------------------------------------|
| `result`  | `sent`, `failed`, the first invalid field (top first, such as `title_missing`, `description_too_short`, `email_invalid`), `cooldown` or `duplicate` |

The report's text, its length and the email are never sent.

### Donations (`begin_checkout`, `donation_result`)

Firebase records `in_app_purchase`, with its value and currency, for every purchase Google Play processes. A manual `purchase` would count every donation twice, so the Toolkit reports only the steps around it.

| Event             | When                                               | Parameters                                                                                                                        |
|-------------------|----------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------|
| `begin_checkout`  | A tier is chosen and Play's purchase flow launches | `product_id`, `value` and `currency` when Play gave a price, and one item (`item_id` = the product, `item_category` = `donation`) |
| `donation_result` | The purchase flow ends                             | `product_id`, `outcome` (`success`, `pending`, `cancelled`, `failed`)                                                             |

## Updates

### `in_app_update`

Sent when Google Play's in-app update answers with an update.

| Parameter | Value                                                                                                                  |
|-----------|------------------------------------------------------------------------------------------------------------------------|
| `outcome` | `started` (the update flow was shown), `not_allowed` (an update exists but cannot be installed in the app) or `failed` |

No update, or a host that was not ready, says nothing about updates and is not reported. Firebase's automatic `app_update` counts installed updates. Apps report through `logInAppUpdate(result)`.

## Navigation drawer

A drawer action can carry an `analyticsEvent`, sent when it is tapped (`DrawerBuilder.action(…, analyticsEvent = …)`). The Toolkit's Share action sends the recommended `share` event with `method` = `share_sheet` and `content_type` = `app`. Drawer entries that open a page send nothing: the page's `screen_view` counts the visit.

## Item exposure: what people actually see

`rememberItemListExposure(itemListId, itemListName)` and `Modifier.trackExposure(exposure, item)` report which items of a list people saw, as GA4's recommended `view_item_list` with an `items` array.

- An item counts as seen once at least half of it has stayed on screen for one second (`ItemListExposureConstants.SETTLE_MILLIS`, `MIN_VISIBLE_FRACTION`). A fast scroll that passes over it does not count.
- Items that appear together go in one event.
- Each item is reported at most once per visit of the screen around it. Recomposition, scrolling back, rotation and the entrance animation do not send it again. A new visit, such as coming back from another tab or the background, counts it afresh.
- The visit is the `ScreenHost` visit, kept in the destination's ViewModel store, so a rotation keeps it.

| Parameter                        | Value                                                                                            |
|----------------------------------|--------------------------------------------------------------------------------------------------|
| `item_list_id`, `item_list_name` | The list                                                                                         |
| `items[]`                        | Each item seen: `item_id`, `item_name`, `item_category`, `item_category2`, `index`, and the list |

The "Items viewed in list" metric then counts how often each item was seen, by list, with no custom-dimension setup. `logViewItemList` stays for a list reported as a whole.

## Recommended-event helpers

`core.ui.analytics` has typed helpers for GA4's recommended events, so an app's events match the names and parameters GA4's reports expect: `logTutorialBegin`, `logTutorialComplete`, `logSearch`, `logSelectContent`, `logShare`, `logViewItem`, `logViewItemList`, `logUnlockAchievement`.

## What is deliberately not reported

| Not reported                                                           | Why                                                                  |
|------------------------------------------------------------------------|----------------------------------------------------------------------|
| `vm_op_start`, `vm_op_error`                                           | Crash diagnostics; Crashlytics breadcrumbs and non-fatals carry them |
| `screen_state` `loading` and `success`                                 | Every visit loads; a visit with content is the `screen_view`         |
| Taps that open another page                                            | The page's `screen_view` counts the visit                            |
| Closing a FAQ question, closing a sheet                                | Says nothing a reader could act on                                   |
| Consent switches, the privacy form, turning analytics off              | Consent choices are not product analytics                            |
| Search queries in settings or tabs                                     | Typed text                                                           |
| Issue report text, length or email                                     | Personal data                                                        |
| Purchases, ad impressions and clicks, notifications, installed updates | Firebase and AdMob already report them                               |
| Copying build details on About                                         | Says nothing about how the app is used                               |

## Where it lives

| Module                          | Analytics code                                                                                                                           |
|---------------------------------|------------------------------------------------------------------------------------------------------------------------------------------|
| `:library:core:telemetry`       | `AnalyticsEvent`, `AnalyticsItem`, `AnalyticsValue`, `TrackedScreen`, `TelemetryRepository`                                              |
| `:library:core:ui`              | `ScreenHost`, `ScreenVisitTracker`, `TrackedStatus`, `ItemListExposure`, `trackExposure`, `SettingsAnalytics`, recommended-event helpers |
| `:library:integration:firebase` | `FirebaseTelemetryRepository`, `SettingsTestLabLocalDataSource`, `FirebaseStartup`                                                       |
| `:library:integration:review`   | `InAppReviewAnalytics`, `logInAppReview`                                                                                                 |
| `:library:integration:update`   | `InAppUpdateAnalytics`, `logInAppUpdate`                                                                                                 |
| `:library:navigation`           | `DeepLinkBuilder` entry points, drawer `analyticsEvent`                                                                                  |
| `:library:shell`                | `ShellAnalytics`: `app_entry` and the theme user properties                                                                              |
| `:library:feature:*`            | Each feature's `ui/analytics` package                                                                                                    |

## Testing analytics

`FakeTelemetryRepository` from `:library:core:testing` records everything sent:

- `loggedEvents` and `loggedScreenViews`: the analytics events and screen views.
- `userProperties`: the user properties set, by name.
- `startedOperations()` and `failedOperations()`: the `vm_op_start` and `vm_op_error` breadcrumbs, with their action, ViewModel and attributes.
- `breadcrumbs`, `nonFatals`, `viewModelErrors`: the Crashlytics side.

To watch events on a device, enable debug mode and open DebugView in GA4:

```bash
adb shell setprop debug.firebase.analytics.app <application id>
```

```bash
adb shell setprop debug.firebase.analytics.app .none.
```
