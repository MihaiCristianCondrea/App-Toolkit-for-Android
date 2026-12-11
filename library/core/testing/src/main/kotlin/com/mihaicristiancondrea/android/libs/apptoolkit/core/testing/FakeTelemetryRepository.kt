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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.testing

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsEvent

/**
 * Telemetry test double that records what it is given, for any of the narrower contracts too:
 * pass it where a `DiagnosticsReporter`, an `AnalyticsReporter` or a `TelemetryCollection` is
 * expected.
 */
class FakeTelemetryRepository : TelemetryRepository {
    val loggedEvents: MutableList<AnalyticsEvent> = mutableListOf()
    val loggedScreenViews: MutableList<Pair<String, String?>> = mutableListOf()
    val breadcrumbs: MutableList<Pair<String, Map<String, String>>> = mutableListOf()
    val nonFatals: MutableList<Throwable> = mutableListOf()
    val viewModelErrors: MutableList<Throwable> = mutableListOf()

    /** The user properties set, by name; a cleared property maps to null. */
    val userProperties: MutableMap<String, String?> = mutableMapOf()

    /**
     * The last consent given to [updateConsent]: analytics, ad storage, ad user data and ad
     * personalization, in that order.
     */
    var consent: List<Boolean>? = null
        private set
    var analyticsEnabled: Boolean? = null
        private set
    var crashlyticsEnabled: Boolean? = null
        private set
    var performanceEnabled: Boolean? = null
        private set

    override fun updateConsent(
        analyticsGranted: Boolean,
        adStorageGranted: Boolean,
        adUserDataGranted: Boolean,
        adPersonalizationGranted: Boolean,
    ) {
        consent = listOf(analyticsGranted, adStorageGranted, adUserDataGranted, adPersonalizationGranted)
    }

    override fun setAnalyticsEnabled(enabled: Boolean) {
        analyticsEnabled = enabled
    }

    override fun setCrashlyticsEnabled(enabled: Boolean) {
        crashlyticsEnabled = enabled
    }

    override fun setPerformanceEnabled(enabled: Boolean) {
        performanceEnabled = enabled
    }

    override fun logBreadcrumb(message: String, attributes: Map<String, String>) {
        breadcrumbs.add(message to attributes)
    }

    override fun reportViewModelError(
        viewModelName: String,
        action: String,
        throwable: Throwable,
        extraKeys: Map<String, String>,
    ) {
        viewModelErrors.add(throwable)
    }

    override fun recordNonFatal(throwable: Throwable, attributes: Map<String, String>) {
        nonFatals.add(throwable)
    }

    override fun logEvent(event: AnalyticsEvent) {
        loggedEvents.add(event)
    }

    override fun logScreenView(screenName: String, screenClass: String?) {
        loggedScreenViews.add(screenName to screenClass)
    }

    override fun setUserProperty(name: String, value: String?) {
        userProperties[name] = value
    }

    /**
     * The operations `LoggedScreenViewModel` started, read from their `vm_op_start` breadcrumbs: they
     * are crash diagnostics, not analytics events.
     */
    fun startedOperations(): List<LoggedOperation> = operations(message = VM_OP_START)

    /** The operations that failed, read from their `vm_op_error` breadcrumbs. */
    fun failedOperations(): List<LoggedOperation> = operations(message = VM_OP_ERROR)

    private fun operations(message: String): List<LoggedOperation> = breadcrumbs
        .filter { (crumb, _) -> crumb == message }
        .map { (_, attributes) ->
            LoggedOperation(
                action = attributes[ACTION_KEY].orEmpty(),
                viewModel = attributes[VIEW_MODEL_KEY],
                attributes = attributes,
            )
        }

    /**
     * One operation of a `LoggedScreenViewModel`: its [action], the [viewModel] that ran it and every
     * breadcrumb attribute, its extras included.
     */
    data class LoggedOperation(
        val action: String,
        val viewModel: String?,
        val attributes: Map<String, String>,
    )

    private companion object {
        const val VM_OP_START: String = "vm_op_start"
        const val VM_OP_ERROR: String = "vm_op_error"
        const val ACTION_KEY: String = "action"
        const val VIEW_MODEL_KEY: String = "viewModel"
    }
}
