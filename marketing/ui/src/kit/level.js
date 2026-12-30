import { html, svg } from "lit";
import { asset } from "./assets.js";
import { choiceGroup } from "./button-groups.js";
import { windowOf } from "./layout.js";
import { sprung } from "./motion.js";

/** Up to this tilt, in degrees, an axis is level. */
const LEVEL = 0.5;

const slope = (degrees) => Math.tan((Math.abs(degrees) * Math.PI) / 180);

/** How a tilt reads in each unit: its value with its sign, or with the unit's name after it. */
const UNITS = {
  degrees: { name: "Degrees", sign: "°", of: (degrees) => Math.abs(degrees).toFixed(1) },
  percent: { name: "Percent", sign: "%", of: (degrees) => (slope(degrees) * 100).toFixed(1) },
  metric: { name: "mm/m", of: (degrees) => (slope(degrees) * 1000).toFixed(0) },
  imperial: { name: "in/ft", of: (degrees) => (slope(degrees) * 12).toFixed(2) },
};

/** The tilt to show: `roll` from side to side, `pitch` from front to back, and whether each of them is level. */
export const levelOf = (s) => {
  const [roll, pitch] = [Number(s.levelRoll), Number(s.levelPitch)];
  const [rollLevel, pitchLevel] = [roll, pitch].map((degrees) => Math.abs(degrees) <= LEVEL);
  return { roll, pitch, standing: Boolean(s.levelStanding), rollLevel, pitchLevel, level: rollLevel && pitchLevel };
};

/** The drawing's own units: two tubes and a round vial that share a square. */
const SIDE = 364;
const TUBE = 72;
const VIAL = SIDE - TUBE - 8;
const RADIUS = VIAL / 2;
const BUBBLE = 24;
const TUBE_BUBBLE = { long: 56, high: 44 };

const between = (a, b, t) => a + (b - a) * t;

/** How far a bubble goes for a tilt. Small tilts move it most, and it never leaves its glass. */
const shift = (degrees, travel) => -Math.sign(degrees) * travel * (1 - Math.exp(-Math.abs(degrees) / 8));

/** A tube with its bubble, between two marks it fits while it is level. */
const tube = ({ long, degrees, level, round, place }) => {
  const travel = (long - TUBE_BUBBLE.long) / 2 - 10;
  const mark = TUBE_BUBBLE.long / 2 + Math.abs(shift(LEVEL, travel)) + 2;
  return svg`<g class="tk-level__glass" transform=${place} ?data-level=${level}>
    <rect class="tk-level__face" x=${-long / 2} y=${-TUBE / 2} width=${long} height=${TUBE} rx=${between(20, TUBE / 2, round)}/>
    ${[-mark, mark].map((x) => svg`<line class="tk-level__mark" x1=${x} x2=${x} y1=${-TUBE / 2} y2=${TUBE / 2}/>`)}
    <rect class="tk-level__bubble" x=${shift(degrees, travel) - TUBE_BUBBLE.long / 2} y=${-TUBE_BUBBLE.high / 2}
      width=${TUBE_BUBBLE.long} height=${TUBE_BUBBLE.high} rx=${TUBE_BUBBLE.high / 2}/>
  </g>`;
};

/** Tilts to either side of the horizon, on the rim. */
const rim = [0, 15, 30, 45].flatMap((degrees) => [degrees, -degrees, 180 - degrees, 180 + degrees].slice(0, degrees ? 4 : 3))
  .map((degrees) => svg`<line x1=${RADIUS - (degrees % 180 ? 30 : 40)} x2=${RADIUS - 18} transform="rotate(${degrees})"/>`);

/**
 * The vial for both directions, in the 16-sided cookie the tool's card has too. While the phone lies flat its bubble
 * moves both ways. When the phone stands on an edge, the bubble grows into the liquid below a horizon that stays
 * horizontal.
 */
