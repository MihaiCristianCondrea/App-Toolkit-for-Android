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

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.constants.TypographyConstants

private val GoogleSansFlexWeights = listOf(
    FontWeight.Thin,
    FontWeight.ExtraLight,
    FontWeight.Light,
    FontWeight.Normal,
    FontWeight.Medium,
    FontWeight.SemiBold,
    FontWeight.Bold,
    FontWeight.ExtraBold,
    FontWeight.Black,
)

private val GoogleSansFlexStyles = listOf(
    FontStyle.Normal,
    FontStyle.Italic,
)

private fun googleSansFlexFamily(rounded: Boolean): FontFamily {
    val fonts = buildList {
        for (weight in GoogleSansFlexWeights) {
            for (style in GoogleSansFlexStyles) {
                val settings = buildList {
                    add(FontVariation.weight(weight.weight))
                    if (style == FontStyle.Italic) {
                        add(FontVariation.slant(TypographyConstants.ITALIC_SLANT))
                    }
                    if (rounded) {
                        add(
                            FontVariation.Setting(
                                TypographyConstants.ROUNDED_AXIS_TAG,
                                TypographyConstants.ROUNDED_AXIS_VALUE,
                            ),
                        )
                    }
                }
                add(
                    Font(
                        resId = R.font.google_sans_flex_variable,
                        weight = weight,
                        style = style,
                        variationSettings = FontVariation.Settings(*settings.toTypedArray()),
                    ),
                )
            }
        }
    }
    return FontFamily(fonts)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun buildAppTypography(): Typography {
    val plainFontFamily = googleSansFlexFamily(rounded = false)
    val roundedFontFamily = googleSansFlexFamily(rounded = true)
    val base = Typography(fontFamily = plainFontFamily)
    return base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = roundedFontFamily),
        displayMedium = base.displayMedium.copy(fontFamily = roundedFontFamily),
        displaySmall = base.displaySmall.copy(fontFamily = roundedFontFamily),
        headlineLarge = base.headlineLarge.copy(fontFamily = roundedFontFamily),
        headlineMedium = base.headlineMedium.copy(fontFamily = roundedFontFamily),
        headlineSmall = base.headlineSmall.copy(fontFamily = roundedFontFamily),
        titleLarge = base.titleLarge.copy(fontFamily = roundedFontFamily),
        displayLargeEmphasized = base.displayLargeEmphasized.copy(fontFamily = roundedFontFamily),
        displayMediumEmphasized = base.displayMediumEmphasized.copy(fontFamily = roundedFontFamily),
        displaySmallEmphasized = base.displaySmallEmphasized.copy(fontFamily = roundedFontFamily),
        headlineLargeEmphasized = base.headlineLargeEmphasized.copy(fontFamily = roundedFontFamily),
        headlineMediumEmphasized = base.headlineMediumEmphasized.copy(fontFamily = roundedFontFamily),
        headlineSmallEmphasized = base.headlineSmallEmphasized.copy(fontFamily = roundedFontFamily),
        titleLargeEmphasized = base.titleLargeEmphasized.copy(fontFamily = roundedFontFamily),
    )
}

/**
 * The Material 3 type scale backed by the bundled Google Sans Flex variable font across both
 * baseline and emphasized styles.
 *
 * Expressive display, headline, and top app bar title styles (`display*`, `headline*`,
 * `titleLarge`, and their `*Emphasized` counterparts) enable Google Sans Flex's rounded axis
 * (`ROND = 100`). Body, label, and smaller title styles stay non-rounded while keeping full
 * variable weight and slant variation. All Material 3 font weights, sizes, line heights, and
 * letter spacings are preserved.
 */
val AppTypography: Typography = buildAppTypography()
