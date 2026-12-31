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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions

import androidx.compose.runtime.staticCompositionLocalOf
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.EntranceAnimation
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.EntranceStyle

/**
 * The [EntranceAnimation] every `animateVisibility` here uses unless it names its own. The shell
 * provides the app's choice, `appToolkitDefaults { shell { entranceStyle = ... } }`, or the one
 * picked in the developer options.
 */
val LocalEntranceStyle = staticCompositionLocalOf<EntranceAnimation> { EntranceStyle.Slide }
