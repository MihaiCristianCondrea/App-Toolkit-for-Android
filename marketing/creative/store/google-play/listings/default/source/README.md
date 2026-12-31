# Default listing: source

App Toolkit's default listing visuals, redrawn December 31, 2026 from the kit's current screens: 8 phone, 4 tablet, 4 foldable and 4 desktop screenshots, the feature graphic, the TV banner and the icon, all rendered with Remotion from the UI kit's real screens (`marketing/ui`). They replace the sourceless visuals of the retired `default-legacy` listing, which is no longer in the repository.

**Upload with the redesigned app, not before.** The screenshots and the text show the redesign as the UI kit draws it: Measure, Play & Decide, the Decision Wheel and Water Eject are not in the Compose app on Google Play yet. Play requires the listing to show the app people install, so these go up with the release that ships the redesign.

| File                                                   | What it shows                                                                                                                                                          |
|--------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| phone `1-quick-tools.png` to `8-sos.png`               | Quick Tools, Measure, Play & Decide, the Decision Wheel picking Sushi, the full-screen Protractor at 60 degrees, the Tip & Bill Splitter, Water Eject, Morse & SOS     |
| tablet `1-quick-tools.png` to `4-unit-converter.png`   | Quick Tools, Measure, Play & Decide and the Unit Converter in the app's tablet layout (navigation rail) on the Pixel Tablet, 3840 x 2160                               |
| foldable `1-quick-tools.png` to `4-unit-converter.png` | Quick Tools (`4:3`), Measure (`1:1`) and Play & Decide (`4:3`) on the open Pixel 9 Pro Fold, plus the Unit Converter (`10:16`) on the closed one's cover screen        |
| desktop `1-quick-tools.png` to `4-unit-converter.png`  | The same four in a desktop window with the permanent drawer, on the Pixelbook Go, 3840 x 2160                                                                          |
| `feature-graphic.png`                                  | "App Toolkit" and "Everyday tools to measure, signal and decide" between two phones: Quick Tools and Play & Decide. Whole at 1024 x 500 and when Play crops it to 16:9 |
| `tv-banner.png`                                        | The toolbox and the name, 1280 x 720. The same drawing is the sample app's own `tv_banner`                                                                             |
| `icon.png`                                             | The toolbox (`marketing/assets/logos/icon.svg`, from `.idea/icon.svg`) on a transparent ground, 32-bit PNG                                                             |

## How it is made

A Remotion project of stills (`src/Root.tsx`), one per graphic, each a pure function of its props (`locale`, `index`):

