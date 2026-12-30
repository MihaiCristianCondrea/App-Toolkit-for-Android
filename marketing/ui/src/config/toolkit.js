import {defineToolkit} from "material-next-web-components/toolkit.js";
import {CHANGELOG, QUESTIONS} from "./android-content.js";
import {IDENTITY} from "./identity.js";

/** The App Toolkit release the sample is built with, as Settings > About and the specification page show it. */
export const TOOLKIT_VERSION = "3.0.0-rc5";

/**
 * What App Toolkit gives the sample besides its own tools: onboarding, settings, help, support and the changelog.
 * The questions and the changelog come from the app (`npm run content`).
 */
export const TOOLKIT = defineToolkit({
  app: () => IDENTITY.app,
  fullName: "App Toolkit for Android",
  version: "26.12.05",
  // release.properties: product family 1, target SDK 37, then the version name.
  versionCode: 137261205,
  toolkitVersion: TOOLKIT_VERSION,
  palettes: {
    // AppModule.kt binds the yellow palette.
    defaultPalette: "yellow",
    wallpaperPalette: "android",
    shipped: ["monochrome", "blue", "purple", "android", "green", "red", "orange", "yellow", "rose", "christmas", "halloween", "skin"],
  },
  changelog: CHANGELOG,
  questions: QUESTIONS,
  // The merged manifest: App Toolkit's integrations and the tiles module.
  permissions: [
    {title: "Normal", rows: ["ACCESS_NETWORK_STATE", "AD_ID", "BILLING", "CHECK_LICENSE", "FOREGROUND_SERVICE", "INTERNET", "WAKE_LOCK"]},
    {title: "Runtime", rows: ["POST_NOTIFICATIONS"]},
  ],
  // AppOnboardingPagesDataSource.
  onboarding: [
    {name: "Welcome", icon: "handyman", title: "Welcome to App Toolkit", text: "Everyday tools, sensors, and decision helpers, all in one place."},
    "style",
    {name: "Quick Settings", icon: "widgets", title: "Quick Settings in one tap", text: "Add tools to Android Quick Settings to flip a coin, adjust your flashlight, or count items without opening the app."},
    "diagnostics",
    "ready",
  ],
});
