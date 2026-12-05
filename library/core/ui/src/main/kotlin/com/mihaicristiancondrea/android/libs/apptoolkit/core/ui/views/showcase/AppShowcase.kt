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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.size.size
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.showcase.AppShowcaseLabels
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.showcase.AppShowcaseState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.showcase.ShowcaseApp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.animateVisibility
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.lists.animatedItems
import kotlinx.collections.immutable.ImmutableList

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

@Composable
private fun AppShowcaseHeading(labels: AppShowcaseLabels, icon: ImageVector, onViewAll: () -> Unit, modifier: Modifier) {
    Row(
        modifier = modifier.animateVisibility().fillMaxWidth().padding(start = MaterialTheme.spacing.extraSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(size = MaterialTheme.size.small))
        Text(
            text = labels.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        TextButton(
            onClick = onViewAll,
            modifier = Modifier.semantics { contentDescription = labels.viewAllDescription },
        ) {
            Text(labels.viewAll)
            Icon(
                Icons.AutoMirrored.Outlined.OpenInNew,
                contentDescription = null,
                modifier = Modifier
                    .padding(start = ButtonDefaults.IconSpacing)
                    .size(ButtonDefaults.IconSize),
            )
        }
    }
}

@Composable
private fun ShowcaseMessage(modifier: Modifier, content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = 96.dp).semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        content = content,
    )
}

@Composable
private fun ShowcaseRow(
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
