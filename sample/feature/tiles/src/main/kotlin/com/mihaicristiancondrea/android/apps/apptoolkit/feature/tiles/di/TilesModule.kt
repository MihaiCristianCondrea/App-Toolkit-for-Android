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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.di

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.audio.AndroidBellAudioDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.audio.BellAudioDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.haptics.AndroidBreathingHapticsDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.haptics.BreathingHapticsDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.preferences.DefaultToolkitTilesPreferencesDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.preferences.ToolkitTilesPreferencesDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.quicksettings.AndroidQuickSettingsTilesLocalDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.quicksettings.QuickSettingsTilesLocalDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.sensors.AndroidBellShakeDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.sensors.BellShakeDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.torch.AndroidTorchDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.torch.TorchDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.BellRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.DefaultBellRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.DefaultBreathingRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.DefaultCounterRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.DefaultMorseRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.DefaultRulerRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.WaterEjectRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.usecases.ControlTorchUseCase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.usecases.CountDigitsUseCase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.usecases.ReadLevelUseCase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.usecases.SplitBillUseCase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.BreathingRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.CounterRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.DefaultToolkitTilesRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.DefaultTorchRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.MorseRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.RulerRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.AndroidSensorRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.SensorRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.SpeakerWaterEjectRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.ToolkitTilesRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.TorchRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.usecases.ConvertUnitUseCase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.services.constants.TileServiceRequests
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.bell.BellToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.protractor.ProtractorToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.billsplitter.BillSplitterToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.randomnumber.RandomNumberToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.breathing.BreathingToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.CoinFlipToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.compass.CompassToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.CounterToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.DiceRollToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.flashdimmer.FlashDimmerToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.LevelToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.MorseToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest.ReactionTestToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.RulerToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.ToolkitTilesViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.digitcounter.DigitCounterToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.unitconverter.UnitConverterToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolReviewReadiness
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.di.constants.DataStoreQualifiers
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

val tilesModule: Module = module {
    single { ToolReviewReadiness() }
    single<BellAudioDataSource> { AndroidBellAudioDataSource(context = androidContext(), dispatchers = get()) }
    single<BellShakeDataSource> { AndroidBellShakeDataSource(context = androidContext(), dispatchers = get()) }
    single<BellRepository> { DefaultBellRepository(audio = get(), sensors = get()) }
    viewModel { BellToolViewModel(repository = get(), telemetryRepository = get(), reviewReadiness = get()) }
    single<WaterEjectRepository> { SpeakerWaterEjectRepository(context = androidContext(), dispatchers = get()) }
    viewModel {
        com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.watereject.WaterEjectToolViewModel(
            repository = get(),
            telemetryRepository = get(),
            reviewReadiness = get(),
        )
    }
    viewModel {
        com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.wheel.WheelToolViewModel(
            telemetryRepository = get(),
            savedStateHandle = get(),
            reviewReadiness = get(),
        )
    }
    single<TorchDataSource> { AndroidTorchDataSource(context = androidContext()) }
    single<BreathingHapticsDataSource> {
        AndroidBreathingHapticsDataSource(context = androidContext())
    }
    single<QuickSettingsTilesLocalDataSource> {
        AndroidQuickSettingsTilesLocalDataSource(
            context = androidContext(),
            tileRequests = TileServiceRequests.ALL,
            dispatchers = get(),
        )
    }
    single<TorchRepository> { DefaultTorchRepository(dataSource = get(), dispatchers = get()) }
    single<ToolkitTilesPreferencesDataSource> {
        DefaultToolkitTilesPreferencesDataSource(
            dataStore = get(qualifier = named(DataStoreQualifiers.SETTINGS)),
        )
    }
    single<ToolkitTilesRepository> {
        DefaultToolkitTilesRepository(
            torchRepository = get(),
            preferencesDataSource = get(),
            quickSettingsDataSource = get(),
        )
    }
    single<MorseRepository> { DefaultMorseRepository(torchRepository = get(), dispatchers = get()) }
    single<SensorRepository> { AndroidSensorRepository(context = androidContext(), dispatchers = get()) }
    single<BreathingRepository> {
        DefaultBreathingRepository(
            hapticsDataSource = get(),
            dispatchers = get()
        )
    }
    single { SplitBillUseCase() }
    factory { ControlTorchUseCase(torch = get(), morse = get()) }
    viewModel {
        ProtractorToolViewModel(
            telemetryRepository = get(),
            savedStateHandle = get(),
            reviewReadiness = get(),
        )
    }
    viewModel {
        BillSplitterToolViewModel(
            splitBill = get(),
            telemetryRepository = get(),
            savedStateHandle = get(),
            reviewReadiness = get(),
        )
    }
    viewModel {
        RandomNumberToolViewModel(
            telemetryRepository = get(),
            savedStateHandle = get(),
            reviewReadiness = get(),
        )
    }
    single { ConvertUnitUseCase() }
    single { CountDigitsUseCase() }
    single { ReadLevelUseCase() }
    single<RulerRepository> { DefaultRulerRepository(preferences = get()) }
    viewModel {
        UnitConverterToolViewModel(
            convertUnit = get(),
            telemetryRepository = get(),
            savedStateHandle = get(),
            reviewReadiness = get(),
        )
    }
    viewModel {
        RulerToolViewModel(
            repository = get(),
            telemetryRepository = get(),
            savedStateHandle = get(),
            reviewReadiness = get(),
        )
    }
    single<CounterRepository> { DefaultCounterRepository(preferencesDataSource = get(), dispatchers = get()) }
    viewModel {
        ToolkitTilesViewModel(
            toolkitTilesRepository = get(),
            dispatchers = get(),
            telemetryRepository = get(),
        )
    }
    viewModel {
        CoinFlipToolViewModel(
            telemetryRepository = get(),
            savedStateHandle = get(),
            reviewReadiness = get(),
        )
    }
    viewModel {
        DiceRollToolViewModel(
            telemetryRepository = get(),
            savedStateHandle = get(),
            reviewReadiness = get(),
        )
    }
    viewModel {
        CounterToolViewModel(
            repository = get(),
            telemetryRepository = get(),
            reviewReadiness = get(),
        )
    }
    viewModel {
        DigitCounterToolViewModel(
            countDigits = get(),
            telemetryRepository = get(),
            savedStateHandle = get(),
            reviewReadiness = get(),
        )
    }
    viewModel {
        CompassToolViewModel(
            repository = get(),
            telemetryRepository = get(),
            reviewReadiness = get(),
        )
    }
    viewModel {
        LevelToolViewModel(
            repository = get(),
            readLevel = get(),
            telemetryRepository = get(),
            savedStateHandle = get(),
            reviewReadiness = get(),
        )
    }
    viewModel { BreathingToolViewModel(repository = get(), telemetryRepository = get(), reviewReadiness = get()) }
    viewModel {
        MorseToolViewModel(
            repository = get(),
            telemetryRepository = get(),
            savedStateHandle = get(),
            reviewReadiness = get(),
        )
    }
    viewModel {
        FlashDimmerToolViewModel(
            torchRepository = get(),
            controlTorch = get(),
            telemetryRepository = get(),
            reviewReadiness = get(),
        )
    }
    viewModel { ReactionTestToolViewModel(telemetryRepository = get(), reviewReadiness = get()) }
}
