# `:library:feature:theme` Logic Graph

## Purpose

Owns the theme settings page and the seasonal themes: the color palette, theme mode and AMOLED choices, the holiday greeting, the holiday snowfall, the weather effect, and what the About screen's easter egg unlocks.

## Owns

- Theme settings event builders in `ui/analytics` and greeting event builders in `ui/features/seasonal/analytics`.
- `ThemeSettingsScreen`, `ThemeSettingsViewModel`, `ThemeSettingsUiState` (whose `preferences` is a `Loadable`) and `ThemeSettingsEvent`.
- `ThemeSettingsScreenContent`, the stateless page with its loading and failure states, in `ThemeSettingsScreen.kt`.
- `WeatherEffectAction` in `ui/views` and its `WeatherEffectDialog` in `ui/views/dialogs`. The page registration observes the shared ViewModel and passes the current effect and callback.
- `themeSettingsScreen()`, the registration of `ThemeSettingsScreen`. The display settings' dark theme row opens it by key. The page is `PaneRole.None`: display is itself a detail beside the settings list, and a detail opened from a detail would replace it instead of stacking on it.
- Its rows in the settings search, `ThemeSettingsSearchDataSource` in `data/local`, a `SettingsSearchDataSource` bound as `theme`: theme mode, AMOLED, wallpaper colors and palette.
- `SeasonalThemeInstaller` (`ui/features/seasonal/effects`), `SeasonalThemeOverlay`, `SeasonalThemeOverlayViewModel`, its state and event, and `HolidayGreetingDialog`. It mirrors shake-to-report: the manager is an effect, `HolidayGreetingPresence` (`seasonal/states`) keeps one greeting on screen across activities, and `SeasonalThemeOverlayConstants` (`seasonal/constants`) holds the overlay tag and the SDK activity prefixes it skips.
- `themeSettingsModule`, which binds the theme settings search data source, `ThemeSettingsViewModel`, `SeasonalThemeOverlayViewModel`, and `SeasonalThemeInstaller`. Built-in palettes are no longer registered in Koin; `AppTheme` resolves an optional unqualified `ColorPalette` binding and falls back to `bluePalette`.
- `rememberPaletteImageVector` (`ui/views`), the palette icon of the palette row.
- Localized resources for the page and the seasonal themes.

## Does not own

- The stored appearance and the holiday rules, owned by [`:library:core:datastore`](../../core/datastore/README.md) through `ThemePreferencesRepository` and `SeasonalThemeRepository`.
- Palette definitions, the application theme, the snow and the rain, owned by `:library:core:designsystem`.
- The easter egg gesture, owned by [`:library:feature:about`](../about/README.md), which records the unlock.
- The onboarding appearance step, owned by `:library:feature:onboarding`, which uses the same preferences.

## Depends on

- `:library:core:common`, `:library:core:datastore`, `:library:core:ui`, `:library:core:designsystem` and [`:library:navigation`](../../navigation/README.md).
- `:library:feature:settings`, the shared settings capability, for `SettingsSearchDataSource`.
- No other feature module. Its data layer is the settings search data source alone; there is no duplicate preferences layer or pass-through domain layer.

## Used by

- [`:library:apptoolkit`](../../apptoolkit/README.md), which calls `themeSettingsScreen()` from the Toolkit graph and assembles `themeSettingsModule`.
- `:sample:app`, which installs `SeasonalThemeInstaller`.

## Flow chart

```mermaid
flowchart TD
    Page[themeSettingsScreen: ThemeSettingsScreen] --> Screen[ThemeSettingsScreen]
    Page --> Action[WeatherEffectAction]
    Screen --> Content[ThemeSettingsScreenContent]
    Screen -->|ThemeSettingsEvent| VM[ThemeSettingsViewModel]
    Action --> VM
    VM --> Prefs[ThemePreferencesRepository]
    VM --> Seasonal[SeasonalThemeRepository]
    VM -->|failed write| Message[MessageHost snackbar]
    Manager[SeasonalThemeInstaller] --> Overlay[SeasonalThemeOverlay per activity]
    Overlay --> OverlayVM[SeasonalThemeOverlayViewModel]
    OverlayVM --> Seasonal
    OverlayVM --> Prefs
    OverlayVM --> Greeting[HolidayGreetingDialog]
```

## Architectural decisions

- **On `core.ui.screen`.** Both ViewModels extend `LoggedScreenViewModel`, so every operation logs its start and every failure is reported with its action name. `ThemeSettingsViewModel` reports as screen `Theme`; a write is the `persistThemeSetting` action, with the setting in its `setting` parameter.
- **The page opens on the stored selection.** `ThemeSettingsUiState.preferences` stays `Loadable.Loading` until both the stored preferences and the easter egg unlock have arrived, and becomes `Ready` in the same update that sets them. The palette rows scroll to the first selection they see, and the unlock can add palettes to them, so a placeholder would scroll to the wrong one.
- **Failures are shown.** A failed read shows the failure screen with Retry, which sends `ThemeSettingsEvent.Load`. A failed write shows an error snackbar and leaves the page as it was.
- `ThemeSettingsScreenContent` emits a `ThemeSettingsAction`. `ThemeSettingsScreen` handles it through `ScreenActionHandler`, logs the matching GA4 event and dispatches a `ThemeSettingsEvent` for interactions that change the ViewModel state. The content can render in a preview without telemetry or a `Context` lookup.
- **No per-frame allocation in the content.** The theme mode and tab lists are constants, and the palette pager's pages are remembered with the values they show as keys.
- **The overlay shows no failures.** It has nothing to show them on, and a failure only means a greeting or a restore waits for the next activity, so `SeasonalThemeOverlayViewModel` reports them and carries on. A failed restore still looks up the greeting, and a failed answer still frees the greeting slot.

