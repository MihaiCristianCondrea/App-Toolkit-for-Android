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
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(AndroidJUnit4::class)
@Config(sdk = [32], application = Application::class)
class AppLanguageStartupTest {
    private val processLanguage: Locale = Locale.getDefault()

    @After
    fun tearDown() {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
        Locale.setDefault(processLanguage)
    }

    @Test
    fun `an activity of a library leaves the process in the app's language`() {
        assertEquals("ro", languageAfterAnotherActivity(chosen = "ro"))
    }

    @Test
    fun `without a language of its own the app follows the phone`() {
        assertEquals("en", languageAfterAnotherActivity(chosen = ""))
    }

    private fun languageAfterAnotherActivity(chosen: String): String {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(chosen))
        AppLanguageStartup().install(application = ApplicationProvider.getApplicationContext())
        Locale.setDefault(Locale.US)

        Robolectric.buildActivity(Activity::class.java).setup()

        return Locale.getDefault().language
    }
}
