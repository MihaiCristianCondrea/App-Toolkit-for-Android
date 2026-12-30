import { html, nothing } from "lit";
import { entrance } from "material-next-web-components/toolkit.js";
import { TOOLS } from "../config/catalog.js";
import { asset, shapeMaskStyle, shapeUrl } from "./assets.js";
import { shapeBadge } from "./components.js";
import { STRIP } from "./material-colors.js";
import { BREATH_STEPS, compassRose, direction, levelDial } from "./tool-bodies.js";
import { activate } from "./workspace.js";

/** Quick Tools' widgets (LiveWidget.kt, BreatheCard.kt, MaterialColorsCard.kt): each shows its tool live and opens it. */

// A press on the torch shape is a tap until the pointer moves this far; then it is a swipe that sets brightness.
const SWIPE_SLOP = 6;
let torchPress = null;

const face = (mask, content, extra = "") => html`<div class="qt-live__face ${extra}" style=${shapeMaskStyle(mask)}>${content}</div>`;

const liveWidget = (id, { label, name = TOOLS[id].title, visual, value, note, open }) => html`
  <div class="qt-live" data-accent=${TOOLS[id].palette} data-tool=${id} role="button" tabindex="0" aria-label=${label ?? nothing}
    @click=${open} @keydown=${activate(open)} ${entrance()}>
    <span class="qt-live__label">${name}</span>
    ${visual}
    <span class="qt-live__value">${value}</span>
    <span class="qt-live__note">${note}</span>
  </div>`;

const compass = (s, open) => liveWidget("compass", {
  open,
  label: `Compass, ${s.compassHeading} degrees ${direction(s.compassHeading)}`,
  visual: face(asset("shapes/8-sided-cookie.svg"), compassRose(s.compassHeading, 136, { labels: false, face: false })),
  value: `${s.compassHeading}°`,
  note: direction(s.compassHeading),
});

const bubbleLevel = (s, open) => {
  const flat = Math.abs(s.levelRoll) < 1 && Math.abs(s.levelPitch) < 1;
  return liveWidget("bubble_level", {
    open,
    label: `Bubble level, ${flat ? "level" : "tilted"}`,
    visual: face(asset("shapes/16-sided-cookie.svg"), levelDial(s.levelRoll, s.levelPitch, 148, { ring: false, edge: true })),
    value: flat ? "Level" : "Tilted",
    note: `${Math.abs(s.levelRoll).toFixed(1)}° · ${Math.abs(s.levelPitch).toFixed(1)}°`,
  });
};

const waterEject = (s, open) => liveWidget("water_eject", {
  open,
  visual: face(shapeUrl("cookie_9sided"), html`<md-icon class="qt-live__icon">water_drop</md-icon>`),
  value: "165 Hz",
  note: "30-second speaker tone",
});

const signal = (s, open) => liveWidget("morse_sos", {
  open,
  name: "SOS",
  label: `SOS, ${s.sosActive ? "sending" : "ready"}`,
  visual: face(shapeUrl("cookie_7sided"), html`<span class="qt-live__sos">SOS</span>`, s.sosActive ? "qt-live__face--sending" : ""),
  value: s.sosActive ? "Sending" : "Ready",
  note: "Morse with the torch",
});

/**
 * The torch opens its sheet on a tap like every widget. When it can dim, a vertical swipe over its shape sets the
 * brightness instead, and the shape fills like a progress bar.
 */
