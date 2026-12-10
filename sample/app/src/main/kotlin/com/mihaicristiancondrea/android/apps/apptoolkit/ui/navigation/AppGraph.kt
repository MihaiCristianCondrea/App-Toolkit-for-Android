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

package com.mihaicristiancondrea.android.apps.apptoolkit.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import com.mihaicristiancondrea.android.apps.apptoolkit.R
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.MoreAppsLink
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.ArticleDemoScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.ComponentsScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.MeasureScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.PlayScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.QuickToolsScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.MoreAppsSection
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.ComponentsScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.settings.ui.AppSettingsScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.MeasureScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.play.PlayScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools.QuickToolsScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.ui.navigation.constants.AppNavigationConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.paintchips.ui.rememberPaintChipsWidgetRequest
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconReplayMode
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.ui.AboutScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.ui.navigation.aboutScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.navigation.settingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.di.constants.AdsQualifiers
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.AdsConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.BottomAppBarNativeAdBanner
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.chrome.TabSearch
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.chrome.TopBarStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.ShellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.SettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.toolkitFooter
import com.mihaicristiancondrea.android.libs.apptoolkit.ui.navigation.toolkitGraph
import org.koin.compose.koinInject
import org.koin.core.qualifier.named
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.R as ComponentsR
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.features.article.ArticleDemoScreen as ArticleDemoScreenContent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R as TilesR
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.R as DesignSystemR

/**
 * The launcher shortcut's action: it opens the settings page.
 *
 * Keep the intent attributes in `res/xml/shortcuts.xml` as literal strings. Static shortcut
 * intents do not support string resource references: Android can register a resource ID as
 * the target package instead of the application ID, causing the launcher to report that the
 * app is not installed.
 */
const val ACTION_OPEN_SETTINGS: String = "com.d4rk.android.apps.apptoolkit.action.OPEN_SETTINGS"

/**
 * The sample's whole navigation: three tabs, the drawer, the overflow menu, the debug pages (the
 * components page and its article bar demo), the optional bottom banner and the intents it answers.
 * The demo registers a small bar, the one an article draws anyway, so it does not open large for
 * its first frame. `toolkitGraph` adds the Toolkit's own pages (settings, help, support, the
 * first-launch start screens and the rest).
 *
 * Route keys live in `:sample:core:navigation`, and the graph belongs to `:sample:app` under
 * `ui/navigation`. Features expose callbacks rather than importing app route keys.
 *
 * @param showDebugPages Whether the drawer offers the debug pages, the components showcase: in debug
 * builds.
 * @param onShowChangelog Shows the changelog dialog, which the drawer's Updates entry opens.
 * @param revealMoreAppsRequest Monotonic request token asking Quick Tools to scroll to its More
 * apps section, or `0` when no scroll is pending.
 * @param onMoreAppsRevealed Marks the handled request token once Quick Tools finishes scrolling or
 * sees that the catalogue is unavailable.
 */
