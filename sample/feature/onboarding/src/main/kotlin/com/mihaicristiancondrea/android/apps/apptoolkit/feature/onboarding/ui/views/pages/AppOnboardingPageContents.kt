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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.onboarding.ui.views.pages

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.diagnostics.ui.features.onboarding.TelemetryOnboardingPage
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.constants.OnboardingPageKeys
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.ui.features.theme.ThemeOnboardingPageTab
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.ui.models.OnboardingPageContent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.ui.models.OnboardingPageContents
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.ui.views.pages.FinishOnboardingPage

/** The renderers for the sample's custom onboarding pages, one per `Custom` key its data source lists. */
internal val appOnboardingPageContents: OnboardingPageContents = OnboardingPageContents(
    contents = listOf(
        OnboardingPageContent(key = OnboardingPageKeys.THEME_OPTIONS) { _ ->
            ThemeOnboardingPageTab()
        },
        OnboardingPageContent(key = OnboardingPageKeys.CRASHLYTICS_OPTIONS) { isSelected ->
            TelemetryOnboardingPage(isSelected = isSelected)
        },
        OnboardingPageContent(key = OnboardingPageKeys.ONBOARDING_COMPLETE) { isSelected ->
            FinishOnboardingPage(isSelected = isSelected)
        },
    ),
)
