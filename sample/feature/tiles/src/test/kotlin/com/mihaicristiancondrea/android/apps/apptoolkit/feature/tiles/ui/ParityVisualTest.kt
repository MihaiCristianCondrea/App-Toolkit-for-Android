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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.drawable.toDrawable
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitQuickTool
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileCategoryData
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileData
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.models.LevelReading
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.usecases.CountDigitsUseCase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.states.CoinFlipToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.states.CounterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.states.DiceRollToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.digitcounter.states.DigitCounterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.digitcounter.views.DigitCounterTool
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.models.LevelUnit
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.states.LevelToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.views.LevelTool
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.MeasureScreenContent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.play.PlayScreenContent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.protractor.states.ProtractorToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.protractor.views.ProtractorTool
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools.QuickToolsScreenContent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.randomnumber.states.RandomNumberToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.randomnumber.views.RandomNumberTool
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.states.RulerToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.views.RulerTool
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.unitconverter.states.UnitConverterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.unitconverter.views.UnitConverterTool
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.wheel.states.WheelToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toToolkitTileCategories
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolAccent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolkitTilesUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolAccentTheme
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.MaterialColorsToolDialog
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.search.ToolSearchPicture
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.typography.AppTypography
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.ClipboardRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.compositions.LocalAdsEnabled
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.NativeAdPresentation
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.nativeAdPalette
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.TitledNativeAd
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.templates.DefaultNativeAdViewFactory
import io.mockk.mockk
import java.io.File
import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.compose.KoinIsolatedContext
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the screens and tool sheets in the kit's design scheme and Google Sans, light and dark, for side-by-side review with the marketing kit. Images land in
 * build/outputs/parity.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "w430dp-h957dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ParityVisualTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val kitLight = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolLightColors
    private val kitDark = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolDarkColors

    private fun scheme(dark: Boolean): ColorScheme = if (dark) kitDark else kitLight

    private fun render(name: String, dark: Boolean, dialog: Boolean = false, millis: Long = 2_000, content: @Composable () -> Unit) {
        compose.setContent {
            MaterialTheme(colorScheme = scheme(dark), typography = AppTypography) {
                CompositionLocalProvider(LocalAdsEnabled provides false, LocalTelemetry provides FakeTelemetryRepository()) {
                    Surface { content() }
                }
            }
        }
        compose.mainClock.advanceTimeBy(milliseconds = millis)
        compose.waitForIdle()
        save(name, if (dialog) compose.onNode(isDialog()) else compose.onRoot())
    }

    private fun save(name: String, node: SemanticsNodeInteraction) {
        val output = File("build/outputs/parity/$name.png")
        output.parentFile?.mkdirs()
        output.outputStream().use { node.captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun quickTools() = listOf(
        ToolkitTileCategoryData("sensors", tiles = persistentListOf(ToolkitTileData("compass", status = ToolkitTileStatus.Available), ToolkitTileData("bubble_level", status = ToolkitTileStatus.Available))),
        ToolkitTileCategoryData("system", tiles = persistentListOf(ToolkitTileData("flash_dimmer", status = ToolkitTileStatus.Available), ToolkitTileData("sos", status = ToolkitTileStatus.Available))),
        ToolkitTileCategoryData("sound", tiles = persistentListOf(ToolkitTileData("water_eject", status = ToolkitTileStatus.Available))),
        ToolkitTileCategoryData("wellbeing", tiles = persistentListOf(ToolkitTileData("breathing", status = ToolkitTileStatus.Available))),
        ToolkitTileCategoryData("colors", tiles = persistentListOf(ToolkitTileData("material_colors", status = ToolkitTileStatus.Available, quickTool = ToolkitQuickTool.MaterialColors))),
    ).toToolkitTileCategories()

    @Test @Config(sdk = [36], qualifiers = "w430dp-h1500dp")
    fun quickToolsDark() = render("quick-tools-dark", dark = true) {
        QuickToolsScreenContent(ToolkitTilesUiState(categories = Loadable.Ready(quickTools())), PaddingValues(), {})
    }
    @Test @Config(sdk = [36], qualifiers = "w430dp-h1500dp")
    fun measureDark() = render("measure-dark", dark = true) {
        MeasureScreenContent(CounterToolUiState(count = 42), PaddingValues(), digits = CountDigitsUseCase()("3.14159265358979"))
    }
    @Test
    fun playDark() = render("play-dark", dark = true) {
        PlayScreenContent(CoinFlipToolUiState(), DiceRollToolUiState(), RandomNumberToolUiState(), WheelToolUiState(), PaddingValues())
    }
    @Test fun protractor() = render("protractor", dark = false, dialog = true) { ProtractorTool(ToolkitTileData("protractor", status = ToolkitTileStatus.Available).toToolkitTile(), ProtractorToolUiState(angle = 45f), {}, {}) }
    @Test fun converter() = render("converter", dark = false) {
        ToolAccentTheme(accent = ToolAccent.Magenta) {
            Box(Modifier.padding(16.dp)) { UnitConverterTool(UnitConverterToolUiState(), {}) }
        }
    }
    @Test fun digitCounter() = render("digit-counter", dark = false) { DigitCounterSheet(text = "3.14159265358979") }
    @Test fun digitCounterDark() = render("digit-counter-dark", dark = true) { DigitCounterSheet(text = "") }
    @Test @Config(sdk = [36], qualifiers = "ar-w360dp-h957dp", fontScale = 2f)
    fun digitCounterLargeText() = render("digit-counter-large-text", dark = false) { DigitCounterSheet(text = "0123456789".repeat(n = 12_345)) }
    @Test fun levelTilted() = render("level-tilted", dark = false) { LevelSheet(LevelReading(side = 4.2f, front = -1.6f)) }
    @Test fun levelOneSide() = render("level-one-side", dark = false) { LevelSheet(LevelReading(side = 0.1f, front = 7.5f, sideLevel = true), LevelUnit.Percent) }
    @Test fun levelFlat() = render("level-flat", dark = false) { LevelSheet(LevelReading(side = 0.4f, front = -0.2f, sideLevel = true, frontLevel = true)) }
    @Test fun levelStanding() = render("level-standing", dark = true) { LevelSheet(LevelReading(side = 12.4f, front = 2.1f, downX = 0.215f, downY = 0.977f, standing = true)) }
    @Test fun levelStandingFlat() = render("level-standing-flat", dark = false) { LevelSheet(LevelReading(side = 0.2f, front = 0.1f, standing = true, sideLevel = true, frontLevel = true), LevelUnit.Metric) }
    @Test @Config(sdk = [36], qualifiers = "ar-w320dp-h640dp", fontScale = 2f)
    fun levelLargeText() = render("level-large-text", dark = false) { LevelSheet(LevelReading(side = 24.4f, front = 40f), LevelUnit.Imperial) }
    @Test @Config(sdk = [36], qualifiers = "w800dp-h400dp")
    fun levelWide() = render("level-wide", dark = false) { LevelSheet(LevelReading(side = 4.2f, front = -1.6f)) }
    @Test fun materialColors() = render("material-colors", dark = false, dialog = true) { MaterialColorsSheet() }
    @Test fun materialColorsDark() = render("material-colors-dark", dark = true, dialog = true) { MaterialColorsSheet() }
    @Test @Config(sdk = [36], qualifiers = "w360dp-h1700dp")
    fun materialColorsNarrow() = render("material-colors-narrow", dark = false, dialog = true) { MaterialColorsSheet() }
    /** Three columns just fit this width, which many phones have, so no name may break inside a word. */
    @Test @Config(sdk = [36], qualifiers = "w411dp-h957dp")
    fun materialColorsPhone() {
        render("material-colors-phone", dark = true, dialog = true) { MaterialColorsSheet() }
        val lines = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText("BACKGROUND", useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { action -> action(lines) }
        assertEquals(1, lines.single().lineCount)
    }
    @Test @Config(sdk = [36], qualifiers = "w840dp-h900dp")
    fun materialColorsWide() = render("material-colors-wide", dark = false, dialog = true) { MaterialColorsSheet() }
    @Test fun nothingFound() = render("nothing-found", dark = false) { NothingFoundSearch() }
    @Test fun nothingFoundDark() = render("nothing-found-dark", dark = true) { NothingFoundSearch() }
    /** The magnifying glass over the compass and over Water Eject, on its first look around. */
    @Test @Config(sdk = [36], qualifiers = "w430dp-h240dp")
    fun nothingFoundLook() {
        compose.mainClock.autoAdvance = false
        render("nothing-found-look-before", dark = false, millis = 4_500) { ToolSearchPicture() }
        compose.mainClock.advanceTimeBy(milliseconds = 2_400)
        save("nothing-found-look-after", compose.onRoot())
    }
    @Test @Config(sdk = [36], qualifiers = "w840dp-h900dp")
    fun nothingFoundWide() = render("nothing-found-wide", dark = false) { NothingFoundSearch() }
    @Test @Config(sdk = [36], qualifiers = "ar-w360dp-h1500dp", fontScale = 2f)
    fun nothingFoundLargeText() = render("nothing-found-large-text", dark = false) { NothingFoundSearch() }
    @Test fun titledAd() = render("titled-ad", dark = false) { TitledAd() }
    @Test fun titledAdDark() = render("titled-ad-dark", dark = true) { TitledAd() }
    @Test @Config(sdk = [36], qualifiers = "ar-w360dp-h957dp", fontScale = 2f)
    fun titledAdLargeText() = render("titled-ad-large-text", dark = false) { TitledAd() }
    @Test fun randomNumber() = render("random-number", dark = false) { Box(Modifier.padding(16.dp)) { RandomNumberTool(RandomNumberToolUiState(), {}) } }
    @Test fun rulerSimple() = render("ruler-simple", dark = false, dialog = true) { RulerTool(ToolkitTileData("ruler", status = ToolkitTileStatus.Available).toToolkitTile(), RulerToolUiState(), {}) }
    @Test fun rulerAdvanced() = render("ruler-advanced", dark = false, dialog = true) {
        RulerTool(ToolkitTileData("ruler", status = ToolkitTileStatus.Available).toToolkitTile(), RulerToolUiState(settings = com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerSettings(advanced = true)), {})
    }

    @Composable
    private fun DigitCounterSheet(text: String) {
        ToolAccentTheme(accent = ToolAccent.Gold) {
            Box(Modifier.padding(16.dp)) {
                DigitCounterTool(DigitCounterToolUiState(text = text, digits = CountDigitsUseCase()(text)), {})
            }
        }
    }

    @Composable
    private fun LevelSheet(reading: LevelReading, unit: LevelUnit = LevelUnit.Degrees) {
        ToolAccentTheme(accent = ToolAccent.Teal) {
            Box(Modifier.padding(16.dp)) { LevelTool(LevelToolUiState(reading = reading, unit = unit), {}) }
        }
    }

    @Composable
    private fun NothingFoundSearch() {
        CompositionLocalProvider(LocalInspectionMode provides true, LocalAdsEnabled provides true) {
            QuickToolsScreenContent(ToolkitTilesUiState(categories = Loadable.Ready(quickTools())), PaddingValues(), {}, searchQuery = "piano")
        }
    }

    /** The ad view an ad fills in, over what previews show for it. */
    @Composable
    private fun TitledAd() {
        val palette = nativeAdPalette()
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AndroidView(
                factory = { context ->
                    DefaultNativeAdViewFactory().createViewHolder(context, NativeAdPresentation.TitledGroup).apply {
                        label.text = "Sponsored content"
                        headline.text = "Android Insider"
                        body?.text = "News, guides and tips about Android, every day of the week."
                        callToAction?.text = "Install"
                        icon?.setImageDrawable(0xFF3366CC.toInt().toDrawable())
                        applyPalette(palette)
                    }.root
                },
                modifier = Modifier.fillMaxWidth(),
            )
            CompositionLocalProvider(LocalInspectionMode provides true, LocalAdsEnabled provides true) {
                TitledNativeAd(adUnitId = "preview", label = "Sponsored content")
            }
        }
    }

    @Composable
    private fun MaterialColorsSheet() {
        KoinIsolatedContext(context = koinApplication { modules(module { single<ClipboardRepository> { mockk(relaxed = true) } }) }) {
            MaterialColorsToolDialog(onClose = {}, onAddWidget = { true })
        }
    }
}
