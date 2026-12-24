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

package com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.effects

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.constants.MainActivityConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.states.ReviewReadinessSession
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolReviewReadiness
import org.koin.androidx.viewmodel.ext.android.viewModel

/** Keeps a [ReviewReadinessSession] for as long as the current view model store owner lives. */
@Composable
internal fun ReviewReadinessEffect(reviewReadiness: ToolReviewReadiness) {
    val owner = LocalViewModelStoreOwner.current ?: return
    viewModel(
        viewModelStoreOwner = owner,
        key = MainActivityConstants.VIEW_MODEL_KEY,
    ) {
        ReviewReadinessSession(reviewReadiness = reviewReadiness)
    }
}
