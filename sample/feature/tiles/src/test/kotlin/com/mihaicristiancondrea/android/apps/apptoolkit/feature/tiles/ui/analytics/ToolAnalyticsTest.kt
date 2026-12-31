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

import androidx.lifecycle.SavedStateHandle
import com.mihaicristiancondrea.android.apps.apptoolkit.core.telemetry.data.validators.AppGa4ContractValidator
import com.mihaicristiancondrea.android.apps.apptoolkit.core.telemetry.ui.analytics.AppScreenTracking
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.DefaultMorseRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.FakeSensorRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.FakeTorchRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.MorseRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants.ToolUsageConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.CoinFlipToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.contracts.CoinFlipToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.compass.CompassToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.compass.contracts.CompassToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.DiceRollToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.contracts.DiceRollToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.MorseToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.contracts.MorseToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.states.MorseInputError
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest.ReactionTestToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest.contracts.ReactionTestToolEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.TestDispatchers
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.UnconfinedDispatcherExtension
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ToolAnalyticsTest {

    companion object {
        @JvmField
        @RegisterExtension
        val dispatcherExtension = UnconfinedDispatcherExtension()
    }

    private val telemetryRepository = FakeTelemetryRepository()

    private fun toolUses(): List<String> = telemetryRepository.loggedEvents
        .filter { it.name == ToolGa4Contract.EventName.TOOL_USED }
        .map { (it.params.getValue(ToolGa4Contract.Param.TOOL_ID) as AnalyticsValue.Str).value }

    private fun startedActions(viewModelName: String): List<String> = telemetryRepository.startedOperations()
        .filter { it.viewModel == viewModelName }
        .map { it.action }

    private fun morseRepository(): MorseRepository = DefaultMorseRepository(
        torchRepository = FakeTorchRepository(),
        dispatchers = TestDispatchers(dispatcherExtension.testDispatcher),
    )

    @Test
    fun `a tool is reported used once per opening, however often it is used`() {
        val viewModel = CoinFlipToolViewModel(telemetryRepository = telemetryRepository, savedStateHandle = SavedStateHandle())

        repeat(times = 5) { viewModel.onEvent(CoinFlipToolEvent.Flip) }

        assertEquals(listOf(ToolkitTileIds.COIN_FLIP), toolUses())
    }

    @Test
    fun `reopening a tool reports its use again`() {
        val viewModel = DiceRollToolViewModel(telemetryRepository = telemetryRepository, savedStateHandle = SavedStateHandle())

        viewModel.onEvent(DiceRollToolEvent.Roll)
        viewModel.onEvent(DiceRollToolEvent.Dismiss)
        viewModel.onEvent(DiceRollToolEvent.Roll)

        assertEquals(listOf(ToolkitTileIds.DICE_ROLL, ToolkitTileIds.DICE_ROLL), toolUses())
    }

    @Test
    fun `opening a tool without using it reports nothing`() {
        val viewModel = CoinFlipToolViewModel(telemetryRepository = telemetryRepository, savedStateHandle = SavedStateHandle())

        viewModel.onEvent(CoinFlipToolEvent.Dismiss)

        assertTrue(telemetryRepository.loggedEvents.isEmpty())
    }

    @Test
    fun `each flip is a breadcrumb of the tiles screen, not an analytics event`() {
        val viewModel = CoinFlipToolViewModel(telemetryRepository = telemetryRepository, savedStateHandle = SavedStateHandle())

        viewModel.onEvent(CoinFlipToolEvent.Flip)
        viewModel.onEvent(CoinFlipToolEvent.Flip)

        assertEquals(listOf("flipCoin", "flipCoin"), startedActions(viewModelName = "CoinFlipToolViewModel"))
        val start: FakeTelemetryRepository.LoggedOperation = telemetryRepository.startedOperations().first()
        assertEquals(AppScreenTracking.Screens.QUICK_TOOLS.name, start.attributes["screen"])
    }

    @Test
    fun `a Morse message that cannot be sent is not use`() {
        val viewModel = MorseToolViewModel(repository = morseRepository(), telemetryRepository = telemetryRepository, savedStateHandle = SavedStateHandle())

        viewModel.onEvent(MorseToolEvent.InputChanged(input = "   "))
        viewModel.onEvent(MorseToolEvent.Toggle)
        assertEquals(MorseInputError.Empty, viewModel.state.value.inputError)
        assertTrue(toolUses().isEmpty())

        viewModel.onEvent(MorseToolEvent.InputChanged(input = "HELLO"))
        viewModel.onEvent(MorseToolEvent.Toggle)
        assertEquals(listOf(ToolkitTileIds.MORSE), toolUses())
        assertTrue(viewModel.state.value.playback.isActive)

        viewModel.onEvent(MorseToolEvent.Dismiss)
        assertEquals(listOf("observePlayback", "startMorse", "stopMorse"), startedActions("MorseToolViewModel"))
    }

    @Test
    fun `starting SOS is a use of SOS, and stopping it is not another use`() {
        val viewModel = MorseToolViewModel(repository = morseRepository(), telemetryRepository = telemetryRepository, savedStateHandle = SavedStateHandle())

        viewModel.onEvent(MorseToolEvent.Toggle)
        assertTrue(viewModel.state.value.playback.isActive)
        viewModel.onEvent(MorseToolEvent.Toggle)

        assertFalse(viewModel.state.value.playback.isActive)
        assertEquals(listOf(ToolkitTileIds.SOS), toolUses())
    }

    /** The test dispatcher outlives this test: leave no playback looping on it. */
    @Test
    fun `a message is a use of SOS when it spells SOS, and of Morse otherwise`() {
        val viewModel = MorseToolViewModel(repository = morseRepository(), telemetryRepository = telemetryRepository, savedStateHandle = SavedStateHandle())

        viewModel.onEvent(MorseToolEvent.InputChanged(input = "Send SOS"))
        viewModel.onEvent(MorseToolEvent.Toggle)
        viewModel.onEvent(MorseToolEvent.Dismiss)
        viewModel.onEvent(MorseToolEvent.InputChanged(input = "s.o.s."))
        viewModel.onEvent(MorseToolEvent.Toggle)
        viewModel.onEvent(MorseToolEvent.Dismiss)

        assertEquals(listOf(ToolkitTileIds.MORSE, ToolkitTileIds.SOS), toolUses())
    }

    @Test
    fun `a finished reaction round is posted as its score`() {
        var now = 1_000L
        val viewModel = ReactionTestToolViewModel(
            telemetryRepository = telemetryRepository,
            timeProvider = { now },
            signalDelayMs = { 100L },
        )

        viewModel.onEvent(ReactionTestToolEvent.Start)
        dispatcherExtension.testDispatcher.scheduler.advanceUntilIdle()
        now += 215L
        viewModel.onEvent(ReactionTestToolEvent.Tap)

        val score = telemetryRepository.loggedEvents
            .single { it.name == ToolGa4Contract.EventName.POST_SCORE }
        assertEquals(AnalyticsValue.LongVal(215L), score.params[ToolGa4Contract.Param.SCORE])
        assertEquals(
            AnalyticsValue.Str(ToolkitTileIds.REACTION_TEST),
            score.params[ToolGa4Contract.Param.CHARACTER],
        )
        assertEquals(listOf(ToolkitTileIds.REACTION_TEST), toolUses())
    }

    @Test
    fun `a watched tool counts as used only once it has stayed open`() {
        val sensors = FakeSensorRepository()
        val scheduler = dispatcherExtension.testDispatcher.scheduler

        val glance = CompassToolViewModel(repository = sensors, telemetryRepository = telemetryRepository)
        glance.onEvent(CompassToolEvent.Open)
        scheduler.advanceTimeBy(ToolUsageConstants.WATCHED_USE_DELAY.inWholeMilliseconds - 1)
        glance.onEvent(CompassToolEvent.Dismiss)
        scheduler.advanceUntilIdle()
        assertTrue(toolUses().isEmpty())

        glance.onEvent(CompassToolEvent.Open)
        scheduler.advanceTimeBy(ToolUsageConstants.WATCHED_USE_DELAY.inWholeMilliseconds + 1)
        assertEquals(listOf(ToolkitTileIds.COMPASS), toolUses())
    }

    @Test
    fun `every tool event satisfies the app GA4 contract`() {
        CoinFlipToolViewModel(telemetryRepository = telemetryRepository, savedStateHandle = SavedStateHandle()).onEvent(CoinFlipToolEvent.Flip)
        var now = 0L
        ReactionTestToolViewModel(
            telemetryRepository = telemetryRepository,
            timeProvider = { now },
            signalDelayMs = { 1L },
        ).apply {
            onEvent(ReactionTestToolEvent.Start)
            dispatcherExtension.testDispatcher.scheduler.advanceUntilIdle()
            now += 300L
            onEvent(ReactionTestToolEvent.Tap)
        }

        assertTrue(telemetryRepository.loggedEvents.isNotEmpty())
        telemetryRepository.loggedEvents.forEach { it.assertSatisfiesContract() }
    }

    private fun AnalyticsEvent.assertSatisfiesContract() {
        assertTrue(AppGa4ContractValidator.isValidEventName(name), name)
        assertEquals(emptySet(), ToolGa4ContractValidator.missingRequiredParams(name, params.keys))
        assertEquals(emptySet(), AppGa4ContractValidator.forbiddenParams(params.keys))
    }
}
