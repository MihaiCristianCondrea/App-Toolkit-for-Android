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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Tracks when the sample app has reached a non-disruptive moment after meaningful tool usage to
 * allow an automatic in-app review request.
 *
 * Readiness requires at least one meaningful tool interaction recorded through `ToolUsageTracker`,
 * no open tool sheet, and no ongoing tool operation (such as SOS, Morse, Water Eject, breathing,
 * active flashlight, spinning wheel, or a reaction round in progress).
 *
 * Meaningful-usage state belongs to the current application session and is reset when `MainActivity`
 * finishes outside configuration changes or starts a fresh session. This signal is independent of
 * Firebase, telemetry consent, and analytics delivery; eligibility and session throttling stay in
 * `:library:integration:review`.
 */
open class ToolReviewReadiness {

    private var hasMeaningfulUse: Boolean = false
    private var hasOpenSheets: Boolean = false
    private val activeOperations: MutableSet<String> = mutableSetOf()

    private val _isReady = MutableStateFlow(value = false)

    /**
     * Emits true once a meaningful tool interaction has occurred and no tool sheet or ongoing tool
     * operation is currently active.
     */
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    /** Records that the user completed a meaningful interaction with a tool in this session. */
    @Synchronized
    fun recordMeaningfulUse() {
        hasMeaningfulUse = true
        updateReady()
    }

    /** Updates whether any tool sheet or dialog is currently open. */
    @Synchronized
    fun setHasOpenSheets(hasOpenSheets: Boolean) {
        this.hasOpenSheets = hasOpenSheets
        updateReady()
    }

    /** Marks whether [toolId] currently has an active ongoing operation that must not be interrupted. */
    @Synchronized
    fun setOperationActive(toolId: String, active: Boolean) {
        if (active) {
            activeOperations.add(toolId)
        } else {
            activeOperations.remove(toolId)
        }
        updateReady()
    }

    /** Clears recorded state back to initial defaults, intended for isolated test cleanup. */
    @Synchronized
    fun reset() {
        hasMeaningfulUse = false
        hasOpenSheets = false
        activeOperations.clear()
        _isReady.value = false
    }

    private fun updateReady() {
        _isReady.value = hasMeaningfulUse && !hasOpenSheets && activeOperations.isEmpty()
    }
}
