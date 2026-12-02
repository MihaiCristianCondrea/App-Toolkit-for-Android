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

package com.mihaicristiancondrea.android.libs.apptoolkit.shell

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.repositories.AdsSettingsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.DefaultDisplayPreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.DefaultThemePreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.DefaultDisplayPreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.DefaultThemePreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.DisplayPreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.ThemePreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.ToolkitIcon
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.AppTheme
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeAdsSettingsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakePreferencesDataStore
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.AnimatedIconButtonDirection
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.navigation.LargeTopAppBarWithScaffold
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.navigation.MainTopAppBar
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.navigation.SearchTopAppBar
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.navigation.TopAppBarScaffold
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.PreferenceItemDefaults
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.SettingsPreferenceItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.PageScaffold
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.contentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.compositions.LocalShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.graph.TopBarStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.graph.shellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.data.repositories.InMemoryShellPreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.settings.ShellSettings
import kotlinx.serialization.Serializable
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.R as CommonR
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.R as NavigationR

/**
 * Layout and visual regression coverage for the expressive top app bars across scroll states,
 * themes, window sizes, layout directions, font scaling, long titles, unified tonal actions,
 * drawer-to-back transitions, style overrides, and search swaps.
 */
@OptIn(ExperimentalMaterial3Api::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = EXPRESSIVE_PHONE)
class ExpressiveTopAppBarTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val goBack: String
        get() = compose.activity.getString(CoreUiR.string.go_back)

    private val openNavigation: String
        get() = compose.activity.getString(R.string.shell_open_navigation)

    private val moreOptions: String
        get() = compose.activity.getString(CoreUiR.string.content_description_more_options)

    private val appTitle: String
        get() = compose.activity.getString(CommonR.string.app_name)

    @Before
    fun setUp() {
        startKoin {
            modules(
                module {
                    single<AdsSettingsRepository> { FakeAdsSettingsRepository() }
                    single<DisplayPreferencesRepository> {
                        DefaultDisplayPreferencesRepository(
                            DefaultDisplayPreferencesDataSource(FakePreferencesDataStore()),
                        )
                    }
                    single<ThemePreferencesRepository> {
                        DefaultThemePreferencesRepository(
                            DefaultThemePreferencesDataSource(FakePreferencesDataStore()),
                        )
                    }
                },
            )
        }
    }

    @After
    fun tearDown() = stopKoin()

    @Test
    fun settings_expanded_partial_and_collapsed_keep_back_button_stationary_and_aligned() {
        showSettingsPage()

        val backExpanded = compose.onNodeWithContentDescription(goBack)
            .assertExpressiveTopBarButtonMetrics()
            .getUnclippedBoundsInRoot()
        val titleExpanded = compose.onNodeWithText("Settings").getUnclippedBoundsInRoot()

        // The 40dp visual tonal circle and expanded headline share the 16dp leading keyline.
        assertEquals(16f, backExpanded.left.value, 1.5f)
        assertEquals(backExpanded.left.value, titleExpanded.left.value, 1.5f)
        capture("expressive_settings_expanded")

        // Partial collapse: drag slightly upward so the bar sits mid-collapse.
        compose.onNodeWithTag("settings_list").performTouchInput {
            swipeUp(startY = height * 0.55f, endY = height * 0.45f, durationMillis = 400)
        }
        compose.waitForIdle()
        val backPartial = compose.onNodeWithContentDescription(goBack).getUnclippedBoundsInRoot()
        assertEquals(backExpanded.left.value, backPartial.left.value, 0.5f)
        assertEquals(backExpanded.top.value, backPartial.top.value, 0.5f)
        capture("expressive_settings_partial")

        // Full collapse.
        repeat(2) {
            compose.onNodeWithTag("settings_list").performTouchInput {
                swipeUp(startY = height * 0.8f, endY = height * 0.1f)
            }
            compose.waitForIdle()
        }
        val backCollapsed = compose.onNodeWithContentDescription(goBack).getUnclippedBoundsInRoot()
        val titleCollapsed = compose.onNodeWithText("Settings").getUnclippedBoundsInRoot()
        assertEquals(backExpanded.left.value, backCollapsed.left.value, 0.5f)
        assertEquals(backExpanded.top.value, backCollapsed.top.value, 0.5f)
        assertTrue(
            "Collapsed title should start clearly after the back button: $titleCollapsed vs $backCollapsed",
            titleCollapsed.left >= backCollapsed.right + 12.dp,
        )
        capture("expressive_settings_collapsed")
    }

    @Test
    @Config(qualifiers = EXPRESSIVE_PHONE_NIGHT)
    fun settings_dark_theme_expanded_and_collapsed() {
        showSettingsPage()
        capture("expressive_settings_dark_expanded")

        repeat(2) {
            compose.onNodeWithTag("settings_list").performTouchInput {
                swipeUp(startY = height * 0.8f, endY = height * 0.1f)
            }
            compose.waitForIdle()
        }
        capture("expressive_settings_dark_collapsed")
    }

    @Test
    fun settings_dynamic_palette_expanded() {
        val dynamicScheme = lightColorScheme(
            primary = Color(0xFF2B6B29),
            surface = Color(0xFFF6FBF0),
            background = Color(0xFFF6FBF0),
            surfaceContainer = Color(0xFFEBEFE5),
            surfaceContainerHigh = Color(0xFFE5EAE0),
            surfaceContainerHighest = Color(0xFFDFE4DA),
            onSurfaceVariant = Color(0xFF42493F),
        )
        compose.setContent {
            MaterialTheme(colorScheme = dynamicScheme) {
                LargeTopAppBarWithScaffold(
                    title = "Settings",
                    onBackClicked = {},
                ) { padding ->
                    SettingsSampleList(extraTopPadding = padding.calculateTopPadding())
                }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithContentDescription(goBack).assertExpressiveTopBarButtonMetrics()
        capture("expressive_settings_dynamic_expanded")
    }

    @Test
    @Config(qualifiers = EXPRESSIVE_LANDSCAPE)
    fun settings_landscape() {
        showSettingsPage()
        compose.onNodeWithContentDescription(goBack).assertExpressiveTopBarButtonMetrics()
        capture("expressive_settings_landscape")
    }

    @Test
    @Config(qualifiers = EXPRESSIVE_TABLET)
    fun settings_tablet() {
        showSettingsPage()
        compose.onNodeWithContentDescription(goBack).assertExpressiveTopBarButtonMetrics()
        capture("expressive_settings_tablet")
    }

    @Test
    @Config(qualifiers = EXPRESSIVE_FOLDABLE)
    fun settings_foldable() {
        showSettingsPage()
        compose.onNodeWithContentDescription(goBack).assertExpressiveTopBarButtonMetrics()
        capture("expressive_settings_foldable")
    }

    @Test
    @Config(qualifiers = EXPRESSIVE_PHONE_RTL)
    fun settings_rtl_expanded_and_collapsed() {
        showSettingsPage(layoutDirection = LayoutDirection.Rtl)
        val backExpanded = compose.onNodeWithContentDescription(goBack)
            .assertExpressiveTopBarButtonMetrics()
            .getUnclippedBoundsInRoot()
        assertTrue("Expected back button on right side in RTL: $backExpanded", backExpanded.left > 300.dp)
        capture("expressive_settings_rtl_expanded")

        repeat(2) {
            compose.onNodeWithTag("settings_list").performTouchInput {
                swipeUp(startY = height * 0.8f, endY = height * 0.1f)
            }
            compose.waitForIdle()
        }
        val backCollapsed = compose.onNodeWithContentDescription(goBack).getUnclippedBoundsInRoot()
        assertEquals(backExpanded.left.value, backCollapsed.left.value, 0.5f)
        capture("expressive_settings_rtl_collapsed")
    }

    @Test
    fun settings_large_font_and_display_scaling_expanded() {
        showSettingsPage(fontScale = 1.6f, densityScale = 1.15f)
        compose.onNodeWithContentDescription(goBack).assertExpressiveTopBarButtonMetrics(checkVisual40dp = false)
        compose.onNodeWithText("Settings").assertExists()
        capture("expressive_settings_large_font_expanded")
    }

    @Test
    fun settings_long_title_with_actions_and_overflow_never_overlaps_when_collapsed() {
        val longTitle = "Accessibility, display & system preferences"
        showSettingsPage(
            title = longTitle,
            actions = {
                GeneralButton(
                    icon = ToolkitIcon.Vector(Icons.Rounded.Search),
                    contentDescription = "Search settings",
                    onClick = {},
                    style = GeneralButtonStyle.Text,
                )
                AnimatedIconButtonDirection(
                    icon = ToolkitIcon.Vector(Icons.Rounded.MoreVert),
                    contentDescription = "More options",
                    onClick = {},
                    style = GeneralButtonStyle.Text,
                )
            },
        )
        repeat(2) {
            compose.onNodeWithTag("settings_list").performTouchInput {
                swipeUp(startY = height * 0.8f, endY = height * 0.1f)
            }
            compose.waitForIdle()
        }
        val backBounds = compose.onNodeWithContentDescription(goBack)
            .assertExpressiveTopBarButtonMetrics()
            .getUnclippedBoundsInRoot()
        val titleBounds = compose.onNodeWithText(longTitle).getUnclippedBoundsInRoot()
        val searchNode = compose.onNodeWithContentDescription("Search settings")
            .assertExpressiveTopBarButtonMetrics()
        val moreNode = compose.onNodeWithContentDescription("More options")
            .assertExpressiveTopBarButtonMetrics()
        val searchBounds = searchNode.getUnclippedBoundsInRoot()
        val moreBounds = moreNode.getUnclippedBoundsInRoot()

        assertEquals(backBounds.top.value, searchBounds.top.value, 1f)
        assertEquals(backBounds.top.value, moreBounds.top.value, 1f)
        assertEquals(411f - 8f, moreBounds.right.value, 1.5f)
        assertTrue(
            "Expected clean visual spacing between actions: $searchBounds vs $moreBounds",
            (moreBounds.left - searchBounds.right) >= 8.dp,
        )
        assertTrue(
            "Action touch targets should not overlap",
            searchNode.fetchSemanticsNode().touchBoundsInRoot.right <=
                moreNode.fetchSemanticsNode().touchBoundsInRoot.left + 0.5f,
        )
        assertTrue("Collapsed title overlapped back button: $titleBounds vs $backBounds", titleBounds.left >= backBounds.right)
        assertTrue("Collapsed title overlapped trailing action: $titleBounds vs $searchBounds", titleBounds.right <= searchBounds.left)
        capture("expressive_settings_long_title_actions_collapsed")
    }

    @Test
    fun settings_without_back_button_expanded() {
        showSettingsPage(backButton = false)
        val titleBounds = compose.onNodeWithText("Settings").getUnclippedBoundsInRoot()
        assertEquals(16f, titleBounds.left.value, 1.5f)
        capture("expressive_settings_no_back_expanded")
    }

    @Test
    fun shell_drawer_back_and_overflow_buttons_share_compact_tonal_metrics_and_keep_title_stationary() {
        val graph = shellGraph(appTitle = CommonR.string.app_name) {
            tab(
                ExpressiveHomeKey,
                NavigationR.string.updates,
                ToolkitIcon.Vector(Icons.Outlined.Home),
                topBar = TopBarStyle.Small,
            ) {
                val navigator = LocalShellNavigator.current
                GeneralButton(
                    label = "Open child",
                    onClick = { navigator.navigate(ExpressiveChildKey) },
                )
            }
            page<ExpressiveChildKey>(
                title = { appTitle },
                topBar = TopBarStyle.Small,
            ) {
                Text("Child details")
            }
            drawer {
                link(ExpressiveChildKey, NavigationR.string.updates, ToolkitIcon.Vector(Icons.Outlined.Info))
            }
            overflow {
                supportUs()
            }
        }
        compose.setContent {
            AppTheme {
                ShellHost(
                    graph = graph,
                    start = ExpressiveHomeKey,
                    preferences = InMemoryShellPreferencesRepository(ShellSettings()),
                )
            }
        }
        compose.waitForIdle()

        val drawerBounds = compose.onNodeWithContentDescription(openNavigation)
            .assertExpressiveTopBarButtonMetrics()
            .getUnclippedBoundsInRoot()
        val overflowBounds = compose.onNodeWithContentDescription(moreOptions)
            .assertExpressiveTopBarButtonMetrics()
            .getUnclippedBoundsInRoot()
        val rootTitleLeft = visibleTitleLeft(appTitle)

        assertEquals(16f, drawerBounds.left.value, 1.5f)
        assertEquals(411f - 8f, overflowBounds.right.value, 1.5f)
        assertEquals(drawerBounds.top.value, overflowBounds.top.value, 1f)
        capture("expressive_shell_root_bar")

        compose.onNodeWithText("Open child").performClick()
        compose.waitForIdle()

        val backBounds = compose.onNodeWithContentDescription(goBack)
            .assertExpressiveTopBarButtonMetrics()
            .getUnclippedBoundsInRoot()
        val childTitleLeft = visibleTitleLeft(appTitle)

        assertEquals(drawerBounds.left.value, backBounds.left.value, 0.5f)
        assertEquals(drawerBounds.top.value, backBounds.top.value, 0.5f)
        assertEquals(rootTitleLeft, childTitleLeft, 1f)
        capture("expressive_shell_child_bar")
    }

    private fun visibleTitleLeft(text: String): Float {
        val visibleNode = compose.onAllNodesWithText(text)
            .fetchSemanticsNodes()
            .single { it.positionInRoot.x >= 0f }
        return with(compose.density) { visibleNode.positionInRoot.x.toDp().value }
    }

    @Test
    fun standalone_bars_preserve_touch_targets_and_search_transition() {
        var showSearch by mutableStateOf(true)
        var query by mutableStateOf("Display")
        compose.setContent {
            AppTheme {
                SearchTopAppBar(
                    title = "Settings",
                    navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
                    onNavigationIconClick = {},
                    onSupportClick = {},
                    showSearch = showSearch,
                    searchQuery = query,
                    onSearchQueryChange = { query = it },
                    scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState()),
                )
            }
        }
        compose.waitForIdle()
        val backInSearch = compose.onNodeWithContentDescription(goBack)
            .assertExpressiveTopBarButtonMetrics()
            .getUnclippedBoundsInRoot()
        val supportInSearch = compose.onNodeWithContentDescription(moreOptions)
            .assertExpressiveTopBarButtonMetrics()
            .getUnclippedBoundsInRoot()
        assertEquals(16f, backInSearch.left.value, 1.5f)
        assertEquals(411f - 8f, supportInSearch.right.value, 1.5f)
        assertEquals(backInSearch.top.value, supportInSearch.top.value, 1f)
        capture("expressive_search_active")

        showSearch = false
        compose.waitForIdle()
        val backInTitle = compose.onNodeWithContentDescription(goBack).getUnclippedBoundsInRoot()
        val titleBounds = compose.onNodeWithText("Settings").getUnclippedBoundsInRoot()
        assertEquals(backInSearch.left.value, backInTitle.left.value, 0.5f)
        assertTrue("Title overlapped back button after search swap", titleBounds.left >= backInTitle.right + 12.dp)
        capture("expressive_search_to_title")
    }

    @Test
    fun main_top_app_bar_unifies_drawer_back_support_and_allows_style_overrides() {
        var isBack by mutableStateOf(false)
        var navStyle by mutableStateOf(GeneralButtonStyle.Tonal)
        var supportStyle by mutableStateOf(GeneralButtonStyle.Text)
        compose.setContent {
            AppTheme {
                MainTopAppBar(
                    title = "Preferences",
                    navigationIcon = if (isBack) Icons.AutoMirrored.Rounded.ArrowBack else Icons.Rounded.Menu,
                    onNavigationIconClick = {},
                    onSupportClick = {},
                    navigationButtonStyle = navStyle,
                    supportActionStyle = supportStyle,
                    scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState()),
                )
            }
        }
        compose.waitForIdle()
        val menuBounds = compose.onNodeWithContentDescription(goBack)
            .assertExpressiveTopBarButtonMetrics()
            .getUnclippedBoundsInRoot()
        val supportBounds = compose.onNodeWithContentDescription(moreOptions)
            .assertExpressiveTopBarButtonMetrics()
            .getUnclippedBoundsInRoot()
        val titleWithMenu = compose.onNodeWithText("Preferences").getUnclippedBoundsInRoot()
        assertEquals(16f, menuBounds.left.value, 1.5f)
        assertEquals(411f - 8f, supportBounds.right.value, 1.5f)
        assertEquals(menuBounds.top.value, supportBounds.top.value, 1f)
        assertTrue("MainTopAppBar title overlapped drawer button", titleWithMenu.left >= menuBounds.right + 12.dp)

        isBack = true
        navStyle = GeneralButtonStyle.Text
        supportStyle = GeneralButtonStyle.Tonal
        compose.waitForIdle()
        val backBounds = compose.onNodeWithContentDescription(goBack)
            .assertExpressiveTopBarButtonMetrics()
            .getUnclippedBoundsInRoot()
        val overriddenSupportBounds = compose.onNodeWithContentDescription(moreOptions)
            .assertExpressiveTopBarButtonMetrics()
            .getUnclippedBoundsInRoot()
        val titleWithBack = compose.onNodeWithText("Preferences").getUnclippedBoundsInRoot()
        assertEquals(menuBounds.left.value, backBounds.left.value, 0.5f)
        assertEquals(supportBounds.right.value, overriddenSupportBounds.right.value, 0.5f)
        assertEquals(titleWithMenu.left.value, titleWithBack.left.value, 0.5f)
    }

    @Test
    fun top_app_bar_scaffold_renders_two_rows_large_title() {
        compose.setContent {
            AppTheme {
                TopAppBarScaffold(
                    title = "Welcome",
                    content = { SettingsSampleList(extraTopPadding = it.calculateTopPadding()) },
                )
            }
        }
        compose.waitForIdle()
        val titleBounds = compose.onNodeWithText("Welcome").getUnclippedBoundsInRoot()
        assertEquals(16f, titleBounds.left.value, 1.5f)
    }

    private fun showSettingsPage(
        title: String = "Settings",
        backButton: Boolean = true,
        actions: @Composable RowScope.() -> Unit = {},
        layoutDirection: LayoutDirection = LayoutDirection.Ltr,
        fontScale: Float = 1f,
        densityScale: Float = 1f,
    ) {
        val graph = shellGraph(appTitle = CommonR.string.app_name) {
            tab(ExpressiveHomeKey, NavigationR.string.updates, ToolkitIcon.Vector(Icons.Outlined.Home)) {
                Text("Home")
            }
            page<ExpressiveSettingsKey> {
                PageScaffold(
                    title = title,
                    style = TopBarStyle.Large,
                    backButton = backButton,
                    actions = actions,
                ) {
                    SettingsSampleList()
                }
            }
        }
        compose.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalLayoutDirection provides layoutDirection,
                LocalDensity provides Density(
                    density = baseDensity.density * densityScale,
                    fontScale = fontScale,
                ),
            ) {
                AppTheme {
                    ShellHost(
                        graph = graph,
                        start = ExpressiveSettingsKey,
                        preferences = InMemoryShellPreferencesRepository(ShellSettings()),
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    private fun SemanticsNodeInteraction.assertExpressiveTopBarButtonMetrics(
        checkVisual40dp: Boolean = true,
    ): SemanticsNodeInteraction {
        val node = fetchSemanticsNode()
        val minTouchPx = with(compose.density) { 48.dp.toPx() }
        val touchBounds = node.touchBoundsInRoot
        assertTrue(
            "Expected touch target width >= 48dp (${minTouchPx}px), actual ${touchBounds.width}px",
            touchBounds.width >= minTouchPx - 0.5f,
        )
        assertTrue(
            "Expected touch target height >= 48dp (${minTouchPx}px), actual ${touchBounds.height}px",
            touchBounds.height >= minTouchPx - 0.5f,
        )
        if (checkVisual40dp) {
            val visualBounds = getUnclippedBoundsInRoot()
            assertEquals(40f, (visualBounds.right - visualBounds.left).value, 1f)
            assertEquals(40f, (visualBounds.bottom - visualBounds.top).value, 1f)
        }
        return this
    }

    private fun capture(name: String) {
        compose.onRoot().captureRoboImage("src/test/screenshots/$name.png")
    }
}

@Composable
private fun SettingsSampleList(
    extraTopPadding: androidx.compose.ui.unit.Dp = 0.dp,
) {
    val rows = listOf(
        Triple("Display", "Theme, dark mode, colors", Icons.Outlined.Palette),
        Triple("Notifications", "Alerts and reminders", Icons.Outlined.Notifications),
        Triple("Privacy", "Analytics and permissions", Icons.Outlined.PrivacyTip),
        Triple("General", "Language and startup", Icons.Outlined.Tune),
        Triple("Advanced", "Developer options and cache", Icons.Outlined.Settings),
        Triple("About", "Version and open source licenses", Icons.Outlined.Info),
    ) + List(14) { index ->
        Triple("Preference ${index + 1}", "Additional configuration item ${index + 1}", Icons.Outlined.Settings)
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_list"),
        contentPadding = PaddingValues(
            start = MaterialTheme.spacing.large,
            end = MaterialTheme.spacing.large,
            top = extraTopPadding + MaterialTheme.spacing.small,
            bottom = contentPadding().calculateBottomPadding() + MaterialTheme.spacing.large,
        ),
        verticalArrangement = Arrangement.spacedBy(space = ListItemDefaults.SegmentedGap),
    ) {
        itemsIndexed(rows) { index, (title, summary, icon) ->
            SettingsPreferenceItem(
                icon = icon,
                title = title,
                summary = summary,
                shapes = PreferenceItemDefaults.segmentedShapes(index = index, count = rows.size),
                onClick = {},
            )
        }
    }
}

private const val EXPRESSIVE_PHONE = "w411dp-h891dp-xhdpi"
private const val EXPRESSIVE_PHONE_NIGHT = "w411dp-h891dp-night-xhdpi"
private const val EXPRESSIVE_PHONE_RTL = "ldrtl-w411dp-h891dp-xhdpi"
private const val EXPRESSIVE_LANDSCAPE = "w891dp-h411dp-xhdpi"
private const val EXPRESSIVE_TABLET = "w1024dp-h768dp-mdpi"
private const val EXPRESSIVE_FOLDABLE = "w673dp-h841dp-xhdpi"

@Serializable
internal data object ExpressiveHomeKey : NavKey

@Serializable
internal data object ExpressiveChildKey : NavKey

@Serializable
internal data object ExpressiveSettingsKey : NavKey
