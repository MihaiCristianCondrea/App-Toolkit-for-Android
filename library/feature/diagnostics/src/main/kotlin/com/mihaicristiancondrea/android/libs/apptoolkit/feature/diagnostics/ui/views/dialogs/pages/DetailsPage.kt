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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.diagnostics.ui.views.dialogs.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.extensions.context.openUrl
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.style.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.diagnostics.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.diagnostics.data.models.UsageAndDiagnosticsSettings
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.diagnostics.ui.views.dialogs.ConsentExpandableItemCard

/** Displays per-category analytics and advertising consent toggles. */
@Composable
fun DetailsPage(
    settings: UsageAndDiagnosticsSettings,
    onAnalyticsConsentChanged: (Boolean) -> Unit,
    onAdStorageConsentChanged: (Boolean) -> Unit,
    onAdUserDataConsentChanged: (Boolean) -> Unit,
    onAdPersonalizationConsentChanged: (Boolean) -> Unit,
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(state = rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.small),
    ) {
        Text(
            text = stringResource(id = R.string.privacy_choices_details_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(height = MaterialTheme.spacing.small))

        ConsentExpandableItemCard(
            title = stringResource(id = R.string.consent_analytics_storage_title),
            summary = stringResource(id = R.string.consent_analytics_storage_description_short),
            details = stringResource(id = R.string.consent_analytics_storage_description),
            icon = Icons.Outlined.Analytics,
            checked = settings.analyticsConsent,
            onCheckedChange = onAnalyticsConsentChanged,
            onLearnMoreClick = { url -> context.openUrl(url = url) },
        )

        ConsentExpandableItemCard(
            title = stringResource(id = R.string.consent_ad_storage_title),
            summary = stringResource(id = R.string.consent_ad_storage_description_short),
            details = stringResource(id = R.string.consent_ad_storage_description),
            icon = Icons.Outlined.Storage,
            checked = settings.adStorageConsent,
            onCheckedChange = onAdStorageConsentChanged,
            onLearnMoreClick = { url -> context.openUrl(url = url) },
        )

        ConsentExpandableItemCard(
            title = stringResource(id = R.string.consent_ad_user_data_title),
            summary = stringResource(id = R.string.consent_ad_user_data_description_short),
            details = stringResource(id = R.string.consent_ad_user_data_description),
            icon = Icons.Outlined.Info,
            checked = settings.adUserDataConsent,
            onCheckedChange = onAdUserDataConsentChanged,
            onLearnMoreClick = { url -> context.openUrl(url = url) },
        )

        ConsentExpandableItemCard(
            title = stringResource(id = R.string.consent_ad_personalization_title),
            summary = stringResource(id = R.string.consent_ad_personalization_description_short),
            details = stringResource(id = R.string.consent_ad_personalization_description),
            icon = Icons.Outlined.Campaign,
            checked = settings.adPersonalizationConsent,
            onCheckedChange = onAdPersonalizationConsentChanged,
            onLearnMoreClick = { url -> context.openUrl(url = url) },
        )
    }
}
