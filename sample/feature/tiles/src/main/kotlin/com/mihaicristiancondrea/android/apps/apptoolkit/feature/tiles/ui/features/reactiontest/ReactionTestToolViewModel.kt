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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest

import android.os.SystemClock
import com.mihaicristiancondrea.android.apps.apptoolkit.core.telemetry.ui.analytics.AppScreenTracking
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolUsageTracker
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.logReactionScore
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants.ReactionTestConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest.constants.ReactionTestToolOperationNames
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest.contracts.ReactionTestToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest.states.ReactionRating
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest.states.ReactionTestPhase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest.states.ReactionTestToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolReviewReadiness
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.LoggedScreenViewModel
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

/**
 * Runs Reaction Test rounds: a random wait, then a signal, then the time to the tap. Each finished
 * round is posted as a `post_score` event.
 *
 * @param timeProvider The clock reaction times are measured on, in milliseconds.
 * @param signalDelayMs How long a round waits before the signal, in milliseconds.
 */
class ReactionTestToolViewModel(
    telemetryRepository: TelemetryRepository,
    private val timeProvider: () -> Long = SystemClock::elapsedRealtime,
    private val signalDelayMs: () -> Long = { Random.nextLong(from = 1_500L, until = 5_000L) },
    private val reviewReadiness: ToolReviewReadiness = ToolReviewReadiness(),
) : LoggedScreenViewModel<ReactionTestToolUiState, ReactionTestToolEvent>(
    initialState = ReactionTestToolUiState(),
    telemetryRepository = telemetryRepository,
    screenName = AppScreenTracking.Screens.QUICK_TOOLS.name,
    viewModelName = "ReactionTestToolViewModel",
) {
    private val usage = ToolUsageTracker(
        telemetryRepository = telemetryRepository,
        toolId = ToolkitTileIds.REACTION_TEST,
        reviewReadiness = reviewReadiness,
    )
    private var waitingJob: Job? = null
    private var signalTimeMs: Long = 0L

    override fun handleEvent(event: ReactionTestToolEvent) {
        when (event) {
            ReactionTestToolEvent.Start -> startRound()
            ReactionTestToolEvent.Tap -> tap()
            ReactionTestToolEvent.Reset -> reset()
            ReactionTestToolEvent.Dismiss -> dismiss()
        }
    }

    private fun startRound() {
        if (currentState.phase == ReactionTestPhase.Waiting || currentState.phase == ReactionTestPhase.Signal) return

        reviewReadiness.setOperationActive(toolId = ToolkitTileIds.REACTION_TEST, active = true)
        setState { copy(phase = ReactionTestPhase.Waiting) }
        val delayMs: Long = signalDelayMs()
        waitingJob = waitingJob.restart {
            launchReport(action = ReactionTestToolOperationNames.START_ROUND) {
                delay(delayMs.milliseconds)
                if (currentState.phase == ReactionTestPhase.Waiting) {
                    signalTimeMs = timeProvider()
                    setState { copy(phase = ReactionTestPhase.Signal) }
                }
            }
        }
    }

    private fun tap() {
        when (currentState.phase) {
            ReactionTestPhase.Waiting -> {
                waitingJob?.cancel()
                reviewReadiness.setOperationActive(toolId = ToolkitTileIds.REACTION_TEST, active = false)
                setState { copy(phase = ReactionTestPhase.FalseStart) }
            }

            ReactionTestPhase.Signal -> finishRound(reactionTimeMs = timeProvider() - signalTimeMs)
            ReactionTestPhase.Idle, ReactionTestPhase.Result, ReactionTestPhase.FalseStart -> Unit
        }
    }

    /**
     * The result lands before anything is launched, so a second tap on the same signal finds the
     * round over and is ignored rather than recorded twice.
     */
    private fun finishRound(reactionTimeMs: Long) {
        setState { withResult(reactionTimeMs) }
        reviewReadiness.setOperationActive(toolId = ToolkitTileIds.REACTION_TEST, active = false)
        launchReport(action = ReactionTestToolOperationNames.FINISH_ROUND) {
            telemetryRepository.logReactionScore(reactionTimeMs = reactionTimeMs)
            usage.markUsed()
        }
    }

    private fun reset() {
        waitingJob?.cancel()
        reviewReadiness.setOperationActive(toolId = ToolkitTileIds.REACTION_TEST, active = false)
        setState { ReactionTestToolUiState() }
    }

    private fun dismiss() {
        waitingJob?.cancel()
        reviewReadiness.setOperationActive(toolId = ToolkitTileIds.REACTION_TEST, active = false)
        setState { copy(phase = ReactionTestPhase.Idle) }
        usage.endSession()
    }

    override fun onCleared() {
        reviewReadiness.setOperationActive(toolId = ToolkitTileIds.REACTION_TEST, active = false)
        super.onCleared()
    }

    /** Adds a round to the results; the average covers the last [ReactionTestConstants.HISTORY_SIZE] rounds. */
    private fun ReactionTestToolUiState.withResult(reactionTimeMs: Long): ReactionTestToolUiState {
        val updatedHistory: ImmutableList<Long> =
            (history + reactionTimeMs).takeLast(ReactionTestConstants.HISTORY_SIZE).toImmutableList()
        return copy(
            phase = ReactionTestPhase.Result,
            lastReactionTimeMs = reactionTimeMs,
            bestTimeMs = bestTimeMs?.let { minOf(it, reactionTimeMs) } ?: reactionTimeMs,
            averageTimeMs = updatedHistory.average().toLong(),
            history = updatedHistory,
            roundCount = minOf(roundCount + 1, totalRounds),
            rating = reactionTimeMs.toRating(),
        )
    }

    private fun Long.toRating(): ReactionRating = when {
        this < 200 -> ReactionRating.Lightning
        this in 200..250 -> ReactionRating.Fast
        this in 251..350 -> ReactionRating.Average
        else -> ReactionRating.Slow
    }
}
