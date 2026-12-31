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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.effects

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemPalette
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemShade
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.AndroidColorData
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.AndroidColorTable

/** Android's system palettes in the tool's order, accents first, each titled in the person's language. */
@RequiresApi(Build.VERSION_CODES.S)
@Composable
internal fun androidMaterialYouTables(): List<AndroidColorTable> {
    val titles: List<Pair<SystemPalette, String>> = listOf(
        SystemPalette.ACCENT1 to stringResource(id = R.string.tool_material_colors_android_accent_1),
        SystemPalette.ACCENT2 to stringResource(id = R.string.tool_material_colors_android_accent_2),
        SystemPalette.ACCENT3 to stringResource(id = R.string.tool_material_colors_android_accent_3),
        SystemPalette.NEUTRAL1 to stringResource(id = R.string.tool_material_colors_android_neutral_1),
        SystemPalette.NEUTRAL2 to stringResource(id = R.string.tool_material_colors_android_neutral_2),
    )
    return remember(titles) {
        titles.map { (palette, title) ->
            AndroidColorTable(
                palette = palette,
                title = title,
                colors = SystemShade.entries.map { shade ->
                    AndroidColorData(shade = shade, colorResId = palette.colorRes(shade = shade))
                },
            )
        }
    }
}
