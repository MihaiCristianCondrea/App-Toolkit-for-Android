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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.digits

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.LayoutDirection
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.AmountParts
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.transformers.splitAmount

/**
 * A number or an amount, such as `1,204` or `1.36 GB`, whose digits roll when they change. Its
 * separators and unit stay still.
 *
 * A digit keeps its place from the right, so going from 99 to 100 adds one digit and rolls the other
 * two. The number runs left to right in every language, while the unit takes the side the language
 * writes it on. Screen readers hear one text, not one digit after another.
 *
 * @param text The amount as the language writes it, from a formatter such as `formatNumber`.
 */
@Composable
fun AnimatedNumberText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalContentColor.current,
    style: TextStyle = LocalTextStyle.current,
) {
    val amount: AmountParts = remember(text) { splitAmount(text) }
    Row(
        modifier = modifier.clearAndSetSemantics { this.text = AnnotatedString(text) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (amount.before.isNotEmpty()) Text(text = amount.before.withFixedSpaces(), color = color, style = style)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                amount.number.forEachIndexed { index, char ->
                    key(amount.number.length - index) {
                        if (char.isDigit()) {
                            AnimatedDigit(digit = char, color = color, textStyle = style)
                        } else {
                            Text(text = char.toString(), color = color, style = style)
                        }
                    }
                }
            }
        }
        if (amount.after.isNotEmpty()) Text(text = amount.after.withFixedSpaces(), color = color, style = style)
    }
}

/** A text drops a plain space at its end when it is measured, which would close the gap to the number. */
private fun String.withFixedSpaces(): String = replace(oldChar = ' ', newChar = '\u00A0')
