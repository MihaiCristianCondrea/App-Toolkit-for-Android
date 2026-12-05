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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.effects

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.ExperimentalMediaQueryApi
import androidx.compose.ui.derivedMediaQuery
import androidx.window.core.layout.WindowSizeClass
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers.toAppWindowWidthSizeClass
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers.toWindowSizeClass
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.window.AppWindowWidthSizeClass

/**
 * Returns the current V2 [WindowSizeClass] derived from Compose's `LocalUiMediaScope`.
 *
 * Uses [derivedMediaQuery] so resizing the window only invalidates callers when the computed size
 * class bucket changes. Host apps extending `AppToolkitApplication` enable MediaQuery root
 * integration automatically; standalone hosts must set
 * `ComposeUiFlags.isMediaQueryIntegrationEnabled = true` in `Application.onCreate()` before
 * Compose loads.
 */
@ExperimentalMediaQueryApi
@Composable
fun rememberWindowSizeClass(): WindowSizeClass {
    val sizeClass by derivedMediaQuery { toWindowSizeClass() }
    return sizeClass
}

/**
 * Returns the current [AppWindowWidthSizeClass] derived from Compose's `LocalUiMediaScope`.
 *
 * Uses [derivedMediaQuery] so resizing the window only invalidates callers when the width class
 * changes. Host apps extending `AppToolkitApplication` enable MediaQuery root integration
 * automatically; standalone hosts must set `ComposeUiFlags.isMediaQueryIntegrationEnabled = true`
 * in `Application.onCreate()` before Compose loads.
 */
@ExperimentalMediaQueryApi
@Composable
fun rememberWindowWidthSizeClass(): AppWindowWidthSizeClass {
    val widthSizeClass by derivedMediaQuery { toAppWindowWidthSizeClass() }
    return widthSizeClass
}
