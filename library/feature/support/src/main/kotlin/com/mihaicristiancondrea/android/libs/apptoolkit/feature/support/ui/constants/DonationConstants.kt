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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.constants

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.data.constants.DonationProductIds
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** What the support page sells and how long it waits for Google Play. */
internal object DonationConstants {
    /** The donation tiers, in the order the page shows them. */
    val PRODUCT_IDS: List<String> = listOf(
        DonationProductIds.LOW_DONATION,
        DonationProductIds.NORMAL_DONATION,
        DonationProductIds.HIGH_DONATION,
        DonationProductIds.EXTREME_DONATION,
    )

    /** How long a tapped donation keeps the page busy when Google Play never answers. */
    val BILLING_LAUNCH_TIMEOUT: Duration = 20.seconds
}
