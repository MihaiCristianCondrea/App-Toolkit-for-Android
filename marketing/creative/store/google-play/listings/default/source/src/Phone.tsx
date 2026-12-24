import React from "react";
import { AbsoluteFill } from "remotion";
import { Caption } from "./Caption";
import { assertClear, devicesIn } from "./decor";
import { captionBox, HEIGHT, phoneDevices, phoneProblems, WIDTH } from "./layout";
import { useFonts } from "./LitScreen";
import { PIECES, POSES } from "./look";
import { PhoneAt } from "./PhoneAt";
import { Shapes } from "./Shape";
import { STRINGS } from "./strings";
import { FONT, GROUND } from "./theme";

/** The whole panorama; `only` draws the 3D phones that show in one screenshot, its own and any neighbour leaning in. */
export const PhonePanorama: React.FC<{ locale: string; only?: number }> = ({ locale, only }) => {
  useFonts();
  const { screenshots } = STRINGS[locale];
  assertClear("Phone panorama", phoneProblems(screenshots.length));
  const drawn = only === undefined ? screenshots.map((_, i) => i) : devicesIn(phoneDevices(screenshots.length), only, WIDTH, HEIGHT);
  return (
    <AbsoluteFill style={{ background: GROUND, width: screenshots.length * WIDTH, fontFamily: FONT, overflow: "hidden" }}>
      <Shapes pieces={PIECES} />
      {drawn.map((i) => <PhoneAt key={i} pose={{ ...POSES[i], x: POSES[i].x + i * WIDTH }} screen={screenshots[i].id} />)}
      {screenshots.map((s, i) => (
        <div key={s.id} style={{ position: "absolute", left: i * WIDTH, top: 0 }}>
          <Caption lines={s.lines} highlight={s.highlight} icon={s.icon} box={captionBox(i)} canvas={{ w: WIDTH, h: HEIGHT }} check={only === i} />
        </div>
      ))}
    </AbsoluteFill>
  );
};

/** One phone screenshot: the panorama, moved so screenshot `index` fills the frame. */
export const PhoneShot: React.FC<{ locale: string; index: number }> = ({ locale, index }) => (
  <AbsoluteFill style={{ overflow: "hidden" }}>
    <div style={{ position: "absolute", left: -index * WIDTH, top: 0, height: HEIGHT }}>
      <PhonePanorama locale={locale} only={index} />
    </div>
  </AbsoluteFill>
);
