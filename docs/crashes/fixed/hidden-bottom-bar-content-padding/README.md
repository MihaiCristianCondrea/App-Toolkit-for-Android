# The end of a tab sits under the system's buttons once the bottom bar hides

**Status:** Fixed in `3.0.0-rc6`. Not a crash: a layout bug in the shell.

**Affects:** Every app that uses `ShellHost` with a bottom bar, up to `3.0.0-rc5`, while `ShellSettings.hideBottomBarOnScroll` is on, which is the default. Found in Smart Cleaner 26.12.29 on December 29, 2026.

## What happens

Scroll a tab until its bottom bar hides. A page that pads itself with `contentPadding()` or `LocalContentPadding` then ends under the system navigation bar. Three-button navigation shows it most, because its bar is taller. In Smart Cleaner, the button of a page asking for storage access sat under Back, Home and Recents.

The page does not have to scroll itself. The bar stays hidden when a pager inside the tab moves on to a short page.

## Cause

`ShellBody` hands its `Scaffold`'s bottom padding to the page as `LocalContentPadding`. While the bottom bar shows, that padding is the bar's height, which includes the system bar. `HideOnScrollBottomBar` shrinks that height to 0 as the bar hides. The `Scaffold` still counts the bar as there, so it does not fall back to its `contentWindowInsets`.

Measured on a page inside `ShellHost`, with a system bar of 48 dp:

| Bottom bar | `LocalContentPadding` bottom | Needed |
|------------|------------------------------|--------|
| shown      | 128 dp                       | 128 dp |
| hidden     | 0 dp                         | 48 dp  |

This contradicts the KDoc of `LocalContentPadding`, which promises "the system navigation bar, and on a tab the bottom navigation bar, the banner and the docked mini player". `ShellBody` already corrects the floating action button and the snackbar for the same case, by the part of `bottomInsets` that `bottomBarHeight` no longer covers.

## What apps did before `3.0.0-rc6`

The shell consumes what its padding covers, so a page can add the rest itself:

- A page that is not a lazy list adds `Modifier.navigationBarsPadding()` after the shell's padding. It adds nothing while the bar shows and the whole system bar once it has gone. `ToolWorkspace` in the sample and `StatusPage` in Smart Cleaner did this.
- A lazy list needs the value for its `contentPadding`. Smart Cleaner's `rememberScrollInsetPadding` reads the consumed insets with `onConsumedWindowInsetsChanged` and adds what is left.

Each new page had to remember this, and the ones that forgot it looked right until the bar hid.

## Fix

`shellContentPadding` in `library/shell` works out the bottom padding of a tab. It takes the larger of what the bars cover and the system navigation bar, so the padding never drops below the system bar. `ShellBody` provides it as `LocalContentPadding` and consumes the same amount. Pages that already add the system bar themselves find nothing left to add, so it is not counted twice.

`PageScaffold` needed no change. It has no bar that hides, and its padding always includes the system bar.

`HiddenBottomBarPaddingTest` measures a page inside `ShellHost` with the bar shown and hidden. It fails without the fix.

## What apps can remove

`Modifier.navigationBarsPadding()` after the shell's padding, and helpers such as `rememberScrollInsetPadding`, are no longer needed on a tab. Leaving them in does no harm.
