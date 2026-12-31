import React from "react";
import type { Confetto } from "./paper";

/** The paper of a listing that has confetti, under the devices and the texts. */
export const Confetti: React.FC<{ paper: Confetto[]; left?: number }> = ({ paper, left = 0 }) => (
  <>
    {paper.map((c) => (
      <div
        key={`${c.x}-${c.y}`}
        aria-hidden
        style={{ position: "absolute", left: left + c.x - c.w / 2, top: c.y - c.h / 2, width: c.w, height: c.h, borderRadius: c.round ? "50%" : c.w * 0.3, background: c.color, transform: `rotate(${c.rotate}deg)` }}
      />
    ))}
  </>
);
