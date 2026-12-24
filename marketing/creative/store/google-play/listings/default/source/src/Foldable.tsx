import React from "react";
import { AbsoluteFill } from "remotion";
import { Caption } from "./Caption";
import { DeviceArtFrame } from "./DeviceArtFrame";
import { assertClear } from "./decor";
import { foldableLayout, foldableProblems, type FoldableAspect } from "./layout";
import { LitScreen, useFonts } from "./LitScreen";
import { SCREENS } from "./screens";
import { Shapes } from "./Shape";
import { STRINGS } from "./strings";
import { FONT, GROUND, SHADOW } from "./theme";

/**
 * A foldable screenshot in 4:3 or 1:1 on the open Pixel 9 Pro Fold, or in 10:16 on the closed one's cover screen.
 * device stands whole beside or below its caption.
 */
export const FoldableShot: React.FC<{ locale: string; index: number }> = ({ locale, index }) => {
  useFonts();
  const shot = STRINGS[locale].foldableScreenshots[index];
  const [id, state] = SCREENS[shot.id];
  assertClear(`foldable ${index + 1}`, foldableProblems(shot.aspect as FoldableAspect, index));
  const { canvas, device, scale, box, title, font, beside, pieces } = foldableLayout(shot.aspect as FoldableAspect, index);
  return (
    <AbsoluteFill style={{ background: GROUND, fontFamily: FONT, overflow: "hidden" }}>
      <Shapes pieces={pieces} />
      <div style={{ position: "absolute", left: box.left, top: box.top, width: box.right - box.left, height: box.bottom - box.top, filter: `drop-shadow(0 28px 40px rgba(${SHADOW}, .28))` }}>
        {shot.aspect === "10:16" ? (
          <DeviceArtFrame preset="foldClosed" scale={scale} id={id} state={state} />
        ) : (
          <div style={{ width: device.w, height: device.h, transform: `scale(${scale})`, transformOrigin: "top left" }}>
            <LitScreen id={id} state={state} window="fold" />
          </div>
        )}
      </div>
      <Caption lines={shot.lines} highlight={shot.highlight} icon={shot.icon} box={title} canvas={canvas} font={font} beside={beside} check />
    </AbsoluteFill>
  );
};
