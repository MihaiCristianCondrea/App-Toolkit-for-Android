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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.analytics

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.TrackedScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics.settingChangeEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.models.DeveloperOption

internal val DEVELOPER_OPTIONS_SCREEN: TrackedScreen =
    TrackedScreen(name = "DeveloperOptions", className = "DeveloperOptionsScreen")

internal fun developerOptionKey(option: DeveloperOption): String = when (option) {
    DeveloperOption.Layout -> "layout"
    DeveloperOption.TopBarStyle -> "top_bar_style"
    DeveloperOption.HideTopBarOnScroll -> "hide_top_bar_on_scroll"
    DeveloperOption.NavigationBarStyle -> "navigation_bar_style"
    DeveloperOption.HideBottomBarOnScroll -> "hide_bottom_bar_on_scroll"
    DeveloperOption.NavigationTint -> "navigation_tint"
    DeveloperOption.ContentWidth -> "content_width"
    DeveloperOption.StartOverride -> "start_override"
    DeveloperOption.TabTransition -> "tab_transition"
    DeveloperOption.BackEdge -> "back_edge"
    DeveloperOption.AnimationSpeed -> "animation_speed"
    DeveloperOption.EntranceStyle -> "entrance_style"
    DeveloperOption.MotionTempo -> "motion_tempo"
    DeveloperOption.EntranceReplay -> "entrance_replay"
    DeveloperOption.BottomAccessory -> "bottom_accessory"
}

/**
 * The `settings_change` event for [option] saved as [value]. An enum reports its name in lower
 * case, a switch `true` or `false`, a number itself; anything else reports `custom`, so no value
 * that could hold free text is sent.
 */
internal fun developerOptionSavedEvent(option: DeveloperOption, value: Any): AnalyticsEvent = settingChangeEvent(
    screen = DEVELOPER_OPTIONS_SCREEN.name,
    setting = developerOptionKey(option = option),
    value = when (value) {
        is Enum<*> -> value.name.lowercase()
        is Boolean, is Number -> value.toString()
        else -> "custom"
    },
)

/** The `settings_change` event for resetting every developer option, with the value `reset`. */
internal fun developerOptionsResetEvent(): AnalyticsEvent = settingChangeEvent(
    screen = DEVELOPER_OPTIONS_SCREEN.name,
    setting = DEVELOPER_OPTIONS_SETTING,
    value = "reset",
)

/** The `setting` key of a reset of all developer options. */
private const val DEVELOPER_OPTIONS_SETTING: String = "developer_options"
