# speaker-water-eject: source

The pictures of this listing come from the [default listing's source](../../../default/source/README.md). Phones, tablets, captions and shapes stand in the same places, apart from the lifts below, because this folder holds only what differs:

- `strings/en-US.json`: the captions, alt texts and the feature graphic's line.
- `listing.ts`: the screens and the shapes (round, like drops and ripples), in blue (`BLUE`).
- `metadata.json`: the metadata written into the uploaded files.

```bash
cd ../../../default/source
npm run check                                              # the layout checks of every listing
npm run render -- --listing=speaker-water-eject        # add --only=phone,feature for some groups
cd ../../custom/speaker-water-eject/source
python3 ../../../../../../../.agents/skills/first-party/metadata/files-metadata/scripts/inject_metadata.py --manifest metadata.json \
  --readme ../../../../../../../README.md ../listing/en-US/graphics/*/*.png
cd ../../../.. && node scripts/validate.mjs
```

The icon and the TV banner are the default listing's: upload them from `default/listing/en-US/graphics/`.

## Decisions

- The tone may help move water out. No text or picture promises that it does, or that it repairs damage, dries the phone, cleans out dust or makes it waterproof.
- No picture shows water leaving a phone, because the app can't show that it did.
- The second phone stands 45 px higher than in the default listing, so its countdown is whole (`lifts`).
- "Speaker cleaner" stays in the keywords: it is what people call this kind of app. Keywords about dust, repairs, microphones, speaker tests, other frequencies or iPhones stay out.
- Google Play's reports up to November 2026 name no single search term, so no keyword here has a known volume.
- The texts follow the listing template of the owner's apps: an opening paragraph, groups with an emoji heading, "How it works" and "Feedback", without a "Get started" part.
