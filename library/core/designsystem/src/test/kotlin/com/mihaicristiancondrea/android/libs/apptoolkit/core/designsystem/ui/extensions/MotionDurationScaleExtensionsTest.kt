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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.extensions

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.MotionDurationScale
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class MotionDurationScaleExtensionsTest {

    @Test
    fun `the first read does not crash when the animation speed is not 1x`() = runTest {
        val scale = WindowScale(systemSpeed = 0.5f)
        val answers = mutableListOf<Boolean>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { scale.motionEnabled().toList(answers) }
        assertEquals(listOf(true), answers)

        scale.change(speed = 0f)
        runCurrent()
        scale.change(speed = 2f)
        runCurrent()
        assertEquals(listOf(true, false, true), answers)
    }

    @Test
    fun `animations turned off are reported from the start`() = runTest {
        val answers = mutableListOf<Boolean>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            WindowScale(systemSpeed = 0f).motionEnabled().toList(answers)
        }
        assertEquals(listOf(false), answers)
    }

    @Test
    fun `without a scale animations are on`() = runTest {
        val none: MotionDurationScale? = null
        assertTrue(none.motionEnabled().first())
    }

    /** Stores the system's speed at the first read, like the scale Compose gives a window. */
    private class WindowScale(private val systemSpeed: Float) : MotionDurationScale {
        private var speed by mutableFloatStateOf(1f)
        private var isFollowing = false

        override val scaleFactor: Float
            get() {
                if (!isFollowing) {
                    speed = systemSpeed
                    isFollowing = true
                }
                return speed
            }

        fun change(speed: Float) {
            this.speed = speed
            Snapshot.sendApplyNotifications()
        }
    }
}
