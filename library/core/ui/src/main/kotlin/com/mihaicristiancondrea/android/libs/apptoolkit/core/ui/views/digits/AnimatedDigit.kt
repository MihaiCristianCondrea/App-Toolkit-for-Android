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

import androidx.compose.animation.AnimatedContent
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.transitions.AnimatedDigitTransitions

/**
 * One digit that rolls to the next when it changes. `AnimatedNumberText` draws a whole number, with
 * its unit.
 */
@Composable
fun AnimatedDigit(
    digit: Char,
    color: Color = LocalContentColor.current,
    textStyle: TextStyle = MaterialTheme.typography.headlineSmall
) {
    AnimatedContent(
        targetState = digit,
        transitionSpec = {
            if (targetState > initialState || (initialState == '9' && targetState == '0')) {
                AnimatedDigitTransitions.increase
            } else {
                AnimatedDigitTransitions.decrease
            }
        }
    ) { targetDigit: Char ->
        CompositionLocalProvider(LocalContentColor provides color) {
            Text(
                text = targetDigit.toString(),
                style = textStyle,
                fontWeight = textStyle.fontWeight
                    ?: MaterialTheme.typography.headlineSmall.fontWeight
            )
        }
    }
}
