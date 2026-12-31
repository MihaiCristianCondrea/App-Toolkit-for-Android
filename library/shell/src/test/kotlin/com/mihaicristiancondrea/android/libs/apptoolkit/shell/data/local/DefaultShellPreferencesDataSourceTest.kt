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

package com.mihaicristiancondrea.android.libs.apptoolkit.shell.data.local

import androidx.datastore.core.CorruptionException
import androidx.datastore.preferences.core.edit
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakePreferencesDataStore
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.EntranceAnimation
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.EntranceStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.motion.TabTransitionStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.data.constants.ShellDataStoreNames
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.data.constants.ShellPreferenceKeys
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.BackEdgeStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.NavigationTint
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.ShellSettings
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotSame
import kotlin.test.assertNull
import kotlin.test.assertSame

class DefaultShellPreferencesDataSourceTest {

    private val appDefaults = ShellSettings(
        backEdgeStyle = BackEdgeStyle.FollowFinger,
        tabTransition = TabTransitionStyle.Fade,
        hideTopBarOnScroll = true,
    )

    @Test
    fun `persisted store name and preference keys stay stable`() {
        assertEquals("shell_settings", ShellDataStoreNames.SHELL_SETTINGS)
        assertEquals("layout_mode", ShellPreferenceKeys.layoutMode.name)
        assertEquals("top_bar_override", ShellPreferenceKeys.topBarOverride.name)
        assertEquals("tab_transition", ShellPreferenceKeys.tabTransition.name)
        assertEquals("accessory_mode", ShellPreferenceKeys.accessoryMode.name)
        assertEquals("hide_bottom_bar_on_scroll", ShellPreferenceKeys.hideBottomBarOnScroll.name)
        assertEquals("limit_content_width", ShellPreferenceKeys.limitContentWidth.name)
        assertEquals("animation_speed", ShellPreferenceKeys.animationSpeed.name)
        assertEquals("back_edge_style", ShellPreferenceKeys.backEdgeStyle.name)
        assertEquals("start_override", ShellPreferenceKeys.startOverride.name)
        assertEquals("navigation_bar_style", ShellPreferenceKeys.navigationBarStyle.name)
        assertEquals("navigation_tint", ShellPreferenceKeys.navigationTint.name)
        assertEquals("hide_top_bar_on_scroll", ShellPreferenceKeys.hideTopBarOnScroll.name)
        assertEquals("entrance_style", ShellPreferenceKeys.entranceStyle.name)
        assertEquals("motion_tempo", ShellPreferenceKeys.motionTempo.name)
        assertEquals("entrance_replay", ShellPreferenceKeys.entranceReplay.name)
    }

    @Test
    fun `absent keys emit defaults and unknown enum names fall back to defaults`() = runTest {
        val store = FakePreferencesDataStore()
        val dataSource = DefaultShellPreferencesDataSource(dataStore = store)

        assertEquals(appDefaults, dataSource.settings(defaults = appDefaults).first())

        store.edit { preferences ->
            preferences[ShellPreferenceKeys.backEdgeStyle] = "UnknownStyle"
            preferences[ShellPreferenceKeys.tabTransition] = "LegacyTransition"
        }

        assertEquals(appDefaults, dataSource.settings(defaults = appDefaults).first())
    }

    @Test
    fun `explicit saves persist values even when equal to current default`() = runTest {
        val store = FakePreferencesDataStore()
        val dataSource = DefaultShellPreferencesDataSource(dataStore = store)

        dataSource.saveBackEdgeStyle(value = BackEdgeStyle.FollowFinger)

        val stored = store.data.first()
        assertEquals(BackEdgeStyle.FollowFinger.name, stored[ShellPreferenceKeys.backEdgeStyle])
        assertNull(stored[ShellPreferenceKeys.tabTransition])

        val nextDefaults = appDefaults.copy(
            backEdgeStyle = BackEdgeStyle.System,
            tabTransition = TabTransitionStyle.Directional,
        )
        val resolved = dataSource.settings(defaults = nextDefaults).first()

        assertEquals(BackEdgeStyle.FollowFinger, resolved.backEdgeStyle)
        assertEquals(TabTransitionStyle.Directional, resolved.tabTransition)
    }

