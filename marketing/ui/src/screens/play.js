import { html, nothing } from "lit";
import { nativeAdPreview } from "../kit/native-ad.js";
import { PLAY_WIDGETS } from "../kit/play-widgets.js";
import { WORKSPACE_DEFAULTS, toolSection, toolStates, workspace, workspaceStates } from "../kit/workspace.js";

const UNDER_THE_WHEEL = ["random_number", "coin_flip", "dice_roll"];

/** PlayScreen.kt: the Decision Wheel, random numbers, dice, coin flips and the bell. */
export default {
  id: "play",
  title: "Play & Decide",
  category: "play",
  categoryLabel: "Play & Decide",
  tier: 1,
  palette: "google",
  description: "A decision wheel, random numbers, dice, coin flips and a shake-to-ring bell.",
  defaults: { ...WORKSPACE_DEFAULTS, activeToolId: "none" },
  controls: [
    workspaceStates([["ready", "Ready"]]),
    toolStates([
      ["Decision Wheel", { activeToolId: "decision_wheel" }],
      ["Decision Wheel: a pick", { activeToolId: "decision_wheel", wheelWinner: "Option 2" }],
      ["Decision Wheel: one choice", { activeToolId: "decision_wheel", wheelText: "Option 1" }],
      ["Random Number", { activeToolId: "random_number" }],
      ["Random Number: wrong range", { activeToolId: "random_number", randomMin: "9", randomMax: "1" }],
      ["Coin Flip", { activeToolId: "coin_flip" }],
      ["Dice Roll", { activeToolId: "dice_roll" }],
      ["Bell", { activeToolId: "bell" }],
      ["Bell: ringing (silent)", { activeToolId: "bell", bellCapture: true }],
      ["Bell: no motion sensor", { activeToolId: "bell", bellMotionAvailable: false }],
      ["Bell: no audio", { activeToolId: "bell", bellAudioFailed: true }],
    ]),
    { key: "bellShake", label: "Simulate shake", type: "toggle" },
  ],
  render(s) {
    // A shake rings the open bell and nothing else.
    if (s.bellShake && s.activeToolId !== "bell" && s.set) queueMicrotask(() => s.set({ bellShake: false }));
    return workspace(s, {
      tab: "play",
      tools: ["decision_wheel", "random_number", "coin_flip", "dice_roll", "bell"],
      overview: (open) => {
        const widget = (id) => PLAY_WIDGETS[id](s, () => open(id));
        return html`
          ${toolSection({ icon: "casino", title: "Chance" }, html`
            <div class="play-chance-group">
              ${widget("decision_wheel")}
              <div class="qt-live-row qt-live-row--chance">${UNDER_THE_WHEEL.map(widget)}</div>
            </div>`)}
          ${s.showAds ? nativeAdPreview() : nothing}
          ${toolSection({ icon: "toys", title: "Toys" }, widget("bell"))}`;
      },
    });
  },
};
