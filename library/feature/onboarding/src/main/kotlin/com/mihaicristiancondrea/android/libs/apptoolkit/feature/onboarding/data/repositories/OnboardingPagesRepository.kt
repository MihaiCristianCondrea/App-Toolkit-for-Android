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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.repositories

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.models.OnboardingPages

/**
 * The onboarding pages the host lists, in order.
 *
 * It is separate from [OnboardingRepository], which stores whether onboarding is done: page
 * configuration and completion persistence change for different reasons and have different sources.
 * A host replaces the pages by binding its own
 * [OnboardingPagesDataSource][com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.local.OnboardingPagesDataSource],
 * or this whole repository, in a module loaded after the Toolkit modules.
 */
interface OnboardingPagesRepository {
    /** Returns the pages in display order without blocking the caller. */
    fun pages(): OnboardingPages
}
