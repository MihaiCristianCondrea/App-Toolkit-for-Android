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

import kotlinx.coroutines.flow.Flow

/**
 * Whether the person has finished onboarding. The host observes it to choose its first screen.
 * `onboardingModule` binds the default over the shared settings file; a host replaces it by
 * binding its own in a module loaded after the Toolkit modules.
 */
interface OnboardingRepository {
    /**
     * Emits whether onboarding is done, and again each time that changes. A failed read throws
     * `StorageException`.
     */
    fun observeOnboardingCompletion(): Flow<Boolean>

    /** Stores that onboarding is done. A failed write throws `StorageException`. */
    suspend fun setOnboardingCompleted()
}
