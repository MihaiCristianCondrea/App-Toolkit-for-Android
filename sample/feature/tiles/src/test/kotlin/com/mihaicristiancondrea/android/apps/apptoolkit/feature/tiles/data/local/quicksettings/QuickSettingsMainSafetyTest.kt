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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.quicksettings

import android.content.Context
import android.content.SharedPreferences
import android.provider.Settings
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import java.util.concurrent.Executors
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class QuickSettingsMainSafetyTest {
    @Test
    fun `a caller need not dispatch provider or preference reads`() = runTest {
        val io = Executors.newSingleThreadExecutor { Thread(it, "tile-storage") }.asCoroutineDispatcher()
        mockkStatic(Settings.Secure::class)
        try {
            val preferences = mockk<SharedPreferences>()
            val context = mockk<Context>(relaxed = true)
            val dispatchers = mockk<DispatcherProvider>()
            every { dispatchers.io } returns io
            every { context.getSharedPreferences("quick_settings_tiles", Context.MODE_PRIVATE) } answers {
                assertEquals("tile-storage", Thread.currentThread().name)
                preferences
            }
            every { preferences.all } answers {
                assertEquals("tile-storage", Thread.currentThread().name)
                emptyMap<String, Any>()
            }
            every { Settings.Secure.getString(any(), any()) } answers {
                assertEquals("tile-storage", Thread.currentThread().name)
                null
            }

            val source = AndroidQuickSettingsTilesLocalDataSource(
                context = context,
                tileRequests = emptyMap(),
                dispatchers = dispatchers,
            )
            assertEquals(emptySet(), source.activeTileComponents())
        } finally {
            unmockkStatic(Settings.Secure::class)
            io.close()
        }
    }

    @Test
    fun `membership writes run on the IO dispatcher in FIFO order before subsequent reads`() = runTest {
        val io = Executors.newSingleThreadExecutor { Thread(it, "tile-storage") }.asCoroutineDispatcher()
        mockkStatic(Settings.Secure::class)
        try {
            val stored = linkedMapOf<String, Boolean>()
            val observedWrites = mutableListOf<Pair<String, Boolean>>()
            val editor = mockk<SharedPreferences.Editor>()
            val preferences = mockk<SharedPreferences>()
            val context = mockk<Context>(relaxed = true)
            val dispatchers = mockk<DispatcherProvider>()
            every { dispatchers.io } returns io
            every { context.getSharedPreferences("quick_settings_tiles", Context.MODE_PRIVATE) } answers {
                assertEquals(true, Thread.currentThread().name.startsWith("tile-storage"))
                preferences
            }
            every { preferences.contains(any()) } answers {
                assertEquals(true, Thread.currentThread().name.startsWith("tile-storage"))
                stored.containsKey(firstArg())
            }
            every { preferences.getBoolean(any(), any()) } answers {
                assertEquals(true, Thread.currentThread().name.startsWith("tile-storage"))
                stored[firstArg()] ?: secondArg()
            }
            every { preferences.edit() } answers {
                assertEquals(true, Thread.currentThread().name.startsWith("tile-storage"))
                editor
            }
            every { editor.putBoolean(any(), any()) } answers {
                assertEquals(true, Thread.currentThread().name.startsWith("tile-storage"))
                val key = firstArg<String>()
                val value = secondArg<Boolean>()
                stored[key] = value
                observedWrites += key to value
                editor
            }
            every { editor.commit() } answers {
                assertEquals(true, Thread.currentThread().name.startsWith("tile-storage"))
                true
            }
            every { preferences.all } answers {
                assertEquals(true, Thread.currentThread().name.startsWith("tile-storage"))
                stored.toMap()
            }
            every { Settings.Secure.getString(any(), any()) } returns null

            val source = AndroidQuickSettingsTilesLocalDataSource(
                context = context,
                tileRequests = emptyMap(),
                dispatchers = dispatchers,
            )

            val coin = "com.example/.CoinFlipTileService"
            val dice = "com.example/.DiceRollTileService"
            source.recordTileAdded(coin, added = true)
            source.recordTileAdded(dice, added = true)
            source.recordTileAdded(coin, added = false)

            assertEquals(setOf(dice), source.activeTileComponents())
            assertEquals(
                listOf(coin to true, dice to true, coin to false),
                observedWrites,
            )
        } finally {
            unmockkStatic(Settings.Secure::class)
            io.close()
        }
    }
}
