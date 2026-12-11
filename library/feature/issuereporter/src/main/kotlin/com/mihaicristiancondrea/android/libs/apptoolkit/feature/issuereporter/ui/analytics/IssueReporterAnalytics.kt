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

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.TrackedScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.models.IssueReportRefusal
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.domain.models.IssueReportFieldError
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.domain.models.IssueReportValidation

/** The screen name the sheet and its ViewModel report under. */
internal const val ISSUE_REPORTER_SCREEN_NAME: String = "IssueReporter"

internal val ISSUE_REPORTER_SCREEN: TrackedScreen = TrackedScreen(
    name = ISSUE_REPORTER_SCREEN_NAME,
    className = "IssueReporterContent",
)

/**
 * The `issue_report_send` event: how a tap on Send ended. It carries only that bounded result,
 * never the report's text, its length or the email.
 */
internal object IssueReporterAnalytics {
    const val EVENT: String = "issue_report_send"

    object Params {
        /**
         * [Results.SENT], [Results.FAILED], the first invalid field as `field_reason` (top first,
         * such as `title_missing` or `email_invalid`), or `cooldown` or `duplicate` for a report
         * held back.
         */
        const val RESULT: String = "result"
    }

    object Results {
        /** The report reached GitHub. */
        const val SENT: String = "sent"

        /** Sending failed, such as with no connection. */
        const val FAILED: String = "failed"
    }
}

/** The `issue_report_send` event for a send that ended in [result]. */
internal fun issueReportSendEvent(result: String): AnalyticsEvent = AnalyticsEvent(
    name = IssueReporterAnalytics.EVENT,
    params = mapOf(IssueReporterAnalytics.Params.RESULT to AnalyticsValue.Str(value = result)),
)

/** The first invalid field, top first, as `field_reason`, or null when the report is valid. */
internal fun IssueReportValidation.failureName(): String? =
    titleError?.let { "title_${it.analyticsName}" }
        ?: descriptionError?.let { "description_${it.analyticsName}" }
        ?: emailError?.let { "email_${it.analyticsName}" }

internal val IssueReportRefusal.analyticsName: String
    get() = when (this) {
        IssueReportRefusal.COOLDOWN -> "cooldown"
        IssueReportRefusal.DUPLICATE -> "duplicate"
    }

private val IssueReportFieldError.analyticsName: String
    get() = when (this) {
        IssueReportFieldError.Missing -> "missing"
        is IssueReportFieldError.TooShort -> "too_short"
        is IssueReportFieldError.TooLong -> "too_long"
        IssueReportFieldError.TooFewLetters -> "too_few_letters"
        IssueReportFieldError.Repetitive -> "repetitive"
        IssueReportFieldError.LinkOnly -> "link_only"
        IssueReportFieldError.SameAsTitle -> "same_as_title"
        IssueReportFieldError.InvalidEmail -> "invalid"
    }
