import { PURPLE } from "../../../default/source/src/palettes.ts";

/** The wheel at rest with its pick under the pointer, as a spin leaves it. */
const settled = (choices: string[], pick: string): [string, Record<string, unknown>] => [
  "play",
  { activeToolId: "decision_wheel", wheelText: choices.join("\n"), wheelWinner: pick, wheelRotation: 360 - (choices.indexOf(pick) + 0.5) * (360 / choices.length) },
];

/**
 * What this listing changes in the default one: the screens, the colours and the confetti. The phones, the
 * devices, the captions' places and the shapes' places stay the default listing's.
 */
export const screens: Record<string, [string, Record<string, unknown>]> = {
  wheel: settled(["Pizza", "Pasta", "Sushi", "Salad"], "Pasta"),
  names: settled(["Ava", "Leo", "Mia", "Noah"], "Mia"),
  activities: settled(["Walk", "Read", "Cook", "Draw", "Music", "Rest"], "Music"),
  coin: ["play", { activeToolId: "coin_flip", coinSide: "Tails" }],
  number: ["play", { activeToolId: "random_number", randomMin: "1", randomMax: "100", randomResult: "37" }],
  dice: ["play", { activeToolId: "dice_roll", diceResult: 5 }],
};

/** Empty: the shapes and their turns are the default listing's. */
export const shapes: Record<string, string> = {};

export const turns: Record<string, (degrees: number) => number> = {};

export const theme = PURPLE;

export const feature: [string, string] = ["wheel", "play"];

export const confetti = ["#C084FC", "#FF9BB8", "#FFCF4D", "#7FD6A8"];
