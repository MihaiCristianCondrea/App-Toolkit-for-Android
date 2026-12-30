import React, { useLayoutEffect, useRef } from "react";
import { cancelRender, continueRender, delayRender } from "remotion";
import type { Box } from "./decor";
import type { Theme } from "./theme";

/**
 * Two or three short lines in the caption box. One word or short phrase sits on a pill with the Material Symbol of the
 * screen it describes. No punctuation or dashes; the render fails when it leaves its box or passes Play's 20% limit.
 */
export const Caption: React.FC<{
  lines: string[];
  highlight: string;
  icon: string;
  theme: Theme;
  box: Box;
  canvas: { w: number; h: number };
  font?: number;
  /** Beside a device the text starts at the box's left and stands in its middle. */
  beside?: boolean;
  check: boolean;
}> = ({ lines, highlight, icon, theme, box, canvas, font = 82, beside = false, check }) => {
  const ref = useRef<HTMLHeadingElement>(null);
  const holder = lines.findIndex((line) => line.includes(highlight));
  const total = lines.reduce((sum, line) => sum + line.split(highlight).length - 1, 0);
  useLayoutEffect(() => {
    if (!check) return;
    const handle = delayRender("Measuring the caption");
    const text = lines.join(" ");
    if (total !== 1) {
      cancelRender(new Error(`The highlight "${highlight}" must appear exactly once in the caption "${text}"`));
      return;
    }
    if (/[,.;:\u2010-\u2015-]/.test(text)) {
      cancelRender(new Error(`The caption "${text}" has punctuation or a dash; the line break carries the pause`));
      return;
    }
    document.fonts.ready.then(() => {
      const r = ref.current!.getBoundingClientRect();
      const b = ref.current!.parentElement!.getBoundingClientRect();
      const share = (r.width * r.height) / (canvas.w * canvas.h);
      if (share > 0.2) cancelRender(new Error(`Caption covers ${(share * 100).toFixed(1)}% of the image; Play allows 20%`));
      else if (r.left < b.left - 1 || r.right > b.right + 1 || r.top < b.top - 1 || r.bottom > b.bottom + 1) cancelRender(new Error(`The caption "${text}" leaves its box; shorten it`));
      else continueRender(handle);
    });
  }, [check, total, highlight, lines, canvas]);
  const pill = (
    <b style={{ display: "inline-block", margin: "0 .06em", padding: ".02em .3em .1em .2em", lineHeight: 1.04, borderRadius: 999, background: theme.pill, color: theme.onPill, fontWeight: 600, whiteSpace: "nowrap" }}>
      <span aria-hidden style={{ display: "inline-block", marginRight: ".14em", fontFamily: "'Material Symbols Rounded'", fontWeight: 400, fontSize: ".76em", lineHeight: 1, verticalAlign: "-.1em", fontVariationSettings: "'FILL' 1" }}>{icon}</span>
      {highlight}
    </b>
  );
  return (
    <div style={{ position: "absolute", left: box.left, top: box.top, width: box.right - box.left, height: box.bottom - box.top, display: "flex", justifyContent: beside ? "flex-start" : "center", alignItems: beside ? "center" : "flex-start", zIndex: 2 }}>
      <h1 ref={ref} style={{ width: "max-content", flex: "none", margin: 0, color: theme.ink, fontSize: font, lineHeight: 1.22, letterSpacing: font * -0.024, fontWeight: 600, textAlign: beside ? "left" : "center", whiteSpace: "nowrap" }}>
        {lines.map((line, i) => {
          if (i !== holder) return <span key={i} style={{ display: "block" }}>{line}</span>;
          const [before, after] = line.split(highlight);
          return <span key={i} style={{ display: "block", marginLeft: beside && !before ? "-.06em" : undefined }}>{before}{pill}{after}</span>;
        })}
      </h1>
    </div>
  );
};
