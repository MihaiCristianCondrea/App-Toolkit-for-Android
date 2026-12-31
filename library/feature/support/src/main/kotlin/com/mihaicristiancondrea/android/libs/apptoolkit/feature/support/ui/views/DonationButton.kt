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

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Paid
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.models.DonationOption

/** A tier without a one-time offer from Play shows as unavailable and cannot be tapped. */
@Composable
internal fun DonationButton(
    productId: String,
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
        enabled = eligibleOption != null && !isBillingInProgress,
        icon = IconSource.Vector(imageVector = Icons.Outlined.Paid),
        label = if (eligibleOption != null) {
            eligibleOption.formattedPrice.orEmpty()
        } else {
            stringResource(id = R.string.support_offer_unavailable)
        },
    )
}
