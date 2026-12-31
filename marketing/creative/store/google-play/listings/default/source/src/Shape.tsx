import React from "react";
import SHAPES from "../out/shapes.json";
import type { Piece } from "./decor";

const LIBRARY: Record<string, { viewBox: string; evenodd: boolean; body: string }> = SHAPES;

/** The gradient through `stops`, places on the strip, in the units of a shape that is turned by `rotate`. */
const gradient = (id: string, { cx, size, rotate = 0, stops = [] }: Piece, viewBox: string) => {
  const [left, top, width, height] = viewBox.split(/[\s,]+/).map(Number);
  const unit = Math.max(width, height) / size;
  const angle = (rotate * Math.PI) / 180;
  const [from, to] = [stops[0].at, stops[stops.length - 1].at];
  const [x1, x2] = [from, to].map((at) => left + width / 2 + (at - cx) * unit * Math.cos(angle));
  const [y1, y2] = [from, to].map((at) => top + height / 2 - (at - cx) * unit * Math.sin(angle));
  const colors = stops.map((s) => `<stop offset="${(s.at - from) / (to - from)}" stop-color="${s.color}"/>`).join("");
  return `<defs><linearGradient id="${id}" gradientUnits="userSpaceOnUse" x1="${x1}" y1="${y1}" x2="${x2}" y2="${y2}">${colors}</linearGradient></defs>`;
};

/** A shape from marketing/assets/shapes, by file name, centred on `cx`, `cy`: in one colour, or in the colours of the strip under it. */
export const Shape: React.FC<Piece> = (piece) => {
  const { shape, cx, cy, size, color, rotate = 0, stops } = piece;
  const art = LIBRARY[shape];
  if (!art) throw new Error(`No shape "${shape}" in marketing/assets/shapes`);
  const id = `across-${Math.round(cx)}-${Math.round(cy)}`;
  return (
    <svg
      aria-hidden
      fill={stops ? `url(#${id})` : color}
      fillRule={art.evenodd ? "evenodd" : undefined}
      viewBox={art.viewBox}
      style={{ position: "absolute", left: cx - size / 2, top: cy - size / 2, width: size, height: size, transform: `rotate(${rotate}deg)`, overflow: "visible" }}
      dangerouslySetInnerHTML={{ __html: stops ? gradient(id, piece, art.viewBox) + art.body : art.body }}
    />
  );
};

export const Shapes: React.FC<{ pieces: Piece[] }> = ({ pieces }) => <>{pieces.map((p, i) => <Shape key={i} {...p} />)}</>;
