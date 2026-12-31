# Google Play listing

App Toolkit's store listings as files: the default listing and the custom ones, with the source that renders their visuals and the files that are uploaded. Only the Play app is listed here; the library is not marketed.

```text
google-play/
├── contact-email.txt, contact-website.txt, default-language.txt
├── scripts/validate.mjs            Play's rules, for every listing and language
└── listings/
    ├── default/                    the main store listing
    │   ├── source/                 what makes it: a Remotion project, strings/<locale>.json, metadata.json, README
    │   └── listing/<locale>/       what is uploaded: title, short and full description, graphics/
    │       └── graphics/           icon/, feature-graphic/, phone-, tablet-, foldable-, desktop-screenshots/, tv-banner/
    └── custom/<id>/                a listing for one audience: listing.json, keywords.txt, what it changes in source/, listing/<locale>/
```

One source renders every language: `strings/<locale>.json` becomes `listing/<locale>/`. The custom listings share the default listing's source and keep only what they change in their own `source/`. The listing ships in English (en-US) only for now.

| Listing                                                                         | Status                                                                          | Visuals                                                                                                                                                  |
|---------------------------------------------------------------------------------|---------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------|
| [default](listings/default/source/README.md)                                    | ready, upload with the redesigned release                                       | 8 phone, 4 tablet, 4 foldable and 4 desktop screenshots, feature graphic, TV banner and icon, rendered with Remotion from the UI kit                     |
| `default-legacy`                                                                | retired, removed from the repository                                            | The listing before the redesign: 4 phone and 4 tablet screenshots, feature graphic and icon, no source                                                   |
| [decision-wheel](listings/custom/decision-wheel/source/README.md)               | live with its earlier text and pictures; the new ones here are not uploaded yet | 8 phone, 4 tablet, 4 foldable and 4 desktop screenshots and the feature graphic, on the default's positions with their own captions, colour and confetti |
| [ruler-and-protractor](listings/custom/ruler-and-protractor/source/README.md)   | live with its earlier text and pictures; the new ones here are not uploaded yet | 8 phone, 4 tablet, 4 foldable and 4 desktop screenshots and the feature graphic, on the default's positions with their own captions and shapes           |
| [speaker-water-eject](listings/custom/speaker-water-eject/source/README.md)     | live with its earlier text and pictures; the new ones here are not uploaded yet | 8 phone, 4 tablet, 4 foldable and 4 desktop screenshots and the feature graphic, on the default's positions with their own captions, shapes and colour   |
| [tip-and-bill-splitter](listings/custom/tip-and-bill-splitter/source/README.md) | live with its earlier text and pictures; the new ones here are not uploaded yet | 8 phone, 4 tablet, 4 foldable and 4 desktop screenshots and the feature graphic, on the default's positions with their own captions, shapes and colour   |
| [unit-converter](listings/custom/unit-converter/source/README.md)               | live with its earlier text and pictures; the new ones here are not uploaded yet | 8 phone, 4 tablet, 4 foldable and 4 desktop screenshots and the feature graphic, on the default's positions with their own captions, shapes and colour   |

## Change a listing

1. Text: edit `listing/<locale>/*.txt`.
2. Visuals: edit `source/` (code or strings), then render it with `npm run render`; it writes straight into `listing/`. Anything rendered from `source/` can be rebuilt from Git history; visuals without a source move to a retired listing of their own first (`listings/<name>-legacy/`), as the `play-store-listing` skill describes.
3. `node scripts/validate.mjs` here, then upload.
