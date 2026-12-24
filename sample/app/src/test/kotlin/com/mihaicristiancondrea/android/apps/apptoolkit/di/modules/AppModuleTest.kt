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

package com.mihaicristiancondrea.android.apps.apptoolkit.di.modules

import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.ColorPalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.google.yellow.yellowPalette
import org.junit.jupiter.api.Test
import org.koin.dsl.koinApplication
import kotlin.test.assertSame

class AppModuleTest {
    @Test
    fun `binds App Toolkit's yellow palette as the default`() {
        val application = koinApplication { modules(appModule) }
        try {
            assertSame(yellowPalette, application.koin.get<ColorPalette>())
        } finally {
            application.close()
        }
    }
}
