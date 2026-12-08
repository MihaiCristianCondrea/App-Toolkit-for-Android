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

/**
 * One UMP consent round trip.
 */
interface ConsentRemoteDataSource {

    /**
     * Updates the consent information, then shows the consent form when UMP requires it when
     * [showIfRequired] is true, or UMP's privacy options form, for changing choices later, when
     * it is false. Returns once the round trip has ended. UMP needs
     * its entry points called on the main thread.
     *
     * Steps nobody interacts with (the update and the form load) are bounded and fail when UMP does
     * not answer; a shown form waits for the person. Cancelling the caller does not cancel UMP: an
     * implementation must keep a late answer from having any effect, and must not start UMP again
     * while an earlier operation has not answered.
     *
     * @param host The UI host needed by the UMP SDK.
     * @throws ConsentException when UMP fails or [host] can no longer show a form.
     */
    suspend fun requestConsent(
        host: ConsentHost,
        showIfRequired: Boolean,
    )
}
