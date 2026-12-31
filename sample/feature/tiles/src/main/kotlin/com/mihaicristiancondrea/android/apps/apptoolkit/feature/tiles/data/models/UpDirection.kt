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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models

/**
 * Which way is up, seen from the screen the way it is held. The three parts make a vector of length 1.
 *
 * @property x How far up points to the screen's right side.
 * @property y How far up points to the screen's top.
 * @property z How far up points out of the screen, which is all of it for a phone on a table.
 */
data class UpDirection(val x: Float, val y: Float, val z: Float)
