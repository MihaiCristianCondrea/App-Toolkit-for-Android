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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.visits

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.TrackedScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.TrackedStatus
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ScreenVisitTrackerTest {

    private val screen = TrackedScreen(name = "News", className = "NewsScreen")
    private val telemetry = FakeTelemetryRepository()
    private val tracker = ScreenVisitTracker(screen)

    private val loading = status("loading")
    private val success = status("success")
    private val error = status("error")
    private val noData = status("no_data")

    private fun status(label: String) = object : TrackedStatus {
        override val trackingLabel: String = label
    }

    private fun views(): Int = telemetry.loggedScreenViews.size

    private fun states(): List<String> = telemetry.loggedEvents
        .filter { it.name == "screen_state" }
        .map { (it.params.getValue("state") as AnalyticsValue.Str).value }

    @Test
    fun `the first resume reports one visit, and its status only when it is worth counting`() {
        tracker.onResumed(error, telemetry)

        assertEquals(listOf("News" to "NewsScreen"), telemetry.loggedScreenViews)
        assertEquals(listOf("error"), states())
        assertEquals(AnalyticsValue.Str("News"), telemetry.loggedEvents.single().params["screen"])
    }

    @Test
    fun `loading and showing content are not reported, an error or an empty result is`() {
        tracker.onResumed(loading, telemetry)
        tracker.onStatus(success, telemetry)
        tracker.onStatus(noData, telemetry)
        tracker.onStatus(error, telemetry)

        assertEquals(listOf("no_data", "error"), states())
    }

    /** A cancelled back gesture or a dismissed overlay: paused, then resumed, never left. */
    @Test
    fun `resuming again within a visit reports nothing`() {
        tracker.onResumed(error, telemetry)
        tracker.onResumed(error, telemetry)

        assertEquals(1, views())
        assertEquals(listOf("error"), states())
    }

    @Test
    fun `a repeated status is not reported again, but an error after a recovery is`() {
        tracker.onResumed(loading, telemetry)
        tracker.onStatus(error, telemetry)
        tracker.onStatus(error, telemetry)
        tracker.onStatus(success, telemetry)
        tracker.onStatus(error, telemetry)

        assertEquals(listOf("error", "error"), states())
    }

    /** A screen that is composed but not yet resumed is in an entering transition. */
    @Test
    fun `a status before the visit starts waits for it`() {
        tracker.onStatus(error, telemetry)
        assertEquals(0, views())
        assertEquals(emptyList<String>(), states())

        tracker.onResumed(error, telemetry)

        assertEquals(1, views())
        assertEquals(listOf("error"), states())
    }

    @Test
    fun `leaving ends the visit and the return is a new one`() {
        tracker.onResumed(noData, telemetry)
        tracker.onLeft(changingConfigurations = false)
        tracker.onStatus(noData, telemetry)
        tracker.onResumed(noData, telemetry)

        assertEquals(2, views())
        assertEquals(listOf("no_data", "no_data"), states())
    }

    @Test
    fun `a configuration change keeps the visit`() {
        tracker.onResumed(error, telemetry)
        tracker.onLeft(changingConfigurations = true)
        tracker.onResumed(error, telemetry)

        assertEquals(1, views())
        assertEquals(listOf("error"), states())
    }

    /** The tracker lives in the destination's ViewModelStore, which process death clears. */
    @Test
    fun `after process death the return is a new visit`() {
        tracker.onResumed(success, telemetry)
        ScreenVisitTracker(screen).onResumed(success, telemetry)

        assertEquals(2, views())
    }

    @Test
    fun `a screen without a status reports only its visits`() {
        tracker.onResumed(null, telemetry)
        tracker.onStatus(null, telemetry)

        assertEquals(1, views())
        assertEquals(emptyList<String>(), states())
    }

    @Test
    fun `each visit has its own number and starts with no items seen`() {
        tracker.onResumed(null, telemetry)
        tracker.exposedIn("tools") += "compass"
        val first: Int = tracker.visitNumber

        tracker.onLeft(changingConfigurations = true)
        tracker.onResumed(null, telemetry)
        assertEquals(first, tracker.visitNumber)
        assertEquals(setOf("compass"), tracker.exposedIn("tools"))

        tracker.onLeft(changingConfigurations = false)
        tracker.onResumed(null, telemetry)
        assertEquals(first + 1, tracker.visitNumber)
        assertEquals(emptySet<String>(), tracker.exposedIn("tools"))
    }

    @Test
    fun `a status of its own can be reported whatever its label`() {
        val custom = object : TrackedStatus {
            override val trackingLabel: String = "offline"
            override val isReported: Boolean = true
        }
        tracker.onResumed(custom, telemetry)

        assertEquals(listOf("offline"), states())
    }

    @Test
    fun `one destination keeps one tracker per screen`() {
        val visits = ScreenVisits()
        val list = TrackedScreen(name = "List")

        assertEquals(true, visits.trackerFor(list) === visits.trackerFor(TrackedScreen(name = "List")))
        assertEquals(false, visits.trackerFor(list) === visits.trackerFor(screen))
    }

    @Test
    fun `leaving by navigation starts a new entrance`() {
        val first = tracker.entranceId

        tracker.onLeft(changingConfigurations = false)
        tracker.onDisposed(changingConfigurations = false)

        assertEquals(false, tracker.entranceId == first)
    }

    @Test
    fun `a configuration change and the background keep the entrance`() {
        val first = tracker.entranceId

        tracker.onLeft(changingConfigurations = true)
        tracker.onDisposed(changingConfigurations = true)
        tracker.onLeft(changingConfigurations = false)

        assertEquals(first, tracker.entranceId)
    }
}
