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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.remote

import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.exceptions.ConsentException
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.models.ConsentHost
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.repositories.ConsentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * One UMP consent round trip.
 */
interface ConsentRemoteDataSource {

    /**
     * UMP's `canRequestAds()`: whether the app may request ads, personalized or not, under the
     * consent obtained in this or an earlier session. The default allows ads, as before an
     * implementation existed.
     */
    val canRequestAds: StateFlow<Boolean>
        get() = MutableStateFlow(value = true)

    /**
     * Whether UMP's privacy options requirement status is `REQUIRED`: the app must offer a way to
     * reopen the privacy options form. The default offers it.
     */
    val isPrivacyOptionsRequired: StateFlow<Boolean>
        get() = MutableStateFlow(value = true)

    /**
     * Updates the consent information, then shows the consent form when UMP requires it when
     * [showIfRequired] is true, or UMP's privacy options form, for changing choices later, when
     * it is false. Returns once the round trip has ended. UMP needs its entry points called on the
     * main thread.
     *
     * Cancelling the caller does not cancel UMP, so an implementation must keep a late answer from
     * having any effect. Callers must not overlap round trips; [ConsentRepository] ensures it.
     *
     * @param host The UI host needed by the UMP SDK.
     * @throws ConsentException when UMP fails or [host] can no longer show a form.
     */
    suspend fun requestConsent(
        host: ConsentHost,
        showIfRequired: Boolean,
    )
}
