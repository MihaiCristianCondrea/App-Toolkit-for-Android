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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.models

/**
 * Result of an in-app update request.
 */
sealed class InAppUpdateResult {
    /** An immediate Play update flow was launched or resumed. */
    data object Started : InAppUpdateResult()

    /** Google Play reported an error or could not launch the update flow. */
    data object Failed : InAppUpdateResult()

    /** No eligible update is available from Google Play. */
    data object NotAvailable : InAppUpdateResult()

    /** An update is available, but immediate updates are not allowed for it. */
    data object NotAllowed : InAppUpdateResult()

    /**
     * The host activity was unavailable before querying Play Core, after receiving the
     * asynchronous update response, or below [androidx.lifecycle.Lifecycle.State.RESUMED] when
     * launching or resuming the update flow. Callers can check again on a later activity resume.
     */
    data object HostUnavailable : InAppUpdateResult()
}

