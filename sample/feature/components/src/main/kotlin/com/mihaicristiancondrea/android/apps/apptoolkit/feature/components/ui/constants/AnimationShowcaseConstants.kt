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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.constants

import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconLoopTrigger
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconReplayMode
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.R as DesignSystemR

/** What the animation showcase plays. */
internal object AnimationShowcaseConstants {
    /** One animation per device: playing it in reverse shows the return motion without a second drawable. */
    val SAMPLES: List<Pair<String, Int>> = listOf(
        "anim_home" to DesignSystemR.drawable.anim_home,
        "anim_grid" to DesignSystemR.drawable.anim_grid,
        "anim_grid_select" to DesignSystemR.drawable.anim_grid_select,
        "anim_square_container" to DesignSystemR.drawable.anim_square_container,
        "anim_check" to DesignSystemR.drawable.anim_check,
        "anim_edit" to DesignSystemR.drawable.anim_edit,
        "anim_share" to DesignSystemR.drawable.anim_share,
        "anim_visibility_strike" to DesignSystemR.drawable.anim_visibility_strike,

        "anim_settings" to DesignSystemR.drawable.anim_settings,
        "anim_language" to DesignSystemR.drawable.anim_language,
        "anim_loading" to DesignSystemR.drawable.anim_loading,
        "anim_server" to DesignSystemR.drawable.anim_server,

        "anim_book" to DesignSystemR.drawable.anim_book,
        "anim_games" to DesignSystemR.drawable.anim_games,
        "anim_play_puzzle" to DesignSystemR.drawable.anim_play_puzzle,
        "anim_offer_tag" to DesignSystemR.drawable.anim_offer_tag,
        "anim_star" to DesignSystemR.drawable.anim_star,

        "anim_alarm" to DesignSystemR.drawable.anim_alarm,
        "anim_stopwatch" to DesignSystemR.drawable.anim_stopwatch,
        "anim_timer" to DesignSystemR.drawable.anim_timer,

        "anim_graphic_eq" to DesignSystemR.drawable.anim_graphic_eq,
        "anim_media_play" to DesignSystemR.drawable.anim_media_play,
        "anim_queue_music" to DesignSystemR.drawable.anim_queue_music,
        "anim_sound_bars" to DesignSystemR.drawable.anim_sound_bars,
        "anim_volume_collapse" to DesignSystemR.drawable.anim_volume_collapse,
        "anim_volume_expand" to DesignSystemR.drawable.anim_volume_expand,

        "anim_device_blinds" to DesignSystemR.drawable.anim_device_blinds,
        "anim_device_camera" to DesignSystemR.drawable.anim_device_camera,
        "anim_device_fan" to DesignSystemR.drawable.anim_device_fan,
        "anim_device_garage" to DesignSystemR.drawable.anim_device_garage,
        "anim_device_light" to DesignSystemR.drawable.anim_device_light,
        "anim_device_lock" to DesignSystemR.drawable.anim_device_lock,
        "anim_device_outlet" to DesignSystemR.drawable.anim_device_outlet,
        "anim_device_security_system" to DesignSystemR.drawable.anim_device_security_system,
        "anim_device_switch" to DesignSystemR.drawable.anim_device_switch,
        "anim_device_thermostat" to DesignSystemR.drawable.anim_device_thermostat,
        "anim_device_tv" to DesignSystemR.drawable.anim_device_tv,
        "anim_device_vacuum" to DesignSystemR.drawable.anim_device_vacuum,
    )

    val REPLAY_MODES: ImmutableList<IconReplayMode> =
        persistentListOf(IconReplayMode.Restart, IconReplayMode.Reverse)

    val LOOP_TRIGGERS: ImmutableList<IconLoopTrigger> =
        persistentListOf(IconLoopTrigger.OnInteraction, IconLoopTrigger.Immediately)
}
