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

package com.mihaicristiancondrea.android.apps.apptoolkit

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.mihaicristiancondrea.android.apps.apptoolkit.di.initializeKoin
import com.mihaicristiancondrea.android.apps.apptoolkit.integration.ads.data.constants.AdsConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.integration.ads.data.transformers.appOpenAdUnitIdForBuild
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.AppToolkitApplication
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.ui.effects.IssueReporterShakeManager
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.features.seasonal.effects.SeasonalThemeManager
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.controllers.AppOpenAdController
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.launchers.AppOpenAdLauncher
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.repositories.BillingRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import org.koin.android.ext.android.getKoin

/**
 * Sample composition root for Koin and process-lifetime integrations: Mobile Ads SDK
 * initialization, App Open ads on return, billing recovery, shake reporting, and the seasonal overlay.
 * [AppToolkitApplication] owns core startup.
 */
class AppToolkit : AppToolkitApplication(), DefaultLifecycleObserver {

    private val adsCoreManager: AppOpenAdController by lazy { getKoin().get<AppOpenAdController>() }

    /** Koin starts first: AppToolkitApplication resolves its dependencies from it in onCreate. */
    override fun onCreate() {
        initializeKoin(context = this)
        super<AppToolkitApplication>.onCreate()
        getKoin().get<IssueReporterShakeManager>().install()
        getKoin().get<SeasonalThemeManager>().install()
        getKoin().get<AppOpenAdLauncher>().install()
        ProcessLifecycleOwner.get().lifecycle.addObserver(observer = this)
    }

    override suspend fun onInitializeApp(): Unit = supervisorScope {
        initializeAds()
    }

    private suspend fun initializeAds() {
        adsCoreManager.initializeAds(
            appOpenUnitId = appOpenAdUnitIdForBuild(AdsConstants.APP_OPEN_UNIT_ID),
        )
    }

    override fun onResume(owner: LifecycleOwner) {
        owner.lifecycleScope.launch {
            getKoin().get<BillingRepository>().processPastPurchases()
        }
    }
}
