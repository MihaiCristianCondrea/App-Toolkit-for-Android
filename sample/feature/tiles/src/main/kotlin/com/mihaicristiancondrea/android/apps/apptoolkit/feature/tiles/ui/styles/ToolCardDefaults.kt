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

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolAccent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolCardColors

/**
 * The one palette of tool card colours, light and dark, for every [ToolAccent] and for sponsored
 * content. The marketing kit's `--tk-card-*` tokens in `marketing/ui/src/kit/kit.css` hold the same
 * values, and `npm run qa` in `marketing/ui` fails when the two drift apart.
 *
 * The roles are tones of one hue in HCT: the card near tone 90 (light) or 21 (dark), its text at 10
 * or 88, supporting text at 32 or 80, and the visual container a step further from the background
 * than the card, at 84 or 31. Breathe's card is a lower-chroma orange, a warm brown, so it does not
 * read as the red of SOS. Gold and magenta keep the tool theme's `secondaryContainer` and
 * `tertiaryContainer`, the colours the Chance, Unit Converter and Tip & Bill Splitter cards already
 * had. The accent and accent container are the kit's `--tk-<accent>-content` and
 * `--tk-<accent>-container`.
 *
 * Cards are fixed colours, like the tool theme's accents; only the host's background and neutral
 * surfaces follow the host palette.
 */
internal object ToolCardDefaults {

    /** The card colours of [accent] in the current theme. */
    @Composable
    @ReadOnlyComposable
    fun colors(accent: ToolAccent): ToolCardColors =
        colors(accent = accent, dark = MaterialTheme.colorScheme.isDark())

    /** The card colours of [accent] in a light or [dark] theme. */
    fun colors(accent: ToolAccent, dark: Boolean): ToolCardColors = when (accent) {
        ToolAccent.Gold -> if (dark) GoldDark else GoldLight
        ToolAccent.Teal -> if (dark) TealDark else TealLight
        ToolAccent.Blue -> if (dark) BlueDark else BlueLight
        ToolAccent.Orange -> if (dark) OrangeDark else OrangeLight
        ToolAccent.Red -> if (dark) RedDark else RedLight
        ToolAccent.Magenta -> if (dark) MagentaDark else MagentaLight
    }

    /**
     * Sponsored content in the current theme: a muted rosewood that is neither a tool accent nor
     * the red of emergency signalling, and not Material's error roles.
     */
    @Composable
    @ReadOnlyComposable
    fun sponsoredColors(): ToolCardColors = sponsoredColors(dark = MaterialTheme.colorScheme.isDark())

    /** Sponsored content in a light or [dark] theme. */
    fun sponsoredColors(dark: Boolean): ToolCardColors = if (dark) SponsoredDark else SponsoredLight

    private val GoldLight = ToolCardColors(
        container = Color(0xFFF2E8C9),
        onContainer = Color(0xFF211B04),
        supporting = Color(0xFF504C37),
        visualContainer = Color(0xFFE2D37F),
        accent = Color(0xFF6B5E00),
        accentContainer = Color(0xFFE2C900),
    )

    private val GoldDark = ToolCardColors(
        container = Color(0xFF363226),
        onContainer = Color(0xFFE8DDBE),
        supporting = Color(0xFFCDC6B0),
        visualContainer = Color(0xFF51491D),
        accent = Color(0xFFDCCB7A),
        accentContainer = Color(0xFF746528),
    )

    private val TealLight = ToolCardColors(
        container = Color(0xFFD4EEE8),
        onContainer = Color(0xFF05201C),
        supporting = Color(0xFF3E4F4B),
        visualContainer = Color(0xFF93E0D3),
        accent = Color(0xFF006A60),
        accentContainer = Color(0xFF00A091),
    )

    private val TealDark = ToolCardColors(
        container = Color(0xFF283533),
        onContainer = Color(0xFFCCE1DC),
        supporting = Color(0xFFBBCAC6),
        visualContainer = Color(0xFF23504A),
        accent = Color(0xFF8FD3C7),
        accentContainer = Color(0xFF225B53),
    )

    private val BlueLight = ToolCardColors(
        container = Color(0xFFE1E8FD),
        onContainer = Color(0xFF141B2C),
        supporting = Color(0xFF464B58),
        visualContainer = Color(0xFFBFD1FF),
        accent = Color(0xFF0B4FA8),
        accentContainer = Color(0xFF2D7DF6),
    )

    private val BlueDark = ToolCardColors(
        container = Color(0xFF2F323C),
        onContainer = Color(0xFFD7DCEE),
        supporting = Color(0xFFC3C6D3),
        visualContainer = Color(0xFF3B4967),
        accent = Color(0xFFA4C7F7),
        accentContainer = Color(0xFF234B82),
    )

    private val OrangeLight = ToolCardColors(
        container = Color(0xFFF5D8C0),
        onContainer = Color(0xFF291806),
        supporting = Color(0xFF5A4838),
        visualContainer = Color(0xFFFFC795),
        accent = Color(0xFF8B4100),
        accentContainer = Color(0xFFFF8B26),
    )

    private val OrangeDark = ToolCardColors(
        container = Color(0xFF3E3024),
        onContainer = Color(0xFFF5D8C0),
        supporting = Color(0xFFD9C2B2),
        visualContainer = Color(0xFF644221),
        accent = Color(0xFFE7BC98),
        accentContainer = Color(0xFF79471D),
    )

    private val RedLight = ToolCardColors(
        container = Color(0xFFFFDED9),
        onContainer = Color(0xFF2C1512),
        supporting = Color(0xFF5D4642),
        visualContainer = Color(0xFFFFC4BA),
        accent = Color(0xFFB10000),
        accentContainer = Color(0xFFEE0000),
    )

    private val RedDark = ToolCardColors(
        container = Color(0xFF4D2923),
        onContainer = Color(0xFFF9D5CF),
        supporting = Color(0xFFDCC0BC),
        visualContainer = Color(0xFF6E3B33),
        accent = Color(0xFFFF897D),
        accentContainer = Color(0xFFB10000),
    )

    private val MagentaLight = ToolCardColors(
        container = Color(0xFFFFD9E5),
        onContainer = Color(0xFF30101E),
        supporting = Color(0xFF5A464D),
        visualContainer = Color(0xFFFFC0D8),
        accent = Color(0xFF91005A),
        accentContainer = Color(0xFFE2008E),
    )

    private val MagentaDark = ToolCardColors(
        container = Color(0xFF422F39),
        onContainer = Color(0xFFF4D6E1),
        supporting = Color(0xFFD8C1C8),
        visualContainer = Color(0xFF653D4E),
        accent = Color(0xFFE4B1CA),
        accentContainer = Color(0xFF753354),
    )

    private val SponsoredLight = ToolCardColors(
        container = Color(0xFFEFE2E2),
        onContainer = Color(0xFF241819),
        supporting = Color(0xFF5C4C4D),
        visualContainer = Color(0xFFF1C7C9),
        accent = Color(0xFF925055),
        accentContainer = Color(0xFF925055),
    )

    private val SponsoredDark = ToolCardColors(
        container = Color(0xFF382E2E),
        onContainer = Color(0xFFEED8D8),
        supporting = Color(0xFFCFBDBD),
        visualContainer = Color(0xFF5A4042),
        accent = Color(0xFFF4B7BA),
        accentContainer = Color(0xFFF4B7BA),
    )
}
