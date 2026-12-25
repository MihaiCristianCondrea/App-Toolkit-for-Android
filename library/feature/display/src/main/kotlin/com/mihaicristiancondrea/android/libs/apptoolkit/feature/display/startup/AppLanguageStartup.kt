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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.startup

import android.app.Activity
import android.app.Application
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatDelegate
import java.util.Locale

/**
 * Keeps the process in the language chosen in the app, before Android 13.
 *
 * There the choice reaches only the app's own activities. An activity from a library, such as a full
 * screen ad, sets the process back to the phone's language, and text formatted without naming a language
 * follows it: file sizes from Android's `Formatter`, `NumberFormat` and `String.format`. Android 13
 * applies the choice to the whole process, so nothing is installed there.
 */
class AppLanguageStartup : Application.ActivityLifecycleCallbacks {

    fun install(application: Application) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) application.registerActivityLifecycleCallbacks(this)
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = keepAppLanguage()
    override fun onActivityStarted(activity: Activity) = keepAppLanguage()
    override fun onActivityResumed(activity: Activity) = keepAppLanguage()
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit

    private fun keepAppLanguage() {
        val language = AppCompatDelegate.getApplicationLocales()[0] ?: return
        if (Locale.getDefault() != language) Locale.setDefault(language)
    }
}
