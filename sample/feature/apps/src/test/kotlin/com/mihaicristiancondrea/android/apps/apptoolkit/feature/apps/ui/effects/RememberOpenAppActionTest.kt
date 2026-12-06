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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.effects

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.IntentSender
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.constants.AppLinks
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.extensions.openPlayStoreForApp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.InstalledAppsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.ui.extensions.openAppInfoSettings
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
@Config(sdk = [32, 33])
class RememberOpenAppActionTest {

    private val baseContext: Context get() = ApplicationProvider.getApplicationContext()
    private val installedApps = mockk<InstalledAppsRepository>()

    @Test
    fun detailsFallbackOpensAppInfoWhenLaunchersAreUnavailable() = runTest {
        val context = RecordingContext(base = baseContext)
        coEvery { installedApps.getLaunchIntentSender("example.app") } returns null
        coEvery { installedApps.getLaunchIntent("example.app") } returns null

        val launched = context.openAppWithFallback(
            installedApps = installedApps,
            packageName = "example.app",
            mainDispatcher = UnconfinedTestDispatcher(testScheduler),
            onFallback = { packageName -> openAppInfoSettings(packageName) },
        )

        assertTrue(launched)
        assertEquals(listOf(Settings.ACTION_APPLICATION_DETAILS_SETTINGS), context.intents.map { it.action })
        assertEquals("package:example.app", context.intents.single().dataString)
    }

    @Test
    fun carouselFallbackOpensPlayStoreAndFallsBackToWebUrl() = runTest {
        val context = RecordingContext(base = baseContext) { intent ->
            if (intent.dataString?.startsWith(AppLinks.MARKET_APP_PAGE) == true) {
                throw ActivityNotFoundException()
            }
        }
        coEvery { installedApps.getLaunchIntentSender("example.app") } returns null
        coEvery { installedApps.getLaunchIntent("example.app") } returns null

        val launched = context.openAppWithFallback(
            installedApps = installedApps,
            packageName = "example.app",
            mainDispatcher = UnconfinedTestDispatcher(testScheduler),
            onFallback = { packageName -> openPlayStoreForApp(packageName) },
        )

        assertTrue(launched)
        assertEquals(
            listOf(
                "${AppLinks.MARKET_APP_PAGE}example.app",
                "${AppLinks.PLAY_STORE_APP}example.app",
            ),
            context.intents.map { it.dataString },
        )
    }

    @Test
    fun aRejectedLaunchTokenFallsBackToTheLauncherIntent() = runTest {
        val context = mockk<Context>(relaxed = true)
        val sender = mockk<IntentSender>()
        val intent = Intent(Intent.ACTION_MAIN)
        coEvery { installedApps.getLaunchIntentSender("example.app") } returns sender
        coEvery { installedApps.getLaunchIntent("example.app") } returns intent
        every { context.startIntentSender(sender, null, 0, 0, 0) } throws IntentSender.SendIntentException()

        val launched = context.openAppWithFallback(
            installedApps = installedApps,
            packageName = "example.app",
            mainDispatcher = UnconfinedTestDispatcher(testScheduler),
            onFallback = { packageName -> openAppInfoSettings(packageName) },
        )

        assertTrue(launched)
        coVerify(exactly = 1) { installedApps.getLaunchIntent("example.app") }
        verify(exactly = 1) { context.startActivity(intent) }
    }

    @Test
    fun cancellationDoesNotOpenTheFallback() = runTest {
        val context = RecordingContext(base = baseContext)
        coEvery { installedApps.getLaunchIntentSender("example.app") } returns null
        coEvery { installedApps.getLaunchIntent("example.app") } throws CancellationException("cancelled")

        assertFailsWith<CancellationException> {
            context.openAppWithFallback(
                installedApps = installedApps,
                packageName = "example.app",
                mainDispatcher = UnconfinedTestDispatcher(testScheduler),
                onFallback = { packageName -> openAppInfoSettings(packageName) },
            )
        }
        assertTrue(context.intents.isEmpty())
    }

    @Test
    fun invalidPackageNameSkipsRepositoryAndFallback() = runTest {
        val context = RecordingContext(base = baseContext)

        val launched = context.openAppWithFallback(
            installedApps = installedApps,
            packageName = "not_a_package",
            mainDispatcher = UnconfinedTestDispatcher(testScheduler),
            onFallback = { packageName -> openAppInfoSettings(packageName) },
        )

        assertFalse(launched)
        coVerify(exactly = 0) { installedApps.getLaunchIntentSender(any()) }
        coVerify(exactly = 0) { installedApps.getLaunchIntent(any()) }
        assertTrue(context.intents.isEmpty())
    }

    @Test
    fun unavailableFallbackHandlerReturnsFalse() = runTest {
        val context = RecordingContext(base = baseContext) {
            throw ActivityNotFoundException()
        }
        coEvery { installedApps.getLaunchIntentSender("example.app") } returns null
        coEvery { installedApps.getLaunchIntent("example.app") } returns null

        val launched = context.openAppWithFallback(
            installedApps = installedApps,
            packageName = "example.app",
            mainDispatcher = UnconfinedTestDispatcher(testScheduler),
            onFallback = { packageName -> openPlayStoreForApp(packageName) },
        )

        assertFalse(launched)
    }

    private class RecordingContext(
        base: Context,
        private val onStart: (Intent) -> Unit = {},
    ) : ContextWrapper(base) {
        val intents = mutableListOf<Intent>()

        override fun startActivity(intent: Intent) {
            intents += Intent(intent)
            onStart(intent)
        }
    }
}
