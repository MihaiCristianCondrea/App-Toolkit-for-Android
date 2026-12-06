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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.remote

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.lifecycle.Lifecycle
import com.google.android.gms.tasks.Task
import com.google.android.play.core.review.ReviewInfo
import com.google.android.play.core.review.ReviewManager
import com.google.android.play.core.review.ReviewManagerFactory
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.runSuspendCatching
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.extensions.isAvailableAt
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.constants.ReviewLogTags
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.extensions.hasPlayStore
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.extensions.isInstalledFromPlayStore
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Default [ReviewRemoteDataSource] backed by Google Play's [ReviewManager].
 *
 * Dispatches package visibility and Play review requests on [DispatcherProvider.io] and launches
 * review dialogs on [DispatcherProvider.main]. Validates [Activity.isAvailableAt] with
 * [Lifecycle.State.RESUMED] before requesting and again immediately before launching, stores
 * prepared single-use [ReviewInfo] instances in an [AtomicReference] so concurrent callers cannot
 * reuse one, serializes flow launches, and ignores late SDK callbacks after coroutine cancellation.
 */
class DefaultReviewRemoteDataSource internal constructor(
    private val dispatchers: DispatcherProvider,
    private val reviewManagerFactory: (Context) -> ReviewManager,
    private val isPlayStoreAvailable: (Context) -> Boolean,
) : ReviewRemoteDataSource {

    constructor(
        dispatchers: DispatcherProvider,
    ) : this(
        dispatchers = dispatchers,
        reviewManagerFactory = ReviewManagerFactory::create,
        isPlayStoreAvailable = { context ->
            context.hasPlayStore() && context.isInstalledFromPlayStore()
        },
    )

    private val preparedReviewInfo = AtomicReference<ReviewInfo?>(null)
    private val launchMutex = Mutex()

    override suspend fun isReviewAvailable(activity: Activity): Boolean {
        if (!activity.isAvailableAt(minimumState = Lifecycle.State.RESUMED)) {
            preparedReviewInfo.set(null)
            return false
        }

        val appContext = activity.applicationContext
        return withContext(context = dispatchers.io) {
            preparedReviewInfo.set(null)
            if (!activity.isAvailableAt(minimumState = Lifecycle.State.RESUMED)) {
                return@withContext false
            }
            if (!isPlayStoreAvailable(appContext)) {
                return@withContext false
            }

            val reviewInfo: ReviewInfo = requestReviewInfo(context = appContext)
                ?: return@withContext false

            currentCoroutineContext().ensureActive()
            if (!activity.isAvailableAt(minimumState = Lifecycle.State.RESUMED)) {
                return@withContext false
            }

            preparedReviewInfo.set(reviewInfo)
            true
        }
    }

    override suspend fun launchReview(activity: Activity): Boolean {
        if (!activity.isAvailableAt(minimumState = Lifecycle.State.RESUMED)) {
            preparedReviewInfo.set(null)
            return false
        }

        return launchMutex.withLock {
            if (!activity.isAvailableAt(minimumState = Lifecycle.State.RESUMED)) {
                preparedReviewInfo.set(null)
                return@withLock false
            }

            val reviewInfo: ReviewInfo = preparedReviewInfo.getAndSet(null)
                ?: withContext(context = dispatchers.io) {
                    if (!activity.isAvailableAt(minimumState = Lifecycle.State.RESUMED)) {
                        return@withContext null
                    }
                    requestReviewInfo(context = activity.applicationContext)
                }
                ?: return@withLock false

            withContext(context = dispatchers.main) {
                currentCoroutineContext().ensureActive()
                if (!activity.isAvailableAt(minimumState = Lifecycle.State.RESUMED)) {
                    return@withContext false
                }

                val reviewManager = reviewManagerFactory(activity)
                runSuspendCatching {
                    reviewManager.launchReviewFlow(activity, reviewInfo).awaitCancellable()
                }.onFailure { throwable ->
                    Log.w(
                        ReviewLogTags.REVIEW_REMOTE_DATA_SOURCE,
                        "Could not launch the review flow.",
                        throwable,
                    )
                }.isSuccess
            }
        }
    }

    private suspend fun requestReviewInfo(context: Context): ReviewInfo? {
        val manager = reviewManagerFactory(context)
        return runSuspendCatching {
            manager.requestReviewFlow().awaitCancellable()
        }.onFailure { throwable ->
            Log.w(
                ReviewLogTags.REVIEW_REMOTE_DATA_SOURCE,
                "Could not request the review flow.",
                throwable,
            )
        }.getOrNull()
    }

    /**
     * Bridges one Play [Task] to a suspending call, accepting only the first completion and
     * ignoring late callbacks after coroutine cancellation.
     */
    private suspend fun <T> Task<T>.awaitCancellable(): T =
        suspendCancellableCoroutine { continuation ->
            val completed = AtomicBoolean(false)
            continuation.invokeOnCancellation { completed.set(true) }

            addOnSuccessListener { result ->
                if (completed.compareAndSet(false, true)) {
                    continuation.resume(result)
                }
            }
            addOnFailureListener { exception ->
                if (completed.compareAndSet(false, true)) {
                    continuation.resumeWithException(exception)
                }
            }
            addOnCanceledListener {
                if (completed.compareAndSet(false, true)) {
                    continuation.cancel()
                }
            }
        }
}
