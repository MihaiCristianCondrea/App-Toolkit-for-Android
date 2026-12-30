# Custom store listings

One folder per custom store listing, each for one audience, in the same layout as `default/`:

```text
<id>/
├── listing.json       audience, targeting, status and its dated log
├── keywords.txt       the search keywords it targets, one per line
├── source/            what it changes in the default listing's source: captions, screens, shapes and colour
└── listing/<locale>/  what is uploaded: text, alt text and graphics/
```

- `status` is `planned`, `live`, `paused` or `retired`. A change is a new line in the log. A retired listing stays as a record of what was published.
- Every caption names something its screen really shows.
- The titles are the owner's. Don't change them with the rest of a listing.

| Listing                                                         | Title                       | For whom                                                                          | Look                             |
|-----------------------------------------------------------------|-----------------------------|-----------------------------------------------------------------------------------|----------------------------------|
| [decision-wheel](decision-wheel/source/README.md)               | Spin the Wheel: App Toolkit | People who want a wheel to spin or a random pick for a small decision             | Purple, with confetti            |
| [ruler-and-protractor](ruler-and-protractor/source/README.md)   | Ruler & Protractor: Toolkit | People who want to measure a small thing or set an angle on their screen          | Amber, corners and arcs          |
| [speaker-water-eject](speaker-water-eject/source/README.md)     | Water Eject: App Toolkit    | People whose phone speaker got wet                                                | Blue, drops and ripples          |
| [tip-and-bill-splitter](tip-and-bill-splitter/source/README.md) | Tip Calculator: App Toolkit | People who want to add a tip and split a bill equally                             | Coral, coins and plates          |
| [unit-converter](unit-converter/source/README.md)               | Unit Converter: App Toolkit | People who convert everyday lengths, weights, temperatures, volumes or file sizes | Green, sides to count and arrows |

All five are live on Google Play with their earlier text and pictures. The new ones here are not uploaded yet.

## Keywords

- A keyword is something people type when they look for what its listing shows, and the app has to do it.
- A keyword belongs to one listing, so two listings never compete for the same search. `topics.json` has each listing's own words, the most specific topic first: "ruler in inches" belongs to the ruler and "inches to cm" to the converter. `node scripts/validate.mjs` fails when a keyword repeats, belongs to another listing or has no topic word.
- General searches ("toolbox", "tools app", "compass", "flashlight") are in no custom listing, so they show the default one.
- Typos and translations stay out. Play Console adds them to each keyword itself, under "View variations".
- A keyword stays out when the app can't do what it asks for. Each listing's `source/README.md` names the ones for its tool.
