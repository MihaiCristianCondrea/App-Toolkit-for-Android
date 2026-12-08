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

/**
 * A tool's colour identity, independent of its icon. Each accent names one of the marketing kit's
 * `--tk-<accent>-*` token families, and `ToolCardDefaults` resolves it to [ToolCardColors].
 */
internal enum class ToolAccent {
    /** The yellow of most tools, and of the tool theme itself. */
    Gold,

    /** The sensors: Compass and Bubble Level. */
    Teal,

    /** Water Eject. */
    Blue,

    /** Breathe, drawn as a warm brown card. */
    Orange,

    /** SOS and Morse: emergency signalling. */
    Red,

    /** Unit Converter and Tip & Bill Splitter, drawn as pink cards. */
    Magenta,
}
