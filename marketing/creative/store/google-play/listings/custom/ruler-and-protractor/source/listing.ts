/**
 * What this listing changes in the default one: the screens and the shapes. The phones, the devices, the captions'
 * places, the shapes' places and the amber colours stay the default listing's.
 */
export const screens: Record<string, [string, Record<string, unknown>]> = {
  ruler: ["numbers", { activeSheet: "ruler" }],
  protractor: ["numbers", { activeSheet: "protractor", protractorAngle: 45 }],
  calibrate: ["numbers", { activeSheet: "ruler", rulerAdvanced: true }],
  inches: ["numbers", { activeSheet: "unit_converter", converterCategory: "Length", converterFrom: "Inch", converterTo: "Centimetre", converterInput: "5" }],
  "right-angle": ["numbers", { activeSheet: "protractor", protractorAngle: 90 }],
  level: ["quick-tools", { activeToolId: "bubble_level" }],
};

/** Corners and arcs, like set squares and protractors. */
export const shapes: Record<string, string> = {
  sunny: "semicircle",
  flower: "slanted",
  "8-leaf-clover": "arch",
  "soft-burst": "pentagon",
  "16-sided-cookie": "semicircle",
  heart: "triangle",
  "very-rounded-triangle": "triangle",
  gem: "diamond",
  "4-leaf-clover": "square",
};

export const turns: Record<string, (degrees: number) => number> = {};

export const feature: [string, string] = ["ruler", "protractor"];
