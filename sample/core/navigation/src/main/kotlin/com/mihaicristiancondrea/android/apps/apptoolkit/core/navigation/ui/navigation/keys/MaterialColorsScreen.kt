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

package com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys

import android.content.Intent
import android.net.Uri
import androidx.navigation3.runtime.NavKey
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemColor
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemPalette
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemShade
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The Material Colors tool as a page of its own, opened on [color] when one is given: the page a
 * Paint Chips widget chip opens.
 *
 * A chip opens it through [intentFor], an intent whose data names the colour, and the app's graph
 * turns that intent back into this key with [of]. The data, not an extra, carries the colour, so
 * every chip's `PendingIntent` is distinct and none can open another chip's colour.
 *
 * @property color The colour to select, or null to open the tool without a selection.
 */
@Serializable
@SerialName("com.mihaicristiancondrea.android.apps.apptoolkit.app.navigation.MaterialColorsScreen")
data class MaterialColorsScreen(val color: SystemColor? = null) : NavKey {

    companion object {
        /** The intent action a Paint Chips chip sends; the app's main activity declares a filter for it. */
        const val ACTION_OPEN_SYSTEM_COLOR: String =
            "com.mihaicristiancondrea.android.apps.apptoolkit.action.OPEN_SYSTEM_COLOR"

        /** The scheme of the colour's data URI, `apptoolkit://system-color/A1/500`. */
        const val SCHEME: String = "apptoolkit"

        /** The host of the colour's data URI. */
        const val HOST: String = "system-color"

        /** The intent that opens [color] in the app whose package is [packageName]. */
        fun intentFor(packageName: String, color: SystemColor): Intent =
            Intent(ACTION_OPEN_SYSTEM_COLOR, uriFor(color = color)).setPackage(packageName)

        /** The key [intent] asks for, or null when it is not a well-formed system colour link. */
        fun of(intent: Intent): MaterialColorsScreen? {
            if (intent.action != ACTION_OPEN_SYSTEM_COLOR) return null
            val uri: Uri = intent.data ?: return null
            if (uri.scheme != SCHEME || uri.host != HOST) return null
            val segments: List<String> = uri.pathSegments
            if (segments.size != 2) return null
            val palette: SystemPalette = SystemPalette.of(label = segments[0]) ?: return null
            val shade: SystemShade = segments[1].toIntOrNull()?.let(SystemShade::of) ?: return null
            return MaterialColorsScreen(color = SystemColor(palette = palette, shade = shade))
        }

        private fun uriFor(color: SystemColor): Uri = Uri.Builder()
            .scheme(SCHEME)
            .authority(HOST)
            .appendPath(color.palette.label)
            .appendPath(color.shade.value.toString())
            .build()
    }
}
