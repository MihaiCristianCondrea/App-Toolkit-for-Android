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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.sections

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.constants.AnimationShowcaseConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.mappers.labelResId
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.ShowcaseHeader
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.ShowcaseSection
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.ShowcaseSurface
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconLoopTrigger
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconReplayMode
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.size.size
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.preferences.PreferenceItemDefaults

/**
 * Tap-driven previews of every bundled animation, above one compact block of playback controls.
 *
 * The three controls are the three independent decisions a `IconSource.Animated` makes, which is
 * why the replay mode is a menu rather than a switch: it names a cycle shape, so a switch would have
 * to be labelled after only one of the two. Loop stays a checkbox because it is a yes/no, and it
 * reveals the trigger menu, which is meaningless while nothing loops.
 *
 * Changing any of them resets the previews to their initial frame.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AnimationShowcase() {
    var replayMode: IconReplayMode by rememberSaveable {
        mutableStateOf(value = IconReplayMode.Restart)
    }
    var loop: Boolean by rememberSaveable { mutableStateOf(value = false) }
    var loopTrigger: IconLoopTrigger by rememberSaveable {
        mutableStateOf(value = IconLoopTrigger.OnInteraction)
    }
    val hapticFeedback = LocalHapticFeedback.current
    val totalCards = AnimationShowcaseConstants.SAMPLES.size + 1

    ShowcaseHeader(
        title = stringResource(R.string.components_section_animations),
        icon = Icons.Outlined.Animation,
    )
    ShowcaseSection {
        Text(
            text = stringResource(R.string.components_animation_preview_helper),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(
                start = MaterialTheme.spacing.small,
                bottom = MaterialTheme.spacing.extraSmall,
            ),
        )
        ShowcaseSurface(
            shape = PreferenceItemDefaults.segmentedShapes(index = 0, count = totalCards).shape,
            contentPadding = PaddingValues(
                horizontal = MaterialTheme.spacing.large,
                vertical = MaterialTheme.spacing.small,
            ),
        ) {
            val replayLabel = stringResource(R.string.components_animation_replay)
            AnimationControlRow(label = replayLabel) {
                AnimationOptionMenu(
                    controlLabel = replayLabel,
                    selected = replayMode,
                    options = AnimationShowcaseConstants.REPLAY_MODES,
                    optionLabel = { mode -> stringResource(id = mode.labelResId()) },
                    onOptionSelected = { replayMode = it },
                )
            }
            AnimationControlRow(
                label = stringResource(R.string.components_animation_loop),
                onClick = {
                    hapticFeedback.performHapticFeedback(
                        if (loop) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn,
                    )
                    loop = !loop
                },
            ) {
                Checkbox(checked = loop, onCheckedChange = null)
            }
            AnimatedVisibility(visible = loop) {
                val startLabel = stringResource(R.string.components_animation_loop_start)
                AnimationControlRow(label = startLabel) {
                    AnimationOptionMenu(
                        controlLabel = startLabel,
                        selected = loopTrigger,
                        options = AnimationShowcaseConstants.LOOP_TRIGGERS,
                        optionLabel = { trigger -> stringResource(id = trigger.labelResId()) },
                        onOptionSelected = { loopTrigger = it },
                    )
                }
            }
        }
        AnimationShowcaseConstants.SAMPLES.forEachIndexed { index, (name, resource) ->
            val cardShape = PreferenceItemDefaults.segmentedShapes(
                index = index + 1,
                count = totalCards,
            ).shape
            key(name, replayMode, loop, loopTrigger) {
                AnimationPreviewCard(
                    name = name,
                    resource = resource,
                    shape = cardShape,
                    replayMode = replayMode,
                    loop = loop,
                    loopTrigger = loopTrigger,
                )
            }
        }
    }
}