const flashlight = (s, open) => {
  const maxLevel = Math.max(1, Number(s.flashMaxLevel ?? 5));
  const dims = maxLevel > 1;
  const flashLevel = s.flashOn ? Math.min(s.flashLevel, maxLevel) : 0;
  const setFlash = (level) => s.set?.({ flashOn: level > 0, flashLevel: level > 0 ? level : s.flashLevel });
  const torch = {
    down(e) {
      torchPress = { x: e.clientX, y: e.clientY, swiping: false };
      if (dims) e.currentTarget.setPointerCapture(e.pointerId);
    },
    move(e) {
      if (!torchPress || !dims || !e.buttons) return;
      if (!torchPress.swiping && Math.hypot(e.clientX - torchPress.x, e.clientY - torchPress.y) < SWIPE_SLOP) return;
      torchPress.swiping = true;
      const r = e.currentTarget.querySelector(".qt-live__face").getBoundingClientRect();
      const level = Math.round(maxLevel * (1 - Math.min(Math.max(e.clientY - r.top, 0), r.height) / r.height));
      if (level !== flashLevel) setFlash(level);
    },
    up() {
      if (torchPress && !torchPress.swiping) open();
      torchPress = null;
    },
    key(e) {
      const step = { ArrowUp: 1, ArrowRight: 1, ArrowDown: -1, ArrowLeft: -1 }[e.key];
      if (step && dims) { e.preventDefault(); setFlash(Math.min(maxLevel, Math.max(0, flashLevel + step))); }
      else activate(open)(e);
    },
  };
  return html`
    <div class="qt-live" data-accent="gold" data-tool="flash_dimmer" ${entrance()}>
      <div class="qt-live__control" role=${dims ? "slider" : "button"} tabindex="0"
        aria-label=${dims ? "Flashlight brightness. Swipe to change, tap for settings" : "Flashlight settings"}
        aria-valuemin=${dims ? 0 : nothing} aria-valuemax=${dims ? maxLevel : nothing} aria-valuenow=${dims ? flashLevel : nothing}
        @pointerdown=${torch.down} @pointermove=${torch.move} @pointerup=${torch.up} @pointercancel=${() => (torchPress = null)} @keydown=${torch.key}>
        <span class="qt-live__label">Flashlight</span>
        ${face(shapeUrl("burst"), html`<span class="qt-live__fill" style="height:${(flashLevel / maxLevel) * 100}%"></span>
          <md-icon class="qt-live__icon">${s.flashOn ? "flashlight_on" : "flashlight_off"}</md-icon>`, dims ? "qt-live__face--torch" : "")}
        <span class="qt-live__value">${!s.flashOn ? "Off" : dims ? `${flashLevel} of ${maxLevel}` : "On"}</span>
        <span class="qt-live__note">${dims ? "Swipe for brightness" : "Tap for settings"}</span>
      </div>
    </div>`;
};

/** Breathe has no live sensor to show, so it is one wide card: its shape, its name and its rhythm. */
const breathe = (s, open) => {
  const { palette, shape, icon, title } = TOOLS.breathing;
  return html`
    <div class="qt-breathe" data-accent=${palette} data-tool="breathing" role="button" tabindex="0" @click=${open} @keydown=${activate(open)} ${entrance()}>
      ${shapeBadge({ shape, icon, palette, size: 72, iconSize: 32 })}
      <div class="qt-breathe__text">
        <h3 class="qt-breathe__title">${title}</h3>
        <p class="qt-breathe__rhythm">${BREATH_STEPS.map(([name, seconds]) => html`<span>${name} ${seconds}s</span>`)}</p>
      </div>
    </div>`;
};

/** Material Colors shows the scheme it previews: the three accents and their containers, in one bento strip. */
const materialColors = (s, open) => html`
  <div class="qt-colors" data-tool="material_colors" role="button" tabindex="0" @click=${open} @keydown=${activate(open)} ${entrance()}>
    <span class="qt-live__label">Material Colors</span>
    <div class="qt-colors__strip" aria-hidden="true">${STRIP.map((role) => html`<i style="background:var(--md-sys-color-${role})"></i>`)}</div>
    <span class="qt-colors__note">App palette and Material You tones</span>
  </div>`;

export const LIVE_WIDGETS = {
  compass,
  bubble_level: bubbleLevel,
  flash_dimmer: flashlight,
  morse_sos: signal,
  water_eject: waterEject,
  breathing: breathe,
  material_colors: materialColors,
};
