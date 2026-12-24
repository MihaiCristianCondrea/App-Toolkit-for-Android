import React from "react";
import { AbsoluteFill } from "remotion";
import { assertClear } from "./decor";
import { CROP, FEATURE_PHONES, FEATURE_SIZE, FEATURE_TEXT, featureProblems } from "./layout";
import { useFonts } from "./LitScreen";
import { FEATURE } from "./look";
import { PhoneAt } from "./PhoneAt";
import { Shapes } from "./Shape";
import { STRINGS } from "./strings";
import { FONT, GROUND, INK } from "./theme";

/** 1024 x 500: the name and one line between two real phones, without the icon, as Google advises. layout.ts keeps it whole in the 16:9 crop too. */
export const FeatureGraphic: React.FC<{ locale: string }> = ({ locale }) => {
  useFonts();
  assertClear("Feature graphic", featureProblems());
  const { title, tagline } = STRINGS[locale].featureGraphic;
  return (
    <AbsoluteFill style={{ background: GROUND, color: INK, fontFamily: FONT, overflow: "hidden" }}>
      <Shapes pieces={FEATURE.pieces} />
      {FEATURE_PHONES.map((p, i) => <PhoneAt key={i} pose={p} screen={FEATURE.screens[i]} />)}
      <div style={{ position: "absolute", left: FEATURE_TEXT.left, width: FEATURE_TEXT.right - FEATURE_TEXT.left, top: "50%", transform: "translateY(-52%)", textAlign: "center" }}>
        <h1 style={{ margin: 0, fontSize: 70, lineHeight: 1, letterSpacing: -2.4, fontWeight: 700 }}>{title.split(" ").map((word) => <span key={word} style={{ display: "block" }}>{word}</span>)}</h1>
        <p style={{ margin: "20px auto 0", maxWidth: 290, textWrap: "balance", fontSize: 23, lineHeight: 1.3, fontWeight: 500, opacity: 0.86 }}>{tagline}</p>
      </div>
    </AbsoluteFill>
  );
};

/** The same graphic as Play crops it in search results, for review only. */
export const FeatureCrop: React.FC<{ locale: string }> = ({ locale }) => (
  <AbsoluteFill style={{ overflow: "hidden" }}>
    <div style={{ position: "absolute", left: -(FEATURE_SIZE.w - CROP.w) / 2, top: 0, width: FEATURE_SIZE.w, height: FEATURE_SIZE.h }}>
      <FeatureGraphic locale={locale} />
    </div>
  </AbsoluteFill>
);
