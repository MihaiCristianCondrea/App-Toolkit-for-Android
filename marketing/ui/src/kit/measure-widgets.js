import { html, nothing, svg } from "lit";
import { entrance } from "material-next-web-components/toolkit.js";
import { TOOLS } from "../config/catalog.js";
import { animatedNumber } from "./animated-number.js";
import { digitBars, digitsIn, digitsLabel } from "./digit-counter.js";
import { billSummary, conversionSummary } from "./measure.js";

/** Measure's widgets (MeasureWidget.kt, ReactionWidget.kt). A card opens its tool; its own controls work in place. */

const MAX_COUNT = 2147483647;

const widget = (id, className, { visual = nothing, detail = nothing, actions = nothing, open }) => html`
  <article class="numbers-card mw-widget ${className}" data-tool=${id} data-accent=${TOOLS[id].palette} ${entrance()}>
    <h3 class="mw-title"><button class="mw-open" type="button" @click=${open}>${TOOLS[id].title}</button></h3>
    ${visual}
    <div class="mw-detail">${detail}</div>
    ${actions}
  </article>`;

const ruler = (s, open) => widget("ruler", "corner-bento-left", {
  open,
  visual: html`
    <div class="mw-visual mw-ruler" aria-hidden="true">
      <svg viewBox="0 0 180 104"><rect x="10" y="18" width="160" height="68" rx="12" fill="currentColor" opacity=".12"/>
        ${Array.from({ length: 21 }, (_, i) => svg`<line x1=${20 + i * 7} x2=${20 + i * 7} y1="18" y2=${i % 5 ? 30 : 42} stroke="currentColor" stroke-width=${i % 5 ? 1 : 2}/>${i % 5 ? nothing : svg`<text x=${20 + i * 7} y="65" text-anchor="middle" fill="currentColor">${i / 5}</text>`}`)}
      </svg>
    </div>`,
  detail: html`<strong>mm / in</strong><span>Calibrate to your screen</span>`,
});

const protractor = (s, open) => {
  const angle = Math.max(0, Math.min(180, Number(s.protractorAngle)));
  const at = (degrees, radius) => [90 + radius * Math.cos((degrees * Math.PI) / 180), 90 - radius * Math.sin((degrees * Math.PI) / 180)];
  const [armX, armY] = at(angle, 65);
  return widget("protractor", "corner-bento-right", {
    open,
    visual: html`
      <div class="mw-visual" aria-hidden="true"><svg viewBox="0 0 180 104">
        <path d="M20 90 A70 70 0 0 1 160 90 Z" fill="currentColor" opacity=".12"/>
        ${Array.from({ length: 19 }, (_, i) => {
          const [x1, y1] = at(i * 10, 70);
          const [x2, y2] = at(i * 10, i % 3 ? 63 : 57);
          return svg`<line x1=${x1} y1=${y1} x2=${x2} y2=${y2} stroke="currentColor"/>`;
        })}
        <path d="M155 90H90L${armX} ${armY}" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round"/><circle cx="90" cy="90" r="4" fill="currentColor"/>
      </svg></div>`,
    detail: html`<strong>${angle}°</strong><span>Find the right angle</span>`,
  });
};

const unitConverter = (s, open) => {
  const { category, input, inputUnit, output, outputUnit } = conversionSummary(s);
  return widget("unit_converter", "corner-bento-left mw-widget--convert", {
    open,
    visual: html`<div class="mw-conversion"><span><b>${input}</b> ${inputUnit}</span><md-icon aria-hidden="true">swap_vert</md-icon><span><b>${output ?? "—"}</b> ${outputUnit}</span></div>`,
    detail: html`<span>${category}</span>`,
  });
};

const billSplitter = (s, open) => {
  const bill = billSummary(s);
  const people = Number(s.splitPeople) === 1 ? "person" : "people";
  return widget("bill_splitter", "corner-bento-right mw-widget--bill", {
    open,
    visual: html`<div class="mw-share"><md-icon class="sc-rounded" aria-hidden="true">group</md-icon><strong>${bill.valid ? bill.perPerson : "—"}</strong><span>per person</span></div>`,
    detail: html`<span>${bill.tipEnabled ? `${bill.pct}% tip` : "No tip"} · ${s.splitPeople} ${people}</span>`,
  });
};

const counter = (s, open) => {
  const count = Math.max(0, Math.min(MAX_COUNT, Number(s.counterValue)));
  const setCount = (counterValue) => () => s.set?.({ counterValue });
  return html`
    <article class="numbers-card mw-widget mw-widget--counter corner-bento-top" data-tool="counter" data-accent=${TOOLS.counter.palette} ${entrance()}>
      <header class="mw-counter-header"><h3 class="mw-title"><button class="mw-open" type="button" @click=${open}>Counter</button></h3>
        <md-text-button class="mw-counter-reset" ?disabled=${count === 0} @click=${setCount(0)}><md-icon slot="icon">refresh</md-icon>Reset</md-text-button>
      </header>
      <div class="mw-counter-panel" style=${`--count-digits:${String(count).length}`}>
        <md-outlined-icon-button aria-label="Subtract" ?disabled=${count === 0} @click=${setCount(count - 1)}><md-icon>remove</md-icon></md-outlined-icon-button>
        <div class="measure-counter__value mw-count" aria-live="polite" aria-atomic="true" aria-label="Current count">${animatedNumber(count)}</div>
        <md-filled-icon-button aria-label="Add" ?disabled=${count === MAX_COUNT} @click=${setCount(count + 1)}><md-icon>add</md-icon></md-filled-icon-button>
      </div>
    </article>`;
};

const digitCounter = (s, open) => {
  const digits = digitsIn(s.digitText ?? "");
  return widget("digit_counter", "corner-bento-middle mw-widget--row", {
    open,
    visual: html`<div class="mw-reaction"><div><strong>${digits.total}</strong><span>${digitsLabel(digits.total)}</span></div></div>`,
    actions: html`<div class="mw-actions"><div class="mw-digits" aria-hidden="true">${digitBars(digits)}</div></div>`,
  });
};

/** Its Start button opens the test and begins a round at once. */
const reactionTest = (s, open) => widget("reaction_test", "corner-bento-bottom mw-widget--row", {
  open,
  visual: html`<div class="mw-reaction"><div><strong>${s.reactionBest ? html`${s.reactionBest}<small> ms</small>` : "Ready?"}</strong><span>${s.reactionBest ? "Personal best" : "Test your reflexes"}</span></div></div>`,
  actions: html`<div class="mw-actions"><md-filled-tonal-button @click=${() => { open(); s.set?.({ reactionAutoStart: true }); }}><md-icon slot="icon">play_arrow</md-icon>Start</md-filled-tonal-button></div>`,
});

export const MEASURE_WIDGETS = {
  ruler,
  protractor,
  unit_converter: unitConverter,
  bill_splitter: billSplitter,
  counter,
  digit_counter: digitCounter,
  reaction_test: reactionTest,
};
