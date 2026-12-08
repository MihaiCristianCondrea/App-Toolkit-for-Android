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

package com.mihaicristiancondrea.android.apps.apptoolkit.di.modules

import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.di.catalogModule
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.di.appsModule
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.onboarding.di.onboardingModule
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.settings.di.settingsModule
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.di.tilesModule
import com.mihaicristiancondrea.android.apps.apptoolkit.integration.ads.di.adsIntegrationModule
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.di.appIconsWidgetModule
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.di.models.AppToolkitHostBuildConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.di.appToolkitModules
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.models.IssueReporterConfig
import org.koin.core.module.Module

/** The exact Koin graph started by the sample application. */
fun sampleAppModules(hostBuildConfig: AppToolkitHostBuildConfig): List<Module> = buildList {
    addAll(sampleToolkitModules(hostBuildConfig = hostBuildConfig))
    add(appModule)
    add(tilesModule)
    add(catalogModule)
    add(appsModule)
    add(appIconsWidgetModule)
    add(adsIntegrationModule)
}

/** Loads feature-owned extensions after the Toolkit's defaults. */
internal fun sampleToolkitModules(hostBuildConfig: AppToolkitHostBuildConfig): List<Module> = buildList {
    addAll(
        appToolkitModules(
            hostBuildConfig = hostBuildConfig,
            issueReporterConfig = IssueReporterConfig(shakeToReportEnabled = true),
        ),
    )
    add(settingsModule)
    add(onboardingModule)
}
