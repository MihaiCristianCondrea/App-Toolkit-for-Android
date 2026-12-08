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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.repositories

import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.exceptions.ConsentException
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.models.ConsentHost
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.models.ConsentSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Requests consent through UMP and applies consent choices through
 * [com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.TelemetryCollection], so the
 * bound telemetry implementation enables or disables its SDKs. Every function is safe to call from
 * the main thread.
 */
interface ConsentRepository {

    /**
     * Whether UMP lets the app request ads, personalized or not: UMP's `canRequestAds()`, set from
     * this session's consent update, which already reflects consent from an earlier session. The
     * Mobile Ads SDK is initialized, and so ads requested, only once it is true. The default allows
     * ads, so a host's own repository keeps its behaviour.
     */
    val canRequestAds: StateFlow<Boolean>
        get() = MutableStateFlow(value = true)

    /**
     * Whether UMP requires the app to offer its privacy options form, so the ads settings show
     * their privacy options row only then. The default shows it.
     */
    val isPrivacyOptionsRequired: StateFlow<Boolean>
        get() = MutableStateFlow(value = true)

    /**
     * Updates the consent information and shows the consent form when UMP requires it when
     * [showIfRequired] is true, or UMP's privacy options form, where a person changes their choices
     * later, when it is false. Returns once the round trip has ended. A caller
     * that asks while a matching round trip is running waits for that one instead of starting
     * another.
     *
     * @param host The UI host needed by the UMP SDK.
     * @throws ConsentException when UMP fails or [host] is finishing, destroyed or off screen.
     */
    suspend fun requestConsent(
        host: ConsentHost,
        showIfRequired: Boolean = true,
    )

    /**
     * Reads the stored consent choices and applies them through `TelemetryCollection`. Unset choices
     * are granted in release builds and refused in debug builds.
     *
     * @throws com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
     * when the stored choices cannot be read.
     */
    suspend fun applyInitialConsent()

    /**
     * Applies the provided consent settings through `TelemetryCollection`.
     */
    suspend fun applyConsentSettings(settings: ConsentSettings)
}
