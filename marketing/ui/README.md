# App Toolkit UI Kit (`@app-toolkit/ui-kit`)

Interactive browser showcase for **App Toolkit for Android**, built with **Material Next**, **Vite**, **Lit**, and official **Material Web (`@material/web`)** components.

Material Next owns the gallery, preview controls, screen cards, prototype inspector, comparison views, window rules, device frames and embed lifecycle. The gallery has no drawer or footer (`navigationMode: "none"`). Motion and Specifications remain standalone reference URLs.

Material Next also draws the app's shell: its Android preview (`definePreviewApp()`, `previewScreen()`, `<mnw-android-screen>`) renders the status bar, app bars and search, the navigation each window calls for (navigation bar and modal drawer, rail, expandable rail, permanent drawer), the system bars and insets, and the sheets, full-screen dialogs, drawers and overflow menu over the content. Each screen gives its tab, search, content, FAB and overlay, and nothing else. Which navigation buttons appear comes from Material Next's rules, never from a screen. App Toolkit keeps its screen content, tools, state controls, palettes, assets and product copy.

## Product identity

`src/config/identity.js` is the one place App Toolkit names itself, as `AppGraph.kt` does with `toolkitGraph(appTitle, appIcon) { ... }`. Material Next's `defineProductIdentity()` takes:

| Field          | App Toolkit                                                                             | Read by                                                             |
|----------------|-----------------------------------------------------------------------------------------|---------------------------------------------------------------------|
| `id`, `name`   | `app-toolkit`, App Toolkit                                                              | App bars, expanded rail, drawer header, hub, saved preview settings |
| `icons`        | `app: /logos/icon.svg` (launcher), `logo: /logos/app_logo.svg` (`R.drawable.app_logo`)  | Hub; drawer header                                                  |
| `fonts`        | Google Sans Flex from `fonts/GoogleSansFlex.ttf`; Material Symbols Outlined and Rounded | `--md-ref-typeface-brand` / `-plain`, `loadFonts()`                 |
| `colors`       | The `theme/palettes.css` palettes in picker order; `yellow` is the default              | Palette pickers, prototype and gallery defaults                     |
| `destinations` | Quick Tools, Measure (`numbers`), Play & Decide; the footer and menu of `TOOLKIT`       | The Android preview                                                 |
| `links`        | Repository, privacy policy, code of conduct                                             | Hub drawer                                                          |

Everything else derives from it: `APP` (the shell declaration screens pass to `previewScreen()`), `PRODUCT_CONFIG` (which adds only what the hub alone shows: motion stories, specs, the release), `PALETTES`, `loadFonts()`, and `asset()` / `setAssetBase()`, which move the identity's logo and fonts with every other asset. The assets themselves stay in `public/`.

## Toolkit pages

`src/config/toolkit.js` declares what App Toolkit itself gives the app, with Material Next's `defineToolkit()`: onboarding, settings and its pages, help, support and the changelog sheet, and the drawer and menu entries that open them. It holds only what is the sample's own: its version, palettes, permissions and onboarding pages. The questions and the changelog come from the app: `npm run content` writes `src/config/android-content.js`. Add or change such a page in Material Next, not here.

## Dependencies

It uses Material Next `0.3.x` from npm and needs Node.js 24. The gallery opens each screen in the same page; `screen.html` remains for captures and direct links. Gallery cards start without device frames. Opening screen detail shows a frame automatically, while an explicit `frame=none` URL stays frameless.

Shared frames and badges are copied from the installed package into ignored `public/material-next/` before development, builds and browser QA. Google Sans Flex is copied from the Android design system so the preview uses the same font file as the app. Logos, app icons, illustrations and shapes come from `marketing/assets/`.

## Entry Points

* `index.html` (`src/gallery-page.js`) - Showcase hub with the tabs and the toolkit pages, without category filters.
* `screen.html` (`src/screen-page.js`) - Live interactive device frame (`Phone`, `Fold`, `Desktop`) with palette, contrast, light/dark mode, and per-screen state controls.
* `motion.html` (`src/motion-page.js`) - Material 3 Expressive spatial and effects springs playground and the 35 `MaterialShapes` polygon masks.
* `specs.html` (`src/specs-page.js`) - Extracted App Toolkit color palettes, Google Sans Flex typography scale, and Compose-to-Web component mapping.

