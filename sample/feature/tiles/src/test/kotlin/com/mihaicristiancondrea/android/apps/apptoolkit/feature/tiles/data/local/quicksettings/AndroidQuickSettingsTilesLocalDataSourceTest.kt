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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.quicksettings

import android.app.StatusBarManager
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TileRequestResult
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.services.constants.TileServiceRequests
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.TestDispatchers
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import java.util.function.Consumer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class AndroidQuickSettingsTilesLocalDataSourceTest {

    private val appContext: Context
        get() = ApplicationProvider.getApplicationContext()

    private fun contextWithStatusBarManager(manager: StatusBarManager?): Context =
        object : ContextWrapper(appContext) {
            override fun getSystemService(name: String): Any? =
                if (name == STATUS_BAR_SERVICE) manager else super.getSystemService(name)
        }

    @Test
    fun returnsUnsupportedBelowAndroid13() = runTest {
        val source = AndroidQuickSettingsTilesLocalDataSource(
            context = contextWithStatusBarManager(null),
            tileRequests = TileServiceRequests.ALL,
            dispatchers = TestDispatchers(StandardTestDispatcher(testScheduler)),
            sdkIntProvider = { Build.VERSION_CODES.S_V2 },
        )

        assertEquals(TileRequestResult.Unsupported, source.requestAddTile(ToolkitTileIds.COIN_FLIP))
    }

    @Test
    fun returnsUnavailableForUnknownRequestKey() = runTest {
        val source = AndroidQuickSettingsTilesLocalDataSource(
            context = contextWithStatusBarManager(null),
            tileRequests = TileServiceRequests.ALL,
            dispatchers = TestDispatchers(StandardTestDispatcher(testScheduler)),
            sdkIntProvider = { Build.VERSION_CODES.TIRAMISU },
        )

        assertEquals(TileRequestResult.Unavailable, source.requestAddTile("unknown_tile"))
    }

    @Test
    fun returnsFailedWhenStatusBarManagerIsMissingOrThrows() = runTest {
        val missingManagerSource = AndroidQuickSettingsTilesLocalDataSource(
            context = contextWithStatusBarManager(null),
            tileRequests = TileServiceRequests.ALL,
            dispatchers = TestDispatchers(StandardTestDispatcher(testScheduler)),
            sdkIntProvider = { Build.VERSION_CODES.TIRAMISU },
        )
        assertEquals(TileRequestResult.Failed, missingManagerSource.requestAddTile(ToolkitTileIds.COIN_FLIP))

        for (error in listOf(SecurityException("denied"), IllegalArgumentException("bad tile"))) {
            val statusBarManager = mockk<StatusBarManager>()
            every {
                statusBarManager.requestAddTileService(any(), any(), any(), any(), any())
            } throws error
            val source = AndroidQuickSettingsTilesLocalDataSource(
                context = contextWithStatusBarManager(statusBarManager),
                tileRequests = TileServiceRequests.ALL,
                dispatchers = TestDispatchers(StandardTestDispatcher(testScheduler)),
                sdkIntProvider = { Build.VERSION_CODES.TIRAMISU },
            )
            assertEquals(TileRequestResult.Failed, source.requestAddTile(ToolkitTileIds.COIN_FLIP))
        }
    }

    @Test
    fun mapsStatusBarResultCodesToTypedResults() {
        val component = "com.example/.CoinFlipTileService"

        assertEquals(
            TileRequestResult.Added(component),
            mapStatusBarResult(StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED, component),
        )
        assertEquals(
            TileRequestResult.AlreadyAdded(component),
            mapStatusBarResult(StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED, component),
        )
        assertEquals(
            TileRequestResult.Declined,
            mapStatusBarResult(StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED, component),
        )
        assertEquals(
            TileRequestResult.Failed,
            mapStatusBarResult(StatusBarManager.TILE_ADD_REQUEST_ERROR_APP_NOT_IN_FOREGROUND, component),
        )
    }

    @Test
    fun ignoresDuplicateSystemCallbacks() = runTest {
        val callbackSlot = slot<Consumer<Int>>()
        val statusBarManager = mockk<StatusBarManager>()
        every {
            statusBarManager.requestAddTileService(any(), any(), any(), any(), capture(callbackSlot))
        } answers {
            callbackSlot.captured.accept(StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED)
            callbackSlot.captured.accept(StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED)
        }
        val source = AndroidQuickSettingsTilesLocalDataSource(
            context = contextWithStatusBarManager(statusBarManager),
            tileRequests = TileServiceRequests.ALL,
            dispatchers = TestDispatchers(StandardTestDispatcher(testScheduler)),
            sdkIntProvider = { Build.VERSION_CODES.TIRAMISU },
        )

        val result = source.requestAddTile(ToolkitTileIds.COIN_FLIP)

        val added = assertIs<TileRequestResult.Added>(result)
        assertEquals(source.componentName(ToolkitTileIds.COIN_FLIP), added.componentName)
    }

    @Test
    fun ignoresLateCallbackAfterCancellation() = runTest {
        val callbackSlot = slot<Consumer<Int>>()
        val statusBarManager = mockk<StatusBarManager>()
        every {
            statusBarManager.requestAddTileService(any(), any(), any(), any(), capture(callbackSlot))
        } returns Unit

        val source = AndroidQuickSettingsTilesLocalDataSource(
            context = contextWithStatusBarManager(statusBarManager),
            tileRequests = TileServiceRequests.ALL,
            dispatchers = TestDispatchers(StandardTestDispatcher(testScheduler)),
            sdkIntProvider = { Build.VERSION_CODES.TIRAMISU },
        )

        val deferred = async { source.requestAddTile(ToolkitTileIds.COIN_FLIP) }
        advanceUntilIdle()
        deferred.cancelAndJoin()

        // Must not throw IllegalStateException when a late system callback arrives after cancel.
        callbackSlot.captured.accept(StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED)
    }
}
