import { CORAL } from "../../../default/source/src/palettes.ts";

/** A bill of `amount` in `currency` for `people`, with a tip of `tip` percent. */
const bill = (amount: string, currency: string, people: number, tip: number): [string, Record<string, unknown>] => [
  "numbers",
  { activeSheet: "bill_splitter", billAmount: amount, billCurrency: currency, splitPeople: people, billTipEnabled: true, tipPercent: tip },
];

/** The names on the wheel, at rest with the one who pays under the pointer. */
const NAMES = ["Ava", "Leo", "Mia", "Noah"];

/**
 * What this listing changes in the default one: the screens, the shapes and the colours. The phones, the devices, the
 * captions' places and the shapes' places stay the default listing's.
 */
export const screens: Record<string, [string, Record<string, unknown>]> = {
  dinner: bill("84.50", "USD", 3, 15),
  "choose-tip": bill("45.00", "USD", 2, 20),
  friends: bill("126.00", "GBP", 4, 10),
  currency: bill("4800", "JPY", 2, 10),
  total: bill("52.00", "EUR", 2, 10),
  "who-pays": ["play", { activeToolId: "decision_wheel", wheelText: NAMES.join("\n"), wheelWinner: "Leo", wheelRotation: 360 - 1.5 * (360 / NAMES.length) }],
};

/** Coins, plates and a slice, for a bill at the table. */
export const shapes: Record<string, string> = {
  sunny: "16-sided-cookie",
  flower: "circle",
  "8-leaf-clover": "8-sided-cookie",
  "soft-burst": "12-sided-cookie",
  "16-sided-cookie": "circle",
  square: "circle",
  "very-rounded-triangle": "fan",
  gem: "circle",
  "4-leaf-clover": "bun",
};

export const turns: Record<string, (degrees: number) => number> = {};

export const theme = CORAL;

export const feature: [string, string] = ["dinner", "friends"];
