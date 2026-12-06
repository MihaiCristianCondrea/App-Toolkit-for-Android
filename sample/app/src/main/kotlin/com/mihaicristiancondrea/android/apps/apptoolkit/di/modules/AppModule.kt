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

package com.mihaicristiancondrea.android.apps.apptoolkit.di.modules

import android.Manifest
import com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.MainViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.PlayScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.NumbersScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.ToolkitTilesScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.ui.models.StartupDestination
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.ui.models.StartupDestinations
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.data.models.StartupPermissions
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.usecases.RequestInAppReviewUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R as TilesR

/**
 * Main application module for `:sample:app`.
 *
 * Holds the wiring that needs to see more than one feature: the main screen's view model, the
 * startup-screen choices and the toolkit extension points this app implements. Features stay
 * unaware of each other; the drawer and tabs are declared in `appGraph`.
 */
val appModule: Module = module {
    single { StartupPermissions(permissions = listOf(Manifest.permission.POST_NOTIFICATIONS)) }

    viewModel {
        MainViewModel(
            consentRepository = get(),
            requestInAppReviewUseCase = get<RequestInAppReviewUseCase>(),
            inAppUpdateRepository = get(),
            telemetryRepository = get(),
        )
    }

    // The startup page offers the app's top-level destinations, in bottom-bar order. MainActivity
    // maps the stored route back to a tab with `startKeyFor`.
    single {
        StartupDestinations(
            destinations = listOf(
                StartupDestination(route = ToolkitTilesScreen.ROUTE_ID, label = TilesR.string.tiles_title),
                StartupDestination(route = NumbersScreen.ROUTE_ID, label = TilesR.string.measure_title),
                StartupDestination(route = PlayScreen.ROUTE_ID, label = TilesR.string.play_title),
            ),
        )
    }
}
