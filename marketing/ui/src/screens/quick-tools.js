import { html, nothing } from "lit";
import { MORE_APPS, sectionAccent } from "../config/catalog.js";
import { LIVE_WIDGETS } from "../kit/live-widgets.js";
import { moreApps } from "../kit/more-apps.js";
import { nativeAdPreview } from "../kit/native-ad.js";
import { WORKSPACE_DEFAULTS, emptyCatalogue, toolSection, toolStates, workspace, workspaceStates } from "../kit/workspace.js";

/** A section with a `row` shows its tools side by side; the others have one wide card. */
const SECTIONS = [
  { id: "sensors", title: "Sensors", icon: "sensors", tools: ["compass", "bubble_level"], row: true },
  { id: "light", title: "Light & signals", icon: "flashlight_on", tools: ["flash_dimmer", "morse_sos"], row: true },
  { id: "sound", title: "Hardware & sound", icon: "speaker", tools: ["water_eject"], row: true },
  { id: "wellbeing", title: "Wellbeing", icon: "self_improvement", tools: ["breathing"] },
  { id: "colors", title: "Colors", icon: "palette", tools: ["material_colors"] },
];

/** The native ad separates Light & signals from Hardware & sound (`AD_ANCHOR_CATEGORY_IDS`). */
const AD_AFTER = "light";

const section = (s, open) => ({ id, title, icon, tools, row }) => {
  const widgets = tools.map((tool) => LIVE_WIDGETS[tool](s, () => open(tool)));
  return html`
    ${toolSection({ icon, title, accent: sectionAccent(tools) }, row ? html`<div class="qt-live-row qt-live-row--${id}">${widgets}</div>` : widgets)}
    ${id === AD_AFTER && s.showAds ? nativeAdPreview() : nothing}`;
};

/** QuickToolsScreen.kt: tools that run on sensors, the torch and the speaker, so none needs a special permission. */
export default {
  id: "quick-tools",
  title: "Quick Tools",
  category: "tools",
  categoryLabel: "Quick Tools",
  tier: 1,
  palette: "google",
  description: "Live sensors and Quick Settings tiles that need no special permission.",
  defaults: { ...WORKSPACE_DEFAULTS, activeToolId: "none", moreApps: MORE_APPS },
  controls: [
    workspaceStates([["ready", "Ready"], ["loading", "Loading"], ["error", "Failed"], ["empty", "No tools"]]),
    toolStates([
      ["Water Eject", { activeToolId: "water_eject" }],
      ["Compass", { activeToolId: "compass" }],
      ["Bubble Level", { activeToolId: "bubble_level" }],
      ["Flash Dimmer", { activeToolId: "flash_dimmer" }],
      ["Flash Dimmer, Pixel 8 Pro (45 levels)", { activeToolId: "flash_dimmer", flashMaxLevel: 45, flashLevel: 30 }],
      ["Flash Dimmer, no dimming", { activeToolId: "flash_dimmer", flashMaxLevel: 1, flashLevel: 1 }],
      ["Flash Dimmer, no flashlight", { activeToolId: "flash_dimmer", flashMaxLevel: 0, flashOn: false }],
      ["Breathe: inhale", { activeToolId: "breathing" }],
      ["Breathe: exhale", { activeToolId: "breathing", breathPhase: "EXHALE", breathSeconds: 2, breathProgress: 0.6 }],
      ["Morse & SOS", { activeToolId: "morse_sos" }],
      ["Morse & SOS: empty message", { activeToolId: "morse_sos", morseText: "" }],
      ["Morse & SOS: wrong characters", { activeToolId: "morse_sos", morseText: "Hello!" }],
      ["Material Colors", { activeToolId: "material_colors" }],
      ["Material Colors, Android 11", { activeToolId: "material_colors", systemPalettes: false }],
    ]),
    { key: "compassHeading", label: "Heading", min: 0, max: 359, step: 1 },
    { key: "flashOn", label: "Flashlight on", type: "toggle" },
  ],
  render: (s) =>
    workspace(s, {
      tab: "quick-tools",
      waits: true,
      overview: (open) => html`
        ${s.phase === "empty" ? emptyCatalogue() : SECTIONS.map(section(s, open))}
        ${moreApps(s.moreApps)}`,
    }),
};
