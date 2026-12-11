---
title: "Badges"
source_url: "https://m3.material.io/components/badges/overview"
lastmod: "2026-02-05"
snapshot_at: "2026-05-21T03:29:14.331Z"
section: "components"
assets:
  - "assets/images/4fb26523ffd8-me8hopxl-01.png"
  - "assets/images/247e030cf778-me8hz0r2-02.png"
---

# Badges

Badges show notifications, counts, or status information on navigation items and icons

## Overview

-   Can contain labels or numbers

-   Two variants: small and large

-   Anchor badges inside the icon bounding box, at the upper trailing edge of the icon

-   Limit content to four characters, including a **+**

-   Keep the default color mapping

![3 icons with badges. 1 is a small dot. 2 is a larger circle with a 1 digit number. 3 is an oval with a 4 digit number.](<https://firebasestorage.googleapis.com/v0/b/design-spec/o/projects%2Fgoogle-material-3%2Fimages%2Fme8hopxl-01.png?alt=media&token=e9840156-17f4-4edf-b69a-eb62bd0b5c5c>)

_Small badge on a navigation item; Large badge on a navigation item; Large badge with max characters on a navigation item_

## Availability & resources

### STATUS_TABLE

| Type                   | Resource                    | Status      | URL                                                                                                             |
|------------------------|-----------------------------|-------------|-----------------------------------------------------------------------------------------------------------------|
| ANDROID_IMPLEMENTATION | Android Views (MDC-Android) | AVAILABLE   | https://github.com/material-components/material-components-android/blob/master/docs/components/BadgeDrawable.md |
| FIGMA                  | Design Kit (Figma)          | AVAILABLE   | https://www.figma.com/community/file/1035203688168086460                                                        |
| LIT_IMPLEMENTATION     | Web                         | UNAVAILABLE |                                                                                                                 |
| JETPACK_IMPLEMENTATION | Jetpack Compose             | AVAILABLE   | https://developer.android.com/develop/ui/compose/components/badges                                              |
| FLUTTER_IMPLEMENTATION | Flutter                     | AVAILABLE   | https://api.flutter.dev/flutter/material/Badge-class.html                                                       |

## Differences from M2

-   Color: New color mappings and compatibility with dynamic color

![Navigation bar showing 4 icons with different badge variants in a bright red color.](<https://firebasestorage.googleapis.com/v0/b/design-spec/o/projects%2Fgoogle-material-3%2Fimages%2Fme8hz0r2-02.png?alt=media&token=579d40e2-1895-4ed4-a074-22f71265f580>)

_Badges have new color mappings_
