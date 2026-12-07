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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The colour roles of a tool's card and of the tool's own visuals, resolved for one theme by
 * `ToolCardDefaults`. The marketing kit exposes the same roles as `--tk-card-*` tokens.
 *
 * @property container The card's background.
 * @property onContainer Titles, values and icons drawn directly on the card.
 * @property supporting Labels, notes without an accent, and quiet controls on the card.
 * @property visualContainer The expressive shape behind a tool's face, icon or preview. It stays a
 *   tone apart from [container] so the shape reads as its own layer.
 * @property accent The accent's foreground: accent notes and icons on [container] or
 *   [visualContainer].
 * @property accentContainer The accent at full strength, for fills such as the torch level, the SOS
 *   flash and a sheet's accent roles.
 */
@Immutable
internal data class ToolCardColors(
    val container: Color,
    val onContainer: Color,
    val supporting: Color,
    val visualContainer: Color,
    val accent: Color,
    val accentContainer: Color,
)
