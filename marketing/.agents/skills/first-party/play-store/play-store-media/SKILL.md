---
name: play-store-media
description: >
  Render Google Play phone, tablet and foldable screenshots, feature graphics,
  Android TV banners and app icons from real app screens and artwork. Validate aspect ratios, device
  rendering, exports, captions and alt text per locale
  against Play's rules. Use for a new default listing design or a custom store listing
  for one audience. Works with play-store-listing, which keeps the listings, their files and retired uploads.
metadata:
  author: Mihai-Cristian Condrea
  last-updated: '2026-12-24'
  keywords:
  - google-play
  - screenshots
  - foldables
  - pixel-3d
  - tablet
  - feature-graphic
  - tv-banner
  - app-icon
  - aso
  - custom-store-listings
---

# Play Store media

Render the app's real screens with one listing source for the required sizes and languages. [Play Store Listing](../play-store-listing/SKILL.md) covers file placement, listing changes, and retired uploads. Follow [Writing Style](../../../../../../.agents/skills/first-party/writing-style/SKILL.md) for copy.

## 1. Ask first

1. **Which listing?** The default listing, or a custom store listing. A custom listing is for one audience (for example "developers learning Jetpack Compose"), with its own screenshots order, captions, text and search keywords. Ask who the audience is.
2. **Languages:** captions and alt text are written in English. Ask whether to translate them; the design renders any language from its strings file.
3. **Look.** Start with the approved app brand. Use [Material UI](../../../official/google/material-ui/SKILL.md) for Material guidance and [Taste](../../../third-party/leonxlnx/taste-skill/SKILL.md) when exploring composition. Reuse suitable [shared marketing assets](../../../../../assets/README.md). Review representative shots before applying a new look to the set.

## 2. Store checks

