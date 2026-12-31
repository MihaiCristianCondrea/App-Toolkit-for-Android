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
package com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.remote

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.android.billingclient.api.ProxyBillingActivity
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.annotation.Config

/**
 * Google's purchase screen closes when it opens without a purchase to show. Up to Play Billing
 * 9.1.0 it crashed the app there.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [30, 36])
class ProxyBillingActivityTest {
    @Test
    fun `the purchase screen closes without a purchase`() {
        assertTrue(Robolectric.buildActivity(ProxyBillingActivity::class.java).create().get().isFinishing)
    }
}
