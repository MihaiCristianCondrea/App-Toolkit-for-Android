# Screenshot captions

Use this reference when the listing chooses the two-line pill caption. Its renderer checks the text geometry and highlight. Store-wide constraints live in [Play Store Media](../SKILL.md#2-store-checks).

## The caption

- **Two short lines, centred** in the top band, in the ink colour of the listing's ground. The whole caption is one sentence about the benefit, in the user's words ([`writing-style`](../../../../../../../.agents/skills/first-party/writing-style/SKILL.md)): "Handy tools" over "one tap away", "Let the wheel" over "decide".
- **No punctuation and no dashes**: no commas, full stops, colons, semicolons, hyphens, en dashes or em dashes, as Google's own captions do. The line break carries the pause; reword a caption that needs one ("Split the bill" over "with the tip", not "Split the bill," over "tip included").
- **One highlight per caption**: a single word or a short phrase from the caption itself, never added text. Pick the word that names what the screen shows: the feature ("tools", "wheel"), its object ("speaker") or its action ("Split", "Measure"). It stays in its place in the sentence, so it can sit at the start, the middle or the end of either line.
- **The highlight is a pill**: fully rounded, filled with the listing's strong accent, the text in its on-colour, at the caption's own size and a little bolder, with a sliver of space on each side.
- **The highlight sits on the line's baseline**: the pill is an inline block, so its word shares the baseline of the words around it, and the padding (never a vertical offset) sizes the pill around the word. Check a render at full size: the pill's word and its neighbours must stand on one line.
- **The pill starts with an icon**: a Material Symbol, rounded and filled, about 0.7 of the text size, centred in the pill's height. Use the icon the app itself shows for that screen: its tab, tool or section icon (from the UI kit's config), never a new one. A caption whose screen has no icon of its own uses the icon of the tab it lives in.
- **Size and weight**: large and readable on a phone (82 px on a 1080 x 1920 image), semi-bold (600), slightly tight tracking; a line height of about 1.22, so the pill of one line never touches the other line.
- **Beside a device** (tablet, desktop and 4:3 foldable images) the caption is left-aligned, two or three short lines, 74 px on a 1920 x 1080 image, in the middle of its side. The same pill and checks apply.
- **Strings**: each caption is `lines` (two strings, up to three beside a device), `highlight` (the exact words on the pill) and `icon` (the Material Symbol name). A translation keeps the highlight as words of its own lines; the icon stays the same.

## Checks the renderer runs

The render fails, so a bad caption can never be uploaded, when:

1. The highlight does not appear exactly once in the caption's lines.
2. A line has a comma, a full stop, a colon, a semicolon, a hyphen or a dash.
3. The caption leaves its box: a fixed rectangle centred in the top band (on a 1080 x 1920 image: 150 px in from each side, from 90 to 320 px down, or the same at the bottom when the phone hangs from the top; `layout.ts` holds the boxes of the other sets). Shorten the caption or the highlight.
4. The caption covers more than 20% of the image, Google Play's limit.

## Shapes around captions

The caption box is reserved: no shape enters it, and accents stay 24 px away. [Shapes and poses](../SKILL.md#shapes-and-poses) has the rest of the rules.
