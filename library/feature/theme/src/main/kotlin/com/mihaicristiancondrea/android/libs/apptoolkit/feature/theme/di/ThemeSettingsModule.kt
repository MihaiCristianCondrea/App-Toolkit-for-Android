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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.di

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.di.AppToolkitDiConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.ColorPalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.google.android.androidPalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.google.blue.bluePalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.google.green.greenPalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.google.orange.orangePalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.google.purple.purplePalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.google.red.redPalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.google.yellow.yellowPalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.monochrome.monochromePalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.rose.rosePalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.special.christmas.christmasPalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.special.halloween.halloweenPalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.colors.special.skin.skinPalette
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.settings.SettingsSearchProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.ThemeSettingsViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.features.seasonal.SeasonalThemeManager
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.features.seasonal.SeasonalThemeOverlayViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.search.themeSettingsSearch
import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * Binds theme settings search entries, [ThemeSettingsViewModel], [SeasonalThemeOverlayViewModel],
 * [SeasonalThemeManager], and the qualified built-in color palettes.
 */
val themeSettingsModule: Module = module {
    single<SettingsSearchProvider>(named("theme")) { themeSettingsSearch }
    viewModel {
        ThemeSettingsViewModel(preferences = get(), seasonal = get(), telemetryRepository = get())
    }
    viewModel {
        SeasonalThemeOverlayViewModel(seasonal = get(), theme = get(), telemetryRepository = get())
    }
    single<SeasonalThemeManager> { SeasonalThemeManager(application = androidApplication()) }

    single<ColorPalette>(named(AppToolkitDiConstants.MONOCHROME_THEME_PALETTE)) { monochromePalette }
    single<ColorPalette>(named(AppToolkitDiConstants.BLUE_THEME_PALETTE)) { bluePalette }
    single<ColorPalette>(named(AppToolkitDiConstants.PURPLE_THEME_PALETTE)) { purplePalette }
    single<ColorPalette>(named(AppToolkitDiConstants.ANDROID_THEME_PALETTE)) { androidPalette }
    single<ColorPalette>(named(AppToolkitDiConstants.GREEN_THEME_PALETTE)) { greenPalette }
    single<ColorPalette>(named(AppToolkitDiConstants.RED_THEME_PALETTE)) { redPalette }
    single<ColorPalette>(named(AppToolkitDiConstants.ORANGE_THEME_PALETTE)) { orangePalette }
    single<ColorPalette>(named(AppToolkitDiConstants.YELLOW_THEME_PALETTE)) { yellowPalette }
    single<ColorPalette>(named(AppToolkitDiConstants.ROSE_THEME_PALETTE)) { rosePalette }
    single<ColorPalette>(named(AppToolkitDiConstants.CHRISTMAS_THEME_PALETTE)) { christmasPalette }
    single<ColorPalette>(named(AppToolkitDiConstants.HALLOWEEN_THEME_PALETTE)) { halloweenPalette }
    single<ColorPalette>(named(AppToolkitDiConstants.SKIN_THEME_PALETTE)) { skinPalette }
    single<ColorPalette> {
        getOrNull<ColorPalette>(named(AppToolkitDiConstants.DEFAULT_THEME_PALETTE))
            ?: get(named(AppToolkitDiConstants.BLUE_THEME_PALETTE))
    }
}
