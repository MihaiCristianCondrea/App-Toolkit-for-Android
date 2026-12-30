import * as decisionWheel from "../../../custom/decision-wheel/source/listing.ts";
import * as rulerAndProtractor from "../../../custom/ruler-and-protractor/source/listing.ts";
import * as speakerWaterEject from "../../../custom/speaker-water-eject/source/listing.ts";
import * as tipAndBillSplitter from "../../../custom/tip-and-bill-splitter/source/listing.ts";
import * as unitConverter from "../../../custom/unit-converter/source/listing.ts";
import type { Piece } from "./decor.ts";
import { THEME, type Theme, type Tone } from "./theme.ts";

/**
 * What a custom listing changes: the screens it mounts, the shape drawn where the default has another and how that shape
 * turns. `lifts` raises a phone by some pixels, by its place in the row, so a result low on its screen stays in the
 * picture. `theme` colours the whole listing and `themes` a picture by its screen's id. `feature` names the screens on the
 * feature graphic's phones. `confetti` scatters paper in these colours over the free ground of every picture.
 */
type Variant = {
  screens: Record<string, [string, Record<string, unknown>]>;
  shapes: Record<string, string>;
  turns: Record<string, (degrees: number) => number>;
  lifts?: Record<number, number>;
  theme?: Theme;
  themes?: Record<string, Theme>;
  feature?: [string, string];
  confetti?: string[];
};

const VARIANTS: Record<string, Variant> = {
  default: { screens: {}, shapes: {}, turns: {} },
  "decision-wheel": decisionWheel,
  "ruler-and-protractor": rulerAndProtractor,
  "speaker-water-eject": speakerWaterEject,
  "tip-and-bill-splitter": tipAndBillSplitter,
  "unit-converter": unitConverter,
};

/** The listing being drawn. `--listing=<id>` sets it for a render or a check; the default listing otherwise. */
export const LISTING = process.env.REMOTION_LISTING || "default";
if (!VARIANTS[LISTING]) throw new Error(`Unknown listing "${LISTING}"; add it to src/listing.ts`);
export const VARIANT = VARIANTS[LISTING];

/** The shape this listing draws in place of the default's. */
export const shapeHere = (shape: string): string => VARIANT.shapes[shape] ?? shape;

/** The default's pieces in this listing's shapes, each in the same place, size and colour. */
export const piecesHere = (pieces: Piece[]): Piece[] =>
  pieces.map((p) => {
    const shape = shapeHere(p.shape);
    const turn = VARIANT.turns[shape];
    return turn ? { ...p, shape, rotate: turn(p.rotate ?? 0) } : { ...p, shape };
  });

/** The theme of the picture that shows `screen`: App Toolkit's amber, unless the listing gives that screen its own. */
export const themeOf = (screen: string): Theme => VARIANT.themes?.[screen] ?? VARIANT.theme ?? THEME;

/** A colour in the middle of a picture, or where two pictures meet. `at` counts pictures from the start of the row. */
type Key = { at: number; color: string };

/** Mixes along the colour wheel, so blue turns into green through turquoise instead of grey. */
const mix = (a: string, b: string, share: number): string =>
  a === b || share <= 0 ? a : share >= 1 ? b : `color-mix(in oklch, ${a}, ${b} ${Math.round(share * 1000) / 10}%)`;

/** The grounds of a row. Between a light and a dark picture the cut is at dusk, with some of the light one's bright tone. */
const grounds = (screens: string[]): Key[] =>
  screens.flatMap((screen, i) => {
    const [here, next] = [themeOf(screen), screens[i + 1] ? themeOf(screens[i + 1]) : undefined];
    const middle = { at: i + 0.5, color: here.ground };
    if (!next || Boolean(here.dark) === Boolean(next.dark)) return [middle];
    const [light, dark] = here.dark ? [next, here] : [here, next];
    return [middle, { at: i + 1, color: mix(mix(light.ground, dark.ground, 0.6), light.tones.bright, 0.3) }];
  });

/** The colour at a place in the row. It changes all the way from one key to the next, a little slower around the keys. */
const colorAt = (keys: Key[], at: number): string => {
  const next = keys.findIndex((k) => k.at > at);
  if (next === 0) return keys[0].color;
  if (next < 0) return keys[keys.length - 1].color;
  const [from, to] = [keys[next - 1], keys[next]];
  const share = (at - from.at) / (to.at - from.at);
  return mix(from.color, to.color, (share + share * share * (3 - 2 * share)) / 2);
};

/** Evenly spaced places from `from` to `to`, close enough together that a gradient through their colours has no steps. */
const places = (from: number, to: number): number[] => Array.from({ length: 13 }, (_, i) => from + ((to - from) * i) / 12);

/** The ground of picture `index` in a row of `screens`: one gradient runs through the whole row, and each picture shows its part. */
export const groundOf = (screens: string[], index: number): string => {
  const keys = grounds(screens);
  const colors = places(index, index + 1).map((at) => colorAt(keys, at));
  return colors.every((color) => color === colors[0]) ? colors[0] : `linear-gradient(90deg in oklab, ${colors.join(", ")})`;
};

/** The pieces of one picture with their tones turned into that picture's colours. */
export const painted = (pieces: Piece[], screenAt: (piece: Piece) => string): Piece[] =>
  pieces.map((p) => ({ ...p, color: themeOf(screenAt(p)).tones[p.color as Tone] }));

/** The pieces of a row of `width`-wide pictures. A piece changes colour with the ground it lies on. */
export const paintedAcross = (pieces: Piece[], screens: string[], width: number): Piece[] =>
  pieces.map((p) => {
    const keys = screens.map((s, i) => ({ at: i + 0.5, color: themeOf(s).tones[p.color as Tone] }));
    const stops = places(p.cx - p.size / 2, p.cx + p.size / 2).map((at) => ({ at, color: colorAt(keys, at / width) }));
    return stops.every((s) => s.color === stops[0].color) ? { ...p, color: stops[0].color } : { ...p, color: stops[6].color, stops };
  });
