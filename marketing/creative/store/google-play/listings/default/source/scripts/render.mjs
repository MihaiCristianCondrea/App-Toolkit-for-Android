// Renders this listing's Google Play graphics with Remotion, from one source into every language: each
// strings/<locale>.json becomes ../listing/<locale>/graphics/ (phone, tablet, foldable and desktop screenshots,
// feature graphic, icon) and ../listing/<locale>/alt-text.txt. Review strips go to output/ (not committed).
// Wear OS screenshots, in an app that has them, are not rendered here: they stay in graphics/wear-os-screenshots/ and only get their alt text.
// A custom listing that shares this source renders with --listing=<id>: its strings come from ../../custom/<id>/source/ and its
// images go to ../../custom/<id>/listing/. Its icon and TV banner are the default listing's.
// Usage: npm run render [-- locale ...] [--listing=<id>] [--shot=N] [--only=tablet,foldable]. REMOTION_BROWSER (or CHROME_PATH) picks Chrome.
import { bundle } from "@remotion/bundler";
import { openBrowser, renderStill, selectComposition } from "@remotion/renderer";
import { execFileSync } from "node:child_process";
import { existsSync } from "node:fs";
import { mkdir, readFile, readdir, rm, writeFile } from "node:fs/promises";
import path from "node:path";
import { fileURLToPath } from "node:url";

const root = fileURLToPath(new URL("../", import.meta.url));
const args = process.argv.slice(2);
const id = args.find((a) => a.startsWith("--listing="))?.slice("--listing=".length) ?? "default";
const home = id === "default" ? root : path.resolve(root, "../../custom", id, "source");
const listing = path.resolve(home, "..", "listing");
const output = path.join(root, "output", ...(id === "default" ? [] : [id]));
const shotArg = args.find((a) => a.startsWith("--shot="));
const onlyShot = shotArg ? Number(shotArg.split("=")[1]) : null;
const onlyArg = args.find((a) => a.startsWith("--only="));
const ALL_GROUPS = ["phone", "tablet", "foldable", "desktop", "feature", "icon", "tv"];
// The Android TV banner goes into the app, not the listing, so only --only=banner (npm run banner) renders it. xhdpi is 1x.
const APP_RES = ["app", "sample/app"].map((app) => path.resolve(root, "../../../../../../..", app, "src/main/res")).find((dir) => existsSync(dir));
const BANNERS = [["mdpi", 0.5], ["hdpi", 0.75], ["xhdpi", 1], ["xxhdpi", 1.5], ["xxxhdpi", 2]];
const groups = new Set(onlyArg ? onlyArg.slice("--only=".length).split(",").map((g) => g.trim()).filter(Boolean) : ALL_GROUPS.filter((g) => id === "default" || !["icon", "tv"].includes(g)));
for (const g of groups) if (![...ALL_GROUPS, "banner"].includes(g)) throw new Error(`Unknown --only group "${g}"`);
const wanted = args.filter((a) => !a.startsWith("--"));
const locales = (await readdir(path.join(home, "strings"))).filter((f) => f.endsWith(".json")).map((f) => f.slice(0, -5))
  .filter((l) => !wanted.length || wanted.includes(l));
const browserExecutable = process.env.REMOTION_BROWSER ?? process.env.CHROME_PATH ?? undefined;
const chromiumOptions = { gl: "angle" };
const envVariables = { REMOTION_LISTING: id };

const serveUrl = await bundle({ entryPoint: path.join(root, "src/index.ts"), publicDir: path.join(root, "public") });
const browser = await openBrowser("chrome", { browserExecutable, chromiumOptions });
const still = async (id, inputProps, file, scale = 1) => {
  const composition = await selectComposition({ serveUrl, id, inputProps, puppeteerInstance: browser, browserExecutable, chromiumOptions, envVariables });
  await mkdir(path.dirname(file), { recursive: true });
  await renderStill({
    composition,
    serveUrl,
    inputProps,
    output: file,
    scale,
    puppeteerInstance: browser,
    browserExecutable,
    chromiumOptions,
    envVariables,
    imageFormat: "png",
    timeoutInMilliseconds: 120000,
  });
};

const flattenPngs = (rgbFiles, rgbaFiles = [], thirds = []) => {
  execFileSync(process.platform === "win32" ? "python" : "python3", [
    "-c",
    [
      "import json, os, sys, time",
      "from PIL import Image",
      "def save(path, mode):",
      "    with Image.open(path) as im:",
      "        im.load()",
      "        out = im.convert(mode)",
      "        if path in thirds: out = out.resize((im.width // 3, im.height // 3), Image.LANCZOS)",
      "    tmp = path + '.tmp.png'",
      "    out.save(tmp, optimize=True)",
      "    for attempt in range(5):",
      "        try:",
      "            os.replace(tmp, path)",
      "            break",
      "        except OSError:",
      "            if attempt == 4: raise",
      "            time.sleep(0.2)",
      "rgb, rgba, thirds = (json.loads(a) for a in sys.argv[1:4])",
      "for p in rgb: save(p, 'RGB')",
      "for p in rgba: save(p, 'RGBA')",
    ].join("\n"),
    JSON.stringify(rgbFiles),
    JSON.stringify(rgbaFiles),
    JSON.stringify(thirds),
  ]);
};

