# Sample app analytics

The sample app reports everything App Toolkit reports, described in [app-toolkit-analytics.md](app-toolkit-analytics.md), plus the events on this page. Together they answer five questions:

1. **Which tools do people see?** The cards that actually came on screen, by workspace.
2. **Which tools do they use, and where?** Straight on the card, or in the tool's sheet.
3. **How do they get to a tool?** From a card or from search, and which workspace they start in.
4. **How do they move between workspaces?** Through `screen_view` and its previous screen.
5. **What brings them back?** Which first uses, workspaces and Quick Settings tiles go with returning users.

GA4 setup for these events, including funnels, explorations and BigQuery queries, is in [ga4-bigquery-setup.md](ga4-bigquery-setup.md).

## Workspaces and tools

The app has three workspaces, each a tab. Their screen names are kept from earlier releases so their history stays one series.

| Workspace (`workspace`) | Screen name    | Screen class         | Tools (`tool_id`), in order                                                                                   |
|-------------------------|----------------|----------------------|---------------------------------------------------------------------------------------------------------------|
| `quick_tools`           | `ToolkitTiles` | `ToolkitTilesScreen` | `compass`, `bubble_level`, `flash_dimmer`, `sos` (Morse & SOS), `water_eject`, `breathing`, `material_colors` |
| `measure`               | `Numbers`      | `NumbersScreen`      | `ruler`, `protractor`, `unit_converter`, `bill_splitter`, `counter`, `reaction_test`                          |
| `play`                  | `Play`         | `PlayScreen`         | `decision_wheel`, `random_number`, `coin_flip`, `dice_roll`, `bell`                                           |

`morse` is the Morse & SOS tool used for a message other than SOS; it has no card of its own. The Components showcase reports as `Components` and its article demo as `ArticleDemo`.

Each tool also belongs to a catalogue section, sent as `item_category2` when its card is seen: `sensors` (compass, bubble level), `system` (flash dimmer, SOS), `sound` (water eject), `wellbeing` (breathing), `colors` (Material Colors), `chance` (decision wheel, random number, coin flip, dice), `toys` (bell) and `measure` (all Measure tools).

## The tool journey

```text
view_item_list   the card came on screen        item_list_id = workspace, items[].item_id = tool
      ↓
tool_opened      its sheet was opened            source = card | search | widget
      ↓
tool_used        it was used                     surface = card | sheet
      ↓
tool_cycle_finished / post_score                 for the tools with an ending or a score
```

A tool can be used without being opened: Play's coin and dice, the counter and the breathing card work on the card itself. Those uses report `surface` = `card` and no `tool_opened`.

### `view_item_list` (card exposure)

Which cards people actually saw, through the Toolkit's item exposure (see [Item exposure](app-toolkit-analytics.md#item-exposure-what-people-actually-see)). A card counts once at least half of it stayed on screen for one second, once per card per visit of the workspace. Scrolling back, recomposing, rotating or the entrance animation never reports it again; returning to the workspace from another tab or the background does.

| Parameter                        | Value                                                                                                                                                                          |
|----------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `item_list_id`, `item_list_name` | `quick_tools`, `measure` or `play`                                                                                                                                             |
| `items[].item_id`, `item_name`   | the tool ID                                                                                                                                                                    |
| `items[].item_category`          | the workspace                                                                                                                                                                  |
| `items[].item_category2`         | the catalogue section                                                                                                                                                          |
| `items[].index`                  | the card's position in the workspace, from 0. Quick Tools counts the cards it shows, so on a device without a torch, where the torch tools are hidden, the later cards move up |

Read it in GA4 with the built-in item dimensions and the **Items viewed in list** metric.

### `tool_opened`

Sent once when a tool's sheet opens. Rotating or the app being recreated keeps the opening; closing the sheet and opening it again is a new one.

| Parameter   | Value                                                                                                                                   |
|-------------|-----------------------------------------------------------------------------------------------------------------------------------------|
| `tool_id`   | the tool                                                                                                                                |
| `workspace` | the workspace where the user opened the tool. A widget launch uses the tool's workspace.                                                |
| `source`    | `search` when the tab's search was showing results, `widget` when a Paint Chips chip opened the Material Colors sheet, otherwise `card` |

Search results do not contribute to `view_item_list`. SOS and Morse usage still reports the tool ID for the message sent.

### `tool_used`

Sent at the first meaningful use of a tool in a use-session: the first flip, roll, spin, count, conversion, measurement or signal. Repeated use in the same session does not send it again; the session ends when the tool is closed or reset. Tools used by looking at them (the compass, the bubble level) count once they have stayed open for five seconds (`ToolUsageTracker.WATCHED_USE_DELAY_MS`).

