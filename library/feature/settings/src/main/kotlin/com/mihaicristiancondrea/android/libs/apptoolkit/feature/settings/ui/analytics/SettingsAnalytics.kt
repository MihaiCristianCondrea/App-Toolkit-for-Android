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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.analytics

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.TrackedScreen

/**
 * The settings list. Its rows open pages whose own screen views count the visits, and its search
 * reports nothing, since the query is text the person typed.
 */
internal val SETTINGS_SCREEN: TrackedScreen = TrackedScreen(
    name = "Settings",
    className = "SettingsScreen",
)
