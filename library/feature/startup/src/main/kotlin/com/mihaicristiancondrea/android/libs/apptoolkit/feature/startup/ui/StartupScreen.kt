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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.ui

import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.modifiers.bounceClick
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.StateContent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.fab.AnimatedExtendedFloatingActionButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.layouts.LoadingScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.navigation.TopAppBarScaffold
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.ui.analytics.STARTUP_SCREEN
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.ui.contracts.StartupEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.ui.providers.StartupProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.ui.states.ConsentRequestStatus
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.ui.states.StartupUiState
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.ui.views.StartupWelcome
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.models.ConsentHost
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.compositions.LocalShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.keys.OnboardingScreen
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

/**
 * The startup start screen: the welcome illustration, the terms and privacy notice, and Agree,
 * which hands over to `OnboardingScreen`. There is no shell under it, so back leaves the app.
 *
 * Asks for [StartupProvider.requiredPermissions] once per screen instance. That decision is saved
 * across rotation and the resume the permission dialog causes, so a person who declined is not
 * asked again on the spot. Consent is asked for on every resume until it settles.
 */
@Composable
fun StartupScreen() {
    val viewModel: StartupViewModel = koinViewModel()
    val state: StartupUiState by viewModel.state.collectAsStateWithLifecycle()
    val provider: StartupProvider = koinInject()
    val navigator = LocalShellNavigator.current
    val activity = LocalActivity.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { }
    var hasRequestedPermissions by rememberSaveable { mutableStateOf(false) }

    LifecycleResumeEffect(Unit) {
        if (!hasRequestedPermissions && provider.requiredPermissions.isNotEmpty()) {
            hasRequestedPermissions = true
            permissionLauncher.launch(provider.requiredPermissions)
        }
        viewModel.onEvent(StartupEvent.RequestConsent(host = activity?.let(::ConsentHost)))
        onPauseOrDispose { }
    }

    ScreenHost(screen = STARTUP_SCREEN, status = state.consent) {
        StartupScreenContent(
            state = state,
            onContinue = { navigator.continueStart(OnboardingScreen) },
        )
    }
}

/**
 * Renders [state]: a loading screen until consent settles, then the welcome page with Agree.
 *
 * @param onContinue Agree was tapped. Navigation belongs to the caller.
 */
@Composable
internal fun StartupScreenContent(
    state: StartupUiState,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StateContent(state = state.consent, modifier = modifier, label = "StartupConsent") { consent ->
        when (consent) {
            is ConsentRequestStatus.Pending -> LoadingScreen()

            is ConsentRequestStatus.Settled -> TopAppBarScaffold(
                title = stringResource(id = R.string.welcome),
                content = { paddingValues -> StartupWelcome(paddingValues = paddingValues) },
                floatingActionButton = {
                    AnimatedExtendedFloatingActionButton(
                        modifier = Modifier.bounceClick(),
                        text = { Text(text = stringResource(id = R.string.agree)) },
                        onClick = onContinue,
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                            )
                        },
                    )
                },
            )
        }
    }
}
