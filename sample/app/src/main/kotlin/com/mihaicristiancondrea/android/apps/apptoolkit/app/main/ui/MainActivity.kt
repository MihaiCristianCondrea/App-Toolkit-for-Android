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

package com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.mihaicristiancondrea.android.apps.apptoolkit.BuildConfig
import com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.analytics.START_WORKSPACE_USER_PROPERTY
import com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.analytics.startWorkspaceOf
import com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.effects.MoreAppsLinkEffect
import com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.views.PaintChipsMaterialColorsSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.QuickToolsScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.OpenToolSheets
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolReviewReadiness
import com.mihaicristiancondrea.android.apps.apptoolkit.ui.navigation.AppDefaults
import com.mihaicristiancondrea.android.apps.apptoolkit.ui.navigation.appGraph
import com.mihaicristiancondrea.android.apps.apptoolkit.ui.navigation.startKeyFor
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.paintchips.ui.rememberPaintChipsWidgetRequest
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.constants.GithubConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.DisplayPreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.AppTheme
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.messages.MessageHost
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.changelog.ui.ChangelogDialog
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.repositories.OnboardingRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.ui.effects.InAppReviewEffect
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.ui.effects.InAppUpdateEffect
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.OnboardingScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.StartupScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ShellHost
import com.mihaicristiancondrea.android.libs.apptoolkit.ui.compositions.ProvideAppToolkit
import kotlinx.coroutines.flow.first
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

/**
 * The sample's only activity: [ShellHost] with the graph from `appGraph`, which draws every tab,
 * page, bar and drawer, and the first-launch start screens. Play updates, contextual in-app review
 * requests, the changelog dialog and Paint Chips widget sheet requests run from here through
 * Toolkit composition effects.
 */
class MainActivity : AppCompatActivity() {

    private val onboardingRepository: OnboardingRepository by inject()
    private val displayPreferences: DisplayPreferencesRepository by inject()
    private val telemetry: TelemetryRepository by inject()
    private val reviewReadiness: ToolReviewReadiness by inject()
    private val viewModel: MainViewModel by viewModel()
    private var keepSplashVisible: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition { keepSplashVisible }
        enableEdgeToEdge()
        setShellContent()
    }

    private fun setShellContent() {
        setContent {
            // Around everything, not only ShellHost: effects and dialogs hosted here share
            // telemetry, update and review bindings.
            ProvideAppToolkit {
                AppTheme {
                    rememberReviewReadinessSession(reviewReadiness = reviewReadiness)
                    var showChangelog by rememberSaveable { mutableStateOf(value = false) }
                    var shellReady by remember { mutableStateOf(value = false) }
                    var currentDestination by remember { mutableStateOf<NavKey?>(value = null) }
                    var workspaceReady by rememberSaveable { mutableStateOf(value = false) }
                    var moreAppsRequestCount by rememberSaveable { mutableIntStateOf(value = 0) }
                    var handledMoreAppsRequest by rememberSaveable { mutableIntStateOf(value = 0) }
                    val toolsReadyForReview by reviewReadiness.isReady.collectAsStateWithLifecycle()
                    val hasOpenToolSheets by OpenToolSheets.hasOpenSheets.collectAsStateWithLifecycle()
                    val reviewReady: Boolean =
                        workspaceReady && !showChangelog && !hasOpenToolSheets && toolsReadyForReview
                    val graph = remember {
                        appGraph(
                            showDebugPages = BuildConfig.DEBUG,
                            onShowChangelog = { showChangelog = true },
                            revealMoreAppsRequest = {
                                moreAppsRequestCount.takeIf { request -> request > handledMoreAppsRequest } ?: 0
                            },
                            onMoreAppsRevealed = { request ->
                                if (request > handledMoreAppsRequest) {
                                    handledMoreAppsRequest = request
                                }
                            },
                        )
                    }
                    MoreAppsLinkEffect(onMoreAppsLink = { moreAppsRequestCount++ })
                    InAppUpdateEffect()
                    InAppReviewEffect(
                        shouldRequest = reviewReady,
                    )

                    val shellSnackbars = remember { SnackbarHostState() }
                    MessageHost(
                        viewModel = viewModel,
                        snackbarHostState = shellSnackbars,
                        drawHost = false,
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .semantics { testTagsAsResourceId = true },
                    ) {
                        ShellHost(
                            graph = graph,
                            // Read before the first frame: the first-launch start screens until
                            // onboarding is done, then the start page chosen in the display settings.
                            // DataStore reads are main-safe, so no dispatcher switch is needed.
                            resolveStart = {
                                if (!onboardingRepository.observeOnboardingCompletion().first()) {
                                    StartupScreen
                                } else {
                                    startKeyFor(
                                        route = displayPreferences.startupPage(default = QuickToolsScreen.ROUTE_ID).first(),
                                    ).also { key ->
                                        // The tab the app opens on, as the person chose it in the display settings.
                                        startWorkspaceOf(key)?.let { workspace ->
                                            telemetry.setUserProperty(name = START_WORKSPACE_USER_PROPERTY, value = workspace)
                                        }
                                    }
                                }
                            },
                            defaults = AppDefaults.shell,
                            onReady = {
                                keepSplashVisible = false
                                shellReady = true
                                currentDestination?.let { destination ->
                                    workspaceReady = destination !in START_SCREENS
                                }
                            },
                            onDestinationChanged = { destination ->
                                currentDestination = destination
                                if (shellReady) {
                                    workspaceReady = destination !in START_SCREENS
                                }
                            },
                            snackbarHostState = shellSnackbars,
                        )
                    }

                    PaintChipsMaterialColorsSheet(
                        workspaceReady = workspaceReady,
                        onAddWidget = rememberPaintChipsWidgetRequest(),
                    )

                    if (showChangelog) {
                        ChangelogDialog(
                            onDismiss = { showChangelog = false },
                            releasesUrl = GithubConstants.APP_TOOLKIT_RELEASES,
                        )
                    }
                }
            }
        }
    }

    private companion object {
        val START_SCREENS: Set<NavKey> = setOf(StartupScreen, OnboardingScreen)
    }
}

@Composable
internal fun rememberReviewReadinessSession(reviewReadiness: ToolReviewReadiness) {
    val owner = LocalViewModelStoreOwner.current ?: return
    viewModel(
        viewModelStoreOwner = owner,
        key = ReviewReadinessSession.VIEW_MODEL_KEY,
    ) {
        ReviewReadinessSession(reviewReadiness = reviewReadiness)
    }
}

private class ReviewReadinessSession(
    private val reviewReadiness: ToolReviewReadiness,
) : ViewModel() {
    init {
        reviewReadiness.reset()
    }

    override fun onCleared() {
        reviewReadiness.reset()
        super.onCleared()
    }

    companion object {
        const val VIEW_MODEL_KEY: String =
            "com.mihaicristiancondrea.android.apps.apptoolkit.ReviewReadinessSession"
    }
}
