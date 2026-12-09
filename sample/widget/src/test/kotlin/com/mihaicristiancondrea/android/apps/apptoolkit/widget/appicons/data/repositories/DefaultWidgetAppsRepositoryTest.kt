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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.data.repositories

import android.content.Intent
import android.graphics.Bitmap
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppSummary
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.repositories.DeveloperAppsRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.data.constants.AppIconsWidgetBitmapConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.data.local.AndroidWidgetAppsDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.data.local.WidgetBitmapBudgetDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.data.remote.CoilWidgetIconDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.InstalledAppsRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.concurrent.atomic.AtomicInteger
import kotlin.time.Duration.Companion.milliseconds

class DefaultWidgetAppsRepositoryTest {
    private val catalog = mockk<DeveloperAppsRepository>()
    private val local = mockk<AndroidWidgetAppsDataSource>()
    private val remote = mockk<CoilWidgetIconDataSource>()
    private val installedApps = mockk<InstalledAppsRepository>()
    private val bitmapBudget = mockk<WidgetBitmapBudgetDataSource>()
    private val repository = DefaultWidgetAppsRepository(
        developerApps = catalog,
        local = local,
        remote = remote,
        installedApps = installedApps,
        bitmapBudget = bitmapBudget,
    )
    private val app = AppSummary(
        name = "App",
        packageName = "example.app",
        iconUrl = "https://example.test/icon.png",
        shortDescription = "",
    )
    private val icon = mockk<Bitmap>()
    private val launchIntent = mockk<Intent>()

    init {
        every { bitmapBudget.iconSizePxFor(any()) } returns 96
        coEvery { installedApps.getLaunchIntent(any()) } returns launchIntent
        coEvery { local.installedIcon(any(), any()) } returns null
        coEvery { remote.icon(any(), any()) } returns null
        coEvery { local.fallbackIcon(any()) } returns icon
        coEvery { catalog.fetchDeveloperApps() } returns listOf(app)
    }

    @Test
    fun `only installed apps are kept, before any icon loads`() = runTest {
        val installed = app.copy(name = "Installed", packageName = "example.installed")
        val missing = app.copy(name = "Missing", packageName = "example.missing")
        coEvery { catalog.fetchDeveloperApps() } returns listOf(installed, missing)
        coEvery { installedApps.getLaunchIntent(missing.packageName) } returns null
        coEvery { remote.icon(any(), any()) } returns icon

        val loaded = repository.fetchApps()

        assertEquals(listOf(installed), loaded.map { it.app })
        assertSame(launchIntent, loaded.single().launchIntent)
        verify(exactly = 1) { bitmapBudget.iconSizePxFor(1) }
        coVerify(exactly = 0) { local.installedIcon(missing.packageName, any()) }
    }

    @Test
    fun `a catalog with no installed app loads no icons`() = runTest {
        coEvery { installedApps.getLaunchIntent(any()) } returns null

        assertTrue(repository.fetchApps().isEmpty())
        coVerify(exactly = 0) { local.installedIcon(any(), any()) }
        coVerify(exactly = 0) { remote.icon(any(), any()) }
    }

    @Test
    fun `installed icons avoid remote loading`() = runTest {
        coEvery { local.installedIcon(app.packageName, 96) } returns icon
        assertSame(icon, repository.fetchApps().single().icon)
        coVerify(exactly = 0) { remote.icon(any(), any()) }
        coVerify(exactly = 0) { local.fallbackIcon(any()) }
    }

    @Test
    fun `catalog icons avoid the fallback icon`() = runTest {
        coEvery { remote.icon(app.iconUrl, 96) } returns icon
        assertSame(icon, repository.fetchApps().single().icon)
        coVerify(exactly = 0) { local.fallbackIcon(any()) }
    }

    @Test
    fun `missing installed and catalog icons share a single decoded fallback bitmap`() = runTest {
        val apps = List(15) { index -> app.copy(name = "App $index", packageName = "example.app.$index") }
        coEvery { catalog.fetchDeveloperApps() } returns apps

        val loaded = repository.fetchApps()

        assertEquals(15, loaded.size)
        loaded.forEach { entry -> assertSame(icon, entry.icon) }
        coVerify(exactly = 1) { local.fallbackIcon(96) }
    }

    @Test
    fun `full catalog beyond nine apps loads with budgeted icon dimensions`() = runTest {
        val apps = List(20) { index -> app.copy(name = "App $index", packageName = "example.app.$index") }
        every { bitmapBudget.iconSizePxFor(20) } returns 72
        coEvery { catalog.fetchDeveloperApps() } returns apps
        coEvery { remote.icon(any(), 72) } returns icon

        val loaded = repository.fetchApps()

        assertEquals(20, loaded.size)
        coVerify(exactly = 20) { local.installedIcon(any(), 72) }
        coVerify(exactly = 20) { remote.icon(any(), 72) }
    }

    @Test
    fun `concurrent icon loading stays within the configured semaphore bound`() = runTest {
        val apps = List(18) { index -> app.copy(name = "App $index", packageName = "example.app.$index") }
        val inFlight = AtomicInteger(0)
        val peakInFlight = AtomicInteger(0)
        coEvery { catalog.fetchDeveloperApps() } returns apps
        coEvery { remote.icon(any(), any()) } coAnswers {
            val active = inFlight.incrementAndGet()
            peakInFlight.accumulateAndGet(active, ::maxOf)
            delay(10.milliseconds)
            inFlight.decrementAndGet()
            icon
        }

        val loaded = repository.fetchApps()

        assertEquals(18, loaded.size)
        assertTrue(
            peakInFlight.get() <= AppIconsWidgetBitmapConstants.MAX_CONCURRENT_ICON_LOADS,
            "Expected peak concurrency <= ${AppIconsWidgetBitmapConstants.MAX_CONCURRENT_ICON_LOADS}, was ${peakInFlight.get()}",
        )
    }

    @Test
    fun `saved catalog loads icons without triggering a network catalog fetch`() = runTest {
        val apps = List(12) { index -> app.copy(name = "Cached $index", packageName = "example.cached.$index") }
        coEvery { catalog.savedDeveloperApps() } returns apps
        coEvery { remote.icon(any(), any()) } returns icon

        val loaded = repository.savedApps()

        assertEquals(12, loaded?.size)
        coVerify(exactly = 0) { catalog.fetchDeveloperApps() }
    }

    @Test
    fun `an absent saved catalog does no icon or network work`() = runTest {
        coEvery { catalog.savedDeveloperApps() } returns null
        assertNull(repository.savedApps())
        coVerify(exactly = 0) { catalog.fetchDeveloperApps() }
        coVerify(exactly = 0) { remote.icon(any(), any()) }
    }

    @Test
    fun `icon loading cancellation propagates`() = runTest {
        coEvery { remote.icon(any(), any()) } throws CancellationException("cancelled")
        assertThrows<CancellationException> { repository.fetchApps() }
        coVerify(exactly = 0) { local.fallbackIcon(any()) }
    }
}
