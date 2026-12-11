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
package com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.startup

import android.app.Activity
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.exceptions.ConsentException
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.models.ConsentHost
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.models.ConsentSettings
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.repositories.ConsentRepository
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class ConsentSessionStartupTest {

    private class RecordingConsentRepository(
        private val failures: MutableList<ConsentException?> = mutableListOf(),
    ) : ConsentRepository {
        val requests = mutableListOf<Pair<Activity, Boolean>>()

        override suspend fun requestConsent(host: ConsentHost, showIfRequired: Boolean) {
            requests += host.activity to showIfRequired
            failures.removeFirstOrNull()?.let { throw it }
        }

        override suspend fun applyInitialConsent() = Unit

        override suspend fun applyConsentSettings(settings: ConsentSettings) = Unit
    }

    private fun startup(repository: ConsentRepository, scope: kotlinx.coroutines.CoroutineScope) =
        ConsentSessionStartup(repository = repository, diagnostics = FakeTelemetryRepository(), scope = scope)

    @Test
    fun `the first resumed activity asks UMP once for the session`() = runTest(UnconfinedTestDispatcher()) {
        val repository = RecordingConsentRepository()
        val startup = startup(repository, backgroundScope)
        val first: Activity = mockk(relaxed = true)

        startup.onActivityResumed(first)
        startup.onActivityResumed(mockk(relaxed = true))
        startup.onActivityResumed(first)

        assertEquals(listOf(first to true), repository.requests)
    }

    @Test
    fun `an activity that could not show the form is retried on the next resume`() =
        runTest(UnconfinedTestDispatcher()) {
            val repository = RecordingConsentRepository(
                failures = mutableListOf(ConsentException(ConsentException.Reason.HOST_UNAVAILABLE, "rotating")),
            )
            val startup = startup(repository, backgroundScope)

            startup.onActivityResumed(mockk(relaxed = true))
            startup.onActivityResumed(mockk(relaxed = true))
            startup.onActivityResumed(mockk(relaxed = true))

            assertEquals(2, repository.requests.size)
        }

    @Test
    fun `any other failure is not retried this session`() = runTest(UnconfinedTestDispatcher()) {
        val repository = RecordingConsentRepository(
            failures = mutableListOf(ConsentException(ConsentException.Reason.REQUEST_FAILED, "offline")),
        )
        val startup = startup(repository, backgroundScope)

        startup.onActivityResumed(mockk(relaxed = true))
        startup.onActivityResumed(mockk(relaxed = true))

        assertEquals(1, repository.requests.size)
    }
}
