# `:library:core:designsystem` Logic Graph

## Purpose

Defines the AppToolkit Compose theme, typography, color palettes, dynamic wallpaper colors, theme-selection visuals, and the shared icon slot used by navigation items and buttons.

## Owns

- `AppTheme`, theme configuration, typography, shared dp dimension levels (`DimensionConstants`), spacing scale (`Spacing`, `MaterialTheme.spacing`), size scale (`Size`, `MaterialTheme.size`), elevation levels (`Elevation`, `MaterialTheme.elevation`), and palette selection under `ui.styles`, with their `CompositionLocal`s (`LocalSpacing`, `LocalSize`, `LocalElevation`, `LocalDefaultThemePalette`, `LocalBouncyAnimationsEnabled`, `LocalShowBottomBarLabels`) in `ui.compositions`.
- Static, seasonal, monochrome, rose, and Material You color definitions, and `ColorScheme.applyDynamicVariant` (`ui.transformers`), which turns the wallpaper scheme into the chosen dynamic variant.
- `ColorPalette` and wallpaper swatch models. The individual color values behind each palette are internal; hosts take a palette through `paletteById` (`ui.mappers`) or its `*Palette` value.
- Theme option/swatch composables.
- `IconSource` and its renderers, the icon slot shared by navigation items and buttons.
- `ToolkitFab`, `FabSize` and `FabColor`, the description of a floating action button. It lives here, beside `IconSource`, so the navigation graph can take it; `:library:core:ui` draws it (see its [Floating action buttons](../ui/README.md#floating-action-buttons)).
- Reusable bundled AVD resources, including classic and Material book animations, Alarm, Check, Grid, Settings, Share, Stopwatch, and Timer.
- `il_wavy_line`, the wavy line the wavy dividers in `:library:core:ui` reproduce.

## Does not own

- General reusable widgets and screen state, owned by [`:library:core:ui`](../ui/README.md).
- Persisted preference infrastructure, owned by [`:library:core:datastore`](../datastore/README.md).
- Settings navigation and ViewModels, owned by `:library:feature:settings`.

## Depends on

- [`:library:core:common`](../common/README.md) for the application-facing theme preference model and shared helpers.
- [`:library:core:datastore`](../datastore/README.md) to observe persisted theme settings.

## Used by

- `:sample` for application theming.
- `:library:apptoolkit` as part of the public toolkit API.
- `:library:core:ui` for themed reusable components.

## Flow chart

```mermaid
flowchart TD
    Store[ThemePreferencesRepository] --> State[ThemePreferencesState Flow]
    State --> Root[AppTheme]
    Host[Host default ColorPalette] --> Palette[Palette selection]
    Seasonal[SeasonalPaletteTransformer] --> Palette
    Wallpaper[Android wallpaper colors] --> Dynamic{Dynamic colors enabled and supported?}
    Dynamic -->|yes| Scheme[Dynamic Material color scheme]
    Dynamic -->|no| Palette
    Palette --> Scheme
    Root --> Scheme
    Root --> Typography[Toolkit typography]
    Root --> Locals[Global bounce / labels CompositionLocals]
    Scheme --> Content[Themed Compose content]
    Typography --> Content
    Locals --> Content
```

## Architectural decisions

- `AppTheme` is the single Compose collection boundary for global appearance preferences, avoiding independent DataStore collectors in every reusable component.
- Dynamic wallpaper colors are presentation inputs, not persisted palette data; unsupported or disabled devices fall back to the selected static/seasonal palette.
- Bounce behavior is owned here through a CompositionLocal and modifier so `core:ui` can consume it without creating a design-system-to-UI dependency cycle.
- The icon slot is owned here for the same reason: `:library:navigation` and `:library:core:ui` both render icons, and this is the lowest module both already depend on.
- Bundled Lottie icon loading and finite playback are presentation implementation details here. The module uses the existing Lottie Compose dependency internally; public icon models expose resource IDs and replay options, not Lottie SDK types. Compositions survive click replays and progress is consumed while drawing to avoid recomposing host surfaces every frame.

## Public contracts

- `AppTheme`, `ColorPalette`, built-in palettes, theme models, and selection composables.
- `Modifier.snowfall`, `SnowfallViewEffect`, and `SnowfallStyle`.
- `Modifier.rainfall`, `RainfallViewEffect`, and `RainfallStyle`.
- `isAppInDarkTheme(themeMode)`, the same light or dark decision `AppTheme` makes, for surfaces that need it without composing a whole theme.
- `ColorScheme.toSwatchColors()`, the colors a palette swatch shows.
- `IconSource`, `IconReplayMode`, `resolveIconSource`, `IconFromSource`, and `AnimatedIcon`. See [the Icon source API](#icon-source-api) below.
- `ToolkitFab`, `FabSize` and `FabColor`.
- `MotionTempo` (`Calm`, `Standard`, `Brisk`, in `ui.models`) and `MotionTempo.motionScheme()` (in `ui.mappers`), the pace of the app's springs. `Standard` is Material's expressive scheme; `Calm`, the shell's default, uses softer, slower springs for a calmer feel. The shell installs the scheme through `MaterialExpressiveTheme`, so every animation that reads `MaterialTheme.motionScheme` (entrances, app bar buttons, title and search swaps, `bounceClick`, state cross-fades) follows it.
- `DimensionConstants` (`ui.constants`), the shared dp level scale (`Level0` through `Level72`) used as default values across `Spacing`, `Size`, and `Elevation`, and available to non-composable layout defaults in `core:ui`.
- `Spacing` and `MaterialTheme.spacing` (`ui.styles.spacing`) with `LocalSpacing` (`ui.compositions`), the Toolkit's one spacing scale. Material 3 has no spacing tokens, so the steps take the names of its shape corner scale: `none`, `extraSmall`, `small`, `medium`, `large`, `largeIncreased`, `extraLarge`, `extraLargeIncreased` and `extraExtraLarge` have the dp value of the `MaterialTheme.shapes` corner of the same name. Toolkit steps fill the gaps: `Increased` is the step just above its base name, `Compact` the step just below (`extraLargeCompact` 24dp, `extraExtraLargeCompact` 40dp), and `extraTiny` (2dp), `huge` (64dp) and `extraHuge` (72dp) extend the ends. Call sites use the names only; there are no numeric `space*` steps.
- `Size` and `MaterialTheme.size` (`ui.styles.size`) with `LocalSize` (`ui.compositions`), the size scale for images, avatars and other graphics: `extraSmall` 16dp, `small` 20dp, `medium` 24dp, `large` 32dp, `extraLarge` 40dp, `extraExtraLarge` 48dp and `huge` 64dp, following the icon sizes of Material's icon buttons. The order of preference for a size is:
  1. a Material component token when one fits (`ButtonDefaults.IconSize`, `IconButtonDefaults.mediumIconSize`, `SwitchDefaults.IconSize`), or `Icon`'s own 24dp default;
  2. `MaterialTheme.size` for an image or graphic that is not a component's icon, such as a 24dp illustration (`MaterialTheme.size.medium`);
  3. a named constant in the owning module's `ui/constants` for a size outside the scale.
- `Elevation` and `MaterialTheme.elevation` (`ui.styles.elevation`) with `LocalElevation` (`ui.compositions`), Material 3's elevation levels (`level0` 0dp, `level1` 1dp, `level2` 3dp, `level3` 6dp, `level4` 8dp, `level5` 12dp), which Compose Material keeps internal. A component's own default, such as `CardDefaults.cardElevation()`, comes first.

## Icon source API

`IconSource` is the icon slot used by every toolkit component that draws an icon: navigation drawer items, bottom bar and rail items, and `GeneralButton`. It lives in `:library:core:designsystem`:

- Icon models (`IconSource`, `IconReplayMode`, `IconLoopTrigger`): `com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons`
- Icon renderers (`AnimatedIcon`, `IconFromSource`): `com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.icons`
- Icon resolution (`resolveIconSource`, `shouldLoopIcon`): `com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.transformers`

### The five sources

| Source                             | Declares                                                   | Animates                                |
|------------------------------------|------------------------------------------------------------|-----------------------------------------|
| `IconSource.Vector(imageVector)`   | A Compose `ImageVector`, for example `Icons.Rounded.Share` | No                                      |
| `IconSource.Resource(resId)`       | A drawable or vector XML resource, drawn through a painter | No                                      |
| `IconSource.Bitmap(imageBitmap)`   | A runtime Compose `ImageBitmap`                            | No                                      |
| `IconSource.AnimatedVector(resId)` | An `animated-vector` resource                              | Yes, on click and on selection          |
| `IconSource.Lottie(resId)`         | Lottie JSON in `res/raw`                                   | Yes, once per click or selection change |

Both animated sources also accept `loop = true`, and a `loopTrigger` that starts the loop either on composition or on the first interaction; see [Looping an animation](#looping-an-animation).

`IconSource.of(...)` and `IconSource.animated(...)` are shorthand factories for the same static/AVD types. `IconSource.of(imageBitmap)` creates the bitmap source and preserves its colors by default.

`AnimatedVector` requires a real `animated-vector` drawable, the kind `androidx.compose.animation.graphics` can read: one `vector` plus the `target` animators that move it from the first frame to the last one. A plain `vector` resource passed as `AnimatedVector` fails to inflate at runtime. Declare it as `Resource` instead.

Remote Lottie URLs and asset paths are not accepted by this icon API. Arbitrary `Painter` instances, such as a Coil painter, are also not stored in `IconSource`. Runtime raster artwork belongs in `IconSource.Bitmap` as an `ImageBitmap`.

### Runtime bitmap icons

Use `IconSource.Bitmap` when the artwork exists only at runtime rather than as a compile-time resource. This covers downloaded or generated imagery and application icons resolved from another package after the host converts them to `ImageBitmap`.

```kotlin
GeneralButton(
    onClick = ::openApp,
    label = stringResource(id = R.string.open),
    icon = IconSource.Bitmap(imageBitmap = appIconBitmap),
)
```

Bitmap artwork preserves its original colors by default, which is the expected behavior for app icons and other branded imagery. Set `tintable = true` only for monochrome bitmap artwork that should follow the component's content color.

`IconSource` deliberately does not store Android `Drawable` objects. `Drawable` is mutable and does not fit the immutable icon model shared by the toolkit. Resolve or rasterize a runtime drawable once at the application boundary, remember the resulting `ImageBitmap`, then pass that bitmap through the same icon slot as every other source.

### Components with a selected state

Navigation items own two slots, `icon` for the unselected state and `selectedIcon` for the selected one. Supply both slots explicitly, or use `animatedIcon` to share one animation across both states. Any source is allowed in either slot, which gives four combinations:

| `icon`   | `selectedIcon`             | Result                                                                                                                          |
|----------|----------------------------|---------------------------------------------------------------------------------------------------------------------------------|
| static   | static                     | Plain swap when selection changes. Nothing animates.                                                                            |
| static   | animated                   | The static icon is drawn at rest. The first click swaps in the animated one and plays it, and every later click plays it again. |
| animated | animated (same or another) | The drawable rests on its first frame while unselected and on its last frame while selected, and replays on every click.        |
| animated | static                     | The animated icon plays while the item is unselected; the static one takes over once it is selected.                            |

The static plus animated combination is the one to use for an action such as Share, which is clicked repeatedly and never becomes a selected destination. Draw the first frame of the animated vector like the static icon, otherwise the swap on the first click is visible. When the first frame already matches, using the `animatedIcon` constructor is simpler and behaves the same.

### Components without a selected state

Buttons take a single `icon`. An animated icon plays every time the button is clicked; a static one just draws. Nothing else about the button changes.

```kotlin
GeneralButton(
    onClick = ::share,
    label = stringResource(id = R.string.share),
    icon = IconSource.AnimatedVector(R.drawable.anim_share),
)
```

### Replaying an animation

A click that happens while the drawable already rests on its last frame is a replay, and `IconReplayMode` decides what it looks like:

- `Restart`, the default, plays the animation forward from its first frame again. It suits the usual icon whose last frame is drawn like its first one, so the reset is invisible and every click looks the same.
- `Reverse` plays the animation backwards, from the last frame to the first one. Use it for a drawable that morphs between two distinct shapes and should visibly travel back, such as a play/pause or a menu/close toggle.

This is why a two-state animation is bundled once, not twice. Each device animation, such as `anim_device_light`, plays from the device's resting state into its active one, and `anim_media_play` covers pause the same way. The opposite direction is the same drawable under `Reverse`, so shipping it as its own resource would put the same motion in the APK twice and let the two copies drift apart. That is also why these drawables carry no `_on` or `_off` suffix: the name is the device, not one direction of its animation. Bundle a second drawable only when the return journey is genuinely different motion rather than the same one backwards.

```kotlin
IconSource.AnimatedVector(
    resId = R.drawable.anim_menu,
    replayMode = IconReplayMode.Reverse,
)
```

`atEnd` sets the frame the drawable rests on before anything happens, and is `false`, the first frame, by default.

### Looping an animation

`loop` makes an animation run cycle after cycle for as long as it is composed, instead of once per interaction. It is `false` by default, so every existing icon keeps its finite, click-driven playback, and it is accepted by both animated sources. `loopTrigger` decides whether the loop starts on its own or on the first interaction.

Looping is independent from the replay mode, which keeps describing the shape of one cycle:

- `Restart` + `loop` repeats the animation forward, returning to the first frame between cycles.
- `Reverse` + `loop` travels forward and back, so the drawable ping-pongs between its two frames.

```kotlin
IconSource.AnimatedVector(R.drawable.anim_graphic_eq, loop = true)

IconSource.Lottie(
    resId = R.raw.sync_icon,
    replayMode = IconReplayMode.Reverse,
    loop = true,
)
```

A running loop owns its playback, so clicks and selection no longer replay it and `atEnd` is ignored. One AVD cycle lasts the drawable's own `totalDuration`; one Lottie cycle lasts the composition's duration.

`loopTrigger` decides when the loop starts:

- `Immediately`, the default, plays as soon as the icon is composed. Use it for an icon that reports something the app is already doing, such as a sync or a recording indicator.
- `OnInteraction` rests on the frame `atEnd` picks until the component is clicked or becomes selected, and loops from then on. Until that first interaction the icon behaves like every other animated one, so it stays quiet in a list where a screenful of them would otherwise all play at once.

```kotlin
IconSource.AnimatedVector(
    resId = R.drawable.anim_graphic_eq,
    loop = true,
    loopTrigger = IconLoopTrigger.OnInteraction,
)
```

A reversing loop that starts on an interaction travels on from the frame the icon was resting on rather than snapping to the other one.

Reserve looping for icons that genuinely express ongoing activity: a permanently animating icon costs a frame callback for its whole lifetime and competes with the content around it for attention. `OnInteraction` is the cheaper default for a gallery or a list, where the animation illustrates what the person just did.

### Rendering an icon outside a toolkit component

Two composables are public:

- `IconFromSource(icon, contentDescription, modifier, atEnd, interacted, tint)` draws exactly one icon and owns no state. `atEnd` picks the frame of an animated vector, and changing it animates between the two frames. `interacted` only matters for an icon looping `OnInteraction`, which rests until it is `true`.
- `AnimatedIcon(icon, clickCount, contentDescription, modifier, selectedIcon, selected, tint)` is the stateful one the toolkit components use. The owner keeps a click counter and increments it on every click; each increment replays the animation. Owners that never animate pass `0`.

`resolveIconSource(icon, selectedIcon, selected, interacted)` returns the icon a component should be drawing, and is useful when a host renders its own navigation surface from toolkit item models. `shouldLoopIcon(icon, interacted)` answers whether that icon has to be looping right now, which is the same rule the renderers apply.

### Accessibility

The content description belongs to the component, not to the icon. Navigation items reuse their title, and buttons accept an optional `contentDescription`. Provide a localized description for an icon-only action unless its meaning is supplied by surrounding semantics.

### Lottie icons and performance

```kotlin
IconSource.Lottie(R.raw.add_icon, tintable = true)
IconSource.Lottie(R.raw.toggle_icon, replayMode = IconReplayMode.Reverse)
```

Use bundled JSON from `res/raw`. Lottie compositions load asynchronously and remain remembered across clicks; playback does not reparse the JSON. The progress provider is read while drawing, so animation frames do not recompose the parent button or navigation surface. Animations run once per interaction, cancel when removed from composition, and use Compose duration scaling. Rapid clicks restart from zero by default. Reverse is opt-in. Icons do not loop while idle unless they opt in with `loop = true`, described in [Looping an animation](#looping-an-animation), where `loopTrigger` also decides whether that loop waits for the first interaction.

Authored colors are preserved by default. Set `tintable = true` for monochrome artwork that should follow the component's content color, including its disabled state. `Color.Unspecified` preserves artwork colors even when tintable. Size defaults to 24 dp and caller constraints take precedence. Loading or invalid JSON renders an empty icon slot without starting an animation; provide valid, small vector-only artwork and a meaningful component label. Avoid embedded images, expensive masks, and large compositions in lists. No network requests are made by this icon API.

The FAB wrappers also accept `IconSource`: `AnimatedFloatingActionButton`, `SmallFloatingActionButton`, and `AnimatedExtendedFloatingActionButton`. Existing ImageVector and custom-content overloads remain available. The sample FAB showcase uses a bundled Lottie plus icon to demonstrate replay. No repository, domain model, or persisted preference owns playback; it remains local presentation state in `core:designsystem`.

## Internal implementations

- `AppTheme` observes global bounce-animation and bottom-bar-label preferences once at the root and provides them to reusable UI without per-component DataStore collectors.
- Compose collection of `themePreferencesState()` at the design-system boundary.
- `LocalBouncyAnimationsEnabled` (`ui.compositions`), the design-system-owned UI contract used by interactive core UI components without introducing a dependency cycle back from the design system to core UI.
- `bounceClick` (`ui.views.modifiers`), the shared press-feedback modifier consumed by core and navigation UI.
- Concrete palette color tables, seasonal filtering (`ui.transformers.filterSeasonalStaticPalettes`), typography definitions (`ui.styles.typography.AppTypography`, which registers Google Sans Flex variable weights and italic slant on all baseline and emphasized styles, with `ROND = 100` enabled on display, headline, and `titleLarge` styles), and dynamic-color resolution.

Static palettes include purple and orange alongside blue, Android, green, red, yellow, rose, skin, monochrome, and the seasonal Christmas and Halloween options. Palettes keep their authored colors wherever contrast allows. Where a color is a fill (buttons, containers, chips), only the text color on it is chosen, since near-black or near-white always reaches 4.5:1. A color moves only when it is itself the text or icon on a surface and cannot reach 4.5:1 there, and then only to the nearest passing tone of the same hue and chroma. In practice that is the light-scheme accent of the bright palettes (Android, green, yellow, orange, Halloween, skin); their exact brand color then becomes the container, so it stays on screen as the FAB, tonal buttons and selected indicators. Dark schemes keep their authored accents. Every palette also defines its own fixed roles; left out, Compose fills them with the baseline purple. `StaticPaletteContrastTest` guards text at 4.5:1 on every surface it is drawn on (including `primary` on surfaces and `inversePrimary` on snackbars), outlines at 3:1, and the fixed roles.

`AppTheme` rebuilds its color scheme only when one of its inputs changes, and builds the wallpaper schemes only when dynamic colors are on. Light or dark follows the person's explicit choice, or the system when they follow it. Battery saver does not override an explicit Light. `AppTheme` reads the host's optional `ColorPalette` binding and supplies it to the palette picker. Without a binding, `StaticPaletteIds.DEFAULT` uses the blue palette.

Palette swatches show each accent's more colorful variant (role or container), so a light palette whose brand color sits in its container still shows that color. The mosaic is one cached drawing node. The selection check is drawn in the swatch's own primary on a disc of the same hue, darkened or lightened for contrast, so it stays visible on every palette without taking colors from the app's current theme.

The module ships `src/main/baseline-prof.txt`, as do `:library:core:ui`, `:library:navigation`, `:library:shell` and `:library:feature:theme`. A host's release build merges them and `androidx.profileinstaller` installs them, so the listed code is compiled ahead of time on install. The lists are hand-picked: the files and classes a cold launch runs before its first frame (theme, default palette, icon slot, the screen contract, navigation, the shell and its chrome, the seasonal overlay). A rule naming a moved or renamed file matches nothing, so update the lists with the code. They are a stopgap. The intended replacement is a profile generated from a Macrobenchmark startup journey on a device, extended with a Settings and Theme journey if those screens matter, and measured against a release build before and after.

`Modifier.snowfall(SnowfallStyle)` and `Modifier.rainfall(RainfallStyle)` in `ui.views.modifiers` (paired with `SnowfallStyle`/`SnowfallViewEffect` in `ui.effects.snowfall` and `RainfallStyle`/`RainfallViewEffect` in `ui.effects.rainfall`) load the verbatim [AOSP Android 17 Weather Effects](https://android.googlesource.com/platform/frameworks/libs/systemui/+/refs/tags/android-security-17.0.0_r3/weathereffects/graphics/) AGSL shader assets (Apache 2.0):

- Snow loads `shaders/snow_effect.agsl`, its `#include` shaders (`constants.agsl`, `utils.agsl`, `snow.agsl`), and chains `shaders/snow_flake_samples.agsl` as its child flake-pattern shader: atmospheric range conversion, subtle frost tint, and five parallax layers of soft irregular flakes scaled across screen widths with AOSP's `computeDefaultGridSize` formula.
- Rain loads `shaders/rain_shower_layer.agsl` and its `#include` shaders (`constants.agsl`, `utils.agsl`, `rain_constants.agsl`, `rain_shower.agsl`, `rain_splash.agsl`, `glass_rain.agsl`): atmospheric range conversion, three depth layers of wind-bent streaks, two layers of sliding glass droplets with sticky micro-trails, static evaporating droplets, optical refraction, highlights, and contact shadows, scaled with the same `computeDefaultGridSize` formula.

On Android 13 and above, a hardware-accelerated canvas records the element into a `GraphicsLayer` and runs the shader as a `RenderEffect` so rain droplets refract and snowflakes composite against the content underneath. Older API levels, software canvases and shader failures use the Canvas particle fallback in `ui.effects.rainfall.fallback` or `ui.effects.snowfall.fallback`. `SnowfallViewEffect(targetView, style, enabled, darkSurface)` and `RainfallViewEffect(targetView, style, enabled, darkSurface)` apply the same AOSP `RenderEffect`s directly to an Android `View` when the weather layer sits outside the target hierarchy, such as `SeasonalThemeOverlay` over an activity's content view. They draw a Canvas overlay only if the View shader cannot run. A working shader never draws the fallback over it. `darkSurface` (default: the system dark theme) picks fallback particles that stand apart from the surface: pale rain and white snow on dark surfaces, slate-blue rain and blue-grey snow on light ones. The `rainfall(style, enabled, darkSurface)` and `snowfall(style, enabled, darkSurface)` modifiers take the same `darkSurface` choice. A modifier cannot read the theme, so it defaults to `true` (the dark-surface colors) and the caller passes its content's theme, for example `Modifier.rainfall(darkSurface = isSystemInDarkTheme())`. Changing it swaps the fallback colors without restarting the effect.

Both weather paths stay out of hit testing, pause with Compose's frame clock, and hide the effect when the system motion duration scale is zero.

## Current risks

The module still depends directly on the preference contracts needed by `AppTheme`. The persisted model and non-Compose flow combination remain outside this module so presentation-specific collection does not leak back into `:library:core:datastore`.

## GeneralButton (3.0)

Import `GeneralButton` from `com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons`, and `GeneralButtonStyle` and `ButtonIconPosition` from `com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons`. The component lives in `core:ui`, which owns feedback and analytics; this module owns its theme and IconSource rendering.

One button API handles a nonblank label, an icon, or both. A null, empty, or whitespace-only label selects the icon-only form. Missing content fails fast. `contentDescription` is optional; a null value leaves the icon without a spoken description, so callers own any surrounding accessibility semantics. Labelled icons are decorative; the label names the action by default. An explicit description replaces the visible label's accessibility text without announcing both.

| Style              | Label / icon + label | Icon only                                              |
|--------------------|----------------------|--------------------------------------------------------|
| `Filled` (default) | Material Button      | FilledIconButton                                       |
| `Tonal`            | FilledTonalButton    | FilledTonalIconButton                                  |
| `Outlined`         | OutlinedButton       | OutlinedIconButton                                     |
| `Elevated`         | ElevatedButton       | Compact 40 dp ElevatedButton with zero content padding |
| `Text`             | TextButton           | IconButton                                             |

The elevated icon form retains Material elevation, disabled behavior, shape, and minimum interactive target; it does not fall back to a filled style. Caller size constraints take precedence. `iconPosition = ButtonIconPosition.End` places the icon after the label in logical reading order; `Start` is the default and both follow RTL. `iconSize` applies to either form.

`containerColor` and `contentColor` are optional enabled-state overrides shared by both forms; null retains style defaults. Disabled colors remain Material defaults. `iconTint` overrides icon color through the shared renderer; null follows the button content color. Bitmap and Lottie artwork retain authored colors unless `tintable = true`; `Color.Unspecified` preserves artwork even when it is tintable. Vectors, resources, bitmaps, AVD and bundled Lottie all use the same `IconSource` slot and existing `Restart` / `Reverse` replay contract described above, including its optional `loop` for animated sources.

Every enabled click replays the icon, performs `ButtonFeedback`, logs the optional `ga4Event` through `LocalTelemetry`, then invokes `onClick`. Disabled buttons do none of these. Do not add `bounceClick()`, manual sounds, haptics, or duplicate analytics at call sites.

`ButtonFeedback` adds the haptic. The click sound is Compose's own: since Compose Foundation 1.12 every `clickable`, `selectable` and `toggleable` plays the system click (`ComposeFoundationFlags.isInteractionSoundEffectOnClickEnabled`), so `ButtonFeedback.soundEffect` defaults to null and the Toolkit never plays `SoundEffectConstants.CLICK` itself in a click handler: doing both sounded every tap twice. Play a sound by hand only where no Compose click is involved, such as a text link's `LinkInteractionListener` or a dropdown's `onExpandedChange`.

Haptics follow the same rule: one per thing the person did. Compose gives no haptic for a click, so a click handler gives its own (`ButtonFeedback.hapticFeedbackType`). A pager's `hapticPagerSwipe` ticks once per page the person's own swipe reaches, through to its fling, and never for a slide the app starts: a tab's tap that moves the pager has already given its click.

```kotlin
GeneralButton(onClick = ::save, label = stringResource(R.string.save))
GeneralButton(
    onClick = ::showMenu,
    style = GeneralButtonStyle.Text,
    icon = IconSource.Vector(Icons.Rounded.MoreVert),
    contentDescription = stringResource(R.string.more_options),
)
GeneralButton(
    onClick = ::continueFlow,
    style = GeneralButtonStyle.Elevated,
    label = stringResource(R.string.continue_label),
    icon = IconSource.Vector(Icons.AutoMirrored.Rounded.ArrowForward),
    iconPosition = ButtonIconPosition.End,
)
GeneralButton(
    onClick = ::openApp,
    label = stringResource(R.string.open),
    icon = IconSource.Bitmap(imageBitmap = appIconBitmap),
)
```

### Loading

`loading = true` replaces the icon with an indeterminate ring of the same size and color, so the button keeps its width. `loadingStyle` picks the wavy ring (default) or a smooth one. A labelled button without an icon makes room for the ring. Screen readers hear the button as in progress. `loading` never blocks clicks: pass `enabled = false` as well when the action must not run twice.

```kotlin
GeneralButton(
    onClick = ::deleteFiles,
    label = stringResource(R.string.delete),
    icon = IconSource.Vector(Icons.Outlined.Delete),
    loading = isDeleting,
    enabled = !isDeleting,
)
```

### Breaking migration

`GeneralTextButton`, `GeneralTonalButton`, and `GeneralOutlinedButton` have been removed, with no deprecated aliases. Replace them with `GeneralButton` and the corresponding `Text`, `Tonal`, or `Outlined` style. Rename `iconContentDescription` to `contentDescription`. Replace `colors = ButtonDefaults.buttonColors(...)` with `containerColor` / `contentColor` overrides. `onClick` is now the first parameter; prefer named arguments when migrating positional calls.

`AnimatedIconButtonDirection` delegates its action to GeneralButton and only owns visibility transitions. FABs remain specialized floating action components.

## Bundled animated icons

Reusable AVDs belong in this module's `res/drawable`, alongside the shared icon renderer, rather than navigation. Import this module's `R` when selecting `anim_alarm`, `anim_check`, `anim_grid`, `anim_settings`, `anim_share`, `anim_stopwatch`, or `anim_timer`. These animations are still being evaluated in the sample's Components animation playground, whose controls are the three decisions an animated icon makes: a replay menu (Restart plays forward each time, Reverse alternates direction), a Loop checkbox, and, once looping is on, a menu choosing whether the loop starts right away or on the first tap. Changing any of them resets the previews. Check rests on its completed frame so the icon-only controls remain visible; its first Reverse tap erases the check. Playback stays finite and tap-driven until a loop is both switched on and started.

Each animation contains its private vector, target animators, and interpolators through inline `aapt:attr` resources. Keep a separate resource only when it is actually reused. The unused Success animation and its private resources, and the static `ic_settings` and `ic_share` drawables, were removed. The imported dummy color was removed; monochrome artwork receives the current component tint through IconSource rather than defining another theme color.

### One animation for a navigation item

A shell tab takes `icon` and `selectedIcon`, and `selectedIcon` defaults to `icon`. Passing one `IconSource.Animated` (AVD or Lottie) as `icon` therefore uses the same animation for both states: selection changes animate between its first and last frames, and repeated clicks follow the chosen replay mode.

```kotlin
tab(
    key = QuickToolsScreen,
    label = R.string.tiles_title,
    icon = IconSource.AnimatedVector(
        resId = DesignSystemR.drawable.anim_grid_select,
        replayMode = IconReplayMode.Reverse,
    ),
) { QuickToolsScreen() }
```

Pass a distinct `selectedIcon` when the two states need different artwork. Drawer and overflow entries take one `IconSource`, which plays on each click. Moved resources must now be imported from `core.designsystem.R`, not `navigation.R`.

## Baseline Profiles

The AAR ships a saved fallback profile for theme setup, palette and shared UI code. See the [generator runbook](../../../sample/baselineprofile/README.md) for ownership checks and release verification.
