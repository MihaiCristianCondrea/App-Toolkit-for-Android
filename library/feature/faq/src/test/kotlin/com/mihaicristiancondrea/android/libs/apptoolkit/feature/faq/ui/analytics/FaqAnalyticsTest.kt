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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.ui.analytics

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class FaqAnalyticsTest {

    @Test
    fun `screen identity preserves Help identity and FaqScreen class`() {
        assertEquals(expected = "Help", actual = FAQ_SCREEN.name)
        assertEquals(expected = "FaqScreen", actual = FAQ_SCREEN.className)
    }

    @Test
    fun `opening a question is a select_content with its id and position`() {
        val event = faqQuestionSelectEvent(faqId = "q1", position = 3)

        assertEquals(expected = "select_content", actual = event.name)
        assertEquals(
            expected = mapOf(
                "screen" to AnalyticsValue.Str(value = "Help"),
                "content_type" to AnalyticsValue.Str(value = FaqContentTypes.FAQ_ITEM),
                "item_id" to AnalyticsValue.Str(value = "q1"),
                "faq_position" to AnalyticsValue.LongVal(value = 3L),
            ),
            actual = event.params,
        )
    }

    @Test
    fun `feedback and support choices are select_content with their item`() {
        val feedback = faqSelectContentEvent(contentType = FaqContentTypes.FEEDBACK_OPTION, itemId = FaqItemIds.REQUEST_FEATURE)
        val support = faqSelectContentEvent(contentType = FaqContentTypes.SUPPORT, itemId = FaqItemIds.CONTACT_US)

        assertEquals(expected = AnalyticsValue.Str(value = "request_feature"), actual = feedback.params["item_id"])
        assertEquals(expected = AnalyticsValue.Str(value = "support"), actual = support.params["content_type"])
    }

    @Test
    fun `events never contain sensitive or unbounded parameter keys`() {
        val forbiddenKeys = setOf("email", "user_id", "message", "query", "url", "path", "expanded")
        val event = faqQuestionSelectEvent(faqId = "q1", position = 0)

        for (key in forbiddenKeys) {
            assertFalse(actual = event.params.containsKey(key = key))
        }
    }
}
