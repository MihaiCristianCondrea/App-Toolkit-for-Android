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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.constants

/**
 * The `LoadAdError.ErrorCode` names [AdLoadReporter][com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.analytics.AdLoadReporter]
 * treats as expected failures rather than defects.
 *
 * They are matched by name rather than by enum constant, so the Toolkit does not break when the SDK
 * adds or renames codes, and loosely, because the value arrives already stringified.
 */
internal object AdLoadErrorConstants {
    /** No ad was available for the request. */
    const val NO_FILL_CODE: String = "NO_FILL"

    /** The ad server could not be reached. */
    const val NETWORK_ERROR_CODE: String = "NETWORK_ERROR"
}
