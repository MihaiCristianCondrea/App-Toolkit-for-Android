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

import android.Manifest
import android.content.Context
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.NumbersScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.PlayScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.ToolkitTilesScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.settings.data.local.AppSettingsLocalDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.di.models.AppToolkitHostBuildConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.LegalLinks
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.data.local.AboutDeviceInfoDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.data.local.DefaultAboutDeviceInfoDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.ui.models.StartupDestinations
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.local.SettingsLocalDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.data.models.StartupPermissions
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Test
import org.koin.core.Koin
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertSame

/** Resolves the feature-owned settings providers from the app's Toolkit composition. */
class AppToolkitSettingsModuleTest {

    private val hostBuildConfig = AppToolkitHostBuildConfig(
        applicationId = "com.mihaicristiancondrea.android.apps.apptoolkit",
        isDebugBuild = true,
        versionName = "1.0.0",
        versionCode = 1L,
        githubToken = "",
        faqProductId = "app-toolkit",
    )

    /**
     * The graph as a host gets it, minus the Context that `androidContext()` supplies at runtime.
     *
     * The providers only reach for resources inside their methods, so a relaxed stand-in is enough
     * to build them, which is the thing under test.
     */
    private fun koin(): Koin {
        val context = mockk<Context>(relaxed = true)
        every { context.applicationContext } returns context
        // Resolve providers explicitly without starting eager Android SDK integrations in a JVM test.
        return koinApplication(createEagerInstances = false) {
            modules(module { single<Context> { context } })
            modules(sampleToolkitModules(hostBuildConfig = hostBuildConfig))
            modules(appModule)
        }.koin
    }

    /**
     * The toolkit settings interfaces the sample has to answer.
     *
     * If the toolkit adds a requirement, this list is where it gets acknowledged, a new extension
     * point every host must bind is worth being explicit about rather than meeting at runtime.
     */
    @Test
    fun `resolves every toolkit settings extension point`() {
        // `AboutDeviceInfoDataSource` resolves to the Toolkit default because the sample binds none.
        // Its `deviceInfo` output is not asserted, the getter reads `Build.SUPPORTED_ABIS`, which is
        // null off-device.
        val koin = koin()
        try {
            assertIs<AppSettingsLocalDataSource>(koin.get<SettingsLocalDataSource>())
            assertIs<DefaultAboutDeviceInfoDataSource>(koin.get<AboutDeviceInfoDataSource>())
            assertEquals(
                listOf(Manifest.permission.POST_NOTIFICATIONS),
                koin.get<StartupPermissions>().permissions,
            )
            assertEquals(LegalLinks(), koin.get<LegalLinks>())
            assertEquals(
                listOf(ToolkitTilesScreen.ROUTE_ID, NumbersScreen.ROUTE_ID, PlayScreen.ROUTE_ID),
                koin.get<StartupDestinations>().destinations.map { it.route },
            )
        } finally {
            koin.close()
        }
    }

    @Test
    fun `host legal links replace the toolkit default`() {
        val links = LegalLinks(privacyPolicyUrl = "https://example.com/privacy")
        val context = koinApplication(createEagerInstances = false) {
            modules(modules = sampleToolkitModules(hostBuildConfig = hostBuildConfig))
            modules(module { single { links } })
        }
        try {
            assertSame(links, context.koin.get<LegalLinks>())
        } finally {
            context.close()
        }
    }
}
