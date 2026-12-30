import { corners, decorate, deviceProblems, distance, problems, turned, type Box, type Piece, type Point } from "./decor.ts";
import { FEATURE, LARGE, PIECES, POSES, SHAPE_SET } from "./look.ts";

/** Where the phones and texts stand, and the checks that stop a render (`npm run check` runs them alone). */

/** The 1080 x 1920 phone screenshots, cut from one panorama. */
export const WIDTH = 1080;
export const HEIGHT = 1920;

/** Material Next's 3D Pixel 9 Pro XL at rest, and the 430 x 957 display inside it. */
export const FRAME = { w: 465.23, h: 988.76 };
const DISPLAY = { w: 430, h: 957 };
const CORNER = 66;
/** A phone turns around this share of its height. */
export const PIVOT = 0.4;
/** Two neighbours at the same angle stand at least this much higher or lower. */
const MIN_STEP = 120;

export type Stand = { x: number; top: number; width: number; roll: number };

/** The frame's box before its turn, and its scale. */
export const frameBox = ({ x, top, width }: Stand) => {
  const k = width / DISPLAY.w;
  const left = x - (FRAME.w * k) / 2;
  const y = top - ((FRAME.h - DISPLAY.h) / 2) * k;
  return { k, box: { left, top: y, right: left + FRAME.w * k, bottom: y + FRAME.h * k } };
};

export const phoneCorners = (stand: Stand, offset = 0): Point[] => {
  const { k, box } = frameBox(stand);
  return turned(box, stand.roll, { x: stand.x, y: box.top + (box.bottom - box.top) * PIVOT }, CORNER * k).map((p) => ({ x: p.x + offset, y: p.y }));
};

/** The caption's place above or below the phone. */
const CAPTION_TOP: Box = { left: 150, right: WIDTH - 150, top: 90, bottom: 320 };
const CAPTION_BOTTOM: Box = { left: 150, right: WIDTH - 150, top: 1604, bottom: 1834 };
export const captionBox = (i: number) => (POSES[i].captionAt === "bottom" ? CAPTION_BOTTOM : CAPTION_TOP);

const moved = (b: Box, dx: number): Box => ({ ...b, left: b.left + dx, right: b.right + dx });

/** Every phone's corners on the strip. */
export const phoneDevices = (count: number): Point[][] => POSES.slice(0, count).map((p, i) => phoneCorners(p, i * WIDTH));

export const phoneProblems = (count: number): string[] => {
  const devices = phoneDevices(count);
  const titles = devices.map((_, i) => moved(captionBox(i), i * WIDTH));
  const found = [...problems(PIECES, { width: WIDTH, height: HEIGHT, count, devices, titles }), ...deviceProblems(devices, titles, WIDTH, HEIGHT)];
  POSES.slice(1, count).forEach((p, i) => {
    const before = POSES[i];
    if (p.roll === before.roll && p.captionAt === before.captionAt && Math.abs(p.top - before.top) < MIN_STEP) found.push(`phones ${i + 1} and ${i + 2} stand alike`);
  });
  return found;
};

/** Tablet and desktop images: a caption on one side and a whole device on the other. Each image stands alone. */
export const CANVAS = { w: 1920, h: 1080 };
export type WideKind = keyof typeof LARGE;
/** The devices' own sizes: the Pixel Tablet's art and Material Next's Pixelbook Go. */
export const WIDE_DEVICE = { tablet: { w: 1294.075, h: 849.6125 }, desktop: { w: 1459.47, h: 973.2 } };
const WIDE_TEXT = { width: 540, top: 400, bottom: 680 };

export type Wide = { scale: number; device: Box; title: Box; pieces: Piece[] };

export const wideLayout = (kind: WideKind, index: number): Wide => {
  const { side, shifts, salt } = LARGE[kind];
  const scale = 1150 / WIDE_DEVICE[kind].w;
  const h = WIDE_DEVICE[kind].h * scale;
  const flip = (b: Box): Box => (side === "left" ? b : { ...b, left: CANVAS.w - b.right, right: CANVAS.w - b.left });
  const top = (CANVAS.h - h) / 2 + shifts[index % shifts.length];
  const device = flip({ left: 690, right: 1840, top, bottom: top + h });
  const title = flip({ left: 100, right: 100 + WIDE_TEXT.width, top: WIDE_TEXT.top, bottom: WIDE_TEXT.bottom });
  return { scale, device, title, pieces: decorate(SHAPE_SET, salt * 10 + index, { width: CANVAS.w, height: CANVAS.h, count: 1, devices: [corners(device)], titles: [title] }) };
};

