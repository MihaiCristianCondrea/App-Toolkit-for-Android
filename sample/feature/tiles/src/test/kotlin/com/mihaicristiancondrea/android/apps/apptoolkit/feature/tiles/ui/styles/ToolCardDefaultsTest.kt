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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolAccent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolCardColors
import org.junit.jupiter.api.Test
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class ToolCardDefaultsTest {
    private val modes = listOf(false, true)

    private fun palettes(dark: Boolean): Map<String, ToolCardColors> =
        ToolAccent.entries.associate { it.name to ToolCardDefaults.colors(accent = it, dark = dark) } +
            ("Sponsored" to ToolCardDefaults.sponsoredColors(dark = dark))

    private fun contrast(a: Color, b: Color): Float {
        val la = a.luminance()
        val lb = b.luminance()
        return (max(la, lb) + .05f) / (min(la, lb) + .05f)
    }

    private fun assertContrast(minimum: Float, foreground: Color, background: Color, what: String) {
        val ratio = contrast(foreground, background)
        assertTrue(ratio >= minimum, "$what: $ratio < $minimum")
    }

    @Test fun textOnTheCardMeetsAa() {
        for (dark in modes) {
            for ((name, colors) in palettes(dark)) {
                assertContrast(4.5f, colors.onContainer, colors.container, "$name dark=$dark onContainer")
                assertContrast(4.5f, colors.supporting, colors.container, "$name dark=$dark supporting")
                assertContrast(4.5f, colors.accent, colors.container, "$name dark=$dark accent")
                assertContrast(4.5f, colors.onContainer, colors.visualContainer, "$name dark=$dark onContainer on visual")
            }
        }
    }

    @Test fun glyphsOnTheVisualContainerMeetNonTextContrast() {
        for (dark in modes) {
            for ((name, colors) in palettes(dark)) {
                assertContrast(3f, colors.accent, colors.visualContainer, "$name dark=$dark accent on visual")
            }
        }
    }

    @Test fun lightCardsAreLightAndDarkCardsAreDark() {
        for ((name, colors) in palettes(dark = false)) {
            assertTrue(colors.container.luminance() > .5f, "$name light container")
            assertTrue(colors.onContainer.luminance() < .05f, "$name light onContainer")
        }
        for ((name, colors) in palettes(dark = true)) {
            assertTrue(colors.container.luminance() < .05f, "$name dark container")
            assertTrue(colors.onContainer.luminance() > .5f, "$name dark onContainer")
        }
    }

    @Test fun visualContainerStandsApartFromTheCard() {
        for (dark in modes) {
            for ((name, colors) in palettes(dark)) {
                assertNotEquals(colors.container, colors.visualContainer, name)
                // The inner shape sits a step further from the background than the card around it.
                if (dark) {
                    assertTrue(colors.visualContainer.luminance() > colors.container.luminance(), name)
                } else {
                    assertTrue(colors.visualContainer.luminance() < colors.container.luminance(), name)
                }
            }
        }
    }

    @Test fun goldAndMagentaKeepTheExistingTonalCards() {
        val gold = ToolCardDefaults.colors(accent = ToolAccent.Gold, dark = false)
        val goldDark = ToolCardDefaults.colors(accent = ToolAccent.Gold, dark = true)
        val magenta = ToolCardDefaults.colors(accent = ToolAccent.Magenta, dark = false)
        val magentaDark = ToolCardDefaults.colors(accent = ToolAccent.Magenta, dark = true)
        assertEquals(ToolLightColors.secondaryContainer, gold.container)
        assertEquals(ToolLightColors.onSecondaryContainer, gold.onContainer)
        assertEquals(ToolDarkColors.secondaryContainer, goldDark.container)
        assertEquals(ToolDarkColors.onSecondaryContainer, goldDark.onContainer)
        assertEquals(ToolLightColors.tertiaryContainer, magenta.container)
        assertEquals(ToolLightColors.onTertiaryContainer, magenta.onContainer)
        assertEquals(ToolDarkColors.tertiaryContainer, magentaDark.container)
        assertEquals(ToolDarkColors.onTertiaryContainer, magentaDark.onContainer)
        assertEquals(ToolLightColors.primary, gold.accent)
        assertEquals(ToolDarkColors.primary, goldDark.accent)
    }

    @Test fun everyAccentHasItsOwnCard() {
        for (dark in modes) {
            val containers = palettes(dark).values.map { it.container }
            assertEquals(containers.size, containers.toSet().size, "dark=$dark")
        }
    }

    @Test fun breatheAndSosCardsDoNotReadAsTheSameColour() {
        for (dark in modes) {
            val breathe = ToolCardDefaults.colors(accent = ToolAccent.Orange, dark = dark).container
            val sos = ToolCardDefaults.colors(accent = ToolAccent.Red, dark = dark).container
            val distance = abs(breathe.red - sos.red) + abs(breathe.green - sos.green) + abs(breathe.blue - sos.blue)
            assertTrue(distance > .08f, "dark=$dark distance $distance")
        }
    }

    @Test fun sponsoredColoursAreApartFromToolsSosAndErrors() {
        for (dark in modes) {
            val sponsored = ToolCardDefaults.sponsoredColors(dark = dark)
            val scheme = if (dark) ToolDarkColors else ToolLightColors
            val sos = ToolCardDefaults.colors(accent = ToolAccent.Red, dark = dark)
            for (accent in ToolAccent.entries) {
                val tool = ToolCardDefaults.colors(accent = accent, dark = dark)
                assertNotEquals(tool.container, sponsored.container, "$accent dark=$dark")
                assertNotEquals(tool.accent, sponsored.accent, "$accent dark=$dark")
            }
            assertNotEquals(sos.visualContainer, sponsored.visualContainer)
            for (role in listOf(scheme.error, scheme.errorContainer, scheme.onError, scheme.onErrorContainer)) {
                assertNotEquals(role, sponsored.container)
                assertNotEquals(role, sponsored.accent)
                assertNotEquals(role, sponsored.visualContainer)
            }
            // Muted: the sponsored accent is less saturated than the SOS signal red.
            assertTrue(saturation(sponsored.accent) < saturation(sos.accent), "dark=$dark")
            // The filled action's label is the card colour on the accent.
            assertContrast(4.5f, sponsored.container, sponsored.accent, "sponsored action dark=$dark")
        }
    }

    private fun saturation(color: Color): Float {
        val high = max(color.red, max(color.green, color.blue))
        val low = min(color.red, min(color.green, color.blue))
        return if (high == 0f) 0f else (high - low) / high
    }
}
