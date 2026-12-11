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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.constants

import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours

/** Lifecycle bounds for app open ads. */
internal object AppOpenAdConstants {
    /**
     * How long a loaded app open ad stays valid. Google expires them four hours after loading, so an
     * older one is discarded and loaded again rather than shown.
     */
    val APP_OPEN_AD_LIFETIME: Duration = 4.hours
}