fun appGraph(
    showDebugPages: Boolean,
    onShowChangelog: () -> Unit,
    revealMoreAppsRequest: () -> Int = { 0 },
    onMoreAppsRevealed: (Int) -> Unit = {},
): ShellGraph = toolkitGraph(
    appTitle = R.string.app_name,
    appIcon = IconSource.Resource(R.drawable.app_logo),
    defaults = AppDefaults.navigation,
) {
    tab(
        key = QuickToolsScreen,
        label = TilesR.string.tiles_title,
        icon = IconSource.AnimatedVector(
            resId = DesignSystemR.drawable.anim_grid_select,
            replayMode = IconReplayMode.Reverse,
        ),
        // The app bar holds a search field for the tools; the screen filters by its query.
        search = TabSearch(hint = TilesR.string.tiles_search_hint),
    ) {
        // "More apps" ends Quick Tools: the apps feature's carousel, placed by the app since the two
        // features may not depend on each other.
        var footerAvailable by remember { mutableStateOf<Boolean?>(value = null) }
        val revealRequest = revealMoreAppsRequest()
        QuickToolsScreen(
            footer = {
                MoreAppsSection(
                    retryRequest = revealRequest,
                    onAvailabilityChanged = { available -> footerAvailable = available },
                )
            },
            onAddPaintChipsWidget = rememberPaintChipsWidgetRequest(),
            revealFooterRequest = revealRequest,
            footerAvailable = footerAvailable,
            onFooterRevealed = onMoreAppsRevealed,
        )
    }
    tab(
        key = MeasureScreen,
        label = TilesR.string.measure_title,
        search = TabSearch(hint = TilesR.string.tiles_search_hint),
        icon = IconSource.Vector(Icons.Outlined.Straighten),
        selectedIcon = IconSource.Vector(Icons.Filled.Straighten),
    ) {
        MeasureScreen(onAddPaintChipsWidget = rememberPaintChipsWidgetRequest())
    }
    tab(
        key = PlayScreen,
        label = TilesR.string.play_title,
        icon = IconSource.Vector(Icons.Outlined.Casino),
        selectedIcon = IconSource.Vector(Icons.Filled.Casino),
        search = TabSearch(hint = TilesR.string.tiles_search_hint),
    ) {
        PlayScreen(onAddPaintChipsWidget = rememberPaintChipsWidgetRequest())
    }
    if (showDebugPages) {
        page<ComponentsScreen>(title = { stringResource(ComponentsR.string.components_title) }) {
            val navigator = LocalShellNavigator.current
            ComponentsScreen(onOpenArticleDemo = { navigator.navigate(ArticleDemoScreen(it)) })
        }
        page<ArticleDemoScreen>(
            topBar = TopBarStyle.Small,
            title = { stringResource(ComponentsR.string.components_section_article_bar) },
        ) { key ->
            ArticleDemoScreenContent(branded = key.branded)
        }
    }
    settingsScreen { AppSettingsScreen() }
    aboutScreen { AboutScreen() }
    banner {
        val config: AdsConfig = koinInject(qualifier = named(AdsQualifiers.BOTTOM_NAV_BAR_NATIVE_AD))
        BottomAppBarNativeAdBanner(
            adUnitId = config.bannerAdUnitId,
            // Retained for host integration; keep it off near navigation (accidental-click risk).
            enabled = false,
        )
    }

    drawer {
        if (showDebugPages) {
            link(
                key = ComponentsScreen,
                label = ComponentsR.string.components_title,
                icon = IconSource.Vector(Icons.Outlined.Widgets),
            )
        }
        toolkitFooter(onShowUpdates = onShowChangelog)
    }
    overflow { supportUs() }
    deepLinks {
        action(ACTION_OPEN_SETTINGS) { SettingsScreen }
        // The App Icons widget's arrow: Quick Tools, which scrolls to More apps through revealMoreApps.
        match(entryPoint = AppNavigationConstants.APP_ICONS_ENTRY_POINT) { intent ->
            QuickToolsScreen.takeIf { MoreAppsLink.matches(intent = intent) }
        }
    }
}

/**
 * The tab a launch opens on, from the startup page chosen in the display settings, which stores
 * the tab's [MeasureScreen.ROUTE_ID], [PlayScreen.ROUTE_ID] or [QuickToolsScreen.ROUTE_ID]. An
 * install that stored the removed Apps page, [AppNavigationConstants.LEGACY_APPS_ROUTE_ID], opens
 * Quick Tools, where its apps now are.
 */
fun startKeyFor(route: String): NavKey = when (route) {
    PlayScreen.ROUTE_ID -> PlayScreen
    MeasureScreen.ROUTE_ID -> MeasureScreen
    AppNavigationConstants.LEGACY_APPS_ROUTE_ID -> QuickToolsScreen
    else -> QuickToolsScreen
}
