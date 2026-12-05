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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.transformers

import com.android.billingclient.api.ProductDetails

/**
 * Returns the one-time purchase offer that App Toolkit prices and launches for this INAPP product.
 *
 * Play Billing Library 8 added `oneTimePurchaseOfferDetailsList` and deprecated the single
 * `oneTimePurchaseOfferDetails`, so the first entry of the list wins and the legacy offer is the
 * fallback. The displayed price, the reported analytics value and the launched offer token all
 * come from this one offer.
 *
 * @return the selected offer, or `null` when the product has no one-time purchase offer.
 */
fun ProductDetails.primaryOneTimePurchaseOffer(): ProductDetails.OneTimePurchaseOfferDetails? {
    val offerList = runCatching { oneTimePurchaseOfferDetailsList }
        .getOrNull()
        ?.takeIf { it.isNotEmpty() }

    if (offerList != null) {
        return offerList.firstOrNull()
    }

    return runCatching { oneTimePurchaseOfferDetails }.getOrNull()
}
