import React from "react";
import { AbsoluteFill } from "remotion";
import { Caption } from "./Caption";
import { assertClear, corners, devicesIn } from "./decor";
import { DeviceArtFrame } from "./DeviceArtFrame";
import { CANVAS, WIDE_DEVICE, wideLayout, wideProblems, type WideKind } from "./layout";
import { LitScreen, useFonts } from "./LitScreen";
import { SCREENS } from "./screens";
import { Shapes } from "./Shape";
import { STRINGS } from "./strings";
import { FONT, GROUND, SHADOW } from "./theme";

const LIST = { tablet: "tabletScreenshots", desktop: "desktopScreenshots" } as const;

/**
 * One tablet or desktop screenshot, cut from its strip: the app's own wide layout in its device on 1920 x 1080 canvases,
 * rendered at 2x. The tablet is Pixel Tablet art with the expanded rail, the desktop a Pixelbook Go with the permanent
 * drawer. layout.ts places the devices, which run over the edge and go on in the next screenshot.
 */
export const WideShot: React.FC<{ locale: string; kind: WideKind; index: number }> = ({ locale, kind, index }) => {
  useFonts();
  const shots = STRINGS[locale][LIST[kind]];
  assertClear(`${kind} strip`, wideProblems(kind, shots.length));
  const { scale, devices, titles, pieces } = wideLayout(kind, shots.length);
  return (
    <AbsoluteFill style={{ background: GROUND, fontFamily: FONT, overflow: "hidden" }}>
      <div style={{ position: "absolute", left: -index * CANVAS.w, top: 0, width: shots.length * CANVAS.w, height: CANVAS.h }}>
        <Shapes pieces={pieces} />
        {devicesIn(devices.map(corners), index, CANVAS.w, CANVAS.h).map((i) => {
          const [id, state] = SCREENS[shots[i].id];
          return (
            <div key={i} style={{ position: "absolute", left: devices[i].left, top: devices[i].top, filter: kind === "tablet" ? `drop-shadow(0 28px 40px rgba(${SHADOW}, .28))` : undefined }}>
              {kind === "tablet" ? (
                <DeviceArtFrame preset="tablet" scale={scale} id={id} state={state} />
              ) : (
                <div style={{ width: WIDE_DEVICE.desktop.w, height: WIDE_DEVICE.desktop.h, transform: `scale(${scale})`, transformOrigin: "0 0" }}>
                  <LitScreen id={id} state={state} window="desktop" />
                </div>
              )}
            </div>
          );
        })}
        <Caption lines={shots[index].lines} highlight={shots[index].highlight} icon={shots[index].icon} box={titles[index]} canvas={CANVAS} font={74} beside check />
      </div>
    </AbsoluteFill>
  );
};