const vial = ({ roll, pitch, standing, done }, level) => {
  const travel = RADIUS - BUBBLE - 18;
  const tilt = Math.hypot(roll, pitch);
  const away = tilt ? Math.abs(shift(tilt, travel)) / tilt : 0;
  const [x, y] = [-roll * away * (1 - standing), -pitch * away * (1 - standing)];
  const size = BUBBLE * 1000 ** standing;
  const depth = size - BUBBLE * (1 - standing) + shift(pitch, travel) * standing;
  const down = (roll * Math.PI) / 180;
  const [cx, cy] = [x + Math.sin(down) * depth, y + Math.cos(down) * depth];
  const flat = Math.max(0, 1 - standing * 2);
  const up = Math.max(0, standing * 2 - 1);
  return svg`<g class="tk-level__glass" transform="translate(${RADIUS} ${SIDE - RADIUS})" ?data-level=${level} ?data-standing=${standing > 0.5}>
    <mask id="tk-level-vial" style="mask-type:alpha"><image href=${asset("shapes/16-sided-cookie.svg")} x=${-RADIUS} y=${-RADIUS} width=${VIAL} height=${VIAL}/></mask>
    <clipPath id="tk-level-liquid"><circle cx=${cx} cy=${cy} r=${size}/></clipPath>
    <g mask="url(#tk-level-vial)">
      <rect class="tk-level__face" x=${-RADIUS} y=${-RADIUS} width=${VIAL} height=${VIAL}/>
      <g class="tk-level__mark" opacity=${flat}>
        <line x1=${-RADIUS} x2=${RADIUS}/><line y1=${-RADIUS} y2=${RADIUS}/>
        <circle r=${BUBBLE + Math.abs(shift(LEVEL, travel)) + 6}/>
      </g>
      <g class="tk-level__mark" opacity=${up}>${rim}</g>
      <circle class="tk-level__bubble" cx=${cx} cy=${cy} r=${size}/>
      <g class="tk-level__mark tk-level__mark--liquid" clip-path="url(#tk-level-liquid)" opacity=${up}>${rim}</g>
    </g>
    <path class="tk-level__done" d="M-3 4.2-7.2 0l-1.4 1.4L-3 7 9-5 7.6-6.4z" transform="translate(${x} ${y}) scale(${Math.max(0, done) * between(1.3, 3, standing)})"/>
  </g>`;
};

/**
 * Bubble Level: a tube for each direction and a vial for both. What is level turns to the accent, and a tube loses its
 * corners too. It works flat on a table and standing on an edge, and changes over by itself.
 */
export function levelBody(s, set) {
  const now = levelOf(s);
  const unit = UNITS[s.levelUnit] ?? UNITS.degrees;
  const win = windowOf(s.window);
  const wide = win.width >= 600;
  const targets = {
    roll: { to: now.roll, spring: "defaultSpatial" },
    pitch: { to: now.pitch, spring: "defaultSpatial" },
    standing: { to: Number(now.standing), spring: "slowSpatial" },
    rollRound: { to: Number(now.rollLevel), spring: "defaultSpatial" },
    pitchRound: { to: Number(now.pitchLevel), spring: "defaultSpatial" },
    done: { to: Number(now.level), spring: "fastSpatial" },
  };
  const draw = (at) => html`<svg class="tk-level__glasses" viewBox="0 0 ${SIDE} ${SIDE}" role="img" aria-label="Bubble level, ${now.level ? "level" : "tilted"}">
    ${tube({ long: SIDE, degrees: at.roll, level: now.rollLevel, round: at.rollRound, place: `translate(${SIDE / 2} ${TUBE / 2})` })}
    ${tube({ long: VIAL, degrees: at.pitch, level: now.pitchLevel, round: at.pitchRound, place: `translate(${SIDE - TUBE / 2} ${SIDE - RADIUS}) rotate(90)` })}
    ${vial(at, now.level)}
  </svg>`;
  const reading = (name, icon, degrees, level) => html`<div role="group" aria-label=${name} ?data-level=${level}>
    <md-icon aria-hidden="true">${level ? "check" : icon}</md-icon>
    <span>${unit.of(degrees)}${unit.sign ?? html`<small> ${unit.name}</small>`}</span>
  </div>`;
  return html`<div class="tk-level" ?data-wide=${wide} style="--_glasses:${win.height - (wide ? 236 : 366)}px">
    ${sprung(targets, draw, !set)}
    <div class="tk-level__panel">
      <div class="tk-level__readings">
        ${reading("Side to side", "swap_horiz", now.roll, now.rollLevel)}
        ${reading("Front to back", "swap_vert", now.pitch, now.pitchLevel)}
      </div>
      ${choiceGroup("Unit", Object.entries(UNITS).map(([key, { name }]) => [key, name]), s.levelUnit, (levelUnit) => set?.({ levelUnit }))}
    </div>
  </div>`;
}
