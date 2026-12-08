# Production analytics compared with this release

What the production release `26.11.04` (commit `df9fe4437` on `master`) sends, what this release sends instead, and how to compare the two in GA4 and BigQuery without misreading a change in instrumentation as a change in behaviour.

The figures quoted come from the production property's export for 27 July to 24 October 2026: 73,933 events in total.

## Summary

|                                          | `26.11.04`                                                                                                                                                                     | This release                                                                          |
|------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------|
| ViewModel operations in GA4              | `vm_op_start` (28,262 events, 38% of all) and `vm_op_error`                                                                                                                    | None: Crashlytics breadcrumbs only                                                    |
| `screen_state`                           | Every label: `loading`, `success`, `no_data`, `error` (9,680 events)                                                                                                           | `error` and `no_data` only                                                            |
| Settings                                 | Five event names (`settings_preference_toggle`, `settings_preference_view`, `settings_theme_switch`, `settings_action`, `select_content`) with different parameters per screen | `settings_change` for every stored change, `external_link_open` for links             |
| Tool cards                               | Not reported; one catalogue `view_item_list` per screen lifetime                                                                                                               | `view_item_list` per card actually seen, per visit, by workspace                      |
| Tool use                                 | `tool_used` with `tool_id`, `workspace`                                                                                                                                        | Adds `surface` (`card` or `sheet`)                                                    |
| Tool opening                             | `tool_opened` with `tool_id`, `workspace`                                                                                                                                      | Adds `source` (`card` or `search`)                                                    |
| How the app was opened                   | Not reported                                                                                                                                                                   | `app_entry` with `entry_point`                                                        |
| User properties                          | None                                                                                                                                                                           | Five appearance properties, plus `qs_tiles_added` and `start_workspace` in the sample |
| Reviews and updates                      | Not reported                                                                                                                                                                   | `in_app_review`, `in_app_update`                                                      |
| Permissions                              | Not reported                                                                                                                                                                   | `permission_request`                                                                  |
| Issue reports                            | `settings_action` (`action_name` = `send_issue`) with `validation_failure`, `title_length`, `description_length`                                                               | `issue_report_send` with `result` only                                                |
| Firebase Test Lab and pre-launch devices | Reported as users                                                                                                                                                              | Not reported                                                                          |

## Event by event

### Kept unchanged

These events, their parameters and their values are the same, so their series continue across the release:

`screen_view` (every screen name and class), `tutorial_begin`, `onboarding_step_view`, `holiday_greeting_answered`, `unlock_achievement`, `donation_result`, `tool_cycle_finished`, `quick_settings_tile_request`, `post_score`, `components_click`, `select_content` for `faq_item`, `feedback_option`, `support` and `tile_setup`.

### Changed

| Event                          | `26.11.04`                                                                                                                                                                                     | This release                                                                                                                            | Comparing                                                            |
|--------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------|
| `screen_state`                 | All four labels, on every status change                                                                                                                                                        | `error` and `no_data`, once per visit until the state changes                                                                           | Compare `state` in (`error`, `no_data`) only                         |
| `tool_opened`                  | `tool_id`, `workspace`                                                                                                                                                                         | adds `source`                                                                                                                           | Counts compare directly                                              |
| `tool_used`                    | `tool_id`, `workspace`                                                                                                                                                                         | adds `surface`                                                                                                                          | Counts compare directly                                              |
| `tutorial_complete`            | `method` (`done` or `skip`), step, page, plus a separate `settings_action` `skip`                                                                                                              | the same, without the separate action                                                                                                   | Counts compare directly                                              |
| `begin_checkout`               | `product_id`, `value`, `currency`                                                                                                                                                              | adds one item, category `donation`                                                                                                      | Counts compare directly                                              |
| `view_item_list` (Quick Tools) | Once per screen lifetime, `item_list_id` = `all` (`quick_tools_catalog`); once per filter tap with the filter as the list                                                                      | Once per card seen per visit, `item_list_id` = `quick_tools`, `measure` or `play`, with items                                           | **Not comparable**: a different question. Filter on the new list IDs |
| `view_item_list` (More apps)   | `more_apps`, no items                                                                                                                                                                          | the same list, with every app as an item                                                                                                | Event counts compare; items are new                                  |
| `app_card_interaction`         | `source`, `interaction`, `package_name`, `app_name`, `app_category_id`, `app_category_label`, `interaction_context`; `interaction` also `opendetailsbottomsheet` and `closedetailsbottomsheet` | `source`, `interaction`, `package_name`, `app_category_id`; `addfavorite`, `removefavorite`, `openinplaystore`, `openinstalledapp` only | Compare those four interactions by `package_name`                    |

### Replaced

