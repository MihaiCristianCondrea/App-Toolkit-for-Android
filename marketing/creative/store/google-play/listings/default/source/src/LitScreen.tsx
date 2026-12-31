import React, { useLayoutEffect, useRef } from "react";
import { cancelRender, continueRender, delayRender, staticFile } from "remotion";
import { mount, setup } from "./kit";
import { THEME, type Theme } from "./theme";

export type PixelFinish = "obsidian" | "porcelain" | "hazel" | "rose-quartz";

export type WindowSpec = {
  width: number;
  height: number;
  system: "phone" | "desktop";
  device?: string;
};

type DeviceFrameElement = HTMLElement & {
  device?: string;
  yaw: number;
  pitch: number;
  perspective: number;
  finish: string;
  painted?: Promise<unknown>;
  paint?: () => void;
  stopMoving?: () => void;
  updateComplete?: Promise<unknown>;
};

const FRAME_STYLE_CSS = `
  .body--drawn {
    background: #060709;
    box-shadow:
      inset 0 0 0 0.8px #2e333a,
      inset 0 0 0 5px #c5ccd4,
      inset 1.8px 1.8px 0 5px #eef2f6,
      inset -1.8px -1.8px 0 5px #7c838c,
      inset 0 0 0 6.2px #181b20 !important;
  }
  .camera {
    background: radial-gradient(circle at 36% 34%, #3c4d66 0%, #17202e 28%, #05070a 62%, #1d232d 86%, #060709 100%) !important;
    box-shadow:
      inset 0 0 0 1.8px rgba(185, 200, 220, 0.24),
      0 0 0 2.5px #0a0b0e !important;
  }
`;

const injectFrameStyle = (frameEl: DeviceFrameElement) => {
  const root = frameEl.shadowRoot;
  if (!root || frameEl.device !== "pixel_9_pro_xl" || root.querySelector("style[data-sc-frame]")) return;
  const styleEl = document.createElement("style");
  styleEl.setAttribute("data-sc-frame", "");
  styleEl.textContent = FRAME_STYLE_CSS;
  root.appendChild(styleEl);
};

// One-time setup: the kit's fonts, Material Web and the asset base Remotion serves public/ from.
const assetBase = staticFile("fonts/GoogleSansFlex.ttf").replace("fonts/GoogleSansFlex.ttf", "");
export const ready = setup({ assetBase, marketingAssetBase: `${assetBase}material-next/`, palette: THEME.palette, theme: "light" })
  .then(() => document.fonts.ready);

/** Holds the still until the kit's fonts are loaded, for compositions that draw text of their own. */
export const useFonts = () => {
  useLayoutEffect(() => {
    const handle = delayRender("Loading fonts");
    ready.then(() => continueRender(handle), cancelRender);
  }, []);
};

/** `root` and every open shadow root under it. */
const rootsOf = (root: ParentNode): ParentNode[] =>
  [root, ...Array.from(root.querySelectorAll("*")).flatMap((el) => (el.shadowRoot ? rootsOf(el.shadowRoot) : []))];

/** Decodes every `<img>` under `root`, including inside open shadow roots (`mnw-device-frame` renders the 3D Pixel to an `<img>`). */
const decodeImages = (root: ParentNode) =>
  Promise.all(rootsOf(root).flatMap((r) => Array.from(r.querySelectorAll("img"))).map((img) => img.decode().catch(() => undefined)));

/**
 * Takes every entrance under `root` to its end. A sheet that still slides in would stand at another height in every
 * render, and Chrome leaves parts of the tablet's frame out behind a layer that moves.
 */
const finishEntrances = async (root: Element) => {
  await new Promise((resolve) => requestAnimationFrame(resolve));
  rootsOf(root)
    .flatMap((r) => (r instanceof ShadowRoot ? r.getAnimations() : (r as Element).getAnimations({ subtree: true })))
    .filter((a) => Number.isFinite(a.effect?.getComputedTiming().endTime))
    .forEach((a) => a.finish());
};

/**
 * A marketing/ui screen in a given state, in its device frame or bare, at a kit window ("phone", "fold", "desktop", or a custom WindowSpec).
 * Optional 3D `yaw` / `pitch` / `perspective` / `finish` orient the 3D Pixel 9 Pro XL chassis cleanly before holding still.
 */
export const LitScreen: React.FC<{
  id: string;
  state?: Record<string, unknown>;
  /** The palette and the mode the screen is drawn in. */
  theme: Theme;
  frame?: boolean;
  window?: string | WindowSpec;
  yaw?: number;
  pitch?: number;
  perspective?: number;
  finish?: PixelFinish;
  style?: React.CSSProperties;
}> = ({ id, state = {}, theme, frame = true, window = "phone", yaw = 0, pitch = 0, perspective, finish = "obsidian", style }) => {
  const ref = useRef<HTMLDivElement>(null);
  const key = JSON.stringify(state);
  const winKey = typeof window === "string" ? window : JSON.stringify(window);
  const { palette, dark } = theme;
  useLayoutEffect(() => {
    const handle = delayRender(`Rendering ${id}`);
    ref.current!.dataset.theme = dark ? "dark" : "light";
    const resolvedWindow = typeof window === "string" ? window : JSON.parse(winKey);
    ready
      // No-op navigation: a still never follows a tap. Screenshots never show ads.
      .then(() => mount(ref.current!, id, { go: () => {}, set: () => {}, ...JSON.parse(key) }, { frame, window: resolvedWindow as string, palette, showAds: false }))
      .then(async () => {
        const frameEl = ref.current?.querySelector("mnw-device-frame") as DeviceFrameElement | null;
        if (frameEl) {
          try {
            Object.defineProperty(globalThis, "devicePixelRatio", { value: 2, configurable: true });
          } catch {
            // Keep host DPR if non-configurable.
          }
          frameEl.finish = finish;
          if (perspective) frameEl.perspective = perspective;
          frameEl.yaw = yaw;
          frameEl.pitch = pitch;
          await frameEl.updateComplete;
          // Force an immediate full-resolution 3D paint rather than waiting the settle debounce.
          frameEl.stopMoving?.();
          frameEl.paint?.();
          await frameEl.painted;
          await frameEl.updateComplete;
          injectFrameStyle(frameEl);
        }
        await decodeImages(ref.current!);
        await finishEntrances(ref.current!);
      })
      .then(() => continueRender(handle), cancelRender);
  }, [id, key, palette, dark, frame, winKey, yaw, pitch, perspective, finish]);
  return <div ref={ref} style={style} />;
};
