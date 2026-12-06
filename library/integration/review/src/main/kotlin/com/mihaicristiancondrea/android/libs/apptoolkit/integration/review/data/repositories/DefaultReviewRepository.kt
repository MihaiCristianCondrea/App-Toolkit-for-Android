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
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.asStorageFlow
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.storageCall
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.local.ReviewPreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.remote.DefaultReviewRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.remote.ReviewRemoteDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Coordinates persisted review metadata from [ReviewPreferencesDataSource] and Play review
 * operations from [ReviewRemoteDataSource].
 *
 * Persisted review preference reads and writes report storage failures as [StorageException].
 * Full review requests coordinated through [withRequestLock] are serialized so overlapping
 * automatic and forced requests do not race on eligibility, prompt history, or single-use review
 * preparation.
 */
class DefaultReviewRepository(
    private val preferences: ReviewPreferencesDataSource,
    private val remoteDataSource: ReviewRemoteDataSource,
) : ReviewRepository {

    constructor(
        preferences: ReviewPreferencesDataSource,
        dispatchers: DispatcherProvider,
    ) : this(
        preferences = preferences,
        remoteDataSource = DefaultReviewRemoteDataSource(dispatchers = dispatchers),
    )

    private val requestMutex = Mutex()

    override fun sessionCount(): Flow<Int> = preferences.sessionCount.asStorageFlow()

    override fun hasPromptedReview(): Flow<Boolean> = preferences.hasPromptedReview.asStorageFlow()

    override suspend fun incrementSessionCount(): Unit = storageCall {
        preferences.incrementSessionCount()
    }

    override suspend fun setHasPromptedReview(value: Boolean): Unit = storageCall {
        preferences.setHasPromptedReview(value = value)
    }

    override suspend fun isReviewAvailable(activity: Activity): Boolean =
        remoteDataSource.isReviewAvailable(activity = activity)

    override suspend fun launchReview(activity: Activity): Boolean =
        remoteDataSource.launchReview(activity = activity)

    /** Serializes automatic and forced review requests against this repository instance. */
    internal suspend fun <T> withRequestLock(block: suspend () -> T): T =
        requestMutex.withLock { block() }
}
