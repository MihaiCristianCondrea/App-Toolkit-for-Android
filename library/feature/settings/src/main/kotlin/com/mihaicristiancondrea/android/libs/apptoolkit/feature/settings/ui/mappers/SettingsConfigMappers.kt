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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.mappers

import androidx.compose.runtime.getValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.models.SettingsConfig

/** This state with [config], the rows the loaded catalog draws, in place of the catalog. */
internal fun Loadable<*>.withConfig(config: SettingsConfig?): Loadable<SettingsConfig> = when (this) {
    is Loadable.Ready -> if (config != null) {
        Loadable.Ready(value = config, refreshing = refreshing, stale = stale)
    } else {
        Loadable.Loading
    }

    is Loadable.Empty -> this
    is Loadable.Failed -> this
    Loadable.Loading -> Loadable.Loading
}