## Embedding and captures

`src/embed.js` keeps `setup()`, `mount()`, `mountPart()`, `IDENTITY`, `SCREENS`, `byId`, `WINDOWS`, `shellLayout` and `PARTS` (`shapeBadge`, `toolMetaChips`, `toolOverlay`, `icon`) for motion consumers. Its lifecycle is supplied by `createMarketingEmbed()`. Pass state explicitly for deterministic renders: videos have no `set()`, so the shell renders static and nothing a screen draws may depend on it.

The drawer, rail and overflow menu are screen state like any other (`drawerOpen`, `railExpanded`, `railOpen`, `overflowOpen`), so `screen.html?id=quick-tools&state={"drawerOpen":true}` opens the drawer for a capture.

`screen.html?id=numbers&window=fold&theme=dark&frame=device&panel=none` renders only the screen and frame. `mode=compare&compare=theme|nav|palette|frame` opens a comparison. Palette and theme, window size, frame, system navigation and screen-specific controls are available in the inspector.

The browser check exercises every screen in light and dark at phone, fold and desktop sizes, each state of the tabs, closed desktop navigation, interactive sheets, comparison and the public embed entry point, and mounts every screen, preset, sheet and navigation surface the way videos do (without `set()`) to catch anything that needs it. It checks the web migration; Android screenshot parity remains a separate campaign check.

## 3D device

The phone is Material-Next's own Pixel 9 Pro XL, drawn in 3D by `<mnw-device-frame>` (Material-Next 0.2.0 and later): every framed screen in the gallery, the prototype page, captures and the store listing uses it, with the live screen on its display. It needs no model file. For a phone that turns on scroll, set the frame's `yaw` and `pitch`; for a scene of your own, use `createPixelModel()` from `material-next-web-components/marketing/ui/pixel-model.js`. The `marketing-ui` skill covers both.

## Translated Screens (`src/screens/`)

* `quick-tools.js` - `QuickToolsScreen.kt`: live sensor and torch widgets, Water Eject, Breathe, Material Colors, then More apps.
* `numbers.js` - `MeasureScreen.kt`: ruler and protractor previews, live conversion and per-person bill readouts, Counter, Digit Counter and Reaction Test.
* `play.js` - `PlayScreen.kt`: the Decision Wheel, Random Number, Coin Flip, Dice Roll and the Bell.

A screen lists its sections and states, and the rest is shared. `config/catalog.js` holds every tool once, with its defaults. `kit/workspace.js` draws a tab: the search over the tools of all tabs, loading, failure, the empty catalogue and the sheet a tool opens. A search without results shows `kit/nothing-found.js`: a magnifying glass that looks through the tools, then four tools to open, with a misspelt one first and the tab's own after it, and an ad. `kit/live-widgets.js`, `kit/measure-widgets.js` and `kit/play-widgets.js` draw the cards, and `toolHeader` in `kit/components.js` is the top of every tool: its shape, name, summary and close button, in sheets and in the full-screen Ruler and Protractor. A new tool goes in the catalogue, one of the widget files and a screen's sections.

Cards, section titles and swatches enter one after another with Material Next's `entrance()`.

## Opening the hub

On Windows, double-click `open-marketing-ui.cmd`. On macOS or Linux, run `sh open-marketing-ui.sh`. Both launchers work from any current directory, refresh dependencies on each launch (including after a pull), sync assets and open the gallery in the browser. Node.js and npm must be on PATH. The Windows window stays open on failure so the error remains visible.

## Commands

```bash
npm install
npm run dev      # sync assets and start Vite dev server
npm run build    # sync assets and build production bundle to dist/
npm run qa       # sync assets, check the tool card colours and run browser checks (CHROMIUM_PATH can select a local Chromium)
npm run palettes # regenerate src/theme/palettes.css from Kotlin Color.kt files, and Android's system tones
npm run content  # regenerate the help questions and the changelog from the sample app
npm run tool-cards # regenerate src/kit/tool-cards.css from ToolCardDefaults.kt
```

