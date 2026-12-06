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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.di

import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.remote.DefaultInAppUpdateRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.remote.InAppUpdateRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.repositories.DefaultInAppUpdateRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.repositories.InAppUpdateRepository
import org.junit.jupiter.api.Test
import org.koin.dsl.koinApplication
import kotlin.test.assertIs
import kotlin.test.assertNotSame
import kotlin.test.assertSame

class UpdateModuleTest {

    @Test
    fun `module property isolates remote data sources and repositories per host graph`() {
        val first = koinApplication { modules(updateModule) }
        try {
            val remote = first.koin.get<InAppUpdateRemoteDataSource>()
            val repository = first.koin.get<InAppUpdateRepository>()
            assertIs<DefaultInAppUpdateRemoteDataSource>(remote)
            assertIs<DefaultInAppUpdateRepository>(repository)

            val second = koinApplication { modules(updateModule) }
            try {
                assertNotSame(remote, second.koin.get<InAppUpdateRemoteDataSource>())
                assertNotSame(repository, second.koin.get<InAppUpdateRepository>())
            } finally {
                second.close()
            }

            assertSame(remote, first.koin.get<InAppUpdateRemoteDataSource>())
            assertSame(repository, first.koin.get<InAppUpdateRepository>())
        } finally {
            first.close()
        }
    }
}
