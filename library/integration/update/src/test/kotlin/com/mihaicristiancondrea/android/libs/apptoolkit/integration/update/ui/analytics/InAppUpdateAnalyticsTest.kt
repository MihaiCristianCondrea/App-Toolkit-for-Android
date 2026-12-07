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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.ui.analytics

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.models.InAppUpdateResult
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class InAppUpdateAnalyticsTest {

    @Test
    fun `only the answers that mean an update exists are reported`() {
        assertEquals(
            mapOf("outcome" to AnalyticsValue.Str("started")),
            inAppUpdateEvent(InAppUpdateResult.Started)?.params,
        )
        assertEquals("not_allowed", InAppUpdateResult.NotAllowed.analyticsOutcome)
        assertEquals("failed", InAppUpdateResult.Failed.analyticsOutcome)
        assertNull(inAppUpdateEvent(InAppUpdateResult.NotAvailable))
        assertNull(inAppUpdateEvent(InAppUpdateResult.HostUnavailable))
    }

    @Test
    fun `logging a result without an update sends nothing`() {
        val telemetry = FakeTelemetryRepository()

        telemetry.logInAppUpdate(InAppUpdateResult.NotAvailable)
        telemetry.logInAppUpdate(InAppUpdateResult.Started)

        assertEquals(listOf("in_app_update"), telemetry.loggedEvents.map { it.name })
    }
}
