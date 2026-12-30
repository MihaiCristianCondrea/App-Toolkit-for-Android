import { html, nothing } from "lit";
import { ref } from "lit/directives/ref.js";
import { entrance, generalButton } from "material-next-web-components/toolkit.js";
import { SYSTEM_TONES } from "../theme/system-tones.js";

// MaterialColorMappers.kt: the app colour scheme's roles, in the order the app lists them.
const ROLES = ["primary", "on-primary", "primary-container", "secondary", "tertiary", "error", "background", "surface", "surface-variant", "outline", "inverse-surface", "scrim"];
// The widget's strip: the three accents and their containers.
export const STRIP = ["primary", "primary-container", "secondary", "secondary-container", "tertiary", "tertiary-container"];

// A canvas turns any CSS colour (rgb(), color(srgb ...), oklch()) into its 8-bit channels.
const channels = (css) => {
  const ctx = (channels.ctx ??= document.createElement("canvas").getContext("2d", { willReadFrequently: true }));
  ctx.clearRect(0, 0, 1, 1);
  ctx.fillStyle = css;
  ctx.fillRect(0, 0, 1, 1);
  return [...ctx.getImageData(0, 0, 1, 1).data];
};
const luminance = (rgb) => {
  const [r, g, b] = rgb.map((v) => { const c = v / 255; return c <= 0.03928 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4; });
  return 0.2126 * r + 0.7152 * g + 0.0722 * b;
};
// Each swatch reads its own colour once it is on the page, so its hex and ink follow the palette the screen is in.
const label = (el) => {
  if (!el) return;
  requestAnimationFrame(() => {
    if (!el.isConnected) return;
    const [r, g, b, a] = channels(getComputedStyle(el).backgroundColor);
    const surface = channels(getComputedStyle(el.closest(".mc-sheet")).backgroundColor);
    const visible = [r, g, b].map((v, i) => (v * a) / 255 + surface[i] * (1 - a / 255));
    el.style.color = luminance(visible) > 0.179 ? "#000" : "#fff";
    const hex = "#" + [a, r, g, b].map((v) => v.toString(16).padStart(2, "0")).join("").toUpperCase();
    el.querySelector(".mc-swatch__hex").textContent = hex;
    el.setAttribute("aria-label", `${el.dataset.name} ${hex}, copy color`);
  });
};

/** Copies a swatch's hex. `say` shows the message the app puts in a toast. */
const copy = (say) => async (e) => {
  const hex = e.currentTarget.querySelector(".mc-swatch__hex").textContent;
  if (!/^#[0-9A-F]{8}$/.test(hex)) return;
  try {
    await navigator.clipboard.writeText(hex);
    say(`Copied ${hex}`);
  } catch {
    say(`Copy unavailable. ${hex}`);
  }
};

/** ColorSwatch.kt. */
const swatch = (name, color, { say, className = "mc-swatch", role, index }) => html`
  <button type="button" class=${className} data-name=${name} data-role=${role ?? nothing} style="background:${color}" @click=${copy(say)} ${ref(label)} ${entrance(index)}>
    <span class="mc-swatch__name">${name.toUpperCase()}</span><span class="mc-swatch__hex"></span>
  </button>`;

/** AppColorBento.kt: the first role across, the rest in rows. */
const appScheme = (say) => html`
  <section class="mc-table">
    <h4>App color scheme</h4>
    <div class="mc-table__grid">${ROLES.map((role, index) => swatch(role.replaceAll("-", " "), `var(--md-sys-color-${role})`, { say, role, index }))}</div>
  </section>`;

/** AndroidToneStrip.kt: one system palette from white to black, in a row that scrolls. */
const toneStrip = (say) => ({ title, colors }) => html`
  <section class="mc-table">
    <h4>${title}</h4>
    <div class="mc-strip" role="group" aria-label=${title} data-entrance>${colors.map(([shade, color]) => swatch(String(shade), color, { say, className: "mc-tone" }))}</div>
  </section>`;

/**
 * MaterialColorsToolDialog.kt: the full-height sheet with the way to the Paint Chips widget, the app's colour scheme
 * and Android's system palettes, which Android 11 and older do not have. Tapping a swatch copies its hex.
 */
export const materialColorsSheet = (state, onState, header) => {
  const say = (colorsMessage) => onState?.({ colorsMessage });
  return html`
  <div class="mc-sheet">
    ${header}
    <div class="mc-sheet__body">
      <p class="mc-sheet__text">Compare the current application color scheme with Android system accent and neutral palettes.</p>
      ${generalButton("Add Paint Chips widget", { style: "tonal", icon: "widgets", onClick: () => say("Your home screen couldn't add the widget") })}
      ${appScheme(say)}
      ${state.systemPalettes === false
        ? html`<p class="mc-sheet__text">Android Material You system palettes are available on Android 12 and newer.</p>`
        : SYSTEM_TONES.map(toneStrip(say))}
      <p class="mc-sheet__feedback" role="status" aria-live="polite">${state.colorsMessage ?? ""}</p>
    </div>
  </div>`;
};
