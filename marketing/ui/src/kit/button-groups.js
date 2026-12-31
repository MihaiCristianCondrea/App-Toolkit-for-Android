import { html } from "lit";

/** ConnectedChoiceGroup.kt: `[value, label]` options side by side, the chosen one fully round. */
export const choiceGroup = (label, values, selected, onSelect) => html`<form class="tk-group" aria-label=${label}>
  ${values.map(([value, text]) => html`<label class="t-label-large">
    <input type="radio" name="option" .checked=${value === selected} @change=${() => onSelect(value)}>${text}
  </label>`)}
</form>`;
