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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui

import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics.logShare

import com.mihaicristiancondrea.android.apps.apptoolkit.core.telemetry.ui.analytics.AppScreenTracking

import android.widget.Toast
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import kotlinx.coroutines.delay
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppSummary
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.analytics.AppInteractionType
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.analytics.logAppInteraction
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.contracts.MoreAppsEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.effects.rememberOpenAppAction
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.extensions.copyPackageName
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.extensions.shareAppListing
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.formatters.moreAppsLabels
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.mappers.toShowcaseApp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.states.MoreAppsUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.views.AppDetailsBottomSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.views.MoreAppsIcon
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.constants.AppLinks
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.extensions.openPlayStoreForApp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.extensions.openUrl
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.ClipboardRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.InstalledAppsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.validators.isValidPackageName
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.ui.extensions.openAppInfoSettings
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.ui.extensions.openAppNotificationSettings
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics.logExternalLink
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.messages.MessageToastHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.showcase.AppShowcaseState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.showcase.AppShowcase
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

/** Where the details sheet's own actions are reported from, as the former apps page reported them. */
private const val APP_DETAILS_INTERACTION_SOURCE: String = "app_details"

/** The `link` key of "View all", which opens the developer's page on Google Play. */
private const val DEVELOPER_PAGE_LINK: String = "developer_page"

/** The developer's page on Google Play, which "View all" opens. */
internal val DeveloperPageUrl: String = AppLinks.PLAY_STORE_DEVELOPER + AppLinks.DEFAULT_DEVELOPER_ID

/** Sentinel so the initial availability value is always reported on first composition. */
private val UNSET_AVAILABILITY: Any = Any()

/**
 * "More apps": the developer's other apps as a carousel at the end of Quick Tools, which the app
 * places there through the screen's footer.
 *
 * A card tap always opens its details sheet. Its button opens an installed app or shows details
 * for an app that is not installed. The sheet provides the Play Store action, and
 * "View all" opens the developer's page on Google Play. The section and its details
 * sheet are ad-free.
 *
 * @param retryRequest Non-zero request token that retries a failed catalogue once so a host scroll
 * request can recover after coming back online.
 * @param onAvailabilityChanged Reports whether the section can render content: `null` while
 * loading or retrying, `true` when apps are ready, and `false` when empty or failed without cache.
 */
