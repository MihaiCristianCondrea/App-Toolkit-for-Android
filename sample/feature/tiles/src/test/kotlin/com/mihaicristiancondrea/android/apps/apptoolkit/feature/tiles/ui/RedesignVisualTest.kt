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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileCategoryData
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileData
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.states.CoinFlipToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.states.CounterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.states.DiceRollToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.MeasureScreenContent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.play.PlayScreenContent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.protractor.states.ProtractorToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.protractor.views.ProtractorTool
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools.QuickToolsScreenContent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.randomnumber.states.RandomNumberToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.wheel.states.WheelToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toToolkitTileCategories
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolkitTilesUiState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.compositions.LocalAdsEnabled
import kotlinx.collections.immutable.persistentListOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Render the stateless native screens for side-by-side review with the marketing kit. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "w430dp-h957dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RedesignVisualTest {
    /** Let the entrance cascade finish so the capture shows the settled screen. */
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private fun capture(name: String) {
        val output = File("build/outputs/redesign/"+name+".png")
        output.parentFile?.mkdirs()
        compose.mainClock.advanceTimeBy(milliseconds = 3_000L)
        compose.waitForIdle()
        output.outputStream().use { compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG,100,it) }
    }
    @Test fun measure() {
        compose.setContent { MaterialTheme { Surface { MeasureScreenContent(CounterToolUiState(count = Int.MAX_VALUE), PaddingValues()) } } }
        compose.waitForIdle()
        capture("measure-phone")
    }
    @Test fun play() {
        compose.setContent { MaterialTheme { Surface { PlayScreenContent(CoinFlipToolUiState(), DiceRollToolUiState(), RandomNumberToolUiState(), WheelToolUiState(), PaddingValues()) } } }
        compose.waitForIdle()
        capture("play-phone")
    }
    @Test
    @Config(sdk = [36], qualifiers = "w840dp-h780dp")
    fun measureFoldDark() {
        compose.setContent { MaterialTheme(colorScheme = darkColorScheme()) { Surface { MeasureScreenContent(CounterToolUiState(count = 42), PaddingValues()) } } }
        compose.waitForIdle()
        capture("measure-fold-dark")
    }
    @Test
    @Config(sdk = [36], qualifiers = "w957dp-h430dp")
    fun protractorLandscape() {
        compose.setContent { MaterialTheme { ProtractorTool(ToolkitTileData("protractor", status = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus.Available).toToolkitTile(), ProtractorToolUiState(angle = 120f), {}, {}) } }
        compose.waitForIdle()
        val output = File("build/outputs/redesign/protractor-landscape.png")
        output.parentFile?.mkdirs()
        output.outputStream().use { compose.onNode(isDialog()).captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG,100,it) }
    }
    @Test
    @Config(sdk = [36], qualifiers = "w430dp-h957dp")
    fun playDark() {
        compose.setContent { MaterialTheme(colorScheme = darkColorScheme()) { Surface { PlayScreenContent(CoinFlipToolUiState(), DiceRollToolUiState(result = 5), RandomNumberToolUiState(), WheelToolUiState(), PaddingValues()) } } }
        compose.waitForIdle()
        capture("play-phone-dark")
    }
    @Test
    @Config(sdk = [36], qualifiers = "w430dp-h1500dp")
    fun quickToolsDark() = quickTools(dark = true)
    @Test
    @Config(sdk = [36], qualifiers = "w430dp-h1500dp")
    fun quickToolsLight() = quickTools(dark = false)
    private fun quickTools(dark: Boolean) {
        val categories = listOf(
            ToolkitTileCategoryData("sensors", tiles = persistentListOf(ToolkitTileData("compass", status = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus.Available), ToolkitTileData("bubble_level", status = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus.Available))),
            ToolkitTileCategoryData("system", tiles = persistentListOf(ToolkitTileData("flash_dimmer", status = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus.Available), ToolkitTileData("sos", status = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus.Available))),
            ToolkitTileCategoryData("sound", tiles = persistentListOf(ToolkitTileData("water_eject", status = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus.Available))),
            ToolkitTileCategoryData("wellbeing", tiles = persistentListOf(ToolkitTileData("breathing", status = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus.Available))),
            ToolkitTileCategoryData("colors", tiles = persistentListOf(ToolkitTileData("material_colors", status = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus.Available, quickTool = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitQuickTool.MaterialColors))),
        ).toToolkitTileCategories()
        compose.setContent { MaterialTheme(colorScheme = if (dark) darkColorScheme() else androidx.compose.material3.lightColorScheme()) { Surface {
            CompositionLocalProvider(LocalAdsEnabled provides false, LocalTelemetry provides FakeTelemetryRepository()) {
                QuickToolsScreenContent(ToolkitTilesUiState(categories = Loadable.Ready(categories)), PaddingValues(), {})
            }
        } } }
        compose.waitForIdle()
        capture(if (dark) "quick-tools-phone-dark" else "quick-tools-phone")
    }
    @Test
    @Config(sdk = [36], qualifiers = "w430dp-h500dp")
    @OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
    fun toolAd() {
        compose.setContent { MaterialTheme(typography = com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.typography.AppTypography) { Surface {
            val palette = com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.nativeAdPalette()
            val style = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ads.toolNativeAdStyle()
            androidx.compose.foundation.layout.Column(androidx.compose.ui.Modifier.padding(16.dp)) {
                androidx.compose.ui.viewinterop.AndroidView(factory = { context ->
                    com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ads.ToolNativeAdViewFactory()
                        .createViewHolder(context, com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.NativeAdPresentation.Compact).apply {
                            label.text = "Sponsored content"; headline.text = "Advertiser app name"
                            body?.text = "One short line from the advertiser about what the app does."
                            advertiser?.text = "Advertiser"; callToAction?.text = "Install"
                            icon?.setImageDrawable(android.graphics.drawable.ColorDrawable(0xFF3366CC.toInt()))
                        }.root
                }, update = { view -> (view.tag as com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.templates.NativeAdViewHolder).applyPalette(palette, style) })
            }
        } } }
        compose.waitForIdle()
        capture("quick-tools-ad")
    }
    @Test
    @Config(sdk = [36], qualifiers = "w430dp-h400dp")
    fun coinTurns() {
        compose.setContent { MaterialTheme { Surface {
            androidx.compose.foundation.layout.FlowRow(androidx.compose.ui.Modifier.padding(16.dp), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)) {
                for (angle in listOf(0f, 35f, 65f, 88f, 120f, 180f)) com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.views.Coin(angle, 120.dp)
            }
        } } }
        compose.waitForIdle()
        capture("coin-turns")
    }
    private fun ruler(name: String, state: com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.states.RulerToolUiState) {
        compose.setContent { MaterialTheme(typography = com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.typography.AppTypography) {
            com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.views.RulerTool(ToolkitTileData("ruler", status = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus.Available).toToolkitTile(), state, {})
        } }
        compose.waitForIdle()
        val output = File("build/outputs/redesign/"+name+".png")
        output.parentFile?.mkdirs()
        output.outputStream().use { compose.onNode(isDialog()).captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG,100,it) }
    }
    @Test fun rulerSimple() = ruler("ruler-simple", com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.states.RulerToolUiState(metric = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.models.RulerLines(marker = .3f, start = 0f, end = .5f)))
    @Test fun rulerAdvanced() = ruler("ruler-advanced", com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.states.RulerToolUiState(
        settings = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerSettings(advanced = true, inchDivisions = 8), metric = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.models.RulerLines(marker = .5f, start = .1f, end = .4f)))
    @Test
    @Config(sdk = [36], qualifiers = "w957dp-h430dp")
    fun rulerLandscape() = ruler("ruler-landscape", com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.states.RulerToolUiState(
        settings = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerSettings(countFromEnd = true, advanced = true)))
    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h760dp")
    fun morseSosLight() = morse("morse-sos", dark = false, com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.states.MorseToolUiState(
        previewCode = "... --- ...", playback = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.MorsePlaybackState(isAvailable = true)))
    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h760dp")
    fun morseSosDark() = morse("morse-sos-dark", dark = true, com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.states.MorseToolUiState(
        previewCode = "... --- ...", playback = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.MorsePlaybackState(isAvailable = true)))
    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h760dp")
    fun morseMessageFlashing() = morse("morse-message-flashing", dark = false, com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.states.MorseToolUiState(
        input = "Meet me at the north gate at 7", isSos = false,
        previewCode = "-- . . - / -- . / .- - / - .... . / -. --- .-. - .... / --. .- - . / .- - / --...",
        playback = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.MorsePlaybackState(
            isAvailable = true, isActive = true, message = "MEET ME AT THE NORTH GATE AT 7", currentCharacter = 'G', currentCode = "--.")))
    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h760dp")
    fun morseEmptyDark() = morse("morse-empty-dark", dark = true, com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.states.MorseToolUiState(
        input = "", isSos = false, inputError = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.states.MorseInputError.Empty,
        playback = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.MorsePlaybackState(isAvailable = true)))
    /** The Morse & SOS sheet's body in the red tool theme it opens in. */
    private fun morse(name: String, dark: Boolean, state: com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.states.MorseToolUiState) {
        compose.setContent { MaterialTheme(
            colorScheme = if (dark) darkColorScheme() else androidx.compose.material3.lightColorScheme(),
            typography = com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.typography.AppTypography,
        ) { com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolDesignTheme {
            com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolAccentTheme(com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolAccent.Red) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.padding(16.dp)) {
                        com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.views.MorseTool(state, {}, {})
                    }
                }
            }
        } } }
        compose.waitForIdle()
        capture(name)
    }
    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h760dp")
    fun unitConverterLight() = unitConverter(name = "unit-converter", dark = false)
    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h760dp")
    fun unitConverterDark() = unitConverter(name = "unit-converter-dark", dark = true)
    /** The Unit Converter sheet's body in the pink tool theme it opens in. */
    private fun unitConverter(name: String, dark: Boolean) {
        compose.setContent {
            MaterialTheme(
                colorScheme = if (dark) darkColorScheme() else androidx.compose.material3.lightColorScheme(),
                typography = com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.typography.AppTypography,
            ) {
                com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolDesignTheme {
                    com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolAccentTheme(
                        accent = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolAccent.Magenta,
                    ) {
                        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                            androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.padding(16.dp)) {
                                com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.unitconverter.views.UnitConverterTool(
                                    state = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.unitconverter.states.UnitConverterToolUiState(),
                                    onEvent = {},
                                )
                            }
                        }
                    }
                }
            }
        }
        compose.waitForIdle()
        capture(name)
    }
}
