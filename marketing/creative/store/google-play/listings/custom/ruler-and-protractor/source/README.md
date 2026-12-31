# ruler-and-protractor: source

The pictures of this listing come from the [default listing's source](../../../default/source/README.md). Phones, tablets, captions and shapes stand in exactly the same places, because this folder holds only what differs:

- `strings/en-US.json`: the captions, alt texts and the feature graphic's line.
- `listing.ts`: the screens and the shapes (corners and arcs, like set squares and protractors). The colours are the default listing's ambers.
- `metadata.json`: the metadata written into the uploaded files.

```bash
cd ../../../default/source
npm run check                                              # the layout checks of every listing
npm run render -- --listing=ruler-and-protractor       # add --only=phone,feature for some groups
cd ../../custom/ruler-and-protractor/source
python3 ../../../../../../../.agents/skills/first-party/metadata/files-metadata/scripts/inject_metadata.py --manifest metadata.json \
  --readme ../../../../../../../README.md ../listing/en-US/graphics/*/*.png
cd ../../../.. && node scripts/validate.mjs
```

The icon and the TV banner are the default listing's: upload them from `default/listing/en-US/graphics/`.

## Decisions

- The ruler is drawn with "Sync cm and in" on, so the two readings are the same length. Apart, they look like a wrong conversion.
- The ruler is on your screen and only as long as it, and every picture shows it that way. No text calls it accurate or professional, because the scale depends on the screen until someone calibrates it.
- The protractor is set by touch. No text or keyword mentions a camera, augmented reality or a plumb line, and none asks for an angle meter or an inclinometer.
- Bubble Level is the tool for tilt. It is on one picture, so people who search for an angle tool see both.
- The texts follow the listing template of the owner's apps: an opening paragraph, groups with an emoji heading, "How it works" and "Feedback", without a "Get started" part.
