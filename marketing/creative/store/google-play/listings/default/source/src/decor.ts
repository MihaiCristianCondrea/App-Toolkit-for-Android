/**
 * The decoration rules every listing shares: what each shape is for, where it may go and what stops a render.
 * Colours, shapes and phone poses are the app's own (theme.ts, look.ts), so two apps never look alike.
 *
 * - backdrop: large, behind one device. It frames the device and may cross into the next screenshot.
 * - bridge: large, across the cut between two screenshots, and clearly visible on both sides.
 * - accent: small, whole and clear of the device, the title and the cut.
 *
 * No two shapes touch.
 */
export type Role = "backdrop" | "bridge" | "accent";
export type Piece = { role: Role; shape: string; cx: number; cy: number; size: number; color: string; rotate?: number; stops?: { at: number; color: string }[] };
export type Point = { x: number; y: number };
export type Box = { left: number; top: number; right: number; bottom: number };

/** An app's own shapes and colours: large ones behind devices, small ones as accents. */
export type ShapeSet = { seed: number; backdrops: string[]; accents: string[]; backdropColors: string[]; accentColors: string[] };

const ACCENT_MAX = 200;
const CLEAR_OF_DEVICE = 12;
const CLEAR_OF_TITLE = 24;
const CLEAR_OF_EDGE = 20;
const CLEAR_OF_ACCENT = 40;
const CLEAR_OF_LARGE = 10;
const LARGE_APART = 40;
const MIN_BRIDGE_SHOW = 90;
const MIN_DEVICE_SHOW = 70;
const MIN_BACKDROP_SHOW = 0.22;
/** Rounded shapes reach a little past half their box when they are turned. */
const reach = (p: Piece) => p.size * (p.role === "accent" ? 0.54 : 0.5);

/** The outline of `box`, its corners rounded by `radius`, turned by `degrees` around `origin`. */
export const turned = (box: Box, degrees: number, origin: Point, radius = 0): Point[] => {
  const a = (degrees * Math.PI) / 180;
  const [l, t, r, b] = [box.left + radius, box.top + radius, box.right - radius, box.bottom - radius];
  const steps = radius ? [0, 1, 2, 3, 4] : [0];
  return [[l, t, 180], [r, t, 270], [r, b, 0], [l, b, 90]].flatMap(([x, y, from]) => steps.map((k) => {
    const c = ((from + k * 22.5) * Math.PI) / 180;
    return [x + radius * Math.cos(c), y + radius * Math.sin(c)];
  })).map(([x, y]) => ({
    x: origin.x + (x - origin.x) * Math.cos(a) - (y - origin.y) * Math.sin(a),
    y: origin.y + (x - origin.x) * Math.sin(a) + (y - origin.y) * Math.cos(a),
  }));
};

export const corners = (b: Box): Point[] => turned(b, 0, { x: 0, y: 0 });

/** How far `p` is outside a convex polygon; 0 when it is inside. */
export const distance = (p: Point, polygon: Point[]): number => {
  let inside = true;
  let best = Infinity;
  polygon.forEach((a, i) => {
    const b = polygon[(i + 1) % polygon.length];
    const [dx, dy] = [b.x - a.x, b.y - a.y];
    if (dx * (p.y - a.y) - dy * (p.x - a.x) < 0) inside = false;
    const t = Math.max(0, Math.min(1, ((p.x - a.x) * dx + (p.y - a.y) * dy) / (dx * dx + dy * dy)));
    best = Math.min(best, Math.hypot(p.x - a.x - t * dx, p.y - a.y - t * dy));
  });
  return inside ? 0 : best;
};

const between = (a: Piece, b: Piece) => Math.hypot(a.cx - b.cx, a.cy - b.cy);