## Seasonal themes

`SeasonalThemeInstaller` puts `SeasonalThemeOverlay` over every activity of the host, the same way shake-to-report follows activities. A host opts in by calling `install()` from `Application.onCreate`:

```kotlin
getKoin().get<SeasonalThemeInstaller>().install()
```

The overlay is a full-size `ComposeView` added on top of each resumed activity's content. It is never added to an empty content view: `ComponentActivity.setContent` adopts the first child when it is a `ComposeView`, so an activity that sets its content after resuming would otherwise run inside the overlay without its navigation owners. Such activities get the overlay after their content's first layout. It only draws, so touches reach the screen underneath, and it is hidden from accessibility services and focus. Activities from Google Play services, Play Billing and Firebase are skipped. The overlay composes no app theme of its own until a greeting is due, so outside Christmas it costs one small composition per activity. A host that prefers to place the overlay itself can compose `SeasonalThemeOverlay()` last in its root `Box` instead of installing the manager.

What people see:

- On the first screen they open during Christmas (December 24 to January 7) or Halloween (October 31 to November 2), a greeting offers the holiday theme. It is a floating card with the season's illustration as its whole background (`il_christmas_season`, `il_halloween_season`), the title and message on a scrim at the top and two dialog buttons at the bottom: the filled one takes the theme, the outlined one, back and a tap outside keep the current theme. Its colours are the season's own in light and dark mode. It appears once per holiday occurrence.
- Accepting applies the holiday palette. Halloween also enables dark mode, restoring the previous mode after the holiday if it has not been changed. When the holiday ends, the palette and wallpaper-colors setting they had before come back, unless they picked another palette during the holiday.
- Snow falls over the app while the Christmas palette is on screen, during the Christmas season, using the AOSP Android 17 `snow_effect.agsl` shader on supported hardware. Older devices and shader failures use Canvas particles in the existing seasonal overlay. The weather frame loop hides rain and snow while the system animator duration scale is zero, including when it changes while the activity is open.
- Tapping the build version five times on the About screen unlocks the seasonal themes. From then on the Christmas and Halloween palettes stay in the palette list all year, snow follows the Christmas palette outside the season too, and the theme page's app bar gets a weather effect action. Its icon shows the effect in use, and it opens a dialog of radio rows, applied with Done, like the display settings' startup page dialog:
  - Automatic, the default: snow with the Christmas palette, as described above.
  - Snow: snow falls over the app, whatever the palette and the season, using the verbatim AOSP Android 17 `snow_effect.agsl` shader with five parallax depth layers.
  - Rain: rain falls over the app, whatever the palette, using the verbatim AOSP Android 17 `rain_shower_layer.agsl` shader with falling depth layers and glass droplets that optically refract the UI underneath. While the Christmas palette is worn during the Christmas season, snow falls instead, and the rain comes back once the season is over.
  - Off: nothing falls, and the Christmas palette stays.

  The choice is stored with `SeasonalThemeRepository.setWeatherEffect` as a `WeatherEffect`. The action appears when `themeSettingsScreen()` observes the unlock on the page's `ThemeSettingsViewModel`.

The overlay's `ComposeView` has an id of its own, `seasonal_theme_overlay`. Compose keys a `ComposeView`'s saved state by its view id, and the activity's own content view has none, so without it the two would share one key.

## Public contracts

- `ThemeSettingsScreen`, `themeSettingsScreen()`, `ThemeSettingsViewModel`, `ThemeSettingsUiState`, `ThemeSettingsEvent` and `themeSettingsModule`. `ThemeSettingsScreenContent` is internal.
- `SeasonalThemeInstaller`, `SeasonalThemeOverlay`, `SeasonalThemeOverlayViewModel`, `SeasonalThemeOverlayUiState`, `SeasonalThemeOverlayEvent` and `HolidayGreetingDialog`.
- The palette qualifiers. The purple and orange palettes are available through the `purple` and `orange` static IDs and the `purplePalette` and `orangePalette` qualifiers. Android and Halloween have qualifiers too.

## Validation and risks

`ThemeSettingsViewModelTest` covers the first load, waiting for the stored preferences, a failed read and its retry, each event, and failed writes. `SeasonalThemeOverlayViewModelTest` covers when snow or rain falls, the greeting flow, failed restores and answers, and that two activities never stack two greetings. Both use hand-written fakes of the two repositories. `HolidayGreetingDialogTest` runs under Robolectric: each answer, the heading and the decorative art, and screenshots of both seasons in light and dark mode, on compact, phone, landscape and tablet windows and with a large font. `./gradlew :library:feature:theme:recordRoborazziDebug` rewrites them in `src/test/screenshots`; `verifyRoborazziDebug` fails when the greeting no longer matches. Keep palette qualifiers, stored identifiers, and default selection compatible with host overrides and existing preferences.

## Baseline Profiles

The AAR ships a saved fallback profile for the seasonal overlay. See the [generator runbook](../../../sample/baselineprofile/README.md) for ownership checks and release verification.
