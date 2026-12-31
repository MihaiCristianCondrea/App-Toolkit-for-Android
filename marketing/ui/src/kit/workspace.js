import { html } from "lit";
import { previewScreen } from "material-next-web-components/marketing.js";
import { entrance, groupedList, phasePresets, screenState } from "material-next-web-components/toolkit.js";
import { TOOLS, TOOL_CLOSED, TOOL_DEFAULTS } from "../config/catalog.js";
import { APP } from "../config/identity.js";
import { shapeBadge, toolOverlay } from "./components.js";
import { nothingFound } from "./nothing-found.js";

const NO_MATCH = "No tools match this filter yet.";
const NO_TOOLS = "Failed to load Quick Tools";

/** What each tab keeps besides its tools. */
export const WORKSPACE_DEFAULTS = { ...TOOL_DEFAULTS, phase: "ready", searchQuery: "" };

/** The prototype panel's "States" group: what a tab shows, then what its search shows. */
export const workspaceStates = (phases = []) => {
  const states = phasePresets(phases);
  return {
    ...states,
    options: [
      ...states.options,
      ["Search results", { searchQuery: "measure" }],
      ["Search: nothing found", { searchQuery: "piano" }],
      ["Search: loading", { searchQuery: "measure", phase: "loading" }],
      ["Search: failed", { searchQuery: "measure", phase: "error" }],
    ],
  };
};

/** The panel's "Tools" group. Each opens over the tab as it starts. */
export const toolStates = (options) => ({ type: "presets", label: "Tools", reset: true, options });

/** ToolSection.kt: a section's icon and name, then its widgets. */
export const toolSection = ({ icon, title, accent = "gold" }, content) => html`
  <section class="qt-section">
    <h2 class="qt-section__title" data-accent=${accent} ${entrance()}>
      <md-icon class="sc-rounded" aria-hidden="true">${icon}</md-icon>${title}
    </h2>
    ${content}
  </section>`;

/** Enter and Space for a card that is itself the button. */
export const activate = (run) => (e) => {
  if (e.target !== e.currentTarget || !["Enter", " "].includes(e.key)) return;
  e.preventDefault();
  run();
};

const matching = (query) => {
  const text = query.toLowerCase();
  return Object.values(TOOLS).filter((tool) => [tool.title, tool.subtitle].some((words) => words.toLowerCase().includes(text)));
};

/** ToolSearchResults.kt: the tools of every tab in one segmented list. */
const searchResults = (tools, open) =>
  groupedList(tools.map((tool) => html`
    <button type="button" class="ws-result" data-tool=${tool.id} @click=${() => open(tool.id)}>
      ${shapeBadge({ shape: tool.shape, icon: tool.icon, palette: tool.palette, size: 44, iconSize: 24 })}
      <span class="ws-result__text"><span>${tool.title}</span><span>${tool.subtitle}</span></span>
    </button>`));

/** EmptyFilterCard.kt. */
export const emptyCatalogue = () => html`<md-elevated-card class="ws-empty-card" role="status" ${entrance()}>${NO_MATCH}</md-elevated-card>`;

/**
 * A tab of tools (ToolWorkspace.kt, ToolWorkspaceSearch): the shared search, loading and failure, and the sheet a tool
 * opens. `openKey` is the state that holds the open tool, `tools` are the tab's own, and `overview(open)` draws the tab
 * while nothing is searched.
 * Without `set()`, as in videos, everything holds still.
 */
export const workspace = (s, { tab, tools, openKey = "activeToolId", className = "", waits = false, overview }) => {
  const query = (s.searchQuery ?? "").trim();
  const open = (id) => s.set?.({ [openKey]: id, ...TOOL_CLOSED, ...(id === "reaction_test" ? { reactionPhase: "idle" } : {}) });
  const tool = TOOLS[s[openKey]];
  const found = query ? matching(query) : [];
  // Only Quick Tools waits for the catalogue; on the other tabs just the search needs it.
  const phase = query || waits ? s.phase : "ready";
  return previewScreen(APP, s, {
    tab,
    search: { placeholder: "Search tools", value: s.searchQuery ?? "", onInput: (searchQuery) => s.set?.({ searchQuery }) },
    content: screenState(phase === "empty" ? "ready" : phase, {
      content: () =>
        query && !found.length
          ? nothingFound({ query, ids: tools, open, ad: Boolean(s.showAds), still: !s.set })
          : html`<div class="tk-screen-pad ${className}">${query ? searchResults(found, open) : overview(open)}</div>`,
      error: { text: NO_TOOLS, onAction: () => s.set?.({ phase: "ready" }) },
    }),
    overlay: tool
      ? toolOverlay({
          tool: tool.id === "bell" && s.bellMotionAvailable === false ? { ...tool, subtitle: "Shake detection is unavailable on this device." } : tool,
          state: s,
          onState: s.set,
          onClose: () => s.set?.({ [openKey]: "none", ...TOOL_CLOSED }),
        })
      : null,
  });
};

