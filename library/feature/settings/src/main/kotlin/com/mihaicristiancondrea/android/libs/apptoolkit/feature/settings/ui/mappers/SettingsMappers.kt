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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.mappers

import android.content.res.Resources
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsCatalog
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsCatalogEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsText
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.models.SettingsCategory
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.models.SettingsConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.models.SettingsPreference
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.models.SettingsPreferenceStyle

/** This text in the locale of [resources]. */
internal fun SettingsText.resolve(resources: Resources): String = when (this) {
    is SettingsText.Resource -> if (arguments.isEmpty()) {
        resources.getString(id)
    } else {
        resources.getString(id, *arguments.toTypedArray())
    }

    is SettingsText.Plain -> value
}

/**
 * The rows the settings screen draws for this catalog: its text resolved with [resources], each
 * row drawn with the [styles] entry for its key, and each row's action handed to [onAction].
 */
internal fun SettingsCatalog.toSettingsConfig(
    resources: Resources,
    styles: Map<String, SettingsPreferenceStyle>,
    onAction: (String) -> Boolean,
): SettingsConfig = SettingsConfig(
    categories = categories.map { category ->
        SettingsCategory(
            title = category.title?.resolve(resources = resources),
            preferences = category.entries.map { entry ->
                entry.toSettingsPreference(resources = resources, style = styles[entry.key], onAction = onAction)
            },
        )
    },
)

internal fun SettingsCatalogEntry.toSettingsPreference(
    resources: Resources,
    style: SettingsPreferenceStyle?,
    onAction: (String) -> Boolean,
): SettingsPreference = SettingsPreference(
    key = key,
    icon = style?.icon,
    useIconContainer = style?.useIconContainer ?: false,
    iconColor = style?.iconColor,
    iconContainerColor = style?.iconContainerColor,
    title = title.resolve(resources = resources),
    summary = summary?.resolve(resources = resources),
    destination = destination,
    action = action?.let { actionKey -> { onAction(actionKey) } },
)
