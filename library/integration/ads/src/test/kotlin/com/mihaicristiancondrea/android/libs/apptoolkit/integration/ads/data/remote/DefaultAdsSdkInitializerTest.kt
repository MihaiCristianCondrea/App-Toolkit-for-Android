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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.remote

import android.util.Log
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.google.android.libraries.ads.mobile.sdk.initialization.OnAdapterInitializationCompleteListener
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.TestDispatchers
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultAdsSdkInitializerTest {

    private val validAppId = "ca-app-pub-1234567890123456~1234567890"
    private lateinit var diagnostics: FakeTelemetryRepository

    @BeforeEach
    fun setUp() {
        AdsSdkState.reset()
        diagnostics = FakeTelemetryRepository()
        mockkStatic(Log::class)
        every { Log.e(any(), any()) } returns 0
        every { Log.w(any(), any<String>(), any()) } returns 0
    }

    @AfterEach
    fun tearDown() {
        AdsSdkState.reset()
        unmockkStatic(Log::class)
    }

    @Test
    fun `valid app id initializes the SDK once and publishes readiness`() = runTest {
        var starts = 0
        var capturedConfig: InitializationConfig? = null
        val initializer = DefaultAdsSdkInitializer(
            context = mockk(relaxed = true),
            dispatchers = TestDispatchers(UnconfinedTestDispatcher(testScheduler)),
            adMobAppIdDataSource = { validAppId },
            diagnostics = diagnostics,
            startSdk = { _, config ->
                starts++
                capturedConfig = config
            },
        )

        assertFalse(initializer.isReady.value)
        assertFalse(AdsSdkState.isReady.value)

        val first = initializer.ensureInitialized()
        val second = initializer.ensureInitialized()

        assertTrue(first)
        assertTrue(second)
        assertEquals(1, starts)
        assertTrue(capturedConfig?.nativeAdDebuggerDisabled == true)
        assertTrue(initializer.isReady.value)
        assertTrue(AdsSdkState.isReady.value)
    }

    @Test
    fun `hosts can opt in to the native ad validator`() = runTest {
        var capturedConfig: InitializationConfig? = null
        val initializer = DefaultAdsSdkInitializer(
            context = mockk(relaxed = true),
            dispatchers = TestDispatchers(UnconfinedTestDispatcher(testScheduler)),
            adMobAppIdDataSource = { validAppId },
            diagnostics = diagnostics,
            startSdk = { _, config -> capturedConfig = config },
        )

        val initialized = initializer.ensureInitialized(disableNativeValidator = false)

        assertTrue(initialized)
        assertFalse(capturedConfig?.nativeAdDebuggerDisabled == true)
    }

    @Test
    fun `missing or malformed app id skips initialization and leaves readiness false`() = runTest {
        listOf(null, "", "   ", "invalid-app-id").forEach { rawId ->
            AdsSdkState.reset()
            val localDiagnostics = FakeTelemetryRepository()
            var starts = 0
            val initializer = DefaultAdsSdkInitializer(
                context = mockk(relaxed = true),
                dispatchers = TestDispatchers(UnconfinedTestDispatcher(testScheduler)),
                adMobAppIdDataSource = { rawId },
                diagnostics = localDiagnostics,
                startSdk = { _, _ -> starts++ },
            )

            val initialized = initializer.ensureInitialized()

            assertFalse(initialized)
            assertEquals(0, starts)
            assertFalse(initializer.isReady.value)
            assertFalse(AdsSdkState.isReady.value)
            assertEquals(1, localDiagnostics.breadcrumbs.size)
        }
    }

    @Test
    fun `concurrent initialization requests run SDK startup only once`() = runTest {
        val appIdGate = CompletableDeferred<String?>()
        var starts = 0
        val initializer = DefaultAdsSdkInitializer(
            context = mockk(relaxed = true),
            dispatchers = TestDispatchers(StandardTestDispatcher(testScheduler)),
            adMobAppIdDataSource = { appIdGate.await() },
            diagnostics = diagnostics,
            startSdk = { _, _ -> starts++ },
        )

        val first = async { initializer.ensureInitialized() }
        val second = async { initializer.ensureInitialized() }
        advanceUntilIdle()

        assertEquals(0, starts)
        appIdGate.complete(validAppId)
        val results = awaitAll(first, second)

        assertEquals(listOf(true, true), results)
        assertEquals(1, starts)
        assertTrue(AdsSdkState.isReady.value)
    }

    @Test
    fun `SDK startup runs on the injected io dispatcher`() = runTest {
        val ioDispatcher = StandardTestDispatcher(testScheduler)
        val dispatchers = object : DispatcherProvider {
            override val main: CoroutineDispatcher = UnconfinedTestDispatcher(testScheduler)
            override val io: CoroutineDispatcher = ioDispatcher
            override val default: CoroutineDispatcher = main
            override val unconfined: CoroutineDispatcher = main
        }
        var starts = 0
        val initializer = DefaultAdsSdkInitializer(
            context = mockk(relaxed = true),
            dispatchers = dispatchers,
            adMobAppIdDataSource = { validAppId },
            diagnostics = diagnostics,
            startSdk = { _, _ -> starts++ },
        )

        val deferred = async { initializer.ensureInitialized() }
        assertEquals(0, starts)
        assertFalse(AdsSdkState.isReady.value)

        advanceUntilIdle()

        assertTrue(deferred.await())
        assertEquals(1, starts)
        assertTrue(AdsSdkState.isReady.value)
    }

    @Test
    fun `SDK startup failure records non-fatal, keeps readiness false, and allows retry`() = runTest {
        var attempts = 0
        val initializer = DefaultAdsSdkInitializer(
            context = mockk(relaxed = true),
            dispatchers = TestDispatchers(UnconfinedTestDispatcher(testScheduler)),
            adMobAppIdDataSource = { validAppId },
            diagnostics = diagnostics,
            startSdk = { _, _ ->
                attempts++
                if (attempts == 1) throw IllegalStateException("SDK init failed")
            },
        )

        val first = initializer.ensureInitialized()

        assertFalse(first)
        assertFalse(initializer.isReady.value)
        assertFalse(AdsSdkState.isReady.value)
        assertEquals(1, diagnostics.nonFatals.size)

        val retry = initializer.ensureInitialized()

        assertTrue(retry)
        assertEquals(2, attempts)
        assertTrue(initializer.isReady.value)
        assertTrue(AdsSdkState.isReady.value)
    }

    @Test
    fun `cancellation propagates without recording a non-fatal and allows retry`() = runTest {
        var attempts = 0
        val initializer = DefaultAdsSdkInitializer(
            context = mockk(relaxed = true),
            dispatchers = TestDispatchers(UnconfinedTestDispatcher(testScheduler)),
            adMobAppIdDataSource = { validAppId },
            diagnostics = diagnostics,
            startSdk = { _, _ ->
                attempts++
                if (attempts == 1) throw CancellationException("cancelled")
            },
        )

        assertThrows(CancellationException::class.java) {
            kotlinx.coroutines.runBlocking { initializer.ensureInitialized() }
        }

        assertFalse(initializer.isReady.value)
        assertFalse(AdsSdkState.isReady.value)
        assertTrue(diagnostics.nonFatals.isEmpty())

        val retry = initializer.ensureInitialized()

        assertTrue(retry)
        assertEquals(2, attempts)
        assertTrue(AdsSdkState.isReady.value)
    }

    @Test
    fun `readiness stays false until MobileAds initialization listener completes`() = runTest {
        mockkObject(MobileAds)
        try {
            val listenerSlot = slot<OnAdapterInitializationCompleteListener>()
            every {
                MobileAds.initialize(any(), any(), capture(listenerSlot))
            } returns Unit

            val initializer = DefaultAdsSdkInitializer(
                context = mockk(relaxed = true),
                dispatchers = TestDispatchers(StandardTestDispatcher(testScheduler)),
                adMobAppIdDataSource = { validAppId },
                diagnostics = diagnostics,
            )

            val deferred = async { initializer.ensureInitialized() }
            advanceUntilIdle()

            assertTrue(listenerSlot.isCaptured)
            assertFalse(deferred.isCompleted)
            assertFalse(initializer.isReady.value)
            assertFalse(AdsSdkState.isReady.value)

            listenerSlot.captured.onAdapterInitializationComplete(mockk(relaxed = true))
            advanceUntilIdle()

            assertTrue(deferred.await())
            assertTrue(initializer.isReady.value)
            assertTrue(AdsSdkState.isReady.value)
        } finally {
            unmockkObject(MobileAds)
        }
    }

    @Test
    fun `recreated initializer instances share process-wide state and mutex without duplicate initialization`() =
        runTest {
            val completionGate = CompletableDeferred<Unit>()
            var starts = 0
            val dispatcher = StandardTestDispatcher(testScheduler)
            val firstInstance = DefaultAdsSdkInitializer(
                context = mockk(relaxed = true),
                dispatchers = TestDispatchers(dispatcher),
                adMobAppIdDataSource = { validAppId },
                diagnostics = diagnostics,
                startSdk = { _, _ ->
                    starts++
                    completionGate.await()
                },
            )
            val recreatedInstance = DefaultAdsSdkInitializer(
                context = mockk(relaxed = true),
                dispatchers = TestDispatchers(dispatcher),
                adMobAppIdDataSource = { validAppId },
                diagnostics = diagnostics,
                startSdk = { _, _ ->
                    starts++
                    completionGate.await()
                },
            )

            val firstCall = async { firstInstance.ensureInitialized() }
            val recreatedCall = async { recreatedInstance.ensureInitialized() }
            advanceUntilIdle()

            assertEquals(1, starts)
            assertFalse(AdsSdkState.isReady.value)

            completionGate.complete(Unit)
            val results = awaitAll(firstCall, recreatedCall)

            assertEquals(listOf(true, true), results)
            assertEquals(1, starts)
            assertTrue(firstInstance.isReady.value)
            assertTrue(recreatedInstance.isReady.value)

            val postRecreationCall = DefaultAdsSdkInitializer(
                context = mockk(relaxed = true),
                dispatchers = TestDispatchers(dispatcher),
                adMobAppIdDataSource = { validAppId },
                diagnostics = diagnostics,
                startSdk = { _, _ -> starts++ },
            ).ensureInitialized()

            assertTrue(postRecreationCall)
            assertEquals(1, starts)
        }
}
