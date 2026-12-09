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

package com.mihaicristiancondrea.android.apptoolkit.buildlogic.declarations

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class KotlinDeclarationPlacementTest {
    @Test
    fun `accepts windows line endings when parsing Kotlin declarations`() {
        val source = "package toolkit.core.system.data.local\r\n\r\nclass DeviceInfoLocalDataSource\r\n"
        assertTrue(check("core/system/src/main/DeviceInfoLocalDataSource.kt", source).isEmpty())
    }

    @Test
    fun `requires presentation types for system data exposed by screens and state`() {
        val source = """
            package toolkit.feature.about.ui
            import androidx.compose.runtime.Composable
            import toolkit.core.system.data.models.DeviceInfo as Device

            data class AboutUiState(val details: List<Device>)
            @Composable fun AboutPanel(device: Device) {}
            fun Device.toLabel(): String = toString()
        """.trimIndent()

        val violations = check("feature/about/src/main/AboutPanel.kt", source)
        assertEquals(2, violations.size)
        assertTrue(violations.all { it.contains("map system data to a UI model") })
    }

    @Test
    fun `screen allows its renderer and private implementation helpers`() {
        val source = """
            package toolkit.feature.demo.ui
            import androidx.compose.runtime.Composable
            @Composable fun DemoScreen() {}
            @Composable internal fun DemoScreenContent() {}
            private val timeout = 300
            @Composable private fun rememberTimeout(): Int = timeout
            private fun reset() {}
        """.trimIndent()

        assertTrue(check("feature/demo/src/main/DemoScreen.kt", source).isEmpty())
    }

    @Test
    fun `screen reports independent declarations including private renderers`() {
        val source = """
            package toolkit.feature.demo.ui
            import androidx.compose.runtime.Composable as Ui
            @Ui fun DemoScreen() {}
            @Ui private fun DemoList() {}
            internal class Formatter
        """.trimIndent()

        val violations = check("feature/demo/src/main/DemoScreen.kt", source)

        assertEquals(2, violations.size)
        assertTrue(violations[0].contains(":4 move `DemoList`"))
        assertTrue(violations[1].contains(":5 move `Formatter`"))
    }

    @Test
    fun `navigation key file is not a Compose screen`() {
        val source = """
            package toolkit.feature.demo.ui.navigation
            data object DemoScreen
            fun demoScreen() {}
        """.trimIndent()

        assertTrue(check("feature/demo/src/main/DemoScreen.kt", source).isEmpty())
    }

    @Test
    fun `Compose preview annotations support aliases and qualified names`() {
        val source = """
            package toolkit.core.ui.views
            import androidx.compose.ui.tooling.preview.PreviewLightDark as Themes
            @Themes private fun DarkExample() {}
            class Examples {
                @androidx.compose.ui.tooling.preview.Preview fun Example() {}
            }
        """.trimIndent()

        assertEquals(2, check("core/ui/src/main/Demo.kt", source).size)
        assertTrue(check("core/ui/src/main/DemoPreview.kt", source).isEmpty())
    }

    @Test
    fun `unrelated annotations strings and comments do not count as previews`() {
        val source = """
            package toolkit.core.ui.views
            import unrelated.Preview
            // @androidx.compose.ui.tooling.preview.Preview
            @Preview private fun Example() = "@Preview"
        """.trimIndent()

        assertTrue(check("core/ui/src/main/Demo.kt", source).isEmpty())
    }

    @Test
    fun `expression-bodied private renderers are reported by their PascalCase name`() {
        val source = """
            package toolkit.feature.demo.ui
            import androidx.compose.runtime.Composable
            @Composable fun DemoScreen() {}
            @Composable private fun DemoTitle() = Title()
            @Composable private fun rememberTitle() = "title"
        """.trimIndent()

        val violations = check("feature/demo/src/main/DemoScreen.kt", source)

        assertEquals(1, violations.size)
        assertTrue(violations.single().contains(":4 move `DemoTitle`"))
    }

    @Test
    fun `dialog and sheet entry points in any library module keep only their content`() {
        val source = """
            package toolkit.integration.demo.ui
            import androidx.compose.runtime.Composable
            @Composable fun DemoSheet() {}
            @Composable internal fun DemoSheetContent() {}
            @Composable private fun DemoRows() {}
        """.trimIndent()

        val violations = check("integration/demo/src/main/DemoSheet.kt", source)

        assertEquals(1, violations.size)
        assertTrue(violations.single().contains(":5 move `DemoRows`"))
        assertTrue(check("integration/demo/src/main/DemoSheet.kt", source.replace(".ui", ".ui.views")).isEmpty())
    }

    @Test
    fun `repository class needs a repository interface`() {
        val source = """
            package toolkit.feature.demo.data.repositories
            interface DemoRepository
            class DefaultDemoRepository(private val id: Int) : DemoRepository
            object NoOpDemoRepository : toolkit.feature.demo.data.repositories.DemoRepository
            class CounterRepository(private val id: Int)
        """.trimIndent()

        val violations = check("feature/demo/src/main/DemoRepository.kt", source)

        assertEquals(1, violations.size)
        assertTrue(violations.single().contains(":5 `CounterRepository` must declare a direct supertype"))
    }

    @Test
    fun `data sources live in the local or remote data layer`() {
        val source = """
            package toolkit.feature.demo.ui.search
            interface DemoSettingsSearchDataSource
            internal class DefaultDemoDataSource : DemoSettingsSearchDataSource
            val demoDataSource = 1
        """.trimIndent()

        val path = "feature/demo/src/main/DemoDataSource.kt"
        val violations = check(path, source)

        assertEquals(2, violations.size)
        assertTrue(violations[0].contains(":2 move `DemoSettingsSearchDataSource` to a `data.local` or `data.remote` package"))
        assertTrue(violations[1].contains(":3 move `DefaultDemoDataSource`"))
        assertTrue(check(path, source.replace(".ui.search", ".data.local")).isEmpty())
        assertTrue(check(path, source.replace(".ui.search", ".data.remote")).isEmpty())
        assertTrue(check(path, source.replace(".ui.search", ".data.local.sensors")).isEmpty())
        assertEquals(2, check(path, source.replace(".ui.search", ".data.repositories")).size)
    }

    @Test
    fun `parameterless Koin module function should be a property`() {
        val source = """
            package toolkit.feature.demo.di
            import org.koin.core.module.Module
            val demoModule: Module = module {}
            fun demoModule(config: String): Module = module {}
            @Deprecated("Use demoModule") fun legacyModule(): Module = demoModule
            fun otherModule(): Module = module {}
            fun demoModules(): List<Module> = listOf(demoModule)
        """.trimIndent()

        val violations = check("feature/demo/src/main/DemoModule.kt", source)

        assertEquals(1, violations.size)
        assertTrue(violations.single().contains(":6 declare `otherModule` as a `val otherModule: Module`"))
        assertTrue(check("feature/demo/src/main/DemoModule.kt", source.replace(".di", ".ui")).isEmpty())
        assertEquals(1, check("feature/demo/src/main/DemoModule.kt", source.replace(".di", ".di.modules")).size)
    }

    @Test
    fun `rejects preference key imports outside the data layer`() {
        val source = """
            package toolkit.feature.demo.ui
            import toolkit.integration.consent.data.constants.ConsentPreferenceKeys as Keys
            import toolkit.core.datastore.data.constants.ThemeModePreferenceValues.DARK
            import toolkit.core.datastore.data.constants.DataStoreNames
            import toolkit.feature.display.ui.analytics.DisplaySettingsPreferenceKeys
            import toolkit.core.common.data.models.ThemeMode
            val selected = ThemeMode.FOLLOW_SYSTEM
        """.trimIndent()

        val path = "feature/demo/src/main/Demo.kt"
        assertEquals(3, check(path, source).size)
        assertEquals(3, check(path, source.replace(".ui", ".domain")).size)
        assertTrue(check(path, source.replace(".ui", ".ui.data.local")).isEmpty())
    }

    @Test
    fun `rejects data source representations in UI and domain`() {
        val source = """
            package toolkit.feature.demo.ui
            import toolkit.feature.demo.data.local.models.RecordEntity as StoredRecord
            import toolkit.feature.demo.data.remote.models.*
            import toolkit.feature.demo.data.local.converters.RecordConverter
            import toolkit.feature.demo.data.models.Record
            import toolkit.feature.demo.data.repositories.RecordRepository
        """.trimIndent()

        val path = "feature/demo/src/main/Demo.kt"
        val violations = check(path, source)

        assertEquals(3, violations.size)
        assertTrue(violations.all { it.contains("instead of importing a data source representation") })
        assertEquals(violations, check(path, source.replace(".ui", ".domain")))
        assertTrue(check(path, source.replace(".ui", ".data.repositories")).isEmpty())
    }

    @Test
    fun `ui compositions allows CompositionLocal declarations and rejects misplaced types`() {
        val validRepositoryLocal = """
            package toolkit.integration.update.ui.compositions
            import androidx.compose.runtime.ProvidableCompositionLocal
            import androidx.compose.runtime.staticCompositionLocalOf
            val LocalInAppUpdateRepository: ProvidableCompositionLocal<Any?> =
                staticCompositionLocalOf { null }
        """.trimIndent()
        val validReviewLocal = """
            package toolkit.integration.review.ui.compositions
            import androidx.compose.runtime.staticCompositionLocalOf
            val LocalRequestInAppReview = staticCompositionLocalOf<Any?> { null }
        """.trimIndent()
        val misplacedRepository = """
            package toolkit.integration.update.ui.compositions
            interface BadRepository
            class DefaultBadRepository : BadRepository
        """.trimIndent()
        val fakeLocalMissingProperty = """
            package toolkit.integration.update.ui.compositions
            class FakeViewModel
        """.trimIndent()

        assertTrue(check("integration/update/src/main/LocalInAppUpdateRepository.kt", validRepositoryLocal).isEmpty())
        assertTrue(check("integration/review/src/main/LocalRequestInAppReview.kt", validReviewLocal).isEmpty())

        val repoViolations = check("integration/update/src/main/LocalBadRepository.kt", misplacedRepository)
        assertTrue(repoViolations.any { it.contains("move `BadRepository` out of ui.compositions") })
        assertTrue(repoViolations.any { it.contains("move `DefaultBadRepository` out of ui.compositions") })
        assertTrue(repoViolations.any { it.contains("declare `val LocalBadRepository`") })

        val vmViolations = check("integration/update/src/main/LocalFakeViewModel.kt", fakeLocalMissingProperty)
        assertTrue(vmViolations.any { it.contains("move `FakeViewModel` out of ui.compositions") })
        assertTrue(vmViolations.any { it.contains("declare `val LocalFakeViewModel`") })
    }

    private fun check(path: String, source: String): List<String> =
        KotlinDeclarationPlacement().use { it.violations(path, source) }
}
