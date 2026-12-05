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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/** One onboarding page, in the order the host lists them. [key] identifies it in analytics. */
sealed interface OnboardingPage {
    val key: String

    /** A page the Toolkit draws: an icon above a title and a description. */
    data class Info(
        override val key: String,
        @param:StringRes val title: Int,
        @param:StringRes val description: Int,
        @param:DrawableRes val icon: Int,
    ) : OnboardingPage

    /** A page drawn by the [OnboardingPageContent][com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.ui.models.OnboardingPageContent] the host binds for its [key]. */
    data class Custom(override val key: String) : OnboardingPage
}
