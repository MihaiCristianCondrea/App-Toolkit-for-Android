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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.common.services

import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.core.content.ContextCompat

/**
 * A Quick Settings tile that survives Android's system bar going away underneath it, as it does when
 * it restarts, runs out of memory or changes theme or language.
 *
 * `TileService.onBind` calls back into the system bar and turns a failed call into
 * `RuntimeException: Unable to reach IQSService`, before any code of a subclass runs. Here the tile
 * is simply not bound that time, and the system binds it again once the bar is back.
 * `Tile.updateTile` fails the same way, so change the tile with [updateTile].
 */
abstract class SafeTileService : TileService() {

    /** Text in the app's own language: before Android 13 a language chosen in the app reaches only its screens. */
    protected val localizedContext: Context
        get() = ContextCompat.getContextForLanguage(this)

    override fun onBind(intent: Intent): IBinder? = runCatching { super.onBind(intent) }.getOrNull()

    /** Applies [block] to the tile and shows it, unless the system is not listening to the tile or has just gone. */
    protected fun updateTile(block: Tile.() -> Unit) {
        val tile = qsTile ?: return
        tile.block()
        try {
            tile.updateTile()
        } catch (_: RuntimeException) {
        }
    }
}
