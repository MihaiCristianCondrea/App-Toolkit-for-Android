# Default listing: source

Smart Cleaner's default listing visuals, redrawn December 24, 2026: 8 phone, 4 tablet, 4 foldable and 4 desktop screenshots, the feature graphic, the TV banner and the icon, all rendered with Remotion from the UI kit's real screens (`marketing/ui`), the phones on Material Next's 3D Pixel 9 Pro XL.

This is a working example. Replace everything that describes Smart Cleaner when you start another app's listing.

| File                                                  | What it shows                                                                                                                                                                                                                   |
|-------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| phone `1-dashboard.png` to `8-metadata-sanitizer.png` | The Dashboard, Quick Clean at 55%, the Gallery Cleaner's swipe screen, App Manager with usage access, the storage breakdown, Duplicates with the recommended strategy, Large Files with two selected and the Metadata Sanitizer |
| tablet `1-dashboard.png` to `4-large-files.png`       | The Dashboard, App Manager, System Monitor and Large Files in the app's tablet layout (expanded navigation rail) on the Pixel Tablet, 3840 x 2160                                                                               |
| foldable `1-dashboard.png` to `4-large-files.png`     | The Dashboard (`4:3` unfolded), App Manager (`1:1` unfolded) and System Monitor (`4:3` unfolded) on the open Pixel 9 Pro Fold, plus Large Files (`10:16` folded cover screen)                                                   |
| desktop `1-dashboard.png` to `4-large-files.png`      | The same four in a desktop window with the permanent drawer, on the Pixelbook Go, 3840 x 2160                                                                                                                                   |
| `wear-os-screenshots/`                                | Carried over: the storage status, the clean button and the app's icon on a watch, 454 x 454                                                                                                                                     |
| `feature-graphic.png`                                 | "Smart Cleaner" and "Clear clutter and keep what matters" between two phones: the Dashboard and Quick Clean. Whole at 1024 x 500 and when Play crops it to 16:9                                                                 |
| `tv-banner.png`                                       | The broom and the name, 1280 x 720. The same drawing is the app's own `tv_banner`                                                                                                                                               |
| `icon.png`                                            | The broom (`marketing/assets/logos/icon.svg`) on a transparent ground, 32-bit PNG                                                                                                                                               |

## How it is made

A Remotion project of stills (`src/Root.tsx`), one per graphic, each a pure function of its props (`locale`, `index`), built from App Toolkit's default listing source so the two listings work the same way:

- `strings/<locale>.json`: every caption (`lines`, the `highlight` drawn on the pill and its Material Symbol `icon`, the one the app shows for that screen), every alt text, the Wear OS screenshots' alt text and the feature graphic's text. A new language is a new strings file listed in `src/strings.ts`.
- `src/screens.ts`: which kit screen and state each screenshot mounts.
- `src/LitScreen.tsx`: mounts a kit screen through `src/kit.ts` (`marketing/ui/src/embed.js`), in its device frame and window (`phone`, `fold`, `desktop`, or custom `WindowSpec`), and holds the still until Material Web has settled.
- `src/DeviceArtFrame.tsx`: wraps a bare `LitScreen` inside two-layer Android Studio device art (`pixel_tablet` or `pixel_9_pro_fold/closed`).
- `src/theme.ts` and `src/look.ts`: everything that is Smart Cleaner's own: colours, the shape set, the phones' poses, the side the large-screen captions stand on and every placed shape. With `src/kit.ts`, `src/screens.ts`, `src/Icon.tsx` and `strings/`, these are the only files that differ from App Toolkit's listing.
- `src/decor.ts`: the three shape roles (backdrop, bridge, accent), the clearance rules, the devices that show in each screenshot and the seeded decoration of the large-screen sets. `src/layout.ts`: where devices and texts stand, and the checks. A render stops when a shape is cut, leaves a sliver at a cut, touches a device or a title or vanishes on another shape; when a device covers a title or another device or leaves a sliver in the next screenshot; when two neighbouring phones stand alike; or when the 16:9 crop would cut a phone. `npm run check` runs the same checks in a second, without a browser.
- `src/Caption.tsx`: the caption of every set, with its 20% and box checks.
- `src/Phone.tsx`: the 8640 x 1920 phone panorama and `PhoneShot`, which frames one 1080 x 1920 screenshot of it. Captions follow the `play-store-media` skill's caption rule (`references/captions.md`).
- `src/PhoneAt.tsx`: a real screen on the 3D Pixel, turned. `src/Shape.tsx`: any shape from `marketing/assets/shapes`.
- `src/Foldable.tsx`: unfolded `4:3` (`2880 x 2160`) and `1:1` (`2160 x 2160`) stills on the open Pixel 9 Pro Fold, and folded `10:16` (`1200 x 1920`) stills on the closed cover screen. The shapes differ, so each image stands alone.
- `src/Wide.tsx`: tablet (`Pixel Tablet`) and desktop (`Pixelbook Go`) stills, laid out at 1920 x 1080 and rendered at 2x. Each set is one strip: a device runs over the edge and goes on in the next screenshot.
- `src/FeatureGraphic.tsx`, `src/TvBanner.tsx`, `src/Icon.tsx`.
- `scripts/render.mjs`: bundles once, renders every still per language into `../listing/<locale>/graphics/`, flattens the screenshots and the feature graphic to 24-bit PNG, writes `alt-text.txt` (the Wear OS screenshots included), and writes review strips to `output/` (not committed).
- `metadata.json`: the metadata written into the uploaded files.

```bash
cd ../../../../../../ui && npm install && npm run assets    # the kit and its assets first
cd - && npm install
npm run dev                                                  # Remotion Studio, to preview every still
npm run check                                                # the layout checks alone
npm run render                                               # every language; or: npm run render -- en-US
npm run banner                                               # the app's own tv_banner.png, all densities
python3 ../../../../../../.agents/skills/first-party/metadata/files-metadata/scripts/inject_metadata.py --manifest metadata.json \
  --readme ../../../../../../README.md ../listing/en-US/graphics/*/*.png
cd ../../.. && node scripts/validate.mjs
```

`REMOTION_BROWSER` (or `CHROME_PATH`) points the render at a local Chrome Headless Shell; without it Remotion downloads its own.

## Decisions

- Captions in the style Google uses for Chrome and its other apps: centred, the key word on the app's green pill with the icon the app shows for that screen. Words follow the brand rules (`marketing/briefs/do-not-do.md`): "clutter", never "junk"; no speed, battery or recovered-space promises.
- One look for every graphic: a pale mint ground, soft cookies in Android greens behind the devices and a few whole squares, crosses and rounded triangles as accents. The shapes and their places are this app's own. The screens are drawn in the kit's `android-vivid` palette, the app's default.
- Phones vary: turned and straight ones take turns, none past 9 degrees, and the storage breakdown hangs from the top with its caption below.
- A device that leaves a screenshot goes on in the next one, on the phones and on the tablet and desktop strips. Google allows an interface that breaks across several screenshots.
- The feature graphic has no icon, as Google recommends. It keeps two devices by the owner's choice, which Google also advises against (neither is a requirement), so some promotion formats may skip the graphic.
- No WhatsApp or Telegram screens: Play's graphics may not carry other companies' trademarks.
- Tablet, foldable and desktop screenshots carry captions by the owner's choice (December 24, 2026). Google asks to leave extra text out of tablet and Chromebook screenshots because Play can crop it on some screens.
- The icon has no background of its own: Play keeps the alpha and applies its mask.
- The listing text keeps the title and short description on Google Play today; the full description drops the emoji headings, the calls to action, the praise and the "without quality loss" claim of the earlier one.
