import decisionWheelEnUS from "../../../custom/decision-wheel/source/strings/en-US.json";
import enUS from "../strings/en-US.json";
import { LISTING } from "./listing";

export type Strings = typeof enUS;
// One source for every listing and language: add strings/<locale>.json to the listing and list it here.
const ALL: Record<string, Record<string, Strings>> = {
  default: { "en-US": enUS },
  "decision-wheel": { "en-US": decisionWheelEnUS },
};
export const STRINGS = ALL[LISTING];
export const LOCALES = Object.keys(STRINGS);
