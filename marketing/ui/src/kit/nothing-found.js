import { html, nothing } from "lit";
import { entrance } from "material-next-web-components/toolkit.js";
import { TOOLS } from "../config/catalog.js";
import { shapeBadge } from "./components.js";
import { shapeMaskStyle, shapeUrl } from "./assets.js";
import { sponsoredGroup } from "./native-ad.js";

const COOKIE = shapeMaskStyle(shapeUrl("cookie_12sided"));

/** The tools around the empty place in the middle, in three rows, each with its distance from it in dp. */
const FIELD = [
  ["counter", -190, -62], ["flash_dimmer", -114, -62], ["breathing", -38, -62], ["morse_sos", 38, -62], ["coin_flip", 114, -62], ["unit_converter", 190, -62],
  ["ruler", -152, 0], ["compass", -76, 0], ["water_eject", 76, 0], ["material_colors", 152, 0],
  ["bill_splitter", -190, 62], ["dice_roll", -114, 62], ["bubble_level", -38, 62], ["decision_wheel", 38, 62], ["protractor", 114, 62], ["reaction_test", 190, 62],
];

const field = () => html`<div class="nf-field">
  <span class="nf-gap" style=${COOKIE}></span>
  ${FIELD.map(([id, x, y]) => {
    const { shape, icon, palette } = TOOLS[id];
    return html`<span class="nf-tool" style="translate:${x}px ${y}px">${shapeBadge({ shape, icon, palette, size: 56, iconSize: 26 })}</span>`;
  })}
</div>`;

/** A magnifying glass that looks at the tools to its left and right, and rests on the empty place between them. */
const picture = (still) => html`<div class="nf-picture" aria-hidden="true" ?data-still=${still} ${entrance(0)}>
  ${field()}
  <div class="nf-lens">
    <span class="nf-lens__handle"></span>
    <div class="nf-lens__glass">${field()}</div>
  </div>
</div>`;

/** How many letters to change, add or remove to turn one word into the other. */
const distance = (a, b) => {
  let row = Array.from({ length: b.length + 1 }, (_, i) => i);
  for (let i = 1; i <= a.length; i++) {
    const next = [i];
    for (let j = 1; j <= b.length; j++) next[j] = Math.min(next[j - 1] + 1, row[j] + 1, row[j - 1] + (a[i - 1] === b[j - 1] ? 0 : 1));
    row = next;
  }
  return row[b.length];
};

/** Four tools to try: those whose name is a typing mistake away, then the open tab's own. */
const suggestions = (query, ids) => {
  const text = query.toLowerCase();
  const slips = text.length > 4 ? 2 : 1;
  const near = Object.values(TOOLS).filter(({ title }) => title.toLowerCase().split(/\W+/).some((word) => word.length > 2 && distance(text, word) <= slips));
  return [...new Set([...near.map(({ id }) => id), ...ids])].slice(0, 4).map((id) => TOOLS[id]);
};

/**
 * NothingFoundPage.kt with ToolSearchPicture.kt: a search without results, in the middle of the screen. `ids` are the
 * open tab's tools, `open` opens one of them, and `ad` ends the page with an ad.
 */
export const nothingFound = ({ query, ids, open, ad = false, still = false }) => html`
  <div class="nf-page">
    <div class="nf">
      ${picture(still)}
      <div class="nf-text" role="status" ${entrance(1)}>
        <h2>Nothing found</h2>
        <p>No tool matches “${query}”</p>
      </div>
      <section class="tk-section" aria-label="Try one of these" ${entrance(2)}>
        <h3 class="tk-section__title">Try one of these</h3>
        <div class="tk-suggestions">
          ${suggestions(query, ids).map(({ id, title, shape, icon, palette }) => html`
            <button type="button" data-tool=${id} @click=${open ? () => open(id) : nothing}>
              ${shapeBadge({ shape, icon, palette, size: 36, iconSize: 20 })}<span>${title}</span>
            </button>`)}
        </div>
      </section>
      ${ad ? sponsoredGroup({ order: 3 }) : nothing}
    </div>
  </div>`;
