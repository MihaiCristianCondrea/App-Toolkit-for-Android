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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.theme

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants.ThemePalettePickerConstants
import kotlinx.coroutines.launch

/** The wallpaper and other colors tabs above the palette pager, which animate it to their page. */
@Composable
internal fun PaletteTabs(
    pagerState: PagerState,
    onTabSelected: (page: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val coroutineScope = rememberCoroutineScope()
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        ThemePalettePickerConstants.TAB_TITLES.forEachIndexed { page, title ->
            SegmentedButton(
                selected = pagerState.currentPage == page,
                onClick = {
                    onTabSelected(page)
                    coroutineScope.launch { pagerState.animateScrollToPage(page) }
                },
                shape = SegmentedButtonDefaults.itemShape(index = page, count = ThemePalettePickerConstants.TAB_TITLES.size),
            ) {
                Text(
                    text = stringResource(id = title),
                    modifier = Modifier.padding(vertical = MaterialTheme.spacing.large),
                )
            }
        }
    }
}
