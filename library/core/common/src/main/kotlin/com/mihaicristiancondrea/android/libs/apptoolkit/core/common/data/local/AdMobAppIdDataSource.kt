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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.local

/**
 * Resolves the AdMob application id that belongs to the *host* app.
 *
 * The manifest entry `com.google.android.gms.ads.APPLICATION_ID` is the single source of truth:
 * the Google Mobile Ads SDK reads it at startup, and the same value has to be handed to UMP so the
 * consent request is scoped to the publisher app that is actually running.
 *
 * The toolkit deliberately has **no fallback constant**. A library-owned default is inherited by
 * every consumer app that does not override it, which silently points both the consent request and
 * `MobileAds.initialize` at somebody else's publisher account. When the id cannot be resolved this
 * provider returns `null` and callers skip the affected configuration step instead.
 */
fun interface AdMobAppIdDataSource {

    /**
     * The host app's AdMob application id, or `null` when the manifest declares no usable value.
     */
    suspend fun adMobAppId(): String?

}
