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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.onboarding.data.local

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.onboarding.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.onboarding.data.constants.OnboardingKeys
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.constants.OnboardingPageKeys
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.local.OnboardingPagesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.models.OnboardingPage
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.models.OnboardingPages

/** The sample's five onboarding pages: Welcome, Theme, Quick Settings, diagnostics consent, and Finish. */
class AppOnboardingPagesDataSource : OnboardingPagesDataSource {

    private val pages: OnboardingPages = OnboardingPages(
        pages = listOf(
            OnboardingPage.Info(
                key = OnboardingPageKeys.WELCOME,
                title = R.string.onboarding_welcome_title,
                description = R.string.onboarding_welcome_description,
                icon = R.drawable.ic_onboarding_welcome,
            ),
            OnboardingPage.Custom(key = OnboardingPageKeys.THEME_OPTIONS),
            OnboardingPage.Info(
                key = OnboardingKeys.QUICK_SETTINGS,
                title = R.string.onboarding_quick_settings_title,
                description = R.string.onboarding_quick_settings_description,
                icon = R.drawable.ic_onboarding_quick_settings,
            ),
            OnboardingPage.Custom(key = OnboardingPageKeys.CRASHLYTICS_OPTIONS),
            OnboardingPage.Custom(key = OnboardingPageKeys.ONBOARDING_COMPLETE),
        ),
    )

    override fun pages(): OnboardingPages = pages
}
