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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.transformers

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.constants.StaticPaletteIds

/**
 * Normalizes a persisted or caller-supplied static palette identifier to a supported value.
 *
 * @param id Candidate static palette identifier.
 * @return [id] when it is listed in [StaticPaletteIds.withDefault], or [StaticPaletteIds.DEFAULT] otherwise.
 */
fun sanitizeStaticPaletteId(id: String): String =
    if (id in StaticPaletteIds.withDefault) id else StaticPaletteIds.DEFAULT
