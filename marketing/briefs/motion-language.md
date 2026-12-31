# Motion language: App Toolkit

Direction for promos, trailers and social clips. Timing, easing and choreography come from the [`motion-design`](../.agents/skills/official/lottiefiles/motion-design/SKILL.md) and [`motion-video`](../.agents/skills/first-party/motion-video/SKILL.md) skills; this file holds what is App Toolkit's own.

## The idea

**"The right tool is already in your hand."** A piece starts with a small everyday question, and the tool that answers it takes over the frame: a shelf that may be crooked, a bill for four, nobody who can choose where to eat.

## Principles

1. **Show the tool working before you name it.** The wheel spins, the bubble settles, the ruler's line moves.
2. **Let the tool make the cut.** The ruler's edge wipes the frame, the wheel's slice opens into the next scene, the coin lands as the next shape. Don't crossfade.
3. **One tool at a time.** The rest of the toolbox stays out of the frame until the end.
4. **The screens stay true.** Parts of the UI may leave the device and grow, but what they do and say is what the app does and says.
5. **Things settle.** A hold is still. Nothing floats or wobbles without a reason.
6. **Type follows meaning.** Google Sans Flex can widen, narrow and gain weight. Change an axis only when the meaning changes.

## Look

- The grounds and shapes are the toolbox's ambers, from [brand.md](brand.md). A clip about one tool may take the colour of that tool's store listing.
- Shapes come from `marketing/assets/shapes`. One large shape and a few small ones are enough.
- Rows, cards and sheets move with springs, as in the app.

## Rhythm

- New films run at 90 fps. Write timing in seconds and take the frames from `useVideoConfig()`.
- Cut on the beat. Measure the track first and put the cues on its grid.
- 15 seconds for a short, 30 for a standard piece, up to 60 for a walkthrough.

## Formats

Lay a piece out at its design size and render it at the 2K size.

| Format                   | Design size | Render      | Aspect | Length     |
|--------------------------|-------------|-------------|--------|------------|
| Play Store promo         | 1920 x 1080 | 2560 x 1440 | 16:9   | 15 to 30 s |
| YouTube trailer          | 1920 x 1080 | 2560 x 1440 | 16:9   | 30 to 60 s |
| TikTok, Reels, Shorts    | 1080 x 1920 | 1440 x 2560 | 9:16   | 15 to 30 s |
| Square feature clip      | 1080 x 1080 | 1440 x 1440 | 1:1    | 10 to 15 s |
| Instagram carousel slide | 1080 x 1440 | 1440 x 1920 | 3:4    | Still      |
