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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics


import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolReviewReadiness
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue

/**
 * Reports `tool_used` once per use-session, at the first meaningful action or watched interval,
 * with the `surface` it happened on: the tool's sheet when it is open, otherwise its card.
 *
 * ViewModels call [endSession] when their existing tool lifecycle ends. Shared overview controls
 * can begin use before a sheet opens; repeated taps do not inflate the number of use-sessions.
 * Meaningful usage is also recorded on [reviewReadiness] independently of analytics consent or
 * telemetry delivery.
 *
 * @param toolId one of [ToolkitTileIds], so identifiers stay bounded and match the catalogue.
 */
class ToolUsageTracker(
    private val telemetryRepository: TelemetryRepository,
    private val toolId: String,
    private val openSheets: OpenToolSheets = OpenToolSheets,
    private val reviewReadiness: ToolReviewReadiness = ToolReviewReadiness,
) {
    private var hasReportedUse: Boolean = false

    /** Reports the first use since the last [endSession]. */
    fun markUsed() {
        if (hasReportedUse) return
        hasReportedUse = true
        reviewReadiness.recordMeaningfulUse()
        telemetryRepository.logEvent(
            AnalyticsEvent(
                name = ToolGa4Contract.EventName.TOOL_USED,
                params = toolJourneyParams(toolId) + (
                    ToolGa4Contract.Param.SURFACE to AnalyticsValue.Str(
                        if (openSheets.isOpen(toolId)) ToolGa4Contract.ToolUseSurface.SHEET else ToolGa4Contract.ToolUseSurface.CARD,
                    )
                ),
            ),
        )
    }

    /** Starts a new use-session without reporting an event. */
    fun endSession() {
        hasReportedUse = false
    }

    companion object {
        /**
         * How long a tool used by looking at it, such as the compass, must stay open to count as
         * used. Opening and closing it straight away is not use.
         */
        const val WATCHED_USE_DELAY_MS: Long = 5_000L
    }
}
