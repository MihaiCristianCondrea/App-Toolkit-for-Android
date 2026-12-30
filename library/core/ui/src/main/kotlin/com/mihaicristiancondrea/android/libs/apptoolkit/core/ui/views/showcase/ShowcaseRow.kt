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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.showcase

import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onVisibilityChanged
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.showcase.AppShowcaseLabels
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.showcase.ShowcaseApp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.transformers.showcaseCardWidth
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.lists.animatedItems
import kotlinx.collections.immutable.ImmutableList

@Composable
internal fun ShowcaseRow(
    apps: ImmutableList<ShowcaseApp>,
    labels: AppShowcaseLabels,
    onAppClick: (ShowcaseApp) -> Unit,
    onAppAction: (ShowcaseApp) -> Unit,
    contentPadding: PaddingValues,
    onCardsVisibilityChanged: (Boolean) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val listState = rememberLazyListState()
        LazyRow(
            modifier = Modifier.onVisibilityChanged(minFractionVisible = 0.5f, callback = onCardsVisibilityChanged),
            state = listState,
            contentPadding = contentPadding,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            flingBehavior = rememberSnapFlingBehavior(listState, SnapPosition.Start),
        ) {
            animatedItems(apps, key = { it.key }) { app ->
                ShowcaseAppCard(app, labels, { onAppClick(app) }, { onAppAction(app) }, Modifier.width(showcaseCardWidth(maxWidth, MaterialTheme.spacing.medium)))
            }
        }
    }
}
