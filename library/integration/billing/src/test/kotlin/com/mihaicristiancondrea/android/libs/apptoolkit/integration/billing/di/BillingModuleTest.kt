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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.di

import android.content.Context
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.DiagnosticsReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.remote.BillingRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.remote.DefaultBillingRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.repositories.BillingRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.repositories.DefaultBillingRepository
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.koin.android.ext.koin.androidContext
import org.koin.core.KoinApplication
import org.koin.core.module.Module
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotSame
import kotlin.test.assertSame

/**
 * Verifies that [billingModule] owns one Billing data source and client per Koin graph and closes
 * them with the graph.
 *
 * The module builds its remote data source with the default client factory, so the Play Billing
 * builder entry point is stubbed to count and fake the clients it creates.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class BillingModuleTest {

    private val clients: MutableList<BillingClient> = mutableListOf()
    private val stateListeners: MutableList<BillingClientStateListener> = mutableListOf()

    @BeforeEach
    fun stubBillingClientBuilder() {
        val builder: BillingClient.Builder = mockk()
        every { builder.setListener(any()) } returns builder
        every { builder.enablePendingPurchases(any<PendingPurchasesParams>()) } returns builder
        every { builder.enableAutoServiceReconnection() } returns builder
        every { builder.build() } answers {
            val client: BillingClient = mockk(relaxed = true)
            every { client.isReady } returns true
            every { client.startConnection(any()) } answers {
                stateListeners += firstArg<BillingClientStateListener>()
            }
            justRun { client.endConnection() }
            clients += client
            client
        }
        mockkStatic(BillingClient::class)
        every { BillingClient.newBuilder(any()) } returns builder
    }

    @AfterEach
    fun unstubBillingClientBuilder() {
        unmockkStatic(BillingClient::class)
    }

    @Test
    fun `resolving BillingRepository twice shares one instance and creates one client per graph`() {
        val first = createGraph()
        val second = createGraph()
        try {
            val firstRepository = first.koin.get<BillingRepository>()
            val firstDataSource = first.koin.get<BillingRemoteDataSource>()
            assertIs<DefaultBillingRepository>(firstRepository)
            assertIs<DefaultBillingRemoteDataSource>(firstDataSource)
            assertSame(firstRepository, first.koin.get<BillingRepository>())
            assertSame(firstRepository, first.koin.get<DefaultBillingRepository>())
            assertSame(firstDataSource, first.koin.get<BillingRemoteDataSource>())
            verify(exactly = 1) { BillingClient.newBuilder(any()) }
            assertEquals(1, clients.size)

            val secondRepository = second.koin.get<BillingRepository>()
            assertNotSame(firstRepository, secondRepository)
            verify(exactly = 2) { BillingClient.newBuilder(any()) }
            assertEquals(2, clients.size)
        } finally {
            first.close()
            second.close()
        }
    }

    /**
     * While the scope is alive a successful setup starts recovering past purchases.
     *
     * A cancelled scope launches nothing, so a late setup callback queries nothing more.
     */
    @Test
    fun `closing the graph ends the client connection and cancels the repository scope`() {
        val graph = createGraph()
        graph.koin.get<BillingRepository>()
        val client = clients.single()
        val listener = stateListeners.single()
        val setupOk = BillingResult.newBuilder()
            .setResponseCode(BillingClient.BillingResponseCode.OK)
            .build()

        listener.onBillingSetupFinished(setupOk)
        verify(exactly = 1) { client.queryPurchasesAsync(any(), any()) }
        verify(exactly = 0) { client.endConnection() }

        graph.close()

        verify(exactly = 1) { client.endConnection() }
        listener.onBillingSetupFinished(setupOk)
        verify(exactly = 1) { client.queryPurchasesAsync(any(), any()) }
    }

    @Test
    fun `a host BillingRepository loaded after billingModule wins and no default client is created`() {
        val hostRepository: BillingRepository = mockk()
        val graph = createGraph(
            hostModules = listOf(
                module { single<BillingRepository> { hostRepository } },
            ),
        )
        try {
            assertSame(hostRepository, graph.koin.get<BillingRepository>())
        } finally {
            graph.close()
        }

        verify(exactly = 0) { BillingClient.newBuilder(any()) }
        assertEquals(0, clients.size)
    }

    private fun createGraph(hostModules: List<Module> = emptyList()): KoinApplication {
        val context: Context = mockk(relaxed = true)
        every { context.applicationContext } returns context
        val dispatcher: CoroutineDispatcher = UnconfinedTestDispatcher()
        val dispatchers = object : DispatcherProvider {
            override val io: CoroutineDispatcher = dispatcher
            override val default: CoroutineDispatcher = dispatcher
            override val main: CoroutineDispatcher = dispatcher
            override val unconfined: CoroutineDispatcher = dispatcher
        }
        return koinApplication {
            androidContext(context)
            modules(
                module {
                    single<DispatcherProvider> { dispatchers }
                    single<DiagnosticsReporter> { mockk(relaxed = true) }
                },
                billingModule,
            )
            modules(hostModules)
        }
    }
}
