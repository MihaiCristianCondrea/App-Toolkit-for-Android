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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable

/**
 * Text a settings row shows, kept unresolved so the settings screen and its search resolve it in
 * the locale they draw in.
 */
@Immutable
sealed interface SettingsText {

    /** A string resource, formatted with [arguments] when there are any. */
    data class Resource(
        @param:StringRes val id: Int,
        val arguments: List<Any> = emptyList(),
    ) : SettingsText

    /** Text the data source already built, such as a summary that reads current state. */
    data class Plain(val value: String) : SettingsText
}
