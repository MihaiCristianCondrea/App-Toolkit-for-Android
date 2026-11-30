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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui

import android.app.Activity
import android.content.Context
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoneyOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.constants.ads.AdsQualifiers
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.extensions.context.openUrl
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.ads.AdsConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenStateHandler
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.contentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.analytics.SUPPORT_SCREEN
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.constants.ShortenLinkConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.contracts.SupportEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.states.SupportUiState
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.views.SupportList
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.qualifier.named

/**
 * The support page: donation tiers bought through Google Play, a web ad link and a native ad. It
 * is the body of the page `supportScreen()` registers, which the overflow menu's `supportUs()` entry
 * opens.
 *
 * Owns [SupportViewModel], tracking and messages. A purchase needs the host activity, so a tap
 * while there is none does nothing.
 */
@Composable
fun SupportScreen() {
    val viewModel: SupportViewModel = koinViewModel()
    val state: SupportUiState by viewModel.state.collectAsStateWithLifecycle()
    val context: Context = LocalContext.current
    val activity: Activity? = LocalActivity.current
    val adsConfig: AdsConfig = koinInject(qualifier = named(name = AdsQualifiers.SUPPORT_NATIVE_AD))

    ScreenHost(screen = SUPPORT_SCREEN, status = state.donationOptions, viewModel = viewModel) {
        SupportScreenContent(
            state = state,
            onEvent = viewModel::onEvent,
            onDonate = { productId ->
                activity?.let { host ->
                    viewModel.onEvent(
                        SupportEvent.Donate(productId = productId, activity = host),
                    )
                }
            },
            onOpenWebAd = { context.openUrl(ShortenLinkConstants.LINKVERTISE_APP_DIRECT_LINK) },
            contentPadding = contentPadding(),
            adUnitId = adsConfig.bannerAdUnitId.takeIf(String::isNotBlank),
        )
    }
}

/**
 * Renders the donation tiers, the web ad and the native ad for [state], or the loading, empty or
 * failure state. Each button logs its own tap through its `ga4Event`. The failure state keeps the
 * money icon and offers a retry when the failure is retryable.
 *
 * @param onEvent Receives the events [SupportViewModel] handles.
 * @param onDonate A donation tier was tapped. Launching the purchase needs the activity, so it
 * belongs to the caller.
 * @param onOpenWebAd The web ad button was tapped. Opening the link needs a `Context`.
 * @param contentPadding Padding from the shell, applied inside the list and the state screens.
 * @param adUnitId The native ad slot's unit, or null or blank when no ad should show.
 */
@Composable
internal fun SupportScreenContent(
    state: SupportUiState,
    onEvent: (SupportEvent) -> Unit,
    onDonate: (productId: String) -> Unit,
    onOpenWebAd: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    adUnitId: String? = null,
) {
    ScreenStateHandler(
        state = state.donationOptions,
        modifier = modifier,
        contentPadding = contentPadding,
        onRetry = { onEvent(SupportEvent.QueryProductDetails) },
        icon = Icons.Outlined.MoneyOff,
    ) { ready ->
        SupportList(
            donationOptions = ready.value,
            isBillingInProgress = state.isBillingInProgress,
            onDonate = onDonate,
            onOpenWebAd = onOpenWebAd,
            contentPadding = contentPadding,
            adUnitId = adUnitId,
        )
    }
}
