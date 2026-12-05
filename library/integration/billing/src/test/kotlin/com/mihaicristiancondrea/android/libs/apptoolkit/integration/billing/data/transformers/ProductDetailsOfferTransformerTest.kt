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
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class ProductDetailsOfferTransformerTest {

    @Test
    fun `prefers the first offer of the list over the legacy offer`() {
        val listOffer: ProductDetails.OneTimePurchaseOfferDetails = mockk()
        val secondListOffer: ProductDetails.OneTimePurchaseOfferDetails = mockk()
        val legacyOffer: ProductDetails.OneTimePurchaseOfferDetails = mockk()
        val details: ProductDetails = mockk {
            every { oneTimePurchaseOfferDetailsList } returns listOf(listOffer, secondListOffer)
            every { oneTimePurchaseOfferDetails } returns legacyOffer
        }

        assertSame(listOffer, details.primaryOneTimePurchaseOffer())
    }

    @Test
    fun `falls back to the legacy offer when the list is empty`() {
        val legacyOffer: ProductDetails.OneTimePurchaseOfferDetails = mockk()
        val details: ProductDetails = mockk {
            every { oneTimePurchaseOfferDetailsList } returns emptyList()
            every { oneTimePurchaseOfferDetails } returns legacyOffer
        }

        assertSame(legacyOffer, details.primaryOneTimePurchaseOffer())
    }

    @Test
    fun `falls back to the legacy offer when reading the list fails`() {
        val legacyOffer: ProductDetails.OneTimePurchaseOfferDetails = mockk()
        val details: ProductDetails = mockk {
            every { oneTimePurchaseOfferDetailsList } throws IllegalStateException("list unavailable")
            every { oneTimePurchaseOfferDetails } returns legacyOffer
        }

        assertSame(legacyOffer, details.primaryOneTimePurchaseOffer())
    }

    @Test
    fun `returns null when the product has no one-time offer`() {
        val details: ProductDetails = mockk {
            every { oneTimePurchaseOfferDetailsList } returns emptyList()
            every { oneTimePurchaseOfferDetails } returns null
        }

        assertNull(details.primaryOneTimePurchaseOffer())
    }
}
