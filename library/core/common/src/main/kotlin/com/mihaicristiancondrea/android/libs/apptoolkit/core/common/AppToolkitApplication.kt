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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.common

import android.app.Activity
import android.app.Application
import android.os.Bundle
import androidx.compose.ui.ComposeUiFlags
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.lifecycle.LifecycleObserver
import androidx.multidex.MultiDexApplication
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.StandardDispatchers
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.startup.ApplicationStartup
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.telemetry.DiagnosticsReporter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import org.koin.android.ext.android.getKoin

/**
 * Base application class providing common initialization for the toolkit.
 *
 * It runs the host graph's synchronous startup, registers activity lifecycle callbacks and
 * launches asynchronous initialization work inside an application wide
 * coroutine scope. Subclasses can override [onInitializeApp] to perform
 * additional setup before the app is marked as ready via [isAppLoaded].
 */
open class AppToolkitApplication : MultiDexApplication(), Application.ActivityLifecycleCallbacks,
    LifecycleObserver {

    private val applicationStartup: ApplicationStartup? by lazy { getKoin().getOrNull() }
    protected open val dispatchers: DispatcherProvider
        get() = getKoin().getOrNull<DispatcherProvider>() ?: StandardDispatchers()

    /**
     * Defers reading the open [dispatchers] property until subclass initialization has
     * completed.
     */
    private val applicationScope: CoroutineScope by lazy {
        CoroutineScope(SupervisorJob() + dispatchers.io)
    }

    /**
     * Whether [ComposeUiFlags.isMediaQueryIntegrationEnabled] is turned on at application startup
     * so root Compose views provide `LocalUiMediaScope` for `mediaQuery` and `derivedMediaQuery`.
     *
     * Override with `false` to opt out before Compose initializes.
     */
    protected open val enablesMediaQueryIntegration: Boolean = true

    companion object {
        /**
         * Flag indicating whether the application finished its startup work.
         *
         * Written from a background coroutine and read from the main thread, hence volatile.
         */
        @Volatile
        var isAppLoaded: Boolean = false
            private set
    }

    /**
     * Initializes the selected integrations and starts asynchronous app initialization.
     *
     * Subclasses should avoid heavy work here and instead override
     * [onInitializeApp] which runs on a background coroutine.
     *
     * Start Koin before calling `super.onCreate()`. The optional [ApplicationStartup] binding
     * runs on the main thread before [onInitializeApp] is launched.
     */
    @OptIn(ExperimentalComposeUiApi::class)
    override fun onCreate() {
        if (enablesMediaQueryIntegration) {
            ComposeUiFlags.isMediaQueryIntegrationEnabled = true
        }
        super.onCreate()
        applicationStartup?.initialize(application = this)
        registerActivityLifecycleCallbacks(this)
        applicationScope.launch {
            initializeApp()
        }
    }

    /**
     * Runs host initialization in a supervisor scope. Non-cancellation failures are reported
     * and startup still completes, so callers waiting on [isAppLoaded] do not wait
     * indefinitely.
     */
    private suspend fun initializeApp() = supervisorScope {
        val appComponentsInitialization: Deferred<Unit> = async { onInitializeApp() }

        try {
            appComponentsInitialization.await()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            getKoin().getOrNull<DiagnosticsReporter>()?.recordNonFatal(
                throwable = throwable,
                attributes = mapOf("phase" to "onInitializeApp"),
            )
        }

        finalizeInitialization()
    }

    /**
     * Hook for subclasses to perform additional initialization work.
     *
     * Runs on a background coroutine context provided by [dispatchers].
     */
    protected open suspend fun onInitializeApp() {}

    private fun finalizeInitialization() {
        isAppLoaded = true
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    override fun onActivityStarted(activity: Activity) {}
    override fun onActivityResumed(activity: Activity) {}
    override fun onActivityPaused(activity: Activity) {}
    override fun onActivityStopped(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}

    override fun onTerminate() {
        super.onTerminate()
        applicationScope.cancel()
        applicationStartup?.onTerminate()
    }
}
