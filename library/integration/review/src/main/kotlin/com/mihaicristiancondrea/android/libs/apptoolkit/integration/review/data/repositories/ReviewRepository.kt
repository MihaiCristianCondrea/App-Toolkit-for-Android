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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.repositories

import android.app.Activity
import kotlinx.coroutines.flow.Flow

/**
 * Repository that encapsulates the in-app review flow and its persisted state.
 *
 * Persisted preference reads and writes report storage failures as `StorageException`.
 */
interface ReviewRepository {
    fun sessionCount(): Flow<Int>

    fun hasPromptedReview(): Flow<Boolean>

    suspend fun incrementSessionCount()

    suspend fun setHasPromptedReview(value: Boolean)

    /** Checks whether the in-app review flow can be requested. */
    suspend fun isReviewAvailable(activity: Activity): Boolean

    /** Attempts to launch the in-app review flow. */
    suspend fun launchReview(activity: Activity): Boolean

    /**
     * Runs [block] once no other request is running, and returns its result.
     *
     * A request reads the session count, launches the flow and stores that the person was asked. An
     * automatic and a requested review that overlap would both read the count before either stores it,
     * so an implementation holds one lock for all of them, for example with a `Mutex`. [block] never
     * calls this function again.
     */
    suspend fun <T> withRequestLock(block: suspend () -> T): T
}
