import { html, nothing } from "lit";
import { animatedNumber } from "./animated-number.js";

const DIGIT = /\p{Nd}/gu;

/** 0 to 9 for a digit of any script. Unicode keeps the ten digits of a script in a row, from its zero. */
const valueOf = (digit) => {
  const code = digit.codePointAt(0);
  let before = 0;
  while (String.fromCodePoint(code - before - 1).match(DIGIT)) before += 1;
  return before % 10;
};

/** How many digits a text has, and how many of each. */
export const digitsIn = (text) => {
  const counts = Array(10).fill(0);
  for (const [digit] of text.matchAll(DIGIT)) counts[valueOf(digit)] += 1;
  return { counts, total: counts.reduce((sum, count) => sum + count, 0) };
};

export const digitsLabel = (total) => (total === 1 ? "digit" : "digits");

/** A bar for each digit, as high as it is frequent. */
export const digitBars = ({ counts }) => {
  const most = Math.max(1, ...counts);
  return counts.map((count) => html`<span class="tk-digits__bar" ?data-some=${count > 0} style="--share:${count / most}"></span>`);
};

/** Digit Counter: a field for any text, and under it how many digits it has. */
export function digitCounterBody(s, set) {
  const text = s.digitText ?? "";
  const digits = digitsIn(text);
  const bars = digitBars(digits);
  return html`<div class="measure-body tk-digits">
    <md-outlined-text-field type="textarea" rows="3" label="Numbers or text" .value=${text} @input=${(e) => set?.({ digitText: e.target.value })}>
      ${text ? html`<md-icon-button slot="trailing-icon" aria-label="Clear" @click=${() => set?.({ digitText: "" })}><md-icon>close</md-icon></md-icon-button>` : nothing}
    </md-outlined-text-field>
    <div class="tk-digits__result">
      <p class="tk-digits__total" aria-live="polite" aria-atomic="true"><strong>${animatedNumber(digits.total)}</strong> ${digitsLabel(digits.total)}</p>
      <ol>${digits.counts.map((count, digit) => html`<li aria-label="${digit}: ${count}" ?data-some=${count > 0}>
        <span aria-hidden="true">${count}</span>${bars[digit]}<b aria-hidden="true">${digit}</b>
      </li>`)}</ol>
    </div>
  </div>`;
}
