---
title: "Split buttons"
source_url: "https://m3.material.io/components/split-button/specs"
lastmod: "2026-02-05"
snapshot_at: "2026-05-21T03:29:14.331Z"
section: "components"
assets:
  - "assets/images/73b51fe13afa-ma3o4mdr-1-3P.png"
  - "assets/images/52851f14611f-ma3o55u8-2-3P.png"
  - "assets/images/f20a87ca8fe3-ma3o642r-3-3P.png"
  - "assets/images/bffadcabdca0-ma3o6fum-4-3P.png"
  - "assets/images/0d86f0708560-ma3oa90h-5-3P.png"
  - "assets/images/e440206d783e-ma3oaphp-6-3P.png"
  - "assets/images/da447c8cc759-ma3ob3p2-7-3P.png"
  - "assets/images/fc385185ceda-ma5hz28q-8-3P.png"
  - "assets/images/3f6dad905322-ma3ocky0-9-3P.png"
---

# Split buttons

Split buttons open a menu to give people more options related to an action

## Specs

## Variants

![1 type of split button.](<https://firebasestorage.googleapis.com/v0/b/design-spec/o/projects%2Fm3%2Fimages%2Fma3o4mdr-1-3P.png?alt=media&token=1ccc3f10-8e6e-42e6-b8b8-1c0c728e68e2>)

_/_

| Variant      | M3  | M3 Expressive |
|--------------|-----|---------------|
| Split button | \-- | Available     |

## Configurations

![4 colors and 5 sizes of split buttons.](<https://firebasestorage.googleapis.com/v0/b/design-spec/o/projects%2Fm3%2Fimages%2Fma3o55u8-2-3P.png?alt=media&token=9bebc1e1-45eb-4425-853d-06e6a5182a32>)

_Color configurations: Elevated, filled, tonal, outlined; Size configurations: XS, S, M, L, XL_

| Category | Configuration                     | M3  | M3 Expressive |
|----------|-----------------------------------|-----|---------------|
| Size     | XS, S, M, L, XL                   | \-- | Available     |
| Color    | Elevated, filled, tonal, outlined | \-- | Available     |

## Tokens & specs

Use the table's menu to select a token set. Split button token sets are organized by size. [Learn about design tokens](https://m3.material.io/m3/pages/design-tokens/overview/)

### TOKEN_TABLE

Component: Split buttons

Configured context tags: None, Medium contrast, Default, High contrast, Compose, 3P, Web, Android, Dark, Light

#### Token sets

| Token set                    | Name                        | Type      | Tokens | Description               |
|------------------------------|-----------------------------|-----------|--------|---------------------------|
| Split button - Size - Xsmall | md.comp.split-button.xsmall | COMPONENT | 13     | For XS split buttons.     |
| Split button - Size - Small  | md.comp.split-button.small  | COMPONENT | 12     | For small split buttons.  |
| Split button - Size - Medium | md.comp.split-button.medium | COMPONENT | 12     | For medium split buttons. |
| Split button - Size - Large  | md.comp.split-button.large  | COMPONENT | 12     | For large split buttons.  |
| Split button - Size - Xlarge | md.comp.split-button.xlarge | COMPONENT | 12     | For XL split buttons.     |

#### Split button - Size - Xsmall (md.comp.split-button.xsmall)

For XS split buttons.

| Token                                                                         | Type   | Group | Value                                   | Context values | Description |
|-------------------------------------------------------------------------------|--------|-------|-----------------------------------------|----------------|-------------|
| md.comp.split-button.xsmall.container.height                                  | LENGTH |       | 32dp                                    |                |             |
| md.comp.split-button.xsmall.between-space                                     | LENGTH |       | 2dp                                     |                |             |
| md.comp.split-button.xsmall.container.shape                                   | SHAPE  |       | `md.sys.shape.corner.full`              |                |             |
| md.comp.split-button.xsmall.inner-corner.corner-size                          | SHAPE  |       | `md.sys.shape.corner-value.extra-small` |                |             |
| md.comp.split-button.xsmall.outer-corner.corner-size                          | LENGTH |       | 50 percent                              |                |             |
| md.comp.split-button.xsmall.leading-button.leading-space                      | LENGTH |       | 12dp                                    |                |             |
| md.comp.split-button.xsmall.leading-button.trailing-space                     | LENGTH |       | 10dp                                    |                |             |
| md.comp.split-button.xsmall.trailing-button.icon.size                         | LENGTH |       | 22dp                                    |                |             |
| md.comp.split-button.xsmall.trailing-button.leading-space                     | LENGTH |       | 13dp                                    |                |             |
| md.comp.split-button.xsmall.trailing-button.trailing-space                    | LENGTH |       | 13dp                                    |                |             |
| md.comp.split-button.xsmall.inner-corner.hovered.corner-size                  | SHAPE  |       | `md.sys.shape.corner-value.small`       |                |             |
| md.comp.split-button.xsmall.inner-corner.pressed.corner-size                  | SHAPE  |       | `md.sys.shape.corner-value.small`       |                |             |
| md.comp.split-button.xsmall.trailing-button.inner-corner.selected.corner-size | LENGTH |       | 50 percent                              |                |             |

#### Split button - Size - Small (md.comp.split-button.small)

For small split buttons.

| Token                                                                        | Type   | Group | Value                                   | Context values | Description |
|------------------------------------------------------------------------------|--------|-------|-----------------------------------------|----------------|-------------|
| md.comp.split-button.small.container.height                                  | LENGTH |       | 40dp                                    |                |             |
| md.comp.split-button.small.between-space                                     | LENGTH |       | 2dp                                     |                |             |
| md.comp.split-button.small.container.shape                                   | SHAPE  |       | `md.sys.shape.corner.full`              |                |             |
| md.comp.split-button.small.inner-corner.corner-size                          | SHAPE  |       | `md.sys.shape.corner-value.extra-small` |                |             |
| md.comp.split-button.small.leading-button.leading-space                      | LENGTH |       | 16dp                                    |                |             |
| md.comp.split-button.small.leading-button.trailing-space                     | LENGTH |       | 12dp                                    |                |             |
| md.comp.split-button.small.trailing-button.icon.size                         | LENGTH |       | 22dp                                    |                |             |
| md.comp.split-button.small.trailing-button.leading-space                     | LENGTH |       | 13dp                                    |                |             |
| md.comp.split-button.small.trailing-button.trailing-space                    | LENGTH |       | 13dp                                    |                |             |
| md.comp.split-button.small.inner-corner.hovered.corner-size                  | SHAPE  |       | `md.sys.shape.corner-value.medium`      |                |             |
| md.comp.split-button.small.inner-corner.pressed.corner-size                  | SHAPE  |       | `md.sys.shape.corner-value.medium`      |                |             |
| md.comp.split-button.small.trailing-button.inner-corner.selected.corner-size | LENGTH |       | 50 percent                              |                |             |

#### Split button - Size - Medium (md.comp.split-button.medium)

For medium split buttons.

| Token                                                                         | Type   | Group | Value                                   | Context values | Description |
|-------------------------------------------------------------------------------|--------|-------|-----------------------------------------|----------------|-------------|
| md.comp.split-button.medium.container.height                                  | LENGTH |       | 56dp                                    |                |             |
| md.comp.split-button.medium.between-space                                     | LENGTH |       | 2dp                                     |                |             |
| md.comp.split-button.medium.container.shape                                   | SHAPE  |       | `md.sys.shape.corner.full`              |                |             |
| md.comp.split-button.medium.inner-corner.corner-size                          | SHAPE  |       | `md.sys.shape.corner-value.extra-small` |                |             |
| md.comp.split-button.medium.leading-button.leading-space                      | LENGTH |       | 24dp                                    |                |             |
| md.comp.split-button.medium.leading-button.trailing-space                     | LENGTH |       | 24dp                                    |                |             |
| md.comp.split-button.medium.trailing-button.icon.size                         | LENGTH |       | 26dp                                    |                |             |
| md.comp.split-button.medium.trailing-button.leading-space                     | LENGTH |       | 15dp                                    |                |             |
| md.comp.split-button.medium.trailing-button.trailing-space                    | LENGTH |       | 15dp                                    |                |             |
| md.comp.split-button.medium.inner-corner.hovered.corner-size                  | SHAPE  |       | `md.sys.shape.corner-value.medium`      |                |             |
| md.comp.split-button.medium.inner-corner.pressed.corner-size                  | SHAPE  |       | `md.sys.shape.corner-value.medium`      |                |             |
| md.comp.split-button.medium.trailing-button.inner-corner.selected.corner-size | LENGTH |       | 50 percent                              |                |             |

#### Split button - Size - Large (md.comp.split-button.large)

For large split buttons.

| Token                                                                        | Type   | Group | Value                                       | Context values | Description |
|------------------------------------------------------------------------------|--------|-------|---------------------------------------------|----------------|-------------|
| md.comp.split-button.large.container.height                                  | LENGTH |       | 96dp                                        |                |             |
| md.comp.split-button.large.between-space                                     | LENGTH |       | 2dp                                         |                |             |
| md.comp.split-button.large.container.shape                                   | SHAPE  |       | `md.sys.shape.corner.full`                  |                |             |
| md.comp.split-button.large.inner-corner.corner-size                          | SHAPE  |       | `md.sys.shape.corner-value.small`           |                |             |
| md.comp.split-button.large.leading-button.leading-space                      | LENGTH |       | 48dp                                        |                |             |
| md.comp.split-button.large.leading-button.trailing-space                     | LENGTH |       | 48dp                                        |                |             |
| md.comp.split-button.large.trailing-button.icon.size                         | LENGTH |       | 38dp                                        |                |             |
| md.comp.split-button.large.trailing-button.leading-space                     | LENGTH |       | 29dp                                        |                |             |
| md.comp.split-button.large.trailing-button.trailing-space                    | LENGTH |       | 29dp                                        |                |             |
| md.comp.split-button.large.inner-corner.hovered.corner-size                  | SHAPE  |       | `md.sys.shape.corner-value.large-increased` |                |             |
| md.comp.split-button.large.inner-corner.pressed.corner-size                  | SHAPE  |       | `md.sys.shape.corner-value.large-increased` |                |             |
| md.comp.split-button.large.trailing-button.inner-corner.selected.corner-size | LENGTH |       | 50 percent                                  |                |             |

#### Split button - Size - Xlarge (md.comp.split-button.xlarge)

For XL split buttons.

| Token                                                                         | Type   | Group | Value                                       | Context values | Description |
|-------------------------------------------------------------------------------|--------|-------|---------------------------------------------|----------------|-------------|
| md.comp.split-button.xlarge.container.height                                  | LENGTH |       | 136dp                                       |                |             |
| md.comp.split-button.xlarge.between-space                                     | LENGTH |       | 2dp                                         |                |             |
| md.comp.split-button.xlarge.container.shape                                   | SHAPE  |       | `md.sys.shape.corner.full`                  |                |             |
| md.comp.split-button.xlarge.inner-corner.corner-size                          | SHAPE  |       | `md.sys.shape.corner-value.medium`          |                |             |
| md.comp.split-button.xlarge.leading-button.leading-space                      | LENGTH |       | 64dp                                        |                |             |
| md.comp.split-button.xlarge.leading-button.trailing-space                     | LENGTH |       | 64dp                                        |                |             |
| md.comp.split-button.xlarge.trailing-button.icon.size                         | LENGTH |       | 50dp                                        |                |             |
| md.comp.split-button.xlarge.trailing-button.leading-space                     | LENGTH |       | 43dp                                        |                |             |
| md.comp.split-button.xlarge.trailing-button.trailing-space                    | LENGTH |       | 43dp                                        |                |             |
| md.comp.split-button.xlarge.inner-corner.hovered.corner-size                  | SHAPE  |       | `md.sys.shape.corner-value.large-increased` |                |             |
| md.comp.split-button.xlarge.inner-corner.pressed.corner-size                  | SHAPE  |       | `md.sys.shape.corner-value.large-increased` |                |             |
| md.comp.split-button.xlarge.trailing-button.inner-corner.selected.corner-size | LENGTH |       | 50 percent                                  |                |             |

## Anatomy

![4 elements of a split button.](<https://firebasestorage.googleapis.com/v0/b/design-spec/o/projects%2Fm3%2Fimages%2Fma3o642r-3-3P.png?alt=media&token=01e1f664-be22-431f-adae-f93b4adba0d0>)

_Leading button; Icon; Label text; Trailing button_

The leading button in split buttons can have an icon, label text, or both. The trailing button should always have a menu icon.

![3 customizations of the leading button in the split button.](<https://firebasestorage.googleapis.com/v0/b/design-spec/o/projects%2Fm3%2Fimages%2Fma3o6fum-4-3P.png?alt=media&token=97f5490e-2d3f-47fc-af1b-146fa020f08f>)

_Label + icon; Label; Icon_

## Color

Color values are implemented through design tokens. For designers, this means working with color values that correspond with tokens; in implementation, a color value will be a token that references a value.

Split buttons use the same color schemes as standard buttons. However, unlike toggle buttons, the split button color doesn’t change when selected—only a state layer is applied.

Split buttons use the same colors and state layers as buttons, shown in the following token module. [Go to buttons](../buttons/overview.md) for more details.

![4 color roles of the split button when unselected and selected in light and dark theme.](<https://firebasestorage.googleapis.com/v0/b/design-spec/o/projects%2Fm3%2Fimages%2Fma3oa90h-5-3P.png?alt=media&token=e3ae73ad-cbc5-4cd7-adc7-d947456fd70b>)

_A: Unselected, B: Selected trailing icon / Elevated; Filled; Tonal; Outlined_

### TOKEN_TABLE

Component: Split buttons

Configured context tags: None, Medium contrast, Default, High contrast, 3P, Android, Dark, Light

#### Token sets

| Token set                 | Name                    | Type      | Tokens | Description           |
|---------------------------|-------------------------|-----------|--------|-----------------------|
| Button - Color - Elevated | md.comp.button.elevated | COMPONENT | 51     | For elevated buttons. |
| Button - Color - Filled   | md.comp.button.filled   | COMPONENT | 51     | For filled buttons.   |
| Button - Color - Tonal    | md.comp.button.tonal    | COMPONENT | 51     | For tonal buttons.    |
| Button - Color - Outlined | md.comp.button.outlined | COMPONENT | 52     | For outlined buttons. |

#### Button - Color - Elevated (md.comp.button.elevated)

For elevated buttons.

| Token                                                        | Type      | Group    | Value                                      | Context values | Description                       |
|--------------------------------------------------------------|-----------|----------|--------------------------------------------|----------------|-----------------------------------|
| md.comp.button.elevated.container.color                      | COLOR     | Enabled  | `md.sys.color.surface-container-low`       |                |                                   |
| md.comp.button.elevated.unselected.container.color           | COLOR     | Enabled  | `md.sys.color.surface-container-low`       |                |                                   |
| md.comp.button.elevated.selected.container.color             | COLOR     | Enabled  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.container.shadow-color               | COLOR     | Enabled  | `md.sys.color.shadow`                      |                |                                   |
| md.comp.button.elevated.container.elevation                  | ELEVATION | Enabled  | `md.sys.elevation.level1`                  |                |                                   |
| md.comp.button.elevated.label-text.color                     | COLOR     | Enabled  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.unselected.label-text.color          | COLOR     | Enabled  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.selected.label-text.color            | COLOR     | Enabled  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.elevated.icon.color                           | COLOR     | Enabled  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.unselected.icon.color                | COLOR     | Enabled  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.selected.icon.color                  | COLOR     | Enabled  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.elevated.disabled.container.color             | COLOR     | Disabled | `md.sys.color.on-surface`                  |                |                                   |
| md.comp.button.elevated.disabled.container.opacity           | OPACITY   | Disabled | 0.1                                        |                |                                   |
| md.comp.button.elevated.disabled.container.elevation         | ELEVATION | Disabled | `md.sys.elevation.level0`                  |                |                                   |
| md.comp.button.elevated.disabled.label-text.color            | COLOR     | Disabled | `md.sys.color.on-surface`                  |                |                                   |
| md.comp.button.elevated.disabled.label-text.opacity          | OPACITY   | Disabled | 0.38                                       |                |                                   |
| md.comp.button.elevated.disabled.icon.color                  | COLOR     | Disabled | `md.sys.color.on-surface`                  |                |                                   |
| md.comp.button.elevated.disabled.icon.opacity                | OPACITY   | Disabled | 0.38                                       |                |                                   |
| md.comp.button.elevated.hovered.state-layer.color            | COLOR     | Hovered  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.unselected.hovered.state-layer.color | COLOR     | Hovered  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.selected.hovered.state-layer.color   | COLOR     | Hovered  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.elevated.hovered.state-layer.opacity          | OPACITY   | Hovered  | `md.sys.state.hover.state-layer-opacity`   |                |                                   |
| md.comp.button.elevated.hovered.container.elevation          | ELEVATION | Hovered  | `md.sys.elevation.level2`                  |                | No longer part of the design spec |
| md.comp.button.elevated.hovered.label-text.color             | COLOR     | Hovered  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.unselected.hovered.label-text.color  | COLOR     | Hovered  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.selected.hovered.label-text.color    | COLOR     | Hovered  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.elevated.hovered.icon.color                   | COLOR     | Hovered  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.unselected.hovered.icon.color        | COLOR     | Hovered  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.selected.hovered.icon.color          | COLOR     | Hovered  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.elevated.focused.state-layer.color            | COLOR     | Focused  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.unselected.focused.state-layer.color | COLOR     | Focused  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.selected.focused.state-layer.color   | COLOR     | Focused  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.elevated.focused.state-layer.opacity          | OPACITY   | Focused  | `md.sys.state.focus.state-layer-opacity`   |                |                                   |
| md.comp.button.elevated.focused.container.elevation          | ELEVATION | Focused  | `md.sys.elevation.level1`                  |                |                                   |
| md.comp.button.elevated.focused.label-text.color             | COLOR     | Focused  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.unselected.focused.label-text.color  | COLOR     | Focused  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.selected.focused.label-text.color    | COLOR     | Focused  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.elevated.focused.icon.color                   | COLOR     | Focused  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.unselected.focused.icon.color        | COLOR     | Focused  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.selected.focused.icon.color          | COLOR     | Focused  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.elevated.pressed.state-layer.color            | COLOR     | Pressed  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.unselected.pressed.state-layer.color | COLOR     | Pressed  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.selected.pressed.state-layer.color   | COLOR     | Pressed  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.elevated.pressed.state-layer.opacity          | OPACITY   | Pressed  | `md.sys.state.pressed.state-layer-opacity` |                |                                   |
| md.comp.button.elevated.pressed.container.elevation          | ELEVATION | Pressed  | `md.sys.elevation.level1`                  |                |                                   |
| md.comp.button.elevated.pressed.label-text.color             | COLOR     | Pressed  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.unselected.pressed.label-text.color  | COLOR     | Pressed  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.selected.pressed.label-text.color    | COLOR     | Pressed  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.elevated.pressed.icon.color                   | COLOR     | Pressed  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.unselected.pressed.icon.color        | COLOR     | Pressed  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.elevated.selected.pressed.icon.color          | COLOR     | Pressed  | `md.sys.color.on-primary`                  |                |                                   |

#### Button - Color - Filled (md.comp.button.filled)

For filled buttons.

| Token                                                      | Type      | Group    | Value                                      | Context values | Description                       |
|------------------------------------------------------------|-----------|----------|--------------------------------------------|----------------|-----------------------------------|
| md.comp.button.filled.container.color                      | COLOR     | Enabled  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.filled.unselected.container.color           | COLOR     | Enabled  | `md.sys.color.surface-container`           |                |                                   |
| md.comp.button.filled.selected.container.color             | COLOR     | Enabled  | `md.sys.color.primary`                     |                |                                   |
| md.comp.button.filled.container.shadow-color               | COLOR     | Enabled  | `md.sys.color.shadow`                      |                |                                   |
| md.comp.button.filled.container.elevation                  | ELEVATION | Enabled  | `md.sys.elevation.level0`                  |                |                                   |
| md.comp.button.filled.label-text.color                     | COLOR     | Enabled  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.filled.unselected.label-text.color          | COLOR     | Enabled  | `md.sys.color.on-surface-variant`          |                |                                   |
| md.comp.button.filled.selected.label-text.color            | COLOR     | Enabled  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.filled.icon.color                           | COLOR     | Enabled  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.filled.unselected.icon.color                | COLOR     | Enabled  | `md.sys.color.on-surface-variant`          |                |                                   |
| md.comp.button.filled.selected.icon.color                  | COLOR     | Enabled  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.filled.disabled.container.color             | COLOR     | Disabled | `md.sys.color.on-surface`                  |                |                                   |
| md.comp.button.filled.disabled.container.opacity           | OPACITY   | Disabled | 0.1                                        |                |                                   |
| md.comp.button.filled.disabled.container.elevation         | ELEVATION | Disabled | `md.sys.elevation.level0`                  |                |                                   |
| md.comp.button.filled.disabled.label-text.color            | COLOR     | Disabled | `md.sys.color.on-surface`                  |                |                                   |
| md.comp.button.filled.disabled.label-text.opacity          | OPACITY   | Disabled | 0.38                                       |                |                                   |
| md.comp.button.filled.disabled.icon.color                  | COLOR     | Disabled | `md.sys.color.on-surface`                  |                |                                   |
| md.comp.button.filled.disabled.icon.opacity                | OPACITY   | Disabled | 0.38                                       |                |                                   |
| md.comp.button.filled.hovered.state-layer.color            | COLOR     | Hovered  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.filled.unselected.hovered.state-layer.color | COLOR     | Hovered  | `md.sys.color.on-surface-variant`          |                |                                   |
| md.comp.button.filled.selected.hovered.state-layer.color   | COLOR     | Hovered  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.filled.hovered.state-layer.opacity          | OPACITY   | Hovered  | `md.sys.state.hover.state-layer-opacity`   |                |                                   |
| md.comp.button.filled.hovered.container.elevation          | ELEVATION | Hovered  | `md.sys.elevation.level1`                  |                | No longer part of the design spec |
| md.comp.button.filled.hovered.label-text.color             | COLOR     | Hovered  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.filled.unselected.hovered.label-text.color  | COLOR     | Hovered  | `md.sys.color.on-surface-variant`          |                |                                   |
| md.comp.button.filled.selected.hovered.label-text.color    | COLOR     | Hovered  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.filled.hovered.icon.color                   | COLOR     | Hovered  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.filled.unselected.hovered.icon.color        | COLOR     | Hovered  | `md.sys.color.on-surface-variant`          |                |                                   |
| md.comp.button.filled.selected.hovered.icon.color          | COLOR     | Hovered  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.filled.focused.state-layer.color            | COLOR     | Focused  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.filled.unselected.focused.state-layer.color | COLOR     | Focused  | `md.sys.color.on-surface-variant`          |                |                                   |
| md.comp.button.filled.selected.focused.state-layer.color   | COLOR     | Focused  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.filled.focused.state-layer.opacity          | OPACITY   | Focused  | `md.sys.state.focus.state-layer-opacity`   |                |                                   |
| md.comp.button.filled.focused.container.elevation          | ELEVATION | Focused  | `md.sys.elevation.level0`                  |                |                                   |
| md.comp.button.filled.focused.label-text.color             | COLOR     | Focused  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.filled.unselected.focused.label-text.color  | COLOR     | Focused  | `md.sys.color.on-surface-variant`          |                |                                   |
| md.comp.button.filled.selected.focused.label-text.color    | COLOR     | Focused  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.filled.focused.icon.color                   | COLOR     | Focused  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.filled.unselected.focused.icon.color        | COLOR     | Focused  | `md.sys.color.on-surface-variant`          |                |                                   |
| md.comp.button.filled.selected.focused.icon.color          | COLOR     | Focused  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.filled.pressed.state-layer.color            | COLOR     | Pressed  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.filled.unselected.pressed.state-layer.color | COLOR     | Pressed  | `md.sys.color.on-surface-variant`          |                |                                   |
| md.comp.button.filled.selected.pressed.state-layer.color   | COLOR     | Pressed  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.filled.pressed.state-layer.opacity          | OPACITY   | Pressed  | `md.sys.state.pressed.state-layer-opacity` |                |                                   |
| md.comp.button.filled.pressed.container.elevation          | ELEVATION | Pressed  | `md.sys.elevation.level0`                  |                |                                   |
| md.comp.button.filled.pressed.label-text.color             | COLOR     | Pressed  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.filled.unselected.pressed.label-text.color  | COLOR     | Pressed  | `md.sys.color.on-surface-variant`          |                |                                   |
| md.comp.button.filled.selected.pressed.label-text.color    | COLOR     | Pressed  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.filled.pressed.icon.color                   | COLOR     | Pressed  | `md.sys.color.on-primary`                  |                |                                   |
| md.comp.button.filled.unselected.pressed.icon.color        | COLOR     | Pressed  | `md.sys.color.on-surface-variant`          |                |                                   |
| md.comp.button.filled.selected.pressed.icon.color          | COLOR     | Pressed  | `md.sys.color.on-primary`                  |                |                                   |

#### Button - Color - Tonal (md.comp.button.tonal)

For tonal buttons.

| Token                                                     | Type      | Group    | Value                                      | Context values | Description                       |
|-----------------------------------------------------------|-----------|----------|--------------------------------------------|----------------|-----------------------------------|
| md.comp.button.tonal.container.color                      | COLOR     | Enabled  | `md.sys.color.secondary-container`         |                |                                   |
| md.comp.button.tonal.unselected.container.color           | COLOR     | Enabled  | `md.sys.color.secondary-container`         |                |                                   |
| md.comp.button.tonal.selected.container.color             | COLOR     | Enabled  | `md.sys.color.secondary`                   |                |                                   |
| md.comp.button.tonal.container.shadow-color               | COLOR     | Enabled  | `md.sys.color.shadow`                      |                |                                   |
| md.comp.button.tonal.container.elevation                  | ELEVATION | Enabled  | `md.sys.elevation.level0`                  |                |                                   |
| md.comp.button.tonal.label-text.color                     | COLOR     | Enabled  | `md.sys.color.on-secondary-container`      |                |                                   |
| md.comp.button.tonal.unselected.label-text.color          | COLOR     | Enabled  | `md.sys.color.on-secondary-container`      |                |                                   |
| md.comp.button.tonal.selected.label-text.color            | COLOR     | Enabled  | `md.sys.color.on-secondary`                |                |                                   |
| md.comp.button.tonal.icon.color                           | COLOR     | Enabled  | `md.sys.color.on-secondary-container`      |                |                                   |
| md.comp.button.tonal.unselected.icon.color                | COLOR     | Enabled  | `md.sys.color.on-secondary-container`      |                |                                   |
| md.comp.button.tonal.selected.icon.color                  | COLOR     | Enabled  | `md.sys.color.on-secondary`                |                |                                   |
| md.comp.button.tonal.disabled.container.color             | COLOR     | Disabled | `md.sys.color.on-surface`                  |                |                                   |
| md.comp.button.tonal.disabled.container.opacity           | OPACITY   | Disabled | 0.1                                        |                |                                   |
| md.comp.button.tonal.disabled.container.elevation         | ELEVATION | Disabled | `md.sys.elevation.level0`                  |                |                                   |
| md.comp.button.tonal.disabled.label-text.color            | COLOR     | Disabled | `md.sys.color.on-surface`                  |                |                                   |
| md.comp.button.tonal.disabled.label-text.opacity          | OPACITY   | Disabled | 0.38                                       |                |                                   |
| md.comp.button.tonal.disabled.icon.color                  | COLOR     | Disabled | `md.sys.color.on-surface`                  |                |                                   |
| md.comp.button.tonal.disabled.icon.opacity                | OPACITY   | Disabled | 0.38                                       |                |                                   |
| md.comp.button.tonal.hovered.state-layer.color            | COLOR     | Hovered  | `md.sys.color.on-secondary-container`      |                |                                   |
| md.comp.button.tonal.unselected.hovered.state-layer.color | COLOR     | Hovered  | `md.sys.color.on-secondary-container`      |                |                                   |
| md.comp.button.tonal.selected.hovered.state-layer.color   | COLOR     | Hovered  | `md.sys.color.on-secondary`                |                |                                   |
| md.comp.button.tonal.hovered.state-layer.opacity          | OPACITY   | Hovered  | `md.sys.state.hover.state-layer-opacity`   |                |                                   |
| md.comp.button.tonal.hovered.container.elevation          | ELEVATION | Hovered  | `md.sys.elevation.level1`                  |                | No longer part of the design spec |
| md.comp.button.tonal.hovered.label-text.color             | COLOR     | Hovered  | `md.sys.color.on-secondary-container`      |                |                                   |
| md.comp.button.tonal.unselected.hovered.label-text.color  | COLOR     | Hovered  | `md.sys.color.on-secondary-container`      |                |                                   |
| md.comp.button.tonal.selected.hovered.label-text.color    | COLOR     | Hovered  | `md.sys.color.on-secondary`                |                |                                   |
| md.comp.button.tonal.hovered.icon.color                   | COLOR     | Hovered  | `md.sys.color.on-secondary-container`      |                |                                   |
| md.comp.button.tonal.unselected.hovered.icon.color        | COLOR     | Hovered  | `md.sys.color.on-secondary-container`      |                |                                   |
| md.comp.button.tonal.selected.hovered.icon.color          | COLOR     | Hovered  | `md.sys.color.on-secondary`                |                |                                   |
| md.comp.button.tonal.focused.state-layer.color            | COLOR     | Focused  | `md.sys.color.on-secondary-container`      |                |                                   |
| md.comp.button.tonal.unselected.focused.state-layer.color | COLOR     | Focused  | `md.sys.color.on-secondary-container`      |                |                                   |
| md.comp.button.tonal.selected.focused.state-layer.color   | COLOR     | Focused  | `md.sys.color.on-secondary`                |                |                                   |
| md.comp.button.tonal.focused.state-layer.opacity          | OPACITY   | Focused  | `md.sys.state.focus.state-layer-opacity`   |                |                                   |
| md.comp.button.tonal.focused.container.elevation          | ELEVATION | Focused  | `md.sys.elevation.level0`                  |                |                                   |
| md.comp.button.tonal.focused.label-text.color             | COLOR     | Focused  | `md.sys.color.on-secondary-container`      |                |                                   |
| md.comp.button.tonal.unselected.focused.label-text.color  | COLOR     | Focused  | `md.sys.color.on-secondary-container`      |                |                                   |
| md.comp.button.tonal.selected.focused.label-text.color    | COLOR     | Focused  | `md.sys.color.on-secondary`                |                |                                   |
| md.comp.button.tonal.focused.icon.color                   | COLOR     | Focused  | `md.sys.color.on-secondary-container`      |                |                                   |
| md.comp.button.tonal.unselected.focused.icon.color        | COLOR     | Focused  | `md.sys.color.on-secondary-container`      |                |                                   |
| md.comp.button.tonal.selected.focused.icon.color          | COLOR     | Focused  | `md.sys.color.on-secondary`                |                |                                   |
| md.comp.button.tonal.pressed.state-layer.color            | COLOR     | Pressed  | `md.sys.color.on-secondary-container`      |                |                                   |
| md.comp.button.tonal.unselected.pressed.state-layer.color | COLOR     | Pressed  | `md.sys.color.on-secondary-container`      |                |                                   |
| md.comp.button.tonal.selected.pressed.state-layer.color   | COLOR     | Pressed  | `md.sys.color.on-secondary`                |                |                                   |
| md.comp.button.tonal.pressed.state-layer.opacity          | OPACITY   | Pressed  | `md.sys.state.pressed.state-layer-opacity` |                |                                   |
| md.comp.button.tonal.pressed.container.elevation          | ELEVATION | Pressed  | `md.sys.elevation.level0`                  |                |                                   |
| md.comp.button.tonal.pressed.label-text.color             | COLOR     | Pressed  | `md.sys.color.on-secondary-container`      |                |                                   |
| md.comp.button.tonal.unselected.pressed.label-text.color  | COLOR     | Pressed  | `md.sys.color.on-secondary-container`      |                |                                   |
| md.comp.button.tonal.selected.pressed.label-text.color    | COLOR     | Pressed  | `md.sys.color.on-secondary`                |                |                                   |
| md.comp.button.tonal.pressed.icon.color                   | COLOR     | Pressed  | `md.sys.color.on-secondary-container`      |                |                                   |
| md.comp.button.tonal.unselected.pressed.icon.color        | COLOR     | Pressed  | `md.sys.color.on-secondary-container`      |                |                                   |
| md.comp.button.tonal.selected.pressed.icon.color          | COLOR     | Pressed  | `md.sys.color.on-secondary`                |                |                                   |

#### Button - Color - Outlined (md.comp.button.outlined)

For outlined buttons.

| Token                                                        | Type    | Group    | Value                                      | Context values | Description |
|--------------------------------------------------------------|---------|----------|--------------------------------------------|----------------|-------------|
| md.comp.button.outlined.outline.color                        | COLOR   | Enabled  | `md.sys.color.outline-variant`             |                |             |
| md.comp.button.outlined.selected.container.color             | COLOR   | Enabled  | `md.sys.color.inverse-surface`             |                |             |
| md.comp.button.outlined.label-text.color                     | COLOR   | Enabled  | `md.sys.color.on-surface-variant`          |                |             |
| md.comp.button.outlined.unselected.label-text.color          | COLOR   | Enabled  | `md.sys.color.on-surface-variant`          |                |             |
| md.comp.button.outlined.selected.label-text.color            | COLOR   | Enabled  | `md.sys.color.inverse-on-surface`          |                |             |
| md.comp.button.outlined.icon.color                           | COLOR   | Enabled  | `md.sys.color.on-surface-variant`          |                |             |
| md.comp.button.outlined.unselected.icon.color                | COLOR   | Enabled  | `md.sys.color.on-surface-variant`          |                |             |
| md.comp.button.outlined.selected.icon.color                  | COLOR   | Enabled  | `md.sys.color.inverse-on-surface`          |                |             |
| md.comp.button.outlined.disabled.outline.color               | COLOR   | Disabled | `md.sys.color.outline-variant`             |                |             |
| md.comp.button.outlined.unselected.disabled.outline.color    | COLOR   | Disabled | `md.sys.color.outline-variant`             |                |             |
| md.comp.button.outlined.selected.disabled.container.color    | COLOR   | Disabled | `md.sys.color.on-surface`                  |                |             |
| md.comp.button.outlined.disabled.container.opacity           | OPACITY | Disabled | 0.1                                        |                |             |
| md.comp.button.outlined.disabled.label-text.color            | COLOR   | Disabled | `md.sys.color.on-surface`                  |                |             |
| md.comp.button.outlined.disabled.label-text.opacity          | OPACITY | Disabled | 0.38                                       |                |             |
| md.comp.button.outlined.disabled.icon.color                  | COLOR   | Disabled | `md.sys.color.on-surface`                  |                |             |
| md.comp.button.outlined.disabled.icon.opacity                | OPACITY | Disabled | 0.38                                       |                |             |
| md.comp.button.outlined.hovered.state-layer.color            | COLOR   | Hovered  | `md.sys.color.on-surface-variant`          |                |             |
| md.comp.button.outlined.unselected.hovered.state-layer.color | COLOR   | Hovered  | `md.sys.color.on-surface-variant`          |                |             |
| md.comp.button.outlined.selected.hovered.state-layer.color   | COLOR   | Hovered  | `md.sys.color.inverse-on-surface`          |                |             |
| md.comp.button.outlined.hovered.state-layer.opacity          | OPACITY | Hovered  | `md.sys.state.hover.state-layer-opacity`   |                |             |
| md.comp.button.outlined.hovered.outline.color                | COLOR   | Hovered  | `md.sys.color.outline-variant`             |                |             |
| md.comp.button.outlined.unselected.hovered.outline.color     | COLOR   | Hovered  | `md.sys.color.outline-variant`             |                |             |
| md.comp.button.outlined.hovered.label-text.color             | COLOR   | Hovered  | `md.sys.color.on-surface-variant`          |                |             |
| md.comp.button.outlined.unselected.hovered.label-text.color  | COLOR   | Hovered  | `md.sys.color.on-surface-variant`          |                |             |
| md.comp.button.outlined.selected.hovered.label-text.color    | COLOR   | Hovered  | `md.sys.color.inverse-on-surface`          |                |             |
| md.comp.button.outlined.hovered.icon.color                   | COLOR   | Hovered  | `md.sys.color.on-surface-variant`          |                |             |
| md.comp.button.outlined.unselected.hovered.icon.color        | COLOR   | Hovered  | `md.sys.color.on-surface-variant`          |                |             |
| md.comp.button.outlined.selected.hovered.icon.color          | COLOR   | Hovered  | `md.sys.color.inverse-on-surface`          |                |             |
| md.comp.button.outlined.focused.state-layer.color            | COLOR   | Focused  | `md.sys.color.on-surface-variant`          |                |             |
| md.comp.button.outlined.unselected.focused.state-layer.color | COLOR   | Focused  | `md.sys.color.on-surface-variant`          |                |             |
| md.comp.button.outlined.selected.focused.state-layer.color   | COLOR   | Focused  | `md.sys.color.inverse-on-surface`          |                |             |
| md.comp.button.outlined.focused.state-layer.opacity          | OPACITY | Focused  | `md.sys.state.focus.state-layer-opacity`   |                |             |
| md.comp.button.outlined.focused.outline.color                | COLOR   | Focused  | `md.sys.color.outline-variant`             |                |             |
| md.comp.button.outlined.unselected.focused.outline.color     | COLOR   | Focused  | `md.sys.color.outline-variant`             |                |             |
| md.comp.button.outlined.focused.label-text.color             | COLOR   | Focused  | `md.sys.color.on-surface-variant`          |                |             |
| md.comp.button.outlined.unselected.focused.label-text.color  | COLOR   | Focused  | `md.sys.color.on-surface-variant`          |                |             |
| md.comp.button.outlined.selected.focused.label-text.color    | COLOR   | Focused  | `md.sys.color.inverse-on-surface`          |                |             |
| md.comp.button.outlined.focused.icon.color                   | COLOR   | Focused  | `md.sys.color.on-surface-variant`          |                |             |
| md.comp.button.outlined.unselected.focused.icon.color        | COLOR   | Focused  | `md.sys.color.on-surface-variant`          |                |             |
| md.comp.button.outlined.selected.focused.icon.color          | COLOR   | Focused  | `md.sys.color.inverse-on-surface`          |                |             |
| md.comp.button.outlined.pressed.state-layer.color            | COLOR   | Pressed  | `md.sys.color.on-surface-variant`          |                |             |
| md.comp.button.outlined.unselected.pressed.state-layer.color | COLOR   | Pressed  | `md.sys.color.on-surface-variant`          |                |             |
| md.comp.button.outlined.selected.pressed.state-layer.color   | COLOR   | Pressed  | `md.sys.color.inverse-on-surface`          |                |             |
| md.comp.button.outlined.pressed.state-layer.opacity          | OPACITY | Pressed  | `md.sys.state.pressed.state-layer-opacity` |                |             |
| md.comp.button.outlined.pressed.outline.color                | COLOR   | Pressed  | `md.sys.color.outline-variant`             |                |             |
| md.comp.button.outlined.unselected.pressed.outline.color     | COLOR   | Pressed  | `md.sys.color.outline-variant`             |                |             |
| md.comp.button.outlined.pressed.label-text.color             | COLOR   | Pressed  | `md.sys.color.on-surface-variant`          |                |             |
| md.comp.button.outlined.unselected.pressed.label-text.color  | COLOR   | Pressed  | `md.sys.color.on-surface-variant`          |                |             |
| md.comp.button.outlined.selected.pressed.label-text.color    | COLOR   | Pressed  | `md.sys.color.inverse-on-surface`          |                |             |
| md.comp.button.outlined.pressed.icon.color                   | COLOR   | Pressed  | `md.sys.color.on-surface-variant`          |                |             |
| md.comp.button.outlined.unselected.pressed.icon.color        | COLOR   | Pressed  | `md.sys.color.on-surface-variant`          |                |             |
| md.comp.button.outlined.selected.pressed.icon.color          | COLOR   | Pressed  | `md.sys.color.inverse-on-surface`          |                |             |

## States

States are visual representations used to communicate the status of a component or an interactive element. 

Split button states use the same colors and state layers as buttons and icon buttons. Go to those specs for details.

### Leading button shape

The inner corners change shape for hovered, focused, and pressed states.

![5 states of the leading button in the split button.](<https://firebasestorage.googleapis.com/v0/b/design-spec/o/projects%2Fm3%2Fimages%2Fma3oaphp-6-3P.png?alt=media&token=b62c03ab-eed1-43e8-b6cd-14619a24b107>)

_Enabled; Disabled; Hovered; Focused; Pressed, pressed with focus_

### Trailing button shape

The inner corners change shape for hovered, focused, and pressed states, and the icon becomes centered when selected.

![6 states of the trailing menu button in the split button.](<https://firebasestorage.googleapis.com/v0/b/design-spec/o/projects%2Fm3%2Fimages%2Fma3ob3p2-7-3P.png?alt=media&token=26516240-0901-4684-85a7-a42eb3336c7b>)

_Enabled; Disabled; Hovered; Focused; Pressed, pressed with focus; Selected, selected with focus_

## Measurements

Text and icons are optically centered when the buttons are asymmetrical. They’re centered normally when symmetrical.

![Padding and size measurements of the split button.](<https://firebasestorage.googleapis.com/v0/b/design-spec/o/projects%2Fm3%2Fimages%2Fma5hz28q-8-3P.png?alt=media&token=66b410e7-ae0a-4f9a-bf57-d2b1bbb5910d>)

_Menu icon offset when unselected: XS: -1dp from center; S: -1dp from center; M: -2dp from center; L: -3dp from center; XL: -6dp from center_

The inner corner radius changes depending on button sizing. The space should always be 2dp.

![Inner padding and inner corner measurements of the split button.](<https://firebasestorage.googleapis.com/v0/b/design-spec/o/projects%2Fm3%2Fimages%2Fma3ocky0-9-3P.png?alt=media&token=9524b24f-f746-4de8-8544-26ddcae0df17>)

_Extra small 4dp; Small 4dp; Medium 4dp; Large 8dp; Extra large 12dp_
