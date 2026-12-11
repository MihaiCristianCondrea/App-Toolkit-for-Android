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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.models

import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.runtime.Immutable
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppSummary

/** An installed app's tile: its catalog entry, its icon and the intent that launches it. */
@Immutable
internal data class WidgetAppEntry(
    val app: AppSummary,
    val icon: Bitmap,
    val launchIntent: Intent,
)
