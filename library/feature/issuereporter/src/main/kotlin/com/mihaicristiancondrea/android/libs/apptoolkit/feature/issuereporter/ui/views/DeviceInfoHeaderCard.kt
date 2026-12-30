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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.ui.views

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.R

/**
 * Header of the device-info group.
 *
 * The entire card is a single interactive target so tapping anywhere on the header expands or
 * collapses the details without nesting a second clickable button inside the card.
 *
 * The bottom corners animate between the group's outer and inner radius, which is what keeps the
 * header joined to the content while expanded and a single rounded row while collapsed.
 *
 * Shape tokens expose no Dp to animate, so these mirror shapes.extraSmall and
 * shapes.largeIncreased, the seam and outer corners segmentedShapes gives the rest of the group.
 */
@Composable
internal fun DeviceInfoHeaderCard(
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val arrowRotation: Float by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "DeviceInfoArrowRotation",
    )
    val bottomRadius: Dp by animateDpAsState(
        targetValue = if (expanded) 4.dp else 20.dp,
        label = "DeviceInfoHeaderCorners",
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.largeIncreased.copy(
            bottomStart = CornerSize(size = bottomRadius),
            bottomEnd = CornerSize(size = bottomRadius),
        ),
        onClick = onToggle,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = MaterialTheme.spacing.large),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(id = R.string.device_info),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(weight = 1f),
            )

            Icon(
                imageVector = Icons.Outlined.ExpandMore,
                contentDescription = stringResource(id = R.string.cd_expand_device_info),
                modifier = Modifier.graphicsLayer { rotationZ = arrowRotation },
            )
        }
    }
}
