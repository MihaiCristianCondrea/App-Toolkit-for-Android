import { html } from "lit";
import { entrance } from "material-next-web-components/toolkit.js";
import { TOOLS } from "../config/catalog.js";
import { animatedNumber } from "./animated-number.js";
import { coinVisual, diceVisual, playChance } from "./chance.js";
import { shapeBadge } from "./components.js";
import { wheelItems, wheelVisual } from "./decision-wheel.js";
import { activate } from "./workspace.js";

/** Play & Decide's widgets (ChanceCard.kt, PlayBellCard.kt). The die and the coin play in the card; the rest opens its tool. */

const badge = (id, icon = TOOLS[id].icon) => shapeBadge({ shape: TOOLS[id].shape, icon, palette: TOOLS[id].palette, size: 88, iconSize: 40 });

const chance = (id, { value, note, visual, play, s, open }) => html`
  <div class="qt-live qt-chance" data-tool=${id} role="button" tabindex="0" aria-label=${TOOLS[id].title} @click=${open} @keydown=${activate(open)} ${entrance()}>
    <span class="qt-live__label">${TOOLS[id].title}</span>
    <div class="qt-chance__visual">
      ${play
        ? html`<button class="qt-chance__play" aria-label=${play} @click=${(e) => playChance(e, id, s, s.set)} @keydown=${(e) => e.stopPropagation()}>${visual}</button>`
        : visual}
    </div>
    <span class="qt-live__value">${value}</span>
    <span class="qt-live__note">${note}</span>
  </div>`;

const decisionWheel = (s, open) => {
  const choices = wheelItems(s);
  return html`
    <button type="button" class="play-wheel-card" data-tool="decision_wheel" @click=${open} ${entrance()}>
      <span class="play-wheel-copy">
        <span class="qt-live__label">Decision Wheel</span>
        <strong>${s.wheelWinner || "Let chance choose"}</strong>
        <span class="play-wheel-options">${choices.length} choices · Open wheel</span>
      </span>
      ${wheelVisual(choices, s.wheelRotation ?? 0)}
    </button>`;
};

const randomNumber = (s, open) =>
  chance("random_number", { s, open, value: animatedNumber(s.randomResult ?? "?"), note: `${s.randomMin}–${s.randomMax}`, visual: badge("random_number", "numbers") });

const diceRoll = (s, open) =>
  chance("dice_roll", { s, open, value: "Roll a die", note: "Tap die to roll", play: "Roll die", visual: diceVisual(s.diceResult, true) });

const coinFlip = (s, open) =>
  chance("coin_flip", { s, open, value: s.coinSide, note: "Tap coin to flip", play: "Flip coin", visual: coinVisual(s.coinSide, true) });

const bell = (s, open) => html`
  <button type="button" class="play-bell-card qt-live" data-accent="gold" data-tool="bell" @click=${open} ${entrance()}>
    <span class="qt-live__label">${TOOLS.bell.title}</span>
    ${badge("bell")}
    <span class="qt-live__note">Shake to ring</span>
  </button>`;

export const PLAY_WIDGETS = { decision_wheel: decisionWheel, random_number: randomNumber, dice_roll: diceRoll, coin_flip: coinFlip, bell };