@Composable
fun MoreAppsSection(
    modifier: Modifier = Modifier,
    retryRequest: Int = 0,
    onAvailabilityChanged: (Boolean?) -> Unit = {},
) {
    val viewModel: MoreAppsViewModel = koinViewModel()
    val state: MoreAppsUiState by viewModel.state.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateAsState()
    var cardsVisible by remember { mutableStateOf(false) }
    var retriedRequest by remember { mutableIntStateOf(value = 0) }
    val needsRetry = retryRequest > 0 && retriedRequest != retryRequest && state.apps is Loadable.Failed
    LaunchedEffect(retryRequest, needsRetry) {
        if (needsRetry) {
            retriedRequest = retryRequest
            viewModel.onEvent(MoreAppsEvent.Load)
        }
    }
    val availability: Boolean? = moreAppsAvailability(apps = state.apps, retrying = needsRetry)
    val currentOnAvailabilityChanged by rememberUpdatedState(newValue = onAvailabilityChanged)
    var lastReportedAvailability by remember { mutableStateOf<Any?>(value = UNSET_AVAILABILITY) }
    SideEffect {
        if (lastReportedAvailability != availability) {
            lastReportedAvailability = availability
            currentOnAvailabilityChanged(availability)
        }
    }
    val hasApps = !(state.apps as? Loadable.Ready)?.value.isNullOrEmpty()
    LifecycleResumeEffect(viewModel) {
        viewModel.onEvent(MoreAppsEvent.RefreshInstalled)
        onPauseOrDispose { }
    }
    LaunchedEffect(cardsVisible, lifecycleState, hasApps, state.selectedApp != null) {
        if (cardsVisible && lifecycleState.isAtLeast(Lifecycle.State.RESUMED) && hasApps && state.selectedApp == null) {
            delay(1_000)
            viewModel.onEvent(MoreAppsEvent.CarouselExposed)
        } else {
            viewModel.onEvent(MoreAppsEvent.CarouselHidden)
        }
    }
    val telemetry = LocalTelemetry.current
    val context = LocalContext.current
    val installedApps: InstalledAppsRepository = koinInject()
    val clipboard: ClipboardRepository = koinInject()
    // Opens an installed app from the carousel, falling back to Google Play.
    val openApp: (AppSummary) -> Unit = rememberOpenAppAction(installedApps = installedApps)
    // Opens an installed app from the details sheet, falling back to App info.
    val openDetailsApp: (AppSummary) -> Unit = rememberOpenAppAction(
        installedApps = installedApps,
        onFallback = { packageName -> openAppInfoSettings(packageName) },
    )

    MessageToastHost(messages = messages, onShown = viewModel::messageShown, errorDuration = Toast.LENGTH_SHORT)

    MoreAppsSectionContent(
        state = state,
        onEvent = viewModel::onEvent,
        onOpenApp = { app ->
            telemetry.logAppInteraction(MoreAppsViewModel.INTERACTION_SOURCE, app, AppInteractionType.OpenInstalledApp)
            openApp(app)
        },
        onViewAll = {
            telemetry.logExternalLink(screen = AppScreenTracking.Screens.QUICK_TOOLS.name, link = DEVELOPER_PAGE_LINK)
            context.openUrl(DeveloperPageUrl)
        },
        onDetailsClosed = {},
        onFavoriteToggle = { app ->
            telemetry.logAppInteraction(
                MoreAppsViewModel.INTERACTION_SOURCE,
                app,
                if (app.packageName in state.favorites) AppInteractionType.RemoveFavorite else AppInteractionType.AddFavorite,
            )
            viewModel.onEvent(MoreAppsEvent.FavoriteToggled(app.packageName))
        },
        onDetailsOpenApp = { app ->
            telemetry.logAppInteraction(APP_DETAILS_INTERACTION_SOURCE, app, AppInteractionType.OpenInstalledApp)
            openDetailsApp(app)
        },
        onDetailsPlayStore = { app ->
            telemetry.logAppInteraction(APP_DETAILS_INTERACTION_SOURCE, app, AppInteractionType.OpenInPlayStore)
            if (app.packageName.isValidPackageName()) {
                context.openPlayStoreForApp(app.packageName)
            }
        },
        onDetailsShare = { app ->
            telemetry.logShare(method = "share_sheet", contentType = "app", itemId = app.packageName)
            context.shareAppListing(packageName = app.packageName, appName = app.name)
        },
        onDetailsOpenNotifications = { app ->
            context.openAppNotificationSettings(packageName = app.packageName)
        },
        onDetailsOpenAppInfo = { app ->
            context.openAppInfoSettings(packageName = app.packageName)
        },
        onDetailsCopyPackage = { app -> context.copyPackageName(clipboard = clipboard, packageName = app.packageName) },
        onCardsVisibilityChanged = { cardsVisible = it },
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = MaterialTheme.spacing.large),
    )
}

