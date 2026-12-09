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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.glance.appwidget.testing.unit.assertHasStartActivityClickAction
import androidx.glance.appwidget.testing.unit.hasRunCallbackClickAction
import androidx.glance.appwidget.testing.unit.hasStartActivityClickAction
import androidx.glance.appwidget.testing.unit.runGlanceAppWidgetUnitTest
import androidx.glance.testing.unit.hasAnyDescendant
import androidx.glance.testing.unit.hasContentDescription
import androidx.glance.testing.unit.hasTextEqualTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppSummary
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.MoreAppsLink
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.R
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.data.models.WidgetApp
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.actions.RefreshAppIconsWidgetAction
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.constants.AppIconsWidgetDefaults
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.mappers.toWidgetAppEntry
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.states.AppIconsWidgetState
import kotlinx.collections.immutable.toImmutableList
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class AppIconsWidgetContentTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `loading state renders header actions and loading message when tall enough`() = runGlanceAppWidgetUnitTest {
        setContext(context)
        setAppWidgetSize(AppIconsWidgetDefaults.SIZE_3X3)

        provideComposable { AppIconsWidgetContent(state = AppIconsWidgetState.Loading) }

        onNode(hasTextEqualTo(context.getString(R.string.widget_apps_header_title))).assertExists()
        onNode(hasTextEqualTo(context.getString(R.string.widget_apps_loading_message))).assertExists()
        onNode(
            hasRunCallbackClickAction<RefreshAppIconsWidgetAction>() and
                hasAnyDescendant(hasContentDescription(context.getString(R.string.widget_apps_refresh))),
        ).assertExists()
    }

    @Test
    fun `empty state renders empty message and refresh button`() = runGlanceAppWidgetUnitTest {
        setContext(context)
        setAppWidgetSize(AppIconsWidgetDefaults.SIZE_3X3)

        provideComposable { AppIconsWidgetContent(state = AppIconsWidgetState.Empty) }

        onNode(hasTextEqualTo(context.getString(R.string.widget_apps_empty_message))).assertExists()
        onNode(
            hasRunCallbackClickAction<RefreshAppIconsWidgetAction>() and
                hasAnyDescendant(hasTextEqualTo(context.getString(R.string.widget_apps_refresh))),
        ).assertExists()
    }

    @Test
    fun `error state renders error message and retry action`() = runGlanceAppWidgetUnitTest {
        setContext(context)
        setAppWidgetSize(AppIconsWidgetDefaults.SIZE_3X3)

        provideComposable { AppIconsWidgetContent(state = AppIconsWidgetState.Error) }

        onNode(hasTextEqualTo(context.getString(R.string.widget_apps_error_message))).assertExists()
        onNode(
            hasRunCallbackClickAction<RefreshAppIconsWidgetAction>() and
                hasAnyDescendant(hasTextEqualTo(context.getString(R.string.widget_apps_error_retry))),
        ).assertExists()
    }

    @Test
    fun `content state renders more than nine catalog apps with app names at 3 by 3`() = runGlanceAppWidgetUnitTest {
        setContext(context)
        setAppWidgetSize(AppIconsWidgetDefaults.SIZE_3X3)
        val entries = sampleEntries(count = 14)

        provideComposable { AppIconsWidgetContent(state = AppIconsWidgetState.Content(entries)) }

        onNode(hasTextEqualTo("App 1")).assertExists()
        onNode(hasTextEqualTo("App 10")).assertExists()
        onNode(hasTextEqualTo("App 14")).assertExists()
        onNode(hasContentDescription(context.getString(R.string.widget_apps_open_more_apps)))
            .assertHasStartActivityClickAction(MoreAppsLink.intentFor(context.packageName))
    }

    @Test
    fun `compact 2 by 2 hides app names and header title while keeping header actions clickable`() = runGlanceAppWidgetUnitTest {
        setContext(context)
        setAppWidgetSize(AppIconsWidgetDefaults.SIZE_2X2)
        val entries = sampleEntries(count = 6)

        provideComposable { AppIconsWidgetContent(state = AppIconsWidgetState.Content(entries)) }

        onNode(hasTextEqualTo(context.getString(R.string.widget_apps_header_title))).assertDoesNotExist()
        onNode(hasTextEqualTo("App 1")).assertDoesNotExist()
        onNode(
            hasStartActivityClickAction(MoreAppsLink.intentFor(context.packageName)) and
                hasAnyDescendant(hasContentDescription(context.getString(R.string.widget_apps_open_more_apps))),
        ).assertExists()
        onNode(
            hasRunCallbackClickAction<RefreshAppIconsWidgetAction>() and
                hasAnyDescendant(hasContentDescription(context.getString(R.string.widget_apps_refresh))),
        ).assertExists()
    }

    @Test
    fun `compact 4 by 2 hides app names while showing header title`() = runGlanceAppWidgetUnitTest {
        setContext(context)
        setAppWidgetSize(AppIconsWidgetDefaults.SIZE_4X2)
        val entries = sampleEntries(count = 12)

        provideComposable { AppIconsWidgetContent(state = AppIconsWidgetState.Content(entries)) }

        onNode(hasTextEqualTo(context.getString(R.string.widget_apps_header_title))).assertExists()
        onNode(hasTextEqualTo("App 1")).assertDoesNotExist()
    }

    @Test
    fun `installed apps launch directly with installed indicator and uninstalled apps open Play Store`() = runGlanceAppWidgetUnitTest {
        setContext(context)
        setAppWidgetSize(AppIconsWidgetDefaults.SIZE_4X4)
        val launchIntent = Intent("com.example.LAUNCH_INSTALLED_APP")
        val icon = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        val installedEntry = WidgetApp(
            app = AppSummary(
                name = "Installed App",
                packageName = "com.example.installed",
                iconUrl = "",
                shortDescription = "",
            ),
            icon = icon,
            launchIntent = launchIntent,
        ).toWidgetAppEntry()
        val uninstalledEntry = WidgetApp(
            app = AppSummary(
                name = "Store App",
                packageName = "com.example.uninstalled",
                iconUrl = "",
                shortDescription = "",
            ),
            icon = icon,
            launchIntent = null,
        ).toWidgetAppEntry()

        provideComposable {
            AppIconsWidgetContent(
                state = AppIconsWidgetState.Content(listOf(installedEntry, uninstalledEntry).toImmutableList()),
            )
        }

        val installedDesc = context.getString(R.string.widget_apps_installed_content_description, "Installed App")
        onNode(hasContentDescription(installedDesc))
            .assertHasStartActivityClickAction(launchIntent)
        onNode(hasContentDescription("Store App"))
            .assertHasStartActivityClickAction(uninstalledEntry.destination)
    }

    private fun sampleEntries(count: Int) = List(count) { index ->
        val number = index + 1
        val icon = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        WidgetApp(
            app = AppSummary(
                name = "App $number",
                packageName = "com.example.app$number",
                iconUrl = "https://example.test/icon$number.png",
                shortDescription = "",
            ),
            icon = icon,
            launchIntent = if (number % 2 == 1) Intent("com.example.OPEN_$number") else null,
        ).toWidgetAppEntry()
    }.toImmutableList()
}
