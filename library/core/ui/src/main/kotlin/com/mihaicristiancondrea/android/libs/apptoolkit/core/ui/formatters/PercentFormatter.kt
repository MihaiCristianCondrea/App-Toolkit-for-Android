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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.formatters

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.formatters.formatPercent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.formatters.formatShare

/** [percent] the way the app's language writes it, such as `42%`, `42 %` or `%42`. */
@Composable
fun formatPercent(percent: Int): String =
    formatPercent(percent = percent, locale = LocalConfiguration.current.locales[0])

/** A share from 0 to 1 as a percentage in the app's language, with one decimal below 1%. */
@Composable
fun formatShare(share: Float): String =
    formatShare(share = share, locale = LocalConfiguration.current.locales[0])
