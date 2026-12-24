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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.mappers

import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppSummary
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsItem

/**
 * This app as an item of the More apps list: its package name as the item ID, its name, which is
 * the same in every language, and its category ID.
 */
internal fun AppSummary.toAnalyticsItem(index: Int?): AnalyticsItem = AnalyticsItem(
    itemId = packageName,
    itemName = name,
    itemCategory = category?.id,
    index = index,
)
