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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalContentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.suggestions.SuggestionGroup
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.ButtonMeasurements
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.layouts.sections.StatusHero
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.layouts.sections.SuggestionsSection
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.statusCardEntrance
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.LargeVerticalSpacer
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * A search or a filter that matched nothing, with ways to go on: "Nothing found", what did not match,
 * and what to try instead. A screen that has no content at all is [NoDataScreen]'s.
 *
 * ```
 * NothingFoundPage(
 *     message = stringResource(R.string.no_tools_found, query),
 *     illustration = { entrance -> Illustration(entrance) },
 *     suggestions = persistentListOf(SuggestionGroup(title = tryTitle, suggestions = tools)),
 *     ad = { TitledNativeAd(adUnitId = adUnitId) },
 * )
 * ```
 *
 * @param message What did not match, such as the search. It takes two lines at most, and TalkBack
 * reads it again as the search changes.
 * @param illustration Draws the picture. Pass the modifier it receives on; it holds the entrance.
 * @param contentPadding The bars around the page, which it scrolls behind.
 * @param suggestions What to offer instead. Groups without a suggestion are left out.
 * @param ad The page's ad, after the suggestions. It takes no room while it draws nothing.
 * @param onClearSearch Empties the search. Its button shows only when there is nothing to suggest.
 * @param action The button that brings the content back, such as removing the filter.
 */
@Composable
fun NothingFoundPage(
    message: String,
    illustration: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = LocalContentPadding.current,
    suggestions: ImmutableList<SuggestionGroup> = persistentListOf(),
    ad: (@Composable () -> Unit)? = null,
    onClearSearch: (() -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
) {
    val groups = suggestions.filter { group -> group.suggestions.isNotEmpty() }
    StatusPage(modifier = modifier, contentPadding = contentPadding) {
        StatusHero(
            title = stringResource(id = R.string.nothing_found),
            message = message,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            messageMaxLines = 2,
            illustration = illustration,
        )
        if (action != null) {
            LargeVerticalSpacer()
            action()
        }
        if (onClearSearch != null && groups.isEmpty()) {
            LargeVerticalSpacer()
            GeneralButton(
                measurements = ButtonMeasurements.Medium,
                style = GeneralButtonStyle.Tonal,
                onClick = onClearSearch,
                icon = IconSource.Vector(Icons.Outlined.Close),
                label = stringResource(id = R.string.clear_search),
            )
        }
        if (groups.isNotEmpty() || ad != null) {
            LargeVerticalSpacer()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusCardEntrance(order = 0),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
            ) {
                groups.forEach { group -> SuggestionsSection(group = group) }
                ad?.invoke()
            }
        }
    }
}
