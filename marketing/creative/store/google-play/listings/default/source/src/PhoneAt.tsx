import React from "react";
import { FRAME, frameBox, PIVOT, type Stand } from "./layout";
import { themeOf } from "./listing";
import { LitScreen } from "./LitScreen";
import { SCREENS } from "./screens";

/** A real app screen on the 3D Pixel, turned around a point above its middle. */
export const PhoneAt: React.FC<{ pose: Stand; screen: string }> = ({ pose, screen }) => {
  const { k, box } = frameBox(pose);
  const [id, state] = SCREENS[screen];
  const theme = themeOf(screen);
  return (
    <div
      style={{
        position: "absolute",
        left: box.left,
        top: box.top,
        width: FRAME.w * k,
        height: FRAME.h * k,
        transform: `rotate(${pose.roll}deg)`,
        transformOrigin: `50% ${PIVOT * 100}%`,
        filter: `drop-shadow(0 ${26 * k}px ${30 * k}px rgba(${theme.shadow}, .28))`,
      }}
    >
      <div style={{ width: FRAME.w, height: FRAME.h, transform: `scale(${k})`, transformOrigin: "0 0" }}>
        <LitScreen id={id} state={state} theme={theme} style={{ width: FRAME.w, height: FRAME.h }} />
      </div>
    </div>
  );
};
