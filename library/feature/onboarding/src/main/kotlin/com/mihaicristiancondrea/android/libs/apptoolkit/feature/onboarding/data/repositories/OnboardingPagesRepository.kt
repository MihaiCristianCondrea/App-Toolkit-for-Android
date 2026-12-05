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

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.models.OnboardingPage

/**
 * The onboarding pages the host lists, in order.
 *
 * It is separate from `core.common.data.repositories.OnboardingRepository` because that contract is
 * shared with hosts for completion state and lives in core:common, which must not carry this
 * feature's page model.
 */
interface OnboardingPagesRepository {
    /** Returns the page list in display order without blocking the caller. */
    fun pages(): List<OnboardingPage>
}
