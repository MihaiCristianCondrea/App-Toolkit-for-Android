# GA4 and BigQuery setup

How to configure a Google Analytics 4 property for App Toolkit's events and the sample app's, and how to export and query them in BigQuery. The events themselves are described in [app-toolkit-analytics.md](app-toolkit-analytics.md) and [sample-analytics.md](sample-analytics.md).

Nothing here is applied automatically. Each step is a change you make in the GA4 or Google Cloud console. Do them **before** the release that sends the new events reaches users: custom dimensions are not retroactive, so an event parameter is only readable in GA4's reports from the day its dimension exists. (The BigQuery export keeps every parameter regardless.)

Menu paths are those of the GA4 console in December 2026. All of them start at **Admin** (the gear icon, bottom left) with the right property selected.

## 1. Property settings

| Setting                  | Where                                                                                | Value                                                                                                        |
|--------------------------|--------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------|
| Data retention           | Admin → Data collection and modification → Data retention                            | **14 months** for event data and user data. Explorations can only look back as far as this.                  |
| Reset on new activity    | same page                                                                            | **On**                                                                                                       |
| Session timeout          | Admin → Data streams → (the Android stream) → Configure tag settings, or the default | Keep the default (30 minutes). The app does not change it.                                                   |
| Developer traffic filter | Admin → Data collection and modification → Data filters                              | Keep the default **Developer traffic** filter, set to **Active**, so DebugView sessions stay out of reports. |
| Reporting identity       | Admin → Data display → Reporting identity                                            | **Blended** (default)                                                                                        |

