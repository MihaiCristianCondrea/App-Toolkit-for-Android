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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.launchers

import android.app.Activity
import android.app.ActivityManager
import android.app.Application
import android.os.Bundle
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withResumed
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.controllers.AppOpenAdController
import kotlinx.coroutines.launch

/**
 * Shows an App Open ad when the person comes back to the app, over the activity they return to.
 *
 * Coming to the foreground arms one ad. It is shown once the started activity is resumed, and only if
 * that activity is still the current one, so an ad never lands on an activity that has already gone.
 *
 * Coming back from a screen the app itself opened, such as a photo picker, a permission page or a share
 * sheet, shows none: the person never left what they were doing. Those screens open in the app's own
 * task, so another app's activity on top of it when the app goes to the background tells the two apart.
 * A screen started in a task of its own (`FLAG_ACTIVITY_NEW_TASK`) counts as leaving.
 *
 * Nothing happens until [install] is called, normally from `Application.onCreate`. The host still
 * starts ads with [AppOpenAdController.initializeAds].
 *
 * @param controller Resolved on first use, so installing does not read the ads preferences.
 */
class AppOpenAdLauncher(
    private val application: Application,
    controller: Lazy<AppOpenAdController>,
) : Application.ActivityLifecycleCallbacks, DefaultLifecycleObserver {

    private val controller: AppOpenAdController by controller
    private var isInstalled: Boolean = false
    private var currentActivity: Activity? = null
    private var isAdPending: Boolean = false
    private var isShowingOwnRequest: Boolean = false

    /** Starts following the app. Call it on the main thread; calling it again does nothing. */
    fun install() {
        if (isInstalled) return
        isInstalled = true
        application.registerActivityLifecycleCallbacks(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun onStart(owner: LifecycleOwner) {
        isAdPending = !isShowingOwnRequest
        isShowingOwnRequest = false
    }

    override fun onStop(owner: LifecycleOwner) {
        isAdPending = false
        isShowingOwnRequest = isAnotherAppOnTop()
    }

    override fun onResume(owner: LifecycleOwner) {
        currentActivity?.let(::showPendingAd)
    }

    override fun onActivityStarted(activity: Activity) {
        currentActivity = activity
        showPendingAd(activity)
    }

    override fun onActivityStopped(activity: Activity) {
        if (currentActivity === activity) currentActivity = null
    }

    override fun onActivityDestroyed(activity: Activity) {
        if (currentActivity === activity) currentActivity = null
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityResumed(activity: Activity) = Unit
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

    /** Whether the app's latest task shows a screen of another app. The system can drop a task while it is read. */
    private fun isAnotherAppOnTop(): Boolean = runCatching {
        application.getSystemService(ActivityManager::class.java).appTasks.firstOrNull()?.taskInfo?.topActivity
    }.getOrNull().let { top -> top != null && top.packageName != application.packageName }

    private fun showPendingAd(activity: Activity) {
        if (!isAdPending) return
        val owner = activity as? LifecycleOwner ?: return
        owner.lifecycleScope.launch {
            owner.lifecycle.withResumed {
                if (isAdPending && currentActivity === activity) {
                    isAdPending = false
                    controller.showAdIfAvailable(activity = activity, scope = owner.lifecycleScope)
                }
            }
        }
    }
}
