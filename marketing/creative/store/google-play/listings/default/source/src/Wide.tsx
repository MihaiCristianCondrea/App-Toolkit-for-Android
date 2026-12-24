import React from "react";
import { AbsoluteFill } from "remotion";
import { Caption } from "./Caption";
import { assertClear } from "./decor";
import { DeviceArtFrame } from "./DeviceArtFrame";
import { CANVAS, WIDE_DEVICE, wideLayout, wideProblems, type WideKind } from "./layout";
import { LitScreen, useFonts } from "./LitScreen";
import { SCREENS } from "./screens";
import { Shapes } from "./Shape";
import { STRINGS } from "./strings";
import { FONT, GROUND, SHADOW } from "./theme";

const LIST = { tablet: "tabletScreenshots", desktop: "desktopScreenshots" } as const;

/**
 * One tablet or desktop screenshot: the app's own wide layout in its device on a 1920 x 1080 canvas, rendered at 2x. The
 * tablet is Pixel Tablet art with the expanded rail, the desktop a Pixelbook Go with the permanent drawer. The device
 * stands whole beside its caption, so an image never continues in the next one.
 */
export const WideShot: React.FC<{ locale: string; kind: WideKind; index: number }> = ({ locale, kind, index }) => {
  useFonts();
  const shot = STRINGS[locale][LIST[kind]][index];
  assertClear(`${kind} ${index + 1}`, wideProblems(kind, index));
  const { scale, device, title, pieces } = wideLayout(kind, index);
  const [id, state] = SCREENS[shot.id];
  return (
    <AbsoluteFill style={{ background: GROUND, fontFamily: FONT, overflow: "hidden" }}>
      <Shapes pieces={pieces} />
      <div style={{ position: "absolute", left: device.left, top: device.top, filter: kind === "tablet" ? `drop-shadow(0 28px 40px rgba(${SHADOW}, .28))` : undefined }}>
        {kind === "tablet" ? (
          <DeviceArtFrame preset="tablet" scale={scale} id={id} state={state} />
        ) : (
          <div style={{ width: WIDE_DEVICE.desktop.w, height: WIDE_DEVICE.desktop.h, transform: `scale(${scale})`, transformOrigin: "0 0" }}>
            <LitScreen id={id} state={state} window="desktop" />
          </div>
        )}
      </div>
      <Caption lines={shot.lines} highlight={shot.highlight} icon={shot.icon} box={title} canvas={CANVAS} font={74} beside check />
    </AbsoluteFill>
  );
};
