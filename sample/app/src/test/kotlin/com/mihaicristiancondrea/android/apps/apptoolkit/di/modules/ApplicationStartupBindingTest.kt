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

package com.mihaicristiancondrea.android.apps.apptoolkit.di.modules

import android.app.Application
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.di.models.AppToolkitHostBuildConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.contracts.ApplicationStartup
import org.junit.jupiter.api.Test
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.assertSame

/** Resolves the startup contract without initializing an Android SDK on the JVM. */
class ApplicationStartupBindingTest {
    @Test
    fun `a host can replace the default application startup`() {
        val config = AppToolkitHostBuildConfig(
            applicationId = "com.mihaicristiancondrea.android.apps.apptoolkit",
            isDebugBuild = true,
            versionName = "1.0.0",
            versionCode = 1L,
            githubToken = "",
            faqProductId = "app-toolkit",
        )
        val startup = ApplicationStartup { _: Application -> }
        val graph = koinApplication(createEagerInstances = false) {
            modules(modules = sampleToolkitModules(hostBuildConfig = config))
            modules(module { single<ApplicationStartup> { startup } })
        }
        try {
            assertSame(startup, graph.koin.get<ApplicationStartup>())
        } finally {
            graph.close()
        }
    }
}
