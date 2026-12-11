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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.services.models

import android.content.ComponentName
import android.content.Context
import android.service.quicksettings.TileService
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/**
 * Quick Settings registration metadata for one [TileService].
 *
 * Names the concrete service component and the label and icon resources shown in the system
 * add-tile prompt.
 */
data class TileServiceRequest(
    val serviceClass: Class<out TileService>,
    @StringRes val labelResId: Int,
    @DrawableRes val iconResId: Int,
) {
    fun componentName(context: Context): ComponentName = ComponentName(context, serviceClass)
}
