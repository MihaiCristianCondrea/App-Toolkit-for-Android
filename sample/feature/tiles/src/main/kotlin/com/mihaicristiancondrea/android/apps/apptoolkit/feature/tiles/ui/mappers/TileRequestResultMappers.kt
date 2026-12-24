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
import androidx.annotation.StringRes
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TileRequestResult
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolGa4Contract.TileRequestOutcome

/** Localized Toast message and duration shown after a Quick Settings add-tile request. */
internal data class TileRequestFeedback(
    @StringRes val messageResId: Int,
    val duration: Int,
)

/**
 * Maps a [TileRequestResult] to Toast feedback, or `null` when the outcome is silent.
 *
 * The user declined or dismissed the system prompt; that choice is not a failure.
 */
internal fun TileRequestResult.toFeedback(): TileRequestFeedback? = when (this) {
    is TileRequestResult.Added -> TileRequestFeedback(
        messageResId = R.string.tiles_add_result_added,
        duration = Toast.LENGTH_SHORT,
    )

    is TileRequestResult.AlreadyAdded -> TileRequestFeedback(
        messageResId = R.string.tiles_add_result_already_added,
        duration = Toast.LENGTH_SHORT,
    )

    TileRequestResult.Declined -> null
    TileRequestResult.Failed -> TileRequestFeedback(
        messageResId = R.string.tiles_add_result_failed,
        duration = Toast.LENGTH_SHORT,
    )

    TileRequestResult.Unsupported -> TileRequestFeedback(
        messageResId = R.string.tiles_add_pre_android_13,
        duration = Toast.LENGTH_LONG,
    )

    TileRequestResult.Unavailable -> TileRequestFeedback(
        messageResId = R.string.tiles_no_tile_message,
        duration = Toast.LENGTH_SHORT,
    )
}

/** Maps a [TileRequestResult] to its bounded GA4 [TileRequestOutcome] string. */
internal fun TileRequestResult.toAnalyticsOutcome(): String = when (this) {
    is TileRequestResult.Added -> TileRequestOutcome.ADDED
    is TileRequestResult.AlreadyAdded -> TileRequestOutcome.ALREADY_ADDED
    TileRequestResult.Declined -> TileRequestOutcome.DECLINED
    TileRequestResult.Failed -> TileRequestOutcome.FAILED
    TileRequestResult.Unsupported -> TileRequestOutcome.UNSUPPORTED
    TileRequestResult.Unavailable -> TileRequestOutcome.UNAVAILABLE
}
