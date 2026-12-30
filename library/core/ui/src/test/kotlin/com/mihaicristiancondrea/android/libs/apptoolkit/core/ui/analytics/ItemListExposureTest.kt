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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics

import androidx.activity.ComponentActivity
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.rememberLifecycleOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.TrackedScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants.ItemListExposureConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.trackExposure
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "w400dp-h800dp")
class ItemListExposureTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val telemetry = FakeTelemetryRepository()
    private val screen = TrackedScreen(name = "Tools")
    private val scroll = ScrollState(initial = 0)
    private var cap by mutableStateOf(Lifecycle.State.RESUMED)
    private var recompositions by mutableIntStateOf(0)

    /** The item IDs of each `view_item_list` sent, in order. */
    private fun exposures(): List<List<String>> = telemetry.loggedEvents
        .filter { event -> event.name == "view_item_list" }
        .map { event -> event.items.map { item -> item.itemId } }

    private fun settle() {
        compose.mainClock.advanceTimeBy(ItemListExposureConstants.SETTLE_MILLIS + 100)
        compose.waitForIdle()
    }

    /** Four 300 dp cards in a 500 dp scrolling column: the first fully, the second two-thirds. */
    private fun showCards() {
        compose.setContent {
            CompositionLocalProvider(
                LocalTelemetry provides telemetry,
                LocalLifecycleOwner provides rememberLifecycleOwner(maxLifecycle = cap),
            ) {
                ScreenHost(screen = screen) {
                    val exposure = rememberItemListExposure(itemListId = "tools", itemListName = "Tools")
                    Column(Modifier.height(500.dp).verticalScroll(scroll)) {
                        Text("recomposed $recompositions")
                        repeat(4) { index ->
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(300.dp)
                                    .trackExposure(exposure, AnalyticsItem(itemId = "card_$index", index = index)),
                            )
                        }
                    }
                }
            }
        }
        settle()
    }

    @Test
    fun theCardsOnScreenAreReportedOnceTogetherWithTheirList() {
        showCards()

        assertEquals(listOf(listOf("card_0", "card_1")), exposures())
        val event = telemetry.loggedEvents.single { it.name == "view_item_list" }
        assertEquals(AnalyticsValue.Str("tools"), event.params["item_list_id"])
        assertEquals("tools", event.items.first().itemListId)
    }

    @Test
    fun recomposingAndScrollingBackDoNotReportACardAgain() {
        showCards()

        recompositions++
        settle()
        runBlocking { scroll.scrollTo(scroll.maxValue) }
        settle()
        runBlocking { scroll.scrollTo(0) }
        settle()

        assertEquals(listOf(listOf("card_0", "card_1"), listOf("card_2", "card_3")), exposures())
    }

    /** The list scrolls to its end and straight back, faster than an item takes to settle. */
    @Test
    fun aCardThatOnlyPassesByIsNotSeen() {
        showCards()

        runBlocking { scroll.scrollTo(scroll.maxValue) }
        compose.mainClock.advanceTimeBy(100)
        runBlocking { scroll.scrollTo(0) }
        settle()

        assertEquals(listOf(listOf("card_0", "card_1")), exposures())
    }

    /** The resume reaches the screen through the main looper, which only idling runs. */
    @Test
    fun aNewVisitReportsTheCardsAgain() {
        showCards()

        cap = Lifecycle.State.CREATED
        compose.waitForIdle()
        cap = Lifecycle.State.RESUMED
        compose.waitForIdle()
        settle()

        assertEquals(2, telemetry.loggedScreenViews.size)
        assertEquals(listOf(listOf("card_0", "card_1"), listOf("card_0", "card_1")), exposures())
    }
}
