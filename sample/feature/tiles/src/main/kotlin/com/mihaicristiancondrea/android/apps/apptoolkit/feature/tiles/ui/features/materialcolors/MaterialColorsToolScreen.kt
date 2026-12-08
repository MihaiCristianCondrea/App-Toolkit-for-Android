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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.materialcolors

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemColor
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.MATERIAL_COLORS_SCREEN
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolGa4Contract
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolSheetVisit
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.MaterialColorsToolContent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.contentPadding

/**
 * The Material Colors tool as a page, the body of the page a Paint Chips widget chip opens: the
 * same content as the Quick Tools sheet, scrolled to [selected] with it marked, where its hex value
 * can be read and copied. The shell draws the page's app bar and back button.
 *
 * It reports a visit to [MATERIAL_COLORS_SCREEN] and the tool's opening with `widget` as its
 * source.
 *
 * @param selected The colour the chip names, or null to select nothing.
 * @param onAddWidget Asks the launcher to add another Paint Chips widget and returns whether it
 * accepted; null hides the action.
 */
@Composable
fun MaterialColorsToolScreen(
    selected: SystemColor?,
    onAddWidget: (() -> Boolean)? = null,
) {
    ScreenHost(screen = MATERIAL_COLORS_SCREEN) {
        ToolSheetVisit(toolId = ToolkitTileIds.MATERIAL_COLORS, source = ToolGa4Contract.ToolOpenSource.WIDGET)
        MaterialColorsToolContent(
            selected = selected,
            onAddWidget = onAddWidget,
            modifier = Modifier.fillMaxSize().padding(horizontal = MaterialTheme.spacing.large),
            contentPadding = contentPadding(),
        )
    }
}
