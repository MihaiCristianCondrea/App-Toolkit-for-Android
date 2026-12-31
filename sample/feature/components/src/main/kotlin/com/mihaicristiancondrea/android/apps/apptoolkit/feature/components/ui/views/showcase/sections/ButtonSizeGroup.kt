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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.constants.ButtonShowcaseConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.ShowcaseSurface
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.ButtonMeasurements
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.SmallVerticalSpacer

/**
 * One showcase card rendering [button] once per expressive size class, smallest first.
 *
 * @param button Receives the size class and its resolved name, which doubles as the button's label
 *   or content description so each button says which size it is.
 */
@Composable
internal fun ButtonSizeGroup(
    titleResId: Int,
    titleColor: Color,
    shape: Shape,
    button: @Composable (ButtonMeasurements, String) -> Unit,
) {
    ShowcaseSurface(shape = shape) {
        Text(
            text = stringResource(id = titleResId),
            style = MaterialTheme.typography.labelLarge,
            color = titleColor,
            fontWeight = FontWeight.Bold,
        )
        SmallVerticalSpacer()
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            ButtonShowcaseConstants.SIZES.forEach { (measurements, labelResId) ->
                button(measurements, stringResource(id = labelResId))
            }
        }
    }
}

/** GA4 variant suffix for a size class. */
internal fun ButtonMeasurements.sizeVariant(): String = name.lowercase()