/** Everything wrong with a strip of `width`-wide screenshots; an empty list means it can be rendered. */
export const problems = (
  pieces: Piece[],
  { width, height, count, devices, titles = [] }: { width: number; height: number; count: number; devices: Point[][]; titles?: Box[] },
): string[] => {
  const found: string[] = [];
  pieces.forEach((p, i) => {
    const at = { x: p.cx, y: p.cy };
    const r = reach(p);
    const shot = Math.floor(p.cx / width);
    const name = `${p.role} ${p.shape} in screenshot ${shot + 1}`;
    if (titles.some((t) => distance(at, corners(t)) < r + (p.role === "accent" ? CLEAR_OF_TITLE : 0))) found.push(`${name} touches a title`);
    if (p.role === "accent") {
      if (p.size > ACCENT_MAX) found.push(`${name} is ${p.size} px; accents stay under ${ACCENT_MAX}`);
      const left = p.cx - shot * width;
      if (left < r + CLEAR_OF_EDGE || left > width - r - CLEAR_OF_EDGE || p.cy < r + CLEAR_OF_EDGE || p.cy > height - r - CLEAR_OF_EDGE) found.push(`${name} is cut by an edge`);
      if (devices.some((d) => distance(at, d) < r + CLEAR_OF_DEVICE)) found.push(`${name} touches a device`);
      pieces.forEach((o, k) => {
        if (k === i) return;
        if (o.role === "accent" && k > i && between(p, o) < r + reach(o) + CLEAR_OF_ACCENT) found.push(`${name} is too close to ${o.shape}`);
        if (o.role !== "accent" && between(p, o) < r + reach(o) + CLEAR_OF_LARGE) found.push(`${name} touches ${o.shape}`);
      });
      return;
    }
    pieces.forEach((o, k) => {
      if (k > i && o.role !== "accent" && between(p, o) < r + reach(o) + LARGE_APART) found.push(`${name} touches ${o.shape}`);
    });
    if (p.role === "backdrop" && !devices.some((d) => distance(at, d) < r / 2)) found.push(`${name} is not behind a device`);
    for (let cut = 1; cut < count; cut++) {
      const shown = Math.min(p.cx + r - cut * width, cut * width - (p.cx - r));
      if (shown > 0 && shown < MIN_BRIDGE_SHOW) found.push(`${name} leaves a sliver at cut ${cut}`);
      if (p.role === "bridge" && shown > 0) return;
    }
    if (p.role === "bridge") found.push(`${name} crosses no cut`);
  });
  return found;
};

/** Stops the render with every problem at once. */
export const assertClear = (what: string, found: string[]) => {
  if (found.length) throw new Error(`${what}:\n- ${found.join("\n- ")}`);
};

/** A seeded generator, so every render places the same shapes. */
export const seeded = (seed: number) => () => (seed = (seed * 16807) % 2147483647) / 2147483647;

/** The part of a convex polygon between two lines on one axis. */
const clip = (polygon: Point[], axis: "x" | "y", from: number, to: number): Point[] =>
  [[from, 1], [to, -1]].reduce<Point[]>((points, [at, sign]) => points.flatMap((a, i) => {
    const b = points[(i + 1) % points.length];
    const [da, db] = [(a[axis] - at) * sign, (b[axis] - at) * sign];
    const t = da / (da - db);
    const cut = da * db < 0 ? [{ x: a.x + (b.x - a.x) * t, y: a.y + (b.y - a.y) * t }] : [];
    return da >= 0 ? [a, ...cut] : cut;
  }), polygon);

/** How many pixels of a device's width show in screenshot `index` of a strip. */
export const shownIn = (device: Point[], index: number, width: number, height: number): number => {
  const xs = clip(clip(device, "y", 0, height), "x", index * width, (index + 1) * width).map((p) => p.x);
  return xs.length ? Math.max(...xs) - Math.min(...xs) : 0;
};

/** The devices to draw in screenshot `index`: its own and every neighbour that leans in, with room for their shadows. */
export const devicesIn = (devices: Point[][], index: number, width: number, height: number, shadow = 120): number[] =>
  devices.flatMap((d, i) => {
    const xs = clip(d, "y", -shadow, height + shadow).map((p) => p.x);
    return i === index || (Math.max(...xs) + shadow > index * width && Math.min(...xs) - shadow < (index + 1) * width) ? [i] : [];
  });

