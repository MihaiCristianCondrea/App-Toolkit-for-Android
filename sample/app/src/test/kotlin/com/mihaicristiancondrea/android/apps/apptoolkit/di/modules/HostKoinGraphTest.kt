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

import android.app.Activity
import android.app.Application
import android.content.ContentResolver
import android.content.Context
import androidx.compose.material3.ColorScheme
import androidx.lifecycle.SavedStateHandle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.BuildInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.di.models.AppToolkitHostBuildConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.DeveloperOptionsViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.data.repositories.ShellPreferencesRepository
import io.ktor.client.engine.HttpClientEngine
import org.junit.jupiter.api.Test
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.test.verify.definition
import org.koin.test.verify.injectedParameters
import org.koin.test.verify.verify
import org.koin.core.annotation.KoinExperimentalAPI

/**
 * Verifies the dependency graph the app actually starts with.
 */
@OptIn(KoinExperimentalAPI::class)
class HostKoinGraphTest {

    /** Android's own types. Koin gives each ViewModel its `SavedStateHandle`. */
    private val platformTypes = listOf(
        Context::class,
        Activity::class,
        Application::class,
        ContentResolver::class,
        SavedStateHandle::class,
    )
    private val builtByFactoryFunction = listOf(HttpClientEngine::class, ColorScheme::class)

    /** Values a screen passes with `parametersOf` when it asks Koin for its ViewModel. */
    private val screenParameters = injectedParameters(
        definition<DeveloperOptionsViewModel>(ShellPreferencesRepository::class),
    )

    /**
     * Config values whose binding builds them from plain values rather than from the graph:
     * `corePlatformModule` maps `BuildInfo` from the host build config.
     */
    private val configValues = injectedParameters(
        definition<BuildInfo>(String::class, Long::class, Boolean::class),
    )
    private val hostBuildConfig = AppToolkitHostBuildConfig(
        applicationId = "com.mihaicristiancondrea.android.apps.apptoolkit",
        isDebugBuild = true,
        versionName = "1.0.0",
        versionCode = 1L,
        githubToken = "",
        faqProductId = "app-toolkit",
    )

    private fun hostModules(): List<Module> = sampleAppModules(hostBuildConfig = hostBuildConfig)

    private fun toolkitModules(): List<Module> =
        sampleToolkitModules(hostBuildConfig = hostBuildConfig)

    @Test
    fun `every host definition can be resolved`() {
        module { includes(hostModules()) }
            .verify(
                extraTypes = platformTypes + builtByFactoryFunction,
                injections = screenParameters + configValues,
            )
    }

    /** The app supplies feature provider modules to the core adapter. */
    @Test
    fun `sample adapter satisfies constructor-visible toolkit dependencies`() {
        module { includes(toolkitModules()) }
            .verify(
                extraTypes = platformTypes + builtByFactoryFunction,
                injections = screenParameters + configValues,
            )
    }
}
