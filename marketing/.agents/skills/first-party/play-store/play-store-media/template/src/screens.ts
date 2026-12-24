// What each screenshot mounts from the UI kit (marketing/ui/src/screens): a real screen in a real state. Copy is in
// strings/<locale>.json.
export const SCREENS: Record<string, [string, Record<string, unknown>]> = {
  // The storage card and four recommended tools, without the ones that carry another company's name.
  dashboard: ["dashboard", { cleaned: "1.24 GB", free: 62, priority: ["large-files", "gallery-cleaner", "duplicates", "apks"] }],
  // Quick Clean halfway through: 55 percent scanning progress with Blebble sweeping and cleaned items.
  "quick-clean": [
    "quick-clean",
    {
      phase: "scanning",
      progress: 0.55,
      running: false,
      showFeedback: false,
    },
  ],
  // The Gallery Review Hub: the saved review to resume and the scopes to start a new one in.
  "gallery-hub": ["gallery-hub", {}],
  // The swipe screen mid-swipe to stage an item for deletion, the next photo peeking behind it.
  "gallery-cleaner": ["gallery-cleaner", { phase: "review", index: 0, drag: -0.28 }],
  // The Storage Analyzer: the Dashboard's storage breakdown sheet, the pie and what each category uses.
  "storage-breakdown": ["dashboard", { cleaned: "1.24 GB", free: 62, showStorageSheet: true }],
  // The recommended strategy: one original kept per group, the other copies selected.
  duplicates: ["duplicates", {}],
  // The biggest files first, two of them checked.
  "large-files": ["large-files", { checked: [0, 1], expanded: -1 }],
  "image-optimizer": ["image-optimizer", {}],
  "metadata-sanitizer": ["metadata-sanitizer", {}],
  // With usage access, so sizes and last use show and the permission sheet stays away.
  "app-manager": ["app-manager", { usageAccess: true, usageSheetDismissed: true }],
  "system-monitor": ["system-monitor", {}],
};
