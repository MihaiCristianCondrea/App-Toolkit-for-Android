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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.services

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.Bundle
import android.os.DeadObjectException
import android.os.Parcel
import android.service.quicksettings.TileService
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.preferences.FakeToolkitTilesPreferencesDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.quicksettings.AndroidQuickSettingsTilesLocalDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.DefaultToolkitTilesRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.FakeTorchRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.ToolkitTilesRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.services.constants.TileServiceRequests
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.DiagnosticsReporter
import java.util.concurrent.Executors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.Robolectric
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowService
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], shadows = [TrackedTileServiceTest.TestShadowTileService::class])
class TrackedTileServiceTest {

    private val mainDispatcher = UnconfinedTestDispatcher()
    private val recordedErrors = mutableListOf<Pair<Throwable, Map<String, String>>>()
    private val diagnostics = object : DiagnosticsReporter {
        override fun logBreadcrumb(message: String, attributes: Map<String, String>) = Unit

        override fun recordNonFatal(throwable: Throwable, attributes: Map<String, String>) {
            recordedErrors += throwable to attributes
        }

        override fun reportViewModelError(
            viewModelName: String,
            action: String,
            throwable: Throwable,
            extraKeys: Map<String, String>,
        ) = Unit
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(mainDispatcher)
        stopKoin()
    }

    @After
    fun tearDown() {
        stopKoin()
        Dispatchers.resetMain()
    }

    @Test
    fun reportsRecoverableFlowFailureWithoutCrashingService() {
        val repository = FakeRepository()
        startTestKoin(repository)
        val service = Robolectric.buildService(TestTrackedTileService::class.java).create().get()

        val failure = StorageException(reason = StorageException.Reason.FAILED, cause = RuntimeException("disk"))
        service.startRendering(
            flow = flow<Int> { throw failure },
            action = "renderTest",
            render = {},
        )

        assertEquals(1, recordedErrors.size)
        assertSame(failure, recordedErrors.single().first)
        assertEquals(
            mapOf("action" to "renderTest", "service" to "TestTrackedTileService"),
            recordedErrors.single().second,
        )
        service.onDestroy()
    }

    @Test
    fun preservesCancellationExceptionDuringFlowCollectionAndStopListening() {
        val repository = FakeRepository()
        startTestKoin(repository)
        val service = Robolectric.buildService(TestTrackedTileService::class.java).create().get()
        val live = MutableSharedFlow<Int>(extraBufferCapacity = 1)
        val rendered = mutableListOf<Int>()

        service.startRendering(flow = live, action = "renderLive", render = rendered::add)
        live.tryEmit(1)
        service.onStopListening()
        live.tryEmit(2)

        service.startRendering(
            flow = flow<Int> { throw CancellationException("upstream cancelled") },
            action = "renderCancelled",
            render = rendered::add,
        )

        assertEquals(listOf(1), rendered)
        assertTrue(recordedErrors.isEmpty())
        service.onDestroy()
    }

    @Test
    fun membershipRemovalPersistsInOrderAcrossImmediateServiceDestroy() = runTest {
        val io = Executors.newSingleThreadExecutor { Thread(it, "tile-teardown-io") }.asCoroutineDispatcher()
        try {
            val dispatchers = object : DispatcherProvider {
                override val main = mainDispatcher
                override val io = io
                override val default = mainDispatcher
                override val unconfined = mainDispatcher
            }
            val context: Context = ApplicationProvider.getApplicationContext()
            val dataSource = AndroidQuickSettingsTilesLocalDataSource(
                context = context,
                tileRequests = TileServiceRequests.ALL,
                dispatchers = dispatchers,
            )
            val repository = DefaultToolkitTilesRepository(
                torchRepository = FakeTorchRepository(),
                preferencesDataSource = FakeToolkitTilesPreferencesDataSource(),
                quickSettingsDataSource = dataSource,
            )
            startTestKoin(repository)

            val service = Robolectric.buildService(TestTrackedTileService::class.java).create().get()
            val component = ComponentName(service, TestTrackedTileService::class.java).flattenToString()

            service.onTileAdded()
            service.onStartListening()
            assertTrue(component in dataSource.activeTileComponents())

            service.onTileRemoved()
            service.onDestroy()

            assertFalse(component in dataSource.activeTileComponents())
        } finally {
            io.close()
        }
    }

    @Test
    fun registryIsImmutableSingleInstanceWithAllFourTileServices() {
        assertSame(TileServiceRequests.ALL, TileServiceRequests.ALL)
        assertEquals(
            setOf(
                ToolkitTileIds.COIN_FLIP,
                ToolkitTileIds.COUNTER,
                ToolkitTileIds.DICE_ROLL,
                ToolkitTileIds.FLASH_DIMMER,
            ),
            TileServiceRequests.ALL.keys,
        )
        TileServiceRequests.ALL.values.forEach { request ->
            assertTrue(TileService::class.java.isAssignableFrom(request.serviceClass))
        }
    }

    /** Android's `TileService.onBind` turns a system bar that has gone into a crash of the app. */
    @Test
    fun staysUnboundWhenTheSystemBarHasGone() {
        startTestKoin(FakeRepository())
        val goneSystemBar = object : Binder() {
            override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean = throw DeadObjectException()
        }
        val intent = Intent().putExtras(Bundle().apply { putBinder("service", goneSystemBar) })

        assertNull(Robolectric.buildService(TestTrackedTileService::class.java).create().get().onBind(intent))
    }

    private fun startTestKoin(repository: ToolkitTilesRepository) {
        startKoin {
            modules(
                module {
                    single<ToolkitTilesRepository> { repository }
                    single<DiagnosticsReporter> { diagnostics }
                },
            )
        }
    }

    private class FakeRepository : ToolkitTilesRepository {
        override fun tileCategories() = kotlinx.coroutines.flow.emptyFlow<kotlinx.collections.immutable.ImmutableList<com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileCategoryData>>()
        override fun refreshTileCategories() = Unit
        override fun recordTileMembership(componentName: String, added: Boolean) = Unit
        override suspend fun requestAddTile(requestKey: String) =
            com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TileRequestResult.Unsupported
        override val expandedCategoryIds = kotlinx.coroutines.flow.emptyFlow<Set<String>>()
        override suspend fun saveExpandedCategoryIds(categoryIds: Set<String>) = Unit
        override suspend fun currentTileCategories() = kotlinx.collections.immutable.persistentListOf<com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileCategoryData>()
    }

    @Implements(TileService::class)
    class TestShadowTileService : ShadowService()

    class TestTrackedTileService : TrackedTileService() {
        fun <T> startRendering(flow: Flow<T>, action: String, render: (T) -> Unit) {
            renderWhileListening(flow = flow, action = action, render = render)
        }
    }
}
