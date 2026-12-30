import { html, nothing } from "lit";
import { sectionAccent } from "../config/catalog.js";
import { MEASURE_WIDGETS } from "../kit/measure-widgets.js";
import { nativeAdPreview } from "../kit/native-ad.js";
import { WORKSPACE_DEFAULTS, toolSection, toolStates, workspace, workspaceStates } from "../kit/workspace.js";

const SECTIONS = [
  { title: "Length & angle", icon: "square_foot", tools: ["ruler", "protractor"], group: "bento-row-2" },
  { title: "Convert & split", icon: "swap_horiz", tools: ["unit_converter", "bill_splitter"], group: "bento-row-2", ad: true },
  { title: "Count & time", icon: "timer", tools: ["counter", "digit_counter", "reaction_test"], group: "bento-stack" },
];

const section = (s, open) => ({ title, icon, tools, group, ad }) => html`
  ${toolSection(
    { icon, title, accent: sectionAccent(tools) },
    html`<div class=${group}>${tools.map((tool) => MEASURE_WIDGETS[tool](s, () => open(tool)))}</div>`,
  )}
  ${ad && s.showAds ? nativeAdPreview() : nothing}`;

/** The Measure tab (route id `numbers`, MeasureScreen.kt): length and angle, conversion and splitting, counting and timing. */
export default {
  id: "numbers",
  title: "Measure",
  category: "numbers",
  categoryLabel: "Measure",
  tier: 1,
  palette: "google",
  description: "Ruler, protractor, converter, bill splitter, counter, digit counter, reaction test.",
  defaults: { ...WORKSPACE_DEFAULTS, activeSheet: "none" },
  controls: [
    workspaceStates([["ready", "Ready"]]),
    toolStates([
      ["Ruler", { activeSheet: "ruler" }],
      ["Ruler, synced", { activeSheet: "ruler", rulerSynced: true }],
      ["Ruler, advanced", { activeSheet: "ruler", rulerAdvanced: true }],
      ["Ruler, calibration not saved", { activeSheet: "ruler", rulerAdvanced: true, rulerSaveFailed: true }],
      ["Protractor", { activeSheet: "protractor", protractorAngle: 60 }],
      ["Unit Converter", { activeSheet: "unit_converter", converterCategory: "Temperature", converterInput: "22" }],
      ["Unit Converter, wrong value", { activeSheet: "unit_converter", converterInput: "2,2,2" }],
      ["Bill splitter", { activeSheet: "bill_splitter" }],
      ["Counter", { activeSheet: "counter", counterValue: 24 }],
      ["Digit Counter", { activeSheet: "digit_counter" }],
      ["Digit Counter, empty", { activeSheet: "digit_counter", digitText: "" }],
      ["Digit Counter, text", { activeSheet: "digit_counter", digitText: "Flight RO 381 leaves at 07:45 from gate 12, and lands at 09:10." }],
      ["Reaction Test", { activeSheet: "reaction_test" }],
      ["Reaction Test: waiting", { activeSheet: "reaction_test", reactionPhase: "waiting" }],
      ["Reaction Test: tap now", { activeSheet: "reaction_test", reactionPhase: "signal" }],
      ["Reaction Test: too early", { activeSheet: "reaction_test", reactionPhase: "early" }],
      ["Reaction Test: result", { activeSheet: "reaction_test", reactionPhase: "result" }],
    ]),
    { key: "counterValue", label: "Counter", min: 0, max: 99, step: 1 },
  ],
  render: (s) =>
    workspace(s, {
      tab: "numbers",
      tools: SECTIONS.flatMap(({ tools }) => tools),
      openKey: "activeSheet",
      className: "measure-overview",
      overview: (open) => SECTIONS.map(section(s, open)),
    }),
};
