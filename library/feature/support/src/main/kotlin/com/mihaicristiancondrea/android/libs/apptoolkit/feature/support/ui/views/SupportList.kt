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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Paid
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.icons.ToolkitIcon
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.style.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.animatedItem
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.data.models.DonationProductIds
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.analytics.SupportPreferenceKeys
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.analytics.supportPreferenceTapEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.constants.ShortenLinkConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.models.DonationOption
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.views.ads.SupportNativeAdCard
import kotlinx.collections.immutable.ImmutableMap

/**
 * The support page's list: the donation tiers bought through Google Play, the web ad link, and the
 * native ad when [adUnitId] is set.
 */
@Composable
internal fun SupportList(
    donationOptions: ImmutableMap<String, DonationOption>,
    isBillingInProgress: Boolean,
    onDonate: (productId: String) -> Unit,
    onOpenWebAd: () -> Unit,
    contentPadding: PaddingValues,
    adUnitId: String?,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
    ) {
        animatedItem(key = "support_paid_header") {
            Text(
                text = stringResource(id = R.string.paid_support),
                modifier = Modifier.padding(
                    start = MaterialTheme.spacing.large,
                    top = MaterialTheme.spacing.large,
                ),
                style = MaterialTheme.typography.titleLarge,
            )
        }
        animatedItem(key = "support_paid_card") {
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = MaterialTheme.spacing.large),
                shape = MaterialTheme.shapes.extraLarge,
            ) {
                Column {
                    Text(
                        text = stringResource(id = R.string.summary_donations),
                        modifier = Modifier.padding(all = MaterialTheme.spacing.large),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MaterialTheme.spacing.large),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        DonationButton(
                            productId = DonationProductIds.LOW_DONATION,
                            preferenceKey = SupportPreferenceKeys.DONATE_LOW,
                            option = donationOptions[DonationProductIds.LOW_DONATION],
                            isBillingInProgress = isBillingInProgress,
                            onDonate = onDonate,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(width = MaterialTheme.spacing.medium))
                        DonationButton(
                            productId = DonationProductIds.NORMAL_DONATION,
                            preferenceKey = SupportPreferenceKeys.DONATE_NORMAL,
                            option = donationOptions[DonationProductIds.NORMAL_DONATION],
                            isBillingInProgress = isBillingInProgress,
                            onDonate = onDonate,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(all = MaterialTheme.spacing.large),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        DonationButton(
                            productId = DonationProductIds.HIGH_DONATION,
                            preferenceKey = SupportPreferenceKeys.DONATE_HIGH,
                            option = donationOptions[DonationProductIds.HIGH_DONATION],
                            isBillingInProgress = isBillingInProgress,
                            onDonate = onDonate,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(width = MaterialTheme.spacing.medium))
                        DonationButton(
                            productId = DonationProductIds.EXTREME_DONATION,
                            preferenceKey = SupportPreferenceKeys.DONATE_EXTREME,
                            option = donationOptions[DonationProductIds.EXTREME_DONATION],
                            isBillingInProgress = isBillingInProgress,
                            onDonate = onDonate,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
        animatedItem(key = "support_non_paid_header") {
            Text(
                text = stringResource(id = R.string.non_paid_support),
                modifier = Modifier.padding(start = MaterialTheme.spacing.large),
                style = MaterialTheme.typography.titleLarge,
            )
        }
        animatedItem(key = "support_web_ad") {
            GeneralButton(
                style = GeneralButtonStyle.Tonal,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = MaterialTheme.spacing.large),
                onClick = onOpenWebAd,
                ga4Event = supportPreferenceTapEvent(
                    preferenceKey = SupportPreferenceKeys.WEB_AD,
                    destination = ShortenLinkConstants.LINKVERTISE_APP_DIRECT_LINK,
                ),
                icon = ToolkitIcon.Vector(imageVector = Icons.Outlined.Paid),
                label = stringResource(id = R.string.web_ad),
            )
        }
        if (!adUnitId.isNullOrBlank()) {
            // A native ad enters on its own once it loads, so its item does not.
            item(key = "support_native_ad") {
                SupportNativeAdCard(
                    modifier = Modifier
                        .padding(all = MaterialTheme.spacing.large)
                        .animateItem(),
                    adUnitId = adUnitId,
                )
            }
        }
    }
}

/** A tier without a one-time offer from Play shows as unavailable and cannot be tapped. */
@Composable
private fun DonationButton(
    productId: String,
    preferenceKey: String,
    option: DonationOption?,
    isBillingInProgress: Boolean,
    onDonate: (productId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val eligibleOption: DonationOption? = option?.takeIf { it.isEligible }
    GeneralButton(
        style = GeneralButtonStyle.Tonal,
        modifier = modifier,
        onClick = { onDonate(productId) },
        ga4Event = supportPreferenceTapEvent(
            preferenceKey = preferenceKey,
            productId = productId,
        ),
        enabled = eligibleOption != null && !isBillingInProgress,
        icon = ToolkitIcon.Vector(imageVector = Icons.Outlined.Paid),
        label = if (eligibleOption != null) {
            eligibleOption.formattedPrice.orEmpty()
        } else {
            stringResource(id = R.string.support_offer_unavailable)
        },
    )
}
