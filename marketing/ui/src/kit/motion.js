import { AsyncDirective, directive } from "lit/async-directive.js";
import { spring, springCurve, stepSpring, stillMotion } from "material-next-web-components/toolkit.js";

/** A change this small follows at once, so a finger that drags a value keeps hold of it. */
const NEAR = 0.03;

class SprungDirective extends AsyncDirective {
  #springs = new Map();
  #frame = 0;

  render(targets, draw) {
    return draw(Object.fromEntries(Object.entries(targets).map(([key, { to = 0 }]) => [key, to])));
  }

  update(_part, [targets, draw, still]) {
    this.targets = targets;
    this.draw = draw;
    if (still || stillMotion()) {
      this.disconnected();
      this.#springs = new Map(Object.entries(targets).map(([key, { to = 0 }]) => [key, { value: to, to, velocity: 0, rests: true }]));
      return this.render(targets, draw);
    }
    const values = this.#values();
    for (const [key, target] of Object.entries(targets)) {
      const old = this.#springs.get(key);
      const to = target.to ?? old?.to ?? 0;
      const { value, velocity, rests } = old ?? { value: target.from ?? to, velocity: 0, rests: true };
      const there = target.jump?.(values) || (rests && old?.setup === target.setup && Math.abs(to - value) < NEAR);
      this.#springs.set(key, there ? { value: to, to, velocity: 0, rests: true, setup: target.setup } : { value, to, velocity, rests: false, setup: target.setup });
    }
    this.#run();
    return draw(this.#values());
  }

  #values() {
    return Object.fromEntries([...this.#springs].map(([key, { value }]) => [key, value]));
  }

  #run() {
    if (this.#frame || [...this.#springs.values()].every(({ rests }) => rests)) return;
    let last;
    const step = (time) => {
      const seconds = Math.min(0.05, (time - (last ?? time)) / 1000);
      last = time;
      for (const [key, { spring: name }] of Object.entries(this.targets)) {
        const state = this.#springs.get(key);
        if (state.rests) continue;
        const { to } = state;
        const next = stepSpring(spring(name), state, to, seconds);
        const rests = Math.abs(next.value - to) < 0.0005 && Math.abs(next.velocity) < 0.01;
        this.#springs.set(key, { ...(rests ? { value: to, velocity: 0 } : next), to, rests, setup: state.setup });
      }
      this.#frame = 0;
      this.setValue(this.draw(this.#values()));
      if ([...this.#springs.values()].some(({ rests }) => !rests)) this.#frame = requestAnimationFrame(step);
    };
    this.#frame = requestAnimationFrame(step);
  }

  disconnected() {
    cancelAnimationFrame(this.#frame);
    this.#frame = 0;
  }

  reconnected() {
    this.#run();
  }
}

/**
 * Draws with numbers that move to their targets on App Toolkit's springs, as Compose's `animateFloatAsState` does:
 * `sprung({ width: { to: 88, spring: "defaultSpatial" } }, ({ width }) => html`…`, still)`.
 *
 * A target takes `from`, where it starts the first time, and `jump`, which puts it there at once when the numbers it is
 * given say so. One without `to` keeps the place it was going to. A small step is a finger's and is followed at once,
 * unless its `setup` changed with it. A `still` drawing, and one for a reader who wants less motion, shows the targets.
 */
export const sprung = directive(SprungDirective);

class GlideDirective extends AsyncDirective {
  render() {}

  update(part, [key, selector]) {
    const before = this.key;
    this.key = key;
    if (before === undefined || before === key || stillMotion()) return;
    const root = part.element;
    const places = () => new Map([...root.querySelectorAll(selector)].map((el) => [el, el.getBoundingClientRect()]));
    const old = places();
    queueMicrotask(() => {
      const moving = root.getAnimations({ subtree: true }).filter(({ id }) => id === "glide");
      moving.forEach((animation) => animation.cancel());
      const { easing, duration } = springCurve(spring("defaultSpatial"));
      for (const [el, now] of places()) {
        const was = old.get(el);
        if (!was?.width || !now.width) continue;
        const [x, y] = [was.left - now.left, was.top - now.top];
        if (Math.hypot(x, y) < 1) continue;
        el.animate([{ transform: `translate(${x}px, ${y}px)` }, { transform: "none" }], { id: "glide", duration, easing });
      }
    });
  }
}

/**
 * On an element, before what changes in it: when `key` changes, the elements of `selector` inside glide from their old
 * place to the new one.
 */
export const glide = directive(GlideDirective);
