import { svg } from "lit";

/**
 * The part of the line from `a` to `b` inside the oval around a label, as fractions of the line, or null when it misses
 * it. An oval, so the gap opens little by little as a line comes to a number.
 */
const insideLabel = ([x1, y1], [x2, y2], { x, y, text }, size) => {
  const [rx, ry] = [String(text).length * size * 0.31 + 5, size / 2 + 4];
  const [dx, dy, ox, oy] = [(x2 - x1) / rx, (y2 - y1) / ry, (x1 - x) / rx, (y1 - y) / ry];
  const [a, b, c] = [dx * dx + dy * dy, ox * dx + oy * dy, ox * ox + oy * oy - 1];
  const root = Math.sqrt(b * b - a * c);
  const [from, to] = [Math.max(0, (-b - root) / a), Math.min(1, (-b + root) / a)];
  return from < to ? [from, to] : null;
};

/** A straight line that leaves a gap around every label (`{ x, y, text }`, `size` px tall) it would run through. */
export const lineAround = (a, b, labels, { size, width, color = "var(--md-sys-color-primary)" }) => {
  const gaps = labels.map((label) => insideLabel(a, b, label, size)).filter(Boolean).sort((m, n) => m[0] - n[0]);
  const at = (t) => [a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t];
  const parts = [];
  let from = 0;
  for (const [start, end] of [...gaps, [1, 1]]) {
    if (start > from) parts.push([at(from), at(start)]);
    from = Math.max(from, end);
  }
  return parts.map(([[x1, y1], [x2, y2]]) => svg`<line x1=${x1} y1=${y1} x2=${x2} y2=${y2} stroke=${color} stroke-width=${width}/>`);
};
