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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.SavedStateHandle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileCatalogue
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.preferences.FakeToolkitTilesPreferencesDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.DefaultRulerRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.transformers.filterUnavailableTorchTools
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolGa4Contract
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.constants.MeasureWorkspaceConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.RulerToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toToolkitTileCategories
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.search.ToolWorkspaceSearch
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.ClipboardRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import io.mockk.mockk
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.compose.KoinIsolatedContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "w430dp-h900dp")
class ToolSearchOpeningTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val telemetry = FakeTelemetryRepository()
    private val graph = koinApplication {
        modules(module {
            single<ClipboardRepository> { mockk(relaxed = true) }
            viewModel {
                RulerToolViewModel(
                    repository = DefaultRulerRepository(preferences = FakeToolkitTilesPreferencesDataSource()),
                    telemetryRepository = telemetry,
                    savedStateHandle = SavedStateHandle(),
                )
            }
        })
    }

    @After
    fun closeGraph() {
        graph.close()
    }

    @Test
    fun measureSearchOpensMaterialColorsDialogAndReturnsToResults() {
        render(query = "material colors", workspace = "measure")
        val title = compose.activity.getString(R.string.tool_material_colors_title)
        compose.onNodeWithText(text = title).performClick()
        compose.onNodeWithText(text = compose.activity.getString(R.string.tool_material_colors_app_scheme)).assertIsDisplayed()
        closeTool()
        compose.onNodeWithText(text = title).assertIsDisplayed()
        assertOpening(toolId = ToolkitTileIds.MATERIAL_COLORS, workspace = "measure")
    }

    @Test
    fun playSearchOpensTheRulerAndReturnsToResults() {
        render(query = "ruler", workspace = "play")
        val title = compose.activity.getString(R.string.tile_ruler_title)
        compose.onNodeWithText(text = title).performClick()
        closeTool()
        compose.onNodeWithText(text = title).assertIsDisplayed()
        assertOpening(toolId = ToolkitTileIds.RULER, workspace = "play")
    }

    @Test
    fun torchlessCatalogueDoesNotReturnTheCombinedSignalTool() {
        render(query = "morse", workspace = "measure", hasTorch = false)
        compose.onNodeWithText(text = compose.activity.getString(R.string.tiles_search_empty, "morse")).assertIsDisplayed()
    }

    @Test
    fun aSearchWithoutResultsOpensASuggestionOfAnyTab() {
        render(query = "rulr", workspace = "play")
        compose.onNodeWithText(text = compose.activity.getString(R.string.tiles_search_empty, "rulr")).assertIsDisplayed()
        compose.onNodeWithText(text = compose.activity.getString(R.string.tile_ruler_title)).performScrollTo().performClick()
        closeTool()
        compose.onNodeWithText(text = compose.activity.getString(R.string.tiles_search_try)).assertExists()
        assertOpening(toolId = ToolkitTileIds.RULER, workspace = "play")
    }

    private fun render(query: String, workspace: String, hasTorch: Boolean = true) {
        val categories = filterUnavailableTorchTools(
            categories = ToolkitTileCatalogue.CATEGORIES,
            isTorchAvailable = hasTorch,
        ).toToolkitTileCategories()
        compose.setContent {
            KoinIsolatedContext(graph) {
                MaterialTheme {
                    CompositionLocalProvider(LocalTelemetry provides telemetry) {
                        ToolWorkspaceSearch(
                            query = query,
                            catalogue = Loadable.Ready(value = categories),
                            workspace = workspace,
                            workspaceTools = MeasureWorkspaceConstants.TOOL_IDS,
                            padding = PaddingValues(),
                            onEvent = {},
                            overview = {},
                        )
                    }
                }
            }
        }
    }

    private fun closeTool() {
        compose.onNodeWithContentDescription(
            label = compose.activity.getString(R.string.tool_dialog_close_content_description),
        ).performClick()
    }

    private fun assertOpening(toolId: String, workspace: String) {
        compose.runOnIdle {
            val opening = telemetry.loggedEvents.single { it.name == ToolGa4Contract.EventName.TOOL_OPENED }
            assertEquals(AnalyticsValue.Str(toolId), opening.params[ToolGa4Contract.Param.TOOL_ID])
            assertEquals(AnalyticsValue.Str(workspace), opening.params[ToolGa4Contract.Param.WORKSPACE])
            assertEquals(AnalyticsValue.Str("search"), opening.params[ToolGa4Contract.Param.SOURCE])
        }
    }
}
