# A lazy list crashes with "measure is called on a deactivated node"

* **Status:** Fixed in `3.0.0-rc6` for every screen the shell shows. The bug in Compose UI itself is still open.
* **Issue ID:** `011e39c9c0421f6aeb85cf272c2f2a51`
* **Application:** `com.d4rk.android.apps.apptoolkit` version `26.10.31` (`137261031`)
* **First report:** October 13, 2026

## Behavior and impact

The app closes while a list scrolls or a category opens, because Compose measures a list row that it has already recycled. It is rare and depends on timing. The three reports come from Quick Tools, but any lazy list in any app that uses `ShellHost` was exposed.

## Failure details

```text
java.lang.IllegalArgumentException: measure is called on a deactivated node
    at androidx.compose.ui.node.LookaheadPassDelegate.remeasure(LookaheadPassDelegate.kt:974)
    at androidx.compose.ui.node.LookaheadPassDelegate.onBeforeLayoutChildren(LookaheadPassDelegate.kt:851)
    at androidx.compose.ui.node.LookaheadPassDelegate.layoutChildren(LookaheadPassDelegate.kt:258)
```

The same stack is in both readable logs, from October 17 and October 26. The report from October 13 is obfuscated, and its release mapping is gone.

## Root cause

Two things have to meet:

1. **Compose UI does not skip recycled rows in its lookahead pass.** Before it places a list, `onBeforeLayoutChildren` measures every child that is waiting to be measured. It does not check whether the child was recycled, and `remeasure` throws for one that was. The code is the same in 1.12.1, in 1.13.1 and in AndroidX's main branch on December 30, 2026.
2. **The shell put every screen in a lookahead pass.** `ShellFrame` wrapped all content in a `SharedTransitionLayout`, so that the app bar titles beside a rail could grow into one another. A `SharedTransitionLayout` lays out everything inside it twice, always, also on an upright phone, where that title animation never runs.

The wrapper was added on September 30, 2026. The first report came two weeks later.

Compose UI 1.13.1 fixed a related case: a recycled row now leaves the queue of rows waiting to be measured (`MeasureAndLayoutDelegate.onNodeDeactivated`). The loop in `onBeforeLayoutChildren` does not use that queue, so updating Compose does not fix this crash. Another project [reports the same stack](https://github.com/xjtu-dzhz/dzhz/issues/1038) with the BOM from December 2026.

## Affected area

* **Module:** `:library:shell`, `ShellFrame`
* **Component:** any lazy list, grid or pager on a screen of the shell

## Fix

`ShellFrame` no longer uses a shared transition, so screens are laid out once and the failing code never runs. `Modifier.besideNavigationTitle()` now draws the same animation by uncovering the title, without changing the layout. `BesideNavigationTitleMotion` holds the width that one title hands to the next.

On October 26 the sample also moved the Quick Tools categories from a lazy list to a scrolling column. That stays, but it protected only that screen.

## Verification

* `ContentLayoutPassTest` checks that a tab and a page are never laid out in a lookahead pass, on an upright phone and beside the rail.
* The title animation was recorded frame by frame before and after. The new one uncovers the title the same way, one frame later.
* On a Motorola moto g50 with Android 12, fast scrolling through the three tabs, Components in landscape, and switching pages beside the rail caused no crash.

**The crash was never reproduced on demand.** A test that scrolled, opened, added and removed rows for about 187,000 frames inside a lookahead scope passed on Compose UI 1.13.1. The cause comes from the stack, the Compose source and the dates. If the crash comes back in a version with `3.0.0-rc6` or later, move this record back to `open/`.

## For apps

A `SharedTransitionLayout` or `LookaheadScope` of your own around a lazy list can still crash. Keep the list outside it, or use it only while something moves.

## Timeline

| Date               | What happened                                                                                                                     |
|--------------------|-----------------------------------------------------------------------------------------------------------------------------------|
| September 30, 2026 | `ShellFrame` gets the `SharedTransitionLayout`.                                                                                   |
| October 13, 2026   | First report, from a OnePlus with Android 15, after opening categories in Quick Tools.                                            |
| October 17, 2026   | Same crash on an Android 17 emulator, with a readable stack. 80 category taps and 5 returns from the background do not repeat it. |
| October 26, 2026   | Third report, while scrolling and opening a category. Quick Tools gets its scrolling column.                                      |
| December 30, 2026  | Compose UI 1.13.1 turns out not to fix it. The shared transition is removed.                                                      |

## Artifacts

* [stacktrace.txt](stacktrace.txt), [session.json](session.json) and [device-info.md](device-info.md): October 13
* [emulator-logcat-2026-10-17.txt](emulator-logcat-2026-10-17.txt)
* [logcat-2026-10-26.txt](logcat-2026-10-26.txt)
