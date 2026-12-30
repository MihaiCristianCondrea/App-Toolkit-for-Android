import type { Piece, ShapeSet } from "./decor.ts";
import { piecesHere, shapeHere, VARIANT } from "./listing.ts";

/**
 * App Toolkit's own look: playful suns, flowers and clovers behind the phones, hearts, squares and gems as accents.
 * decor.ts holds the rules these values must keep.
 */
export const SHAPE_SET: ShapeSet = {
  seed: 3,
  backdrops: ["sunny", "flower", "8-leaf-clover", "soft-burst"].map(shapeHere),
  accents: ["heart", "square", "very-rounded-triangle", "gem", "4-leaf-clover"].map(shapeHere),
  backdropColors: ["soft", "vivid", "bright"],
  accentColors: ["deep", "vivid"],
};

/** Where a phone stands in its screenshot: `width` is the display's, `top` the display's top edge. */
export type Pose = { x: number; top: number; width: number; roll: number; captionAt: "top" | "bottom" };

/**
 * Turned and straight phones take turns, and one hangs from the top. A phone may lean into the next screenshot: it goes
 * on there.
 */
const STANDS: Pose[] = [
  { x: 550, top: 480, width: 770, roll: 11, captionAt: "top" },
  { x: 510, top: 640, width: 750, roll: 0, captionAt: "top" },
  { x: 540, top: 450, width: 740, roll: -9, captionAt: "top" },
  { x: 545, top: 520, width: 740, roll: 4, captionAt: "top" },
  { x: 540, top: -235, width: 740, roll: 0, captionAt: "bottom" },
  { x: 530, top: 560, width: 760, roll: -10, captionAt: "top" },
  { x: 560, top: 440, width: 730, roll: 0, captionAt: "top" },
  { x: 540, top: 590, width: 780, roll: 8, captionAt: "top" },
];

/** Where the phones of this listing stand. */
export const POSES: Pose[] = STANDS.map((pose, i) => ({ ...pose, top: pose.top - (VARIANT.lifts?.[i] ?? 0) }));

/** The phone panorama's shapes, 1080 px per screenshot. */
export const PIECES: Piece[] = piecesHere([
  { role: "backdrop", shape: "sunny", cx: 480, cy: 1200, size: 1480, color: "soft" },
  { role: "accent", shape: "heart", cx: 125, cy: 440, size: 140, color: "deep", rotate: -14 },
  { role: "accent", shape: "square", cx: 1215, cy: 480, size: 140, color: "vivid", rotate: -18 },
  { role: "bridge", shape: "flower", cx: 2070, cy: 1330, size: 1120, color: "vivid" },
  { role: "accent", shape: "very-rounded-triangle", cx: 3115, cy: 440, size: 130, color: "deep", rotate: 12 },
  { role: "bridge", shape: "8-leaf-clover", cx: 3260, cy: 1280, size: 1180, color: "bright" },
  { role: "accent", shape: "gem", cx: 3344, cy: 400, size: 104, color: "deep" },
  { role: "backdrop", shape: "16-sided-cookie", cx: 4860, cy: 700, size: 1420, color: "vivid" },
  { role: "accent", shape: "pill", cx: 5310, cy: 1545, size: 110, color: "bright" },
  { role: "bridge", shape: "soft-burst", cx: 6440, cy: 1360, size: 1220, color: "vivid" },
  { role: "accent", shape: "4-leaf-clover", cx: 6380, cy: 430, size: 140, color: "deep" },
  { role: "accent", shape: "triangle", cx: 7486, cy: 370, size: 90, color: "deep" },
  { role: "backdrop", shape: "sunny", cx: 8130, cy: 1360, size: 1440, color: "bright" },
  { role: "accent", shape: "heart", cx: 7690, cy: 470, size: 130, color: "deep", rotate: 16 },
]);

/** Which side the tablet and desktop captions stand on, and how far each device sits above or below the middle. */
export const LARGE = {
  tablet: { side: "right", shifts: [-40, 40], salt: 1 },
  desktop: { side: "left", shifts: [40, -30], salt: 2 },
} as const;

/** The feature graphic's shapes and the screens on its two phones. */
export const FEATURE = {
  screens: VARIANT.feature ?? ["quick-tools", "play"],
  pieces: piecesHere([
    { role: "backdrop", shape: "sunny", cx: 120, cy: 330, size: 500, color: "soft" },
    { role: "backdrop", shape: "flower", cx: 925, cy: 250, size: 470, color: "vivid" },
    { role: "accent", shape: "square", cx: 384, cy: 56, size: 46, color: "deep", rotate: -14 },
    { role: "accent", shape: "heart", cx: 645, cy: 58, size: 42, color: "vivid", rotate: 14 },
    { role: "accent", shape: "very-rounded-triangle", cx: 392, cy: 438, size: 42, color: "vivid", rotate: -12 },
    { role: "accent", shape: "gem", cx: 640, cy: 438, size: 40, color: "deep" },
  ]),
};

/** The Android TV banner's shapes: one plate behind the icon, one corner, one accent. */
export const BANNER: Piece[] = [
  { role: "backdrop", shape: "sunny", cx: 80, cy: 90, size: 158, color: "#FFD03B" },
  { role: "backdrop", shape: "flower", cx: 318, cy: 176, size: 120, color: "#F6A800" },
  { role: "accent", shape: "square", cx: 292, cy: 26, size: 24, color: "#8F5700", rotate: -14 },
];
