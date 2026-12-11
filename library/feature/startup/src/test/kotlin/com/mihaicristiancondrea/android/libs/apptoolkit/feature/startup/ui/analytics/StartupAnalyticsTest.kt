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

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class StartupAnalyticsTest {

    @Test
    fun `a permission answer names the permission by its short name and the result`() {
        val event = permissionRequestEvent(permission = "android.permission.POST_NOTIFICATIONS", granted = false)

        assertEquals("permission_request", event.name)
        assertEquals(
            mapOf(
                "screen" to AnalyticsValue.Str("Startup"),
                "permission" to AnalyticsValue.Str("post_notifications"),
                "result" to AnalyticsValue.Str("denied"),
            ),
            event.params,
        )
    }

    @Test
    fun `a granted permission reports granted`() {
        val event = permissionRequestEvent(permission = "android.permission.CAMERA", granted = true)

        assertEquals(AnalyticsValue.Str("granted"), event.params["result"])
    }
}
