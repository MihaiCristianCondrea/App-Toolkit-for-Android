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

package com.mihaicristiancondrea.android.libs.apptoolkit.di

import android.app.Application
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.di.models.AppToolkitHostBuildConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.startup.ApplicationStartup
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.LegalLinks
import com.mihaicristiancondrea.android.libs.apptoolkit.di.modules.appToolkitFeatureModules
import com.mihaicristiancondrea.android.libs.apptoolkit.di.modules.appToolkitFoundationModules
import com.mihaicristiancondrea.android.libs.apptoolkit.di.modules.appToolkitModules
import org.junit.jupiter.api.Test
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertSame

/** Verifies default bindings and host overrides assembled by `:library:apptoolkit`. */
class AppToolkitModulesTest {

    private val hostBuildConfig = AppToolkitHostBuildConfig(
        applicationId = "com.example.host",
        isDebugBuild = true,
        versionName = "1.0.0",
        versionCode = 1L,
        githubToken = "",
        faqProductId = "example",
    )

    @Test
    fun `partial foundation and feature graph provides default legal links`() {
        val graph = koinApplication(createEagerInstances = false) {
            modules(
                appToolkitFoundationModules(hostBuildConfig = hostBuildConfig) +
                    appToolkitFeatureModules(hostBuildConfig = hostBuildConfig),
            )
        }
        try {
            assertEquals(LegalLinks(), graph.koin.get<LegalLinks>())
        } finally {
            graph.close()
        }
    }

    @Test
    fun `appToolkitModules binds default startup and lets host modules override it`() {
        val defaultGraph = koinApplication(createEagerInstances = false) {
            modules(
                appToolkitModules(
                    hostBuildConfig = hostBuildConfig,
                    installConsentCrashGuard = false,
                ),
            )
        }
        try {
            assertNotNull(defaultGraph.koin.get<ApplicationStartup>())
        } finally {
            defaultGraph.close()
        }

        val customStartup = ApplicationStartup { _: Application -> }
        val customLinks = LegalLinks(privacyPolicyUrl = "https://example.com/privacy")
        val overrideGraph = koinApplication(createEagerInstances = false) {
            modules(appToolkitModules(hostBuildConfig = hostBuildConfig))
            modules(
                module {
                    single<ApplicationStartup> { customStartup }
                    single { customLinks }
                },
            )
        }
        try {
            assertSame(customStartup, overrideGraph.koin.get<ApplicationStartup>())
            assertSame(customLinks, overrideGraph.koin.get<LegalLinks>())
        } finally {
            overrideGraph.close()
        }
    }
}
