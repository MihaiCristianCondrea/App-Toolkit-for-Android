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

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolAccent
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ToolColorSchemeTest {
    private val hosts = listOf(
        lightColorScheme(background = Color(0xFFEAF1F5), surface = Color(0xFFF8FCF7), surfaceContainerHigh = Color(0xFFE1E8EE)),
        darkColorScheme(background = Color(0xFF151822), surface = Color(0xFF121923), surfaceContainerHigh = Color(0xFF242D38)),
    )

    @Test fun preservesHostBackgroundAndNeutralRoles() {
        for (host in hosts) {
            for (result in listOf(toolColorScheme(host)) + ToolAccent.entries.map {
                toolAccentScheme(host = host, colors = ToolCardDefaults.colors(accent = it, dark = host.isDark()))
            }) {
                assertEquals(host.background, result.background)
                assertEquals(host.onBackground, result.onBackground)
                assertEquals(host.surface, result.surface)
                assertEquals(host.onSurface, result.onSurface)
                assertEquals(host.surfaceVariant, result.surfaceVariant)
                assertEquals(host.onSurfaceVariant, result.onSurfaceVariant)
                assertEquals(host.surfaceContainerLowest, result.surfaceContainerLowest)
                assertEquals(host.surfaceContainerLow, result.surfaceContainerLow)
                assertEquals(host.surfaceContainer, result.surfaceContainer)
                assertEquals(host.surfaceContainerHigh, result.surfaceContainerHigh)
                assertEquals(host.surfaceContainerHighest, result.surfaceContainerHighest)
                assertEquals(host.surfaceDim, result.surfaceDim)
                assertEquals(host.surfaceBright, result.surfaceBright)
                assertEquals(host.surfaceTint, result.surfaceTint)
            }
        }
    }

    @Test fun keepsHostErrorRolesForFeedback() {
        for (host in hosts) {
            for (result in listOf(toolColorScheme(host)) + ToolAccent.entries.map {
                toolAccentScheme(host = host, colors = ToolCardDefaults.colors(accent = it, dark = host.isDark()))
            }) {
                assertEquals(host.error, result.error)
                assertEquals(host.onError, result.onError)
                assertEquals(host.errorContainer, result.errorContainer)
                assertEquals(host.onErrorContainer, result.onErrorContainer)
            }
        }
    }

    @Test fun keepsProductAccentsIndependentOfTheHostPalette() {
        val light = toolColorScheme(lightColorScheme(primary = Color.Blue, secondaryContainer = Color.Cyan))
        val dark = toolColorScheme(darkColorScheme(primary = Color.Red, tertiaryContainer = Color.Green))
        assertEquals(ToolLightColors.primary, light.primary)
        assertEquals(ToolLightColors.secondaryContainer, light.secondaryContainer)
        assertEquals(ToolDarkColors.primary, dark.primary)
        assertEquals(ToolDarkColors.tertiaryContainer, dark.tertiaryContainer)
    }

    @Test fun readsDarknessFromTheSurface() {
        assertFalse(lightColorScheme().isDark())
        assertTrue(darkColorScheme().isDark())
        assertTrue(lightColorScheme(surface = Color(0xFF121212)).isDark())
        assertFalse(darkColorScheme(surface = Color(0xFFFAFAFA)).isDark())
    }

    @Test fun buildsSheetRolesFromTheSameCardColoursAsTheOverview() {
        for (host in hosts.map(::toolColorScheme)) {
            for (accent in ToolAccent.entries) {
                val colors = ToolCardDefaults.colors(accent = accent, dark = host.isDark())
                val scheme = toolAccentScheme(host = host, colors = colors)
                assertEquals(colors.accent, scheme.primary)
                assertEquals(colors.accent, scheme.tertiary)
                assertEquals(colors.accentContainer, scheme.inversePrimary)
                assertEquals(lerp(host.surfaceContainerHighest, colors.accentContainer, .22f), scheme.primaryContainer)
                assertEquals(lerp(host.surfaceContainerHighest, colors.accentContainer, .14f), scheme.secondaryContainer)
                assertEquals(lerp(colors.accent, host.onSurface, .35f), scheme.onPrimaryContainer)
                assertEquals(lerp(colors.accent, host.onSurface, .45f), scheme.secondary)
            }
        }
    }
}
