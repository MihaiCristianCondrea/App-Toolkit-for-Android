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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.ui.formatters

import android.content.Context
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.ui.models.AboutDeviceReport
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.R

/** Formats the device report with the current app resources. */
fun formatAboutDeviceReport(
    context: Context,
    report: AboutDeviceReport,
): String {
    val buildType = if (report.isDebugBuild) R.string.debug else R.string.release
    return context.getString(
        R.string.app_build,
        "${context.getString(R.string.manufacturer)} ${report.manufacturer}",
        "${context.getString(R.string.device_model)} ${report.model}",
        "${context.getString(R.string.android_version)} ${report.androidVersion}",
        "${context.getString(R.string.api_level)} ${report.apiLevel}",
        "${context.getString(R.string.arch)} ${report.supportedAbis.joinToString()}",
        context.getString(buildType),
    )
}
