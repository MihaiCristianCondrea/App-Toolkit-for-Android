/** The shapes' colours, named by strength: a listing or a picture with another theme gives the same names other colours. */
export type Tone = "soft" | "light" | "bright" | "vivid" | "strong" | "deep";

/** How one picture is coloured: the app's palette on its device, in dark mode when `dark` is set, and the ground, the texts and the shapes around it. */
export type Theme = { palette: string; dark?: true; ground: string; ink: string; pill: string; onPill: string; shadow: string; tones: Record<Tone, string> };

/**
 * App Toolkit's own ambers, the toolbox's (marketing/assets/logos/icon.svg): a pale cream ground, a warm brown shadow under
 * the devices, and the "yellow" palette on the screens, the app's default.
 */
export const THEME: Theme = {
  palette: "yellow",
  ground: "#FFF6DD",
  ink: "#3A2600",
  pill: "#8F5700",
  onPill: "#FFF8E8",
  shadow: "70, 45, 0",
  tones: { soft: "#FDE08A", light: "#FFD861", bright: "#FFD03B", vivid: "#F6A800", strong: "#D98E00", deep: "#8F5700" },
};
export const FONT = "'Google Sans Flex', sans-serif";
