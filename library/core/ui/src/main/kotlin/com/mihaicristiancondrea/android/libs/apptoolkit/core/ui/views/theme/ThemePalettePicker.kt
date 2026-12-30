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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.theme

import android.content.Context
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.constants.DynamicPaletteVariant
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.constants.StaticPaletteIds
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.extensions.isChristmasSeason
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.extensions.isHalloweenSeason
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.ThemePreferencesState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.compositions.LocalDefaultThemePalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.mappers.paletteById
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.mappers.toSwatchColors
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.WallpaperSwatchColors
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.transformers.applyDynamicVariant
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.transformers.dedupeStaticPaletteIds
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.transformers.filterSeasonalStaticPalettes
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants.ThemePaletteConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants.ThemePalettePickerConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.effects.rememberScrolledToSelected
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.ZoneId

/**
 * The color palette choice that the theme settings page and the onboarding theme page both show.
 * With wallpaper colors ([supportsDynamicColors], Android 12 and later) it is two tabs over a pager,
 * the wallpaper color variants and the static palettes; without them, the static palettes alone.
 *
 * Swatches follow the theme the app is drawn in, which can differ from the system's. A holiday
 * palette shows in its season with a badge, all year once [seasonalThemesUnlocked], and always while
 * it is the one selected. Each row opens scrolled to its selection.
 *
 * @param onStaticPaletteSelected Called with the palette id and whether it is a holiday palette in
 * its season.
 * @param onPaletteTabSelected Called with the page a tab opens, [ThemePaletteConstants.WALLPAPER_PAGE] or
 * [ThemePaletteConstants.OTHER_PAGE], for a caller that logs it.
 * @param horizontalPadding Inset of the tabs and of the rows' first and last swatch.
 */
@Composable
fun ThemePalettePicker(
    preferences: ThemePreferencesState,
    seasonalThemesUnlocked: Boolean,
    onDynamicPaletteSelected: (variant: Int) -> Unit,
    onStaticPaletteSelected: (id: String, seasonal: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onPaletteTabSelected: (page: Int) -> Unit = {},
    supportsDynamicColors: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
    horizontalPadding: Dp = MaterialTheme.spacing.large,
) {
    val context: Context = LocalContext.current
    val isDynamicColors: Boolean = preferences.dynamicColors
    val staticPaletteId: String = preferences.staticPaletteId
    val defaultPalette = LocalDefaultThemePalette.current
    val isAppInDarkTheme: Boolean = MaterialTheme.colorScheme.surface.luminance() < ThemePalettePickerConstants.DARK_SURFACE_LUMINANCE

    val variantSwatches: ImmutableList<WallpaperSwatchColors> =
        remember(context, supportsDynamicColors, isAppInDarkTheme) {
            if (supportsDynamicColors && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val base = if (isAppInDarkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
                DynamicPaletteVariant.indices.map { variant -> base.applyDynamicVariant(variant).toSwatchColors() }
                    .toImmutableList()
            } else {
                persistentListOf()
            }
        }

    val isChristmasSeason: Boolean = remember { LocalDate.now(ZoneId.systemDefault()).isChristmasSeason }
    val isHalloweenSeason: Boolean = remember { LocalDate.now(ZoneId.systemDefault()).isHalloweenSeason }

    val staticOptions: ImmutableList<String> =
        remember(isChristmasSeason, isHalloweenSeason, staticPaletteId, seasonalThemesUnlocked, defaultPalette) {
            dedupeStaticPaletteIds(
                options = filterSeasonalStaticPalettes(
                    baseOptions = StaticPaletteIds.withDefault,
                    isChristmasSeason = isChristmasSeason,
                    isHalloweenSeason = isHalloweenSeason,
                    selectedPaletteId = staticPaletteId,
                    showAllYear = seasonalThemesUnlocked,
                ),
                selectedPaletteId = staticPaletteId,
                defaultPalette = defaultPalette,
            ).toImmutableList()
        }

    val staticSwatches: ImmutableList<WallpaperSwatchColors> = remember(staticOptions, isAppInDarkTheme, defaultPalette) {
        staticOptions.map { id ->
            val palette = paletteById(id = id, defaultPalette = defaultPalette)
            (if (isAppInDarkTheme) palette.darkColorScheme else palette.lightColorScheme).toSwatchColors()
        }.toImmutableList()
    }

    val selectedVariant: Int = if (isDynamicColors) preferences.dynamicPaletteVariant else ThemePalettePickerConstants.NO_SELECTION
    val selectedStaticId: String? = if (!supportsDynamicColors || !isDynamicColors) staticPaletteId else null
    val variantRowState: LazyListState = rememberScrolledToSelected(selectedIndex = selectedVariant)
    val staticRowState: LazyListState = rememberScrolledToSelected(
        selectedIndex = selectedStaticId?.let(staticOptions::indexOf) ?: ThemePalettePickerConstants.NO_SELECTION,
    )
    val rowPadding = PaddingValues(horizontal = horizontalPadding)

    val initialPage: Int = if (supportsDynamicColors && isDynamicColors) ThemePaletteConstants.WALLPAPER_PAGE else ThemePaletteConstants.OTHER_PAGE
    val pagerState: PagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { ThemePalettePickerConstants.TAB_TITLES.size },
    )
    LaunchedEffect(initialPage) {
        if (pagerState.currentPage != initialPage) {
            pagerState.scrollToPage(initialPage)
        }
    }

    val palettePages: ImmutableList<@Composable () -> Unit> = remember(
        variantSwatches,
        selectedVariant,
        variantRowState,
        staticOptions,
        staticSwatches,
        selectedStaticId,
        staticRowState,
        isChristmasSeason,
        isHalloweenSeason,
        horizontalPadding,
        onDynamicPaletteSelected,
        onStaticPaletteSelected,
    ) {
        persistentListOf<@Composable () -> Unit>(
            {
                DynamicPaletteRow(
                    swatches = variantSwatches,
                    selectedVariant = selectedVariant,
                    state = variantRowState,
                    contentPadding = rowPadding,
                    onSelected = onDynamicPaletteSelected,
                )
            },
            {
                StaticPaletteRow(
                    options = staticOptions,
                    swatches = staticSwatches,
                    selectedId = selectedStaticId,
                    isChristmasSeason = isChristmasSeason,
                    isHalloweenSeason = isHalloweenSeason,
                    state = staticRowState,
                    contentPadding = rowPadding,
                    onSelected = onStaticPaletteSelected,
                )
            },
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
    ) {
        if (supportsDynamicColors) {
            PaletteTabs(
                pagerState = pagerState,
                onTabSelected = onPaletteTabSelected,
                modifier = Modifier.padding(horizontal = horizontalPadding),
            )
            ThemePalettePager(
                pagerState = pagerState,
                pages = palettePages,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            StaticPaletteRow(
                options = staticOptions,
                swatches = staticSwatches,
                selectedId = selectedStaticId,
                isChristmasSeason = isChristmasSeason,
                isHalloweenSeason = isHalloweenSeason,
                state = staticRowState,
                contentPadding = rowPadding,
                onSelected = onStaticPaletteSelected,
            )
        }
    }
}
