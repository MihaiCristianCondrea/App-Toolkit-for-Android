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
 * One of the 13 tones Android 12 and later generate for each [SystemPalette], named by its
 * lightness: [S0] is white and [S1000] is black.
 *
 * @property value The number Android's resource names use, as in `system_accent1_500`.
 */
@Serializable
enum class SystemShade(val value: Int) {
    S0(value = 0),
    S10(value = 10),
    S50(value = 50),
    S100(value = 100),
    S200(value = 200),
    S300(value = 300),
    S400(value = 400),
    S500(value = 500),
    S600(value = 600),
    S700(value = 700),
    S800(value = 800),
    S900(value = 900),
    S1000(value = 1000);

    companion object {
        /** The shade whose [value] is [value], or null when Android has no such tone. */
        fun of(value: Int): SystemShade? = entries.firstOrNull { shade -> shade.value == value }
    }
}
