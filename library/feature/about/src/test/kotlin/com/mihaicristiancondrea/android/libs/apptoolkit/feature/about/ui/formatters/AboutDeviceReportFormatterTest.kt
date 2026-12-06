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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.ui.formatters

import android.content.Context
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.ui.models.AboutDeviceReport
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.R
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class AboutDeviceReportFormatterTest {

    private val context = mockk<Context> {
        every { getString(R.string.app_build, *anyVararg()) } answers {
            val args = args.drop(1).flatMap { if (it is Array<*>) it.toList() else listOf(it) }
            "build:${args[5]}|${args[0]}|${args[1]}|${args[2]}|${args[3]}|${args[4]}"
        }
        every { getString(R.string.manufacturer) } returns "Manufacturer:"
        every { getString(R.string.device_model) } returns "Model:"
        every { getString(R.string.android_version) } returns "Android:"
        every { getString(R.string.api_level) } returns "API:"
        every { getString(R.string.arch) } returns "ABI:"
        every { getString(R.string.debug) } returns "Debug"
        every { getString(R.string.release) } returns "Release"
    }

    private fun report(isDebugBuild: Boolean): String = formatAboutDeviceReport(
        context = context,
        report = AboutDeviceReport(
            manufacturer = "Acme",
            model = "Phone 1",
            androidVersion = "15",
            apiLevel = 35,
            supportedAbis = listOf("arm64-v8a", "armeabi-v7a"),
            isDebugBuild = isDebugBuild,
        ),
    )

    @Test
    fun `labels each value and lists every ABI`() {
        assertEquals(
            "build:Release|Manufacturer: Acme|Model: Phone 1|Android: 15|API: 35|ABI: arm64-v8a, armeabi-v7a",
            report(isDebugBuild = false),
        )
    }

    @Test
    fun `uses the debug label for debug builds`() {
        assertEquals(
            "build:Debug|Manufacturer: Acme|Model: Phone 1|Android: 15|API: 35|ABI: arm64-v8a, armeabi-v7a",
            report(isDebugBuild = true),
        )
    }
}