| `26.11.04`                                                                                                                                                          | This release                                                                              |
|---------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------|
| `vm_op_start`, `vm_op_error`                                                                                                                                        | Crashlytics breadcrumbs (`vm_op_start`, `vm_op_error`) and non-fatal reports              |
| `settings_preference_toggle`                                                                                                                                        | `settings_change` (`setting`, `setting_value` = `true`/`false`)                           |
| `settings_theme_switch`                                                                                                                                             | `settings_change` (`setting` = `theme_mode`)                                              |
| `settings_preference_view` for a link (privacy policy, terms, store listing, web ad, learn more)                                                                    | `external_link_open` (`link`)                                                             |
| `settings_preference_view` for a row that opens a page                                                                                                              | Nothing: the page's `screen_view`                                                         |
| `settings_action` (`action_name` = `send_issue`)                                                                                                                    | `issue_report_send` (`result`)                                                            |
| `settings_action` for theme customization in onboarding (`theme_customized`)                                                                                        | `settings_change` with `screen` = `Onboarding`                                            |
| `settings_action` for Help menu links (`menu_play_store`, `menu_beta_program`, `menu_privacy_policy`, `menu_terms_of_service`)                                      | `external_link_open` (`play_store`, `beta_program`, `privacy_policy`, `terms_of_service`) |
| `select_content` for a category (`tile_category`)                                                                                                                   | Nothing: the workspaces have no collapsible categories                                    |
| `view_item` and `app_card_interaction` `opendetailsbottomsheet` for an app (More apps)                                                                              | `select_item` with the app as the item                                                    |
| `select_content` `developer_page` (More apps View all)                                                                                                              | `external_link_open` (`link` = `developer_page`)                                          |
| `settings_action` `store_listing_opened` (Help)                                                                                                                     | `in_app_review` (`trigger` = `user`, `outcome`)                                           |
| `settings_action` for Help actions (`feedback_sheet_opened`, `feedback_sheet_dismissed`, `show_more_questions`, `retry_load`, `menu_version_info`, `menu_licenses`) | Nothing; the feedback options keep their `select_content`                                 |

### Removed

| `26.11.04`                                                                                                                                                                          | Why                                                                                          |
|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------|
| `settings_action` for steps back, skip taps, retries, dialogs opened, sheets opened or closed, licence and version rows, `show_more_questions`, `toggle_device_info`, `clear_cache` | Interface taps a reader cannot act on; outcomes and page views cover them                    |
| `select_content` for a donation tier                                                                                                                                                | `begin_checkout` is the same tap                                                             |
| Consent and privacy-form events (`advanced_privacy_settings`, `personalized_ads`)                                                                                                   | Consent choices are not product analytics                                                    |
| Turning usage and diagnostics off                                                                                                                                                   | One more event against the person's choice                                                   |
| `title_length`, `description_length`, `validation_failure`                                                                                                                          | Personal-adjacent detail; `result` says what stopped the report                              |
| `app_name`, `app_category_label`, `interaction_context`                                                                                                                             | The first two change with the person's language; the context said nothing the source did not |
| `app_card_interaction` `closedetailsbottomsheet`                                                                                                                                    | Closing says nothing a reader could act on                                                   |

### Added

`app_entry`, `permission_request`, `settings_change`, `external_link_open`, `in_app_review`, `in_app_update`, `issue_report_send`, `select_item`, `share` (More apps and the drawer), and the user properties `theme_mode`, `dynamic_color`, `amoled_mode`, `palette`, `app_language`, `qs_tiles_added`, `start_workspace`.

## What changes in the totals

Expect these differences in the first weeks of the new release. None of them is a change in how people use the app.

- **Events per user drop by roughly half.** `vm_op_start` alone was 38% of all events, and most `screen_state` events were `loading` or `success`.
- **Key event rate changes** once `session_start`, `view_item_list` and `view_item` stop being key events (see [setup, step 4](ga4-bigquery-setup.md#4-key-events)). Compare key events by name, not the overall rate.
- **`view_item_list` rises.** It now counts cards seen per visit instead of one catalogue load per screen lifetime.
- **Users drop slightly.** Pre-launch robots on Test Lab devices are no longer counted. In the production export, one device model (IN2025) alone accounted for 62 users, and Paid Search showed 72 users with none of them new, both typical of automated traffic.
- **Engagement time per session may rise a little**, because robot sessions were short.

## Comparing releases

1. Split by **App version** (a comparison on standard reports, a breakdown in explorations, or `app_info.version` in BigQuery). Users on `26.11.04` and on the new release are measured differently for as long as both are in use.
2. Compare like with like:
   - Tool use: `tool_used` and `tool_opened` counts per `tool_id` compare across releases. Their new parameters (`surface`, `source`) only exist from this release.
   - Errors: `screen_state` with `state` in (`error`, `no_data`).
   - Onboarding: `tutorial_begin` → `tutorial_complete`.
   - Donations: `begin_checkout`, `donation_result`, `in_app_purchase`.
   - Retention: GA4's cohort and retention reports, which rest on `first_open` and `session_start` and are unaffected.
3. Use the event-volume query from the [setup guide](ga4-bigquery-setup.md#event-volume-per-release) after every release to catch instrumentation changes early.

## Reading older data

Data from `26.11.04` and earlier contains Firebase Test Lab traffic. To leave it out of a BigQuery analysis of older data, exclude the device models Google's pre-launch report uses and users who never had a second session:

```sql
WHERE NOT (device.mobile_model_name IN ('IN2025') AND app_info.version <= '26.11.04')
```

Extend the list with the models your own pre-launch reports show (Play Console → Test and release → Pre-launch report → Details → Devices).

Custom dimensions registered now are not retroactive: the new dimensions show nothing for dates before they were created, even for events that already carried the parameter. BigQuery keeps every parameter, so older data can still be read there.
