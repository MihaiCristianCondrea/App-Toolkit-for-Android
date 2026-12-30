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

package com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.effects

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.MoreAppsLink
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], application = Application::class)
class MoreAppsLinkEffectTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var originalIntent: Intent

    @Before
    fun setUp() {
        originalIntent = compose.activity.intent
    }

    @After
    fun tearDown() {
        compose.activity.intent = originalIntent
    }

    @Test
    fun `cold launch triggers once and does not repeat across state restoration`() {
        var requests = 0
        compose.activity.intent = MoreAppsLink.intentFor(packageName = context.packageName)
        val restorationTester = StateRestorationTester(composeTestRule = compose)

        restorationTester.setContent {
            MoreAppsLinkEffect(onMoreAppsLink = { requests++ })
        }
        compose.waitForIdle()
        assertEquals(1, requests)

        restorationTester.emulateSavedInstanceStateRestore()
        compose.waitForIdle()
        assertEquals(1, requests)
    }

    @Test
    fun `normal launch does not trigger automatic scrolling`() {
        var requests = 0
        compose.activity.intent = Intent(Intent.ACTION_MAIN)

        compose.setContent {
            MoreAppsLinkEffect(onMoreAppsLink = { requests++ })
        }
        compose.waitForIdle()

        assertEquals(0, requests)
    }

    @Test
    fun `warm widget launches trigger on each repeated request and ignore unrelated intents`() {
        var requests = 0
        compose.activity.intent = Intent(Intent.ACTION_MAIN)

        compose.setContent {
            MoreAppsLinkEffect(onMoreAppsLink = { requests++ })
        }
        compose.waitForIdle()
        assertEquals(0, requests)

        deliverNewIntent(intent = MoreAppsLink.intentFor(packageName = context.packageName))
        assertEquals(1, requests)

        deliverNewIntent(intent = Intent(Intent.ACTION_VIEW))
        assertEquals(1, requests)

        deliverNewIntent(intent = MoreAppsLink.intentFor(packageName = context.packageName))
        assertEquals(2, requests)
    }

    private fun deliverNewIntent(intent: Intent) {
        compose.runOnUiThread {
            InstrumentationRegistry.getInstrumentation().callActivityOnNewIntent(compose.activity, intent)
        }
        compose.waitForIdle()
    }
}
