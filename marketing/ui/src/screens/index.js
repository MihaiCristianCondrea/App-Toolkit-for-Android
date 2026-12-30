// Screen registry. Each screen module exports { id, title, tier, description, defaults, render(state) }.
import numbers from "./numbers.js";
import quickTools from "./quick-tools.js";
import play from "./play.js";
// Last: config/identity.js has to load before it, and the screens above bring it in.
import { TOOLKIT } from "../config/toolkit.js";

export const SCREENS = [quickTools, numbers, play, ...TOOLKIT.screens];
export const byId = (id) => SCREENS.find((s) => s.id === id);
