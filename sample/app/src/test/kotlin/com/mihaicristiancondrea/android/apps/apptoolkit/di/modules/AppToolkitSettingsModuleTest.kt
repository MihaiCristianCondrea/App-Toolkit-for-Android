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
import android.app.Application
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.DeviceInfoRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.ClipboardRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.di.aboutDeviceReportQualifier
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.ui.models.AboutDeviceReport
import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.MeasureScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.PlayScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.QuickToolsScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.settings.data.local.AppSettingsLocalDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.di.models.AppToolkitHostBuildConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.LegalLinks
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.ui.models.StartupDestinations
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.local.SettingsLocalDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.data.models.StartupPermissions
import io.mockk.every
import io.mockk.mockk
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.Koin
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertSame

/** Resolves the feature-owned settings providers from the app's Toolkit composition. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], application = Application::class)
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
     * to build them, which is the thing under test. They are resolved one by one, so no Android SDK
     * integration starts.
     */
    private fun koin(): Koin {
        val context = mockk<Context>(relaxed = true)
        every { context.applicationContext } returns context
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
        val koin = koin()
        try {
            assertIs<AppSettingsLocalDataSource>(koin.get<SettingsLocalDataSource>())
            assertIs<DeviceInfoRepository>(koin.get<DeviceInfoRepository>())
            assertIs<ClipboardRepository>(koin.get<ClipboardRepository>())
            assertEquals(
                listOf(Manifest.permission.POST_NOTIFICATIONS),
                koin.get<StartupPermissions>().permissions,
            )
            assertEquals(LegalLinks(), koin.get<LegalLinks>())
            assertEquals(
                listOf(QuickToolsScreen.ROUTE_ID, MeasureScreen.ROUTE_ID, PlayScreen.ROUTE_ID),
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
    @Test
    fun `host overrides replace the default device info and clipboard bindings`() {
        val deviceInfo = mockk<DeviceInfoRepository>()
        val clipboard = mockk<ClipboardRepository>()
        val formatter: (AboutDeviceReport) -> String = { "Host report" }
        val app = koinApplication(createEagerInstances = false) {
            modules(modules = sampleToolkitModules(hostBuildConfig = hostBuildConfig))
            modules(module {
                single<DeviceInfoRepository> { deviceInfo }
                single<ClipboardRepository> { clipboard }
                single<(AboutDeviceReport) -> String>(qualifier = aboutDeviceReportQualifier) { formatter }
            })
        }
        try {
            assertSame(deviceInfo, app.koin.get<DeviceInfoRepository>())
            assertSame(clipboard, app.koin.get<ClipboardRepository>())
            assertSame(formatter, app.koin.get<(AboutDeviceReport) -> String>(qualifier = aboutDeviceReportQualifier))
        } finally {
            app.close()
        }
    }
}
