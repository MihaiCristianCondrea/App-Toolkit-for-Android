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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers.isRetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.EntranceAnimation
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.preferences.PreferenceItemDefaults
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.lists.animatedItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.lists.animatedItemsIndexed
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.PreferenceCategoryItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.SettingsPreferenceItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.contentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.analytics.DEVELOPER_OPTIONS_SCREEN
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.contracts.DeveloperOptionsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.formatters.describeNavigationStack
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.formatters.layoutModeLabel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.models.DeveloperCategory
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.models.DeveloperOption
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.models.DeveloperStateLine
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.transformers.developerOptionCategories
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.views.DeveloperOptionItem
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.views.DeveloperStateItem
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellCapabilities
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellLayout
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.ShellCapabilitiesUiModel
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.ShellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.compositions.LocalShellPreferences
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.ShellSettings
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.math.roundToInt

/**
 * The shell's laboratory: a live readout of the state it is in, and every [DeveloperOption]
 * override of its layout, bars, navigation, motion and accessories that applies to this app.
 * Changes apply at once and persist, so the app can be restarted into a variation, and Reset puts
 * every override back as the app declares it.
 *
 * It reads the shell's own locals, so it only works as a page of a `ShellHost`. The page is
 * registered by `developerOptionsScreen()`, which `toolkitScreens()` in `:library:apptoolkit` calls.
 * The settings search does not list these options because the page is reached once unlocked.
 */
@Composable
fun DeveloperOptionsScreen() {
    val preferences = LocalShellPreferences.current
    val layout = LocalShellLayout.current
    val navigator = LocalShellNavigator.current
    val graph = LocalShellGraph.current
    val capabilities = LocalShellCapabilities.current
    val viewModel: DeveloperOptionsViewModel = koinViewModel { parametersOf(preferences) }
    val state by viewModel.state.collectAsStateWithLifecycle()

    val windowSummary = stringResource(
        id = R.string.shell_dev_window_summary,
        layout.windowWidth.value.roundToInt(),
        layout.windowHeight.value.roundToInt(),
        layoutModeLabel(mode = layout.mode),
    )
    val tabStacks = graph.tabs.mapIndexed { index, tab ->
        DeveloperStateLine(
            title = stringResource(id = R.string.shell_dev_tab_stack, stringResource(id = tab.label)),
            summary = navigator.tabStack(index = index).describeNavigationStack(),
            selected = index == navigator.currentTabIndex,
        )
    }
    val liveState = buildList {
        add(
            DeveloperStateLine(
                title = stringResource(id = R.string.shell_dev_window),
                summary = windowSummary,
            ),
        )
        add(
            DeveloperStateLine(
                title = stringResource(id = R.string.shell_dev_page_stack),
                summary = navigator.pages.describeNavigationStack(),
            ),
        )
        addAll(tabStacks)
    }.toImmutableList()

    ScreenHost(
        screen = DEVELOPER_OPTIONS_SCREEN,
        viewModel = viewModel,
        onMessageAction = { message ->
            if (message.isRetry) {
                viewModel.onEvent(event = DeveloperOptionsEvent.Load)
            }
        },
    ) {
        DeveloperOptionsScreenContent(
            settings = state.settings,
            graph = graph,
            capabilities = capabilities,
            ownEntrance = state.ownEntrance,
            liveState = liveState,
            contentPadding = contentPadding(extra = PaddingValues(bottom = MaterialTheme.spacing.large)),
            onReset = { viewModel.onEvent(event = DeveloperOptionsEvent.Reset) },
            onChange = viewModel::onEvent,
        )
    }
}

@Composable
internal fun DeveloperOptionsScreenContent(
    settings: ShellSettings,
    graph: ShellGraph,
    capabilities: ShellCapabilitiesUiModel,
    ownEntrance: EntranceAnimation?,
    liveState: ImmutableList<DeveloperStateLine>,
    onChange: (DeveloperOptionsEvent) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val categories: List<Pair<DeveloperCategory, List<DeveloperOption>>> = remember(key1 = capabilities) {
        developerOptionCategories(capabilities = capabilities)
    }

    val categoryLiveState = stringResource(id = R.string.shell_dev_live_state)
    val resetTitle = stringResource(id = R.string.shell_dev_reset)
    val resetSummary = stringResource(id = R.string.shell_dev_reset_summary)

    LazyColumn(
        contentPadding = contentPadding,
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(space = ListItemDefaults.SegmentedGap),
    ) {
        animatedItem { PreferenceCategoryItem(title = categoryLiveState) }
        animatedItemsIndexed(items = liveState) { index, line ->
            DeveloperStateItem(
                line = line,
                shapes = PreferenceItemDefaults.segmentedShapes(
                    index = index,
                    count = liveState.size,
                ),
                modifier = Modifier.padding(
                    horizontal = MaterialTheme.spacing.large,
                    vertical = if (liveState.size == 1) MaterialTheme.spacing.extraTiny else MaterialTheme.spacing.none,
                ),
            )
        }
        categories.forEach { (category, options) ->
            animatedItem(key = "category_${category.name}") {
                PreferenceCategoryItem(title = stringResource(id = category.title))
            }
            animatedItemsIndexed(
                items = options,
                key = { _, option -> "option_${option.name}" },
            ) { index, option ->
                DeveloperOptionItem(
                    option = option,
                    settings = settings,
                    onChange = onChange,
                    graph = graph,
                    capabilities = capabilities,
                    ownEntrance = ownEntrance,
                    shapes = PreferenceItemDefaults.segmentedShapes(
                        index = index,
                        count = options.size,
                    ),
                    modifier = Modifier.padding(
                        horizontal = MaterialTheme.spacing.large,
                        vertical = if (options.size == 1) MaterialTheme.spacing.extraTiny else MaterialTheme.spacing.none,
                    ),
                )
            }
        }
        animatedItem {
            SettingsPreferenceItem(
                modifier = Modifier
                    .padding(top = MaterialTheme.spacing.large)
                    .padding(
                        horizontal = MaterialTheme.spacing.large,
                        vertical = MaterialTheme.spacing.extraTiny,
                    ),
                shapes = PreferenceItemDefaults.segmentedShapes(
                    index = 0,
                    count = 1,
                ),
                title = resetTitle,
                summary = resetSummary,
                onClick = onReset,
            )
        }
    }
}
