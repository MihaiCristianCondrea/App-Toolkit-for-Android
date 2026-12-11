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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui

import android.content.Context
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.constants.AppLinks
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.extensions.openUrl
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenStateHandler
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.contentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.analytics.ADS_SETTINGS_SCREEN
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics.logExternalLink
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.analytics.ADS_SETTINGS_SCREEN_NAME
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.analytics.AdsSettingsPreferenceKeys
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.contracts.AdsSettingsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.states.AdsSettingsUiState
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.settings.AdsSettingsList
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.models.ConsentHost
import org.koin.compose.viewmodel.koinViewModel

/**
 * The ad preferences page, which `adsSettingsScreen()` registers and the privacy page opens. Debug
 * builds show the display ads switch, release builds the reduce ads switch.
 *
 * Owns [AdsSettingsViewModel], tracking and its messages, such as a failed write or consent
 * request. The personalized ads row opens the UMP privacy form from the current activity, and
 * Learn more opens the AdMob help center.
 */
@Composable
fun AdsSettingsScreen() {
    val viewModel: AdsSettingsViewModel = koinViewModel()
    val state: AdsSettingsUiState by viewModel.state.collectAsStateWithLifecycle()
    val telemetry = LocalTelemetry.current
    val context: Context = LocalContext.current
    val activity = LocalActivity.current
    val consentHost: ConsentHost? = remember(key1 = activity) { activity?.let(::ConsentHost) }

    ScreenHost(screen = ADS_SETTINGS_SCREEN, status = state.preferences, viewModel = viewModel) {
        AdsSettingsScreenContent(
            state = state,
            onEvent = viewModel::onEvent,
            showDisplayAdsSwitch = viewModel.showDisplayAdsSwitch,
            onOpenPrivacyForm = {
                consentHost?.let { host ->
                    viewModel.onEvent(event = AdsSettingsEvent.RequestConsent(host = host))
                }
            },
            onLearnMore = {
                telemetry.logExternalLink(screen = ADS_SETTINGS_SCREEN_NAME, link = AdsSettingsPreferenceKeys.LEARN_MORE)
                context.openUrl(url = AppLinks.ADS_HELP_CENTER)
            },
            contentPadding = contentPadding(),
        )
    }
}

/**
 * The ads switch, the personalized ads row (while UMP requires privacy options) and the ads note
 * for [state], or its loading or failure state.
 *
 * @param onEvent Receives the events [AdsSettingsViewModel] handles.
 * @param showDisplayAdsSwitch Shows the display ads switch instead of the reduce ads switch.
 * @param onOpenPrivacyForm The personalized ads row was tapped.
 * @param onLearnMore The note's Learn more was tapped.
 * @param contentPadding Padding from the shell, applied inside the list and the state screens.
 */
@Composable
internal fun AdsSettingsScreenContent(
    state: AdsSettingsUiState,
    onEvent: (AdsSettingsEvent) -> Unit,
    showDisplayAdsSwitch: Boolean,
    onOpenPrivacyForm: () -> Unit,
    onLearnMore: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    ScreenStateHandler(
        state = state.preferences,
        modifier = modifier,
        contentPadding = contentPadding,
        onRetry = { onEvent(AdsSettingsEvent.Load) },
    ) { (preferences) ->
        AdsSettingsList(
            preferences = preferences,
            onEvent = onEvent,
            showDisplayAdsSwitch = showDisplayAdsSwitch,
            showPrivacyOptions = state.showPrivacyOptions,
            onOpenPrivacyForm = onOpenPrivacyForm,
            onLearnMore = onLearnMore,
            contentPadding = contentPadding,
        )
    }
}
