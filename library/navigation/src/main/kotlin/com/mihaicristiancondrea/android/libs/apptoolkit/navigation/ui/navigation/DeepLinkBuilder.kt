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

package com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation

import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.destinations.DeepLink

import android.content.Intent
import androidx.navigation3.runtime.NavKey

/**
 * Collects [ShellGraphBuilder.deepLinks]. The first link that returns a key wins.
 *
 * Each link names its `entryPoint`, which the shell reports as the `app_entry` event's
 * `entry_point` when an intent the link matches opens the app, such as `shortcut` for a launcher
 * shortcut's action. It is a stable label, never part of the intent's data.
 */
class DeepLinkBuilder internal constructor() {
    internal val links = mutableListOf<DeepLink>()

    /** Intents with [action] open the destination [key] returns for them, reported as [entryPoint]. */
    fun action(action: String, entryPoint: String = DEEP_LINK_ENTRY_POINT, key: (Intent) -> NavKey?) {
        links += DeepLink(entryPoint = entryPoint) { intent -> if (intent.action == action) key(intent) else null }
    }

    /** Any intent [key] recognises, by its data, extras or anything else, reported as [entryPoint]. */
    fun match(entryPoint: String = DEEP_LINK_ENTRY_POINT, key: (Intent) -> NavKey?) {
        links += DeepLink(entryPoint = entryPoint, key = key)
    }

    companion object {
        /** The entry point of a deep link that names none of its own. */
        const val DEEP_LINK_ENTRY_POINT: String = "deep_link"
    }
}