## Tool card colours

Every Quick Tools, Measure and Play & Decide card is drawn in its tool's own tonal colours, as the app's `ToolCardDefaults.kt` draws them: teal for Compass and Bubble Level, blue for Water Eject, a warm brown for Breathe, red for SOS, pink for Unit Converter and Tip & Bill Splitter, and gold for the rest. `src/kit/tool-cards.css` is generated from that Kotlin file, so the app and the kit share one palette. Edit the Kotlin, then run `npm run tool-cards`; `npm run dev` and `npm run build` regenerate it too, and `npm run qa` fails when the CSS and the Kotlin differ.

A card reads its roles through `--tk-card-*`: `container`, `on-container`, `supporting`, `visual-container` (the inner shape: a live face, a badge, the counter), `accent` and `accent-container`. They resolve to gold, or to the accent a card or a parent names with `data-accent`. Section titles also take `data-accent` from their tools' shared palette so their icon uses `--tk-card-accent` directly, while sponsored content keeps `--tk-sponsored-content`. Hover and press lay the card's text colour over the card at 8% and 10%, and focus rings use the card's accent, so a card keeps its tone in every state. The tool sheet a card opens takes the same accent, Compass and Unit Converter included.

Chance sheets preserve signed 64-bit ranges and presets from `RandomNumberTool.kt`, the six-sided die from `DiceRollTool.kt`, and the original coin vector paths from `CoinFlipTool.kt`. Random Number has an approved web redesign: a result-first tonal panel, experimental Material Web segmented presets and paired filled range fields. Browser motion approximates Compose animation; device screenshot parity has not been verified.

In Chance, tapping the die or coin plays its animation in the widget; tapping the card background opens its sheet. Both sheets reserve the same motion area and keep their height while rolling or flipping.

Counter supports inline add, subtract and reset. Tapping the Reaction Test card opens its sheet; its Start button opens the sheet and begins a timed round. Closing the sheet cancels a running round.

## Measure tool parity

Measure tools are translated from `sample/feature/tiles/.../ui/features/<tool>/views`: Surface Ruler opens full-screen, with edge graduations, draggable lines and cm/in units. Protractor has its graduated dial and drag/slider input. Counter uses a primary-container oval and single-step controls. Bill Splitter uses 10/15/20% segments and exact cent rounding. Unit Converter includes all app units, both editable directions, and tonal unit menus. Reaction Test has delayed signals, false starts and five-round history.

