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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.apps.apptoolkit.core.telemetry.ui.analytics.AppScreenTracking
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.analytics.componentClickEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.sections.AnimationShowcase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.sections.ArticleBarShowcase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.sections.ButtonShowcase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.sections.DividerShowcase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.sections.FabShowcase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.sections.FilterShowcase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.sections.GridShowcase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.sections.InputShowcase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.sections.LayoutShowcase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.sections.PreferenceShowcase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.sections.TextFieldShowcase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.sections.ValuePreferenceShowcase
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as ToolkitR
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.lists.animatedItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.contentPadding
import kotlinx.collections.immutable.persistentListOf

/**
 * The components showcase: the body of the components page `:sample:app` registers.
 *
 * @param paddingValues Content padding; by default the page frame's, so the list scrolls under the
 *   system bars.
 */
@Composable
fun ComponentsScreen(
    paddingValues: PaddingValues = contentPadding(),
    onOpenArticleDemo: (Boolean) -> Unit = {},
) {
    ScreenHost(screen = AppScreenTracking.Screens.COMPONENTS) {
        ComponentsScreenContent(contentPadding = paddingValues, onOpenArticleDemo = onOpenArticleDemo)
    }
}

/**
 * Every Toolkit component in one scrolling list, each showcase keeping its sample selections across
 * configuration changes.
 */
@Composable
internal fun ComponentsScreenContent(contentPadding: PaddingValues, onOpenArticleDemo: (Boolean) -> Unit) {
    val dropdownOptionOne = stringResource(id = R.string.components_option_alpha)
    val dropdownOptionTwo = stringResource(id = R.string.components_option_beta)
    val dropdownOptionThree = stringResource(id = R.string.components_option_gamma)
    val dropdownOptions = remember(dropdownOptionOne, dropdownOptionTwo, dropdownOptionThree) {
        persistentListOf(dropdownOptionOne, dropdownOptionTwo, dropdownOptionThree)
    }

    val filterPopular = stringResource(id = R.string.components_filter_popular)
    val filterRecent = stringResource(id = R.string.components_filter_recent)
    val filterFavorites = stringResource(id = R.string.components_filter_favorites)
    val filters = remember(filterPopular, filterRecent, filterFavorites) {
        persistentListOf(filterPopular, filterRecent, filterFavorites)
    }

    val radioSystem = stringResource(id = ToolkitR.string.follow_system)
    val radioLight = stringResource(id = ToolkitR.string.light_mode)
    val radioDark = stringResource(id = ToolkitR.string.dark_mode)
    val radioOptions = remember(radioSystem, radioLight, radioDark) {
        persistentListOf(radioSystem, radioLight, radioDark)
    }

    var selectedDropdownOption by rememberSaveable { mutableStateOf(value = dropdownOptions.first()) }
    var selectedFilter by rememberSaveable { mutableStateOf(value = filters.first()) }
    var selectedRadioOption by rememberSaveable { mutableStateOf(value = radioOptions.first()) }
    var selectedDateMillis by rememberSaveable { mutableLongStateOf(value = System.currentTimeMillis()) }
    var switchEnabled by rememberSaveable { mutableStateOf(value = true) }
    var switchWithDividerEnabled by rememberSaveable { mutableStateOf(value = false) }
    var switchCardEnabled by rememberSaveable { mutableStateOf(value = false) }
    var checkboxChecked by rememberSaveable { mutableStateOf(value = false) }

    LaunchedEffect(dropdownOptions) {
        if (selectedDropdownOption !in dropdownOptions) {
            selectedDropdownOption = dropdownOptions.first()
        }
    }
    LaunchedEffect(filters) {
        if (selectedFilter !in filters) {
            selectedFilter = filters.first()
        }
    }
    LaunchedEffect(radioOptions) {
        if (selectedRadioOption !in radioOptions) {
            selectedRadioOption = radioOptions.first()
        }
    }

    val switchCardState: State<Boolean> = rememberUpdatedState(switchCardEnabled)
    val carouselState = rememberPagerState { dropdownOptions.size }

    LazyColumn(
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
    ) {
        animatedItem {
            ButtonShowcase(
                onLogEvent = ::componentClickEvent,
            )
        }

        animatedItem {
            FabShowcase(
                onLogEvent = ::componentClickEvent,
            )
        }

        animatedItem {
            ArticleBarShowcase(
                onLogEvent = ::componentClickEvent,
                onOpenArticleDemo = onOpenArticleDemo,
            )
        }

        animatedItem {
            InputShowcase(
                onLogEvent = ::componentClickEvent,
                dateMillis = selectedDateMillis,
                onDateSelected = { selectedDateMillis = it },
                selectedDropdownOption = selectedDropdownOption,
                dropdownOptions = dropdownOptions,
                onDropdownOptionSelected = { selectedDropdownOption = it },
            )
        }

        animatedItem {
            TextFieldShowcase(
                onLogEvent = ::componentClickEvent,
            )
        }

        animatedItem {
            PreferenceShowcase(
                onLogEvent = ::componentClickEvent,
                switchEnabled = switchEnabled,
                onSwitchEnabledChanged = { switchEnabled = it },
                switchWithDividerEnabled = switchWithDividerEnabled,
                onSwitchWithDividerChanged = { switchWithDividerEnabled = it },
                switchCardState = switchCardState,
                onSwitchCardChanged = { switchCardEnabled = it },
                checkboxChecked = checkboxChecked,
                onCheckboxChanged = { checkboxChecked = it },
                radioOptions = radioOptions,
                selectedRadioOption = selectedRadioOption,
                onRadioOptionSelected = { selectedRadioOption = it },
            )
        }

        animatedItem(key = "value_preferences") { ValuePreferenceShowcase() }

        animatedItem {
            LayoutShowcase(
                dropdownOptions = dropdownOptions,
                carouselState = carouselState,
            )
        }

        animatedItem { GridShowcase() }

        animatedItem {
            FilterShowcase(
                onLogEvent = ::componentClickEvent,
                filters = filters,
                selectedFilter = selectedFilter,
                onFilterSelected = { selectedFilter = it },
            )
        }

        animatedItem(key = "animations") { AnimationShowcase() }

        animatedItem(key = "dividers") { DividerShowcase() }
    }
}