/**
 * Renders [state] with the library's [AppShowcase], and the details sheet of the selected app.
 * Holds no ViewModel and opens nothing itself, so it renders in tests with plain values.
 *
 * @param onOpenApp An installed app's Open button was tapped.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MoreAppsSectionContent(
    state: MoreAppsUiState,
    onEvent: (MoreAppsEvent) -> Unit,
    onOpenApp: (AppSummary) -> Unit,
    onViewAll: () -> Unit,
    onDetailsClosed: (AppSummary) -> Unit,
    onFavoriteToggle: (AppSummary) -> Unit,
    onDetailsOpenApp: (AppSummary) -> Unit,
    onDetailsPlayStore: (AppSummary) -> Unit,
    onDetailsShare: (AppSummary) -> Unit,
    onDetailsOpenNotifications: (AppSummary) -> Unit,
    onDetailsOpenAppInfo: (AppSummary) -> Unit,
    onDetailsCopyPackage: (AppSummary) -> Unit,
    modifier: Modifier = Modifier,
    onCardsVisibilityChanged: (Boolean) -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(MaterialTheme.spacing.none),
) {
    val apps = (state.apps as? Loadable.Ready)?.value.orEmpty()
    val summaries = remember(apps) { apps.associateBy { it.packageName } }
    // The section ends Quick Tools, so it shows only a catalogue with apps in it, and nothing while
    // the catalogue loads, is empty or failed without a cached copy.
    val showcaseState: AppShowcaseState? = (state.apps as? Loadable.Ready)?.value
        ?.takeIf { it.isNotEmpty() }
        ?.let { ready ->
            AppShowcaseState.Ready(
                ready.map { it.toShowcaseApp(installed = it.packageName in state.installedPackages) }.toImmutableList(),
            )
        }
    if (showcaseState != null) {
        AppShowcase(
            state = showcaseState,
            labels = moreAppsLabels(),
            icon = MoreAppsIcon,
            onAppClick = { app ->
                val summary = summaries[app.key] ?: return@AppShowcase
                onEvent(MoreAppsEvent.AppSelected(summary.packageName))
            },
            onAppAction = { app ->
                val summary = summaries[app.key] ?: return@AppShowcase
                if (app.installed) onOpenApp(summary) else onEvent(MoreAppsEvent.AppSelected(app.key))
            },
            onViewAll = onViewAll,
            onRetry = { onEvent(MoreAppsEvent.Load) },
            modifier = modifier,
            contentPadding = contentPadding,
            onCardsVisibilityChanged = onCardsVisibilityChanged,
        )
    }

    state.selectedApp?.let { app ->
        val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
        val coroutineScope = rememberCoroutineScope()
        val details = state.selectedAppDetails
        ModalBottomSheet(
            modifier = Modifier.fillMaxHeight(),
            sheetState = sheetState,
            onDismissRequest = {
                onDetailsClosed(app)
                coroutineScope.launch {
                    sheetState.hide()
                    onEvent(MoreAppsEvent.AppDetailsDismissed)
                }
            },
        ) {
            AppDetailsBottomSheet(
                appInfo = app,
                appDetails = (details as? Loadable.Ready)?.value,
                isDetailsLoading = details is Loadable.Loading,
                hasDetailsError = details is Loadable.Failed,
                isFavorite = app.packageName in state.favorites,
                isAppInstalled = state.selectedAppInstallInfo?.isInstalled,
                installedVersionName = state.selectedAppInstallInfo?.versionName,
                onOpenAppClick = { onDetailsOpenApp(app) },
                onPlayStoreClick = { onDetailsPlayStore(app) },
                onShareClick = { onDetailsShare(app) },
                onOpenNotificationsClick = { onDetailsOpenNotifications(app) },
                onOpenAppInfoClick = { onDetailsOpenAppInfo(app) },
                onCopyPackageClick = { onDetailsCopyPackage(app) },
                onFavoriteClick = { onFavoriteToggle(app) },
                onRetryDetails = { onEvent(MoreAppsEvent.RetryAppDetails) },
            )
        }
    }
}

internal fun moreAppsAvailability(
    apps: Loadable<ImmutableList<AppSummary>>,
    retrying: Boolean = false,
): Boolean? = when (apps) {
    is Loadable.Loading -> null
    is Loadable.Ready -> apps.value.isNotEmpty()
    is Loadable.Empty -> false
    is Loadable.Failed -> if (retrying) null else false
}
