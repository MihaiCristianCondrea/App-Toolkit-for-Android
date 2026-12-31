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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.showcase.AppShowcaseLabels
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.showcase.AppShowcaseState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.showcase.ShowcaseApp

/** [AppShowcaseLabels] with the Toolkit's own loading and retry strings. */
@Composable
fun appShowcaseLabels(
    title: String,
    viewAll: String,
    viewAllDescription: String,
    store: String,
    open: String,
    empty: String,
    failed: String,
    storeActionDescription: (appName: String) -> String,
    openActionDescription: (appName: String) -> String,
    loading: String = stringResource(R.string.loading),
    retry: String = stringResource(R.string.try_again),
): AppShowcaseLabels = AppShowcaseLabels(
    title = title,
    viewAll = viewAll,
    viewAllDescription = viewAllDescription,
    store = store,
    open = open,
    empty = empty,
    failed = failed,
    loading = loading,
    retry = retry,
    storeActionDescription = storeActionDescription,
    openActionDescription = openActionDescription,
)

/**
 * A "more apps" section, the Compose counterpart of Material Next's `mnw-app-showcase`: a heading
 * with the section's icon and a "View all" action, then the apps as filled cards with their icon,
 * name, category, a full-width description and a tonal store (or open) action.
 *
 * It owns no data and opens nothing. The host loads [state] and decides what a tap does; the
 * sample opens an installed app and shows the details sheet of one that is not.
 *
 * The cards share one width and one height, so the row never jumps. A phone shows them as a
 * carousel that snaps to each card with the next one peeking in; wider windows show as many whole
 * cards side by side as fit at 260 dp or more, still scrolling when there are more.
 *
 * @param icon The section's icon, beside the title, as the screen's other sections draw theirs.
 * @param onAppClick A card was tapped.
 * @param onAppAction A card's action button was tapped.
 * @param onViewAll The heading's "View all" action was tapped.
 * @param onRetry The failed state's retry action was tapped.
 * @param onCardsVisibilityChanged Whether at least half the cards row is inside its viewport.
 * Hosts apply lifecycle and exposure-duration policy; the showcase sends no telemetry itself.
 * @param contentPadding Horizontal padding of the row, so cards can scroll to the screen's edges
 * while resting aligned with the content.
 */
@Composable
fun AppShowcase(
    state: AppShowcaseState,
    labels: AppShowcaseLabels,
    icon: ImageVector,
    onAppClick: (ShowcaseApp) -> Unit,
    onAppAction: (ShowcaseApp) -> Unit,
    onViewAll: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(MaterialTheme.spacing.none),
    onCardsVisibilityChanged: (Boolean) -> Unit = {},
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
        AppShowcaseHeading(labels, icon, onViewAll, Modifier.padding(contentPadding))
        when (state) {
            AppShowcaseState.Loading -> ShowcaseMessage(Modifier.padding(contentPadding)) {
                CircularWavyProgressIndicator()
                Text(labels.loading, style = MaterialTheme.typography.bodyMedium)
            }
            AppShowcaseState.Empty -> ShowcaseMessage(Modifier.padding(contentPadding)) {
                Text(labels.empty, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            AppShowcaseState.Failed -> ShowcaseMessage(Modifier.padding(contentPadding)) {
                Text(
                    labels.failed,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f, fill = false),
                )
                TextButton(onClick = onRetry) { Text(labels.retry) }
            }
            is AppShowcaseState.Ready -> ShowcaseRow(state.apps, labels, onAppClick, onAppAction, contentPadding, onCardsVisibilityChanged)
        }
    }
}
