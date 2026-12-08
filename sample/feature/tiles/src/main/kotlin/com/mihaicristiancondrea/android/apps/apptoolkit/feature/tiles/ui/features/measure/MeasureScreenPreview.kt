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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileCatalogue
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toToolkitTileCategories
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.states.CounterToolUiState

@Preview(showBackground = true)
@Composable
private fun MeasureScreenPreview() {
    MaterialTheme {
        Surface {
            MeasureScreenContent(
                counterState = CounterToolUiState(count = 42),
                contentPadding = PaddingValues(),
            )
        }
    }
}

/** Shows a tool result from another workspace. */
@Preview(showBackground = true)
@Composable
private fun PreviewUniversalSearchInMeasure() {
    val catalogue = Loadable.Ready(value = ToolkitTileCatalogue.CATEGORIES.toToolkitTileCategories())
    MaterialTheme {
        Surface {
            MeasureScreenContent(
                counterState = CounterToolUiState(count = 42),
                contentPadding = PaddingValues(),
                searchQuery = "compass",
                searchCatalogue = catalogue,
            )
        }
    }
}
