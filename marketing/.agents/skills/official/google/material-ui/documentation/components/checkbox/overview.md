---
title: "Checkbox"
source_url: "https://m3.material.io/components/checkbox/overview"
lastmod: "2026-05-18"
snapshot_at: "2026-05-21T03:29:14.331Z"
section: "components"
assets:
  - "assets/images/83a2f23718a1-mcyjgb31-01.png"
  - "assets/images/4d4b6d98cf20-mab66psf-2.png"
  - "assets/images/836530bc6d08-mab66tlq-3.png"
---

# Checkbox

Checkboxes let users select one or more items from a list, or turn an item on or off

## Overview

-   Use checkboxes (instead of switches or radio buttons) if multiple options can be selected from a list
-   Label should be scannable
-   Selected items are more prominent than unselected items

![3 checkboxes in a diagram demonstrating all three states.](<https://firebasestorage.googleapis.com/v0/b/design-spec/o/projects%2Fgoogle-material-3%2Fimages%2Fmcyjgb31-01.png?alt=media&token=c0a1a399-2957-49d2-96cf-9dc729961c04>)

_Unselected, selected (hover), and indeterminate checkboxes_

## Availability & resources

### STATUS_TABLE

| Type                   | Resource                    | Status    | URL                                                                                                        |
|------------------------|-----------------------------|-----------|------------------------------------------------------------------------------------------------------------|
| ANDROID_IMPLEMENTATION | Android Views (MDC-Android) | AVAILABLE | https://github.com/material-components/material-components-android/blob/master/docs/components/Checkbox.md |
| LIT_IMPLEMENTATION     | Web                         | AVAILABLE | https://github.com/material-components/material-web/blob/main/docs/components/checkbox.md                  |
| JETPACK_IMPLEMENTATION | Jetpack Compose             | AVAILABLE | https://developer.android.com/develop/ui/compose/components/checkbox                                       |
| FLUTTER_IMPLEMENTATION | Flutter                     | AVAILABLE | https://api.flutter.dev/flutter/material/Checkbox-class.html                                               |
| FIGMA                  | Design Kit (Figma)          | AVAILABLE | https://www.figma.com/community/file/1035203688168086460                                                   |

## Differences from M2

-   Color: New color mappings and compatibility with dynamic color

-   States: New indeterminate states as well as error states for unselected, selected, and indeterminate

![Color mapping of a checkbox in M2. ](<https://firebasestorage.googleapis.com/v0/b/design-spec/o/projects%2Fgoogle-material-3%2Fimages%2Fmab66psf-2.png?alt=media&token=fadcebcc-29a3-4085-8fa0-d922c32e0670>)

_M2_

![Color mapping of a checkbox in M3 with new color.](<https://firebasestorage.googleapis.com/v0/b/design-spec/o/projects%2Fgoogle-material-3%2Fimages%2Fmab66tlq-3.png?alt=media&token=fbb69b91-a08c-45f0-9f2e-4b6651b571db>)

_M3_
