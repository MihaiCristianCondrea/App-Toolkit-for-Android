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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.ui.analytics

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.models.IssueReportRefusal
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.domain.models.IssueReportFieldError
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.domain.models.IssueReportValidation
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.jupiter.api.Test

class IssueReporterAnalyticsTest {

    @Test
    fun `screen identity uses IssueReporter and IssueReporterContent`() {
        assertEquals(expected = "IssueReporter", actual = ISSUE_REPORTER_SCREEN.name)
        assertEquals(expected = "IssueReporterContent", actual = ISSUE_REPORTER_SCREEN.className)
    }

    @Test
    fun `a send reports only its bounded result`() {
        val event = issueReportSendEvent(result = IssueReporterAnalytics.Results.SENT)

        assertEquals(expected = "issue_report_send", actual = event.name)
        assertEquals(expected = mapOf("result" to AnalyticsValue.Str(value = "sent")), actual = event.params)
    }

    @Test
    fun `failureName picks first invalid field top to bottom and returns null when valid`() {
        assertNull(actual = IssueReportValidation().failureName())

        assertEquals(
            expected = "title_missing",
            actual = IssueReportValidation(
                titleError = IssueReportFieldError.Missing,
                descriptionError = IssueReportFieldError.TooShort(minimumLength = 40),
                emailError = IssueReportFieldError.InvalidEmail,
            ).failureName(),
        )
        assertEquals(
            expected = "description_same_as_title",
            actual = IssueReportValidation(
                descriptionError = IssueReportFieldError.SameAsTitle,
                emailError = IssueReportFieldError.InvalidEmail,
            ).failureName(),
        )
        assertEquals(
            expected = "email_invalid",
            actual = IssueReportValidation(
                emailError = IssueReportFieldError.InvalidEmail,
            ).failureName(),
        )
    }

    @Test
    fun `refusal analytics names match cooldown and duplicate`() {
        assertEquals(expected = "cooldown", actual = IssueReportRefusal.COOLDOWN.analyticsName)
        assertEquals(expected = "duplicate", actual = IssueReportRefusal.DUPLICATE.analyticsName)
    }
}
