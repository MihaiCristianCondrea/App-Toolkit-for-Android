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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.constants

/** Timeout bounds for UMP consent requests. */
internal object ConsentTimeoutConstants {
    /**
     * How long a new host waits for a consent request started by a host that has since gone. UMP
     * answers a request whose host can no longer show a form within moments, so this only matters
     * when it never answers.
     */
    const val STALE_REQUEST_WAIT_MS: Long = 5_000L

    /**
     * How long UMP may take to update the consent information. Nobody interacts with the app
     * during this step, so an answer that has not come by then is treated as never coming.
     */
    const val INFO_UPDATE_TIMEOUT_MS: Long = 30_000L

    /** How long UMP may take to load a consent form. As for the update, nobody interacts with it yet. */
    const val FORM_LOAD_TIMEOUT_MS: Long = 30_000L

    /**
     * How long a new request waits for UMP to answer a call an earlier request stopped waiting for.
     * UMP cannot be cancelled, and overlapping its operations crashes the SDK, so a new call starts
     * only once the earlier one has answered.
     */
    const val PREVIOUS_CALL_WAIT_MS: Long = 5_000L
}
