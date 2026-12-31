import React from "react";
import { AbsoluteFill } from "remotion";
import { Caption } from "./Caption";
import { Confetti } from "./Confetti";
import { confettiOn } from "./paper";
import { assertClear, corners } from "./decor";
import { DeviceArtFrame } from "./DeviceArtFrame";
import { CANVAS, WIDE_DEVICE, wideLayout, wideProblems, type WideKind } from "./layout";
import { groundOf, painted, themeOf } from "./listing";
import { LitScreen, useFonts } from "./LitScreen";
import { SCREENS } from "./screens";
import { Shapes } from "./Shape";
import { STRINGS } from "./strings";
import { FONT } from "./theme";

const LIST = { tablet: "tabletScreenshots", desktop: "desktopScreenshots" } as const;

/**
 * One tablet or desktop screenshot: the app's own wide layout in its device on a 1920 x 1080 canvas, rendered at 2x. The
 * tablet is Pixel Tablet art with the expanded rail, the desktop a Pixelbook Go with the permanent drawer. The device
 * stands whole beside its caption, so an image never continues in the next one.
 */
export const WideShot: React.FC<{ locale: string; kind: WideKind; index: number }> = ({ locale, kind, index }) => {
  useFonts();
  const shots = STRINGS[locale][LIST[kind]];
  const shot = shots[index];
  assertClear(`${kind} ${index + 1}`, wideProblems(kind, index));
  const { scale, device, title, pieces } = wideLayout(kind, index);
  const [id, state] = SCREENS[shot.id];
  const theme = themeOf(shot.id);
  return (
    <AbsoluteFill style={{ background: groundOf(shots.map((s) => s.id), index), fontFamily: FONT, overflow: "hidden" }}>
      <Shapes pieces={painted(pieces, () => shot.id)} />
      <Confetti paper={confettiOn({ width: CANVAS.w, height: CANVAS.h, devices: [corners(device)], titles: [title], pieces, seed: index + (kind === "tablet" ? 21 : 31) })} />
      <div style={{ position: "absolute", left: device.left, top: device.top }}>
        {kind === "tablet" ? (
          <DeviceArtFrame preset="tablet" scale={scale} id={id} state={state} theme={theme} />
        ) : (
          <div style={{ width: WIDE_DEVICE.desktop.w, height: WIDE_DEVICE.desktop.h, transform: `scale(${scale})`, transformOrigin: "0 0" }}>
            <LitScreen id={id} state={state} window="desktop" theme={theme} />
          </div>
        )}
      </div>
      <Caption lines={shot.lines} highlight={shot.highlight} icon={shot.icon} theme={theme} box={title} canvas={CANVAS} font={74} beside check />
    </AbsoluteFill>
  );
};
