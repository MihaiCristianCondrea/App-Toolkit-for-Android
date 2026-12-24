import React from "react";
import { Still } from "remotion";
import { FeatureCrop, FeatureGraphic } from "./FeatureGraphic";
import { FoldableShot } from "./Foldable";
import { Icon } from "./Icon";
import { CANVAS, CROP, FEATURE_SIZE, FOLDABLE_CANVAS, HEIGHT, WIDTH } from "./layout";
import { PhonePanorama, PhoneShot } from "./Phone";
import { STRINGS } from "./strings";
import { TvBanner } from "./TvBanner";
import { WideShot } from "./Wide";

const en = STRINGS["en-US"];

// Every Google Play graphic as a still. scripts/render.mjs renders each one per language; Remotion Studio previews them.
export const RemotionRoot: React.FC = () => (
  <>
    <Still id="PhoneShot" component={PhoneShot} width={WIDTH} height={HEIGHT} defaultProps={{ locale: "en-US", index: 0 }} />
    <Still id="PhonePanorama" component={PhonePanorama} width={WIDTH * en.screenshots.length} height={HEIGHT} defaultProps={{ locale: "en-US" }} />
    <Still id="TabletShot" component={WideShot} width={CANVAS.w} height={CANVAS.h} defaultProps={{ locale: "en-US", kind: "tablet" as const, index: 0 }} />
    <Still id="FoldableShot4x3" component={FoldableShot} width={FOLDABLE_CANVAS["4:3"].w} height={FOLDABLE_CANVAS["4:3"].h} defaultProps={{ locale: "en-US", index: 0 }} />
    <Still id="FoldableShot1x1" component={FoldableShot} width={FOLDABLE_CANVAS["1:1"].w} height={FOLDABLE_CANVAS["1:1"].h} defaultProps={{ locale: "en-US", index: 1 }} />
    <Still id="FoldableShot10x16" component={FoldableShot} width={FOLDABLE_CANVAS["10:16"].w} height={FOLDABLE_CANVAS["10:16"].h} defaultProps={{ locale: "en-US", index: 3 }} />
    <Still id="DesktopShot" component={WideShot} width={CANVAS.w} height={CANVAS.h} defaultProps={{ locale: "en-US", kind: "desktop" as const, index: 0 }} />
    <Still id="FeatureGraphic" component={FeatureGraphic} width={FEATURE_SIZE.w} height={FEATURE_SIZE.h} defaultProps={{ locale: "en-US" }} />
    <Still id="FeatureCrop" component={FeatureCrop} width={Math.floor(CROP.w)} height={CROP.h} defaultProps={{ locale: "en-US" }} />
    <Still id="TvBanner" component={TvBanner} width={320} height={180} />
    <Still id="Icon" component={Icon} width={512} height={512} />
  </>
);
