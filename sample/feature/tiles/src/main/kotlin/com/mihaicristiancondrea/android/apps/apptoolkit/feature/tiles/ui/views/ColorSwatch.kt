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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.formatters.toHexString
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.ClipboardRepository
import org.koin.compose.koinInject
import java.util.Locale

/**
 * - Pick the higher-contrast ink, including for mid-tones and translucent roles.
 * - The system confirms copies itself on Android 13+; confirm in-app only where it does not.
 * - The colour a Paint Chips chip opened, outlined in its own ink so it shows on any tone.
 */
@Composable
internal fun ColorSwatch(
    name: String,
    color: Color,
    modifier: Modifier = Modifier,
    hero: Boolean = false,
    shape: Shape = MaterialTheme.shapes.small,
    selected: Boolean = false,
) {
    val context = LocalContext.current
    val clipboard: ClipboardRepository = koinInject()
    val hexString = color.toHexString()
    val copiedMessage = stringResource(R.string.tool_material_colors_copied, hexString)
    val visibleColor = color.compositeOver(MaterialTheme.colorScheme.surface)
    val contentColor = if (visibleColor.luminance() > 0.179f) Color.Black else Color.White
    Surface(
        onClick = {
            val copied = try {
                clipboard.copyText(label = name, text = hexString)
                true
            } catch (_: IllegalStateException) {
                false
            }
            if (copied && !clipboard.confirmsCopies) {
                Toast.makeText(context, copiedMessage, Toast.LENGTH_SHORT).show()
            }
        },
        modifier = modifier.semantics { this.selected = selected },
        shape = shape,
        color = color,
        contentColor = contentColor,
        border = if (selected) BorderStroke(width = 3.dp, color = contentColor) else null,
    ) {
        Column(
            modifier = Modifier
                .heightIn(min = if (hero) 140.dp else 104.dp)
                .padding(horizontal = MaterialTheme.spacing.medium, vertical = MaterialTheme.spacing.large),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(name.uppercase(Locale.ENGLISH), style = MaterialTheme.typography.labelMedium)
            Text(
                hexString,
                style = if (hero) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.labelSmall,
            )
        }
    }
}
