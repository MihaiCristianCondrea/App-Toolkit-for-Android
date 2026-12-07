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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.ui

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics.SettingsAnalytics
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.DisplayPreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.ThemePreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.LoggedScreenViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers.toErrorMessage
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers.toFailed
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.ui.analytics.DISPLAY_SETTINGS_SCREEN_NAME
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.ui.analytics.DisplaySettingsAnalytics
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.ui.analytics.displaySettingEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.ui.constants.DisplaySettingsOperationNames
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.ui.contracts.DisplaySettingsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.ui.models.DisplaySettings
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.ui.states.DisplaySettingsUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Follows and stores the display preferences the display settings screen shows. A failed read
 * replaces them with a retryable failure; a failed write keeps them on screen and shows an error
 * message.
 */
class DisplaySettingsViewModel(
    private val displayPreferences: DisplayPreferencesRepository,
    private val themePreferences: ThemePreferencesRepository,
    telemetryRepository: TelemetryRepository,
) : LoggedScreenViewModel<DisplaySettingsUiState, DisplaySettingsEvent>(
    initialState = DisplaySettingsUiState(),
    telemetryRepository = telemetryRepository,
    screenName = DISPLAY_SETTINGS_SCREEN_NAME,
    viewModelName = "DisplaySettingsViewModel",
) {
    private var observeJob: Job? = null

    init {
        onEvent(event = DisplaySettingsEvent.Load)
    }

    override fun handleEvent(event: DisplaySettingsEvent) {
        when (event) {
            is DisplaySettingsEvent.Load -> observePreferences()

            is DisplaySettingsEvent.ThemeModeChanged ->
                persist(
                    action = DisplaySettingsOperationNames.SET_THEME_MODE,
                    change = displaySettingEvent(
                        setting = SettingsAnalytics.Settings.THEME_MODE,
                        value = SettingsAnalytics.themeModeValue(mode = event.mode),
                    ),
                ) {
                    themePreferences.selectThemeMode(mode = event.mode)
                }

            is DisplaySettingsEvent.DynamicColorsChanged ->
                persist(
                    action = DisplaySettingsOperationNames.SET_DYNAMIC_COLORS,
                    change = displaySettingEvent(setting = SettingsAnalytics.Settings.DYNAMIC_COLOR, enabled = event.enabled),
                ) {
                    themePreferences.setDynamicColors(enabled = event.enabled)
                }

            is DisplaySettingsEvent.BouncyButtonsChanged ->
                persist(
                    action = DisplaySettingsOperationNames.SET_BOUNCY_BUTTONS,
                    change = displaySettingEvent(setting = DisplaySettingsAnalytics.BOUNCY_BUTTONS, enabled = event.enabled),
                ) {
                    displayPreferences.setBouncyButtons(enabled = event.enabled)
                }

            is DisplaySettingsEvent.BottomBarLabelsChanged ->
                persist(
                    action = DisplaySettingsOperationNames.SET_SHOW_BOTTOM_BAR_LABELS,
                    change = displaySettingEvent(setting = DisplaySettingsAnalytics.BOTTOM_BAR_LABELS, enabled = event.show),
                ) {
                    displayPreferences.setShowBottomBarLabels(show = event.show)
                }

            is DisplaySettingsEvent.LanguageChanged ->
                persist(
                    action = DisplaySettingsOperationNames.SET_LANGUAGE,
                    change = displaySettingEvent(setting = SettingsAnalytics.Settings.LANGUAGE, value = event.language),
                ) {
                    displayPreferences.setLanguage(language = event.language)
                }

            is DisplaySettingsEvent.StartupRouteChanged ->
                persist(
                    action = DisplaySettingsOperationNames.SET_STARTUP_PAGE,
                    change = displaySettingEvent(setting = SettingsAnalytics.Settings.STARTUP_PAGE, value = event.route),
                ) {
                    displayPreferences.setStartupPage(route = event.route)
                }
        }
    }

    /** Follows the stored preferences. A retry restarts the collection that failed. */
    private fun observePreferences() {
        observeJob = observeJob.restart {
            setState { copy(settings = Loadable.Loading) }
            storedSettings().collectReport(
                action = DisplaySettingsOperationNames.OBSERVE_PREFERENCES,
                onError = { error -> setState { copy(settings = error.toFailed()) } },
            ) { settings ->
                setState { copy(settings = Loadable.Ready(value = settings)) }
            }
        }
    }

    private fun storedSettings(): Flow<DisplaySettings> = combine(
        themePreferences.themeMode,
        themePreferences.dynamicColors,
        displayPreferences.bouncyButtons,
        displayPreferences.showBottomBarLabels,
        combine(
            displayPreferences.language,
            displayPreferences.startupPage(default = ""),
        ) { language, startupRoute -> language to startupRoute },
    ) { themeMode, dynamicColors, bouncyButtons, showBottomBarLabels, (language, startupRoute) ->
        DisplaySettings(
            themeMode = themeMode,
            dynamicColors = dynamicColors,
            bouncyButtons = bouncyButtons,
            showBottomBarLabels = showBottomBarLabels,
            language = language,
            startupRoute = startupRoute,
        )
    }

    /**
     * Runs one preference write as [action], then reports [change]. Every write completes on its
     * own, since each one is a separate choice; a failure shows an error message, the stored value
     * stays on screen and nothing is reported.
     */
    private fun persist(action: String, change: AnalyticsEvent, write: suspend () -> Unit) {
        launchReport(
            action = action,
            onError = { error -> showMessage(message = error.toErrorMessage()) },
        ) {
            write()
            telemetryRepository.logEvent(event = change)
        }
    }
}
