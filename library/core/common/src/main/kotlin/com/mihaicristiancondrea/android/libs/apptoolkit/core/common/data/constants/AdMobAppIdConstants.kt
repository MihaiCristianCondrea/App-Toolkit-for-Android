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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.constants

/** The manifest entry and format of a host app's AdMob application id. */
object AdMobAppIdConstants {
    /** Manifest `<meta-data>` key read by the Google Mobile Ads SDK. */
    const val MANIFEST_METADATA_KEY: String = "com.google.android.gms.ads.APPLICATION_ID"

    /**
     * Canonical AdMob app id format.
     *
     * Example: `ca-app-pub-3940256099942544~3347511713`
     */
    val AD_MOB_APP_ID_REGEX: Regex = Regex(pattern = "^ca-app-pub-[0-9]{16}~[0-9]{10}$")
}
