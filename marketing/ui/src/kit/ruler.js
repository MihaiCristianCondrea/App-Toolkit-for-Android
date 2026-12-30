import { html, nothing, svg } from "lit";
import { ref } from "lit/directives/ref.js";
import { windowOf } from "./layout.js";
import { lineAround } from "./lines.js";
import { glide, sprung } from "./motion.js";
import { rangeSlider, slider } from "./slider.js";

/** How far the ruler reaches into the screen, and where its numbers stand on it. */
const STRIP = 88;
const NUMBERS = 60;

const PIXELS_PER_MM = 160 / 25.4;

/** The simple ruler: centimetres and inches at the screen's real size, whatever Advanced is set to. */
const SIMPLE = { units: "both", edge: "start", fromEnd: false, steps: 16, scale: 1 };

const UNITS = {
  metric: { name: "cm", color: "var(--md-sys-color-primary)", mm: 10 },
  imperial: { name: "in", color: "var(--md-sys-color-tertiary)", mm: 25.4 },
};

/** Where each scale keeps its line and its range. Synced scales both use the first. */
const POSITIONS = {
  metric: { marker: "rulerMarker", start: "rulerStart", end: "rulerEnd" },
  imperial: { marker: "rulerInchMarker", start: "rulerInchStart", end: "rulerInchEnd" },
};
const POSITION_DEFAULTS = { rulerMarker: 0.52, rulerStart: 0, rulerEnd: 0.5, rulerInchMarker: 0.68, rulerInchStart: 0, rulerInchEnd: 0.35 };

const SIDES = ["start", "end"];

const advancedOf = (s) => ({
  units: s.rulerUnits ?? SIMPLE.units,
  edge: s.rulerEdge ?? SIMPLE.edge,
  fromEnd: Boolean(s.rulerFromEnd),
  steps: Number(s.rulerInchSteps ?? SIMPLE.steps),
  scale: Number(s.rulerScale ?? SIMPLE.scale),
});

/** The unit of the scale on a side, or null when there is none. Centimetres take the chosen edge, inches the other. */
const unitOn = (side, { units, edge }) => {
  if (units !== "both") return side === edge ? units : null;
  return side === edge ? "metric" : "imperial";
};

const clamp = (value) => Math.max(0, Math.min(1, value));
const between = (a, b, t) => a + (b - a) * t;

/**
 * The marks after a number, as `[place, length]`. `inches` is how far the scale is from centimetres to inches: the
 * tenths go back into the edge before the inch steps come out of it. The finest steps come and go with their setting.
 */
const marksOf = (inches, { sixteenths, thirtySeconds }) => {
  const [tenth, step] = [clamp(1 - inches / 0.6), clamp((inches - 0.4) / 0.6)];
  return [
    [0.5, between(28, 31, inches)],
    ...[1, 2, 3, 4, 6, 7, 8, 9].map((i) => [i / 10, 17 * tenth]),
    ...Array.from({ length: 31 }, (_, i) => i + 1).filter((i) => i !== 16)
      .map((i) => [i / 32, step * (i % 8 === 0 ? 24 : i % 4 === 0 ? 18 : 13 * (i % 2 === 0 ? sixteenths : thirtySeconds))]),
  ].filter(([, long]) => long > 0.5);
};

/** A connected button group: `[value, label]` options side by side, the chosen one fully round. */
const options = (label, values, selected, onSelect) => html`<form class="measure-ruler__options" aria-label=${label}>
  ${values.map(([value, text]) => html`<label class="t-label-large">
    <input type="radio" name="option" .checked=${value === selected} @change=${() => onSelect(value)}>${text}
  </label>`)}
</form>`;

/** A part that unfolds to its height, and folds away. */
const reveal = (open, content, className = "") =>
  html`<div class="measure-ruler__reveal ${className}" ?data-open=${open} ?inert=${!open}>${content}</div>`;

const setting = (title, control, { open = true, action = nothing } = {}) => reveal(open, html`<section>
  <header><h4 class="t-title-small">${title}</h4>${action}</header>${control}
</section>`);

/**
 * The Surface Ruler: scales flush with the screen's edges, down the long side, at 160 px to the inch.
 *
 * Simple always shows the real centimetres and inches. Advanced adds a measurement range and the settings that change
 * the scales, and only it follows them, the calibration included. Each scale has a line of its own, or both move
 * together (`rulerSynced`): the one moved last stays, and the other comes to it. A scale on its own keeps its lines in
 * place when its unit changes. A line ends with its scale and leaves a gap around a number, so it never crosses anything.
 *
 * A scale folds into its edge only when its side is left empty, and unfolds from it when it comes back. A change on its
 * own side leaves it open: it stretches from centimetres to inches, and it slides along when its zero goes to the other
 * end. What lies between the scales makes room, the lines glide to where they belong, and the readings count with them.
 */
