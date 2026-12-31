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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.transformers

import androidx.glance.appwidget.lazy.LazyVerticalGrid

/**
 * Computes a deterministic non-negative 63-bit FNV-1a identifier for a package name so
 * `LazyVerticalGrid` item IDs remain stable across refreshes and never collide with Glance's
 * negative reserved range.
 */
internal fun String.stablePositiveItemId(): Long {
    var hash = -0x340d631b7bdddcdbL
    for (ch in this) {
        hash = hash xor ch.code.toLong()
        hash *= 0x100000001b3L
    }
    return (hash and Long.MAX_VALUE).coerceAtLeast(1L)
}
