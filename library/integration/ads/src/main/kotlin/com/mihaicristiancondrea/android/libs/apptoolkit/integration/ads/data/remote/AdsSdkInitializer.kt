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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.remote

import kotlinx.coroutines.flow.StateFlow

/**
 * Owns one-time Google Mobile Ads SDK initialization and readiness publication.
 *
 * Implementations validate the host application ID, serialize concurrent initialization requests,
 * start the Mobile Ads SDK off the main thread, and publish readiness once initialization succeeds.
 * Tests can replace this boundary without invoking the Android SDK.
 */
interface AdsSdkInitializer {

    /** Whether the Mobile Ads SDK has been initialized in this process. */
    val isReady: StateFlow<Boolean>

    /**
     * Initializes the Mobile Ads SDK at most once and publishes readiness on success.
     *
     * @param disableNativeValidator Disables the Next-Gen SDK native ad validator overlay.
     *   Defaults to `true` (off); pass `false` to opt in while testing native ad placements.
     * @return `true` when the SDK is initialized, or `false` when the host declares no valid
     *   AdMob application ID or initialization fails.
     */
    suspend fun ensureInitialized(disableNativeValidator: Boolean = true): Boolean
}
