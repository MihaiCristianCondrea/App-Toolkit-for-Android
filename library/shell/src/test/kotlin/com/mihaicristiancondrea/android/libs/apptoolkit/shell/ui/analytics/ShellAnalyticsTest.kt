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

package com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.analytics

import android.content.Intent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Text
import androidx.navigation3.runtime.NavKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.ThemeMode
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.ThemePreferencesState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.shellGraph
import kotlinx.serialization.Serializable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.R as CommonR
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.R as NavigationR

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class ShellAnalyticsTest {

    private val graph = shellGraph(appTitle = CommonR.string.app_name) {
        tab(AnalyticsHomeKey, NavigationR.string.updates, IconSource.Vector(Icons.Outlined.Home)) { Text("Home") }
        page<AnalyticsPageKey>(title = { "Page" }) { Text("Page") }
        deepLinks {
            action(SHORTCUT_ACTION, entryPoint = "shortcut") { AnalyticsPageKey }
            action(LINK_ACTION) { AnalyticsPageKey }
        }
    }

    @Test
    fun theLauncherIconIsTheLauncherEntry() {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        assertEquals("launcher", appEntryPoint(intent = intent, graph = graph))
    }

    @Test
    fun aNotificationTapIsKnownByItsFirebaseMessageId() {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .putExtra("google.message_id", "0:123")

        assertEquals("notification", appEntryPoint(intent = intent, graph = graph))
    }

    @Test
    fun aDeepLinkReportsTheEntryPointItWasGivenOrDeepLink() {
        assertEquals("shortcut", appEntryPoint(intent = Intent(SHORTCUT_ACTION), graph = graph))
        assertEquals("deep_link", appEntryPoint(intent = Intent(LINK_ACTION), graph = graph))
    }

    @Test
    fun anIntentWhoseOriginIsUncertainIsNotReported() {
        assertNull(appEntryPoint(intent = Intent(Intent.ACTION_VIEW), graph = graph))
        assertNull(appEntryPoint(intent = Intent(Intent.ACTION_MAIN), graph = graph))
    }

    @Test
    fun theEntryEventCarriesOnlyTheEntryPoint() {
        val event = appEntryEvent(entryPoint = "launcher")

        assertEquals("app_entry", event.name)
        assertEquals(mapOf("entry_point" to AnalyticsValue.Str("launcher")), event.params)
    }

    @Test
    fun appearancePropertiesNameTheModePaletteAndSwitches() {
        val dynamic = appearanceUserProperties(
            theme = ThemePreferencesState(themeMode = ThemeMode.DARK, dynamicColors = true, amoledMode = true, dynamicPaletteVariant = 2),
            supportsDynamicColor = true,
        )
        assertEquals(
            mapOf("theme_mode" to "dark", "dynamic_color" to "true", "amoled_mode" to "true", "palette" to "dynamic_2"),
            dynamic,
        )

        val static = appearanceUserProperties(
            theme = ThemePreferencesState(themeMode = ThemeMode.FOLLOW_SYSTEM, dynamicColors = true, staticPaletteId = "christmas"),
            supportsDynamicColor = false,
        )
        assertEquals(
            mapOf("theme_mode" to "follow_system", "dynamic_color" to "unsupported", "amoled_mode" to "false", "palette" to "christmas"),
            static,
        )
    }

    private companion object {
        const val SHORTCUT_ACTION = "test.action.SHORTCUT"
        const val LINK_ACTION = "test.action.LINK"
    }
}

@Serializable
internal data object AnalyticsHomeKey : NavKey

@Serializable
internal data object AnalyticsPageKey : NavKey
