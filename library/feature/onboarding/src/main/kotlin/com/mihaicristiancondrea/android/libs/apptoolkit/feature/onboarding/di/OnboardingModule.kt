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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.di

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.repositories.OnboardingRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.di.constants.DataStoreQualifiers
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.local.DefaultOnboardingPreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.local.OnboardingPreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.repositories.DefaultOnboardingRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.local.OnboardingPagesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.repositories.DefaultOnboardingPagesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.repositories.OnboardingPagesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.ui.OnboardingViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.ui.features.theme.OnboardingThemeViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * Registers the onboarding preference source, the completion and pages repositories,
 * [OnboardingViewModel], and [OnboardingThemeViewModel].
 *
 * The host binds an [OnboardingPagesDataSource] in a module loaded after this one and, for its
 * custom pages, [OnboardingPageContents][com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.ui.models.OnboardingPageContents].
 */
val onboardingModule: Module = module {
    single<OnboardingPreferencesDataSource> {
        DefaultOnboardingPreferencesDataSource(
            dataStore = get(qualifier = named(name = DataStoreQualifiers.SETTINGS)),
        )
    }
    single<OnboardingRepository> {
        DefaultOnboardingRepository(preferences = get())
    }
    single<OnboardingPagesRepository> {
        DefaultOnboardingPagesRepository(dataSource = get())
    }
    viewModel {
        OnboardingViewModel(
            onboardingRepository = get(),
            consentRepository = get(),
            pagesRepository = get(),
            telemetryRepository = get(),
        )
    }
    viewModel {
        OnboardingThemeViewModel(
            preferences = get(),
            seasonal = get(),
            telemetryRepository = get(),
        )
    }
}
