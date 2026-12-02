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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.contracts.ThemeSettingsAction
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.domain.models.ThemePreferencesState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.drawables.rememberPaletteImageVector
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.layouts.sections.InfoMessageSection
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.animatedItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.SwitchCardItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.theme.ThemeModePicker
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.theme.ThemePalettePicker
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.theme.isAmoledAllowed

/**
 * The page's list once [preferences] have loaded, so the palette rows open on the stored
 * selection. The palette and theme mode choices are the shared [ThemePalettePicker] and
 * [ThemeModePicker], which the onboarding theme page shows too.
 */
@Composable
internal fun ThemeSettingsList(
    preferences: ThemePreferencesState,
    seasonalThemesUnlocked: Boolean,
    supportsDynamicColors: Boolean,
    contentPadding: PaddingValues,
    onAction: (ThemeSettingsAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
        modifier = modifier.fillMaxSize(),
    ) {
        animatedItem(key = "theme_preview_illustration") {
            Image(
                imageVector = rememberPaletteImageVector(),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(size = 24.dp)),
            )
        }

        animatedItem(key = "theme_palette_divider") {
            HorizontalDivider(modifier = Modifier.padding(all = MaterialTheme.spacing.small))
        }

        animatedItem(key = "theme_palette_title") { ThemeSettingsSectionTitle(title = R.string.color_palette) }

        animatedItem(key = "theme_palette_picker") {
            ThemePalettePicker(
                preferences = preferences,
                seasonalThemesUnlocked = seasonalThemesUnlocked,
                onDynamicPaletteSelected = { variant -> onAction(ThemeSettingsAction.SelectDynamicPalette(variant = variant)) },
                onStaticPaletteSelected = { id, seasonal ->
                    onAction(ThemeSettingsAction.SelectStaticPalette(id = id, seasonal = seasonal))
                },
                onPaletteTabSelected = { page -> onAction(ThemeSettingsAction.SelectPaletteTab(page = page)) },
                supportsDynamicColors = supportsDynamicColors,
            )
        }

        animatedItem(key = "theme_mode_divider") {
            HorizontalDivider(modifier = Modifier.padding(all = MaterialTheme.spacing.small))
        }

        animatedItem(key = "theme_mode_title") { ThemeSettingsSectionTitle(title = R.string.theme_mode) }

        animatedItem(key = "theme_mode_picker") {
            ThemeModePicker(
                selectedMode = preferences.themeMode,
                onSelected = { mode -> onAction(ThemeSettingsAction.SelectThemeMode(mode = mode)) },
                modifier = Modifier.padding(horizontal = MaterialTheme.spacing.large),
            )
        }

        animatedItem(key = "theme_amoled_card") {
            SwitchCardItem(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.spacing.extraLargeCompact),
                title = stringResource(id = R.string.amoled_mode),
                enabled = isAmoledAllowed(themeMode = preferences.themeMode),
                switchState = rememberUpdatedState(preferences.amoledMode),
                onSwitchToggled = { enabled -> onAction(ThemeSettingsAction.SetAmoledMode(enabled = enabled)) },
                checkIcon = Icons.Filled.Contrast,
            )
        }

        animatedItem(key = "theme_display_settings_info") {
            InfoMessageSection(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = MaterialTheme.spacing.extraLargeCompact),
                message = stringResource(id = R.string.summary_dark_theme),
                newLine = false,
                learnMoreText = stringResource(id = R.string.screen_and_display_settings),
                learnMoreAction = { onAction(ThemeSettingsAction.OpenDisplaySettings) },
            )
        }
    }
}
