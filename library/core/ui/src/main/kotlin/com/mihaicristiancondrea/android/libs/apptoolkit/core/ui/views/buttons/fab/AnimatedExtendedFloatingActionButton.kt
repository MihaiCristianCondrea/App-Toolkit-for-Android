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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.fab

import android.view.View
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.icons.AnimatedIcon
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.modifiers.bounceClick
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.extensions.logGa4Event
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.analytics.Ga4EventData
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.buttons.ButtonFeedback

/**
 * An extended floating action button that scales in and out with [visible], with the Toolkit's click
 * feedback.
 *
 * @param icon The icon, which names the action on its own while the button is folded.
 * @param text The label, or null for a button that is only an icon.
 * @param expanded Whether the label shows beside the icon.
 * @param feedback The sound and vibration of a click.
 * @param ga4Event Logged on click.
 */
@Composable
fun AnimatedExtendedFloatingActionButton(
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    enabled: Boolean = true,
    onClick: () -> Unit,
    icon: IconSource,
    contentDescription: String? = null,
    text: (@Composable () -> Unit)? = null,
    expanded: Boolean = true,
    containerColor: Color = FloatingActionButtonDefaults.containerColor,
    feedback: ButtonFeedback = ButtonFeedback(),
    ga4Event: Ga4EventData? = null,
) {
    var clickCount by remember { mutableIntStateOf(0) }
    AnimatedExtendedFloatingActionButton(
        modifier = modifier,
        visible = visible,
        enabled = enabled,
        onClick = { clickCount++; onClick() },
        icon = { AnimatedIcon(icon, clickCount, contentDescription) },
        text = text,
        expanded = expanded,
        containerColor = containerColor,
        feedback = feedback,
        ga4Event = ga4Event,
    )
}

/** Content-slot overload for callers supplying a custom icon composition. */
@Composable
fun AnimatedExtendedFloatingActionButton(
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    enabled: Boolean = true,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    text: (@Composable () -> Unit)? = null,
    expanded: Boolean = true,
    containerColor: Color = FloatingActionButtonDefaults.containerColor,
    feedback: ButtonFeedback = ButtonFeedback(),
    ga4Event: Ga4EventData? = null,
) {
    val telemetry = LocalTelemetry.current
    val animatedScale: Float by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "FAB Scale"
    )

    val hapticFeedback: HapticFeedback = LocalHapticFeedback.current
    val view: View = LocalView.current

    if (animatedScale > 0f) {
        Box(
            modifier = modifier
                .graphicsLayer {
                    scaleX = animatedScale
                    scaleY = animatedScale
                    alpha = if (enabled) 1f else 0.38f
                    transformOrigin = TransformOrigin(pivotFractionX = 1f, pivotFractionY = 1f)
                },
            contentAlignment = Alignment.Center
        ) {
            ExtendedFloatingActionButton(
                onClick = {
                    if (enabled) {
                        feedback.performClick(view = view, hapticFeedback = hapticFeedback)
                        telemetry.logGa4Event(ga4Event)
                        onClick()
                    }
                },
                icon = icon,
                text = text ?: {},
                expanded = expanded,
                modifier = Modifier.bounceClick(animationEnabled = enabled),
                containerColor = containerColor
            )

            if (!enabled) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() },
                            onClick = {}
                        )
                )
            }
        }
    }
}
