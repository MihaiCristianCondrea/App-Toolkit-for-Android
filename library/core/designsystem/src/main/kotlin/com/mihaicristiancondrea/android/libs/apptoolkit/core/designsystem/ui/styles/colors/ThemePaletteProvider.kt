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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.constants.colorscheme.StaticPaletteIds
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.google.android.androidPalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.google.blue.bluePalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.google.green.greenPalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.google.orange.orangePalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.google.purple.purplePalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.google.red.redPalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.google.yellow.yellowPalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.monochrome.monochromePalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.rose.rosePalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.special.christmas.christmasPalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.special.halloween.halloweenPalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.special.skin.skinPalette

/**
 * Looks up the [ColorPalette] for a static palette id.
 */
object ThemePaletteProvider {
    /**
     * The palette used for the default id and for any id that is not known. The host sets it at
     * startup, before the first composition.
     */
    var defaultPalette: ColorPalette = bluePalette

    /** Returns the palette for [id], one of `StaticPaletteIds`, or [defaultPalette] for any other. */
    fun paletteById(id: String): ColorPalette = when (id) {
        StaticPaletteIds.MONOCHROME -> monochromePalette
        StaticPaletteIds.GOOGLE_BLUE -> bluePalette
        StaticPaletteIds.PURPLE -> purplePalette
        StaticPaletteIds.ANDROID -> androidPalette
        StaticPaletteIds.GREEN -> greenPalette
        StaticPaletteIds.RED -> redPalette
        StaticPaletteIds.ORANGE -> orangePalette
        StaticPaletteIds.YELLOW -> yellowPalette
        StaticPaletteIds.ROSE -> rosePalette
        StaticPaletteIds.SKIN -> skinPalette
        StaticPaletteIds.CHRISTMAS -> christmasPalette
        StaticPaletteIds.HALLOWEEN -> halloweenPalette
        StaticPaletteIds.DEFAULT -> defaultPalette
        else -> defaultPalette
    }
}
