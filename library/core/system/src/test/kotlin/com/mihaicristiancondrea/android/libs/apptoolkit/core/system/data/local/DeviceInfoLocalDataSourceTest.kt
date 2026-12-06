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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.local

import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.TestDispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33])
class DeviceInfoLocalDataSourceTest {
    @Test
    fun `captures platform fields and all ABI lists`() = runTest {
        val source = DeviceInfoLocalDataSource(
            dispatchers = TestDispatchers(StandardTestDispatcher(testScheduler)),
        )

        val device = source.capture()

        assertEquals(Build.MANUFACTURER ?: Build.UNKNOWN, device.manufacturer)
        assertEquals(Build.MODEL ?: Build.UNKNOWN, device.model)
        assertEquals(Build.VERSION.INCREMENTAL ?: Build.UNKNOWN, device.buildVersion)
        assertEquals(Build.VERSION.RELEASE ?: Build.UNKNOWN, device.releaseVersion)
        assertEquals(Build.VERSION.SDK_INT, device.sdkVersion)
        assertEquals(Build.DISPLAY ?: Build.UNKNOWN, device.buildId)
        assertEquals(Build.BRAND ?: Build.UNKNOWN, device.brand)
        assertEquals(Build.DEVICE ?: Build.UNKNOWN, device.device)
        assertEquals(Build.PRODUCT ?: Build.UNKNOWN, device.product)
        assertEquals(Build.HARDWARE ?: Build.UNKNOWN, device.hardware)
        assertEquals(Build.SUPPORTED_ABIS.orEmpty().toList(), device.abis)
        assertEquals(Build.SUPPORTED_32_BIT_ABIS.orEmpty().toList(), device.abis32Bit)
        assertEquals(Build.SUPPORTED_64_BIT_ABIS.orEmpty().toList(), device.abis64Bit)
    }
}
