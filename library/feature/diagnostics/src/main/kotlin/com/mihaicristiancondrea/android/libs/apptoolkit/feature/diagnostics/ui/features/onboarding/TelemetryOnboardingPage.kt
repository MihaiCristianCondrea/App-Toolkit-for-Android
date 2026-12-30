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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.diagnostics.ui.features.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.size.size
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalPageSnackbarHostState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.LegalLinks
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.messages.MessageHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.rememberPageSnackbarHostState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.snackbar.DefaultSnackbarHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.ExtraExtraLargeCompactVerticalSpacer
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.ExtraLargeVerticalSpacer
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.LargeVerticalSpacer
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.diagnostics.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.diagnostics.data.models.UsageAndDiagnosticsSettings
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.diagnostics.ui.UsageAndDiagnosticsViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.diagnostics.ui.contracts.UsageAndDiagnosticsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.diagnostics.ui.states.UsageAndDiagnosticsUiState
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.diagnostics.ui.views.PrivacyPolicySection
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.diagnostics.ui.views.UsageAndDiagnosticsToggleCard
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.diagnostics.ui.views.dialogs.FirebaseConsentDialog
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR

/**
 * The usage and diagnostics page of onboarding: the reporting toggle, the privacy choices dialog
 * and the privacy policy link. An app lists an `OnboardingPage.Custom` page for it and draws it
 * from the `OnboardingPageContent` it binds for that key. It lives here, with the settings it edits,
 * so onboarding does not depend on this feature.
 *
 * A failed write shows as a snackbar at the bottom of the page, or through the page frame's host
 * when there is one.
 *
 * @param isSelected Whether this page is the one selected in the onboarding pager; the dialog
 * only shows on the selected page.
 */
@Composable
fun TelemetryOnboardingPage(isSelected: Boolean) {
    val viewModel: UsageAndDiagnosticsViewModel = koinViewModel()
    val privacyPolicyUrl = koinInject<LegalLinks>().privacyPolicyUrl
    val state: UsageAndDiagnosticsUiState by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState: SnackbarHostState = rememberPageSnackbarHostState()
    val drawsOwnHost: Boolean = snackbarHostState !== LocalPageSnackbarHostState.current

    Box(modifier = Modifier.fillMaxSize()) {
        TelemetryOnboardingPageContent(
            state = state,
            privacyPolicyUrl = privacyPolicyUrl,
            isSelected = isSelected,
            onEvent = viewModel::onEvent,
        )

        if (drawsOwnHost) {
            DefaultSnackbarHost(
                snackbarState = snackbarHostState,
                modifier = Modifier.align(alignment = Alignment.BottomCenter),
            )
        }
    }

    MessageHost(
        viewModel = viewModel,
        snackbarHostState = snackbarHostState,
        drawHost = false,
    )
}

/**
 * The onboarding page for [state]. Until the stored choices arrive the toggle shows off and the
 * dialog waits. A failed read replaces the consent controls with the error message and a retry
 * action when retryable. The dialog opens the first time the page is reached, and its visibility
 * is saved across rotation.
 *
 * @param onEvent Receives the events [UsageAndDiagnosticsViewModel] handles.
 */
@Composable
internal fun TelemetryOnboardingPageContent(
    state: UsageAndDiagnosticsUiState,
    privacyPolicyUrl: String,
    isSelected: Boolean,
    onEvent: (UsageAndDiagnosticsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isDetailsDialogVisible by rememberSaveable { mutableStateOf(value = true) }
    val settings: UsageAndDiagnosticsSettings? = (state.settings as? Loadable.Ready)?.value
    val failedState: Loadable.Failed? = state.settings as? Loadable.Failed

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = MaterialTheme.spacing.large)
            .verticalScroll(state = rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Outlined.Analytics,
                contentDescription = null,
                modifier = Modifier.size(size = MaterialTheme.size.huge),
                tint = MaterialTheme.colorScheme.primary,
            )

            ExtraLargeVerticalSpacer()

            Text(
                text = stringResource(id = R.string.onboarding_crashlytics_title),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 30.sp,
                    textAlign = TextAlign.Center,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )

            LargeVerticalSpacer()

            Text(
                text = stringResource(id = R.string.onboarding_crashlytics_description),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = MaterialTheme.spacing.large),
            )

            ExtraExtraLargeCompactVerticalSpacer()

            if (failedState != null) {
                Text(
                    text = failedState.message.asString(),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = MaterialTheme.spacing.large),
                )

                if (failedState.retryable) {
                    LargeVerticalSpacer()
                    GeneralButton(
                        style = GeneralButtonStyle.Outlined,
                        onClick = { onEvent(UsageAndDiagnosticsEvent.Load) },
                        modifier = Modifier.fillMaxWidth(),
                        icon = IconSource.Vector(imageVector = Icons.Outlined.Refresh),
                        label = stringResource(id = CoreUiR.string.try_again),
                    )
                }
            } else {
                UsageAndDiagnosticsToggleCard(
                    switchState = settings?.usageAndDiagnostics ?: false,
                    onCheckedChange = { isChecked ->
                        onEvent(UsageAndDiagnosticsEvent.SetUsageAndDiagnostics(enabled = isChecked))
                    },
                )

                LargeVerticalSpacer()

                GeneralButton(
                    style = GeneralButtonStyle.Outlined,
                    onClick = { isDetailsDialogVisible = true },
                    modifier = Modifier.fillMaxWidth(),
                    icon = IconSource.Vector(imageVector = Icons.Outlined.PrivacyTip),
                    contentDescription = stringResource(id = R.string.onboarding_crashlytics_show_details_button_cd),
                    label = stringResource(id = R.string.onboarding_crashlytics_show_details_button),
                )
            }

            LargeVerticalSpacer()

            PrivacyPolicySection(privacyPolicyUrl = privacyPolicyUrl)
        }
    }

    if (isSelected && isDetailsDialogVisible && (settings != null)) {
        FirebaseConsentDialog(
            settings = settings,
            onDismissRequest = { isDetailsDialogVisible = false },
            onAllowAll = {
                onEvent(UsageAndDiagnosticsEvent.AllowAllConsent)
                isDetailsDialogVisible = false
            },
            onAllowEssentials = {
                onEvent(UsageAndDiagnosticsEvent.AllowEssentialConsent)
                isDetailsDialogVisible = false
            },
            onConfirmSelection = { isDetailsDialogVisible = false },
            onAnalyticsConsentChanged = { granted ->
                onEvent(UsageAndDiagnosticsEvent.SetAnalyticsConsent(granted = granted))
            },
            onAdStorageConsentChanged = { granted ->
                onEvent(UsageAndDiagnosticsEvent.SetAdStorageConsent(granted = granted))
            },
            onAdUserDataConsentChanged = { granted ->
                onEvent(UsageAndDiagnosticsEvent.SetAdUserDataConsent(granted = granted))
            },
            onAdPersonalizationConsentChanged = { granted ->
                onEvent(UsageAndDiagnosticsEvent.SetAdPersonalizationConsent(granted = granted))
            },
        )
    }
}
