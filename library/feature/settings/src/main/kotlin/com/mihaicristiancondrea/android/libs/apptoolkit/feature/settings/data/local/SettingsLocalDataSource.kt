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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.local

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsCatalog

/**
 * The host's root settings. Each app binds its own in Koin; the settings screen reads it each time
 * it is shown, so a summary that reads current state stays current.
 */
interface SettingsLocalDataSource {

    /** The categories and rows of the settings screen, in display order. */
    suspend fun settingsCatalog(): SettingsCatalog
}
