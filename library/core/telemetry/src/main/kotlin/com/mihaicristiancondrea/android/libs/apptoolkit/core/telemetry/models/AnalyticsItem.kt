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
 * One entry of an event's `items` array, as GA4 defines it for list and item events.
 *
 * Every value is a stable identifier or a bounded label written by the app, never text the person
 * typed or a translated string, because each one becomes a report dimension.
 *
 * @property itemId Stable identifier of the item, such as a tool or a screen element (`item_id`).
 * @property itemName Readable, untranslated name of the item (`item_name`). Defaults to [itemId].
 * @property itemCategory The group the item belongs to (`item_category`), or null.
 * @property itemCategory2 A narrower group inside [itemCategory] (`item_category2`), or null.
 * @property itemListId The list the item was shown in (`item_list_id`), or null.
 * @property itemListName Readable name of that list (`item_list_name`), or null.
 * @property index Zero-based position of the item in its list (`index`), or null.
 */
data class AnalyticsItem(
    val itemId: String,
    val itemName: String = itemId,
    val itemCategory: String? = null,
    val itemCategory2: String? = null,
    val itemListId: String? = null,
    val itemListName: String? = null,
    val index: Int? = null,
)
