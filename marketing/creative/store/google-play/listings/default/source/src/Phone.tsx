import React from "react";
import { AbsoluteFill } from "remotion";
import { Caption } from "./Caption";
import { Confetti } from "./Confetti";
import { phoneConfetti } from "./paper";
import { assertClear, devicesIn } from "./decor";
import { captionBox, HEIGHT, phoneDevices, phoneProblems, WIDTH } from "./layout";
import { groundOf, paintedAcross, themeOf } from "./listing";
import { useFonts } from "./LitScreen";
import { PIECES, POSES } from "./look";
import { PhoneAt } from "./PhoneAt";
import { Shapes } from "./Shape";
import { STRINGS } from "./strings";
import { FONT } from "./theme";

/** The whole panorama; `only` draws the 3D phones that show in one screenshot, its own and any neighbour leaning in. */
export const PhonePanorama: React.FC<{ locale: string; only?: number }> = ({ locale, only }) => {
  useFonts();
  const { screenshots } = STRINGS[locale];
  const screens = screenshots.map((s) => s.id);
  assertClear("Phone panorama", phoneProblems(screenshots.length));
  const drawn = only === undefined ? screenshots.map((_, i) => i) : devicesIn(phoneDevices(screenshots.length), only, WIDTH, HEIGHT);
  return (
    <AbsoluteFill style={{ width: screenshots.length * WIDTH, fontFamily: FONT, overflow: "hidden" }}>
      {screenshots.map((s, i) => <div key={s.id} style={{ position: "absolute", left: i * WIDTH, top: 0, width: WIDTH, height: HEIGHT, background: groundOf(screens, i) }} />)}
      <Shapes pieces={paintedAcross(PIECES, screens, WIDTH)} />
      {screens.map((id, i) => <Confetti key={id} paper={phoneConfetti(screens.length, i)} left={i * WIDTH} />)}
      {drawn.map((i) => <PhoneAt key={i} pose={{ ...POSES[i], x: POSES[i].x + i * WIDTH }} screen={screenshots[i].id} />)}
      {screenshots.map((s, i) => (
        <div key={s.id} style={{ position: "absolute", left: i * WIDTH, top: 0 }}>
          <Caption lines={s.lines} highlight={s.highlight} icon={s.icon} theme={themeOf(s.id)} box={captionBox(i)} canvas={{ w: WIDTH, h: HEIGHT }} check={only === i} />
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
