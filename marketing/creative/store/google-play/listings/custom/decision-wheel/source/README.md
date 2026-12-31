# decision-wheel: source

The pictures of this listing come from the [default listing's source](../../../default/source/README.md). Phones, tablets, captions and shapes stand in exactly the same places, because this folder holds only what differs:

- `strings/en-US.json`: the captions, alt texts and the feature graphic's line.
- `listing.ts`: the screens, the purple theme (`PURPLE`) and the confetti's colours.
- `metadata.json`: the metadata written into the uploaded files.

```bash
cd ../../../default/source
npm run check                                              # the layout checks of every listing
npm run render -- --listing=decision-wheel                 # add --only=phone,feature for some groups
cd ../../custom/decision-wheel/source
python3 ../../../../../../../.agents/skills/first-party/metadata/files-metadata/scripts/inject_metadata.py --manifest metadata.json \
  --readme ../../../../../../../README.md ../listing/en-US/graphics/*/*.png
cd ../../../.. && node scripts/validate.mjs
```

The icon and the TV banner are the default listing's: upload them from `default/listing/en-US/graphics/`.

## Decisions

- Only this listing has confetti, by the owner's choice. `default/source/src/paper.ts` keeps it off the devices, the titles and the shapes.
- Every wheel stands on its pick, as a spin leaves it. The names and the choices are examples.
- The copy says that the wheel is for everyday fun. It is not for prize draws or anything that needs a certified random result, so no text or keyword mentions raffles, lotteries, giveaways, gambling, roulette or "fair" picks.
- The wheel takes 2 to 12 choices, so no keyword asks for a classroom, team or large-group picker.
- "Picker Wheel" and "Wheel of Names" are other products, so those names are not used on their own.
- The texts follow the listing template of the owner's apps: an opening paragraph, groups with an emoji heading, "How it works" and "Feedback", without a "Get started" part.
