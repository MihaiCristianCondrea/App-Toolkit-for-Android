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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.common.di.mappers

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.BuildInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.di.models.AppToolkitHostBuildConfig
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class HostBuildConfigMappersTest {
    @Test
    fun mapsTheHostBuildRatherThanLibraryBuildValues() {
        val buildInfo = AppToolkitHostBuildConfig(
            applicationId = "example.host",
            isDebugBuild = true,
            versionName = "5.2",
            versionCode = 52,
            githubToken = "",
            faqProductId = "",
        ).toBuildInfo()

        assertEquals(
            BuildInfo(
                applicationId = "example.host",
                versionName = "5.2",
                versionCode = 52L,
                isDebugBuild = true,
            ),
            buildInfo,
        )
    }
}
