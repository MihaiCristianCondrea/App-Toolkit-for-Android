// The layout checks without a browser: shapes cut, covered or on a title, phones that stand alike, the feature graphic's 16:9 crop.
// Usage: node scripts/check.mjs [--listing=<id>]. Without an id it checks the default listing and every custom one.
import { spawnSync } from "node:child_process";
import { existsSync, readFileSync, readdirSync } from "node:fs";
import { fileURLToPath } from "node:url";

const asked = process.argv.find((a) => a.startsWith("--listing="))?.slice("--listing=".length);
if (!asked) {
  const custom = new URL("../../../custom/", import.meta.url);
  const ids = ["default", ...readdirSync(custom).filter((d) => existsSync(new URL(`${d}/source/listing.ts`, custom)))];
  const failed = ids.filter((d) => spawnSync(process.execPath, [fileURLToPath(import.meta.url), `--listing=${d}`], { stdio: "inherit" }).status !== 0);
  process.exit(failed.length ? 1 : 0);
}
const id = asked;
process.env.REMOTION_LISTING = id;
const { BANNER, FEATURE, PIECES, SHAPE_SET } = await import("../src/look.ts");
const { featureProblems, foldableProblems, phoneProblems, wideProblems } = await import("../src/layout.ts");

const strings = id === "default" ? "../strings/en-US.json" : `../../../custom/${id}/source/strings/en-US.json`;
const { screenshots, tabletScreenshots, foldableScreenshots, desktopScreenshots } = JSON.parse(readFileSync(new URL(strings, import.meta.url), "utf8"));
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
console.log(found.length ? found.join("\n") : `Layout checks passed: ${id}.`);
process.exitCode = found.length ? 1 : 0;
