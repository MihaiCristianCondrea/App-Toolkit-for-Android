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

import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.repositories.InAppUpdateRepository
import org.junit.jupiter.api.Test
import org.koin.core.module.Module
import org.koin.dsl.koinApplication
import kotlin.test.assertNotSame
import kotlin.test.assertSame

class UpdateModuleTest {
    @Test
    fun `module property isolates repositories per host graph`() {
        assertIsolatedGraphs { updateModule }
    }

    @Suppress("DEPRECATION")
    @Test
    fun `legacy module function isolates repositories per host graph`() {
        assertIsolatedGraphs { updateModule() }
    }

    private fun assertIsolatedGraphs(createModule: () -> Module) {
        val first = koinApplication { modules(createModule()) }
        try {
            val repository = first.koin.get<InAppUpdateRepository>()
            val second = koinApplication { modules(createModule()) }
            try {
                assertNotSame(repository, second.koin.get<InAppUpdateRepository>())
            } finally {
                second.close()
            }
            assertSame(repository, first.koin.get<InAppUpdateRepository>())
        } finally {
            first.close()
        }
    }
}
