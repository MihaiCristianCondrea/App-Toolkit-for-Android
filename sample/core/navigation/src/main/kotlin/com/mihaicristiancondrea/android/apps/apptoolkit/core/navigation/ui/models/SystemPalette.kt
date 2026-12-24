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

import android.annotation.SuppressLint
import androidx.annotation.ColorRes
import kotlinx.serialization.Serializable

/**
 * One of the five tonal palettes Android 12 and later derive from the wallpaper or the chosen
 * theme colour, with the public `android.R.color.system_*` resource of each of its [SystemShade]s.
 *
 * The resources resolve to the device's current dynamic colours wherever they are read, so a view
 * that is given the resource rather than a resolved colour follows wallpaper and theme changes.
 * They exist only on Android 12 (API 31) and later; resolving one on an older version fails.
 *
 * The entries hold resource ids only, and nothing resolves them below Android 12.
 *
 * @property label The short technical name Android's theming documentation uses, the same in
 * every language.
 */
@Serializable
@SuppressLint("InlinedApi")
enum class SystemPalette(val label: String, @param:ColorRes private val resources: List<Int>) {
    NEUTRAL1(
        label = "N1",
        resources = listOf(
            android.R.color.system_neutral1_0,
            android.R.color.system_neutral1_10,
            android.R.color.system_neutral1_50,
            android.R.color.system_neutral1_100,
            android.R.color.system_neutral1_200,
            android.R.color.system_neutral1_300,
            android.R.color.system_neutral1_400,
            android.R.color.system_neutral1_500,
            android.R.color.system_neutral1_600,
            android.R.color.system_neutral1_700,
            android.R.color.system_neutral1_800,
            android.R.color.system_neutral1_900,
            android.R.color.system_neutral1_1000,
        ),
    ),
    NEUTRAL2(
        label = "N2",
        resources = listOf(
            android.R.color.system_neutral2_0,
            android.R.color.system_neutral2_10,
            android.R.color.system_neutral2_50,
            android.R.color.system_neutral2_100,
            android.R.color.system_neutral2_200,
            android.R.color.system_neutral2_300,
            android.R.color.system_neutral2_400,
            android.R.color.system_neutral2_500,
            android.R.color.system_neutral2_600,
            android.R.color.system_neutral2_700,
            android.R.color.system_neutral2_800,
            android.R.color.system_neutral2_900,
            android.R.color.system_neutral2_1000,
        ),
    ),
    ACCENT1(
        label = "A1",
        resources = listOf(
            android.R.color.system_accent1_0,
            android.R.color.system_accent1_10,
            android.R.color.system_accent1_50,
            android.R.color.system_accent1_100,
            android.R.color.system_accent1_200,
            android.R.color.system_accent1_300,
            android.R.color.system_accent1_400,
            android.R.color.system_accent1_500,
            android.R.color.system_accent1_600,
            android.R.color.system_accent1_700,
            android.R.color.system_accent1_800,
            android.R.color.system_accent1_900,
            android.R.color.system_accent1_1000,
        ),
    ),
    ACCENT2(
        label = "A2",
        resources = listOf(
            android.R.color.system_accent2_0,
            android.R.color.system_accent2_10,
            android.R.color.system_accent2_50,
            android.R.color.system_accent2_100,
            android.R.color.system_accent2_200,
            android.R.color.system_accent2_300,
            android.R.color.system_accent2_400,
            android.R.color.system_accent2_500,
            android.R.color.system_accent2_600,
            android.R.color.system_accent2_700,
            android.R.color.system_accent2_800,
            android.R.color.system_accent2_900,
            android.R.color.system_accent2_1000,
        ),
    ),
    ACCENT3(
        label = "A3",
        resources = listOf(
            android.R.color.system_accent3_0,
            android.R.color.system_accent3_10,
            android.R.color.system_accent3_50,
            android.R.color.system_accent3_100,
            android.R.color.system_accent3_200,
            android.R.color.system_accent3_300,
            android.R.color.system_accent3_400,
            android.R.color.system_accent3_500,
            android.R.color.system_accent3_600,
            android.R.color.system_accent3_700,
            android.R.color.system_accent3_800,
            android.R.color.system_accent3_900,
            android.R.color.system_accent3_1000,
        ),
    );

    /** The `android.R.color` resource of [shade] in this palette. */
    @ColorRes
    fun colorRes(shade: SystemShade): Int = resources[shade.ordinal]

    companion object {
        /** The palette whose [label] is [label], or null when Android has none by that name. */
        fun of(label: String): SystemPalette? = entries.firstOrNull { palette -> palette.label == label }
    }
}
