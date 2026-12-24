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

package com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.remote.mappers

import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.constants.AppInfoConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppCategory
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppDetails
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppDeviceType
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppLatestVersion
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppLink
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppScreenshot
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppSummary
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.remote.models.AppCategoryDto
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.remote.models.AppDetailsDto
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.remote.models.AppLatestVersionDto
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.remote.models.AppLinkDto
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.remote.models.AppScreenshotDto
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.remote.models.AppSummaryDto
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.validators.sanitizeUrlOrNull

internal fun AppSummaryDto.toAppSummary(): AppSummary = AppSummary(
    name = name,
    packageName = packageName,
    iconUrl = iconUrl.sanitizeUrlOrNull() ?: AppInfoConstants.DEFAULT_ICON_URL,
    shortDescription = shortDescription.orEmpty(),
    category = category?.toAppCategory(),
)

internal fun AppDetailsDto.toAppDetails(): AppDetails = AppDetails(
    name = name,
    packageName = packageName,
    iconUrl = iconUrl.sanitizeUrlOrNull() ?: AppInfoConstants.DEFAULT_ICON_URL,
    description = description,
    shortDescription = shortDescription.orEmpty(),
    category = category?.toAppCategory(),
    screenshots = screenshots.mapNotNull(AppScreenshotDto::toAppScreenshot),
    links = links.mapNotNull(AppLinkDto::toAppLink),
    latestVersion = latestVersion?.toAppLatestVersion(),
)

private fun AppCategoryDto.toAppCategory(): AppCategory = AppCategory(label = label, id = categoryId)

private fun AppScreenshotDto.toAppScreenshot(): AppScreenshot? = AppScreenshot(
    url = url.sanitizeUrlOrNull() ?: return null,
    aspectRatio = aspectRatio,
    deviceType = when (deviceType.lowercase()) {
        "phone" -> AppDeviceType.Phone
        "tablet" -> AppDeviceType.Tablet
        "wear" -> AppDeviceType.Wear
        "desktop" -> AppDeviceType.Desktop
        else -> AppDeviceType.Unknown
    },
)

private fun AppLinkDto.toAppLink(): AppLink? = AppLink(
    label = label.trim().takeIf(String::isNotEmpty) ?: return null,
    url = url.sanitizeUrlOrNull() ?: return null,
)

private fun AppLatestVersionDto.toAppLatestVersion(): AppLatestVersion = AppLatestVersion(
    versionName = versionName,
    versionCode = versionCode,
    releasedAt = releasedAt,
    summary = summary,
)
