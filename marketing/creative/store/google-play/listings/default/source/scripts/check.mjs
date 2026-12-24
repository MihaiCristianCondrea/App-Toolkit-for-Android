// The layout checks without a browser: shapes cut, covered or on a title, phones that stand alike, the feature graphic's 16:9 crop.
import { readFileSync } from "node:fs";
import { BANNER, FEATURE, PIECES, SHAPE_SET } from "../src/look.ts";
import { featureProblems, foldableProblems, phoneProblems, wideProblems } from "../src/layout.ts";

const { screenshots, tabletScreenshots, foldableScreenshots, desktopScreenshots } = JSON.parse(readFileSync(new URL("../strings/en-US.json", import.meta.url), "utf8"));
const shapes = JSON.parse(readFileSync(new URL("../out/shapes.json", import.meta.url), "utf8"));
const used = [...PIECES, ...FEATURE.pieces, ...BANNER].map((p) => p.shape).concat(SHAPE_SET.backdrops, SHAPE_SET.accents);
const found = [
  ...[...new Set(used)].filter((n) => !shapes[n]).map((n) => `no shape "${n}" in marketing/assets/shapes`),
  ...phoneProblems(screenshots.length).map((p) => `phones: ${p}`),
  ...tabletScreenshots.flatMap((_, i) => wideProblems("tablet", i).map((p) => `tablet ${i + 1}: ${p}`)),
  ...foldableScreenshots.flatMap((s, i) => foldableProblems(s.aspect, i).map((p) => `foldable ${i + 1}: ${p}`)),
  ...desktopScreenshots.flatMap((_, i) => wideProblems("desktop", i).map((p) => `desktop ${i + 1}: ${p}`)),
  ...featureProblems().map((p) => `feature graphic: ${p}`),
];
console.log(found.length ? found.join("\n") : "Layout checks passed.");
process.exitCode = found.length ? 1 : 0;