export function rulerDialog(s, set, header) {
  const win = windowOf(s.window);
  const width = s.rulerWidth ?? win.width;
  const height = s.rulerHeight ?? win.height;
  const landscape = width > height;
  const length = landscape ? width : height;
  const cross = landscape ? height : width;
  const advanced = Boolean(s.rulerAdvanced);
  const synced = Boolean(s.rulerSynced);
  const own = advancedOf(s);
  const shown = advanced ? own : SIMPLE;
  const both = shown.units === "both";

  const keysOf = (unit) => POSITIONS[synced ? "metric" : unit];
  const valueOf = (key) => Number(s[key] ?? POSITION_DEFAULTS[key]);
  const linesOf = (unit) => {
    const keys = keysOf(unit);
    return advanced ? [valueOf(keys.start), valueOf(keys.end)] : [0, valueOf(keys.marker)];
  };
  const colorOf = (unit) => UNITS[synced ? "metric" : unit].color;
  const point = (position, inward, side) => {
    const across = side === "start" ? inward : cross - inward;
    return landscape ? [position, across] : [across, position];
  };

  /** Only the scales can be dragged. A press takes the scale under it and the nearer line, and keeps both until it is let go. */
  const drag = (e) => {
    if (e.type === "pointermove" && !e.currentTarget.hasPointerCapture(e.pointerId)) return;
    const box = e.currentTarget.getBoundingClientRect();
    const [x, y] = [(e.clientX - box.left) / box.width, (e.clientY - box.top) / box.height].map((v) => Math.max(0, Math.min(1, v)));
    const raw = landscape ? x : y;
    const fraction = shown.fromEnd ? 1 - raw : raw;
    if (e.type === "pointerdown") {
      const side = (landscape ? y : x) > 0.5 ? "end" : "start";
      const held = unitOn(side, shown);
      if (!held) return;
      const [from, to] = linesOf(held);
      e.currentTarget.dataset.unit = held;
      const holdsStart = from === to ? fraction < from : Math.abs(fraction - from) < Math.abs(fraction - to);
      e.currentTarget.dataset.line = holdsStart ? "start" : "end";
      e.currentTarget.setPointerCapture(e.pointerId);
    }
    const { unit, line } = e.currentTarget.dataset;
    const keys = keysOf(unit);
    if (!advanced) set?.({ [keys.marker]: fraction, rulerMovedMarker: unit });
    else if (line === "start") set?.({ [keys.start]: Math.min(fraction, valueOf(keys.end)), rulerMovedRange: unit });
    else set?.({ [keys.end]: Math.max(fraction, valueOf(keys.start)), rulerMovedRange: unit });
  };

  const targets = {
    ...Object.fromEntries(SIDES.flatMap((side) => {
      const unit = unitOn(side, shown);
      return [
        [side, unit ? { to: 1, from: 0, spring: "defaultSpatial" } : { to: 0, spring: "mediumLow" }],
        [`${side} inches`, { to: unit ? Number(unit === "imperial") : undefined, spring: "defaultSpatial", jump: (now) => now[side] < 0.01 }],
      ];
    })),
    "reading inches": { to: Number(shown.units === "imperial"), spring: "slowEffects" },
    back: { to: Number(shown.fromEnd), spring: "defaultSpatial" },
    ...Object.fromEntries(Object.keys(UNITS).flatMap((unit) => linesOf(unit).map((to, i) => [`${unit} ${i ? "to" : "from"}`, { to, spring: "slowEffects", setup: JSON.stringify([advanced, synced, own.units]) }]))),
    scale: { to: shown.scale, spring: "defaultSpatial" },
    range: { to: advanced ? 1 : 0, spring: "defaultEffects" },
    sixteenths: { to: shown.steps >= 16 ? 1 : 0, spring: "defaultSpatial" },
    thirtySeconds: { to: shown.steps >= 32 ? 1 : 0, spring: "defaultSpatial" },
  };

  /**
   * One scale, as far out of its edge and as far between the units as it is `now`: its numbers come in last. It counts
   * from its zero to both sides, so while the zero moves from one end to the other, the numbers run in behind it.
   */
  const strip = (side, now) => {
    const open = Math.max(0, now[side]);
    const inches = now[`${side} inches`];
    const reach = STRIP * open;
    const color = colorOf(inches > 0.5 ? "imperial" : "metric");
    const perNumber = PIXELS_PER_MM * now.scale * between(UNITS.metric.mm, UNITS.imperial.mm, inches);
    const zero = length * now.back;
    const marks = { thin: "", thick: "" };
    const mark = (weight, position, long) => {
      if (position < 0 || position > length) return;
      const [x1, y1] = point(position, 0, side);
      const [x2, y2] = point(position, long * open, side);
      marks[weight] += `M${x1.toFixed(2)} ${y1.toFixed(2)}L${x2.toFixed(2)} ${y2.toFixed(2)}`;
    };
    const label = (text, position, opacity) => {
      const [x, y] = point(position, NUMBERS * open, side);
      return { text, opacity, x: Math.max(14, Math.min(width - 14, x)), y: Math.max(11, Math.min(height - 11, y)) };
    };
    const labels = [label("cm", zero, clamp(1 - inches * 2)), label("in", zero, clamp(inches * 2 - 1))];
    const smaller = marksOf(inches, now);
    mark("thick", zero, 40);
    for (const way of [1, -1]) {
      const room = way > 0 ? length - zero : zero;
      for (let number = 0; number * perNumber <= room; number += 1) {
        smaller.forEach(([place, long]) => mark("thin", zero + way * (number + place) * perNumber, long));
        if (!number) continue;
        mark("thick", zero + way * number * perNumber, 40);
        labels.push(label(number, zero + way * number * perNumber, clamp((room - number * perNumber) / 8)));
      }
    }
    const [from, to] = ["from", "to"].map((end) =>
      zero + (1 - 2 * now.back) * length * between(now[`metric ${end}`], now[`imperial ${end}`], inches));
    const rect = (start, end, className, fill) => {
      const [x, y] = point(start, side === "start" ? 0 : reach, side);
      return landscape
        ? svg`<rect class=${className} x=${x} y=${y} width=${end - start} height=${reach} fill=${fill}/>`
        : svg`<rect class=${className} x=${x} y=${y} width=${reach} height=${end - start} fill=${fill}/>`;
    };
    const line = (position) => lineAround(point(position, 0, side), point(position, reach, side), labels, { color, size: 16, width: 3 });
    return svg`<g>
      ${rect(0, length, "measure-ruler__strip", nothing)}
      ${rect(Math.min(from, to), Math.max(from, to), "measure-ruler__band", color)}
      <g opacity=${now.range}>${now.range > 0.01 ? line(from) : nothing}</g>
      ${line(to)}
      <path d=${marks.thin} stroke="currentColor"/>
      <path d=${marks.thick} stroke="currentColor" stroke-width="1.5"/>
      <g opacity=${clamp((open - 0.4) / 0.5)}>
        ${labels.map(({ x, y, text, opacity }) => svg`<text x=${x} y=${y} opacity=${opacity} text-anchor="middle" dominant-baseline="central">${text}</text>`)}
      </g>
    </g>`;
  };

  /** A reading that changes its unit counts over to the other one, and the unit's name fades from one to the other. */
  const reading = (unit, now, inches) => {
    const [cm, inch] = Object.entries(UNITS).map(([key, { mm }]) => ((now[`${key} to`] - now[`${key} from`]) * length) / (PIXELS_PER_MM * now.scale * mm));
    const { name } = UNITS[inches > 0.5 ? "imperial" : "metric"];
    return html`<div data-unit=${unit} style="color:${colorOf(unit)}">${between(cm, inch, inches).toFixed(2)}<small style="opacity:${Math.abs(1 - 2 * inches)}"> ${name}</small></div>`;
  };
  /** Synced scales share the positions of the one moved last. Apart again, both start from there. */
  const sync = (e) => {
    const [marker, ends] = e.target.checked ? [s.rulerMovedMarker, s.rulerMovedRange].map((unit) => POSITIONS[unit ?? "metric"]) : [POSITIONS.metric, POSITIONS.metric];
    const shared = { marker: valueOf(marker.marker), start: valueOf(ends.start), end: valueOf(ends.end) };
    const positions = Object.values(POSITIONS).flatMap((keys) => Object.entries(keys).map(([name, key]) => [key, shared[name]]));
    set?.({ rulerSynced: e.target.checked, ...Object.fromEntries(positions) });
  };
  const hint = reveal(!advanced, html`<p>Drag a ruler to measure from zero</p>`);
  const syncing = reveal(both, html`<div><label class="measure-ruler__sync t-body-medium"><md-checkbox ?checked=${synced} @change=${sync}></md-checkbox>Sync cm and in</label></div>`);

  const range = (title, unit, open) => {
    const keys = keysOf(unit);
    return setting(title, rangeSlider({
      start: valueOf(keys.start),
      end: valueOf(keys.end),
      step: 0.001,
      labelStart: `${title}, start`,
      labelEnd: `${title}, end`,
      onInput: set && (([start, end]) => set({ [keys.start]: start, [keys.end]: end, rulerMovedRange: unit })),
    }), { open });
  };
  const apart = own.units === "both" && !synced;
  const [first, second] = landscape ? ["Top", "Bottom"] : ["Left", "Right"];
  const [zeroFirst, zeroSecond] = landscape ? ["Left", "Right"] : ["Top", "Bottom"];
  const pick = (key) => (value) => set?.({ [key]: value });
  /** A ruler on its own keeps its lines where they are when its unit changes. */
  const pickUnits = (units) => {
    const alone = ![own.units, units].includes("both") && !synced;
    const [from, to] = [POSITIONS[own.units], POSITIONS[units]];
    set?.({ rulerUnits: units, ...(alone ? { [to.start]: valueOf(from.start), [to.end]: valueOf(from.end) } : {}) });
  };
  const mode = options("Ruler mode", [[false, "Simple"], [true, "Advanced"]], advanced, pick("rulerAdvanced"));
  const settings = reveal(advanced, html`<div>
    ${setting("Units", options("Units", [["metric", "cm"], ["imperial", "in"], ["both", "Both"]], own.units, pickUnits))}
    ${setting("Scale edge", options("Scale edge", [["start", first], ["end", second]], own.edge, pick("rulerEdge")))}
    ${setting("Zero at", options("Zero at", [[false, zeroFirst], [true, zeroSecond]], own.fromEnd, pick("rulerFromEnd")))}
    ${setting("Inch steps", options("Inch steps", [8, 16, 32].map((n) => [n, `1/${n}`]), own.steps, pick("rulerInchSteps")), { open: own.units !== "metric" })}
    ${range(apart ? "Centimetre range" : "Measurement range", own.units === "imperial" ? "imperial" : "metric", true)}
    ${range("Inch range", "imperial", apart)}
    ${setting("Calibration", html`
      <p>Hold a real ruler against a scale and move the slider until the marks line up.</p>
      ${slider({ value: own.scale, min: 0.5, max: 2, step: 0.01, label: "Calibration", onInput: set && pick("rulerScale") })}
      ${s.rulerSaveFailed ? html`<p class="chance-error">Could not save calibration.</p>` : nothing}`,
    { action: html`<md-text-button ?disabled=${own.scale === 1} @click=${() => set?.({ rulerScale: 1 })}>Reset</md-text-button>` })}
  </div>`, "measure-ruler__settings");

  const measure = ref((el) => {
    if (!el) return;
    requestAnimationFrame(() => {
      if (el.isConnected && (Math.abs(el.clientHeight - height) > 1 || Math.abs(el.clientWidth - width) > 1)) {
        set?.({ rulerWidth: el.clientWidth, rulerHeight: el.clientHeight });
      }
    });
  });

  const draw = (now) => {
    const [before, after] = SIDES.map((side) => STRIP * Math.max(0, now[side]));
    return html`<svg class="measure-ruler__scale" ${measure} viewBox="0 0 ${width} ${height}" preserveAspectRatio="none"
        aria-label=${advanced ? "Ruler measurement handles" : "Ruler, drag to measure"} @pointerdown=${drag} @pointermove=${drag}>${SIDES.map((side) => (now[side] > 0.002 ? strip(side, now) : nothing))}</svg>
      <div class="measure-ruler__panel" style=${landscape ? `inset:${before}px 0 ${after}px` : `inset:0 ${after}px 0 ${before}px`} ?data-advanced=${advanced}>
        <div class="measure-ruler__layout">
          ${header}
          ${mode}
          <div class="measure-ruler__main">
            <div class="measure-ruler__readings" aria-live="polite">
              ${reveal(true, html`<div>${reading(shown.units === "imperial" ? "imperial" : "metric", now, now["reading inches"])}</div>`)}
              ${reveal(both, html`<div>${reading("imperial", now, 1)}</div>`)}
            </div>
            ${hint}
            ${syncing}
          </div>
          ${settings}
        </div>
      </div>`;
  };

  return html`<div class="measure-ruler" ${glide(advanced, ".measure-ruler__main .measure-ruler__reveal")} ?data-landscape=${landscape}>${sprung(targets, draw, !set)}</div>`;
}
