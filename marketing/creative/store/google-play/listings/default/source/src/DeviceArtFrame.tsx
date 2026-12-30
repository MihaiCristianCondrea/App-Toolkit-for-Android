import React from "react";
import { Img, staticFile } from "remotion";
import { LitScreen, type WindowSpec } from "./LitScreen";
import type { Theme } from "./theme";

export type DeviceArtPreset = {
  back: string;
  mask: string;
  window: WindowSpec;
  frameWidth: number;
  frameHeight: number;
  screenLeft: number;
  screenTop: number;
  screenWidth: number;
  screenHeight: number;
  screenRadius: number;
};

/**
 * Android Studio device-art presets scaled into CSS dp coordinates so inner UI screens render
 * with real Material 3 Expressive breakpoints while preserving bezel and cutout geometry.
 */
export const DEVICE_ART: Record<"tablet" | "foldClosed", DeviceArtPreset> = {
  // Pixel Tablet (landscape): 2798 x 1837 art, 2560 x 1600 display at (119, 117), k = 1184 / 2560 = 0.4625
  tablet: {
    back: "device-frames/pixel_tablet/back.webp",
    mask: "device-frames/pixel_tablet/mask.webp",
    window: { width: 1184, height: 740, system: "phone" },
    frameWidth: 1294.075,
    frameHeight: 849.6125,
    screenLeft: 55.0375,
    screenTop: 54.1125,
    screenWidth: 1184,
    screenHeight: 740,
    screenRadius: 12,
  },
  // Pixel 9 Pro Fold (closed cover screen): 1236 x 2554 art, 1080 x 2424 display at (94, 70), k = 430 / 1080
  foldClosed: {
    back: "device-frames/pixel_9_pro_fold_closed/back.webp",
    mask: "device-frames/pixel_9_pro_fold_closed/mask.webp",
    window: { width: 430, height: 965, system: "phone" },
    frameWidth: 492.11,
    frameHeight: 1016.87,
    screenLeft: 37.43,
    screenTop: 27.87,
    screenWidth: 430,
    screenHeight: 965,
    screenRadius: 50,
  },
};

export type DeviceArtKind = keyof typeof DEVICE_ART;

/**
 * Renders a bare `LitScreen` clipped inside a two-layer Android Studio device frame
 * (`back.webp` chassis behind the screen, `mask.webp` corner/camera overlay on top). The shadow belongs to the chassis alone:
 * around the whole device it would make Chrome leave out parts of the chassis beside an open sheet.
 */
export const DeviceArtFrame: React.FC<{
  preset: DeviceArtKind;
  id: string;
  state?: Record<string, unknown>;
  theme: Theme;
  scale?: number;
  style?: React.CSSProperties;
}> = ({ preset, id, state = {}, theme, scale = 1, style }) => {
  const cfg = DEVICE_ART[preset];
  return (
    <div style={{ position: "relative", width: cfg.frameWidth * scale, height: cfg.frameHeight * scale, ...style }}>
      <div
        style={{
          position: "relative",
          width: cfg.frameWidth,
          height: cfg.frameHeight,
          transform: scale !== 1 ? `scale(${scale})` : undefined,
          transformOrigin: "top left",
        }}
      >
        <Img
          src={staticFile(cfg.back)}
          style={{ position: "absolute", inset: 0, width: "100%", height: "100%", pointerEvents: "none", userSelect: "none", zIndex: 1, filter: `drop-shadow(0 ${28 / scale}px ${40 / scale}px rgba(${theme.shadow}, .28))` }}
        />
        <div
          style={{
            position: "absolute",
            left: cfg.screenLeft,
            top: cfg.screenTop,
            width: cfg.screenWidth,
            height: cfg.screenHeight,
            borderRadius: cfg.screenRadius,
            overflow: "hidden",
            zIndex: 2,
            background: "#0b0b0c",
          }}
        >
          <LitScreen id={id} state={state} frame={false} window={cfg.window} theme={theme} />
          <Img
            src={staticFile(cfg.mask)}
            style={{ position: "absolute", inset: 0, width: "100%", height: "100%", pointerEvents: "none", userSelect: "none", zIndex: 10 }}
          />
        </div>
      </div>
    </div>
  );
};
