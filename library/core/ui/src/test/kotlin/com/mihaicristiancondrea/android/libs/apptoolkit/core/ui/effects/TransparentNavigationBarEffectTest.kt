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
package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.effects

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class TransparentNavigationBarEffectTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var shellBar by mutableStateOf(true)
    private var pageBar by mutableStateOf(false)
    private var pageBarShown by mutableStateOf(true)

    @Test
    fun `the system's layer stays off until the last bar has left`() {
        show(enforcedBefore = true)
        assertEnforced(false)

        change { pageBar = true }
        change { shellBar = false }
        assertEnforced(false)

        change { shellBar = true }
        change { pageBar = false }
        assertEnforced(false)

        change { shellBar = false }
        assertEnforced(true)
    }

    @Test
    fun `a bar scrolled away gives the layer back`() {
        shellBar = false
        pageBar = true
        show(enforcedBefore = true)
        assertEnforced(false)

        change { pageBarShown = false }
        assertEnforced(true)

        change { pageBarShown = true }
        assertEnforced(false)
    }

    @Test
    fun `an app that turned the layer off itself keeps it off`() {
        show(enforcedBefore = false)
        change { shellBar = false }
        assertEnforced(false)
    }

    private fun show(enforcedBefore: Boolean) {
        compose.activity.window.isNavigationBarContrastEnforced = enforcedBefore
        compose.setContent {
            if (shellBar) TransparentNavigationBarEffect()
            if (pageBar) TransparentNavigationBarEffect(enabled = pageBarShown)
        }
        compose.waitForIdle()
    }

    private fun change(block: () -> Unit) {
        compose.runOnUiThread(block)
        compose.waitForIdle()
    }

    private fun assertEnforced(expected: Boolean) =
        assertEquals(expected, compose.activity.window.isNavigationBarContrastEnforced)
}
