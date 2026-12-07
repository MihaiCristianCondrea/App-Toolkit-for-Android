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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models

/**
 * One analytics event: an event [name], its [params], keyed by parameter name, and the [items] it
 * is about.
 *
 * Names and parameter keys must follow the rules of the analytics backend the app reports to.
 *
 * @property items The things the event concerns, for the events GA4 reads an `items` array from,
 * such as `view_item_list`. GA4 reports them through its built-in item dimensions (item ID, name,
 * category, list), which need no custom-dimension setup. Empty for every other event.
 */
data class AnalyticsEvent(
    val name: String,
    val params: Map<String, AnalyticsValue> = emptyMap(),
    val items: List<AnalyticsItem> = emptyList(),
)