Use [Play Console's preview asset guidance](https://support.google.com/googleplay/android-developer/answer/9866151) for current requirements and promotion recommendations, including dedicated rules for foldables, Wear OS, TV, Automotive and XR. The bundled listing validator checks screenshot ratios and has separate foldable dimension, size, count and aspect-ratio checks. Recheck Google's live limits before uploading.

| Asset                       | Rule                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                |
|-----------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Phone screenshots           | Play requires at least 2 screenshots across device types and allows up to 8 per device type. JPEG or 24-bit PNG, no alpha. Sides 320 to 3,840 px, long side at most twice the short side. For Play promotion formats that use app screenshots, supply at least four at 1080 x 1920 (9:16) or 1920 x 1080 (16:9) or larger.                                                                                                                                                                                          |
| First three screenshots     | Mostly the app's UI.                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                |
| Wear OS screenshots         | Only the app's own interface, as the version on that track draws it. No launcher, watch face, device frame, added text or background, transparency or mask. 1:1, at least 384 x 384. Google Play rejected a release over a picture of the watch's app list                                                                                                                                                                                                                                                          |
| Captions on screenshots     | Only if needed, at most 20% of the image, large and readable, on a calm background.                                                                                                                                                                                                                                                                                                                                                                                                                                 |
| Status bar                  | Clean: no notifications or carrier; full Wi-Fi, signal and battery.                                                                                                                                                                                                                                                                                                                                                                                                                                                 |
| Alt text                    | One per screenshot, at most 140 characters, never starting with "Photo of" or "Image of".                                                                                                                                                                                                                                                                                                                                                                                                                           |
| Tablet and Chromebook       | For large-screen promotion, supply at least 4 per target, 16:9 or 9:16, with each side between 1,080 and 3,840 px for the bundled validator. Google asks to leave out text that is not part of the app, because Play can crop it on some screens; it is advice, and this house style adds a short caption at the side. They must show the app's own large-screen layout, not a phone screen stretched or centred.                                                                                                   |
| Foldable screenshots (apps) | Optional dedicated Play set, but when provided upload **3 to 8** PNG/JPEG images, each **960 to 3,840 px per side**, **8 MB maximum**. Include at least **one 1:1 unfolded square inner-display** screenshot, **one 4:3 landscape unfolded wide inner-display** screenshot, and **one 10:16 portrait folded outer-display** screenshot. Other allowed ratios for additional foldable images are 3:4, 16:10, 16:9 and 9:16. Use the dedicated Foldable Screenshots category, not tablet or phone screenshot folders. |
| Feature graphic             | 1024 x 500, JPEG or 24-bit PNG, no alpha: required. Google also advises keeping the logo, name and slogan near the centre, using a strong colour (not plain white, black or dark grey) and leaving out store badges, repeated app icons and device images. The last two are advice, not rules: this house style leaves the icon out but shows two devices, so some promotion formats may skip the graphic. See [the feature graphic](#feature-graphic).                                                             |
| Android TV banner           | Only for an app on Android TV, and required there: 1280 x 720, JPEG or 24-bit PNG, no alpha. The app itself carries the same drawing as `tv_banner`, 320 x 180 at `xhdpi`.                                                                                                                                                                                                                                                                                                                                          |
| App icon                    | 512 x 512, 32-bit PNG with alpha, at most 1,024 KB, no text or badges. Play keeps the alpha and applies its mask.                                                                                                                                                                                                                                                                                                                                                                                                   |
| Everywhere                  | No rankings or praise ("Best", "#1", "Top", "New"), no prices or promotions, no download counts, no testimonials, no calls to action ("Download now"), nothing time-limited, no unrelated third-party trademarks or implied endorsements. A correctly depicted Pixel device may show its authentic back mark if the artwork and usage comply with applicable branding rules. Do not place the Google Play badge or other store badges inside listing screenshots or feature graphics.                               |

Translated text without translated graphics shows the default language's graphics, so translate captions and graphics together.

## 3. Design rules

- **Real screens only.** Mount supported screens and states from [Marketing UI](../../marketing/marketing-ui/SKILL.md). Keep the real app's content, interaction states, window layout and display geometry intact. Refresh the content snapshot when the app uses one, and render each content type with its actual artwork.
- **Phone screenshots: use Material Next's 3D Pixel.** Default to the Pixel 9 Pro XL model in Material Next `<mnw-device-frame device="pixel_9_pro_xl">`, with the real Marketing UI phone screen in the display. Supply the Google mark on the phone's back through the frame's `logo` property using a properly sourced, host-owned white-on-transparent logo mask. The 3D model does **not** include this logo by default. Preserve a crisp, readable front screen; use an angled or back view only when it adds value and keeps the product clearly represented. Wait for `frame.updateComplete` and verify WebGL actually rendered before capturing. Do not substitute a flat generic phone frame or invent the app UI.
- **Tablet screenshots: use tablet art.** Use `marketing/assets/device-frames/pixel_tablet/` (`back.webp`, `mask.webp`, `layout`) as the tablet device asset, composited around the real tablet-window Marketing UI screen. `<mnw-device-frame>` does not currently provide a Pixel Tablet preset, so do not invent `device="pixel_tablet"`. Match the display opening using the asset's layout data. Verify the app's actual large-screen layout and legibility.
- **Foldable screenshots: capture distinct postures.** Produce the exact **1:1 unfolded square inner**, **4:3 landscape unfolded wide inner**, and **10:16 portrait folded outer** app layouts; do not crop, stretch or rotate a phone screenshot to imitate a foldable. Use the corresponding emulator profiles or verified Marketing UI window sizes and compare with the actual Compose UI. Existing Pixel 9 Pro Fold open/closed art may frame matching captures, but device decoration is optional and never changes the required screenshot aspect ratio. Ensure the rendered *entire image* matches the intended Play aspect ratio, not just the screen inset.
- **Phone set.** Cut the phone screenshots from one panorama, with the [shapes and poses](#shapes-and-poses) below. Keep each image legible on its own and use one type and colour system across the set.
- **No ads.** Screenshots never show ad UI: mount screens with ads off (the kit's default).
- **Large screens show the large-screen app.** Tablet and desktop screenshots mount the kit's screens at a wide window (`window: "fold"` or `"desktop"`, see [`marketing-ui`](../../marketing/marketing-ui/SKILL.md)), which apply the Android client's own adaptive rules: the rail or permanent drawer, the grid columns, list and detail side by side. If the kit can't draw a screen at that width yet, port the rule from the Android code first; never fake it in the store source.
- **Tablet and desktop sets.** Use the Pixel Tablet asset for tablets. For desktop, choose device art that fits the actual window or use direct captures. Apply the required output dimensions for each target and keep app controls legible. Put a short caption, two or three lines, on one side and the whole device on the other; tablets and desktops take opposite sides. A large-screen device never crosses into another screenshot. Tell the owner that Google advises against extra text on tablet and Chromebook screenshots.
- **Foldable sets.** Use the 1:1, 4:3 and 10:16 export profiles. Each image stands alone: the caption beside the device in 4:3 and above it in 1:1 and 10:16, with the whole device in view.
- **Captions.** Keep them optional, brief and readable at listing size. If a listing uses the two-line pill style, use the [caption reference](references/captions.md) for its layout and checks.
- **Order.** Lead with the product's core: the first three tell what the app is. Then the features, then the habit (saving, history).
- **App icon.** Render it from the launcher icon itself, never redrawn. Keep it a PNG without a background of its own when the foreground artwork stands on its own (Play supports transparency); add the launcher's background only when the artwork needs it to read. Capture it with a transparent page background (`omitBackground`), or the page colour fills the alpha.

### Shapes and poses

Every app has its own look, so two apps on one developer page never seem to share a template. What an app owns sits in two files: `src/theme.ts` (ground, ink, pill and shape colours) and `src/look.ts` (its shape set, seed, phone poses and placed shapes). Pick shapes that suit the app's icon and UI, and don't reuse another app's set or poses.

Each shape has one role:

| Role     | Size                                   | Where                                                                                      |
|----------|----------------------------------------|--------------------------------------------------------------------------------------------|
| Backdrop | larger than the device, or close to it | Behind one device, showing around it. It may run off the image or into the next screenshot |
| Bridge   | as large as a backdrop                 | Across the cut between two screenshots, showing at least 90 px on both sides               |
| Accent   | under 200 px on a 1080 px wide image   | Whole and visible: clear of the device, the title, the image's edges and other accents     |

- Use one backdrop per screenshot and one or two accents. A shape is either behind the device or fully visible. Half-hidden small shapes look like mistakes.
- An accent never sits on a shape of its own colour. Avoid near-black small shapes on a pale ground.
- One outlined shape per set is enough.
- Vary the phones: turned and straight ones take turns, two straight neighbours stand at different heights, and one hangs from the top with its caption below. Choose the strongest turn per app and keep the UI readable; 9 degrees suits dense lists, up to 25 suits simple screens.
- **Keep the phone set continuous.** A phone that crosses the edge of a screenshot goes on in the next one, at the same place and with the same screen; otherwise it looks cut off by mistake. The template draws every phone on the whole strip, and the checks stop one that leaves a sliver, covers a title or overlaps its neighbour. Google allows an interface that breaks across several screenshots.
- Tablet, foldable, desktop and custom listings use the same shape set. Large-screen images are decorated by `decorate()` from the app's seed, so they vary between images but not between renders.

The render stops when one of these rules is broken. `npm run check` runs the same checks without a browser.

### Feature graphic

The name and one line in the middle, between two phones with real, current screens, on two backdrops and a few accents. No launcher icon: Google advises against repeating it here.

Play also shows this image cropped to 16:9 in search results, which removes about 67 px from each side. Keep both phones and all text inside the middle 889 px. The render checks it and writes the cropped version to `output/` for review. Draw it at 3x and scale down, so the small UI text stays sharp.

### Android TV banner

The launcher icon on one backdrop, the app's name beside it, one corner shape and one accent, in the listing's own colours. The name is required: the TV launcher shows no label. No tagline, because it is unreadable at 320 x 180. `npm run banner` writes `tv_banner.png` for every density into the app's resources, and `npm run render` writes Play's 1280 x 720 copy.

## 4. Build it

Each listing has one source that renders every language: `marketing/creative/store/google-play/listings/<listing>/source/` (layout in [`play-store-listing`](../play-store-listing/SKILL.md)). Start it from [`template`](template/), a complete Remotion source (Smart Cleaner's default listing, December 2026):

```text
source/
├── README.md               what the visuals show, decisions, how to render
├── metadata.json           metadata manifest for the uploaded files (paths point into ../listing/)
├── strings/<locale>.json   captions and alt text per screenshot, foldable postures, feature graphic text
├── src/theme.ts, look.ts   the app's own colours, shapes, poses and placed shapes
├── src/kit.ts              where the app's UI kit is mounted from
├── src/screens.ts          the kit screen and state each screenshot mounts
├── src/decor.ts, layout.ts the shape rules, seeded decoration and layout checks; shared, change them here first
├── src/*.tsx               phone, tablet, foldable, desktop, feature graphic, TV banner and icon stills
├── scripts/sync-assets.mjs the kit, device frames and marketing/assets/shapes for the render
├── scripts/render.mjs      renders every strings/<locale>.json into ../listing/<locale>/graphics/ and alt-text.txt
├── scripts/check.mjs       the layout checks alone
└── output/                 review images; not committed
```

For another app, replace `theme.ts`, `look.ts`, `kit.ts`, `screens.ts`, `Icon.tsx`, `strings/`, `metadata.json` and the README, and keep the shared files as they are. Drop the sets the app has no layout for. In `render.mjs`, `BANNERS` lists the densities the app ships. For `listings/custom/<id>/source/`, add one `../` to the relative paths in `scripts/`.

A custom listing that reuses the default listing's look keeps its own `source/` with its own strings and screen order; copy the default source and change those. One that shows the default listing's graphics as they are is text only: its `source/README.md` says so, nothing is copied after a render, and the default's graphics and `alt-text.txt` are uploaded with it.

## 5. Publish

1. If the images being replaced have no source (device screenshots), keep their listing as a retired listing, `listings/<name>-legacy/` with a full README, or move them into a custom listing that still uses them ([`play-store-listing`](../play-store-listing/SKILL.md)). Run the content snapshot refresh.
2. `npm install`, then `npm run render` in `source/` (all languages, or one: `npm run render -- en-US`). It writes straight into `listing/<locale>/`. Review each image at listing size and full size. Review the joined strips when the composition uses them.
3. Run the store's validator. For every included foldable set, verify the presence of 1:1 unfolded, 4:3 unfolded and 10:16 folded images, with distinct real UI layouts; for phones, verify the Material Next 3D Pixel and supplied back logo; for tablets, verify the Pixel Tablet asset.
4. Write metadata into every published file with [`files-metadata`](../../metadata/files-metadata/SKILL.md): record each screenshot's alt text in its file entry and verify the output metadata.
5. Upload in Play Console (or with Gradle Play Publisher), and paste the alt text per screenshot.
