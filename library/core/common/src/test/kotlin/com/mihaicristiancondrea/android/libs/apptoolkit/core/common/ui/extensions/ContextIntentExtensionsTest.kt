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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.extensions

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.R
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.runs
import io.mockk.unmockkStatic
import io.mockk.verify
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class ContextIntentExtensionsTest {
    private val intent = mockk<Intent>(relaxed = true)
    private val toast = mockk<Toast>(relaxed = true)

    @BeforeEach
    fun setUp() {
        mockkStatic(Toast::class)
        every { Toast.makeText(any(), any<Int>(), any()) } returns toast
    }

    @AfterEach
    fun tearDown() {
        unmockkStatic(Toast::class)
    }

    @Test
    fun `an intent an app takes starts without a toast`() {
        val activity = mockk<Activity> { every { startActivity(any()) } just runs }

        assertTrue(activity.startActivityOrNotify(intent))
        verify(exactly = 0) { toast.show() }
    }

    @Test
    fun `an intent no app takes is said in a toast`() {
        for (failure in listOf(ActivityNotFoundException(), SecurityException())) {
            val activity = mockk<Activity> { every { startActivity(any()) } throws failure }

            assertFalse(activity.startActivityOrNotify(intent))
            verify { Toast.makeText(activity, R.string.no_app_can_open, Toast.LENGTH_SHORT) }
        }
        verify(exactly = 2) { toast.show() }
    }
}
