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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.analytics

import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppSummary
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue

/**
 * Reports an [interaction] with [appInfo] from [source] as `app_card_interaction`, identifying the
 * app by its package name only: its name and category label change with the person's language.
 * Opening an app's details is reported as `select_item` instead, and closing them is not reported.
 */
fun TelemetryRepository.logAppInteraction(
    source: String,
    appInfo: AppSummary,
    interaction: AppInteractionType,
) {
    logEvent(
        event = AnalyticsEvent(
            name = AppInteractionGa4Contract.EVENT,
            params = buildMap {
                put(AppInteractionGa4Contract.SOURCE, AnalyticsValue.Str(source))
                put(AppInteractionGa4Contract.INTERACTION, AnalyticsValue.Str(interaction.trackingLabel))
                put(AppInteractionGa4Contract.PACKAGE_NAME, AnalyticsValue.Str(appInfo.packageName))
                appInfo.category?.id?.let { put(AppInteractionGa4Contract.APP_CATEGORY_ID, AnalyticsValue.Str(it)) }
            },
        ),
    )
}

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

/** The recommended `select_item` event for opening [app]'s details from the list [itemListId]. */
internal fun selectAppEvent(app: AppSummary, index: Int, itemListId: String, itemListName: String): AnalyticsEvent =
    AnalyticsEvent(
        name = SELECT_ITEM_EVENT,
        params = mapOf(
            ITEM_LIST_ID_PARAM to AnalyticsValue.Str(itemListId),
            ITEM_LIST_NAME_PARAM to AnalyticsValue.Str(itemListName),
        ),
        items = listOf(
            app.toAnalyticsItem(index = index.takeIf { it >= 0 })
                .copy(itemListId = itemListId, itemListName = itemListName),
        ),
    )

private const val SELECT_ITEM_EVENT: String = "select_item"
private const val ITEM_LIST_ID_PARAM: String = "item_list_id"
private const val ITEM_LIST_NAME_PARAM: String = "item_list_name"
