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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import kotlinx.coroutines.flow.flow
import kotlin.test.assertFailsWith
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.HolidaySeason
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.WeatherEffect
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.constants.StaticPaletteIds
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.ThemeMode
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.DefaultSeasonalThemePreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.DefaultThemePreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.models.HolidayThemeSnapshot
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakePreferencesDataStore
import java.time.LocalDate
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class DefaultSeasonalThemeRepositoryTest {

    private val christmasEve = LocalDate.parse("2026-12-24")
    private val newYearsDay = LocalDate.parse("2027-01-01")
    private val afterChristmas = LocalDate.parse("2027-01-08")
    private val halloween = LocalDate.parse("2026-10-31")
    private val summer = LocalDate.parse("2026-07-14")

    private val preferences = FakePreferencesDataStore(
        preferencesOf(stringPreferencesKey(name = "data_store_static_palette_id") to StaticPaletteIds.GOOGLE_BLUE),
    )
    private val seasonal = DefaultSeasonalThemePreferencesDataSource(preferences)
    private val theme = DefaultThemePreferencesDataSource(preferences)
    private val repository = DefaultSeasonalThemeRepository(seasonal = seasonal)

    @Test
    fun `corrupt preferences surface a typed failure through the seasonal state`() = runTest {
        val corruptStore = object : DataStore<Preferences> by FakePreferencesDataStore() {
            override val data = flow<Preferences> { throw CorruptionException(message = "Invalid preferences") }
        }
        val seasonal = DefaultSeasonalThemePreferencesDataSource(dataStore = corruptStore)
        val repository = DefaultSeasonalThemeRepository(seasonal = seasonal)

        val failure = assertFailsWith<StorageException> { repository.state.first() }
        assertEquals(StorageException.Reason.CORRUPT, failure.reason)
    }

    @Test
    fun `a failed write surfaces a typed storage failure`() = runTest {
        val failingStore = object : DataStore<Preferences> by FakePreferencesDataStore() {
            override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
                throw CorruptionException(message = "Invalid preferences")
        }
        val repository = DefaultSeasonalThemeRepository(
            seasonal = DefaultSeasonalThemePreferencesDataSource(dataStore = failingStore),
        )

        val failure = assertFailsWith<StorageException> {
            repository.setWeatherEffect(WeatherEffect.Automatic)
        }
        assertEquals(StorageException.Reason.CORRUPT, failure.reason)
        assertFailsWith<StorageException> { repository.unlockSeasonalThemes() }
        assertFailsWith<StorageException> {
            repository.answerHolidayGreeting(HolidaySeason.CHRISTMAS, christmasEve, useHolidayTheme = true)
        }
        assertFailsWith<StorageException> { repository.restoreThemeAfterHoliday(afterChristmas) }
    }

    @Test
    fun `no greeting is due outside the holidays`() = runTest {
        assertNull(repository.pendingHolidayGreeting(summer))
    }

    @Test
    fun `a holiday is greeted once per occurrence`() = runTest {
        assertEquals(HolidaySeason.CHRISTMAS, repository.pendingHolidayGreeting(christmasEve))

        repository.answerHolidayGreeting(HolidaySeason.CHRISTMAS, christmasEve, useHolidayTheme = false)

        assertNull(repository.pendingHolidayGreeting(christmasEve))
        assertNull(repository.pendingHolidayGreeting(newYearsDay), "same season, new calendar year")
        assertEquals(
            HolidaySeason.CHRISTMAS,
            repository.pendingHolidayGreeting(LocalDate.parse("2027-12-25")),
        )
        assertEquals(HolidaySeason.HALLOWEEN, repository.pendingHolidayGreeting(halloween))
    }

    @Test
    fun `declining the holiday theme leaves the appearance alone`() = runTest {
        repository.answerHolidayGreeting(HolidaySeason.CHRISTMAS, christmasEve, useHolidayTheme = false)

        assertEquals(StaticPaletteIds.GOOGLE_BLUE, theme.staticPaletteId.first())
        assertTrue(theme.dynamicColors.first())
        assertNull(repository.state.first().holidayThemeInUse)
    }

    @Test
    fun `accepting applies the holiday palette and restores the old appearance afterwards`() =
        runTest {
            repository.answerHolidayGreeting(HolidaySeason.CHRISTMAS, christmasEve, useHolidayTheme = true)

            assertEquals(StaticPaletteIds.CHRISTMAS, theme.staticPaletteId.first())
            assertFalse(theme.dynamicColors.first())
            assertEquals(HolidaySeason.CHRISTMAS, repository.state.first().holidayThemeInUse)

            repository.restoreThemeAfterHoliday(newYearsDay)
            assertEquals(StaticPaletteIds.CHRISTMAS, theme.staticPaletteId.first(), "still Christmas")

            repository.restoreThemeAfterHoliday(afterChristmas)
            assertEquals(StaticPaletteIds.GOOGLE_BLUE, theme.staticPaletteId.first())
            assertTrue(theme.dynamicColors.first(), "wallpaper colors come back too")
            assertNull(repository.state.first().holidayThemeInUse)
        }

    @Test
    fun `a palette picked during the holiday survives its end`() = runTest {
        repository.answerHolidayGreeting(HolidaySeason.CHRISTMAS, christmasEve, useHolidayTheme = true)
        theme.saveStaticPaletteId(StaticPaletteIds.ROSE)

        repository.restoreThemeAfterHoliday(afterChristmas)

        assertEquals(StaticPaletteIds.ROSE, theme.staticPaletteId.first())
        assertNull(repository.state.first().holidayThemeInUse)
    }

    @Test
    fun `accepting while already wearing the holiday palette enables dark mode`() = runTest {
        theme.saveDynamicColors(false)
        theme.saveStaticPaletteId(StaticPaletteIds.HALLOWEEN)

        repository.answerHolidayGreeting(HolidaySeason.HALLOWEEN, halloween, useHolidayTheme = true)

        assertEquals(HolidaySeason.HALLOWEEN, repository.state.first().holidayThemeInUse)
        assertEquals(StaticPaletteIds.HALLOWEEN, theme.staticPaletteId.first())
        assertEquals(ThemeMode.DARK, theme.themeMode.first())
        repository.restoreThemeAfterHoliday(LocalDate.parse("2026-11-03"))
        assertEquals(ThemeMode.FOLLOW_SYSTEM, theme.themeMode.first())
    }

    @Test
    fun `halloween restores the prior mode unless the user changes it`() = runTest {
        theme.saveThemeMode(ThemeMode.LIGHT)
        repository.answerHolidayGreeting(HolidaySeason.HALLOWEEN, halloween, true)
        assertEquals(ThemeMode.DARK, theme.themeMode.first())
        repository.restoreThemeAfterHoliday(LocalDate.parse("2026-11-03"))
        assertEquals(ThemeMode.LIGHT, theme.themeMode.first())

        repository.answerHolidayGreeting(HolidaySeason.HALLOWEEN, halloween, true)
        theme.saveThemeMode(ThemeMode.FOLLOW_SYSTEM)
        repository.restoreThemeAfterHoliday(LocalDate.parse("2026-11-03"))
        assertEquals(ThemeMode.FOLLOW_SYSTEM, theme.themeMode.first())
    }

    @Test
    fun `halloween restores an unrecognized mode without rewriting it as follow system`() = runTest {
        val key = stringPreferencesKey(name = "theme_mode")
        preferences.edit { it[key] = "future_mode" }

        repository.answerHolidayGreeting(HolidaySeason.HALLOWEEN, halloween, useHolidayTheme = true)
        assertEquals(ThemeMode.DARK, theme.themeMode.first())
        repository.restoreThemeAfterHoliday(LocalDate.parse("2026-11-03"))

        assertEquals("future_mode", preferences.data.first()[key])
        assertEquals(ThemeMode.FOLLOW_SYSTEM, theme.themeMode.first())
    }

    @Test
    fun `a leftover holiday theme keeps the everyday appearance for the next holiday`() = runTest {
        seasonal.saveHolidayThemeSnapshot(
            HolidayThemeSnapshot(
                season = HolidaySeason.HALLOWEEN,
                previousPaletteId = StaticPaletteIds.GREEN,
                previousDynamicColors = false,
            ),
        )
        theme.saveDynamicColors(false)
        theme.saveStaticPaletteId(StaticPaletteIds.HALLOWEEN)

        repository.answerHolidayGreeting(HolidaySeason.CHRISTMAS, christmasEve, useHolidayTheme = true)
        repository.restoreThemeAfterHoliday(afterChristmas)

        assertEquals(StaticPaletteIds.GREEN, theme.staticPaletteId.first())
    }

    @Test
    fun `unlocking is stored once`() = runTest {
        assertFalse(repository.state.first().unlocked)

        assertTrue(repository.unlockSeasonalThemes(), "the first unlock is news")
        assertFalse(repository.unlockSeasonalThemes(), "later ones are not")

        assertTrue(repository.state.first().unlocked)
    }

    @Test
    fun `a palette choice queued before restoration is preserved`() = runTest {
        repository.answerHolidayGreeting(HolidaySeason.CHRISTMAS, christmasEve, useHolidayTheme = true)
        val release = CompletableDeferred<Unit>()
        val palette = stringPreferencesKey(name = "data_store_static_palette_id")
        val choice = async(start = CoroutineStart.UNDISPATCHED) {
            preferences.updateData { current ->
                release.await()
                current.toMutablePreferences().apply { this[palette] = StaticPaletteIds.ROSE }
            }
        }
        val restoration = async(start = CoroutineStart.UNDISPATCHED) {
            repository.restoreThemeAfterHoliday(afterChristmas)
        }
        release.complete(Unit)
        choice.await()
        restoration.await()
        assertEquals(StaticPaletteIds.ROSE, theme.staticPaletteId.first())
        assertNull(repository.state.first().holidayThemeInUse)
    }

    @Test
    fun `concurrent unlocks announce only the first successful writer`() = runTest {
        val stored = FakePreferencesDataStore()
        val release = CompletableDeferred<Unit>()
        val gate = object : androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences> {
            override val data = stored.data
            override suspend fun updateData(
                transform: suspend (androidx.datastore.preferences.core.Preferences) -> androidx.datastore.preferences.core.Preferences,
            ): androidx.datastore.preferences.core.Preferences {
                release.await()
                return stored.updateData(transform)
            }
        }
        val firstRepository = DefaultSeasonalThemeRepository(DefaultSeasonalThemePreferencesDataSource(gate))
        val secondRepository = DefaultSeasonalThemeRepository(DefaultSeasonalThemePreferencesDataSource(gate))
        val first = async(start = CoroutineStart.UNDISPATCHED) { firstRepository.unlockSeasonalThemes() }
        val second = async(start = CoroutineStart.UNDISPATCHED) { secondRepository.unlockSeasonalThemes() }
        release.complete(Unit)
        assertEquals(1, listOf(first.await(), second.await()).count { it })
        assertTrue(firstRepository.state.first().unlocked)
    }
}
