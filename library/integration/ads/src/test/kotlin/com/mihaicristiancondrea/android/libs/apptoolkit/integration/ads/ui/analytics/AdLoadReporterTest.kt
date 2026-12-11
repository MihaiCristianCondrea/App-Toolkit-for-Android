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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.analytics

import android.util.Log
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.BuildInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.DiagnosticsReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.exceptions.AdSlotLoadException
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.exceptions.AdSlotNotRequestedException
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class AdLoadReporterTest {
    private val telemetry = mockk<DiagnosticsReporter>(relaxed = true)
    private val reporter = AdLoadReporter(
        diagnostics = telemetry,
        buildInfo = BuildInfo(
            applicationId = "com.example.app",
            versionName = "1.0.0",
            versionCode = 1L,
            isDebugBuild = false,
        ),
    )

    @BeforeEach
    fun setUp() {
        mockkStatic(Log::class)
        every { Log.w(any(), any<String>()) } returns 0
        every { Log.w(any(), any<String>(), any()) } returns 0
    }

    @AfterEach
    fun tearDown() {
        unmockkStatic(Log::class)
    }

    @Test
    fun `network failures and no fill retain breadcrumbs without nonfatals`() {
        listOf("NETWORK_ERROR", "NO_FILL").forEach { code ->
            reporter.onAdFailedToLoad("catalog", "unit", code, "unavailable")
            verify { telemetry.logBreadcrumb("Ad slot failed to load", match { it["error_code"] == code }) }
        }
        verify(exactly = 0) { telemetry.recordNonFatal(any(), any()) }
    }

    @Test
    fun `unexpected SDK errors remain nonfatal reports`() {
        reporter.onAdFailedToLoad("catalog", "unit", "INVALID_REQUEST", "invalid unit")
        verify(exactly = 1) { telemetry.recordNonFatal(ofType<AdSlotLoadException>(), any()) }
    }

    @Test
    fun `a loader that cannot start remains a nonfatal report`() {
        reporter.onAdRequestNotStarted("catalog", "unit")
        verify(exactly = 1) { telemetry.recordNonFatal(ofType<AdSlotNotRequestedException>(), any()) }
    }
}