| Parameter   | Value                                                                              |
|-------------|------------------------------------------------------------------------------------|
| `tool_id`   | the tool; for Morse & SOS, `sos` when the message spells SOS and `morse` otherwise |
| `workspace` | its workspace                                                                      |
| `surface`   | `sheet` when the tool's sheet was open, otherwise `card`                           |

No input or result is ever sent: not the message, the numbers, the bill or the angle.

### `tool_cycle_finished`

Sent when Water Eject's run ends.

| Parameter              | Value                              |
|------------------------|------------------------------------|
| `tool_id`, `workspace` | `water_eject`, `quick_tools`       |
| `outcome`              | `completed`, `cancelled`, `failed` |

### `post_score`

GA4's recommended event, sent when a Reaction Test round finishes.

| Parameter   | Value                                               |
|-------------|-----------------------------------------------------|
| `score`     | the reaction time in milliseconds (lower is better) |
| `character` | `reaction_test`                                     |

## Paint Chips widget

A chip of the Paint Chips home screen widget opens the Material Colors sheet expanded over the active workspace, scrolled to that colour. That reports `app_entry` with `entry_point` = `paint_chips_widget` and `tool_opened` for `material_colors` with `workspace` = `quick_tools` and `source` = `widget`. No separate `screen_view` is sent for the sheet, and the colour itself is not sent. Adding the widget from the tool sends nothing.

## Quick Settings tiles

### `quick_settings_tile_request`

Sent when Android answers a request to add one of the app's tiles to Quick Settings.

| Parameter | Value                                                                        |
|-----------|------------------------------------------------------------------------------|
| `tile_id` | `flash_dimmer`, `coin_flip`, `dice_roll` or `counter`                        |
| `outcome` | `added`, `already_added`, `declined`, `failed`, `unsupported`, `unavailable` |

### `select_content` (tile setup)

`content_type` = `tile_setup`, `item_id` = the tool: on Quick Tools, the person asked for the Quick Settings tile of a tool that has none yet. It counts demand for new tiles.

### `qs_tiles_added` (user property)

How many of the app's tiles are in the Quick Settings panel, from `0` up. It is what the tile services record when System UI adds, starts or removes them, so it is known rather than guessed, and it is set again only when the number changes.

## Where people start

### `start_workspace` (user property)

The workspace the app opens on, as chosen in Display settings: `quick_tools`, `measure` or `play`. Set when the app starts after onboarding. Before onboarding is done the app opens on its start screens, which say nothing about a choice, so nothing is set.

The Display settings change itself is the Toolkit's `settings_change` with `setting` = `startup_page` and `setting_value` = the route ID: `toolkit_tiles`, `toolkit_numbers` or `toolkit_play`.

## More apps

The Quick Tools tab shows the developer's other apps.

| Event                  | When                                                                                  | Parameters                                                                                                                                                                  |
|------------------------|---------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `view_item_list`       | The carousel stayed on screen for one second, once per screen lifetime                | `item_list_id` = `more_apps`, `item_list_name` = `developer_more_apps`, `items[]`: `item_id` = package name, `item_name` = app name, `item_category` = category ID, `index` |
| `select_item`          | An app's details are opened                                                           | `item_list_id`, `item_list_name`, one item as above                                                                                                                         |
| `app_card_interaction` | An app is added to or removed from favourites, opened in Play or opened on the device | `source` (`more_apps` or `app_details`), `interaction` (`addfavorite`, `removefavorite`, `openinplaystore`, `openinstalledapp`), `package_name`, `app_category_id`          |
| `share`                | An app is shared                                                                      | `method` = `share_sheet`, `content_type` = `app`, `item_id` = package name                                                                                                  |
| `external_link_open`   | View all opens the developer page                                                     | `screen` = `ToolkitTiles`, `link` = `developer_page`                                                                                                                        |

The app's name is the same in every language, so it is safe as `item_name`. Its category label is not, so only the category ID is sent.

## Components showcase

### `components_click`

| Parameter   | Value                           |
|-------------|---------------------------------|
| `screen`    | `Components`                    |
| `component` | the component, such as `button` |
| `variant`   | its variant, when it has one    |

This is a developer showcase. Exclude it from product reports with a filter on `screen_name` ≠ `Components`, or leave the event out of explorations.

## Reviews and updates

The main activity asks for a review and checks for updates. Both use the Toolkit's events: `in_app_review` with `trigger` = `automatic`, and `in_app_update`. Help's review button reports `trigger` = `user`.

## Not reported

| Not reported                                            | Why                                                              |
|---------------------------------------------------------|------------------------------------------------------------------|
| The tool catalogue loading                              | It said nothing about what people saw; card exposure replaces it |
| Filter chips and collapsible sections                   | The workspaces no longer have them                               |
| Tapping Add tile                                        | Every tap ends in `quick_settings_tile_request` with its outcome |
| Closing an app's details                                | Says nothing a reader could act on                               |
| Tool inputs and results, Morse messages, search queries | Typed or personal content                                        |
