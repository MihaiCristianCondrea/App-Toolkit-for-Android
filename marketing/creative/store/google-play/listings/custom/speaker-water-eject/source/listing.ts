import { BLUE } from "../../../default/source/src/palettes.ts";

/**
 * What this listing changes in the default one: the screens, the shapes and the colours. The phones, the devices, the
 * captions' places and the shapes' places stay the default listing's.
 */
export const screens: Record<string, [string, Record<string, unknown>]> = {
  "water-running": ["quick-tools", { activeToolId: "water_eject", waterRunning: true, waterSeconds: 20 }],
  "water-stop": ["quick-tools", { activeToolId: "water_eject", waterRunning: true, waterSeconds: 8 }],
  level: ["quick-tools", { activeToolId: "bubble_level" }],
  flashlight: ["quick-tools", { activeToolId: "flash_dimmer" }],
  compass: ["quick-tools", { activeToolId: "compass" }],
};

/** Round shapes, like drops and ripples. */
export const shapes: Record<string, string> = {
  sunny: "12-sided-cookie",
  flower: "circle",
  "8-leaf-clover": "puffy",
  "soft-burst": "9-sided-cookie",
  "16-sided-cookie": "circle",
  heart: "circle",
  square: "oval",
  "very-rounded-triangle": "circle",
  gem: "circle",
  "4-leaf-clover": "oval",
  triangle: "circle",
};

export const turns: Record<string, (degrees: number) => number> = {};

/** The second phone, a little higher, so the countdown is whole. */
export const lifts: Record<number, number> = { 1: 45 };

export const theme = BLUE;

export const feature: [string, string] = ["water-eject", "water-running"];
