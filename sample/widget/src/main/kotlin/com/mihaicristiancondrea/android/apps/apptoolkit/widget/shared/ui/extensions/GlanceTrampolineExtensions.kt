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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.shared.ui.extensions

/**
 * Whether this is one of the two failures Glance 1.2.0's invisible trampoline throws when it is
 * launched without its action envelope, and the envelope was indeed missing. Only those are safe to
 * ignore; any other failure belongs to the destination and is rethrown.
 */
internal fun IllegalArgumentException.isMissingGlanceAction(missingEnvelope: Boolean): Boolean =
    missingEnvelope &&
        (message == "List adapter activity trampoline invoked without specifying target intent." ||
            message == "List adapter activity trampoline invoked without trampoline type")