In the Surface Ruler (`kit/ruler.js`), Simple always shows the real centimetres and inches; Advanced has the units, edges, steps, range and calibration, and only Advanced follows them. Each scale has a line of its own, or "Sync cm and in" moves both together: the one moved last stays, and the other comes to it. Only the scales can be dragged, not the space between them. A line ends with its scale and leaves a gap around a number (`kit/lines.js`, which the Protractor's arm uses too). A scale that leaves its side folds into its edge and the next one unfolds, while one that stays on its side never folds: it stretches from centimetres to inches, and slides along when its zero goes to the other end; on its own it keeps its lines in place when its unit changes. The space between them, the lines and the readings move along on App Toolkit's springs (`kit/motion.js`); a still picture and reduced motion show the result at once.

Digit Counter (`kit/digit-counter.js`) counts the digits of every script in a text and shows how often each one is there.

## Bubble Level

The level (`kit/level.js`) has a tube for each direction and a vial for both, in the 16-sided cookie its card has. A direction is level up to 0.5°: its tube and its reading turn to the accent and lose their corners, and the vial turns to the accent when both are level. When the phone stands on an edge, the vial shows a horizon instead of the bubble. The tilt reads in degrees, percent, mm/m or in/ft. The panel's tilt sliders stand for the sensor; nothing in the sheet moves the bubble, as in the app.

## Ruler scale

The web ruler uses a simulated 160 dpi baseline, not a measured physical display DPI; calibrate it in Advanced against a real ruler before measuring. Calibration stays in prototype state. Browser rendering, haptics, digit transitions and device screenshot parity have not been verified against an Android device.

Bill Splitter supports USD, EUR, GBP, RON (lei), JPY and INR. Currency selects the denomination, without exchange conversion, and updates the sheet and overview together. JPY uses whole-yen inputs and rounding; other currencies use two decimal places. Include tip toggles the animated percentage controls and preserves the chosen percentage when disabled.

Protractor opens full-screen like Surface Ruler, with the straight edge on the left in portrait and the bottom in landscape, a draggable angle arm and a keyboard-accessible slider. This is an approved web redesign rather than the current Compose sheet arrangement.

Unit Converter pairs two editable value cards with full unit names, category icons and a swap action that preserves the quantity. Protractor adds angle classification, a highlighted sector and 0/45/90/180-degree presets.

Protractor docks its controls beside the dial in landscape and below it in portrait. Converter unit selectors use Material Web select popovers; the swap action uses a momentary button with keyboard focus indication.

The components page is a debug page in the app, so the kit does not draw it. Quick Tools ends with a "More apps" carousel, hidden while searching; the app draws the same carousel with the library's `AppShowcase`. Water Eject is an explicit-start 165 Hz sine tone with a 30-second limit; Stop, sheet dismissal, leaving the screen or hiding the page stop audio and release its context. The feature is a marketing web prototype, with no water-damage-repair guarantee. Finger chooser and team maker are not implemented.

Decision Wheel accepts 2–12 directly editable choices, one per line. Spinning locks edits until the chosen segment settles; reduced motion shows the result without a prolonged spin. Water Eject uses expanding rings with a reduced-motion fallback and fills its section row.

Quick Tools bounds its projected content to an explicit scroll viewport so tool hit regions cannot extend over the shell navigation. Touch regression checks switch tabs at five scroll offsets.

Decision Wheel no longer has preset chips. Morse & SOS has one message field, prefilled with SOS, above one Start flashing / Stop button. The signal card is titled SOS whenever the whole message spells SOS (`sos`, `S.O.S.`, `S O S`) and Morse message otherwise, and its code segment draws dots and dashes as `·` and `−`, wrapping only between characters. This marketing preview does not control the camera torch.

## Native ad previews

The prototype's Show ads switch reveals one shared sponsored-content layout on each overview: Quick Tools after Light & signals, Measure between Convert & split and Count & time, and Play & Decide below Chance. Search hides these previews. They are static layout samples, not live ad requests, and are absent when Show ads is off. The card uses the sponsored palette (`--tk-sponsored-*`), a muted rosewood that no tool uses and that is not Material's error colour, so an ad does not look like a tool or like SOS.

## Bell design preview

Open Play & Decide and choose Bell under Toys. The tool sheet pairs a filled bell on the nine-sided cookie shape with the shake instruction and Ring bell button. The layout stacks on phones and places the bell beside the controls in wider windows. In the preview inspector, open the Bell sheet and use Simulate shake. The Bell without motion and Bell ringing (silent capture) presets cover the fallback and a fixed ringing pose. The browser uses a trimmed, mono edit of [Bell Ring by Universfield](https://pixabay.com/sound-effects/film-special-effects-bell-ring-123742/) under the [Pixabay Content License](https://pixabay.com/service/license-summary/).

The design proposes one chime per deliberate shake while the sheet is open and the sample app is in the foreground. Rapid taps play immediately, with up to three overlapping strikes and small pitch and volume variations. Dismissal or backgrounding stops the audio. The large bell swings at the recorded impacts. The sound arcs pulse at each impact, and the motion settles with the playback tail. Reduced motion shows still sound arcs during the chime. A live status announces the ring to assistive technology. Keep the Ring bell button available on devices without a motion sensor.

## Water Eject captures

`waterCapture: true` holds an explicit `waterRunning` / `waterSeconds` state without starting audio, creating a timer or resetting the running preview. Use it for stills and deterministic checks. The idle and running readouts, 200dp visual, button labels, guidance and note follow `WaterEjectTool.kt` and the sample's English resources. `scripts/check-water-eject.mjs` checks ready and running copy, a stable countdown and silent capture behavior.
