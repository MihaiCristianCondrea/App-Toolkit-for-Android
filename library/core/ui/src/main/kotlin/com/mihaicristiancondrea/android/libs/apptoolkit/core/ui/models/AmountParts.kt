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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models

/**
 * A formatted amount taken apart around its number, for a view that draws the unit differently.
 * [before] and [after] keep the space the language puts between them and the number; trim them to
 * draw them on their own.
 *
 * @property before What the language writes first, such as the percent sign in Turkish.
 * @property number From the first digit to the last one, separators included.
 * @property after The unit in most languages.
 */
data class AmountParts(val before: String, val number: String, val after: String)
