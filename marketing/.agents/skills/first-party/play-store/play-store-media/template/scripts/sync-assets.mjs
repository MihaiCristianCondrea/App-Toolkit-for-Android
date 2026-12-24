// Copies the UI kit's public assets (fonts, logos, shapes, Material Next's device frames) plus custom listing device frames
// into public/, where Remotion's staticFile() serves them, and bundles the kit's screens into out/kit/. Run `npm install && npm run assets` in marketing/ui first.
import { cpSync, existsSync, mkdirSync, readFileSync, readdirSync, writeFileSync } from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const src = fileURLToPath(new URL("../../../../../../../ui/public/", import.meta.url));
const dest = fileURLToPath(new URL("../public/", import.meta.url));
if (!existsSync(`${src}material-next/device-frames`)) {
  console.error("marketing/ui/public is not ready. Run `npm install && npm run assets` in marketing/ui.");
  process.exit(1);
}
cpSync(src, dest, { recursive: true });
console.log("synced marketing/ui/public -> public/");

const framesHome = fileURLToPath(new URL("../../../../../../../assets/device-frames/", import.meta.url));
const framesRoot = [path.join(framesHome, "phone-frames/devices"), framesHome].find((dir) => existsSync(path.join(dir, "pixel_tablet")));
const customFrames = [
  ["pixel_tablet", "pixel_tablet"],
  ["pixel_9_pro_fold/closed", "pixel_9_pro_fold_closed"],
];
for (const [relSrc, relDest] of customFrames) {
  const fromDir = path.join(framesRoot, relSrc);
  const toDir = path.join(dest, "device-frames", relDest);
  mkdirSync(toDir, { recursive: true });
  for (const file of ["back.webp", "mask.webp"]) {
    const fromFile = path.join(fromDir, file);
    if (!existsSync(fromFile)) {
      console.error(`Missing custom device frame asset: ${fromFile}`);
      process.exit(1);
    }
    cpSync(fromFile, path.join(toDir, file));
  }
}
console.log("synced custom device frames -> public/device-frames/");

// marketing/assets/shapes as { name: { viewBox, evenodd, body } }, names in lower case with dashes, without the files' own colours, so src/Shape.tsx draws any of them.
const shapesDir = fileURLToPath(new URL("../../../../../../../assets/shapes/", import.meta.url));
const outDir = fileURLToPath(new URL("../out/", import.meta.url));
const shapes = Object.fromEntries(readdirSync(shapesDir).filter((f) => f.endsWith(".svg")).map((f) => {
  const svg = readFileSync(path.join(shapesDir, f), "utf8");
  const body = svg.replace(/^[\s\S]*?<svg[^>]*>/, "").replace(/<\/svg>[\s\S]*$/, "").replace(/<(title|desc|style)[\s\S]*?<\/\1>/g, "").replace(/\s(fill|class|style)="(?!none)[^"]*"/g, "").trim();
  return [f.slice(0, -4).toLowerCase().replaceAll(" ", "-"), { viewBox: svg.match(/viewBox="([^"]+)"/)[1], evenodd: /fill-rule:\s*evenodd|fill-rule="evenodd"/.test(svg), body }];
}));
mkdirSync(outDir, { recursive: true });
writeFileSync(path.join(outDir, "shapes.json"), JSON.stringify(shapes));
console.log(`synced ${Object.keys(shapes).length} shapes -> out/shapes.json`);

// A kit whose screens need Vite (`?raw` imports) has its own bundler; src/kit.ts imports what it writes.
const bundler = new URL("../../../../../../../ui/scripts/build-embed.mjs", import.meta.url);
if (existsSync(bundler)) await (await import(bundler)).buildEmbed(fileURLToPath(new URL("../out/kit/", import.meta.url)));
