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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.constants

/** How documents are opened and read. */
internal object DocumentConstants {
    /** The largest text read by default, so a video picked by mistake does not fill the memory. */
    const val MAX_TEXT_BYTES: Int = 10 * 1024 * 1024

    /**
     * Writes over a document and cuts off what was left of it. With plain `w`, Android 10 and later
     * keep the end of a longer document behind the new content.
     */
    const val REPLACE_MODE: String = "wt"

    /** Some Windows programs start a UTF-8 text with this mark, which no parser expects. */
    const val BYTE_ORDER_MARK: String = "\uFEFF"
}
