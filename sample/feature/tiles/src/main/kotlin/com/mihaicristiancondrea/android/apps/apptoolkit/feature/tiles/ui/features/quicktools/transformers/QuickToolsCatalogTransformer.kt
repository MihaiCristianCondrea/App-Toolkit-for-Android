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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools.transformers

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools.constants.QuickToolsCatalogConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileCategory
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.transformers.search

/**
 * Selects the categories owned by Quick Tools by excluding categories assigned to other
 * workspaces, then narrows the remaining sections with [query].
 */
internal fun List<ToolkitTileCategory>.quickToolsCategories(
    query: String,
    text: (Int) -> String,
): List<ToolkitTileCategory> = filter { category ->
    category.id !in QuickToolsCatalogConstants.EXCLUDED_CATEGORY_IDS
}.search(query = query, text = text)

/**
 * Resolves the category identifier after which the Quick Tools native ad slot renders.
 * On torchless devices the system category is absent, so the anchor falls back to sensors.
 */
internal fun List<ToolkitTileCategory>.quickToolsAdAfterCategoryId(): String? =
    lastOrNull { category -> category.id in QuickToolsCatalogConstants.AD_ANCHOR_CATEGORY_IDS }?.id
