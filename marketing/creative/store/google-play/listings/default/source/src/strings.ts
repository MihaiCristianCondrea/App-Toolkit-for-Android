import decisionWheelEnUS from "../../../custom/decision-wheel/source/strings/en-US.json";
import rulerAndProtractorEnUS from "../../../custom/ruler-and-protractor/source/strings/en-US.json";
import speakerWaterEjectEnUS from "../../../custom/speaker-water-eject/source/strings/en-US.json";
import tipAndBillSplitterEnUS from "../../../custom/tip-and-bill-splitter/source/strings/en-US.json";
import unitConverterEnUS from "../../../custom/unit-converter/source/strings/en-US.json";
import enUS from "../strings/en-US.json";
import { LISTING } from "./listing";

export type Strings = typeof enUS;
// One source for every listing and language: add strings/<locale>.json to the listing and list it here.
const ALL: Record<string, Record<string, Strings>> = {
  default: { "en-US": enUS },
  "decision-wheel": { "en-US": decisionWheelEnUS },
  "ruler-and-protractor": { "en-US": rulerAndProtractorEnUS },
  "speaker-water-eject": { "en-US": speakerWaterEjectEnUS },
  "tip-and-bill-splitter": { "en-US": tipAndBillSplitterEnUS },
  "unit-converter": { "en-US": unitConverterEnUS },
};
export const STRINGS = ALL[LISTING];
export const LOCALES = Object.keys(STRINGS);
