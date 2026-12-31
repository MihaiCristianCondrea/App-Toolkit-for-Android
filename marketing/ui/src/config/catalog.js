/**
 * Every tool of the sample, once for all tabs, as its catalogue lists them (ToolkitTileCatalogRepository.kt): the
 * search on any tab goes through all of them in this order. Summaries are the app's strings, shapes and roles are
 * ToolkitTileVisuals.kt's.
 */
export const TOOLS = {
  compass: { title: "Compass", subtitle: "Cardinal directions and azimuth", icon: "explore", shape: "sunny", palette: "teal" },
  bubble_level: { title: "Bubble Level", subtitle: "Level a table, a shelf or a wall", icon: "tools_level", shape: "pill", palette: "teal" },
  flash_dimmer: { title: "Flash Dimmer", subtitle: "Adjust flashlight brightness and access it from Quick Settings", icon: "flashlight_on", shape: "burst", palette: "gold", tile: true },
  morse_sos: { title: "Morse & SOS", subtitle: "Send a message with the torch", icon: "emergency", shape: "cookie_7sided", palette: "red" },
  water_eject: { title: "Water Eject", subtitle: "Play a short speaker tone", icon: "water_drop", shape: "cookie_9sided", palette: "blue" },
  breathing: { title: "Breathe", subtitle: "Start a short guided breathing pause", icon: "favorite", shape: "soft_burst", palette: "orange" },
  material_colors: { title: "Material Colors", subtitle: "Preview the app palette and Android Material You tonal colors", icon: "palette", shape: "soft_burst", palette: "gold" },
  decision_wheel: { title: "Decision Wheel", subtitle: "Spin to choose an option", icon: "rotate_right", shape: "cookie_12sided", palette: "gold" },
  random_number: { title: "Random Number", subtitle: "Pick a whole number, including both limits.", icon: "casino", shape: "gem", palette: "gold" },
  coin_flip: { title: "Coin Flip", subtitle: "Flip heads or tails instantly", icon: "monetization_on", shape: "cookie_12sided", palette: "gold", tile: true },
  dice_roll: { title: "Dice Roll", subtitle: "Roll a six-sided die", icon: "casino", shape: "cookie_12sided", palette: "gold", tile: true },
  bell: { title: "Bell", subtitle: "Shake your phone to ring the bell.", icon: "notifications", shape: "cookie_9sided", palette: "gold" },
  ruler: { title: "Surface Ruler", subtitle: "Measure small objects on your screen.", icon: "square_foot", shape: "cookie_12sided", palette: "gold" },
  protractor: { title: "Protractor", subtitle: "Align the arms to measure an angle.", icon: "architecture", shape: "cookie_9sided", palette: "gold" },
  unit_converter: { title: "Unit Converter", subtitle: "Convert length, mass, temperature, volume and data.", icon: "straighten", shape: "cookie_9sided", palette: "magenta" },
  bill_splitter: { title: "Tip & Bill Splitter", subtitle: "Add a tip and split the bill.", icon: "calculate", shape: "soft_burst", palette: "magenta" },
  counter: { title: "Counter", subtitle: "Increment a quick running count", icon: "dehaze", shape: "flower", palette: "gold", tile: true },
  digit_counter: { title: "Digit Counter", subtitle: "Count the digits in any text", icon: "pin", shape: "gem", palette: "gold" },
  reaction_test: { title: "Reaction Test", subtitle: "Test your visual reflexes with randomized delays", icon: "timer", shape: "cookie_9sided", palette: "gold" },
};
for (const [id, tool] of Object.entries(TOOLS)) tool.id = id;

/** What every tool starts from. Search opens any tool on any tab, so each screen holds them all. */
export const TOOL_DEFAULTS = {
  compassHeading: 312,
  levelRoll: 0.4,
  levelPitch: -0.2,
  levelStanding: false,
  levelUnit: "degrees",
  flashOn: true,
  flashLevel: 3,
  // The torch's maximum level comes from the device: 1 means it cannot dim (on or off only); a Pixel 8 Pro has 45.
  flashMaxLevel: 5,
  sosActive: false,
  morseText: "SOS",
  waterSeconds: 30,
  waterRunning: false,
  breathPhase: "INHALE",
  breathSeconds: 3,
  breathProgress: 0.7,
  wheelText: "Option 1\nOption 2",
  wheelRotation: 0,
  wheelWinner: "",
  wheelSpinning: false,
  randomMin: "1",
  randomMax: "100",
  randomResult: 73,
  coinSide: "Heads",
  diceResult: 5,
  bellMotionAvailable: true,
  bellCapture: false,
  bellShake: false,
  rulerScale: 1,
  rulerSynced: false,
  rulerMarker: 0.52,
  rulerInchMarker: 0.68,
  rulerStart: 0,
  rulerEnd: 0.5,
  rulerInchStart: 0,
  rulerInchEnd: 0.35,
  rulerMovedMarker: "metric",
  rulerMovedRange: "metric",
  rulerUnits: "both",
  rulerEdge: "start",
  rulerFromEnd: false,
  rulerInchSteps: 16,
  rulerAdvanced: false,
  protractorAngle: 45,
  converterCategory: "Length",
  converterInput: "1",
  billAmount: 100,
  billCurrency: "USD",
  billTipEnabled: true,
  tipPercent: 15,
  splitPeople: 4,
  billRound: "exact",
  counterValue: 42,
  digitText: "3.14159265358979",
  reactionPhase: "idle",
  reactionAutoStart: false,
  reactionLast: 231,
  reactionBest: 214,
  reactionAverage: 246,
  reactionHistory: [],
  reactionRound: 0,
  addedTiles: {},
};

/** What stops when a tool's sheet closes. */
export const TOOL_CLOSED = {
  waterRunning: false,
  waterSeconds: 30,
  sosActive: false,
  wheelSpinning: false,
  bellMotionAvailable: true,
  bellCapture: false,
  bellShake: false,
  reactionAutoStart: false,
};

/** The accent of a section: its tools' own when they share one. */
export const sectionAccent = (ids) => {
  const palettes = new Set(ids.map((id) => TOOLS[id].palette));
  return palettes.size === 1 ? [...palettes][0] : "gold";
};

/** The developer's other apps, as the sample's catalogue lists them; Smart Cleaner shows as installed. */
export const MORE_APPS = [
  { name: "Smart Cleaner", category: "Tools", description: "Find what takes up space and choose what to remove.", icon: "app-icons/smart-cleaner.svg", installed: true },
  { name: "Android Insider", category: "News & Magazines", description: "News, guides and tips about Android, every day.", icon: "app-icons/android-insider.svg", installed: false },
];
