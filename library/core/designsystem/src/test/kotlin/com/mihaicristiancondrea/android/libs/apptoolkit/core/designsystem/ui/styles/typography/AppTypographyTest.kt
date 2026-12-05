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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontListFontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.ResourceFont
import androidx.compose.ui.unit.Density
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.R
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
class AppTypographyTest {

    private val density = Density(density = 1f, fontScale = 1f)

    @Test
    fun `expressive display, headline, and titleLarge styles use rounded Google Sans Flex`() {
        val roundedStyles = listOf(
            "displayLarge" to AppTypography.displayLarge,
            "displayMedium" to AppTypography.displayMedium,
            "displaySmall" to AppTypography.displaySmall,
            "headlineLarge" to AppTypography.headlineLarge,
            "headlineMedium" to AppTypography.headlineMedium,
            "headlineSmall" to AppTypography.headlineSmall,
            "titleLarge" to AppTypography.titleLarge,
            "displayLargeEmphasized" to AppTypography.displayLargeEmphasized,
            "displayMediumEmphasized" to AppTypography.displayMediumEmphasized,
            "displaySmallEmphasized" to AppTypography.displaySmallEmphasized,
            "headlineLargeEmphasized" to AppTypography.headlineLargeEmphasized,
            "headlineMediumEmphasized" to AppTypography.headlineMediumEmphasized,
            "headlineSmallEmphasized" to AppTypography.headlineSmallEmphasized,
            "titleLargeEmphasized" to AppTypography.titleLargeEmphasized,
        )

        roundedStyles.forEach { (name, style) ->
            assertGoogleSansFlexFamily(name = name, style = style, expectRounded = true)
        }
    }

    @Test
    fun `body, label, and smaller title styles stay non-rounded Google Sans Flex with full weight variation`() {
        val plainStyles = listOf(
            "titleMedium" to AppTypography.titleMedium,
            "titleSmall" to AppTypography.titleSmall,
            "bodyLarge" to AppTypography.bodyLarge,
            "bodyMedium" to AppTypography.bodyMedium,
            "bodySmall" to AppTypography.bodySmall,
            "labelLarge" to AppTypography.labelLarge,
            "labelMedium" to AppTypography.labelMedium,
            "labelSmall" to AppTypography.labelSmall,
            "titleMediumEmphasized" to AppTypography.titleMediumEmphasized,
            "titleSmallEmphasized" to AppTypography.titleSmallEmphasized,
            "bodyLargeEmphasized" to AppTypography.bodyLargeEmphasized,
            "bodyMediumEmphasized" to AppTypography.bodyMediumEmphasized,
            "bodySmallEmphasized" to AppTypography.bodySmallEmphasized,
            "labelLargeEmphasized" to AppTypography.labelLargeEmphasized,
            "labelMediumEmphasized" to AppTypography.labelMediumEmphasized,
            "labelSmallEmphasized" to AppTypography.labelSmallEmphasized,
        )

        plainStyles.forEach { (name, style) ->
            assertGoogleSansFlexFamily(name = name, style = style, expectRounded = false)
        }
    }

