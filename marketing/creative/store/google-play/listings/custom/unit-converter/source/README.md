# unit-converter: source

The pictures of this listing come from the [default listing's source](../../../default/source/README.md). Phones, tablets, captions and shapes stand in the same places, apart from the lifts below, because this folder holds only what differs:

- `strings/en-US.json`: the captions, alt texts and the feature graphic's line.
- `listing.ts`: the screens and the shapes (sides to count, and arrows that go both ways), in green (`GREEN`).
- `metadata.json`: the metadata written into the uploaded files.

```bash
cd ../../../default/source
npm run check                                              # the layout checks of every listing
npm run render -- --listing=unit-converter             # add --only=phone,feature for some groups
cd ../../custom/unit-converter/source
python3 ../../../../../../../.agents/skills/first-party/metadata/files-metadata/scripts/inject_metadata.py --manifest metadata.json \
  --readme ../../../../../../../README.md ../listing/en-US/graphics/*/*.png
cd ../../../.. && node scripts/validate.mjs
```

The icon and the TV banner are the default listing's: upload them from `default/listing/en-US/graphics/`.

## Decisions

- Every value on the pictures is what the app answers, with all the digits it shows.
- The converter's answer stands low on its screen, so the converter is on the phones that show it whole. The first and the third phone stand 45 px higher than in the default listing for the same reason (`lifts`).
- Volume knows the US gallon only, and data counts in steps of 1000. Imperial gallons, MiB and GiB stay out of the texts and the keywords.
- Area, speed, time, energy, pressure, cooking measures and currencies aren't in the converter, so nothing here asks for them.
- The texts follow the listing template of the owner's apps: an opening paragraph, groups with an emoji heading, "How it works" and "Feedback", without a "Get started" part.
