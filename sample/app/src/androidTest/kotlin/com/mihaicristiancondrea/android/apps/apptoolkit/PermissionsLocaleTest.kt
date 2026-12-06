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

package com.mihaicristiancondrea.android.apps.apptoolkit

import android.content.res.Configuration
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.test.platform.app.InstrumentationRegistry
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.PermissionsScreen
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import java.util.Locale
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.R as PermissionsR

class PermissionsLocaleTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun permissionTextUpdatesWhenLocaleChangesWithoutRecreatingTheScreen() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        fun localized(language: String) = context.createConfigurationContext(
            Configuration(context.resources.configuration).apply { setLocale(Locale.forLanguageTag(language)) },
        )
        val english = localized("en")
        val romanian = localized("ro-RO")
        val englishLabel = english.getString(PermissionsR.string.billing)
        val romanianLabel = romanian.getString(PermissionsR.string.billing)
        assertNotEquals(englishLabel, romanianLabel)
        val currentContext = mutableStateOf(english)

        compose.setContent {
            CompositionLocalProvider(
                LocalContext provides currentContext.value,
                LocalConfiguration provides currentContext.value.resources.configuration,
            ) {
                MaterialTheme { PermissionsScreen() }
            }
        }
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodes(hasScrollAction()).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNode(hasScrollAction()).performScrollToNode(hasText(englishLabel))
        compose.onNodeWithText(englishLabel).assertExists()

        compose.runOnIdle { currentContext.value = romanian }

        compose.onNode(hasScrollAction()).performScrollToNode(hasText(romanianLabel))
        compose.onNodeWithText(romanianLabel).assertExists()
        compose.onNodeWithText(englishLabel).assertDoesNotExist()
    }
}
