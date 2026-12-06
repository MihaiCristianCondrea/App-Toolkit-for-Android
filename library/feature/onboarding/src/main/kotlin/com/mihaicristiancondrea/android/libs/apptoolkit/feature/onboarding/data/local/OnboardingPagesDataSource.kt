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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.local

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.models.OnboardingPages

/**
 * Supplies the host's onboarding pages. The host binds its implementation in a Koin module loaded
 * after the Toolkit modules; the screen reads one snapshot when its ViewModel is created.
 *
 * Return bundled data or values already loaded into memory. Page configuration stays separate from
 * onboarding completion, which `OnboardingRepository` stores.
 */
interface OnboardingPagesDataSource {
    /** Returns the current snapshot without blocking the caller. */
    fun pages(): OnboardingPages
}
