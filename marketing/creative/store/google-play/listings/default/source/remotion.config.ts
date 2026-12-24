import { Config } from "@remotion/cli/config";

// Stills are PNG so text and edges stay sharp; scripts/render.mjs flattens the ones Play wants without alpha.
Config.setStillImageFormat("png");
Config.setOverwriteOutput(true);
// ANGLE enables Three.js WebGL so <mnw-device-frame> renders its 3D Pixel 9 Pro XL chassis in headless Chromium.
Config.setChromiumOpenGlRenderer("angle");
