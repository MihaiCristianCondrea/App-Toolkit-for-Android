/*
 * Copyright (C) 2026 Mihai-Cristian Condrea
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.changelog.data.repositories

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.NetworkException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.changelog.data.models.ChangelogRelease
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.changelog.data.remote.ChangelogRemoteDataSource
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.TestDispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.net.UnknownHostException
import kotlin.test.assertEquals
import kotlin.test.assertIs

class DefaultChangelogRepositoryTest {

    @Test
    fun `public package changelog is the primary source and maps releases`() = runTest {
        val requestedPaths = mutableListOf<String>()
        val repository = createRepository(
            engine = MockEngine { request ->
                requestedPaths += request.url.encodedPath
                respond(content = "# 2.0.0\n- Worker", status = HttpStatusCode.OK)
            },
        )

        val releases = repository.getChangelog(
            packageName = "com.example.app",
            currentVersion = "2.0.0",
        )

        assertEquals(
            listOf(
                ChangelogRelease(
                    heading = "2.0.0",
                    sections = listOf("- Worker"),
                    isCurrent = true,
                ),
            ),
            releases,
        )
        assertEquals(listOf("/api/v1/apps/com.example.app/changelog.md"), requestedPaths)
    }

    @Test
    fun `not found package uses the legacy changelog`() = runTest {
        val requestedPaths = mutableListOf<String>()
        val repository = createRepository(
            engine = MockEngine { request ->
                requestedPaths += request.url.encodedPath
                if (request.url.host == "legacy.example") {
                    respond(content = "# Legacy", status = HttpStatusCode.OK)
                } else {
                    respond(content = "{}", status = HttpStatusCode.NotFound)
                }
            },
        )

        val releases = repository.getChangelog(packageName = "com.example.missing")

        assertEquals(
            listOf(
                ChangelogRelease(
                    heading = "",
                    sections = listOf("# Legacy"),
                    isCurrent = false,
                ),
            ),
            releases,
        )
        assertEquals(
            listOf(
                "/api/v1/apps/com.example.missing/changelog.md",
                "/changelog.md",
            ),
            requestedPaths,
        )
    }

    @Test
    fun `blank package uses the legacy changelog directly`() = runTest {
        val requestedHosts = mutableListOf<String>()
        val repository = createRepository(
            engine = MockEngine { request ->
                requestedHosts += request.url.host
                respond(content = "# Legacy", status = HttpStatusCode.OK)
            },
        )

        val releases = repository.getChangelog(packageName = " ")

        assertEquals(
            listOf(
                ChangelogRelease(
                    heading = "",
                    sections = listOf("# Legacy"),
                    isCurrent = false,
                ),
            ),
            releases,
        )
        assertEquals(listOf("legacy.example"), requestedHosts)
    }

    @Test
    fun `server failure is thrown without invoking the legacy fallback`() = runTest {
        var requestCount = 0
        val repository = createRepository(
            engine = MockEngine {
                requestCount++
                respond(content = "unavailable", status = HttpStatusCode.ServiceUnavailable)
            },
        )

        val failure = runCatching { repository.getChangelog("com.example.app") }.exceptionOrNull()

        assertEquals(NetworkException.Reason.SERVER, assertIs<NetworkException>(failure).reason)
        assertEquals(1, requestCount)
    }

    @Test
    fun `a failed legacy fallback is thrown`() = runTest {
        val repository = createRepository(
            engine = MockEngine { request ->
                if (request.url.host == "legacy.example") {
                    respond(content = "gone", status = HttpStatusCode.Gone)
                } else {
                    respond(content = "{}", status = HttpStatusCode.NotFound)
                }
            },
        )

        val failure =
            runCatching { repository.getChangelog("com.example.missing") }.exceptionOrNull()

        assertEquals(NetworkException.Reason.CLIENT, assertIs<NetworkException>(failure).reason)
    }

    @Test
    fun `a transport failure is thrown translated`() = runTest {
        val repository = createRepository(engine = MockEngine { throw UnknownHostException() })

        val failure = runCatching { repository.getChangelog("com.example.app") }.exceptionOrNull()

        assertEquals(
            NetworkException.Reason.NO_INTERNET,
            assertIs<NetworkException>(failure).reason
        )
    }

    private fun TestScope.createRepository(engine: MockEngine): DefaultChangelogRepository =
        DefaultChangelogRepository(
            remoteDataSource = ChangelogRemoteDataSource(
                client = HttpClient(engine),
                diagnostics = FakeTelemetryRepository(),
            ),
            apiBaseUrl = "https://metadata.example",
            legacyChangelogUrl = "https://legacy.example/changelog.md",
            diagnostics = FakeTelemetryRepository(),
            dispatchers = TestDispatchers(StandardTestDispatcher(testScheduler)),
        )
}
