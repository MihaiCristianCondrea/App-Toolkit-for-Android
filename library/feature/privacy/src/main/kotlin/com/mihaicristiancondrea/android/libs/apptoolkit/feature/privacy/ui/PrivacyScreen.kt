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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.ui

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.extensions.openUrl
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenActionHandler
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenStateHandler
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.preferences.PreferenceItemDefaults
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.lists.animatedItems
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.PreferenceCategoryItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.SettingsPreferenceItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.contentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.ui.analytics.PRIVACY_SCREEN
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.ui.analytics.privacyLinkEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.ui.contracts.PrivacyEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.ui.contracts.PrivacyItemAction
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.ui.models.PrivacyItem
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.ui.states.PrivacyUiState
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.ShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.AdsSettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.DiagnosticsSettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.PermissionsScreen
import org.koin.compose.viewmodel.koinViewModel

/**
 * Shows the configured legal links and opens the permissions, ads, and diagnostics pages.
 *
 * Owns [PrivacyViewModel], tracking and navigation. Each tap reports [PrivacyEvent.ItemClicked],
 * then link rows open in the browser and page rows navigate to their Toolkit key, so an app
 * replaces one of those pages by registering the key.
 */
@Composable
fun PrivacyScreen() {
    val viewModel: PrivacyViewModel = koinViewModel()
    val state: PrivacyUiState by viewModel.state.collectAsStateWithLifecycle()
    val context: Context = LocalContext.current
    val navigator: ShellNavigator = LocalShellNavigator.current

    ScreenHost(screen = PRIVACY_SCREEN, status = state.items) {
        ScreenActionHandler(
            onEvent = viewModel::onEvent,
            handleAction = { action: PrivacyItemAction, dispatch ->
                dispatch(PrivacyEvent.ItemClicked(action = action))
                when (action) {
                    is PrivacyItemAction.OpenUrl -> context.openUrl(url = action.url)
                    is PrivacyItemAction.OpenPermissions -> navigator.navigate(key = PermissionsScreen)
                    is PrivacyItemAction.OpenAds -> navigator.navigate(key = AdsSettingsScreen)
                    is PrivacyItemAction.OpenUsageAndDiagnostics -> navigator.navigate(key = DiagnosticsSettingsScreen)
                }
            },
        ) { onAction ->
            PrivacyScreenContent(
                state = state,
                onRetry = { viewModel.onEvent(event = PrivacyEvent.Load) },
                onAction = onAction,
                contentPadding = contentPadding(),
            )
        }
    }
}

/**
 * Renders the privacy rows for [state] and reports row actions and retry requests. A row that
 * opens a link reports it through its `ga4Event`; a row that opens a page leaves that to the page's
 * screen view.
 *
 * @param onRetry Reloads the rows from the failure state.
 * @param onAction Receives the action of the tapped row.
 * @param contentPadding Padding from the shell, applied inside the list and the state screens.
 */
@Composable
internal fun PrivacyScreenContent(
    state: PrivacyUiState,
    onRetry: () -> Unit,
    onAction: (PrivacyItemAction) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    ScreenStateHandler(
        state = state.items,
        modifier = modifier,
        contentPadding = contentPadding,
        onRetry = onRetry,
    ) { ready ->
        LazyColumn(
            contentPadding = contentPadding,
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(space = ListItemDefaults.SegmentedGap),
        ) {
            animatedItems(
                items = ready.value,
                key = { it.key },
            ) { item ->
                when (item) {
                    is PrivacyItem.Header -> PreferenceCategoryItem(title = item.title.asString())

                    is PrivacyItem.Preference -> SettingsPreferenceItem(
                        title = item.title.asString(),
                        summary = item.summary.asString(),
                        shapes = PreferenceItemDefaults.segmentedShapes(index = item.index, count = item.count),
                        onClick = { onAction(item.action) },
                        ga4Event = (item.action as? PrivacyItemAction.OpenUrl)?.let { privacyLinkEvent(link = item.key) },
                        modifier = Modifier.padding(horizontal = MaterialTheme.spacing.large),
                    )
                }
            }
        }
    }
}
