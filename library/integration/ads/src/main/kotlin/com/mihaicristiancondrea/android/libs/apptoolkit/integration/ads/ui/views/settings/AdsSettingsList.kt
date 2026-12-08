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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.layouts.sections.InfoMessageSection
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.lists.animatedItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.PreferenceItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.SwitchCardItem
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.R
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.contracts.AdsSettingsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.AdsPreferences
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR

/**
 * The ads switch, the personalized ads row and the ads note, once the ad preferences have loaded.
 * Debug builds show the display ads switch, release builds the reduce ads switch. The personalized
 * ads row opens UMP's privacy options form, so it shows only when [showPrivacyOptions].
 */
@Composable
internal fun AdsSettingsList(
    preferences: AdsPreferences,
    onEvent: (AdsSettingsEvent) -> Unit,
    showDisplayAdsSwitch: Boolean,
    showPrivacyOptions: Boolean,
    onOpenPrivacyForm: () -> Unit,
    onLearnMore: () -> Unit,
    contentPadding: PaddingValues,
) {
    LazyColumn(
        contentPadding = contentPadding,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.large),
    ) {
        animatedItem {
            SwitchCardItem(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.spacing.large),
                title = stringResource(
                    id = if (showDisplayAdsSwitch) R.string.display_ads else R.string.reduce_ads,
                ),
                switchState = rememberUpdatedState(
                    newValue = if (showDisplayAdsSwitch) preferences.adsEnabled else preferences.reduceAds,
                ),
                onSwitchToggled = { isChecked: Boolean ->
                    onEvent(
                        if (showDisplayAdsSwitch) {
                            AdsSettingsEvent.SetAdsEnabled(enabled = isChecked)
                        } else {
                            AdsSettingsEvent.SetReduceAds(enabled = isChecked)
                        },
                    )
                },
            )
        }

        if (showPrivacyOptions) {
            animatedItem {
                Box(modifier = Modifier.padding(horizontal = MaterialTheme.spacing.small)) {
                    PreferenceItem(
                        title = stringResource(id = R.string.personalized_ads),
                        enabled = preferences.adsEnabled,
                        summary = stringResource(id = R.string.summary_ads_personalized_ads),
                        onClick = onOpenPrivacyForm,
                    )
                }
            }
        }

        animatedItem {
            InfoMessageSection(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.spacing.extraLargeCompact),
                message = stringResource(id = R.string.summary_ads),
                learnMoreText = stringResource(id = CoreUiR.string.learn_more),
                learnMoreAction = onLearnMore,
            )
        }
    }
}
