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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.analytics

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.telemetry.models.TrackedScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.analytics.Ga4EventData

/** The components showcase. */
val COMPONENTS_SCREEN: TrackedScreen = TrackedScreen(name = "Components", className = "ComponentsScreen")

/** The article app bar demo the showcase opens. */
val ARTICLE_DEMO_SCREEN: TrackedScreen = TrackedScreen(name = "ArticleDemo", className = "ArticleDemoScreen")

/** Builds the click event a component showcase logs for [component] and its optional [variant]. */
internal fun componentClickEvent(component: String, variant: String? = null): Ga4EventData {
    val params = buildMap {
        put(ComponentsGa4Contract.SCREEN, AnalyticsValue.Str(COMPONENTS_SCREEN.name))
        put(ComponentsGa4Contract.COMPONENT, AnalyticsValue.Str(component))
        variant?.let { put(ComponentsGa4Contract.VARIANT, AnalyticsValue.Str(it)) }
    }
    return Ga4EventData(name = ComponentsGa4Contract.EVENT, params = params)
}
