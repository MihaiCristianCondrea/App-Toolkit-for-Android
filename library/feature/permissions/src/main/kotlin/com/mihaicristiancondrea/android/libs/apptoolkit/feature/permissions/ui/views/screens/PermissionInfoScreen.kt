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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.views.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenStateHandler
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.navigation.LargeTopAppBarWithScaffold
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.PermissionsActivity
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.PermissionsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.PermissionsScreenContent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.PermissionsViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.analytics.PERMISSIONS_SCREEN
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.contracts.PermissionsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.mappers.toPermissionSettingsConfig
import org.koin.compose.viewmodel.koinViewModel

/**
 * The permission catalogue as a page of its own, for [PermissionsActivity]: the same content as
 * [PermissionsScreen] under a large top app bar with a back arrow, because no shell draws one
 * around it. It reports its visits under the same screen name, and shows the same loading, empty
 * and retryable failure states through [ScreenStateHandler].
 *
 * @param onBack Called when the back arrow is pressed. [PermissionsActivity] finishes, which
 * returns to the system's settings.
 * @param viewModel Loads the installed host's permissions; the activity's Koin binding by default.
 */
@Composable
fun PermissionInfoScreen(
    onBack: () -> Unit,
    viewModel: PermissionsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LargeTopAppBarWithScaffold(
        title = stringResource(id = R.string.permissions),
        onBackClicked = onBack,
    ) { paddingValues ->
        ScreenHost(screen = PERMISSIONS_SCREEN) {
            ScreenStateHandler(
                state = state.permissions,
                contentPadding = paddingValues,
                onRetry = { viewModel.onEvent(event = PermissionsEvent.Load) },
                showAd = false,
            ) { ready ->
                PermissionsScreenContent(
                    paddingValues = paddingValues,
                    settingsConfig = ready.value.toPermissionSettingsConfig(),
                )
            }
        }
    }
}
