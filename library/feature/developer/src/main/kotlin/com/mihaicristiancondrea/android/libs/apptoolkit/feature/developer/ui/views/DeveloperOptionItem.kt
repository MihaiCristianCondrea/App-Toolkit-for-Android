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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.views

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.CallToAction
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FormatColorFill
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Swipe
import androidx.compose.material.icons.outlined.Web
import androidx.compose.material3.ListItemShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.MotionTempo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.EntranceAnimation
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.EntranceStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.entrance.EntranceReplay
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.preferences.PreferenceItemDefaults
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.ChoicePreferenceItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.SwitchPreferenceItem
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.constants.DeveloperOptionConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.contracts.DeveloperOptionsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.formatters.accessoryLabel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.formatters.animationSpeedLabel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.formatters.backEdgeLabel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.formatters.entranceReplayLabel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.formatters.entranceStyleLabel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.formatters.layoutModeLabel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.formatters.motionTempoLabel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.formatters.navigationBarLabel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.formatters.navigationTintLabel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.formatters.startLabel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.formatters.tabTransitionLabel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.formatters.topBarLabel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.models.DeveloperOption
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.transformers.accessoryModes
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.transformers.effectiveAccessoryMode
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.ShellCapabilitiesUiModel
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.ShellLayoutMode
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.motion.TabTransitionStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.ShellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.AnimationSpeed
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.BackEdgeStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.NavigationBarStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.NavigationTint
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.ShellSettings
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.TopBarOverride

/**
 * One shell override: it renders [settings] and reports changes through [onChange], so the change
 * applies to the whole app at once and persists.
 *
 * @param ownEntrance The app's own entrance animation, when it has one to offer beside the Toolkit's.
 */
