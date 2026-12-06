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

/**
 * Remote boundary over Google Play's in-app review SDK.
 *
 * Owns Play Store install checks, review preparation, single-use review token handoff, host
 * activity availability validation, and main-thread review flow launches.
 */
interface ReviewRemoteDataSource {

    /**
     * Checks whether Google Play can serve an in-app review for [activity] and prepares a
     * single-use review token for the next [launchReview] call.
     */
    suspend fun isReviewAvailable(activity: Activity): Boolean

    /**
     * Launches the Play in-app review flow for [activity] on the main dispatcher, consuming any
     * prepared review token at most once or requesting a fresh token if none is prepared.
     */
    suspend fun launchReview(activity: Activity): Boolean
}
