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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.slots

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * The ad slot of `NoDataScreen` in empty and error states, without `:library:core:ui` depending on
 * `:library:integration:ads`.
 *
 * `adsIntegrationModule` binds it in Koin. The screen resolves it with `getKoin().getOrNull()` and
 * shows no ad when nothing is bound, so an app that leaves the ads integration out still works.
 * The binding owns whether an ad may show, so a screen's own ad goes through it too.
 */
fun interface NoDataAdContent {

    /**
     * Draws the default ad, or [adContent] in its place when a screen supplies its own, as long as
     * ads may show. It draws nothing while no ad is loaded or ads may not show.
     */
    @Composable
    fun Content(modifier: Modifier, adContent: (@Composable () -> Unit)?)
}
