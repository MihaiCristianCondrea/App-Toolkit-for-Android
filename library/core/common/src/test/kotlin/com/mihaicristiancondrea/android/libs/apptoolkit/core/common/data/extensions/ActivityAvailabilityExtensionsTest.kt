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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.extensions

import android.app.Activity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ActivityAvailabilityExtensionsTest {

    @Test
    fun `isAvailable is true for an active activity`() {
        val activity = plainActivity()

        assertTrue(activity.isAvailable)
    }

    @Test
    fun `isAvailable is false when the activity is finishing`() {
        val activity = plainActivity(isFinishing = true)

        assertFalse(activity.isAvailable)
        assertFalse(activity.isAvailableAt(minimumState = Lifecycle.State.CREATED))
    }

    @Test
    fun `isAvailable is false when the activity is destroyed`() {
        val activity = plainActivity(isDestroyed = true)

        assertFalse(activity.isAvailable)
        assertFalse(activity.isAvailableAt(minimumState = Lifecycle.State.CREATED))
    }

    @Test
    fun `isAvailable is false when the activity is changing configurations`() {
        val activity = plainActivity(isChangingConfigurations = true)

        assertFalse(activity.isAvailable)
        assertFalse(activity.isAvailableAt(minimumState = Lifecycle.State.CREATED))
    }

    @Test
    fun `isAvailableAt falls back to isAvailable for activities without LifecycleOwner`() {
        val activity = plainActivity()

        assertTrue(activity.isAvailableAt(minimumState = Lifecycle.State.CREATED))
        assertTrue(activity.isAvailableAt(minimumState = Lifecycle.State.STARTED))
        assertTrue(activity.isAvailableAt(minimumState = Lifecycle.State.RESUMED))
    }

    @Test
    fun `isAvailableAt checks CREATED lifecycle state against thresholds`() {
        val activity = lifecycleActivity(state = Lifecycle.State.CREATED)

        assertTrue(activity.isAvailable)
        assertTrue(activity.isAvailableAt(minimumState = Lifecycle.State.CREATED))
        assertFalse(activity.isAvailableAt(minimumState = Lifecycle.State.STARTED))
        assertFalse(activity.isAvailableAt(minimumState = Lifecycle.State.RESUMED))
    }

    @Test
    fun `isAvailableAt checks STARTED lifecycle state against thresholds`() {
        val activity = lifecycleActivity(state = Lifecycle.State.STARTED)

        assertTrue(activity.isAvailable)
        assertTrue(activity.isAvailableAt(minimumState = Lifecycle.State.CREATED))
        assertTrue(activity.isAvailableAt(minimumState = Lifecycle.State.STARTED))
        assertFalse(activity.isAvailableAt(minimumState = Lifecycle.State.RESUMED))
    }

    @Test
    fun `isAvailableAt checks RESUMED lifecycle state against thresholds`() {
        val activity = lifecycleActivity(state = Lifecycle.State.RESUMED)

        assertTrue(activity.isAvailable)
        assertTrue(activity.isAvailableAt(minimumState = Lifecycle.State.CREATED))
        assertTrue(activity.isAvailableAt(minimumState = Lifecycle.State.STARTED))
        assertTrue(activity.isAvailableAt(minimumState = Lifecycle.State.RESUMED))
    }

    @Test
    fun `isAvailableAt returns false for DESTROYED lifecycle state`() {
        val activity = lifecycleActivity(state = Lifecycle.State.DESTROYED)

        assertFalse(activity.isAvailableAt(minimumState = Lifecycle.State.CREATED))
        assertFalse(activity.isAvailableAt(minimumState = Lifecycle.State.STARTED))
        assertFalse(activity.isAvailableAt(minimumState = Lifecycle.State.RESUMED))
    }

    @Test
    fun `isAvailableAt returns false when changing configurations even if RESUMED`() {
        val activity = lifecycleActivity(
            state = Lifecycle.State.RESUMED,
            isChangingConfigurations = true,
        )

        assertFalse(activity.isAvailableAt(minimumState = Lifecycle.State.STARTED))
        assertFalse(activity.isAvailableAt(minimumState = Lifecycle.State.RESUMED))
    }

    @Test
    fun `isAvailableAt returns false when finishing or destroyed even if lifecycle is RESUMED`() {
        val finishing = lifecycleActivity(state = Lifecycle.State.RESUMED, isFinishing = true)
        val destroyed = lifecycleActivity(state = Lifecycle.State.RESUMED, isDestroyed = true)

        assertFalse(finishing.isAvailableAt(minimumState = Lifecycle.State.RESUMED))
        assertFalse(destroyed.isAvailableAt(minimumState = Lifecycle.State.RESUMED))
    }

    private fun plainActivity(
        isFinishing: Boolean = false,
        isDestroyed: Boolean = false,
        isChangingConfigurations: Boolean = false,
    ): Activity = mockk(relaxed = true) {
        every { this@mockk.isFinishing } returns isFinishing
        every { this@mockk.isDestroyed } returns isDestroyed
        every { this@mockk.isChangingConfigurations } returns isChangingConfigurations
    }

    private fun lifecycleActivity(
        state: Lifecycle.State,
        isFinishing: Boolean = false,
        isDestroyed: Boolean = false,
        isChangingConfigurations: Boolean = false,
    ): Activity {
        val lifecycle: Lifecycle = mockk {
            every { currentState } returns state
        }
        return mockk<Activity>(moreInterfaces = arrayOf(LifecycleOwner::class), relaxed = true) {
            every { this@mockk.isFinishing } returns isFinishing
            every { this@mockk.isDestroyed } returns isDestroyed
            every { this@mockk.isChangingConfigurations } returns isChangingConfigurations
            every { (this@mockk as LifecycleOwner).lifecycle } returns lifecycle
        }
    }
}
