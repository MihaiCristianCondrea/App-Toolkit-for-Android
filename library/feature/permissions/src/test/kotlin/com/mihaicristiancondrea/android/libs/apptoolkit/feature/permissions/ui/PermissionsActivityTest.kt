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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.StandardDispatchers
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.DefaultDisplayPreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.DefaultThemePreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.DefaultDisplayPreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.DefaultThemePreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.DisplayPreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.ThemePreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakePreferencesDataStore
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.data.models.Permission
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.data.repositories.PermissionsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.di.permissionsModule
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.loadKoinModules
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR

/**
 * Resolves both system actions to [PermissionsActivity] the way Android's permission manager and
 * privacy dashboard do, and checks that it shows the permission page, reports its visit, and
 * leaves for the system's settings on the back arrow and on system back.
 */
/** The same Android version as the shell's screenshot tests. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class PermissionsActivityTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val telemetry = FakeTelemetryRepository()

    @Before
    fun setUpKoin() {
        startKoin {
            androidContext(context)
            modules(
                module {
                    single<DispatcherProvider> { StandardDispatchers() }
                    single<TelemetryRepository> { telemetry }
                    single<DisplayPreferencesRepository> {
                        DefaultDisplayPreferencesRepository(DefaultDisplayPreferencesDataSource(FakePreferencesDataStore()))
                    }
                    single<ThemePreferencesRepository> {
                        DefaultThemePreferencesRepository(DefaultThemePreferencesDataSource(FakePreferencesDataStore()))
                    }
                },
                permissionsModule,
            )
        }
    }

    @After
    fun tearDownKoin() {
        stopKoin()
    }

    @Test
    fun `both system actions resolve to the activity, which only the system can start`() {
        listOf(VIEW_PERMISSION_USAGE, VIEW_PERMISSION_USAGE_FOR_PERIOD).forEach { action ->
            val activity: ActivityInfo = resolve(action)

            assertEquals(PermissionsActivity::class.java.name, activity.name)
            assertTrue(activity.exported)
            assertEquals("android.permission.START_VIEW_PERMISSION_USAGE", activity.permission)
            assertEquals(R.style.PermissionsActivityTheme, activity.theme)
        }
    }

    /** An empty affinity keeps it out of the app's own task, over the system's settings. */
    @Test
    fun `the activity opens outside the app's own task`() {
        val activity: ActivityInfo = resolve(VIEW_PERMISSION_USAGE)

        assertTrue(activity.taskAffinity.isNullOrEmpty())
    }

    @Test
    fun `the permission manager's icon opens the permission page, and its back arrow leaves`() {
        launch(VIEW_PERMISSION_USAGE).use { scenario ->
            awaitPermissionPage()

            composeRule.onNodeWithContentDescription(context.getString(CoreUiR.string.go_back)).performClick()
            composeRule.waitForIdle()

            var finishing = false
            scenario.onActivity { finishing = it.isFinishing }
            assertTrue(finishing)
        }
    }

    @Test
    fun `system back leaves the permission page for the system's settings`() {
        launch(VIEW_PERMISSION_USAGE).use { scenario ->
            awaitPermissionPage()

            var finishing = false
            scenario.onActivity { activity ->
                activity.onBackPressedDispatcher.onBackPressed()
                finishing = activity.isFinishing
            }
            assertTrue(finishing)
        }
    }

    @Test
    fun `the privacy dashboard's icon opens the permission page and reports its visit`() {
        launch(VIEW_PERMISSION_USAGE_FOR_PERIOD).use {
            awaitPermissionPage()

            composeRule.waitUntil(timeoutMillis = 10_000) { telemetry.loggedScreenViews.isNotEmpty() }
            assertEquals(listOf("Permissions" to "PermissionsScreen"), telemetry.loggedScreenViews)
        }
    }

    @Test
    fun `a tap on a permission opens the page that explains it, and one without a page does nothing`() {
        loadKoinModules(
            module {
                single<PermissionsRepository> {
                    object : PermissionsRepository {
                        override suspend fun getPermissions(): List<Permission> = listOf(
                            Permission(
                                name = "example.app.permission.SYNC",
                                protection = Permission.Protection.Normal,
                                label = "Sync",
                                link = "https://example.com/sync",
                            ),
                            Permission(name = "example.app.permission.PLAIN", protection = Permission.Protection.Normal, label = "Plain"),
                        )
                    }
                }
            },
        )

        launch(VIEW_PERMISSION_USAGE).use { scenario ->
            composeRule.waitUntil(timeoutMillis = 10_000) {
                composeRule.onAllNodesWithText("Sync").fetchSemanticsNodes().isNotEmpty()
            }

            composeRule.onNode(hasText("Plain") and hasClickAction()).assertDoesNotExist()
            composeRule.onNode(hasText("Sync") and hasClickAction()).performClick()
            composeRule.waitForIdle()

            scenario.onActivity { activity ->
                val opened = shadowOf(activity).nextStartedActivity
                assertEquals(Intent.ACTION_VIEW, opened.action)
                assertEquals("https://example.com/sync", opened.dataString)
            }
        }
    }

    private fun resolve(action: String): ActivityInfo {
        val matches = context.packageManager.queryIntentActivities(
            Intent(action).setPackage(context.packageName),
            PackageManager.MATCH_DEFAULT_ONLY,
        )
        assertEquals(1, matches.size)
        return matches.single().activityInfo
    }

    private fun launch(action: String): ActivityScenario<PermissionsActivity> =
        ActivityScenario.launch(Intent(action).setClass(context, PermissionsActivity::class.java))

    private fun awaitPermissionPage() {
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText(context.getString(R.string.permissions))
                .fetchSemanticsNodes().isNotEmpty()
        }
    }

    private companion object {
        const val VIEW_PERMISSION_USAGE = "android.intent.action.VIEW_PERMISSION_USAGE"
        const val VIEW_PERMISSION_USAGE_FOR_PERIOD = "android.intent.action.VIEW_PERMISSION_USAGE_FOR_PERIOD"
    }
}
