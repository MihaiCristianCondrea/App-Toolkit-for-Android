import { corners, distance, seeded, type Box, type Piece, type Point } from "./decor.ts";
import { captionBox, CROP, FEATURE_PHONES, FEATURE_SIZE, FEATURE_TEXT, HEIGHT, phoneCorners, phoneDevices, WIDTH } from "./layout.ts";
import { VARIANT } from "./listing.ts";
import { FEATURE, PIECES } from "./look.ts";

/** One piece of paper: a strip, a square or, with `round`, a dot. */
export type Confetto = { x: number; y: number; w: number; h: number; rotate: number; color: string; round: boolean };

type Ground = { width: number; height: number; devices: Point[][]; titles: Box[]; pieces: Piece[]; scale?: number; seed: number };

/** Free ground around each piece of paper, and the space between two of them. */
const CLEAR = 14;
const APART = 66;

/**
 * Paper over the free ground of a picture, or none when the listing has no confetti. It never lies on a device, a title or
 * a shape. Each piece takes the freest of a few random places, so the paper spreads without rows or clumps. The seed keeps
 * every render the same.
 */
export const confettiOn = ({ width, height, devices, titles, pieces, scale = 1, seed }: Ground): Confetto[] => {
  const colors = VARIANT.confetti;
  if (!colors) return [];
  const rand = seeded(seed * 7919 + 17);
  const out: Confetto[] = [];
  const free = (at: Point, r: number) =>
    devices.every((d) => distance(at, d) > r + CLEAR * scale) &&
    titles.every((t) => distance(at, corners(t)) > r + CLEAR * scale) &&
    pieces.every((p) => Math.hypot(p.cx - at.x, p.cy - at.y) > p.size / 2 + r + CLEAR * scale);
  const wanted = Math.round((width * height) / (44000 * scale * scale));
  for (let tries = 0; out.length < wanted && tries < wanted * 6; tries++) {
    const kind = Math.floor(rand() * 5);
    const size = (0.85 + rand() * 0.5) * scale;
    const [w, h] = kind < 3 ? [13 * size, 34 * size] : kind === 3 ? [19 * size, 19 * size] : [16 * size, 16 * size];
    const r = Math.hypot(w, h) / 2;
    let best: { at: Point; room: number } | undefined;
    for (let k = 0; k < 12; k++) {
      const at = { x: r + CLEAR * scale + rand() * (width - 2 * (r + CLEAR * scale)), y: r + CLEAR * scale + rand() * (height - 2 * (r + CLEAR * scale)) };
      if (!free(at, r)) continue;
      const room = Math.min(Infinity, ...out.map((o) => Math.hypot(o.x - at.x, o.y - at.y)));
      if (!best || room > best.room) best = { at, room };
    }
    if (!best || best.room < APART * scale) continue;
    out.push({ ...best.at, w, h, rotate: rand() * 180, color: colors[Math.floor(rand() * colors.length)], round: kind === 4 });
  }
  return out;
};

/** The paper of phone screenshot `index`, clear of the neighbours' phones and shapes that reach into it. */
export const phoneConfetti = (count: number, index: number): Confetto[] => {
  const left = index * WIDTH;
  return confettiOn({
    width: WIDTH,
    height: HEIGHT,
    devices: phoneDevices(count).map((device) => device.map((p) => ({ x: p.x - left, y: p.y }))),
    titles: [captionBox(index)],
    pieces: PIECES.map((p) => ({ ...p, cx: p.cx - left })),
    seed: index + 1,
  });
};

/** The feature graphic's paper, clear of the cuts that Play's 16:9 crop makes. */
export const featureConfetti = (): Confetto[] => {
  const cut = (FEATURE_SIZE.w - CROP.w) / 2;
  return confettiOn({ width: FEATURE_SIZE.w, height: FEATURE_SIZE.h, devices: FEATURE_PHONES.map((p) => phoneCorners(p)), titles: [FEATURE_TEXT], pieces: FEATURE.pieces, scale: 0.5, seed: 91 })
    .filter((c) => [cut, FEATURE_SIZE.w - cut].every((x) => Math.abs(c.x - x) > Math.hypot(c.w, c.h) / 2 + 2));
};
