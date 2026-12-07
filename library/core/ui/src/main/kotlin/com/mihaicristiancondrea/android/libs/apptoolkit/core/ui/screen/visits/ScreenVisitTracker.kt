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

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.TrackedStatus

import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.AnalyticsReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.TrackedScreen
import java.util.concurrent.atomic.AtomicLong

/**
 * When one screen's visits start and end, and what it reports for them. Called on the main thread
 * only, from [ScreenHost]'s lifecycle observer and effects.
 */
internal class ScreenVisitTracker(private val screen: TrackedScreen) {

    /** Whether a visit has started and not yet ended. */
    var inVisit: Boolean = false
        private set

    /**
     * Which entrance the screen is on: it changes once the screen leaves composition by navigation,
     * so returning plays the entrance again, and stays through the background and a configuration
     * change. Unique across processes, since elements save the one they played in.
     */
    var entranceId: Long = nextEntranceId()
        private set

    /**
     * Whether this is the first copy of [screen] opened while the app runs. A tracker lives as long
     * as its destination, so going back to the screen keeps it and opening the screen anew does not.
     */
    val firstInRun: Boolean = OpenedScreens.claim(screen)

    /**
     * The opening counter from
     * [LocalScreenOpening][com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalScreenOpening],
     * or null before the first entrance.
     */
    private var lastOpening: Int? = null

    /** The entrance the screen was last opened in. */
    private var openedIn: Long = entranceId

    /**
     * The entrance the screen was last opened in, [entranceId] once [opening] differs from the one
     * it was last opened with: a tab picked again opens its screen, going back to it does not.
     */
    fun openedAt(opening: Int): Long {
        if (opening != lastOpening) {
            lastOpening = opening
            openedIn = entranceId
        }
        return openedIn
    }

    /**
     * Counts the visits: it changes when a visit starts, and only then, so code that does something
     * once per visit keys on it. A configuration change keeps it, since it keeps the visit.
     */
    var visitNumber: Int by mutableIntStateOf(value = 0)
        private set

    /** The items each list reported as seen during this visit, by list ID; emptied when a visit starts. */
    private val exposedItems: MutableMap<String, MutableSet<String>> = mutableMapOf()

    /** The IDs of the items [itemListId] reported as seen during this visit. */
    fun exposedIn(itemListId: String): MutableSet<String> = exposedItems.getOrPut(itemListId) { mutableSetOf() }

    /** The status label last reported in this visit. */
    private var reportedLabel: String? = null

    /** The screen is visible and active; starts a visit unless one is going on. */
    fun onResumed(status: TrackedStatus?, telemetry: AnalyticsReporter) {
        if (!inVisit) {
            inVisit = true
            reportedLabel = null
            exposedItems.clear()
            visitNumber++
            telemetry.logScreenView(screenName = screen.name, screenClass = screen.className)
        }
        reportStatus(status, telemetry)
    }

    /** The status changed. Reported only during a visit; a visit's start reports its own. */
    fun onStatus(status: TrackedStatus?, telemetry: AnalyticsReporter) {
        if (inVisit) reportStatus(status, telemetry)
    }

    /** The screen left composition or the app stopped; a configuration change keeps the visit. */
    fun onLeft(changingConfigurations: Boolean) {
        if (!changingConfigurations) inVisit = false
    }

    /** The screen left composition; unless only its configuration changed, it enters anew. */
    fun onDisposed(changingConfigurations: Boolean) {
        if (!changingConfigurations) entranceId = nextEntranceId()
    }

    private fun reportStatus(status: TrackedStatus?, telemetry: AnalyticsReporter) {
        val label: String = status?.trackingLabel ?: return
        if (label == reportedLabel) return
        // Every label is remembered, so an error that comes back after a recovery is counted again.
        reportedLabel = label
        if (!status.isReported) return
        telemetry.logEvent(
            AnalyticsEvent(
                name = SCREEN_STATE_EVENT,
                params = mapOf(
                    SCREEN_PARAM to AnalyticsValue.Str(screen.name),
                    STATE_PARAM to AnalyticsValue.Str(label),
                ),
            ),
        )
    }

    /** The screen_state event and its parameters. Dashboards read these names, so they never change. */
    private companion object {
        const val SCREEN_STATE_EVENT: String = "screen_state"
        const val SCREEN_PARAM: String = "screen"
        const val STATE_PARAM: String = "state"
    }
}

/** Seeded from the clock, so an id saved before process death never matches one issued after. */
private val entranceIds = AtomicLong(System.nanoTime())

private fun nextEntranceId(): Long = entranceIds.incrementAndGet()
