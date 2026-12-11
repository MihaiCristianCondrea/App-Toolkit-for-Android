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

package com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui

import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.StandardDispatcherExtension
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.models.ConsentHost
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.models.ConsentSettings
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.repositories.ConsentRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MainViewModelTest {

    companion object {
        @JvmField
        @RegisterExtension
        val dispatcherExtension = StandardDispatcherExtension()
    }

    private val telemetryRepository = FakeTelemetryRepository()

    private fun advance() = dispatcherExtension.testDispatcher.scheduler.advanceUntilIdle()

    @Test
    fun `initialization applies persisted consent once`() = runTest(dispatcherExtension.testDispatcher) {
        val consentRepository = CountingConsentRepository()

        MainViewModel(
            consentRepository = consentRepository,
            telemetryRepository = telemetryRepository,
        )
        advance()

        assertEquals(1, consentRepository.applyInitialCount)
    }

    @Test
    fun `consent initialization failure logs diagnostics breadcrumb and non-fatal`() =
        runTest(dispatcherExtension.testDispatcher) {
            val consentRepository = CountingConsentRepository(
                onApplyInitial = { throw IllegalStateException("storage") },
            )

            MainViewModel(
                consentRepository = consentRepository,
                telemetryRepository = telemetryRepository,
            )
            advance()

            assertTrue(telemetryRepository.failedOperations().isNotEmpty())
            assertTrue(
                telemetryRepository.breadcrumbs.any { (message, _) -> message == "consent_initialization_failed" },
            )
        }

    private class CountingConsentRepository(
        private val onApplyInitial: suspend () -> Unit = {},
    ) : ConsentRepository {
        var applyInitialCount: Int = 0
            private set

        override suspend fun requestConsent(host: ConsentHost, showIfRequired: Boolean) = Unit

        override suspend fun applyInitialConsent() {
            applyInitialCount++
            onApplyInitial()
        }

        override suspend fun applyConsentSettings(settings: ConsentSettings) = Unit
    }
}
