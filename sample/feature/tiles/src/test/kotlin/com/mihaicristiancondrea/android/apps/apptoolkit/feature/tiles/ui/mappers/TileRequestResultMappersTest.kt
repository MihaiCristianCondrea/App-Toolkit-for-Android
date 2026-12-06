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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers

import android.widget.Toast
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TileRequestResult
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolGa4Contract.TileRequestOutcome
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TileRequestResultMappersTest {

    @Test
    fun `maps every TileRequestResult to its localized Toast feedback`() {
        assertEquals(
            TileRequestFeedback(R.string.tiles_add_result_added, Toast.LENGTH_SHORT),
            TileRequestResult.Added("com.example/.Tile").toFeedback(),
        )
        assertEquals(
            TileRequestFeedback(R.string.tiles_add_result_already_added, Toast.LENGTH_SHORT),
            TileRequestResult.AlreadyAdded("com.example/.Tile").toFeedback(),
        )
        assertNull(TileRequestResult.Declined.toFeedback())
        assertEquals(
            expected = TileRequestFeedback(R.string.tiles_add_result_failed, Toast.LENGTH_SHORT),
            actual = TileRequestResult.Failed.toFeedback(),
        )
        assertEquals(
            TileRequestFeedback(R.string.tiles_add_pre_android_13, Toast.LENGTH_LONG),
            TileRequestResult.Unsupported.toFeedback(),
        )
        assertEquals(
            TileRequestFeedback(R.string.tiles_no_tile_message, Toast.LENGTH_SHORT),
            TileRequestResult.Unavailable.toFeedback(),
        )
    }

    @Test
    fun `maps every TileRequestResult to the full GA4 outcome set`() {
        val mapped = listOf(
            TileRequestResult.Added("com.example/.Tile"),
            TileRequestResult.AlreadyAdded("com.example/.Tile"),
            TileRequestResult.Declined,
            TileRequestResult.Failed,
            TileRequestResult.Unsupported,
            TileRequestResult.Unavailable,
        ).map(TileRequestResult::toAnalyticsOutcome).toSet()

        assertEquals(TileRequestOutcome.all, mapped)
        assertEquals(TileRequestOutcome.ADDED, TileRequestResult.Added("c").toAnalyticsOutcome())
        assertEquals(TileRequestOutcome.ALREADY_ADDED, TileRequestResult.AlreadyAdded("c").toAnalyticsOutcome())
        assertEquals(TileRequestOutcome.DECLINED, TileRequestResult.Declined.toAnalyticsOutcome())
        assertEquals(TileRequestOutcome.FAILED, TileRequestResult.Failed.toAnalyticsOutcome())
        assertEquals(TileRequestOutcome.UNSUPPORTED, TileRequestResult.Unsupported.toAnalyticsOutcome())
        assertEquals(TileRequestOutcome.UNAVAILABLE, TileRequestResult.Unavailable.toAnalyticsOutcome())
    }
}
