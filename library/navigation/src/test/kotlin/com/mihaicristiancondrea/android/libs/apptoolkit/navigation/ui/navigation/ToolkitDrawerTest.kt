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

package com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.navigation3.runtime.NavKey
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.chrome.DrawerEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.HelpScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.SettingsScreen
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.R as NavigationR

class ToolkitDrawerTest {

    private data object Home : NavKey
    private data object Library : NavKey

    private val icon = IconSource.Vector(Icons.Outlined.Home)

    private fun graph(onShowUpdates: (() -> Unit)?): ShellGraph = ShellGraphBuilder(appTitle = 0).apply {
        tab(Home, 0, icon) {}
        page<Library> {}
        page<SettingsScreen> {}
        page<HelpScreen> {}
        drawer {
            toolkitFooter(onShowUpdates = onShowUpdates)
            link(Library, 0, icon)
        }
    }.build()

    @Test
    fun `toolkitFooter appends settings, help, updates and share after host entries`() {
        var updatesShown = false
        val drawer = graph(onShowUpdates = { updatesShown = true }).drawer

        assertEquals(6, drawer.size)
        assertEquals(Library, (drawer[0] as DrawerEntry.Link).key)
        assertEquals(DrawerEntry.Spacer, drawer[1])
        assertEquals(SettingsScreen, (drawer[2] as DrawerEntry.Link).key)
        assertEquals(HelpScreen, (drawer[3] as DrawerEntry.Link).key)

        val updates = drawer[4] as DrawerEntry.Action
        assertEquals(NavigationR.string.updates, updates.label)
        updates.onClick(mockk(relaxed = true))
        assertTrue(updatesShown)

        val share = drawer[5] as DrawerEntry.Action
        assertEquals(NavigationR.string.share, share.label)
    }

    @Test
    fun `toolkitFooter omits updates when onShowUpdates is null`() {
        val drawer = graph(onShowUpdates = null).drawer

        assertEquals(5, drawer.size)
        assertEquals(Library, (drawer[0] as DrawerEntry.Link).key)
        assertEquals(DrawerEntry.Spacer, drawer[1])
        assertEquals(SettingsScreen, (drawer[2] as DrawerEntry.Link).key)
        assertEquals(HelpScreen, (drawer[3] as DrawerEntry.Link).key)
        assertEquals(NavigationR.string.share, (drawer[4] as DrawerEntry.Action).label)
    }
}
