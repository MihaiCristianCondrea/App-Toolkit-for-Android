import React from "react";
import SHAPES from "../out/shapes.json";
import type { Piece } from "./decor";

const LIBRARY: Record<string, { viewBox: string; evenodd: boolean; body: string }> = SHAPES;

/** A shape from marketing/assets/shapes, by file name, in one colour and centred on `cx`, `cy`. */
export const Shape: React.FC<Piece> = ({ shape, cx, cy, size, color, rotate = 0 }) => {
  const art = LIBRARY[shape];
  if (!art) throw new Error(`No shape "${shape}" in marketing/assets/shapes`);
  return (
    <svg
      aria-hidden
      fill={color}
      fillRule={art.evenodd ? "evenodd" : undefined}
      viewBox={art.viewBox}
      style={{ position: "absolute", left: cx - size / 2, top: cy - size / 2, width: size, height: size, transform: `rotate(${rotate}deg)`, overflow: "visible" }}
      dangerouslySetInnerHTML={{ __html: art.body }}
    />
  );
};

export const Shapes: React.FC<{ pieces: Piece[] }> = ({ pieces }) => <>{pieces.map((p, i) => <Shape key={i} {...p} />)}</>;
