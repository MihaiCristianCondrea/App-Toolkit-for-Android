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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.ui

import androidx.glance.appwidget.action.ActionCallback
import org.junit.jupiter.api.Test
import kotlin.test.assertTrue

/** A retry button drawn by release 26.11.04 names this class; Glance loads it by that name. */
class RefreshWidgetActionTest {

    @Test
    fun `the shipped retry action still loads by name as a Glance action`() {
        val callback = Class.forName("com.mihaicristiancondrea.android.apps.apptoolkit.widget.ui.RefreshWidgetAction")

        assertTrue(ActionCallback::class.java.isAssignableFrom(callback))
        callback.getDeclaredConstructor().newInstance()
    }
}
