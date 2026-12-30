import type { Theme } from "./theme.ts";

/** Themes for a custom listing or for one of its pictures, each on one of the palettes people can pick in the app. */
export const PURPLE: Theme = {
  palette: "purple", ground: "#F7EDFF", ink: "#2C0051", pill: "#8E2DE1", onPill: "#FFFFFF", shadow: "52, 0, 92",
  tones: { soft: "#E4C8FF", light: "#D3A6FF", bright: "#C084FC", vivid: "#A855F5", strong: "#9A40EB", deep: "#8E2DE1" },
};

/** Water: a pale sky ground and clear blues. */
export const BLUE: Theme = {
  palette: "blue", ground: "#E3ECFF", ink: "#001A41", pill: "#1661C8", onPill: "#FFFFFF", shadow: "0, 32, 84",
  tones: { soft: "#A9C6FF", light: "#86AEFF", bright: "#5E96FF", vivid: "#3F7FF0", strong: "#2A6EDC", deep: "#1661C8" },
};

/** A dinner table: warm coral on a pale peach ground. */
export const CORAL: Theme = {
  palette: "red", ground: "#FFEAE4", ink: "#410001", pill: "#BE2F25", onPill: "#FFFFFF", shadow: "88, 12, 6",
  tones: { soft: "#FFC4B8", light: "#FFA898", bright: "#FF8B78", vivid: "#F2705E", strong: "#D9453A", deep: "#BE2F25" },
};

export const GREEN: Theme = {
  palette: "green", ground: "#DCF7E3", ink: "#00210F", pill: "#00743F", onPill: "#FFFFFF", shadow: "0, 54, 30",
  tones: { soft: "#8ADFAE", light: "#5CCB8C", bright: "#2FBF71", vivid: "#25A862", strong: "#128C4F", deep: "#00743F" },
};
