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

package com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.effects

import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.ThemePreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.AnalyticsReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.analytics.ShellAnalytics
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.analytics.appearanceUserProperties
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import org.koin.compose.koinInject

/**
 * Keeps the Toolkit's user properties in step with what the person uses: the appearance whenever
 * it changes, and the app language whenever the app resumes, since it can be changed in Android's
 * settings while the app is away. A preference that cannot be read leaves its property as it was.
 */
@Composable
internal fun ReportAppUserProperties(telemetry: AnalyticsReporter) {
    val themePreferences: ThemePreferencesRepository = koinInject()
    LaunchedEffect(themePreferences, telemetry) {
        themePreferences.preferencesState
            .distinctUntilChanged()
            .catch { }
            .collect { theme ->
                appearanceUserProperties(
                    theme = theme,
                    supportsDynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
                ).forEach { (name, value) -> telemetry.setUserProperty(name = name, value = value) }
            }
    }
    LifecycleResumeEffect(telemetry) {
        val locales = AppCompatDelegate.getApplicationLocales()
        telemetry.setUserProperty(
            name = ShellAnalytics.UserProperties.APP_LANGUAGE,
            value = if (locales.isEmpty) ShellAnalytics.SYSTEM_LANGUAGE else locales.toLanguageTags().substringBefore(','),
        )
        onPauseOrDispose { }
    }
}
