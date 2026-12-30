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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppDetails
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppSummary
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.models.AppInfoChipUi
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing

@Composable
internal fun AppMetadataChips(
    appInfo: AppSummary,
    appDetails: AppDetails?,
    isAppInstalled: Boolean?,
    installedVersionName: String?,
) {
    val chipItems = listOfNotNull(
        AppInfoChipUi(
            icon = Icons.Outlined.CheckBox,
            label = when (isAppInstalled) {
                true -> stringResource(id = R.string.app_details_installed)
                false -> stringResource(id = R.string.app_details_not_installed)
                null -> stringResource(id = R.string.app_details_checking_install_state)
            },
        ),
        appInfo.category?.label?.takeIf { it.isNotBlank() }?.let { category ->
            AppInfoChipUi(icon = Icons.Outlined.Category, label = category)
        },
        installedVersionName?.takeIf { it.isNotBlank() }?.let { versionName ->
            AppInfoChipUi(
                icon = Icons.Outlined.Verified,
                label = stringResource(id = R.string.app_details_version, versionName),
            )
        },
        appDetails?.latestVersion?.versionName?.takeIf { it.isNotBlank() }?.let { versionName ->
            AppInfoChipUi(icon = Icons.Outlined.Verified, label = versionName)
        },
    )

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = MaterialTheme.spacing.large),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
    ) {
        items(chipItems) { chipItem ->
            AppInfoChip(icon = chipItem.icon, label = chipItem.label)
        }
    }
}

@Composable
private fun AppInfoChip(
    icon: ImageVector,
    label: String,
) {
    ElevatedCard(
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = MaterialTheme.spacing.medium,
                vertical = MaterialTheme.spacing.small,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        ) {
            Icon(imageVector = icon, contentDescription = null)
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
