import React from "react";
import { AbsoluteFill } from "remotion";
import { Caption } from "./Caption";
import { Confetti } from "./Confetti";
import { confettiOn } from "./paper";
import { DeviceArtFrame } from "./DeviceArtFrame";
import { assertClear, corners } from "./decor";
import { foldableLayout, foldableProblems, type FoldableAspect } from "./layout";
import { groundOf, painted, themeOf } from "./listing";
import { LitScreen, useFonts } from "./LitScreen";
import { SCREENS } from "./screens";
import { Shapes } from "./Shape";
import { STRINGS } from "./strings";
import { FONT } from "./theme";

/**
 * A foldable screenshot in 4:3 or 1:1 on the open Pixel 9 Pro Fold, or in 10:16 on the closed one's cover screen.
 * The device stands whole beside or below its caption.
 */
export const FoldableShot: React.FC<{ locale: string; index: number }> = ({ locale, index }) => {
  useFonts();
  const shots = STRINGS[locale].foldableScreenshots;
  const shot = shots[index];
  const [id, state] = SCREENS[shot.id];
  const theme = themeOf(shot.id);
  assertClear(`foldable ${index + 1}`, foldableProblems(shot.aspect as FoldableAspect, index));
  const { canvas, device, scale, box, title, font, beside, pieces } = foldableLayout(shot.aspect as FoldableAspect, index);
  return (
    <AbsoluteFill style={{ background: groundOf(shots.map((s) => s.id), index), fontFamily: FONT, overflow: "hidden" }}>
      <Shapes pieces={painted(pieces, () => shot.id)} />
      <Confetti paper={confettiOn({ width: canvas.w, height: canvas.h, devices: [corners(box)], titles: [title], pieces, seed: index + 41 })} />
      <div style={{ position: "absolute", left: box.left, top: box.top, width: box.right - box.left, height: box.bottom - box.top, filter: shot.aspect === "10:16" ? undefined : `drop-shadow(0 28px 40px rgba(${theme.shadow}, .28))` }}>
        {shot.aspect === "10:16" ? (
          <DeviceArtFrame preset="foldClosed" scale={scale} id={id} state={state} theme={theme} />
        ) : (
          <div style={{ width: device.w, height: device.h, transform: `scale(${scale})`, transformOrigin: "top left" }}>
            <LitScreen id={id} state={state} window="fold" theme={theme} />
          </div>
        )}
      </div>
      <Caption lines={shot.lines} highlight={shot.highlight} icon={shot.icon} theme={theme} box={title} canvas={canvas} font={font} beside={beside} check />
    </AbsoluteFill>
  );
};
