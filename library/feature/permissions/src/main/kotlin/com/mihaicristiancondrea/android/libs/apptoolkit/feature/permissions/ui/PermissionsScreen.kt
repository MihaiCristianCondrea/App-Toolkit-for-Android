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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.models.SettingsConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenStateHandler
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.lists.animatedItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.lists.animatedItemsIndexed
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.PreferenceCategoryItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.PreferenceItemDefaults
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.SettingsPreferenceItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.contentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.analytics.PERMISSIONS_SCREEN
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.contracts.PermissionsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.mappers.toPermissionSettingsConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.viewmodels.PermissionsViewModel
import org.koin.compose.viewmodel.koinViewModel

/** Describes the permissions in the host application's installed manifest. */
@Composable
fun PermissionsScreen() {
    val viewModel: PermissionsViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    ScreenHost(screen = PERMISSIONS_SCREEN) {
        val padding = contentPadding()
        ScreenStateHandler(
            state = state.permissions,
            contentPadding = padding,
            onRetry = { viewModel.onEvent(event = PermissionsEvent.Load) },
            showAd = false,
        ) { ready ->
            PermissionsScreenContent(
                paddingValues = padding,
                settingsConfig = ready.value.toPermissionSettingsConfig(),
            )
        }
    }
}

/**
 * Renders the grouped permission catalogue from [settingsConfig].
 *
 * Rows without an `action` are displayed as non-clickable descriptive cards.
 *
 * @param paddingValues Content padding supplied by the host scaffold.
 * @param settingsConfig Permission categories and rows to render.
 * @param modifier Optional modifier applied to the root list.
 */
@Composable
fun PermissionsScreenContent(
    paddingValues: PaddingValues,
    settingsConfig: SettingsConfig,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        contentPadding = paddingValues,
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(space = ListItemDefaults.SegmentedGap),
    ) {
        settingsConfig.categories.forEachIndexed { categoryIndex, category ->
            category.title?.let { title ->
                animatedItem(
                    key = "permission_category_$categoryIndex",
                    contentType = "permission_category",
                ) {
                    PreferenceCategoryItem(title = title)
                }
            }

            animatedItemsIndexed(
                items = category.preferences,
                key = { index, preference ->
                    val preferenceKey = preference.key ?: index
                    "permission_${categoryIndex}_$preferenceKey"
                },
                contentType = { _, _ -> "permission_preference" },
            ) { index, preference ->
                SettingsPreferenceItem(
                    icon = preference.icon,
                    useIconContainer = preference.useIconContainer,
                    iconColor = preference.iconColor,
                    iconContainerColor = preference.iconContainerColor,
                    title = preference.title,
                    summary = preference.summary,
                    shapes = PreferenceItemDefaults.segmentedShapes(
                        index = index,
                        count = category.preferences.size,
                    ),
                    onClick = preference.action?.let { action -> { action() } },
                    modifier = Modifier.padding(
                        horizontal = MaterialTheme.spacing.large,
                        vertical = if (category.preferences.size == 1) MaterialTheme.spacing.extraTiny else MaterialTheme.spacing.none,
                    ),
                )
            }
        }
    }
}
