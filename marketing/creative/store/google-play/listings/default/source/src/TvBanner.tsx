import React from "react";
import { AbsoluteFill, Img, staticFile } from "remotion";
import { useFonts } from "./LitScreen";
import { BANNER } from "./look";
import { Shapes } from "./Shape";
import { STRINGS } from "./strings";
import { FONT, THEME } from "./theme";

/**
 * The Android TV launcher banner, 320 x 180 at xhdpi: the launcher icon on its plate and the app's name, which the
 * banner must carry because the TV launcher shows no label. `npm run banner` writes it into the app's resources.
 */
export const TvBanner: React.FC = () => {
  useFonts();
  return (
    <AbsoluteFill style={{ background: THEME.ground, color: THEME.ink, fontFamily: FONT, overflow: "hidden" }}>
      <Shapes pieces={BANNER} />
      <Img src={staticFile("logos/icon.svg")} style={{ position: "absolute", left: 38, top: 48, width: 84, height: 84, objectFit: "contain" }} />
      <div style={{ position: "absolute", left: 174, top: "50%", transform: "translateY(-50%)", fontSize: 32, lineHeight: 1.02, fontWeight: 700, letterSpacing: -1 }}>
        {STRINGS["en-US"].featureGraphic.title.split(" ").map((word) => <div key={word}>{word}</div>)}
      </div>
    </AbsoluteFill>
  );
};