try {
  await mkdir(output, { recursive: true });
  if (groups.has("banner")) {
    const files = BANNERS.map(([density]) => path.join(APP_RES, `drawable-${density}`, "tv_banner.png"));
    for (const [i, [, scale]] of BANNERS.entries()) await still("TvBanner", {}, files[i], scale);
    flattenPngs(files);
    console.log(`rendered tv_banner.png for ${BANNERS.map(([d]) => d).join(", ")}`);
    groups.delete("banner");
    if (!groups.size) locales.length = 0;
  }
  for (const locale of locales) {
    const strings = JSON.parse(await readFile(path.join(home, "strings", `${locale}.json`), "utf8"));
    const out = path.join(listing, locale, "graphics");
    await mkdir(out, { recursive: true });

    if (onlyShot !== null) {
      const s = strings.screenshots[onlyShot];
      if (!s) throw new Error(`Unknown --shot=${onlyShot}`);
      const file = path.join(out, "phone-screenshots", `${onlyShot + 1}-${s.id}.png`);
      await still("PhoneShot", { locale, index: onlyShot }, file);
      flattenPngs([file]);
      console.log(`${locale}: rendered phone-screenshots/${onlyShot + 1}-${s.id}.png`);
      continue;
    }

    const renderedDirs = [
      ["phone", "phone-screenshots"],
      ["tablet", "tablet-screenshots"],
      ["foldable", "foldable-screenshots"],
      ["desktop", "desktop-screenshots"],
      ["feature", "feature-graphic"],
      ["icon", "icon"],
      ["tv", "tv-banner"],
    ].filter(([g]) => groups.has(g)).map(([, d]) => d);
    const flatten = [];
    const shrink = [];
    const rgbaFiles = [];

    if (groups.has("phone")) {
      // Phone: 1080 x 1920 each, cut from the panorama. PhoneShot fails the render if a caption covers over 20%.
      for (const [i, s] of strings.screenshots.entries()) {
        const file = path.join(out, "phone-screenshots", `${i + 1}-${s.id}.png`);
        await still("PhoneShot", { locale, index: i }, file);
        flatten.push(file);
      }
      await still("PhonePanorama", { locale }, path.join(output, `panorama-${locale}.png`), 0.5);
    }

    // Tablet and desktop: 1920 x 1080 laid out, rendered at 2x (3840 x 2160).
    for (const [kind, list, id] of [["tablet", strings.tabletScreenshots, "Tablet"], ["desktop", strings.desktopScreenshots, "Desktop"]]) {
      if (!groups.has(kind)) continue;
      for (const [i, s] of list.entries()) {
        const file = path.join(out, `${kind}-screenshots`, `${i + 1}-${s.id}.png`);
        await still(`${id}Shot`, { locale, kind, index: i }, file, 2);
        flatten.push(file);
      }
    }

    if (groups.has("foldable")) {
      const foldableStillFor = {
        "4:3": ["FoldableShot4x3", 2],
        "1:1": ["FoldableShot1x1", 2],
        "10:16": ["FoldableShot10x16", 1],
      };
      for (const [i, s] of strings.foldableScreenshots.entries()) {
        const spec = foldableStillFor[s.aspect];
        if (!spec) throw new Error(`Unknown foldable aspect "${s.aspect}"`);
        const [compId, scale] = spec;
        const file = path.join(out, "foldable-screenshots", `${i + 1}-${s.id}.png`);
        await still(compId, { locale, index: i }, file, scale);
        flatten.push(file);
      }
    }

    if (groups.has("feature")) {
      const feature = path.join(out, "feature-graphic", "feature-graphic.png");
      // Drawn at 3x and scaled down, so the small text on the phones stays sharp at 1024 x 500.
      await still("FeatureGraphic", { locale }, feature, 3);
      shrink.push(feature);
      flatten.push(feature);
      // As Play crops it to 16:9 in search results, for review.
      await still("FeatureCrop", { locale }, path.join(output, `feature-graphic-16x9-${locale}.png`));
    }
    if (groups.has("icon")) {
      const icon = path.join(out, "icon", "icon.png");
      await still("Icon", {}, icon);
      rgbaFiles.push(icon);
    }

    if (groups.has("tv")) {
      // Play's own copy of the banner, 1280 x 720, required for an app on Android TV.
      const banner = path.join(out, "tv-banner", "tv-banner.png");
      await still("TvBanner", {}, banner, 4);
      flatten.push(banner);
    }

    if (flatten.length || rgbaFiles.length) flattenPngs(flatten, rgbaFiles, shrink);
    // Only after every image rendered: drop the images a renamed or removed screenshot left behind.
    const written = new Set([...flatten, ...rgbaFiles].map((f) => path.resolve(f)));
    for (const dir of renderedDirs) {
      for (const file of await readdir(path.join(out, dir))) {
        const full = path.resolve(out, dir, file);
        if (file.endsWith(".png") && !written.has(full)) await rm(full);
      }
    }
    // One line per screenshot: its path under graphics/, a tab, its alt text (Play allows 140 characters).
    const alt = [
      ["phone", strings.screenshots],
      ["tablet", strings.tabletScreenshots],
      ["foldable", strings.foldableScreenshots],
      ["desktop", strings.desktopScreenshots],
    ]
      .flatMap(([kind, list]) => list.map((s, i) => `${kind}-screenshots/${i + 1}-${s.id}.png\t${s.alt}`))
      .concat((strings.wearScreenshots ?? []).map((s) => `wear-os-screenshots/${s.file}\t${s.alt}`));
    await writeFile(path.join(listing, locale, "alt-text.txt"), alt.join("\n") + "\n");
    console.log(
      `${locale}: rendered [${[...groups].join(", ")}] (` +
      `${strings.screenshots.length} phone, ${strings.tabletScreenshots.length} tablet, ` +
      `${strings.foldableScreenshots.length} foldable, ${strings.desktopScreenshots.length} desktop).`,
    );
  }
} finally {
  await browser.close({ silent: true });
}
