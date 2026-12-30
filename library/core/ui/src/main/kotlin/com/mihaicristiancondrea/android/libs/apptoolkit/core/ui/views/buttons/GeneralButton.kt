/*
 * Copyright (©) 2026 Mihai-Cristian Condrea
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.icons.AnimatedIcon
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.modifiers.bounceClick
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.extensions.logGa4Event
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.analytics.Ga4EventData
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.buttons.ButtonFeedback
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.ButtonIconPosition
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.ButtonLoadingStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.ButtonMeasurements
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.buttonShapes
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.containerHeight
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.contentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.iconButtonContainerSize
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.iconButtonIconSize
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.iconButtonShapes
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.labelIconSize
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.labelIconSpacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.labelTextStyle

/**
 * Adaptive action button. A nonblank label selects a content button; otherwise [icon] is required.
 * [contentDescription] is optional; for icon-only actions, null marks the icon as decorative. A
 * labelled action uses its visible text unless an explicit description replaces it. Icons beside
 * labels are decorative.
 *
 * Feedback, analytics and icon replay run once per enabled click, before [onClick]. Do not add click
 * feedback at call sites. Null color overrides retain each Material style's defaults, including
 * disabled colors; when only [containerColor] is provided and matches a theme role, [contentColor]
 * derives from it. [iconTint] follows IconSource tinting rules (Lottie must be tintable). Elevated
 * icon-only buttons use a compact ElevatedButton with Material elevation and touch target.
 *
 * [measurements] picks one of the five Material 3 Expressive size classes. Container height, shape,
 * content padding, icon size, icon spacing and label typography all follow it, so a caller chooses a
 * size rather than restating the specification. [shape] still overrides the resting shape when set.
 *
 * [iconSize] pins the glyph to one size instead of scaling it with [measurements]; the container
 * keeps its dimensions. Pass [ButtonDefaults.IconSize] for a row of small actions, such as
 * favourite, share and expand.
 *
 * While [loading], an indeterminate ring in the shape of [loadingStyle] takes the icon's place, at
 * the icon's size and in its color, so the button doesn't resize. A labelled button without an icon
 * makes room for the ring at [iconPosition]. [loading] only changes what is drawn and announced:
 * pass `enabled = false` too when the button must not be pressed again before the work ends.
 *
 * Small icon buttons already hold their 40dp container inside a 48dp touch target, so their size is
 * not set again: that would clamp the touch target.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun GeneralButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: GeneralButtonStyle = GeneralButtonStyle.Filled,
    enabled: Boolean = true,
    label: String? = null,
    icon: IconSource? = null,
    iconPosition: ButtonIconPosition = ButtonIconPosition.Start,
    loading: Boolean = false,
    loadingStyle: ButtonLoadingStyle = ButtonLoadingStyle.Wavy,
    contentDescription: String? = label,
    measurements: ButtonMeasurements = ButtonMeasurements.Small,
    iconSize: Dp? = null,
    iconTint: Color? = null,
    containerColor: Color? = null,
    contentColor: Color? = null,
    shape: Shape? = null,
    feedback: ButtonFeedback = ButtonFeedback(),
    ga4Event: Ga4EventData? = null,
) {
    val telemetry = LocalTelemetry.current
    val hasLabel = !label.isNullOrBlank()
    require(hasLabel || icon != null) { "GeneralButton requires a nonblank label or an icon." }
    val hasIconSlot = icon != null || loading
    val hapticFeedback = LocalHapticFeedback.current
    val view = LocalView.current
    var clickCount by remember { mutableIntStateOf(0) }
    val click = {
        clickCount++
        feedback.performClick(view = view, hapticFeedback = hapticFeedback)
        telemetry.logGa4Event(ga4Event)
        onClick()
    }
    val buttonModifier = modifier.bounceClick(animationEnabled = enabled)
    val content: @Composable () -> Unit = {
        val descriptionOverride = contentDescription?.takeIf { hasLabel && it != label }
        val text: @Composable () -> Unit = {
            if (hasLabel) Text(
                text = label,
                style = measurements.labelTextStyle(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = if (descriptionOverride != null) Modifier.clearAndSetSemantics {
                    this.contentDescription = descriptionOverride
                } else Modifier,
            )
        }
        val image: @Composable () -> Unit = {
            if (hasIconSlot) {
                val glyphSize = iconSize ?: if (hasLabel) {
                    measurements.labelIconSize
                } else {
                    measurements.iconButtonIconSize
                }
                val glyphColor = iconTint ?: LocalContentColor.current
                val glyphDescription = contentDescription.takeUnless { hasLabel }
                if (loading) {
                    ButtonLoadingIndicator(
                        style = loadingStyle,
                        size = glyphSize,
                        color = glyphColor,
                        contentDescription = glyphDescription,
                    )
                } else if (icon != null) {
                    AnimatedIcon(
                        icon = icon,
                        clickCount = clickCount,
                        contentDescription = glyphDescription,
                        modifier = Modifier.size(size = glyphSize),
                        tint = glyphColor,
                    )
                }
            }
        }
        if (iconPosition == ButtonIconPosition.Start) image() else text()
        if (hasLabel && hasIconSlot) Spacer(
            modifier = Modifier.size(size = measurements.labelIconSpacing)
        )
        if (iconPosition == ButtonIconPosition.Start) text() else image()
    }
    val hasColorOverrides = containerColor != null || contentColor != null
    val container = containerColor ?: Color.Unspecified
    val foreground = contentColor
        ?: containerColor?.let { MaterialTheme.colorScheme.contentColorFor(backgroundColor = it) }
        ?: Color.Unspecified
    if (!hasLabel && style != GeneralButtonStyle.Elevated) {
        val iconButtonModifier = if (measurements == ButtonMeasurements.Small) {
            buttonModifier
        } else {
            buttonModifier
                .minimumInteractiveComponentSize()
                .size(size = measurements.iconButtonContainerSize)
        }
        val iconButtonShapes = measurements.iconButtonShapes()
        val defaultColors = when (style) {
            GeneralButtonStyle.Filled -> IconButtonDefaults.filledIconButtonColors()
            GeneralButtonStyle.Tonal -> IconButtonDefaults.filledTonalIconButtonColors()
            GeneralButtonStyle.Outlined -> IconButtonDefaults.outlinedIconButtonColors()
            else -> IconButtonDefaults.iconButtonColors()
        }
        val colors = if (hasColorOverrides) {
            defaultColors.copy(containerColor = container, contentColor = foreground)
        } else {
            defaultColors
        }
        when (style) {
            GeneralButtonStyle.Filled -> FilledIconButton(
                onClick = click,
                modifier = iconButtonModifier,
                enabled = enabled,
                colors = colors,
                shapes = iconButtonShapes,
                content = content,
            )

            GeneralButtonStyle.Tonal -> FilledTonalIconButton(
                onClick = click,
                modifier = iconButtonModifier,
                enabled = enabled,
                colors = colors,
                shapes = iconButtonShapes,
                content = content,
            )

            GeneralButtonStyle.Outlined -> OutlinedIconButton(
                onClick = click,
                modifier = iconButtonModifier,
                enabled = enabled,
                colors = colors,
                shapes = iconButtonShapes,
                content = content,
            )

            else -> IconButton(
                onClick = click,
                modifier = iconButtonModifier,
                enabled = enabled,
                colors = colors,
                shapes = iconButtonShapes,
                content = content,
            )
        }
        return
    }
    val defaultColors = when (style) {
        GeneralButtonStyle.Filled -> ButtonDefaults.buttonColors()
        GeneralButtonStyle.Tonal -> ButtonDefaults.filledTonalButtonColors()
        GeneralButtonStyle.Outlined -> ButtonDefaults.outlinedButtonColors()
        GeneralButtonStyle.Elevated -> ButtonDefaults.elevatedButtonColors()
        GeneralButtonStyle.Text -> ButtonDefaults.textButtonColors()
    }
    val colors = if (hasColorOverrides) {
        defaultColors.copy(containerColor = container, contentColor = foreground)
    } else {
        defaultColors
    }
    val rowContent: @Composable RowScope.() -> Unit = { content() }
    val sizeShapes = measurements.buttonShapes()
    val resolvedShapes = shape?.let { ButtonDefaults.shapes(shape = it) } ?: sizeShapes
    val labelledModifier = buttonModifier.heightIn(min = measurements.containerHeight)
    val labelledContentPadding = measurements.contentPadding(
        hasLeadingIcon = hasIconSlot && iconPosition == ButtonIconPosition.Start,
        hasTrailingIcon = hasIconSlot && iconPosition == ButtonIconPosition.End,
    )
    when (style) {
        GeneralButtonStyle.Filled -> Button(
            onClick = click,
            shapes = resolvedShapes,
            modifier = labelledModifier,
            enabled = enabled,
            colors = colors,
            contentPadding = labelledContentPadding,
            content = rowContent,
        )

        GeneralButtonStyle.Tonal -> FilledTonalButton(
            onClick = click,
            shapes = resolvedShapes,
            modifier = labelledModifier,
            enabled = enabled,
            colors = colors,
            contentPadding = labelledContentPadding,
            content = rowContent,
        )

        GeneralButtonStyle.Outlined -> OutlinedButton(
            onClick = click,
            shapes = resolvedShapes,
            modifier = labelledModifier,
            enabled = enabled,
            colors = colors,
            contentPadding = labelledContentPadding,
            content = rowContent,
        )

        GeneralButtonStyle.Text -> TextButton(
            onClick = click,
            shapes = resolvedShapes,
            modifier = labelledModifier,
            enabled = enabled,
            colors = colors,
            contentPadding = labelledContentPadding,
            content = rowContent,
        )

        GeneralButtonStyle.Elevated -> ElevatedButton(
            onClick = click,
            shapes = resolvedShapes,
            modifier = if (hasLabel) labelledModifier
            else buttonModifier
                .minimumInteractiveComponentSize()
                .size(size = measurements.iconButtonContainerSize),
            enabled = enabled,
            colors = colors,
            contentPadding = if (hasLabel) labelledContentPadding else PaddingValues(all = MaterialTheme.spacing.none),
            content = rowContent,
        )
    }
}
