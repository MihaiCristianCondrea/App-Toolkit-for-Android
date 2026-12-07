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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.ui.analytics

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.TrackedScreen
import java.util.Locale

internal const val STARTUP_SCREEN_NAME: String = "Startup"

private const val STARTUP_SCREEN_CLASS: String = "StartupScreen"

internal val STARTUP_SCREEN: TrackedScreen = TrackedScreen(
    name = STARTUP_SCREEN_NAME,
    className = STARTUP_SCREEN_CLASS,
)

/**
 * The `permission_request` event: how the person answered Android's prompt for one startup
 * permission, read from the prompt's own result.
 */
internal object StartupAnalytics {
    const val EVENT: String = "permission_request"

    object Params {
        const val SCREEN: String = "screen"

        /** The permission's name after its last dot, in lower case, such as `post_notifications`. */
        const val PERMISSION: String = "permission"

        /** `granted` or `denied`. */
        const val RESULT: String = "result"
    }
}

/** The `permission_request` event for [permission] answered on the startup screen. */
internal fun permissionRequestEvent(permission: String, granted: Boolean): AnalyticsEvent = AnalyticsEvent(
    name = StartupAnalytics.EVENT,
    params = mapOf(
        StartupAnalytics.Params.SCREEN to AnalyticsValue.Str(value = STARTUP_SCREEN_NAME),
        StartupAnalytics.Params.PERMISSION to AnalyticsValue.Str(
            value = permission.substringAfterLast(delimiter = '.').lowercase(Locale.ROOT),
        ),
        StartupAnalytics.Params.RESULT to AnalyticsValue.Str(value = if (granted) "granted" else "denied"),
    ),
)
