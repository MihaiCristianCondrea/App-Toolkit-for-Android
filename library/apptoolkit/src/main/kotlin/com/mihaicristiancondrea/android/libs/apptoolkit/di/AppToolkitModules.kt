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

package com.mihaicristiancondrea.android.libs.apptoolkit.di

import android.app.Application
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.repositories.AdsSettingsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.di.models.AppToolkitHostBuildConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.contracts.ApplicationStartup
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.DiagnosticsReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.startup.AppLanguageStartup
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.models.IssueReporterConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.repositories.BillingRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.di.billingModule
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.startup.ConsentSdkCrashGuard
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.startup.ConsentSessionStartup
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.firebase.di.firebaseModule
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.firebase.startup.FirebaseStartup
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Assembles the Toolkit's Koin graph. Load host modules afterward to replace defaults such as
 * `LegalLinks`, `StartupPermissions`, or [ApplicationStartup] and to supply settings content.
 *
 * @param hostBuildConfig Build values supplied by the host.
 * @param issueReporterConfig Controls shake-to-report. The host installs the shake manager when enabled.
 * @param defaultAdsEnabled Fresh-install ads default. Saved preferences take priority.
 * @param installConsentCrashGuard Whether to install the UMP crash guard after Firebase initializes.
 */
fun appToolkitModules(
    hostBuildConfig: AppToolkitHostBuildConfig,
    issueReporterConfig: IssueReporterConfig = IssueReporterConfig(),
    defaultAdsEnabled: Boolean = true,
    installConsentCrashGuard: Boolean = true,
): List<Module> = buildList {
    addAll(appToolkitFoundationModules(hostBuildConfig = hostBuildConfig, defaultAdsEnabled = defaultAdsEnabled))
    add(firebaseModule)
    add(billingModule)
    add(applicationStartupModule(installConsentCrashGuard = installConsentCrashGuard))
    addAll(appToolkitSettingsModules())
    addAll(
        appToolkitFeatureModules(
            hostBuildConfig = hostBuildConfig,
            issueReporterConfig = issueReporterConfig,
        ),
    )
}

/**
 * Binds the Toolkit's [ApplicationStartup]: the app's language, Firebase, the consent crash guard (unless
 * [installConsentCrashGuard] is false), App Check, the session's consent update, then the ads
 * preference and Billing, in that order. A host binding of its own, loaded later, replaces it.
 *
 * After Firebase, as Google's consent mode integration requires: asks UMP for this session's
 * consent update from the first resumed activity, which is what lets ads start.
 */
private fun applicationStartupModule(installConsentCrashGuard: Boolean): Module = module {
    single<ApplicationStartup> {
        val scope = this
        object : ApplicationStartup {
            override fun initialize(application: Application) {
                AppLanguageStartup().install(application = application)
                FirebaseStartup.initialize(context = application)
                if (installConsentCrashGuard) {
                    ConsentSdkCrashGuard.install { throwable, attributes ->
                        scope.get<DiagnosticsReporter>().recordNonFatal(throwable = throwable, attributes = attributes)
                    }
                }
                FirebaseStartup.installAppCheck()
                ConsentSessionStartup(
                    repository = scope.get(),
                    diagnostics = scope.get(),
                    scope = CoroutineScope(context = SupervisorJob() + scope.get<DispatcherProvider>().main),
                ).install(application = application)
                scope.get<AdsSettingsRepository>()
                scope.get<BillingRepository>()
            }
        }
    }
}
