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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.fields.GeneralTextFieldStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.preferences.PreferenceItemDefaults
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.fields.GeneralTextField
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.lists.animatedItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.lists.animatedItemsIndexed
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.PreferenceCategoryItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.SettingsPreferenceItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.LargeVerticalSpacer
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.models.SettingsCategory
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.models.SettingsConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.models.SettingsPreference
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR

/**
 * The settings rows, grouped by category.
 *
 * With [onQueryChange] set, a search field heads the list, and while [results] is not null the
 * list shows those instead of the categories: every row the search found, host rows and the rows
 * of the settings pages alike, or a line saying none did. Categories with a non-blank title render
 * a [PreferenceCategoryItem] heading; untitled categories are separated by vertical spacing.
 */
@Composable
fun SettingsList(
    paddingValues: PaddingValues,
    settingsConfig: SettingsConfig,
    modifier: Modifier = Modifier,
    onPreferenceClick: (SettingsPreference) -> Unit = {},
    query: String = "",
    onQueryChange: ((String) -> Unit)? = null,
    results: List<SettingsPreference>? = null,
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val onSelection: (SettingsPreference) -> Unit = { preference ->
        if (onQueryChange != null) {
            focusManager.clearFocus()
            keyboardController?.hide()
        }
        onPreferenceClick(preference)
    }
    LazyColumn(
        contentPadding = paddingValues,
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_list"),
        verticalArrangement = Arrangement.spacedBy(space = ListItemDefaults.SegmentedGap),
    ) {
        if (onQueryChange != null) {
            animatedItem(key = "settings_search") {
                GeneralTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    style = GeneralTextFieldStyle.SearchOutlined,
                    placeholder = stringResource(id = R.string.search_settings),
                    leadingIcon = IconSource.Vector(imageVector = Icons.Outlined.Search),
                    trailingIcon = if (query.isNotEmpty()) {
                        IconSource.Vector(imageVector = Icons.Outlined.Close)
                    } else {
                        null
                    },
                    trailingIconContentDescription = stringResource(id = CoreUiR.string.clear_search),
                    onTrailingIconClick = { onQueryChange("") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MaterialTheme.spacing.large)
                        .padding(top = MaterialTheme.spacing.medium),
                )
            }
        }
        if (results != null) {
            searchResults(results = results, onPreferenceClick = onSelection)
            return@LazyColumn
        }
        settingsConfig.categories.forEachIndexed { categoryIndex: Int, category: SettingsCategory ->
            if (category.preferences.isNotEmpty()) {
                val categoryTitle = category.title?.takeIf { it.isNotBlank() }
                if (categoryTitle != null) {
                    animatedItem(key = "settings_category_title_$categoryIndex") {
                        PreferenceCategoryItem(title = categoryTitle)
                    }
                } else {
                    animatedItem(key = "settings_category_spacing_$categoryIndex") {
                        LargeVerticalSpacer()
                    }
                }

                animatedItemsIndexed(
                    items = category.preferences,
                    key = { index: Int, preference: SettingsPreference ->
                        preference.key?.let { key ->
                            "settings_preference_${categoryIndex}_$key"
                        } ?: "settings_preference_${categoryIndex}_$index"
                    },
                ) { index: Int, preference: SettingsPreference ->
                    SettingsPreferenceItem(
                        icon = preference.icon,
                        title = preference.title,
                        summary = preference.summary,
                        useIconContainer = preference.useIconContainer,
                        iconColor = preference.iconColor,
                        iconContainerColor = preference.iconContainerColor,
                        shapes = PreferenceItemDefaults.segmentedShapes(
                            index = index,
                            count = category.preferences.size,
                            outerShape = MaterialTheme.shapes.extraLarge,
                        ),
                        onClick = { onSelection(preference) },
                        modifier = Modifier
                            .padding(
                                horizontal = MaterialTheme.spacing.large,
                                vertical = if (category.preferences.size == 1) MaterialTheme.spacing.extraTiny else MaterialTheme.spacing.none,
                            )
                            .then(
                                preference.key?.let { key -> Modifier.testTag("settings_item_$key") } ?: Modifier,
                            ),
                    )
                }
            }
        }
    }
}

/** The rows the search found, as one group, or a line saying there are none. */
private fun LazyListScope.searchResults(
    results: List<SettingsPreference>,
    onPreferenceClick: (SettingsPreference) -> Unit,
) {
    animatedItem(key = "settings_search_spacing") {
        LargeVerticalSpacer()
    }
    if (results.isEmpty()) {
        animatedItem(key = "settings_search_empty") {
            Text(
                text = stringResource(id = R.string.no_settings_found),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = MaterialTheme.spacing.large),
            )
        }
        return
    }
    animatedItemsIndexed(
        items = results,
        key = { index: Int, preference: SettingsPreference ->
            "settings_search_${preference.key ?: index}_$index"
        },
    ) { index: Int, preference: SettingsPreference ->
        SettingsPreferenceItem(
            icon = preference.icon,
            title = preference.title,
            summary = preference.summary,
            useIconContainer = preference.useIconContainer,
            iconColor = preference.iconColor,
            iconContainerColor = preference.iconContainerColor,
            shapes = PreferenceItemDefaults.segmentedShapes(
                index = index,
                count = results.size,
                outerShape = MaterialTheme.shapes.extraLarge,
            ),
            onClick = { onPreferenceClick(preference) },
            modifier = Modifier.padding(
                horizontal = MaterialTheme.spacing.large,
                vertical = if (results.size == 1) MaterialTheme.spacing.extraTiny else MaterialTheme.spacing.none,
            ),
        )
    }
}
