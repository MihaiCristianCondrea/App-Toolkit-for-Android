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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.effects

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.repositories.AdsSettingsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.compositions.LocalAdsEnabled
import org.koin.compose.getKoin
import org.koin.core.Koin

/**
 * Whether ad slots may request and render ads.
 *
 * A value provided through [LocalAdsEnabled] wins. Otherwise this follows
 * [AdsSettingsRepository.adsEnabled], which `adsIntegrationModule` binds. Without that binding ads
 * stay off.
 */
@Composable
fun rememberAdsEnabled(): Boolean {
    LocalAdsEnabled.current?.let { enabled -> return enabled }
    val koin: Koin = getKoin()
    val adsSettings: AdsSettingsRepository =
        remember(koin) { koin.getOrNull<AdsSettingsRepository>() } ?: return false
    val adsEnabled: Boolean by adsSettings.adsEnabled.collectAsStateWithLifecycle()
    return adsEnabled
}
