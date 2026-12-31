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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.dropdowns

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.AnimatedIconButtonDirection

/**
 * An app bar's "More options" button with the menu it opens. The button turns a quarter while the
 * menu is open, and slides in and out with [visible].
 *
 * @param style Style of the button. A tonal one stands out from a tinted app bar.
 * @param content The menu's rows, such as [CommonDropdownMenuItem]. Call `close` when one is tapped.
 */
@Composable
fun MoreOptionsMenu(
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    style: GeneralButtonStyle = GeneralButtonStyle.Text,
    content: @Composable ColumnScope.(close: () -> Unit) -> Unit,
) {
    var open by rememberSaveable { mutableStateOf(value = false) }
    val rotation by animateFloatAsState(targetValue = if (open) 90f else 0f, label = "MoreOptionsRotation")

    Box(modifier = modifier) {
        AnimatedIconButtonDirection(
            modifier = Modifier.graphicsLayer { rotationZ = rotation },
            visible = visible,
            fromRight = true,
            icon = IconSource.Vector(imageVector = Icons.Rounded.MoreVert),
            contentDescription = stringResource(id = R.string.content_description_more_options),
            style = style,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest.takeIf { style == GeneralButtonStyle.Tonal },
            onClick = { open = true },
        )
        DropdownMenu(
            expanded = open && visible,
            onDismissRequest = { open = false },
            shape = MaterialTheme.shapes.largeIncreased,
        ) {
            content { open = false }
        }
    }
}