    @Test
    fun `the app's own entrance is its default, and picking it again forgets another choice`() = runTest {
        val own = EntranceAnimation { progress, _ -> rotationZ = (1f - progress) * 8f }
        val defaults = appDefaults.copy(entranceStyle = own)
        val store = FakePreferencesDataStore()
        val dataSource = DefaultShellPreferencesDataSource(dataStore = store)
        assertSame(own, dataSource.settings(defaults = defaults).first().entranceStyle)

        dataSource.saveEntranceStyle(value = EntranceStyle.Fade)
        assertSame(EntranceStyle.Fade, dataSource.settings(defaults = defaults).first().entranceStyle)

        dataSource.saveEntranceStyle(value = own)
        assertNull(store.data.first()[ShellPreferenceKeys.entranceStyle])
        assertSame(own, dataSource.settings(defaults = defaults).first().entranceStyle)

        dataSource.update(defaults = defaults) { it.copy(entranceStyle = EntranceStyle.Scale) }
        assertSame(EntranceStyle.Scale, dataSource.settings(defaults = defaults).first().entranceStyle)

        dataSource.update(defaults = defaults) { it.copy(entranceStyle = own) }
        assertNull(store.data.first()[ShellPreferenceKeys.entranceStyle])
    }

    @Test
    fun `atomic update writes only changed keys and clearAll removes every key`() = runTest {
        val store = FakePreferencesDataStore()
        val dataSource = DefaultShellPreferencesDataSource(dataStore = store)

        dataSource.update(defaults = appDefaults) { current ->
            current.copy(navigationTint = NavigationTint.None, startOverride = 2)
        }

        val afterUpdate = store.data.first()
        assertEquals(NavigationTint.None.name, afterUpdate[ShellPreferenceKeys.navigationTint])
        assertEquals(2, afterUpdate[ShellPreferenceKeys.startOverride])
        assertNull(afterUpdate[ShellPreferenceKeys.backEdgeStyle])

        dataSource.clearAll()

        val afterClear = store.data.first()
        assertNull(afterClear[ShellPreferenceKeys.navigationTint])
        assertNull(afterClear[ShellPreferenceKeys.startOverride])
        assertEquals(appDefaults, dataSource.settings(defaults = appDefaults).first())
    }

    @Test
    fun `read failures map to StorageException and recover once store succeeds`() = runTest {
        val store = FakePreferencesDataStore()
        val dataSource = DefaultShellPreferencesDataSource(dataStore = store)

        store.readFailure = IOException("disk")
        val ioFailure = assertFailsWith<StorageException> {
            dataSource.settings(defaults = appDefaults).first()
        }
        assertEquals(StorageException.Reason.FAILED, ioFailure.reason)

        store.readFailure = CorruptionException("corrupt")
        val corruptFailure = assertFailsWith<StorageException> {
            dataSource.settings(defaults = appDefaults).first()
        }
        assertEquals(StorageException.Reason.CORRUPT, corruptFailure.reason)

        store.readFailure = null
        assertEquals(appDefaults, dataSource.settings(defaults = appDefaults).first())
    }

    @Test
    fun `read streams preserve cancellation and programming errors`() = runTest {
        val store = FakePreferencesDataStore()
        val dataSource = DefaultShellPreferencesDataSource(dataStore = store)

        store.readFailure = CancellationException("cancelled")
        assertFailsWith<CancellationException> {
            dataSource.settings(defaults = appDefaults).collect()
        }

        store.readFailure = IllegalStateException("bug")
        assertFailsWith<IllegalStateException> {
            dataSource.settings(defaults = appDefaults).first()
        }
    }

    @Test
    fun `sharedFor reuses one instance per DataStore`() {
        val firstStore = FakePreferencesDataStore()
        val secondStore = FakePreferencesDataStore()

        val first = DefaultShellPreferencesDataSource.sharedFor(dataStore = firstStore)
        val same = DefaultShellPreferencesDataSource.sharedFor(dataStore = firstStore)
        val other = DefaultShellPreferencesDataSource.sharedFor(dataStore = secondStore)

        assertSame(first, same)
        assertNotSame(first, other)
    }
}
