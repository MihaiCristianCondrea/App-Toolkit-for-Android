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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.domain.models.ThemeMode
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakePreferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ThemePreferencesDataSourceTest {

    private fun source() = DefaultThemePreferencesDataSource(dataStore = FakePreferencesDataStore())

    @Test
    fun `stored theme values convert to typed selections and back`() = runTest {
        val dataStore = FakePreferencesDataStore()
        val source = DefaultThemePreferencesDataSource(dataStore = dataStore)
        val key = stringPreferencesKey(name = "theme_mode")
        val modes = mapOf(
            "follow_system" to ThemeMode.FOLLOW_SYSTEM,
            "light_mode" to ThemeMode.LIGHT,
            "dark_mode" to ThemeMode.DARK,
        )

        assertEquals(ThemeMode.FOLLOW_SYSTEM, source.themeMode.first())
        for ((value, mode) in modes) {
            dataStore.edit { it[key] = value }
            assertEquals(mode, source.themeMode.first())
            assertEquals(mode, source.storedPreferences.first().themeMode)
            dataStore.edit { it.remove(key) }
            source.saveThemeMode(mode = mode)
            assertEquals(value, dataStore.data.first()[key])
        }
    }

    @Test
    fun `unrecognized stored theme follows system and remains stored`() = runTest {
        val dataStore = FakePreferencesDataStore()
        val source = DefaultThemePreferencesDataSource(dataStore = dataStore)
        val key = stringPreferencesKey(name = "theme_mode")

        for (value in listOf("", "future_mode")) {
            dataStore.edit { it[key] = value }
            assertEquals(ThemeMode.FOLLOW_SYSTEM, source.themeMode.first())
            assertEquals(ThemeMode.FOLLOW_SYSTEM, source.storedPreferences.first().themeMode)
            assertEquals(value, dataStore.data.first()[key])
        }
    }

    @Test
    fun `amoled mode defaults to false and toggles`() = runTest {
        val source = source()

        assertFalse(source.amoledMode.first())

        source.saveAmoledMode(true)

        assertTrue(source.amoledMode.first())
    }

    @Test
    fun `dynamic colors default to true and persist`() = runTest {
        val source = source()

        assertTrue(source.dynamicColors.first())

        source.saveDynamicColors(false)

        assertFalse(source.dynamicColors.first())
    }
}
