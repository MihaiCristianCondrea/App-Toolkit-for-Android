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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui

import android.appwidget.AppWidgetManager
import android.content.Context
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceTheme
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.components.Scaffold
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.currentState
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.R
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.data.repositories.WidgetAppsRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.constants.AppIconsWidgetConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.formatters.appIconsWidgetStrings
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.mappers.toAppIconsWidgetLayoutSpec
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.mappers.toWidgetAppEntry
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.states.AppIconsWidgetState
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.views.components.AppIconsWidgetEmpty
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.views.components.AppIconsWidgetError
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.views.components.AppIconsWidgetGrid
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.views.components.AppIconsWidgetHeader
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.views.components.AppIconsWidgetLoading
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext

/**
 * Adaptive, vertically scrollable widget of the developer's installed apps, backed by Jetpack
 * Glance. A tile launches its app, the header refreshes the list or opens App Toolkit's More apps
 * section.
 *
 * Displays cached catalog content immediately when available, avoids redundant network fetches
 * during launcher resizes or orientation updates, and keeps per-instance refresh state isolated
 * in Glance's [PreferencesGlanceStateDefinition].
 */
class AppIconsWidget : GlanceAppWidget(errorUiLayout = R.layout.app_icons_widget_error) {

    override val sizeMode: SizeMode = SizeMode.Exact

    override val stateDefinition: GlanceStateDefinition<Preferences> = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val savedState: AppIconsWidgetState.Content? = loadSavedApps()
        val stateFlow = MutableStateFlow<AppIconsWidgetState>(savedState ?: AppIconsWidgetState.Loading)
        val refreshTokenFlow = MutableStateFlow<Long?>(null)

        coroutineScope {
            val refreshJob = launch {
                var lastHandledToken: Long? = null
                refreshTokenFlow.filterNotNull().collectLatest { token ->
                    if (lastHandledToken == token) return@collectLatest
                    val prefs = getAppWidgetState(context, PreferencesGlanceStateDefinition, id)
                    val hasContent = stateFlow.value is AppIconsWidgetState.Content
                    val needsRefresh = shouldRefreshCatalog(
                        hasSavedCatalog = hasContent,
                        refreshToken = token,
                        lastFetchedToken = prefs[AppIconsWidgetConstants.KEY_LAST_FETCHED_TOKEN],
                        lastFetchAtMs = prefs[AppIconsWidgetConstants.KEY_LAST_FETCH_AT_MS],
                        nowMs = System.currentTimeMillis(),
                    )
                    lastHandledToken = token
                    if (!needsRefresh) return@collectLatest

                    val fallback = (stateFlow.value as? AppIconsWidgetState.Content) ?: savedState
                    if (fallback == null) {
                        stateFlow.value = AppIconsWidgetState.Loading
                    }
                    stateFlow.value = loadApps(savedState = fallback)
                    updateAppWidgetState(context, PreferencesGlanceStateDefinition, id) { currentPrefs ->
                        currentPrefs.toMutablePreferences().apply {
                            this[AppIconsWidgetConstants.KEY_LAST_FETCHED_TOKEN] = token
                            this[AppIconsWidgetConstants.KEY_LAST_FETCH_AT_MS] = System.currentTimeMillis()
                        }
                    }
                }
            }

            try {
                provideContent {
                    val prefs = currentState<Preferences>()
                    val refreshToken = prefs[AppIconsWidgetConstants.KEY_REFRESH_TOKEN] ?: 0L
                    SideEffect {
                        refreshTokenFlow.value = refreshToken
                    }
                    val state: AppIconsWidgetState by stateFlow.collectAsState()
                    AppIconsWidgetContent(state = state)
                }
            } finally {
                refreshJob.cancel()
            }
        }
    }

    override fun onCompositionError(
        context: Context,
        glanceId: GlanceId,
        appWidgetId: Int,
        throwable: Throwable,
    ) {
        AppWidgetManager.getInstance(context).updateAppWidget(
            appWidgetId,
            RemoteViews(context.packageName, R.layout.app_icons_widget_error),
        )
    }

    /**
     * Reads the previously persisted developer catalog without network access so cached apps
     * render immediately before any remote refresh finishes.
     */
    private suspend fun loadSavedApps(): AppIconsWidgetState.Content? =
        try {
            widgetAppsRepository().savedApps()
                ?.takeIf { it.isNotEmpty() }
                ?.let { apps ->
                    AppIconsWidgetState.Content(apps.map { it.toWidgetAppEntry() }.toImmutableList())
                }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            null
        }

    /**
     * Fetches the latest developer catalog, retaining [savedState] on failure so previously
     * cached content remains usable offline.
     */
    private suspend fun loadApps(
        savedState: AppIconsWidgetState.Content?,
    ): AppIconsWidgetState =
        try {
            val apps = widgetAppsRepository().fetchApps()
            if (apps.isEmpty()) {
                AppIconsWidgetState.Empty
            } else {
                AppIconsWidgetState.Content(apps.map { it.toWidgetAppEntry() }.toImmutableList())
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            savedState ?: AppIconsWidgetState.Error
        }

    private fun widgetAppsRepository(): WidgetAppsRepository =
        GlobalContext.get().get<WidgetAppsRepository>()
}

/**
 * Decides whether a widget session should fetch from the network or reuse its cached catalog.
 *
 * Resizes and launcher re-renders reuse the cache when a saved catalog is present, no explicit
 * refresh token was requested, and the last fetch is still within [autoRefreshIntervalMs].
 */
internal fun shouldRefreshCatalog(
    hasSavedCatalog: Boolean,
    refreshToken: Long,
    lastFetchedToken: Long?,
    lastFetchAtMs: Long?,
    nowMs: Long,
    autoRefreshIntervalMs: Long = AppIconsWidgetConstants.AUTO_REFRESH_INTERVAL_MS,
): Boolean {
    if (!hasSavedCatalog) return true
    if (lastFetchedToken == null || refreshToken != lastFetchedToken) return true
    if (lastFetchAtMs == null) return true
    return (nowMs - lastFetchAtMs) >= autoRefreshIntervalMs
}

@Composable
internal fun AppIconsWidgetContent(state: AppIconsWidgetState) {
    GlanceTheme {
        val layoutSpec = LocalSize.current.toAppIconsWidgetLayoutSpec()
        val strings = LocalContext.current.appIconsWidgetStrings()

        Scaffold(
            backgroundColor = GlanceTheme.colors.widgetBackground,
            horizontalPadding = layoutSpec.horizontalPadding,
            titleBar = {
                AppIconsWidgetHeader(
                    layoutSpec = layoutSpec,
                    strings = strings,
                )
            },
        ) {
            when (state) {
                AppIconsWidgetState.Loading -> AppIconsWidgetLoading(
                    layoutSpec = layoutSpec,
                    strings = strings,
                )

                AppIconsWidgetState.Empty -> AppIconsWidgetEmpty(
                    layoutSpec = layoutSpec,
                    strings = strings,
                )

                AppIconsWidgetState.Error -> AppIconsWidgetError(
                    layoutSpec = layoutSpec,
                    strings = strings,
                )

                is AppIconsWidgetState.Content -> AppIconsWidgetGrid(
                    apps = state.apps,
                    layoutSpec = layoutSpec,
                )
            }
        }
    }
}
