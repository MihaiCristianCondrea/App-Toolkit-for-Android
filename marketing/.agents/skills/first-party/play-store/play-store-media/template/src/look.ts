import type { Piece, ShapeSet } from "./decor.ts";

/**
 * Smart Cleaner's own look: soft cookies behind the phones, tidy squares, crosses and rounded triangles as accents.
 * decor.ts holds the rules these values must keep.
 */
export const SHAPE_SET: ShapeSet = {
  seed: 5,
  backdrops: ["16-sided-cookie", "4-sided-cookie", "8-sided-cookie"],
  accents: ["square", "x", "very-rounded-triangle", "circle-triangle", "4-sided-cookie"],
  backdropColors: ["#74E3A6", "#00743F", "#52D68F"],
  accentColors: ["#00743F", "#3DDC84", "#149452"],
};

/** Where a phone stands in its screenshot: `width` is the display's, `top` the display's top edge. */
export type Pose = { x: number; top: number; width: number; roll: number; captionAt: "top" | "bottom" };

/**
 * Turned and straight phones mix, two straight neighbours stand at different heights, and one hangs from the top. A
 * phone may lean into the next screenshot: it goes on there.
 */
export const POSES: Pose[] = [
  { x: 550, top: 470, width: 790, roll: 9, captionAt: "top" },
  { x: 510, top: 620, width: 750, roll: 0, captionAt: "top" },
  { x: 540, top: 440, width: 730, roll: 0, captionAt: "top" },
  { x: 560, top: 500, width: 740, roll: 4, captionAt: "top" },
  { x: 540, top: -215, width: 740, roll: 0, captionAt: "bottom" },
  { x: 530, top: 560, width: 770, roll: -7, captionAt: "top" },
  { x: 560, top: 430, width: 720, roll: 0, captionAt: "top" },
  { x: 540, top: 600, width: 790, roll: 7, captionAt: "top" },
];

/** The phone panorama's shapes, 1080 px per screenshot. */
export const PIECES: Piece[] = [
  { role: "backdrop", shape: "16-sided-cookie", cx: 500, cy: 1130, size: 1500, color: "#74E3A6", rotate: 8 },
  { role: "accent", shape: "square", cx: 986, cy: 1700, size: 120, color: "#00743F", rotate: -20 },
  { role: "accent", shape: "x", cx: 1205, cy: 480, size: 150, color: "#3DDC84", rotate: 12 },
  { role: "bridge", shape: "4-sided-cookie", cx: 2050, cy: 1290, size: 1180, color: "#00743F" },
  { role: "accent", shape: "very-rounded-triangle", cx: 3156, cy: 380, size: 100, color: "#00743F", rotate: -14 },
  { role: "accent", shape: "circle-triangle", cx: 3345, cy: 420, size: 140, color: "#149452", rotate: 20 },
  { role: "backdrop", shape: "8-sided-cookie", cx: 3765, cy: 1220, size: 1320, color: "#52D68F" },
  { role: "backdrop", shape: "16-sided-cookie-outlined", cx: 4860, cy: 700, size: 1420, color: "#24B364" },
  { role: "accent", shape: "square", cx: 5315, cy: 1548, size: 110, color: "#3DDC84", rotate: 28 },
  { role: "accent", shape: "x", cx: 5490, cy: 1750, size: 120, color: "#52D68F", rotate: -10 },
  { role: "bridge", shape: "8-sided-cookie", cx: 6440, cy: 1330, size: 1240, color: "#00743F" },
  { role: "accent", shape: "4-sided-cookie", cx: 6575, cy: 400, size: 110, color: "#3DDC84", rotate: 10 },
  { role: "accent", shape: "very-rounded-triangle", cx: 7675, cy: 470, size: 130, color: "#149452", rotate: 18 },
  { role: "backdrop", shape: "16-sided-cookie", cx: 8130, cy: 1360, size: 1480, color: "#74E3A6" },
];

/** Which side the captions of the tablet and desktop strips stand on, and how far each device sits above or below the middle. */
export const LARGE = {
  tablet: { side: "left", shifts: [40, -40], salt: 1 },
  desktop: { side: "right", shifts: [-30, 40], salt: 2 },
} as const;

/** The feature graphic's shapes and the screens on its two phones. */
export const FEATURE = {
  screens: ["dashboard", "quick-clean"],
  pieces: [
    { role: "backdrop", shape: "16-sided-cookie", cx: 110, cy: 330, size: 500, color: "#74E3A6", rotate: 8 },
    { role: "backdrop", shape: "4-sided-cookie", cx: 925, cy: 250, size: 460, color: "#00743F" },
    { role: "accent", shape: "square", cx: 384, cy: 56, size: 46, color: "#00743F", rotate: -20 },
    { role: "accent", shape: "x", cx: 392, cy: 438, size: 44, color: "#24B364", rotate: 10 },
    { role: "accent", shape: "very-rounded-triangle", cx: 642, cy: 438, size: 44, color: "#3DDC84", rotate: -14 },
  ] satisfies Piece[] as Piece[],
};

/** The Android TV banner's shapes: one plate behind the icon, one corner, one accent. */
export const BANNER: Piece[] = [
  { role: "backdrop", shape: "16-sided-cookie", cx: 80, cy: 90, size: 158, color: "#A9F0C8", rotate: 8 },
  { role: "backdrop", shape: "4-sided-cookie", cx: 318, cy: 176, size: 120, color: "#00743F" },
  { role: "accent", shape: "x", cx: 292, cy: 26, size: 24, color: "#3DDC84", rotate: 12 },
];
