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

package com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models

import kotlinx.serialization.Serializable

/**
 * One dynamic system colour: a [shade] of a [palette], such as `A1-500`.
 *
 * @property palette The tonal palette it belongs to.
 * @property shade Its tone within [palette].
 */
@Serializable
data class SystemColor(val palette: SystemPalette, val shade: SystemShade) {
    /** Its name as the Paint Chips widget labels it, such as `A1-500`, the same in every language. */
    val label: String get() = "${palette.label}-${shade.value}"
}
