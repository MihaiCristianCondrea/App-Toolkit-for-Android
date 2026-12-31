# tip-and-bill-splitter: source

The pictures of this listing come from the [default listing's source](../../../default/source/README.md). Phones, tablets, captions and shapes stand in exactly the same places, because this folder holds only what differs:

- `strings/en-US.json`: the captions, alt texts and the feature graphic's line.
- `listing.ts`: the screens and the shapes (coins, plates and a slice, for a bill at the table), in coral (`CORAL`).
- `metadata.json`: the metadata written into the uploaded files.

```bash
cd ../../../default/source
npm run check                                              # the layout checks of every listing
npm run render -- --listing=tip-and-bill-splitter      # add --only=phone,feature for some groups
cd ../../custom/tip-and-bill-splitter/source
python3 ../../../../../../../.agents/skills/first-party/metadata/files-metadata/scripts/inject_metadata.py --manifest metadata.json \
  --readme ../../../../../../../README.md ../listing/en-US/graphics/*/*.png
cd ../../../.. && node scripts/validate.mjs
```

The icon and the TV banner are the default listing's: upload them from `default/listing/en-US/graphics/`.

## Decisions

- The tips on offer are 10%, 15% and 20%, or none. No text or keyword asks for another percentage or says how much to tip.
- The split is always equal. Receipt scanning, splitting by item, tax, shared expenses and payments stay out of the texts and the keywords.
- The currency only sets how the amounts are written. No text or keyword offers exchange rates.
- Every bill on the pictures is worked out by the app's own rules: the tip rounds to the nearest cent and each share rounds up.
- The texts follow the listing template of the owner's apps: an opening paragraph, groups with an emoji heading, "How it works" and "Feedback", without a "Get started" part.