Firebase Test Lab and Play pre-launch devices no longer send analytics, so no filter is needed for them in data collected by releases after `26.11.04`. Data from `26.11.04` and earlier still contains them; see [production-comparison.md](production-comparison.md#reading-older-data).

## 2. Custom dimensions

Admin → Data display → **Custom definitions** → **Custom dimensions** tab → **Create custom dimension**. For each row: type the dimension name, choose the scope, then type the event parameter or user property exactly as shown. Leave the description optional or copy the one below.

The parameters that GA4 already understands need no registration: `screen_name`, `screen_class`, `method`, `content_type`, `search_term`, `achievement_id`, `character`, `value`, `currency`, `item_list_id`, `item_list_name` and every `items[]` field. Firebase's `firebase_previous_screen` is read through path exploration and the BigQuery export rather than as a dimension.

### Event-scoped: App Toolkit (18)

| Dimension name       | Event parameter | Used by                                                                                                                                       | Description                                 |
|----------------------|-----------------|-----------------------------------------------------------------------------------------------------------------------------------------------|---------------------------------------------|
| Toolkit screen       | `screen`        | `screen_state`, `settings_change`, `external_link_open`, `permission_request`, onboarding events, Help's `select_content`, `components_click` | The screen an event happened on             |
| Screen state         | `state`         | `screen_state`                                                                                                                                | `error` or `no_data`                        |
| Setting              | `setting`       | `settings_change`                                                                                                                             | Which setting changed                       |
| Setting value        | `setting_value` | `settings_change`                                                                                                                             | The value it changed to                     |
| External link        | `link`          | `external_link_open`                                                                                                                          | Which link was opened                       |
| Entry point          | `entry_point`   | `app_entry`                                                                                                                                   | How the app was opened                      |
| Permission           | `permission`    | `permission_request`                                                                                                                          | Which permission was asked                  |
| Result               | `result`        | `permission_request`, `issue_report_send`                                                                                                     | How a request or a send ended               |
| Outcome              | `outcome`       | `in_app_review`, `in_app_update`, `donation_result`, `tool_cycle_finished`, `quick_settings_tile_request`                                     | How a flow ended                            |
| Review trigger       | `trigger`       | `in_app_review`                                                                                                                               | `automatic` or `user`                       |
| Onboarding step      | `step_index`    | `onboarding_step_view`, `tutorial_complete`                                                                                                   | The page's position, from 0                 |
| Onboarding page      | `page_key`      | `onboarding_step_view`, `tutorial_complete`                                                                                                   | The page                                    |
| Onboarding direction | `direction`     | `onboarding_step_view`                                                                                                                        | `initial`, `forward`, `backward`            |
| FAQ position         | `faq_position`  | `select_content` (`faq_item`)                                                                                                                 | The question's position, from 0             |
| Selected item ID     | `item_id`       | `select_content`, `share`                                                                                                                     | What was selected or shared                 |
| Product ID           | `product_id`    | `begin_checkout`, `donation_result`                                                                                                           | The donation tier                           |
| Season               | `season`        | `holiday_greeting_answered`                                                                                                                   | The holiday                                 |
| Holiday choice       | `choice`        | `holiday_greeting_answered`                                                                                                                   | `use_holiday_theme` or `keep_current_theme` |

### Event-scoped: sample app (10)

| Dimension name      | Event parameter   | Used by                                           | Description                      |
|---------------------|-------------------|---------------------------------------------------|----------------------------------|
| Tool                | `tool_id`         | `tool_opened`, `tool_used`, `tool_cycle_finished` | The tool                         |
| Workspace           | `workspace`       | `tool_opened`, `tool_used`, `tool_cycle_finished` | `quick_tools`, `measure`, `play` |
| Source              | `source`          | `tool_opened`, `app_card_interaction`             | Where it was opened from         |
| Use surface         | `surface`         | `tool_used`                                       | `card` or `sheet`                |
| Quick Settings tile | `tile_id`         | `quick_settings_tile_request`                     | The tile requested               |
| App interaction     | `interaction`     | `app_card_interaction`                            | What was done with the app       |
| App package         | `package_name`    | `app_card_interaction`                            | The app                          |
| App category        | `app_category_id` | `app_card_interaction`                            | The app's category               |
| Component           | `component`       | `components_click`                                | Showcase component               |
| Component variant   | `variant`         | `components_click`                                | Its variant                      |

That is 28 of the 50 event-scoped dimensions a standard property allows. Another app built on the Toolkit registers the 18 Toolkit rows and its own.

### User-scoped (7)

| Dimension name             | User property     | Description                                                   |
|----------------------------|-------------------|---------------------------------------------------------------|
| Theme mode                 | `theme_mode`      | `follow_system`, `light`, `dark`                              |
| Dynamic color              | `dynamic_color`   | `true`, `false`, `unsupported`                                |
| AMOLED mode                | `amoled_mode`     | `true`, `false`                                               |
| Palette                    | `palette`         | Static palette ID or `dynamic_<variant>`                      |
| In-app language            | `app_language`    | BCP 47 tag or `system` (GA4's own *Language* is the device's) |
| Quick Settings tiles added | `qs_tiles_added`  | Sample: tiles in the panel                                    |
| Start workspace            | `start_workspace` | Sample: the tab the app opens on                              |

The first five come from App Toolkit; the last two from the sample. A standard property allows 25.

## 3. Custom metrics

Admin → Data display → Custom definitions → **Custom metrics** tab → **Create custom metric**.

| Metric name   | Scope | Event parameter | Unit of measurement | Description                                                  |
|---------------|-------|-----------------|---------------------|--------------------------------------------------------------|
| Reaction time | Event | `score`         | Milliseconds        | `post_score` from Reaction Test; average it, lower is better |

Everything else is counted with built-in metrics: Event count, Total users, Items viewed in list, Items clicked in list, Purchase revenue and so on.

## 4. Key events

Admin → Data display → **Events**. Turn the **Mark as key event** star on or off.

| Event               | Key event     | Why                                                                                    |
|---------------------|---------------|----------------------------------------------------------------------------------------|
| `first_open`        | Yes (default) | A new install                                                                          |
| `in_app_purchase`   | Yes           | A donation Play processed, with revenue                                                |
| `tutorial_complete` | Yes           | Onboarding finished                                                                    |
| `tool_used`         | Yes (sample)  | The app delivered what it is for                                                       |
| `session_start`     | **No**        | Production marks it; it counts sessions, not outcomes, and inflates the key event rate |
| `view_item_list`    | **No**        | Production marks it; it is now card exposure, a step before an outcome                 |
| `view_item`         | **No**        | Production marks it; the sample no longer sends it (`select_item` replaced it)         |

Optional key events built from existing events, under Admin → Data display → Events → **Create event** → Create:

| New event name      | Matching conditions                                                                | Mark as key event |
|---------------------|------------------------------------------------------------------------------------|-------------------|
| `issue_report_sent` | `event_name` equals `issue_report_send` **and** `result` equals `sent`             | Yes               |
| `qs_tile_added`     | `event_name` equals `quick_settings_tile_request` **and** `outcome` equals `added` | Yes (sample)      |

Leave **Copy parameters from the source event** checked for both.

## 5. Explorations

Explore → **Blank** for each. They read the dimensions above, so build them after the release has collected a few days of data.

### Tool funnel (sample)

Technique **Funnel exploration**, **Open funnel** off, steps:

1. *Card seen*: `view_item_list` where Item list ID is one of `quick_tools`, `measure`, `play`.
2. *Tool opened*: `tool_opened`.
3. *Tool used*: `tool_used`.

Breakdown: **Workspace**. To see one tool, add a segment or a filter on **Tool** = the tool, and on step 1 add the parameter condition Item ID = the tool.

### Cards seen and used, per tool (sample)

Technique **Free form**. Rows: **Item list ID**, **Item ID**. Values: **Items viewed in list**. In a second tab, rows: **Tool**, **Use surface**; values: **Event count**, **Total users**; filter Event name = `tool_used`. Comparing the two tables gives use per exposure.

### How people move between workspaces

Technique **Path exploration**. Starting point: **Event name** = `screen_view`, node type **Screen name**. Expand `ToolkitTiles`, `Numbers` and `Play` to see where people go next. For entries from outside the app, start from `app_entry` with breakdown **Entry point**.

### Onboarding

Technique **Funnel exploration**, steps `tutorial_begin` → `onboarding_step_view` (one step per **Onboarding step** value) → `tutorial_complete`. Breakdown on the last step: **Method** (`done` or `skip`).

### What brings people back

Technique **Cohort exploration**. Cohort inclusion: **First touch (acquisition date)**. Return criteria: **Any event**, or `tool_used` for active use. Breakdown: **Start workspace**, then **Quick Settings tiles added**. For the first tool used, use the BigQuery query below; GA4's cohort breakdowns only take user-scoped dimensions.

### Settings and appearance

Technique **Free form**. Rows: **Toolkit screen**, **Setting**, **Setting value**; values: **Event count**, **Total users**; filter Event name = `settings_change`. For the appearance people keep, rows **Theme mode**, **Palette**, **Dynamic color**; value **Total users**.

### Comparing releases

Add **App version** as a comparison (the *Add comparison* button on any report) or as a breakdown in an exploration. See [production-comparison.md](production-comparison.md) for which numbers can be compared across `26.11.04` and later releases.

## 6. BigQuery export

### Link the property

1. In the Google Cloud console, choose or create the project that will hold the data, and make sure billing is enabled or the BigQuery sandbox is acceptable (the sandbox expires tables after 60 days).
2. In GA4: Admin → Product links → **BigQuery links** → **Link**.
3. **Choose a BigQuery project** → pick the project → **Confirm** → **Next**.
4. **Data location**: pick the region you will query from. It cannot be changed later.
5. **Data streams and events**: include the Android stream. Do not exclude any events.
6. **Frequency**: **Daily**. Add **Streaming** only if same-day data is needed; it is billed per GB.
7. **User data**: turn on the daily user export if you want the `users_*` tables (user properties and audiences per user).
8. **Next** → **Submit**.

The first tables appear within 24 hours, in the dataset `analytics_<property ID>`: `events_YYYYMMDD` for each day and `events_intraday_YYYYMMDD` for the current day with streaming. A standard property exports at most one million events a day.

### Queries

Replace `my-project.analytics_123456789` with your project and dataset. Each query reads the last 28 complete days through `_TABLE_SUFFIX`, which keeps the bytes scanned (and the cost) down.

Every query below starts with the two `DECLARE` lines and the `param_str` function shown in the first one; they are left out of the others to keep them short. The helper reads a parameter:

```sql
CREATE TEMP FUNCTION param_str(params ANY TYPE, name STRING) AS (
  (SELECT COALESCE(p.value.string_value, CAST(p.value.int_value AS STRING))
   FROM UNNEST(params) AS p WHERE p.key = name)
);
```

#### Tool funnel: seen, opened, used (sample)

```sql
DECLARE since STRING DEFAULT FORMAT_DATE('%Y%m%d', DATE_SUB(CURRENT_DATE(), INTERVAL 28 DAY));
DECLARE until STRING DEFAULT FORMAT_DATE('%Y%m%d', DATE_SUB(CURRENT_DATE(), INTERVAL 1 DAY));

CREATE TEMP FUNCTION param_str(params ANY TYPE, name STRING) AS (
  (SELECT COALESCE(p.value.string_value, CAST(p.value.int_value AS STRING))
   FROM UNNEST(params) AS p WHERE p.key = name)
);

WITH events AS (
  SELECT * FROM `my-project.analytics_123456789.events_*`
  WHERE _TABLE_SUFFIX BETWEEN since AND until
),
seen AS (
  SELECT item.item_id AS tool_id, item.item_category AS workspace, user_pseudo_id
  FROM events, UNNEST(items) AS item
  WHERE event_name = 'view_item_list'
    AND param_str(event_params, 'item_list_id') IN ('quick_tools', 'measure', 'play')
),
opened AS (
  SELECT param_str(event_params, 'tool_id') AS tool_id, user_pseudo_id
  FROM events WHERE event_name = 'tool_opened'
),
used AS (
  SELECT param_str(event_params, 'tool_id') AS tool_id,
         param_str(event_params, 'surface') AS surface,
         user_pseudo_id
  FROM events WHERE event_name = 'tool_used'
)
SELECT
  s.tool_id,
  ANY_VALUE(s.workspace) AS workspace,
  COUNT(DISTINCT s.user_pseudo_id) AS users_saw_card,
  (SELECT COUNT(DISTINCT user_pseudo_id) FROM opened o WHERE o.tool_id = s.tool_id) AS users_opened,
  (SELECT COUNT(DISTINCT user_pseudo_id) FROM used u WHERE u.tool_id = s.tool_id) AS users_used,
  (SELECT COUNTIF(surface = 'card') FROM used u WHERE u.tool_id = s.tool_id) AS uses_on_card,
  (SELECT COUNTIF(surface = 'sheet') FROM used u WHERE u.tool_id = s.tool_id) AS uses_in_sheet
FROM seen s
GROUP BY s.tool_id
ORDER BY users_saw_card DESC;
```

#### Where tools are opened from (sample)

```sql
SELECT
  param_str(event_params, 'workspace') AS workspace,
  param_str(event_params, 'tool_id') AS tool_id,
  COUNTIF(param_str(event_params, 'source') = 'card') AS from_card,
  COUNTIF(param_str(event_params, 'source') = 'search') AS from_search
FROM `my-project.analytics_123456789.events_*`
WHERE _TABLE_SUFFIX BETWEEN since AND until AND event_name = 'tool_opened'
GROUP BY workspace, tool_id
ORDER BY from_card + from_search DESC;
```

#### Moves between workspaces

```sql
SELECT
  param_str(event_params, 'firebase_previous_screen') AS from_screen,
  param_str(event_params, 'firebase_screen') AS to_screen,
  COUNT(*) AS moves,
  COUNT(DISTINCT user_pseudo_id) AS users
FROM `my-project.analytics_123456789.events_*`
WHERE _TABLE_SUFFIX BETWEEN since AND until
  AND event_name = 'screen_view'
  AND param_str(event_params, 'firebase_screen') IN ('ToolkitTiles', 'Numbers', 'Play')
GROUP BY from_screen, to_screen
ORDER BY moves DESC;
```

`firebase_screen` is the export's name for the screen name.

#### What brings people back: day-7 return by first tool used

```sql
WITH first_use AS (
  SELECT user_pseudo_id,
         ARRAY_AGG(param_str(event_params, 'tool_id') ORDER BY event_timestamp LIMIT 1)[OFFSET(0)] AS first_tool,
         MIN(PARSE_DATE('%Y%m%d', event_date)) AS first_day
  FROM `my-project.analytics_123456789.events_*`
  WHERE _TABLE_SUFFIX BETWEEN FORMAT_DATE('%Y%m%d', DATE_SUB(CURRENT_DATE(), INTERVAL 56 DAY)) AND until
    AND event_name = 'tool_used'
  GROUP BY user_pseudo_id
),
active_days AS (
  SELECT DISTINCT user_pseudo_id, PARSE_DATE('%Y%m%d', event_date) AS day
  FROM `my-project.analytics_123456789.events_*`
  WHERE _TABLE_SUFFIX BETWEEN FORMAT_DATE('%Y%m%d', DATE_SUB(CURRENT_DATE(), INTERVAL 56 DAY)) AND until
    AND event_name = 'session_start'
)
SELECT
  f.first_tool,
  COUNT(DISTINCT f.user_pseudo_id) AS users,
  COUNT(DISTINCT IF(a.day BETWEEN DATE_ADD(f.first_day, INTERVAL 7 DAY)
                                AND DATE_ADD(f.first_day, INTERVAL 13 DAY), f.user_pseudo_id, NULL)) AS returned_week_2,
  SAFE_DIVIDE(
    COUNT(DISTINCT IF(a.day BETWEEN DATE_ADD(f.first_day, INTERVAL 7 DAY)
                                  AND DATE_ADD(f.first_day, INTERVAL 13 DAY), f.user_pseudo_id, NULL)),
    COUNT(DISTINCT f.user_pseudo_id)) AS return_rate
FROM first_use f
LEFT JOIN active_days a USING (user_pseudo_id)
WHERE f.first_day <= DATE_SUB(CURRENT_DATE(), INTERVAL 14 DAY)
GROUP BY f.first_tool
ORDER BY users DESC;
```

The same shape answers return by `start_workspace` or `qs_tiles_added`: take the user property from `user_properties` instead of the first tool.

#### Entry points

```sql
SELECT event_date, param_str(event_params, 'entry_point') AS entry_point,
       COUNT(*) AS entries, COUNT(DISTINCT user_pseudo_id) AS users
FROM `my-project.analytics_123456789.events_*`
WHERE _TABLE_SUFFIX BETWEEN since AND until AND event_name = 'app_entry'
GROUP BY event_date, entry_point
ORDER BY event_date, entries DESC;
```

#### Settings changed, by screen

```sql
SELECT
  param_str(event_params, 'screen') AS screen,
  param_str(event_params, 'setting') AS setting,
  param_str(event_params, 'setting_value') AS setting_value,
  COUNT(*) AS changes,
  COUNT(DISTINCT user_pseudo_id) AS users
FROM `my-project.analytics_123456789.events_*`
WHERE _TABLE_SUFFIX BETWEEN since AND until AND event_name = 'settings_change'
GROUP BY screen, setting, setting_value
ORDER BY changes DESC;
```

#### Appearance people use (latest value per user)

```sql
SELECT up.key AS property, up.value.string_value AS value, COUNT(DISTINCT user_pseudo_id) AS users
FROM `my-project.analytics_123456789.events_*`, UNNEST(user_properties) AS up
WHERE _TABLE_SUFFIX = until
  AND up.key IN ('theme_mode', 'dynamic_color', 'amoled_mode', 'palette', 'app_language',
                 'start_workspace', 'qs_tiles_added')
GROUP BY property, value
ORDER BY property, users DESC;
```

#### Errors and empty screens

```sql
SELECT param_str(event_params, 'screen') AS screen, param_str(event_params, 'state') AS state,
       app_info.version, COUNT(*) AS times, COUNT(DISTINCT user_pseudo_id) AS users
FROM `my-project.analytics_123456789.events_*`
WHERE _TABLE_SUFFIX BETWEEN since AND until AND event_name = 'screen_state'
GROUP BY screen, state, app_info.version
ORDER BY times DESC;
```

#### Event volume per release

```sql
SELECT app_info.version, event_name, COUNT(*) AS events, COUNT(DISTINCT user_pseudo_id) AS users,
       ROUND(COUNT(*) / COUNT(DISTINCT user_pseudo_id), 2) AS events_per_user
FROM `my-project.analytics_123456789.events_*`
WHERE _TABLE_SUFFIX BETWEEN since AND until
GROUP BY app_info.version, event_name
ORDER BY app_info.version DESC, events DESC;
```

This is the query to run after every release: a new event name, a missing one or a jump in events per user shows a change in instrumentation before it shows up as a change in behaviour.

## 7. Checking a release before it ships

1. Install a debug build and turn on debug mode:

   ```bash
   adb shell setprop debug.firebase.analytics.app <application ID>
   ```

2. Open **Admin → Data display → DebugView**, pick the device and walk through: launch from the launcher (`app_entry`), scroll each workspace (`view_item_list` once per card), open a tool from a card and from search (`tool_opened` with `source`), use one on its card and one in its sheet (`tool_used` with `surface`), change a theme setting (`settings_change`).
3. Rotate and scroll back: no new `view_item_list` or `tool_opened` should appear.
4. Turn debug mode off:

   ```bash
   adb shell setprop debug.firebase.analytics.app .none.
   ```

Use the application ID written in `sample/app/build.gradle.kts`. Debug and release builds share it: the sample has no `applicationIdSuffix`.
