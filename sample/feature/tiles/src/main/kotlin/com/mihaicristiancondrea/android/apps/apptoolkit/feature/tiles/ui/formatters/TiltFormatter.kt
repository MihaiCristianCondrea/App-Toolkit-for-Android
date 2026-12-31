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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.formatters

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.models.LevelUnit
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.tan

/**
 * A tilt of [degrees] to either side in [unit], with the digits of [locale]: `0.4°`, `0.7%`, or the
 * bare number of millimetres per metre or inches per foot.
 */
internal fun formatTilt(degrees: Float, unit: LevelUnit, locale: Locale): String {
    val angle = abs(degrees).toDouble()
    val rise = tan(Math.toRadians(angle))
    fun NumberFormat.write(number: Double, decimals: Int): String {
        minimumFractionDigits = decimals
        maximumFractionDigits = decimals
        isGroupingUsed = false
        return format(number)
    }
    return when (unit) {
        LevelUnit.Degrees -> NumberFormat.getNumberInstance(locale).write(number = angle, decimals = 1) + "°"
        LevelUnit.Percent -> NumberFormat.getPercentInstance(locale).write(number = rise, decimals = 1)
        LevelUnit.Metric -> NumberFormat.getNumberInstance(locale).write(number = rise * 1000, decimals = 0)
        LevelUnit.Imperial -> NumberFormat.getNumberInstance(locale).write(number = rise * 12, decimals = 2)
    }
}
