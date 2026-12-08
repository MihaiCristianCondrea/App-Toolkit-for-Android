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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.paintchips.ui

import android.app.PendingIntent
import android.content.Context
import android.os.Build
import android.util.SizeF
import android.widget.RemoteViews
import androidx.annotation.RequiresApi
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemColor
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemShade
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.MaterialColorsScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.R
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.paintchips.constants.PaintChipsConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.paintchips.ui.models.PaintChipsGrid

/**
 * The whole widget: one layout per [PaintChipsConstants.BREAKPOINTS] size, from which the launcher
 * picks the largest that fits each widget instance and switches as it is resized, with no update
 * from the app.
 */
@RequiresApi(Build.VERSION_CODES.S)
internal fun paintChipsRemoteViews(context: Context): RemoteViews = RemoteViews(
    PaintChipsConstants.BREAKPOINTS.associate { breakpoint ->
        SizeF(breakpoint.minWidthDp, breakpoint.minHeightDp) to paintChipsGridRemoteViews(
            context = context,
            grid = breakpoint.grid,
        )
    },
)

/**
 * One layout: a grid with a chip for each colour of [grid], every chip sharing the space equally.
 *
 * Colours are passed as resources, not resolved values, so the launcher resolves them when it draws
 * the widget and the chips follow wallpaper and theme changes without an update from the app.
 */
@RequiresApi(Build.VERSION_CODES.S)
internal fun paintChipsGridRemoteViews(context: Context, grid: PaintChipsGrid): RemoteViews {
    val views = RemoteViews(context.packageName, R.layout.paint_chips_grid)
    // A launcher may apply the same actions twice; start from an empty grid so no chip repeats.
    views.removeAllViews(R.id.paint_chips_grid)
    views.setInt(R.id.paint_chips_grid, "setRowCount", grid.shades.size)
    views.setInt(R.id.paint_chips_grid, "setColumnCount", grid.palettes.size)
    grid.palettes.forEach { palette ->
        grid.shades.forEach { shade ->
            views.addView(
                R.id.paint_chips_grid,
                paintChipRemoteViews(context = context, color = SystemColor(palette = palette, shade = shade)),
            )
        }
    }
    return views
}

/**
 * One chip: [color]'s label on [color], in the palette's white on tones darker than 500 and its
 * black otherwise. Tapping it opens [color] in the Material Colors tool.
 */
@RequiresApi(Build.VERSION_CODES.S)
internal fun paintChipRemoteViews(context: Context, color: SystemColor): RemoteViews {
    val chip = RemoteViews(context.packageName, R.layout.paint_chip)
    val textShade: SystemShade = if (color.shade.value > SystemShade.S500.value) SystemShade.S0 else SystemShade.S1000
    chip.setTextViewText(R.id.paint_chip, color.label)
    chip.setColorStateList(R.id.paint_chip, "setBackgroundTintList", color.palette.colorRes(shade = color.shade))
    chip.setColorStateList(R.id.paint_chip, "setTextColor", color.palette.colorRes(shade = textShade))
    chip.setOnClickPendingIntent(R.id.paint_chip, paintChipPendingIntent(context = context, color = color))
    return chip
}

/**
 * The intent a chip of [color] sends. Its data names the colour, so each chip has its own
 * `PendingIntent` and widget instances share the ones for the same colour.
 */
internal fun paintChipPendingIntent(context: Context, color: SystemColor): PendingIntent =
    PendingIntent.getActivity(
        context,
        0,
        MaterialColorsScreen.intentFor(packageName = context.packageName, color = color),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
