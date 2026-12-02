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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.typography

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.R

private val appFontFamily = FontFamily(
    Font(resId = R.font.google_sans_flex_variable),
)

/**
 * The Material 3 type scale with the toolkit's variable font (Google Sans Flex) on every style,
 * including both baseline and emphasized tokens. `AppTheme` applies it; sizes and weights stay the
 * Material defaults.
 */
val AppTypography: Typography = Typography(fontFamily = appFontFamily)
