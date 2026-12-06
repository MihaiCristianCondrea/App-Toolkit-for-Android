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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.system.ui.extensions

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.ui.models.AppLaunchResult
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.InstalledAppsRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertSame
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OpenInstalledAppTest {

    @Test
    fun `blank package name returns NotInstalled without querying repository`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val context = mockk<Context>()
        val installedApps = mockk<InstalledAppsRepository>()

        val result = context.openInstalledApp(
            installedApps = installedApps,
            packageName = "   ",
            mainDispatcher = dispatcher,
        )

        assertEquals(AppLaunchResult.NotInstalled, result)
        coVerify(exactly = 0) { installedApps.getLaunchIntentSender(any()) }
        coVerify(exactly = 0) { installedApps.getLaunchIntent(any()) }
    }

    @Test
    fun `malformed package name returns NotInstalled without querying repository`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val context = mockk<Context>()
        val installedApps = mockk<InstalledAppsRepository>()

        val result = context.openInstalledApp(
            installedApps = installedApps,
            packageName = "invalid-package",
            mainDispatcher = dispatcher,
        )

        assertEquals(AppLaunchResult.NotInstalled, result)
        coVerify(exactly = 0) { installedApps.getLaunchIntentSender(any()) }
        coVerify(exactly = 0) { installedApps.getLaunchIntent(any()) }
    }

    @Test
    fun `launch token succeeds without fetching fallback intent`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val context = mockk<Context>()
        val installedApps = mockk<InstalledAppsRepository>()
        val sender = mockk<IntentSender>()
        coEvery { installedApps.getLaunchIntentSender("com.example.app") } returns sender
        justRun { context.startIntentSender(sender, null, 0, 0, 0) }

        val result = context.openInstalledApp(
            installedApps = installedApps,
            packageName = "com.example.app",
            mainDispatcher = dispatcher,
        )

        assertEquals(AppLaunchResult.Launched, result)
        verify(exactly = 1) { context.startIntentSender(sender, null, 0, 0, 0) }
        coVerify(exactly = 0) { installedApps.getLaunchIntent(any()) }
    }

    @Test
    fun `rejected launch token falls back to launcher intent`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val context = mockk<Context>()
        val installedApps = mockk<InstalledAppsRepository>()
        val sender = mockk<IntentSender>()
        val intent = mockk<Intent>(relaxed = true)
        coEvery { installedApps.getLaunchIntentSender("com.example.app") } returns sender
        every { context.startIntentSender(sender, null, 0, 0, 0) } throws IntentSender.SendIntentException("rejected")
        coEvery { installedApps.getLaunchIntent("com.example.app") } returns intent
        justRun { context.startActivity(intent) }

        val result = context.openInstalledApp(
            installedApps = installedApps,
            packageName = "com.example.app",
            mainDispatcher = dispatcher,
        )

        assertEquals(AppLaunchResult.Launched, result)
        verify(exactly = 1) { intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        verify(exactly = 1) { context.startActivity(intent) }
    }

    @Test
    fun `rejected launch token without fallback intent returns Failed with original cause`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val context = mockk<Context>()
        val installedApps = mockk<InstalledAppsRepository>()
        val sender = mockk<IntentSender>()
        val senderError = IntentSender.SendIntentException("rejected")
        coEvery { installedApps.getLaunchIntentSender("com.example.app") } returns sender
        every { context.startIntentSender(sender, null, 0, 0, 0) } throws senderError
        coEvery { installedApps.getLaunchIntent("com.example.app") } returns null

        val result = context.openInstalledApp(
            installedApps = installedApps,
            packageName = "com.example.app",
            mainDispatcher = dispatcher,
        )

        val failed = assertIs<AppLaunchResult.Failed>(result)
        assertSame(senderError, failed.cause)
    }

    @Test
    fun `non-Activity context adds new task flag when launching via intent`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val context = mockk<Context>()
        val installedApps = mockk<InstalledAppsRepository>()
        val intent = mockk<Intent>(relaxed = true)
        coEvery { installedApps.getLaunchIntentSender("com.example.app") } returns null
        coEvery { installedApps.getLaunchIntent("com.example.app") } returns intent
        justRun { context.startActivity(intent) }

        val result = context.openInstalledApp(
            installedApps = installedApps,
            packageName = "com.example.app",
            mainDispatcher = dispatcher,
        )

        assertEquals(AppLaunchResult.Launched, result)
        verify(exactly = 1) { intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        verify(exactly = 1) { context.startActivity(intent) }
    }

    @Test
    fun `Activity context does not add new task flag when launching via intent`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val activity = mockk<Activity>()
        val installedApps = mockk<InstalledAppsRepository>()
        val intent = mockk<Intent>(relaxed = true)
        coEvery { installedApps.getLaunchIntentSender("com.example.app") } returns null
        coEvery { installedApps.getLaunchIntent("com.example.app") } returns intent
        justRun { activity.startActivity(intent) }

        val result = activity.openInstalledApp(
            installedApps = installedApps,
            packageName = "com.example.app",
            mainDispatcher = dispatcher,
        )

        assertEquals(AppLaunchResult.Launched, result)
        verify(exactly = 0) { intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        verify(exactly = 1) { activity.startActivity(intent) }
    }

    @Test
    fun `missing launch token and intent returns NotInstalled`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val context = mockk<Context>()
        val installedApps = mockk<InstalledAppsRepository>()
        coEvery { installedApps.getLaunchIntentSender("com.example.app") } returns null
        coEvery { installedApps.getLaunchIntent("com.example.app") } returns null

        val result = context.openInstalledApp(
            installedApps = installedApps,
            packageName = "com.example.app",
            mainDispatcher = dispatcher,
        )

        assertEquals(AppLaunchResult.NotInstalled, result)
    }

    @Test
    fun `startActivity failure returns Failed with thrown cause`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val context = mockk<Context>()
        val installedApps = mockk<InstalledAppsRepository>()
        val intent = mockk<Intent>(relaxed = true)
        val launchError = SecurityException("denied")
        coEvery { installedApps.getLaunchIntentSender("com.example.app") } returns null
        coEvery { installedApps.getLaunchIntent("com.example.app") } returns intent
        every { context.startActivity(intent) } throws launchError

        val result = context.openInstalledApp(
            installedApps = installedApps,
            packageName = "com.example.app",
            mainDispatcher = dispatcher,
        )

        val failed = assertIs<AppLaunchResult.Failed>(result)
        assertSame(launchError, failed.cause)
    }

    @Test
    fun `cancellation during lookup propagates`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val context = mockk<Context>()
        val installedApps = mockk<InstalledAppsRepository>()
        coEvery { installedApps.getLaunchIntentSender("com.example.app") } throws CancellationException("cancelled")

        assertFailsWith<CancellationException> {
            context.openInstalledApp(
                installedApps = installedApps,
                packageName = "com.example.app",
                mainDispatcher = dispatcher,
            )
        }
    }
}