/**
 * What is wrong with the devices of a strip. A device may cross into the next screenshot, where it goes on, but it
 * must show enough there to look intended, and it never covers a title or another device.
 */
export const deviceProblems = (devices: Point[][], titles: Box[], width: number, height: number): string[] => {
  const found: string[] = [];
  const meet = (a: Point[], b: Point[]) => a.some((p) => distance(p, b) === 0) || b.some((p) => distance(p, a) === 0);
  devices.forEach((d, i) => {
    titles.forEach((t, k) => { if (meet(d, corners(t))) found.push(`device ${i + 1} covers title ${k + 1}`); });
    if (i && meet(d, devices[i - 1])) found.push(`devices ${i} and ${i + 1} overlap`);
    [i - 1, i + 1].filter((k) => devices[k]).forEach((k) => {
      const shown = shownIn(d, k, width, height);
      if (shown > 0 && shown < MIN_DEVICE_SHOW) found.push(`device ${i + 1} leaves a sliver of ${Math.round(shown)} px in screenshot ${k + 1}`);
    });
  });
  return found;
};

/** The share of a round shape that shows on the strip and beside every device. */
const showing = (p: Piece, strip: { width: number; height: number; count: number; devices: Point[][] }): number => {
  let [all, seen] = [0, 0];
  for (let i = -5; i <= 5; i++) {
    for (let k = -5; k <= 5; k++) {
      if (Math.hypot(i, k) > 5) continue;
      const at = { x: p.cx + (i / 5) * reach(p), y: p.cy + (k / 5) * reach(p) };
      all++;
      if (at.x > 0 && at.x < strip.width * strip.count && at.y > 0 && at.y < strip.height && strip.devices.every((d) => distance(at, d) > 0)) seen++;
    }
  }
  return seen / all;
};

/**
 * Decoration for a strip of large-screen images: one backdrop behind each device and whole accents on the free
 * ground. Shapes and places follow the app's set and seed, so they vary but never change between renders.
 */
export const decorate = (
  set: ShapeSet,
  salt: number,
  strip: { width: number; height: number; count: number; devices: Point[][]; titles: Box[] },
  accents = 2,
): Piece[] => {
  const rand = seeded(set.seed * 101 + salt * 37 + 1);
  for (let k = 0; k < 8; k++) rand();
  const pick = (list: string[], k: number) => list[(k + salt + set.seed) % list.length];
  const short = Math.min(strip.width, strip.height);
  const pieces: Piece[] = [];
  const place = (make: () => Piece, fits: (p: Piece) => boolean = () => true) => {
    for (let tries = 0; tries < 6000; tries++) {
      const piece = make();
      if (fits(piece) && !problems([...pieces, piece], strip).length) return pieces.push(piece);
    }
  };
  strip.devices.forEach((device, i) => {
    const xs = device.map((p) => p.x);
    const ys = device.map((p) => p.y);
    const [left, right, top, bottom] = [Math.min(...xs), Math.max(...xs), Math.min(...ys), Math.max(...ys)];
    place(
      () => {
        const low = (i + salt) % 2 === 0;
        return {
          role: "backdrop",
          shape: pick(set.backdrops, i),
          cx: left + (right - left) * rand(),
          cy: low ? Math.min(bottom, strip.height) - (bottom - top) * rand() * 0.25 : top + (bottom - top) * rand() * 0.25,
          size: short * (0.5 + rand() * 0.42),
          color: pick(set.backdropColors, i),
          rotate: rand() * 30,
        };
      },
      (p) => showing(p, strip) > MIN_BACKDROP_SHOW,
    );
  });
  for (let k = 0; k < strip.count * accents; k++) {
    place(
      () => ({
        role: "accent",
        shape: pick(set.accents, k),
        cx: (Math.floor(k / accents) + rand()) * strip.width,
        cy: rand() * strip.height,
        size: short * (0.075 + rand() * 0.045),
        color: pick(set.accentColors, k),
        rotate: rand() * 40 - 20,
      }),
    );
  }
  return pieces;
};
