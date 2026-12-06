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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.advanced.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.extensions.openAppStorageSettings
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers.isRetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.lists.animatedItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.PreferenceCategoryItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.PreferenceItemDefaults
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.SettingsPreferenceItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.sheets.IssueReporterSheet
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.contentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.advanced.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.advanced.ui.analytics.ADVANCED_SETTINGS_SCREEN
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.advanced.ui.analytics.AdvancedSettingsPreferenceKeys
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.advanced.ui.analytics.advancedPreferenceTapEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.advanced.ui.contracts.AdvancedSettingsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.advanced.ui.states.AdvancedSettingsUiState
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.DeveloperOptionsScreen
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR

/**
 * Displays a link to system storage settings and unlocked developer options.
 *
 * A bound [IssueReporterSheet] enables bug reporting. Its visibility survives configuration changes.
 */
@Composable
fun AdvancedSettingsScreen() {
    val viewModel: AdvancedSettingsViewModel = koinViewModel()
    val state: AdvancedSettingsUiState by viewModel.state.collectAsStateWithLifecycle()
    val navigator = LocalShellNavigator.current
    val context = LocalContext.current
    val issueReporterSheet: IssueReporterSheet? = getKoin().getOrNull()
    var showIssueReporter: Boolean by rememberSaveable { mutableStateOf(value = false) }

    ScreenHost(
        screen = ADVANCED_SETTINGS_SCREEN,
        viewModel = viewModel,
        onMessageAction = { message ->
            if (message.isRetry) {
                viewModel.onEvent(event = AdvancedSettingsEvent.ObserveDeveloperOptions)
            }
        },
    ) {
        AdvancedSettingsScreenContent(
            state = state,
            onOpenStorageSettings = {
                if (!context.openAppStorageSettings()) {
                    Toast.makeText(context, CoreUiR.string.screen_error_generic, Toast.LENGTH_SHORT).show()
                }
            },
            onReportBug = { showIssueReporter = true },
            onOpenDeveloperOptions = { navigator.navigate(key = DeveloperOptionsScreen) },
            contentPadding = contentPadding(),
            showBugReport = issueReporterSheet != null,
        )
    }

    if (showIssueReporter) {
        issueReporterSheet?.Show(onDismissRequest = { showIssueReporter = false })
    }
}

/**
 * Renders advanced settings rows for [state] and reports row actions through callbacks.
 *
 * @param showBugReport Whether the issue reporter is available.
 * @param contentPadding Shell insets applied inside the list.
 */
@Composable
internal fun AdvancedSettingsScreenContent(
    state: AdvancedSettingsUiState,
    onOpenStorageSettings: () -> Unit,
    onReportBug: () -> Unit,
    onOpenDeveloperOptions: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    showBugReport: Boolean = false,
) {
    val rowModifier = Modifier.padding(
        horizontal = MaterialTheme.spacing.large,
        vertical = MaterialTheme.spacing.extraTiny,
    )
    val rowShapes = PreferenceItemDefaults.segmentedShapes(
        index = 0,
        count = 1,
    )

    LazyColumn(
        contentPadding = contentPadding,
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(space = ListItemDefaults.SegmentedGap),
    ) {
        if (showBugReport) {
            animatedItem {
                PreferenceCategoryItem(title = stringResource(id = R.string.error_reporting))
            }

            animatedItem {
                SettingsPreferenceItem(
                    title = stringResource(id = R.string.bug_report),
                    summary = stringResource(id = R.string.summary_preference_settings_bug_report),
                    onClick = onReportBug,
                    ga4Event = advancedPreferenceTapEvent(preferenceKey = AdvancedSettingsPreferenceKeys.BUG_REPORT),
                    shapes = rowShapes,
                    modifier = rowModifier,
                )
            }
        }

        animatedItem {
            PreferenceCategoryItem(title = stringResource(id = R.string.storage_management))
        }

        animatedItem {
            SettingsPreferenceItem(
                title = stringResource(id = R.string.storage_and_cache),
                summary = stringResource(id = R.string.summary_preference_settings_storage),
                onClick = onOpenStorageSettings,
                ga4Event = advancedPreferenceTapEvent(preferenceKey = AdvancedSettingsPreferenceKeys.STORAGE_AND_CACHE),
                shapes = rowShapes,
                modifier = rowModifier,
            )
        }

        if (state.developerOptionsUnlocked) {
            animatedItem {
                PreferenceCategoryItem(title = stringResource(id = R.string.developer))
            }

            animatedItem {
                SettingsPreferenceItem(
                    title = stringResource(id = R.string.developer_options),
                    summary = stringResource(id = R.string.summary_preference_settings_developer_options),
                    onClick = onOpenDeveloperOptions,
                    ga4Event = advancedPreferenceTapEvent(preferenceKey = AdvancedSettingsPreferenceKeys.DEVELOPER_OPTIONS),
                    shapes = rowShapes,
                    modifier = rowModifier,
                )
            }
        }
    }
}
