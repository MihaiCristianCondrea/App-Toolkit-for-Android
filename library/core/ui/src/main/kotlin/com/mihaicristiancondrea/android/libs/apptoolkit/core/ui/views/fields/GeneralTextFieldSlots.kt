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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.fields

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.size.size
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.icons.IconFromSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton

/**
 * The optional Material slots, built from the plain values a caller passes.
 *
 * They are resolved together so both overloads describe a field the same way, and so a null value
 * means the slot is absent rather than empty.
 */
internal class GeneralTextFieldSlots(
    val label: String?,
    val placeholder: String?,
    val supportingText: String?,
    val leadingIcon: IconSource?,
    val leadingIconContentDescription: String?,
    val trailingIcon: IconSource?,
    val trailingIconContentDescription: String?,
    val onTrailingIconClick: (() -> Unit)?,
    val trailingContent: (@Composable RowScope.() -> Unit)?,
) {

    fun label(): @Composable (() -> Unit)? {
        val text: String = label ?: return null
        return { Text(text = text) }
    }

    fun placeholder(textStyle: TextStyle? = null): @Composable (() -> Unit)? {
        val text: String = placeholder ?: return null
        return {
            if (textStyle == null) {
                Text(text = text)
            } else {
                Text(text = text, style = textStyle)
            }
        }
    }

    fun supportingText(): @Composable (() -> Unit)? {
        val text: String = supportingText ?: return null
        return { Text(text = text) }
    }

    fun leadingIcon(): @Composable (() -> Unit)? {
        val icon: IconSource = leadingIcon ?: return null
        return {
            IconFromSource(
                icon = icon,
                contentDescription = leadingIconContentDescription,
                modifier = Modifier.size(size = MaterialTheme.size.medium),
            )
        }
    }

    fun trailingIcon(): @Composable (() -> Unit)? {
        val row: (@Composable RowScope.() -> Unit)? = trailingContent
        if (row != null) return { Row(verticalAlignment = Alignment.CenterVertically, content = row) }
        val icon: IconSource = trailingIcon ?: return null
        val onClick: () -> Unit = onTrailingIconClick ?: return {
            IconFromSource(
                icon = icon,
                contentDescription = trailingIconContentDescription,
                modifier = Modifier.size(size = MaterialTheme.size.medium),
            )
        }
        return {
            GeneralButton(
                onClick = onClick,
                style = GeneralButtonStyle.Text,
                icon = icon,
                contentDescription = trailingIconContentDescription,
                iconSize = ButtonDefaults.IconSize,
            )
        }
    }
}
