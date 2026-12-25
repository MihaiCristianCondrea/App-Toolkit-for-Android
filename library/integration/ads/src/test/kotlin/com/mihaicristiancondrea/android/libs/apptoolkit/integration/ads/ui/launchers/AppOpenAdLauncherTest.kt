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

import android.app.ActivityManager
import android.app.Application
import android.content.ComponentName
import androidx.activity.ComponentActivity
import androidx.lifecycle.LifecycleOwner
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.controllers.AppOpenAdController
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config
import org.robolectric.shadow.api.Shadow

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], application = Application::class)
class AppOpenAdLauncherTest {
    private val application: Application = ApplicationProvider.getApplicationContext()
    private val controller = mockk<AppOpenAdController>(relaxed = true)
    private val launcher = AppOpenAdLauncher(application = application, controller = lazyOf(controller))
    private val process = mockk<LifecycleOwner>()
    private val screen: ActivityController<ComponentActivity> = Robolectric.buildActivity(ComponentActivity::class.java)

    @Test
    fun `coming back to the app shows one ad`() {
        open()
        leave(topActivity = ComponentName(application, ComponentActivity::class.java))
        comeBack()

        verify(exactly = 2) { controller.showAdIfAvailable(screen.get(), any()) }
    }

    @Test
    fun `coming back from a screen the app opened shows none, and the next return shows one`() {
        open()
        leave(topActivity = ComponentName("com.android.photopicker", "Picker"))
        comeBack()
        verify(exactly = 1) { controller.showAdIfAvailable(any(), any()) }

        leave(topActivity = ComponentName(application, ComponentActivity::class.java))
        comeBack()
        verify(exactly = 2) { controller.showAdIfAvailable(any(), any()) }
    }

    @Test
    fun `moving between the app's own screens shows none`() {
        open()
        launcher.onActivityStarted(screen.get())

        verify(exactly = 1) { controller.showAdIfAvailable(any(), any()) }
    }

    private fun open() {
        screen.create().start().resume()
        launcher.onStart(process)
        launcher.onActivityStarted(screen.get())
    }

    private fun leave(topActivity: ComponentName) {
        val task = Shadow.newInstanceOf(ActivityManager.AppTask::class.java)
        shadowOf(task).setTaskInfo(ActivityManager.RecentTaskInfo().apply { this.topActivity = topActivity })
        shadowOf(application.getSystemService(ActivityManager::class.java)).setAppTasks(listOf(task))
        launcher.onActivityStopped(screen.get())
        launcher.onStop(process)
    }

    private fun comeBack() {
        launcher.onStart(process)
        launcher.onActivityStarted(screen.get())
    }
}
