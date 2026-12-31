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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.styles

import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color

/**
 * The ruler's colours.
 *
 * @property marks The marks and the numbers.
 * @property strip What a scale is drawn on.
 * @property metric The centimetres' lines and measurement, which synced scales share.
 * @property imperial The inches' lines and measurement.
 */
internal class RulerColors(val marks: Color, val strip: Color, val metric: Color, val imperial: Color)
