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

package com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.chrome

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ShellPlayerTest {
    @Test
    fun `the player preserves constructor and trailing-lambda compatibility with optional onDismiss`() {
        var dismissed = 0
        val namedWithoutDismiss = ShellPlayer(isActive = { true }, mini = {}, expanded = {})
        val positionalWithoutDismiss = ShellPlayer({ true }, {}, {})
        val trailingWithoutDismiss = ShellPlayer(isActive = { true }, mini = {}) {}
        val namedWithDismiss = ShellPlayer(
            isActive = { true },
            mini = {},
            onDismiss = { dismissed++ },
            expanded = {},
        )
        val trailingWithDismiss = ShellPlayer(
            isActive = { true },
            mini = {},
            onDismiss = { dismissed++ },
        ) {}

        assertTrue(namedWithoutDismiss.onDismiss == null)
        assertTrue(positionalWithoutDismiss.onDismiss == null)
        assertTrue(trailingWithoutDismiss.onDismiss == null)
        namedWithDismiss.onDismiss?.invoke()
        trailingWithDismiss.onDismiss?.invoke()
        assertTrue(dismissed == 2)
    }
}