/** Foldable images differ in shape, so each stands alone: the caption beside or above a whole device. */
export type FoldableAspect = "4:3" | "1:1" | "10:16";
export const FOLDABLE_CANVAS: Record<FoldableAspect, { w: number; h: number }> = {
  "4:3": { w: 1440, h: 1080 },
  "1:1": { w: 1080, h: 1080 },
  "10:16": { w: 1200, h: 1920 },
};
/** Material Next's open Pixel 9 Pro Fold and the closed fold's art. */
const OPEN = { w: 904.53, h: 933.27 };
const CLOSED = { w: 492.11, h: 1016.87 };
const FOLDABLE: Record<FoldableAspect, { device: { w: number; h: number }; scale: number; left: number; top: number; title: Box; font: number }> = {
  "4:3": { device: OPEN, scale: 0.88, left: 580, top: 129.4, title: { left: 72, right: 548, top: 410, bottom: 670 }, font: 66 },
  "1:1": { device: OPEN, scale: 0.8, left: 178.2, top: 282, title: { left: 100, right: 980, top: 60, bottom: 260 }, font: 74 },
  "10:16": { device: CLOSED, scale: 1.44, left: 245.7, top: 380, title: { left: 120, right: 1080, top: 100, bottom: 340 }, font: 92 },
};

export const foldableLayout = (aspect: FoldableAspect, index: number) => {
  const canvas = FOLDABLE_CANVAS[aspect];
  const { device, scale, left, top, title, font } = FOLDABLE[aspect];
  const beside = aspect === "4:3";
  const side: "left" | "right" = beside && index % 2 === 0 && index % 4 !== 0 ? "right" : "left";
  const flip = (b: Box): Box => (side === "left" ? b : { ...b, left: canvas.w - b.right, right: canvas.w - b.left });
  const box = flip({ left, top, right: left + device.w * scale, bottom: top + device.h * scale });
  const text = flip(title);
  return { canvas, device, scale, box, title: text, font, beside, side, pieces: decorate(SHAPE_SET, 20 + index, { width: canvas.w, height: canvas.h, count: 1, devices: [corners(box)], titles: [text] }) };
};

/** What is wrong with a large-screen image: a shape out of place, or a device that touches the title or an edge. */
const aloneProblems = (canvas: { w: number; h: number }, device: Box, title: Box, pieces: Piece[]): string[] => {
  const strip = { width: canvas.w, height: canvas.h, count: 1, devices: [corners(device)], titles: [title] };
  const cut = device.left < 40 || device.top < 40 || device.right > canvas.w - 40 || device.bottom > canvas.h - 40;
  return [...problems(pieces, strip), ...deviceProblems(strip.devices, strip.titles, canvas.w, canvas.h), ...(cut ? ["the device is cut by an edge"] : [])];
};

export const wideProblems = (kind: WideKind, index: number): string[] => {
  const { device, title, pieces } = wideLayout(kind, index);
  return aloneProblems(CANVAS, device, title, pieces);
};

export const foldableProblems = (aspect: FoldableAspect, index: number): string[] => {
  const { canvas, box, title, pieces } = foldableLayout(aspect, index);
  return aloneProblems(canvas, box, title, pieces);
};

/**
 * The 1024 x 500 feature graphic. Play also shows it cropped to 16:9 in search results, which takes 67.5 px off each
 * side, so both phones and the text must fit the 889 px in the middle.
 */
export const FEATURE_SIZE = { w: 1024, h: 500 };
export const CROP = { w: (FEATURE_SIZE.h * 16) / 9, h: FEATURE_SIZE.h };
export const FEATURE_PHONES: Stand[] = [
  { x: 208, top: 84, width: 192, roll: -8 },
  { x: 816, top: 62, width: 192, roll: 8 },
];
export const FEATURE_TEXT: Box = { left: 352, right: 672, top: 110, bottom: 385 };

export const featureProblems = (): string[] => {
  const edge = (FEATURE_SIZE.w - CROP.w) / 2;
  const devices = FEATURE_PHONES.map((p) => phoneCorners(p));
  const accents = FEATURE.pieces.filter((p) => p.role === "accent");
  const found = problems(accents, { width: FEATURE_SIZE.w, height: FEATURE_SIZE.h, count: 1, devices, titles: [FEATURE_TEXT] });
  devices.forEach((d, i) => {
    if (d.some((c) => c.x < edge || c.x > FEATURE_SIZE.w - edge)) found.push(`phone ${i + 1} is cut by the 16:9 crop`);
    if ([...corners(FEATURE_TEXT), { x: i ? FEATURE_TEXT.right : FEATURE_TEXT.left, y: FEATURE_SIZE.h / 2 }].some((p) => distance(p, d) === 0)) found.push(`the text reaches phone ${i + 1}`);
  });
  return found;
};
