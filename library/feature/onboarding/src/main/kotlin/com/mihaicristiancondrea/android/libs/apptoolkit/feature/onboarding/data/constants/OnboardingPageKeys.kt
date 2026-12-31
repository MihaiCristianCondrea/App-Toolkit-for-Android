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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.constants

/**
 * Keys of the onboarding pages most apps list, so analytics compares the same page across apps. A page
 * of the app's own brings its own key.
 */
object OnboardingPageKeys {
    const val WELCOME: String = "welcome"
    const val THEME_OPTIONS: String = "theme_options"
    const val PERSONALIZATION_OPTIONS: String = "personalization_options"
    const val CRASHLYTICS_OPTIONS: String = "crashlytics_options"
    const val ONBOARDING_COMPLETE: String = "onboarding_complete"
}
