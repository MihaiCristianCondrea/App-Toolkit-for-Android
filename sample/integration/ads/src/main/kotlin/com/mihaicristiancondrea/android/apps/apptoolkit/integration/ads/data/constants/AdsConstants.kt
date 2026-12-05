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

package com.mihaicristiancondrea.android.apps.apptoolkit.integration.ads.data.constants

/**
 * The sample's release ad unit IDs. Debug builds request the Toolkit's test units instead: resolve
 * an ID with `nativeAdUnitIdForBuild` or `appOpenAdUnitIdForBuild`.
 */
object AdsConstants {
    const val APP_OPEN_UNIT_ID: String = "ca-app-pub-5294151573817700/8339177528"
    const val NATIVE_AD_UNIT_ID: String = "ca-app-pub-5294151573817700/5578142927"
    const val NO_DATA_NATIVE_AD_UNIT_ID: String = "ca-app-pub-5294151573817700/3430019286"
    const val BOTTOM_NAV_BAR_NATIVE_AD_UNIT_ID: String = "ca-app-pub-5294151573817700/6982251485"
    const val QUICK_TOOLS_NATIVE_AD_UNIT_ID: String = "ca-app-pub-5294151573817700/7704036670"
    const val HELP_NATIVE_AD_UNIT_ID: String = "ca-app-pub-5294151573817700/7512912137"
    const val SUPPORT_NATIVE_AD_UNIT_ID: String = "ca-app-pub-5294151573817700/9755754484"
}