@Composable
internal fun DeveloperOptionItem(
    option: DeveloperOption,
    settings: ShellSettings,
    onChange: (DeveloperOptionsEvent) -> Unit,
    graph: ShellGraph,
    capabilities: ShellCapabilitiesUiModel,
    ownEntrance: EntranceAnimation?,
    modifier: Modifier = Modifier,
    shapes: ListItemShapes = PreferenceItemDefaults.segmentedShapes(index = 0, count = 1),
) {
    when (option) {
        DeveloperOption.Layout -> ChoicePreferenceItem(
            title = stringResource(id = R.string.shell_dev_layout),
            options = ShellLayoutMode.entries,
            selected = settings.layoutMode,
            optionLabel = { layoutModeLabel(mode = it) },
            onSelect = { onChange(DeveloperOptionsEvent.SetLayout(value = it)) },
            dialogIcon = Icons.Outlined.Dashboard,
            shapes = shapes,
            modifier = modifier,
        )

        DeveloperOption.TopBarStyle -> ChoicePreferenceItem(
            title = stringResource(id = R.string.shell_top_bar),
            options = TopBarOverride.entries,
            selected = settings.topBarOverride,
            optionLabel = { topBarLabel(value = it) },
            onSelect = { onChange(DeveloperOptionsEvent.SetTopBarStyle(value = it)) },
            dialogIcon = Icons.Outlined.Web,
            shapes = shapes,
            modifier = modifier,
        )

        DeveloperOption.HideTopBarOnScroll -> SwitchPreferenceItem(
            modifier = modifier,
            title = stringResource(id = R.string.shell_hide_top_bar),
            summary = stringResource(id = R.string.shell_hide_top_bar_summary),
            checked = settings.hideTopBarOnScroll,
            shapes = shapes,
            onCheckedChange = { onChange(DeveloperOptionsEvent.SetHideTopBarOnScroll(value = it)) },
        )

        DeveloperOption.NavigationBarStyle -> ChoicePreferenceItem(
            title = stringResource(id = R.string.shell_navigation_bar),
            options = NavigationBarStyle.entries,
            selected = settings.navigationBarStyle,
            optionLabel = { navigationBarLabel(value = it) },
            onSelect = { onChange(DeveloperOptionsEvent.SetNavigationBarStyle(value = it)) },
            dialogIcon = Icons.Outlined.CallToAction,
            shapes = shapes,
            modifier = modifier,
        )

        DeveloperOption.HideBottomBarOnScroll -> SwitchPreferenceItem(
            modifier = modifier,
            title = stringResource(id = R.string.shell_hide_bottom_bar),
            summary = stringResource(id = R.string.shell_hide_bottom_bar_summary),
            checked = settings.hideBottomBarOnScroll,
            shapes = shapes,
            onCheckedChange = { onChange(DeveloperOptionsEvent.SetHideBottomBarOnScroll(value = it)) },
        )

        DeveloperOption.NavigationTint -> ChoicePreferenceItem(
            title = stringResource(id = R.string.shell_navigation_tint),
            options = NavigationTint.entries,
            selected = settings.navigationTint,
            optionLabel = { navigationTintLabel(value = it) },
            onSelect = { onChange(DeveloperOptionsEvent.SetNavigationTint(value = it)) },
            dialogIcon = Icons.Outlined.FormatColorFill,
            shapes = shapes,
            modifier = modifier,
        )

        DeveloperOption.ContentWidth -> SwitchPreferenceItem(
            modifier = modifier,
            title = stringResource(id = R.string.shell_limit_width),
            summary = stringResource(id = R.string.shell_limit_width_summary),
            checked = settings.limitContentWidth,
            shapes = shapes,
            onCheckedChange = { onChange(DeveloperOptionsEvent.SetContentWidth(value = it)) },
        )

        DeveloperOption.StartOverride -> ChoicePreferenceItem(
            title = stringResource(id = R.string.shell_dev_start),
            options = buildList {
                add(DeveloperOptionConstants.START_OVERRIDE_AS_DECLARED)
                addAll(graph.startOptions.indices)
            },
            selected = settings.startOverride.takeIf { it in graph.startOptions.indices }
                ?: DeveloperOptionConstants.START_OVERRIDE_AS_DECLARED,
            optionLabel = { index -> startLabel(graph = graph, index = index) },
            onSelect = { onChange(DeveloperOptionsEvent.SetStartOverride(value = it)) },
            dialogIcon = Icons.Outlined.RocketLaunch,
            shapes = shapes,
            modifier = modifier,
        )

        DeveloperOption.TabTransition -> ChoicePreferenceItem(
            title = stringResource(id = R.string.shell_tab_transition),
            options = TabTransitionStyle.entries,
            selected = settings.tabTransition,
            optionLabel = { tabTransitionLabel(value = it) },
            onSelect = { onChange(DeveloperOptionsEvent.SetTabTransition(value = it)) },
            dialogIcon = Icons.Outlined.SwapHoriz,
            shapes = shapes,
            modifier = modifier,
        )

        DeveloperOption.BackEdge -> ChoicePreferenceItem(
            title = stringResource(id = R.string.shell_back_edge),
            options = BackEdgeStyle.entries,
            selected = settings.backEdgeStyle,
            optionLabel = { backEdgeLabel(value = it) },
            onSelect = { onChange(DeveloperOptionsEvent.SetBackEdge(value = it)) },
            dialogIcon = Icons.Outlined.Swipe,
            shapes = shapes,
            modifier = modifier,
        )

        DeveloperOption.AnimationSpeed -> ChoicePreferenceItem(
            title = stringResource(id = R.string.shell_dev_animation_speed),
            options = AnimationSpeed.entries,
            selected = settings.animationSpeed,
            optionLabel = { animationSpeedLabel(value = it) },
            onSelect = { onChange(DeveloperOptionsEvent.SetAnimationSpeed(value = it)) },
            dialogIcon = Icons.Outlined.Animation,
            shapes = shapes,
            modifier = modifier,
        )

        DeveloperOption.EntranceStyle -> ChoicePreferenceItem(
            title = stringResource(id = R.string.shell_dev_entrance_style),
            options = listOfNotNull(ownEntrance) + EntranceStyle.entries,
            selected = settings.entranceStyle,
            optionLabel = { entranceStyleLabel(value = it) },
            onSelect = { onChange(DeveloperOptionsEvent.SetEntranceStyle(value = it)) },
            dialogIcon = Icons.Outlined.Animation,
            shapes = shapes,
            modifier = modifier,
        )

        DeveloperOption.MotionTempo -> ChoicePreferenceItem(
            title = stringResource(id = R.string.shell_dev_motion_tempo),
            options = MotionTempo.entries,
            selected = settings.motionTempo,
            optionLabel = { motionTempoLabel(value = it) },
            onSelect = { onChange(DeveloperOptionsEvent.SetMotionTempo(value = it)) },
            dialogIcon = Icons.Outlined.Animation,
            shapes = shapes,
            modifier = modifier,
        )

        DeveloperOption.EntranceReplay -> ChoicePreferenceItem(
            title = stringResource(id = R.string.shell_dev_entrance_replay),
            options = EntranceReplay.entries,
            selected = settings.entranceReplay,
            optionLabel = { entranceReplayLabel(value = it) },
            onSelect = { onChange(DeveloperOptionsEvent.SetEntranceReplay(value = it)) },
            dialogIcon = Icons.Outlined.Animation,
            shapes = shapes,
            modifier = modifier,
        )

        DeveloperOption.BottomAccessory -> ChoicePreferenceItem(
            title = stringResource(id = R.string.shell_dev_bottom_accessory),
            options = accessoryModes(capabilities = capabilities),
            selected = effectiveAccessoryMode(
                mode = settings.accessoryMode,
                capabilities = capabilities,
            ),
            optionLabel = { accessoryLabel(value = it, capabilities = capabilities) },
            onSelect = { onChange(DeveloperOptionsEvent.SetBottomAccessory(value = it)) },
            dialogIcon = Icons.Outlined.SmartDisplay,
            shapes = shapes,
            modifier = modifier,
        )
    }
}