    @Test
    fun `material 3 baseline and emphasized metrics are preserved across every style`() {
        val defaults = Typography(fontFamily = FontFamily.Default)
        assertEquals(FontWeight.Medium, AppTypography.displaySmallEmphasized.fontWeight)
        assertEquals(FontWeight.Medium, AppTypography.titleLargeEmphasized.fontWeight)
        val pairs = listOf(
            "displayLarge" to (defaults.displayLarge to AppTypography.displayLarge),
            "displayMedium" to (defaults.displayMedium to AppTypography.displayMedium),
            "displaySmall" to (defaults.displaySmall to AppTypography.displaySmall),
            "headlineLarge" to (defaults.headlineLarge to AppTypography.headlineLarge),
            "headlineMedium" to (defaults.headlineMedium to AppTypography.headlineMedium),
            "headlineSmall" to (defaults.headlineSmall to AppTypography.headlineSmall),
            "titleLarge" to (defaults.titleLarge to AppTypography.titleLarge),
            "titleMedium" to (defaults.titleMedium to AppTypography.titleMedium),
            "titleSmall" to (defaults.titleSmall to AppTypography.titleSmall),
            "bodyLarge" to (defaults.bodyLarge to AppTypography.bodyLarge),
            "bodyMedium" to (defaults.bodyMedium to AppTypography.bodyMedium),
            "bodySmall" to (defaults.bodySmall to AppTypography.bodySmall),
            "labelLarge" to (defaults.labelLarge to AppTypography.labelLarge),
            "labelMedium" to (defaults.labelMedium to AppTypography.labelMedium),
            "labelSmall" to (defaults.labelSmall to AppTypography.labelSmall),
            "displayLargeEmphasized" to (defaults.displayLargeEmphasized to AppTypography.displayLargeEmphasized),
            "displayMediumEmphasized" to (defaults.displayMediumEmphasized to AppTypography.displayMediumEmphasized),
            "displaySmallEmphasized" to (defaults.displaySmallEmphasized to AppTypography.displaySmallEmphasized),
            "headlineLargeEmphasized" to (defaults.headlineLargeEmphasized to AppTypography.headlineLargeEmphasized),
            "headlineMediumEmphasized" to (defaults.headlineMediumEmphasized to AppTypography.headlineMediumEmphasized),
            "headlineSmallEmphasized" to (defaults.headlineSmallEmphasized to AppTypography.headlineSmallEmphasized),
            "titleLargeEmphasized" to (defaults.titleLargeEmphasized to AppTypography.titleLargeEmphasized),
            "titleMediumEmphasized" to (defaults.titleMediumEmphasized to AppTypography.titleMediumEmphasized),
            "titleSmallEmphasized" to (defaults.titleSmallEmphasized to AppTypography.titleSmallEmphasized),
            "bodyLargeEmphasized" to (defaults.bodyLargeEmphasized to AppTypography.bodyLargeEmphasized),
            "bodyMediumEmphasized" to (defaults.bodyMediumEmphasized to AppTypography.bodyMediumEmphasized),
            "bodySmallEmphasized" to (defaults.bodySmallEmphasized to AppTypography.bodySmallEmphasized),
            "labelLargeEmphasized" to (defaults.labelLargeEmphasized to AppTypography.labelLargeEmphasized),
            "labelMediumEmphasized" to (defaults.labelMediumEmphasized to AppTypography.labelMediumEmphasized),
            "labelSmallEmphasized" to (defaults.labelSmallEmphasized to AppTypography.labelSmallEmphasized),
        )

        pairs.forEach { (name, pair) ->
            val (expected, actual) = pair
            assertEquals(expected.fontSize, actual.fontSize, "$name fontSize")
            assertEquals(expected.fontWeight, actual.fontWeight, "$name fontWeight")
            assertEquals(expected.lineHeight, actual.lineHeight, "$name lineHeight")
            assertEquals(expected.letterSpacing, actual.letterSpacing, "$name letterSpacing")
            assertEquals(expected.lineHeightStyle, actual.lineHeightStyle, "$name lineHeightStyle")
        }
    }

    private fun assertGoogleSansFlexFamily(
        name: String,
        style: TextStyle,
        expectRounded: Boolean,
    ) {
        val family = style.fontFamily as? FontListFontFamily
        assertNotNull(family, "$name should use FontListFontFamily, was ${style.fontFamily}")
        val resourceFonts = family!!.fonts.filterIsInstance<ResourceFont>()
        assertFalse(resourceFonts.isEmpty(), "$name should contain ResourceFont entries")
        assertTrue(
            resourceFonts.all { it.resId == R.font.google_sans_flex_variable },
            "$name should reference google_sans_flex_variable",
        )

        val expectedWeight = style.fontWeight ?: FontWeight.Normal
        val matchingNormal = resourceFonts.firstOrNull {
            it.weight == expectedWeight && it.style == FontStyle.Normal
        }
        assertNotNull(matchingNormal, "$name missing exact ResourceFont for weight $expectedWeight")

        val wghtSetting = matchingNormal!!.variationSettings.settings.firstOrNull { it.axisName == "wght" }
        assertNotNull(wghtSetting, "$name missing wght axis")
        assertEquals(
            expectedWeight.weight.toFloat(),
            wghtSetting!!.toVariationValue(density),
            0.01f,
            "$name wght axis should match $expectedWeight",
        )

        val rondSetting = matchingNormal.variationSettings.settings.firstOrNull { it.axisName == "ROND" }
        if (expectRounded) {
            assertNotNull(rondSetting, "$name should declare ROND axis")
            assertEquals(100f, rondSetting!!.toVariationValue(density), 0.01f, "$name ROND axis")
        } else {
            assertNull(rondSetting, "$name should not enable ROND axis")
        }

        val matchingItalic = resourceFonts.firstOrNull {
            it.weight == expectedWeight && it.style == FontStyle.Italic
        }
        assertNotNull(matchingItalic, "$name missing italic ResourceFont for weight $expectedWeight")
        val slntSetting = matchingItalic!!.variationSettings.settings.firstOrNull { it.axisName == "slnt" }
        assertNotNull(slntSetting, "$name italic should set slnt axis")
        assertEquals(-10f, slntSetting!!.toVariationValue(density), 0.01f, "$name slnt axis")
    }
}
