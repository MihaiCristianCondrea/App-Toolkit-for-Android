import { GREEN } from "../../../default/source/src/palettes.ts";

/** The converter with `value` typed in `from` and the answer in `to`. */
const converter = (category: string, from: string, to: string, value: string): [string, Record<string, unknown>] => [
  "numbers",
  { activeSheet: "unit_converter", converterCategory: category, converterFrom: from, converterTo: to, converterInput: value },
];

/**
 * What this listing changes in the default one: the screens, the shapes and the colours. The phones, the devices, the
 * captions' places and the shapes' places stay the default listing's.
 */
export const screens: Record<string, [string, Record<string, unknown>]> = {
  length: converter("Length", "Metre", "Centimetre", "1"),
  temperature: converter("Temperature", "Celsius", "Fahrenheit", "20"),
  mass: converter("Mass", "Pound", "Kilogram", "10"),
  /** Both scales in sync, so the centimetres and the inches say the same length. The line stays clear of the numbers on every device. */
  ruler: ["numbers", { activeSheet: "ruler", rulerSynced: true, rulerMarker: 0.445 }],
  protractor: ["numbers", { activeSheet: "protractor", protractorAngle: 45 }],
  miles: converter("Length", "Mile", "Kilometre", "5"),
};

/** Shapes with sides to count, and arrows that go both ways. */
export const shapes: Record<string, string> = {
  sunny: "6-sided-cookie",
  flower: "4-sided-cookie",
  "8-leaf-clover": "hexagon",
  "soft-burst": "7-sided-cookie",
  "16-sided-cookie": "4-sided-cookie",
  heart: "arrow",
  "very-rounded-triangle": "arrow",
  gem: "hexagon",
  "4-leaf-clover": "square",
};

/** One arrow points up and the next one down. */
export const turns: Record<string, (degrees: number) => number> = { arrow: (degrees) => (degrees < 0 ? 0 : 180) };

/** The first and the third phone, a little higher, so the whole answer is in the picture. */
export const lifts: Record<number, number> = { 0: 45, 2: 45 };

export const theme = GREEN;

export const feature: [string, string] = ["length", "temperature"];