- `strings/<locale>.json`: every caption (`lines`, the `highlight` drawn on the pill and its Material Symbol `icon`), every alt text, and the feature graphic's text. A new language is a new strings file listed in `src/strings.ts`.
- `src/screens.ts`: which kit screen and state each screenshot mounts.
- `src/listing.ts`: the custom listings that share this source and what each changes (captions, screens, shapes, colours). They keep every position; `lifts` moves a phone up a little when its result would be cut off. `src/palettes.ts` has the themes to choose from. `npm run render -- --listing=<id>` draws one into `../../custom/<id>/listing/`.
- `src/paper.ts` and `src/Confetti.tsx`: the paper over the free ground of a listing that has `confetti`, clear of devices, titles and shapes. Only Decision Wheel has it.
- `src/LitScreen.tsx`: mounts a kit screen through `src/kit.ts` (`marketing/ui/src/embed.js`), in its device frame and window (`phone`, `fold`, `desktop` or a custom size), and holds the still until Material Web has settled and every entrance, such as a sheet sliding in, has finished. Ads are off.
- `src/DeviceArtFrame.tsx`: wraps a bare screen in Android Studio's device art (`pixel_tablet` or `pixel_9_pro_fold/closed`), with the shadow on the art alone.
- `src/theme.ts` and `src/look.ts`: everything that is App Toolkit's own: colours, the shape set, the phones' poses, the side the large-screen captions stand on and every placed shape. With `src/kit.ts`, `src/screens.ts`, `src/Icon.tsx` and `strings/`, these are the only files that differ from Smart Cleaner's listing.
- `src/decor.ts`: the three shape roles (backdrop, bridge, accent), the clearance rules, the devices that show in each screenshot and the seeded decoration of the large-screen sets. `src/layout.ts`: where devices and texts stand, and the checks. A render stops when a shape is cut, leaves a sliver at a cut, touches a device, a title or another shape; when a device covers a title or another device or leaves a sliver in the next screenshot; when two neighbouring phones stand alike; or when the 16:9 crop would cut a phone. `npm run check` runs the same checks in a second, without a browser.
- `src/Caption.tsx`: the caption of every set, with its 20% and box checks.
- `src/Phone.tsx`: the 8640 x 1920 phone panorama and `PhoneShot`, which frames one 1080 x 1920 screenshot of it. Captions follow the `play-store-media` skill's caption rule (`references/captions.md`).
- `src/PhoneAt.tsx`: a real screen on the 3D Pixel, turned. `src/Shape.tsx`: any shape from `marketing/assets/shapes`.
- `src/Foldable.tsx`: unfolded `4:3` (`2880 x 2160`) and `1:1` (`2160 x 2160`) stills on the open Pixel 9 Pro Fold, and folded `10:16` (`1200 x 1920`) stills on the closed cover screen. The shapes differ, so each image stands alone.
- `src/Wide.tsx`: tablet (`Pixel Tablet`) and desktop (`Pixelbook Go`) stills, laid out at 1920 x 1080 and rendered at 2x. Each image stands alone, with the whole device beside its caption.
- `src/FeatureGraphic.tsx`, `src/TvBanner.tsx`, `src/Icon.tsx`.
- `scripts/render.mjs`: bundles once, renders every still per language into `../listing/<locale>/graphics/`, flattens the screenshots and the feature graphic to 24-bit PNG, writes `alt-text.txt`, and writes review strips to `output/` (not committed).
- `metadata.json`: the metadata written into the uploaded files.

```bash
cd ../../../../../../ui && npm install && npm run assets    # the kit and its assets first
cd - && npm install
npm run dev                                                  # Remotion Studio, to preview every still
npm run check                                                # the layout checks alone
npm run render                                               # every language; or: npm run render -- en-US
npm run render -- --listing=decision-wheel                   # a custom listing that shares this source
npm run banner                                               # the sample app's own tv_banner.png, all densities
python3 ../../../../../../.agents/skills/first-party/metadata/files-metadata/scripts/inject_metadata.py --manifest metadata.json \
  --readme ../../../../../../README.md ../listing/en-US/graphics/*/*.png
cd ../../.. && node scripts/validate.mjs
```

`REMOTION_BROWSER` (or `CHROME_PATH`) points the render at a local Chrome Headless Shell; without it Remotion downloads its own.

## Decisions

- Captions in the style Google uses for Chrome and its other apps (November 6, 2026): centred, the key word on an amber pill with the tab or tool icon the app shows for that screen.
- One look for every graphic: a warm cream ground, suns, flowers and clovers in the toolbox's yellows behind the devices, and a few whole hearts, squares and gems as accents. The shapes and their places are this app's own. The screens are drawn in the kit's `yellow` palette, the app's default.
- Phones vary: turned and straight ones take turns, none past 11 degrees, and the protractor hangs from the top with its caption below.
- The first three screenshots are the three tabs, so they say what the app is; then the tools added in the redesign.
- Water Eject's caption says what it does ("A tone for a wet speaker"), as the app does: it can help, it doesn't repair water damage.
- The Decision Wheel shows typed choices and rests on its pick under the pointer, the state a spin leaves it in.
- A phone that leaves a screenshot goes on in the next one. Tablets, desktops and foldables stand whole in their own image.
- The feature graphic has no icon, as Google recommends. It keeps two devices by the owner's choice, which Google also advises against (neither is a requirement), so some promotion formats may skip the graphic.
- Tablet, foldable and desktop screenshots carry captions by the owner's choice (December 24, 2026). Google asks to leave extra text out of tablet and Chromebook screenshots because Play can crop it on some screens.
- The icon has no background of its own: Play keeps the alpha. On a white page the cream lid has little edge; that comes from the artwork and the launcher's white background, not from this render.


The October 30 audit removes the outdated wallpaper-colour claim from the description. The Protractor artwork is refreshed from the current kit without the removed Angle label or instructions. The More apps footer and its details are ad-free and optional; the three primary tabs stay intact.
