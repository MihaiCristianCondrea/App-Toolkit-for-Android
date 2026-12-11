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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.ui.analytics

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.TrackedScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics.externalLinkEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.analytics.Ga4EventData

internal val PRIVACY_SCREEN: TrackedScreen = TrackedScreen(
    name = "Privacy",
    className = "PrivacyScreen",
)

/**
 * The `external_link_open` event of a row that opens a link, such as the privacy policy. [link] is
 * the row's stable key (`privacy_policy`, `terms_of_service`, `code_of_conduct`, `legal_notices`,
 * `license`).
 */
internal fun privacyLinkEvent(link: String): Ga4EventData =
    externalLinkEvent(screen = PRIVACY_SCREEN.name, link = link)
