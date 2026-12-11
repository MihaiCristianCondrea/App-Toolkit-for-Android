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
package com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.startup

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.DiagnosticsReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.exceptions.ConsentException
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.models.ConsentHost
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.repositories.ConsentRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Asks UMP for its consent update once per app session, from the first activity that resumes, as
 * Google recommends on every launch. That update is what lets UMP answer `canRequestAds()`, from
 * consent obtained in an earlier session right away, so ads start without the host asking for
 * consent itself. When UMP requires consent, the consent form shows on that activity.
 *
 * The request goes through [ConsentRepository], so it joins any matching request already running,
 * such as the startup screen's on a first launch. A host that was not able to show a form
 * (finishing, rotating or stopped) is retried on the next resume; any other failure is not retried
 * this session, and UMP keeps the earlier session's consent. Activity callbacks arrive on the main
 * thread, so the state needs no synchronization.
 *
 * @param scope main-thread scope the requests run in; it outlives every activity.
 */
class ConsentSessionStartup(
    private val repository: ConsentRepository,
    private val diagnostics: DiagnosticsReporter,
    private val scope: CoroutineScope,
) : Application.ActivityLifecycleCallbacks {

    /** Whether this session's request has started and not ended for a host that could not show it. */
    private var requested: Boolean = false

    /** Starts watching [application]'s activities; call once, from the application's startup. */
    fun install(application: Application) {
        application.registerActivityLifecycleCallbacks(this)
    }

    override fun onActivityResumed(activity: Activity) {
        if (requested) return
        requested = true
        val host: String = activity::class.java.name
        scope.launch {
            try {
                repository.requestConsent(host = ConsentHost(activity = activity), showIfRequired = true)
                diagnostics.logBreadcrumb(message = "Session consent update finished", attributes = mapOf("host" to host))
            } catch (failure: ConsentException) {
                if (failure.reason == ConsentException.Reason.HOST_UNAVAILABLE) requested = false
                diagnostics.logBreadcrumb(
                    message = "Session consent update failed",
                    attributes = mapOf("host" to host, "reason" to failure.reason.name),
                )
            }
        }
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit

    override fun onActivityStarted(activity: Activity) = Unit

    override fun onActivityPaused(activity: Activity) = Unit

    override fun onActivityStopped(activity: Activity) = Unit

    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

    override fun onActivityDestroyed(activity: Activity) = Unit
}
