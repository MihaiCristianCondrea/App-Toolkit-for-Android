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

/**
 * What a person did with an app card or its details sheet, reported as `app_card_interaction`'s
 * `interaction`. The values are the lower-case names production reported, so the series continue.
 */
enum class AppInteractionType(val trackingLabel: String) {
    AddFavorite(trackingLabel = "addfavorite"),
    RemoveFavorite(trackingLabel = "removefavorite"),
    OpenInPlayStore(trackingLabel = "openinplaystore"),
    OpenInstalledApp(trackingLabel = "openinstalledapp"),
}
